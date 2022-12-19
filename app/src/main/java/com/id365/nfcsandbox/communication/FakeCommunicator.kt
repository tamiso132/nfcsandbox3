package com.id365.nfcsandbox.communication

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.nodes.*
import com.id365.nfcsandbox.toHexArray
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.KoinScopeComponent
import org.koin.core.component.createScope
import org.koin.core.component.inject
import org.koin.core.parameter.parametersOf
import org.koin.core.scope.Scope
import java.math.BigInteger
import kotlin.random.Random

internal class CommScope : KoinScopeComponent {
    override val scope: Scope by lazy { createScope(this) }
}


fun scratchPadFun() {

    val responses = listOf(
        "7C12801095A3A016522EE98D01E76CB6B98B42C39000".toHexArray()
    )

    val parsedResponses = responses.map {
        when (it[0]) {
            0x7C.toByte() -> DynamicAuthenticationData(it.drop(2))
            else -> UnknownTag(it)
        }
    }
    val dynamicAuthenticationData =
        parsedResponses.filterIsInstance<DynamicAuthenticationData>()

    val nonceData: EncryptedNonce = dynamicAuthenticationData.getMatchingChildren()
}

inline fun <reified T> List<DynamicAuthenticationData>.getMatchingChildren(): T {
    return first { dad ->
        dad.children.first{
            it is T
        } is T
    } as T
}

internal class FakeCommunicator : ICommunicator, KoinComponent {

    private val nfcViewModel: INfcViewModel by inject()

