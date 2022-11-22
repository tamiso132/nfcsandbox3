package com.id365.nfcsandbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.koin.core.KoinApplication
import org.koin.core.component.KoinScopeComponent
import org.koin.core.component.createScope
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.core.scope.get
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.java.KoinJavaComponent.getKoin

class KoinScopeTests {


    @Test
    fun testKoinScope() {
        val koinApp = setupKoinApp()
        startKoin(koinApp)

        val scope = getKoin().createScope<Derp>("bill")
        val derp: Derp = scope.get()
        val sderp = derp.toString()
        val h: Herp = scope.get()

        val s = derp.doSomethingFun()
        val s2 = derp.doSomethingFun()
        assertEquals(s, s2)
        //scope.close()

        val scope2 = getKoin().createScope<Derp>("jeff")
        val d2: Derp = scope2.get()
        val sd2 = d2.toString()
        val s3 = d2.doSomethingFun()
        assertNotEquals(sderp, sd2)
        assertNotEquals(s, s3)

        val scope3 = getKoin().getOrCreateScope<Derp>("bill")
        val d3: Derp = scope3.get()
        val sd3 = d3.toString()
        val herp = d3.doSomethingFun()
        val h3: Herp = scope3.get()
        assertNotEquals(sd3, sd2)
        assertEquals(scope, scope3)
        assertEquals(h, h3)
        assertEquals(scope.id, scope3.id)
    }

    private fun setupKoinApp(): KoinApplication {
        return koinApplication {
            modules(
                module {
                    factory { Derp() }
                    scope<Derp> {
                        scoped { Herp() }
                    }
                },
            )
        }
    }
}

class Derp : KoinScopeComponent {
    override val scope: Scope by lazy { createScope(this) }

    val herp: Herp by inject()

    fun doSomethingFun(): String {
        return herp.toString()
    }

    fun close() {
        scope.close()
    }
}

class Herp