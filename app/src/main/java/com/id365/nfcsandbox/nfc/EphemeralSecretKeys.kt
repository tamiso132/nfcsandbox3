package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.domainParameters.Point
import kotlin.random.Random

class EphemeralSecretKeys(
    private val spec: String,
    generator: Point,
    seed: ByteArray = Random.nextBytes(32)
) : SecretKeys(spec = spec, generator = generator, seed = seed) {

    /**
     * Only the X coordinate of the shared secret is used in KDF
     */
    override val sharedSecretBytes: ByteArray
        get() = sharedSecret.x.toByteArray()
}