package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.domainParameters.StandardizedDomainParameters
import com.id365.nfcsandbox.nfc.nodes.PACEInfo
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class PACEAuthenticationState: KoinComponent {
    var auth: PACEInfo? = null
    var keyAgreement: StandardizedDomainParameters? = null
    val secretKeys: SecretKeys by inject()
    val ephemeralSecretKeys: EphemeralSecretKeys by inject()
}