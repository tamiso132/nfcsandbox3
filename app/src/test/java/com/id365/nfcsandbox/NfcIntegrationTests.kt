package com.id365.nfcsandbox

import android.app.Activity
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.communication.CommScope
import com.id365.nfcsandbox.communication.FakeCommunicator
import com.id365.nfcsandbox.communication.ICommunicator
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.Utils.kdfAES256
import com.id365.nfcsandbox.nfc.Utils.kdfAES256mac
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP384r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import com.id365.nfcsandbox.nfc.nodes.*
import com.id365.nfcsandbox.nfc.tags.NfcTagIsoDep
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.mockito.Mockito.*
import org.robolectric.RobolectricTestRunner
import java.math.BigInteger
import kotlin.random.Random


@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class NfcIntegrationTests {

    val ec = BrainpoolP384r1()
    val skIC = BigInteger(1, Random.nextBytes(32)).mod(ec.p)
    val pkIC = ec.g * skIC
    val eskIC = BigInteger(1, Random.nextBytes(32)).mod(ec.p)
    var ifdPK: Point = ec.g
    var sharedSecret: Point = ec.g
    var generator: Point = ec.g
    val nonce = Random.nextBytes(16)
    val encryptedNonce: ByteArray
    var epkIC: Point = ec.g
    var epkIFD: Point = ec.g
    var eSharedSecret: Point = ec.g
    var ksMAC = byteArrayOf(0)
    var ksENC = byteArrayOf(0)
    var tIC = byteArrayOf(0)
    var success = false


    init {
        val password = Mrz(
            doc = "XA0000002",
            dob = "820821",
            doe = "270101",
        )
        val sha1 = Utils.generateSha1(password.toString().toByteArray())
        val kPI = Utils.kdfPI(sha1)
        encryptedNonce = AES(kPI).encrypt(nonce)
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }


    @Test
    fun testEntireWorkflow(): Unit = runTest {
        val mtag = mock(IsoDep::class.java)
        `when`(mtag.isConnected).thenReturn(true)
        // default "catch-all" response to unknown requests
        `when`(mtag.transceive(any())).thenReturn("6982".toHexArray())

        // INITIAL
        // mock response when accessing "EF.CardAccess" (INITIAL)
        `when`(mtag.transceive("00b1011c00".toHexArray())).thenReturn("532a31283012060a04007f000702020402040201020201103012060a04007f000702020406040201020201109000".toHexArray())

        // SECOND
        // mock response for requesting an encrypted Nonce
        `when`(mtag.transceive("10860000027c0000".toHexArray())).thenReturn(
            DynamicAuthenticationData(
                "8010".toHexArray() + encryptedNonce
            ).bytes + "9000".toHexArray()
        )
        // mock response for selecting PACE with scheme id-PACE-ECDH-GM-AES-CBC-CMAC-256 using brainpoolP384r1 parameter set and MRZ as password
        `when`(mtag.transceive("0022c1a40f800a04007f00070202040204830101".toHexArray())).thenReturn("9000".toHexArray())
        // mock response for first public key exchange


        `when`(mtag.transceive(argThat {
            if (it == null) return@argThat false
            val fs = it.formatString
            if (!fs.startsWith("10860000"))
                return@argThat false
            val contents = it.drop(4) // drop header, p1 and p2
            val size = contents[0]
            if (size <= 2)
                return@argThat false
            val parsed = DynamicAuthenticationData(contents.drop(3))
            if (parsed.contents is MappingData) {
                val md = parsed.contents as MappingData
                val pkIFD = Point(ec, md.x, md.y)
                val isOnCurve = pkIFD.isOnTheCurve()
                assertTrue(pkIFD.isOnTheCurve())
                val ss = pkIFD * skIC
                val n = nonce
                val sn = nonce.formatString
                val gen = ec.g * BigInteger(1, n) + ss
                val icESK = eskIC
                val icEPK = gen * icESK
                ifdPK = pkIFD
                sharedSecret = ss
                generator = gen
                epkIC = icEPK
            }
            return@argThat parsed.contents is MappingData
        })).thenAnswer {
            DynamicAuthenticationData(
                "82".toHexArray() + MappingData(
                    0x04.toByte(), pkIC.coordinates,
                ).bytes.drop(1)
            ).bytes + "9000".toHexArray()
        }

        // THIRD

        `when`(mtag.transceive(argThat {
            if (it == null) return@argThat false
            val fs = it.formatString
            if (!fs.startsWith("10860000"))
                return@argThat false
            val contents = it.drop(4)
            val size = contents[0]
            if (size <= 2)
                return@argThat false
            val parsed = DynamicAuthenticationData(contents.drop(3))
            if (parsed.contents is EphemeralPublicKey) {
                val epk = parsed.contents as EphemeralPublicKey
                val ifdEPK = Point(ec, epk.x, epk.y)
                val icESK = eskIC
                epkIFD = ifdEPK
                val ess = ifdEPK * icESK
                val icEPK = epkIC
                eSharedSecret = ess
                ksMAC = kdfAES256mac(eSharedSecret.x.toByteArray())
                ksENC = kdfAES256(eSharedSecret.x.toByteArray())
            }
            return@argThat parsed.contents is EphemeralPublicKey
        })).thenAnswer {
            DynamicAuthenticationData(
                "84".toHexArray() + EphemeralPublicKey(
                    0x04.toByte(), epkIC.coordinates,
                ).bytes.drop(1)
            ).bytes + "9000".toHexArray()
        }


        // FOURTH
        `when`(mtag.transceive(argThat {
            if (it == null) return@argThat false
            val fs = it.formatString
            if (!fs.startsWith("00860000"))
                return@argThat false
            val contents = it.drop(4)
            val size = contents[0]
            if (size <= 2)
                return@argThat false
            val parsed = DynamicAuthenticationData(contents.drop(3))
            if (parsed.contents is AuthenticationToken) {
                val authToken = (parsed.contents as AuthenticationToken).data.formatString
                val icEPK = epkIC
                val inputDataForTifd = MutualAuthenticationInputData(
                    oid = PACEOid("id-PACE-ECDH-GM-AES-CBC-CMAC-256"),
                    ecPoint = EllipticCurvePoint(0x4, icEPK.coordinates)
                ).bytes
                val stIFD = inputDataForTifd.formatString
                val sksMAC = ksMAC.formatString
                val sksENC = ksENC.formatString
                val encryptor = AESmac(ksMAC)
                val verify = encryptor.encrypt(inputDataForTifd).formatString

                if (verify != authToken) {
                    return@argThat false
                }

                val ifdEPK = epkIFD
                val inputDataFortIC = MutualAuthenticationInputData(
                    oid = PACEOid("id-PACE-ECDH-GM-AES-CBC-CMAC-256"),
                    ecPoint = EllipticCurvePoint(0x4, ifdEPK.coordinates)
                ).bytes
                val sInputDataForIC = inputDataFortIC.formatString
                val tokenIC = encryptor.encrypt(inputDataFortIC)
                val stIC = tokenIC.formatString
                tIC = tokenIC
                success = true
            }
            return@argThat parsed.contents is AuthenticationToken
        })).thenAnswer {
            DynamicAuthenticationData(
                "86".toHexArray() + AuthenticationToken(
                    tIC
                ).bytes.drop(1)
            ).bytes + "9000".toHexArray()
        }

        val koinApp = setup_mocked_koinApp(mtag)
        startKoin(koinApp)

        val nfcProcessor = setup_nfc_processor()

        val pTag = mock(Tag::class.java)
        `when`(pTag.techList).thenReturn(arrayOf("android.nfc.tech.IsoDep"))

        nfcProcessor.processTag(pTag)
        advanceUntilIdle()

        verify(mtag, times(6)).transceive(any() ?: ByteArray(1))
        assertNotEquals(ec.g, ifdPK)
        assertNotEquals(ec.g, sharedSecret)
        assertNotEquals(ec.g, generator)
        assertNotEquals(ec.g, epkIC)
        assertNotEquals(ec.g, epkIFD)
        assertNotEquals(ec.g, eSharedSecret)
        assertNotEquals(ifdPK, pkIC)
        assertNotEquals(epkIFD, epkIC)
        assertNotEquals(sharedSecret, eSharedSecret)
        assertTrue(success)
    }


    /**
     * Simplify the creation of NfcProcessor for tests
     */
    private fun setup_nfc_processor(
        callback: ((status: String, index: Int, length: Int, response: Array<Byte>) -> Unit) = {
                message: String, progress: Int, total: Int, response: Array<Byte> ->
            Log.d(DebugTAG, "$message: $progress/$total ($response)")
        }
    ): NfcProcessor {

        val activity = mock(Activity::class.java)
        val adapterMock = mock(NfcAdapter::class.java)
        val lfo = mock(LifecycleOwner::class.java)
        val lf = mock(Lifecycle::class.java)
        `when`(activity.getString(anyInt())).thenReturn("Any string")
        `when`(lfo.lifecycle).thenReturn(lf)

        return NfcProcessor(activity = activity, lfo = lfo, callback = callback, nfcAdapter = adapterMock, coroutineDispatcher = Dispatchers.Main)
    }


    private fun setup_mocked_koinApp(
        mockedTag: IsoDep = mock(IsoDep::class.java)
    ): KoinApplication = runBlocking {

        val nfc = mock(INfcViewModel::class.java)
        `when`(nfc.mrzDocNumber).thenReturn(mutableStateOf("XA0000002"))
        `when`(nfc.mrzBirthDate).thenReturn(mutableStateOf("820821"))
        `when`(nfc.mrzExpiryDate).thenReturn(mutableStateOf("270101"))

        koinApplication {
            modules(
                module {
                    single<ICommunicator> { FakeCommunicator() }
                    factory<INfcProcessor> { params ->
                        NfcProcessor(
                            activity = params.get(),
                            lfo = params.get(),
                            callback = params.get(),
                            nfcAdapter = params.get(),
                        )
                    }
                    single<INfcViewModel> { nfc }
                    single { ConsoleViewModel() }

                    factory { CommScope() }
                    scope<CommScope> {
                        scoped { params -> ChosenAuth(params.get()) }
                        scoped { params -> SecretKeys(ec = params.get()) }
                        scoped { params -> EphemeralSecretKeys(ec = params.get(), generator = params.get()) }
                        scoped { params -> AuthenticationKeys(
                            info = params.get(),
                            sharedSecret = params.get(),
                        ) }
                    }

                    single { NfcTagIsoDep(tag = mockedTag) }
                },
            )
        }
    }

}
