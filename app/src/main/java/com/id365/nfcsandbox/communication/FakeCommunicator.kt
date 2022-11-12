package com.id365.nfcsandbox.communication

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.domainParameters.StandardizedDomainParameters.Companion.supportedParameters
import com.id365.nfcsandbox.nfc.nodes.*
import com.id365.nfcsandbox.toHexArray
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.koin.core.component.inject
import org.koin.core.parameter.parametersOf


internal class FakeCommunicator : ICommunicator, KoinComponent {

    private val consoleViewModel: ConsoleViewModel by inject()
    private val nfcViewModel: INfcViewModel by inject()
    private val secretKeys: SecretKeys by inject()

    override suspend fun processNfc(processRequest: ProcessRequest): ProcessResponse {
        Log.d(DebugTAG, "$processRequest")

        for (response in processRequest.responses) {
            consoleViewModel.addLine(response.asString())
        }

        val state = mapping[processRequest.state] ?: "derp"

        var bac: BAC?

        try {

        when (state) {
            nfcState.initial -> {
                Log.d(DebugTAG, "READ EF.CardAccess")

                return ProcessResponse(
                    state = nfcState.second.toString(),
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
                    )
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

                val response = processRequest.responses[0].toByteArray()
                val request = if (response[0] == 0x53.toByte()) {
                    val dataObject = DataObject(response)
                    val securityInfos = dataObject.children[0] as SecurityInfos
                    val paceInfos = securityInfos.children as MutableList<PACEInfo>
                    val oid = paceInfos[0].Oid

                    val selectedPACEInfo = paceInfos.firstOrNull {
                        it.domainParameters.ec.stdName in supportedParameters
                    }
                    get<PACEAuthenticationState>().auth = selectedPACEInfo

                    if (selectedPACEInfo != null) {
                        get<SecretKeys>(parameters = { parametersOf(selectedPACEInfo.domainParameters.ec.stdName) })
                    } else {
                        Log.e(DebugTAG, "No supported PACEInfo available!")
                        return ProcessResponse(state = nfcState.derp.toString(), isCompleted = true)
                    }

                    ChipRequest(
                        apdu = ChipRequest.Apdu(
                            cla = 0,
                            ins = 0x22,
                            p1 = 0xC1.toByte(),
                            p2 = 0xA4.toByte(),
                            lc = 0xF,
                            data = byteArrayOf(
                                0x80.toByte(), oid.len.toByte(), *oid.data,
                                0x83.toByte(), 1, 1, // Use MRZ as password
                            )
                        ),
                        sw1 = 0x90.toByte(),
                        sw2 = 0x0,
                    )

                } else {
                    ChipRequest("0084")
                }
                val dynamicAuthenticationData = DynamicAuthenticationData(
                    MappingData(4, secretKeys.publicKey)
                )
                return ProcessResponse(
                    state = nfcState.third.toString(),
                    requests = listOf(
                        request,
                        ChipRequest("10860000027c00009000"),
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
                        )
                    )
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
                        0x90.toByte() -> {} // Drop the "OK" response
                        else -> UnknownTag(it)
                    }
                }
                val dynamicAuthenticationData =
                    parsedResponses.filterIsInstance<DynamicAuthenticationData>()
                val nonceData = dynamicAuthenticationData.first {
                    it.contents is EncryptedNonce
                }.contents as EncryptedNonce
                val publicKeyData = dynamicAuthenticationData.first {
                    it.contents is MappingData
                }.contents as MappingData

                val password = Mrz(
                    doc = nfcViewModel.mrzDocNumber.value,
                    dob = nfcViewModel.mrzBirthDate.value,
                    doe = nfcViewModel.mrzExpiryDate.value,
                )
                val sha1 = Utils.generateSha1(password.toString().toByteArray())
                val kPI = Utils.kdfPI(sha1)
                val nonce = AES(kPI).decrypt(nonceData.nonce)

                secretKeys.sharedSecret(publicKeyData.x + publicKeyData.y)
                secretKeys.createMappedGenerator(nonce)

                /**
                 * Perform Key Agreement
                 * Using the mapped generator we perform a new anonymous ECDH key agreement,
                 * basically just repeating the process with a new set of keys from both ends
                 */
                val ephemeralSecretKeys = get<EphemeralSecretKeys>(parameters = {
                    parametersOf(
                        secretKeys.curve.stdName,
                        secretKeys.mappedGenerator
                    )
                })
                val ephemeralAuthenticationData = DynamicAuthenticationData(
                    EphemeralPublicKey(4, ephemeralSecretKeys.publicKey)
                )
                return ProcessResponse(
                    state = nfcState.fourth.toString(),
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
                val icEPK =
                    parsedResponses.filterIsInstance<DynamicAuthenticationData>().first {
                        it.contents is EphemeralPublicKey
                    }.contents as EphemeralPublicKey

                val ephemeralSecretKeys = get<EphemeralSecretKeys>()
                ephemeralSecretKeys.sharedSecret(icEPK.x + icEPK.y)

                val pace: PACEAuthenticationState = get()
                val paceInfo = pace.auth!!

                val tIFD = MutualAuthenticationInputData(paceInfo.Oid, EllipticCurvePoint(4, icEPK.x + icEPK.y))
                val stIFD = tIFD.bytes.formatString
                val aesMAC = AESmac(ephemeralSecretKeys.createKSmac())

                val sKSenc = ephemeralSecretKeys.createKSenc().formatString
                val sKSmac = ephemeralSecretKeys.createKSmac().formatString

                val authToken = aesMAC.encrypt(tIFD.bytes)
                val sAuthToken = authToken.formatString
                val dynamicAuthenticationData = DynamicAuthenticationData(
                    AuthenticationToken(authToken)
                )

                return ProcessResponse(
                    state = nfcState.fifth.toString(),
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
                    )
                )
            }
            nfcState.fifth -> {
                return ProcessResponse(isCompleted = true)
            }

            nfcState.derp -> {
                Log.d(DebugTAG, "Lol derp, here we could in theory verify the auth token sent by IC but I'm not gonna bother for a sandbox")
            }
        }
        } catch(e: Exception) {
            Log.e(DebugTAG, "Error occured during transaction: $e")
            return ProcessResponse(isCompleted = true)
        }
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
    }
}