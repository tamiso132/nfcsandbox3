package com.id365.nfcsandbox.communication

import androidx.compose.runtime.mutableStateOf
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.domainParameters.BrainpoolP256r1
import com.id365.nfcsandbox.nfc.domainParameters.Point
import com.id365.nfcsandbox.nfc.nodes.Integer
import com.id365.nfcsandbox.nfc.nodes.PACEInfo
import com.id365.nfcsandbox.nfc.nodes.PACEOid
import com.id365.nfcsandbox.toHexArray
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.KoinApplication
import org.koin.core.context.GlobalContext.get
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import org.robolectric.RobolectricTestRunner
import org.spongycastle.jce.ECNamedCurveTable
import java.math.BigInteger


@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
internal class FakeCommunicatorTest {

    @After
    fun teardown() {
        stopKoin()
    }

    /**
     * FakeCommunicator does nothing if in state "derp"
     */
    @Test
    fun processNfc(): Unit = runTest {
        startKoin(setup_mocked_koinApp())
        val fake = FakeCommunicator()
        val request = ProcessRequest(state = "derp")
        val response = fake.processNfc(request)
        assertTrue(response.isCompleted)
    }


    /**
     * First request should load EF.CardAccess where PACEInfo stuff resides
     */
    @Test
    fun processNfcInitial(): Unit = runTest {
        startKoin(setup_mocked_koinApp())
        val fake = FakeCommunicator()
        val request = ProcessRequest(state = "")
        val response = fake.processNfc(request)
        assertFalse(response.isCompleted)
        assertEquals(1, response.requests.size)
        assertEquals(ChipRequest("00b1011c009000"), response.requests[0])
    }

    /**
     * Given a PACEInfo with supported domain parameters, next request should be a request to start PACE with the provided config
     * We also query the encrypted nonce while we're at it
     */
    @Test
    fun processNfcSecond(): Unit = runTest {
        startKoin(setup_mocked_koinApp())
        val fake = FakeCommunicator()
        val request = ProcessRequest(
            state = "second", responses = listOf(
                "532A31283012060A04007F0007020204020202010202010D9000".toHexArray().toTypedArray()
            )
        )
        val response = fake.processNfc(request)
        assertFalse(response.isCompleted)
        assertEquals(3, response.requests.size)
        assertEquals(
            ChipRequest("0022C1A40F800A04007F000702020402028301019000"),
            response.requests[0]
        )
        assertEquals(ChipRequest("10860000027c00009000"), response.requests[1])
        val sRequest = response.requests[2].formattedString
        val expected =
            "10860000457C438141047ACF3EFC982EC45565A4B155129EFBC74650DCBFA6362D896FC70262E0C2CC5E544552DCB6725218799115B55C9BAA6D9F6BC3A9618E70C25AF71777A9C4922D009000"
        assertEquals(expected, sRequest)
    }

    /**
     * The encrypted nonce is queried by the terminal
     */
    @Test
    fun processNfcThird(): Unit = runTest {
        startKoin(setup_mocked_koinApp())
        val fake = FakeCommunicator()
        val request = ProcessRequest(
            state = "third", responses = listOf(
                "9000".toHexArray().toTypedArray(), // OK response to initiate PACE
                "7C12801095A3A016522EE98D01E76CB6B98B42C39000".toHexArray()
                    .toTypedArray(), // The encrypted Nonce
                // Mapping data containing the IC's public key
                "7C43824104824FBA91C9CBE26BEF53A0EBE7342A3BF178CEA9F45DE0B70AA601651FBA3F5730D8C879AAA9C9F73991E61B58F4D52EB87A0A0C709A49DC63719363CCD13C549000".toHexArray()
                    .toTypedArray()
            )
        )
        get().get<PACEAuthenticationState>().auth = PACEInfo(
            PACEOid("id-PACE-ECDH-GM-AES-CBC-CMAC-128"),
            version = Integer(2),
            parameterId = Integer(13)
        )
        val ec = ECNamedCurveTable.getParameterSpec("brainpoolp256r1")
        val scope: Scope = get().get<PACEAuthenticationState>().scope
        scope.get<ChosenAuth>(qualifier = named("NfcTransaction"), parameters = {
            parametersOf(
                PACEInfo("060A04007F0007020204020202010202010D".toHexArray())
            )
        })
        val keys: SecretKeys = scope.get(qualifier = named("NfcTransaction"), parameters = { parametersOf(ec) })
        val response = fake.processNfc(request)
        assertFalse(response.isCompleted)
        val sResponse = response.requests[0].formattedString
        val sExpected =
            "10860000457C438341042DB7A64C0355044EC9DF190514C625CBA2CEA48754887122F3A5EF0D5EDD301C3556F3B3B186DF10B857B58F6A7EB80F20BA5DC7BE1D43D9BF850149FBB36462009000"

        assertEquals(sExpected, sResponse)
        assertEquals(
            ChipRequest(sExpected),
            response.requests[0]
        )
    }