    override suspend fun processNfc(processRequest: ProcessRequest): ProcessResponse {

        val (st, sc) = if (processRequest.state.contains(',')) {
            val split = processRequest.state.split(',')
            Log.d(DebugTAG, "Continuing existing scope: ${split[1]}")
            split
        } else {
            val scopeName = Random.nextBytes(8).formatString
            Log.d(DebugTAG, "Creating new scope: $scopeName")
            listOf("", scopeName)
        }
        val state = mapping[st] ?: "derp"
        val scope = getKoin().getOrCreateScope<CommScope>(sc)

        try {

            when (state) {
                nfcState.initial -> {
                    Log.d(DebugTAG, "READ EF.CardAccess")

                    return ProcessResponse(
                        state = "${nfcState.second},${scope.id}",
                        requests = listOf(

                            // Request the EF.CardAccess file that contains all PACEInfo details

                            ChipRequest(
                                apdu = ChipRequest.Apdu(
                                    cla = 0x00,
                                    ins = 0xb1.toByte(),
                                    p1 = 0x01,
                                    p2 = 0x1c,
                                    le = 0x00,
                                ),
                                sw1 = 0x90.toByte(),
                                sw2 = 0x00,
                            ),
                        ),
                        status = "READ EF.CardAccess"
                    )
                }
                nfcState.second -> {
                    Log.d(DebugTAG, "CHOOSE PACE scheme, request Nonce, and exchange public keys")

                    /**
                     * When a supported PACEInfo is in the list returned from chip, 3 commands can be chained:
                     * - Select first supported PACEInfo Oid and request this in MSE:Set AT command.
                     * - Request Nonce
                     * - Exchange public keys with IC
                     *
                     * Incase no support for PACE, or if none of the PACEInfos listed were supported,
                     * we exit at this stage
                     */

                    val parsedResponses = processRequest.responses.map {
                        when (it[0]) {
                            0x53.toByte() -> DataObject(it)
                            0x7C.toByte() -> DynamicAuthenticationData(it.drop(2))
                            else -> UnknownTag(it)
                        }
                    }
                    val dataObject = parsedResponses.first {
                        it is DataObject
                    } as DataObject
                    val securityInfos =
                        dataObject.children.first { it is SecurityInfos } as SecurityInfos
                    val paceInfos = securityInfos.children.filterIsInstance<PACEInfo>()
                    val selectedPACEInfo =
                        paceInfos.firstOrNull { it.domainParameters.name in supportedSpecs }
                    if (selectedPACEInfo == null) {
                        Log.e(DebugTAG, "No supported PACEInfo available!")
                        return ProcessResponse(isCompleted = true, state = nfcState.derp.toString())
                    }

                    val oid = selectedPACEInfo.Oid
                    scope.get<ChosenAuth>(parameters = {
                        parametersOf(
                            selectedPACEInfo
                        )
                    })
                    Log.d(DebugTAG, "Generate keypair")
                    scope.get<SecretKeys>(

                        parameters = { parametersOf(selectedPACEInfo.domainParameters) })
                    val request = ChipRequest(
                        apdu = ChipRequest.Apdu(
                            cla = 0,
                            ins = 0x22,
                            p1 = 0xC1.toByte(),
                            p2 = 0xA4.toByte(),
                            lc = 0xF,
                            data = byteArrayOf(
                                0x80.toByte(), oid.len.toByte(), *oid.data,
                                0x83.toByte(), 1, 1,
                            )
                        ),
                        sw1 = 0x90.toByte(),
                        sw2 = 0x0,
                    )
                    Log.d(DebugTAG, "Generated request")
                    val secretKeys: SecretKeys = scope.get()
                    val p = secretKeys.publicKey.normalize()
                    val dynamicAuthenticationData = DynamicAuthenticationData(
                        MappingData(4, p.xCoord.toBigInteger(), p.yCoord.toBigInteger())
                    )
                    Log.d(DebugTAG, "Normalized secret keys")

                    return ProcessResponse(
                        state = "${nfcState.third},${scope.id}",
                        requests = listOf(
                            request,
                            ChipRequest(
                                apdu = ChipRequest.Apdu(
                                    cla = 0x10,
                                    ins = 0x86.toByte(),
                                    p1 = 0x0,
                                    p2 = 0x0,
                                    lc = 0x2,
                                    data = byteArrayOf(0x7c, 0x0),
                                    le = 0x0,
                                ),
                                0x90.toByte(), 0x0,
                            ),
                            ChipRequest(
                                apdu = ChipRequest.Apdu(
                                    cla = 0x10,
                                    ins = 0x86.toByte(),
                                    p1 = 0x0,
                                    p2 = 0x0,
                                    lc = dynamicAuthenticationData.bytes.size.toByte(),
                                    data = dynamicAuthenticationData.bytes,
                                    le = 0x0,
                                ), 0x90.toByte(), 0x00
                            ),
                        ),
                        status = "Start PACE, Request Nonce, exchange public keys"
                    )
                }

                nfcState.third -> {
                    Log.d(DebugTAG, "Exchange ephemeral public keys")

                    /**
                     * We receive a nonce, and the IC's public key.
                     * Decrypt the nonce, and use the public key to
                     * generate the shared secret and mapped generator
                     */

                    val parsedResponses = processRequest.responses.map {
                        when (it[0]) {
                            0x7C.toByte() -> DynamicAuthenticationData(it.drop(2))
                            else -> UnknownTag(it)
                        }
                    }
                    /*for (response in parsedResponses) {
                        Log.d(DebugTAG, "$response")
                    }*/
                    val dynamicAuthenticationData =
                        parsedResponses.filterIsInstance<DynamicAuthenticationData>()
                    val nonceData: EncryptedNonce = dynamicAuthenticationData.getMatchingChildren()
                    val publicKeyData: MappingData = dynamicAuthenticationData.getMatchingChildren()

                    val password = Mrz(
                        doc = nfcViewModel.mrzDocNumber.value,
                        dob = nfcViewModel.mrzBirthDate.value,
                        doe = nfcViewModel.mrzExpiryDate.value,
                    )
                    //val sPassword = "EA001004207040322701105"
                    val canPassword = "538563"
                    //val kPI = canPassword.toByteArray()
                    val sha1 = Utils.generateSha1(password.toByteArray())
                    val kPI = Utils.kdfPI(sha1)
                    val nonce = AES(kPI).decrypt(nonceData.nonce)
                    val inonce = BigInteger(1, nonce)
                    val secretKeys: SecretKeys = scope.get()
                    val pkd = secretKeys.ec.curve.createPoint(publicKeyData.x, publicKeyData.y)
                    val ss = secretKeys.sharedSecret(pkd)
                    val mg = secretKeys.ec.g.multiply(inonce).add(ss)

                    /**
                     * Perform Key Agreement
                     * Using the mapped generator we perform a new anonymous ECDH key agreement,
                     * basically just repeating the process with a new set of keys from both ends
                     */
                    val paceInfo: PACEInfo =
                        scope.get<ChosenAuth>().paceInfo

                    val ephemeralSecretKeys: EphemeralSecretKeys =
                        scope.get(parameters = {
                            parametersOf(
                                secretKeys.ec,
                                mg,
                                paceInfo,
                            )
                        })
                    val p = ephemeralSecretKeys.publicKey.normalize()
                    val ephemeralAuthenticationData = DynamicAuthenticationData(
                        EphemeralPublicKey(4, p.xCoord.toBigInteger(), p.yCoord.toBigInteger())
                    )
                    return ProcessResponse(
                        state = "${nfcState.fourth},${scope.id}",
                        requests = listOf(
                            ChipRequest(
                                apdu = ChipRequest.Apdu(
                                    cla = 0x10,
                                    ins = 0x86.toByte(),
                                    p1 = 0x0,
                                    p2 = 0x0,
                                    lc = ephemeralAuthenticationData.bytes.size.toByte(),
                                    data = ephemeralAuthenticationData.bytes,
                                    le = 0x0,
                                ), 0x90.toByte(), 0x00
                            )
                        ),
                        status = "Exchange ephemeral public keys"
                    )
                }
                nfcState.fourth -> {
                    Log.d(DebugTAG, "Calculate AES encryption keys and exchange auth tokens")
                    /**
                     * In this step, we have derived a new secret using the ephemeral ECDH key agreement.
                     * We receive the IC's ephemeral public key and can use this to generate the new
                     * shared secret. Finally, we also calculate the authentication token and send this
                     * to the IC
                     */

                    val parsedResponses = processRequest.responses.map {
                        when (it[0]) {
                            0x7C.toByte() -> DynamicAuthenticationData(it.drop(2))
                            else -> UnknownTag(it)
                        }
                    }
                    val paceInfo: PACEInfo =
                        scope.get<ChosenAuth>().paceInfo

                    val icEPK : EphemeralPublicKey =
                        parsedResponses.filterIsInstance<DynamicAuthenticationData>().getMatchingChildren()

                    val ephemeralSecretKeys =
                        scope.get<EphemeralSecretKeys>()
                    val p = ephemeralSecretKeys.ec.curve.createPoint(icEPK.x, icEPK.y)
                    val ss = ephemeralSecretKeys.sharedSecret(p).normalize()
                    //val sss = ss.xCoord.toBigInteger().formatString
                    val authenticationKeys: AuthenticationKeys =
                        scope.get(
                            parameters = { parametersOf(paceInfo, ss) })

                    val tIFD = MutualAuthenticationInputData(paceInfo.Oid, EllipticCurvePoint(4, p))
                    //val sECP = EllipticCurvePoint(4, p).bytes.formatString
                    //val stIFD = tIFD.bytes.formatString
                    val aesMAC = AESmac(authenticationKeys.KSmac)

                    val authToken = aesMAC.encrypt(tIFD.bytes)
                    val dynamicAuthenticationData = DynamicAuthenticationData(
                        AuthenticationToken(authToken)
                    )

                    return ProcessResponse(
                        state = "${nfcState.fifth},${scope.id}",
                        requests = listOf(
                            ChipRequest(
                                apdu = ChipRequest.Apdu(
                                    cla = 0x00,
                                    ins = 0x86.toByte(),
                                    p1 = 0x0,
                                    p2 = 0x0,
                                    lc = dynamicAuthenticationData.bytes.size.toByte(),
                                    data = dynamicAuthenticationData.bytes,
                                    le = 0x0
                                ),
                                sw1 = 0x90.toByte(),
                                sw2 = 0x0,
                            )
                        ),
                        status = "Exchange authentication token"
                    )
                }
                nfcState.fifth -> {

                    val parsedResponses = processRequest.responses.map {
                        when (it[0]) {
                            0x7C.toByte() -> DynamicAuthenticationData(it.drop(2))
                            else -> UnknownTag(it)
                        }
                    }
                    val authTokenIC : AuthenticationToken =
                        parsedResponses.filterIsInstance<DynamicAuthenticationData>().getMatchingChildren()
                    val authToken = authTokenIC.data

                    val paceInfo: PACEInfo =
                        scope.get<ChosenAuth>().paceInfo
                    val ephemeralSecretKeys: EphemeralSecretKeys = scope.get()

                    val tIC = MutualAuthenticationInputData(
                        paceInfo.Oid,
                        EllipticCurvePoint(4, ephemeralSecretKeys.publicKey.normalize())
                    ).bytes
                    val stIC = tIC.formatString
                    val authKeys: AuthenticationKeys = scope.get()
                    val encryptor = AESmac(authKeys.KSmac)
                    val sKSmac = authKeys.KSmac.formatString
                    val sKSenc = authKeys.KSenc.formatString
                    val verifyToken = encryptor.encrypt(tIC)

                    assert(verifyToken.contentEquals(authToken))

                    scope.close()
                    return ProcessResponse(isCompleted = true)
                }

                nfcState.derp -> {
                    Log.d(
                        DebugTAG,
                        "Lol derp, here we could in theory verify the auth token sent by IC but I'm not gonna bother for a sandbox"
                    )
                }
            }
        } catch (e: Exception) {
            Log.e(DebugTAG, "Error occured during transaction: $e")
            scope.close()
            return ProcessResponse(isCompleted = true)
        }
        Log.d(DebugTAG, "Closing the scope ${scope.id}")
        scope.close()
        return ProcessResponse(isCompleted = true)
    }

    private fun Array<Byte>.asString(): String {
        var t = ""
        for (b in this) {
            t += String.format("%02X", b)
        }
        return t
    }


    enum class nfcState {
        initial,
        second,
        third,
        fourth,
        fifth,
        derp,
    }

    companion object {
        private val mapping = mapOf(
            "" to nfcState.initial,
            "${nfcState.second}" to nfcState.second,
            "${nfcState.third}" to nfcState.third,
            "${nfcState.fourth}" to nfcState.fourth,
            "${nfcState.fifth}" to nfcState.fifth,
            "${nfcState.derp}" to nfcState.derp
        )

        private val supportedSpecs = listOf(
            "brainpoolp256r1",
            "brainpoolp384r1"
        )
    }
}