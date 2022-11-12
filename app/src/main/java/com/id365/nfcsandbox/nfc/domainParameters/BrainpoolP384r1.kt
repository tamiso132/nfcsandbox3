package com.id365.nfcsandbox.nfc.domainParameters

import com.id365.nfcsandbox.toBigInteger
import java.math.BigInteger


class BrainpoolP384r1: EllipticCurve() {
    override val stdName: String
        get() = "brainpoolp384r1"
}
