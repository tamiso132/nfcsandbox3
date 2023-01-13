package com.id365.nfcsandbox.communication

import org.koin.core.component.KoinScopeComponent
import org.koin.core.component.createScope
import org.koin.core.scope.Scope

internal class CommScope : KoinScopeComponent {
    override val scope: Scope by lazy { createScope(this) }
}