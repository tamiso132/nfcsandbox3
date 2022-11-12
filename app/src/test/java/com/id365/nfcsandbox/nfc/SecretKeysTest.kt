package com.id365.nfcsandbox.nfc

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner


@RunWith(RobolectricTestRunner::class)
internal class SecretKeysTest {

    @Test
    fun getPublicKey() {
        val secretKeys = SecretKeys("brainpoolp256r1")
    }

    @Test
    fun getParameterSpec() {
    }

    @Test
    fun sharedSecret() {
    }
}