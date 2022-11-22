package com.id365.nfcsandbox.nfc

import org.spongycastle.jce.spec.ECNamedCurveParameterSpec
import org.spongycastle.math.ec.ECPoint
import kotlin.random.Random

class EphemeralSecretKeys(
    ec: ECNamedCurveParameterSpec,
    generator: ECPoint,
    seed: ByteArray = Random.nextBytes(32)
) : SecretKeys(ec = ec, generator = generator, seed = seed)
