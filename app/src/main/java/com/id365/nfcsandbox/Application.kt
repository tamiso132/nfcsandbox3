package com.id365.nfcsandbox

import android.app.Application
import com.id365.nfcsandbox.communication.FakeCommunicator
import com.id365.nfcsandbox.communication.ICommunicator
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.NfcProcessor
import com.id365.nfcsandbox.nfc.tags.NfcTagA
import com.id365.nfcsandbox.nfc.tags.NfcTagB
import com.id365.nfcsandbox.nfc.tags.NfcTagIsoDep
import com.id365.nfcsandbox.viewmodel.*
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.dsl.onClose

class NfcSandboxApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NfcSandboxApp)
            modules(appModule)
        }
    }
}

/**
 * Configure singleton models in the Koin context with best-matched input parameters.
 */
internal val appModule = module {
    single<ICommunicator> {
        FakeCommunicator()
    }
    single { ConsoleViewModel() }
    factory<INfcProcessor> { params ->
        NfcProcessor(
            activity = params.get(),
            lfo = params.get(),
            callback = params.get(),
        )
    } onClose {
        it?.close()
    }
    factory { params -> PermissionsViewModel(permission = params.get(), ctx = androidContext()) }
    single<IAlertBoxViewModel> { AlertBoxViewModel() }

    single<INfcViewModel> { params ->
        NfcViewModel(
            activity = params.get(),
            lfo = params.get(),
        )
    }
    single { params -> SecretKeys(spec = params.get()) }
    single { params -> EphemeralSecretKeys(spec = params.get(), generator = params.get()) }
    single { params -> AuthenticationKeys(
        info = params.get(),
        sharedSecret = params.get(),
    ) }
    single { PACEAuthenticationState() }

    factory { params -> NfcTagB(tag = params.get()) }
    factory { params -> NfcTagA(tag = params.get()) }
    factory { params -> NfcTagIsoDep(tag = params.get()) }
}