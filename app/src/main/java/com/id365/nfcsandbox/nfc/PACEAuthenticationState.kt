package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.nodes.PACEInfo
import org.koin.core.component.*
import org.koin.core.scope.Scope

class PACEAuthenticationState: KoinScopeComponent {
    override val scope: Scope by lazy { createScope(this) }

    var auth: PACEInfo? = null
}