    @Test
    fun processNfcFourth(): Unit = runTest {
        startKoin(setup_mocked_koinApp())
        val fake = FakeCommunicator()
        val request = ProcessRequest(
            state = "fourth", responses = listOf(
                "7C438441049E880F842905B8B3181F7AF7CAA9F0EFB743847F44A306D2D28C1D9EC65DF6DB7764B22277A2EDDC3C265A9F018F9CB852E111B768B326904B59A0193776F0949000".toHexArray()
                    .toTypedArray()
            )
        )
        get().get<PACEAuthenticationState>().auth = PACEInfo(
            PACEOid("id-PACE-ECDH-GM-AES-CBC-CMAC-128"),
            version = Integer(2),
            parameterId = Integer(13)
        )

        // setup state vars that are supposed to exist by this point
        val ec = ECNamedCurveTable.getParameterSpec("brainpoolp256r1")
        val scope: Scope = get().get<PACEAuthenticationState>().scope
        scope.get<ChosenAuth>(qualifier = named("NfcTransaction"), parameters = {
            parametersOf(
                PACEInfo("060A04007F0007020204020202010202010D".toHexArray())
            )
        })
        val keys: SecretKeys = scope.get(qualifier = named("NfcTransaction"), parameters = { parametersOf(ec) })
        val curve = BrainpoolP256r1()
        val generator = Point(
            curve,
            x = BigInteger(
                1,
                "8CED63C91426D4F0EB1435E7CB1D74A46723A0AF21C89634F65A9AE87A9265E2".toHexArray()
            ),
            y = BigInteger(
                1,
                "8C879506743F8611AC33645C5B985C80B5F09A0B83407C1B6A4D857AE76FE522".toHexArray()
            )
        )
        get().get<PACEAuthenticationState>().auth =
            PACEInfo("060A04007F0007020204020202010202010D".toHexArray())

        val point = ec.curve.createPoint(
            BigInteger(
                1,
                "8CED63C91426D4F0EB1435E7CB1D74A46723A0AF21C89634F65A9AE87A9265E2".toHexArray()
            ),
            BigInteger(
                1,
                "8C879506743F8611AC33645C5B985C80B5F09A0B83407C1B6A4D857AE76FE522".toHexArray()
            )
        )
        val ephemeralKeys: EphemeralSecretKeys = scope.get(qualifier = named("NfcTransaction"), parameters = { parametersOf(ec, point) })
        //val ephemeralKeys: EphemeralSecretKeys =
        //    get().get(parameters = { parametersOf(curve.stdName, generator) })

        val response = fake.processNfc(request)

        assertFalse(response.isCompleted)
        assertEquals(1, response.requests.size)

        val expectedResponse = "008600000C7C0A8508C2B0BD78D94BA866009000".toHexArray().formatString
        val sResponse = response.requests.first().formattedString

        assertEquals(expectedResponse, sResponse)
    }

    private fun setup_mocked_koinApp(
        seed: String = "7F4EF07B9EA82FD78AD689B38D0BC78CF21F249D953BC46F4C6E19259C010F99",
    ): KoinApplication = runBlocking {

        val nfc = mock(INfcViewModel::class.java)
        `when`(nfc.mrzDocNumber).thenReturn(mutableStateOf("T22000129"))
        `when`(nfc.mrzBirthDate).thenReturn(mutableStateOf("640812"))
        `when`(nfc.mrzExpiryDate).thenReturn(mutableStateOf("101031"))

        koinApplication {
            modules(
                module {
                    factory<INfcProcessor> { mock(INfcProcessor::class.java) }
                    single<INfcViewModel> { nfc }
                    single { ConsoleViewModel() }


                    single { PACEAuthenticationState() }
                    scope<PACEAuthenticationState> {
                        scoped(qualifier = named("NfcTransaction")) { params -> ChosenAuth(params.get()) }
                        scoped(qualifier = named("NfcTransaction")) { params -> SecretKeys(ec = params.get(), seed = seed.toHexArray()) }
                        scoped(qualifier = named("NfcTransaction")) { params -> EphemeralSecretKeys(ec = params.get(), generator = params.get(), seed = "A73FB703AC1436A18E0CFA5ABB3F7BEC7A070E7A6788486BEE230C4A22762595".toHexArray()) }
                        scoped(qualifier = named("NfcTransaction")) { params -> AuthenticationKeys(
                            info = params.get(),
                            sharedSecret = params.get(),
                        ) }
                    }
                },
            )
        }
    }


}