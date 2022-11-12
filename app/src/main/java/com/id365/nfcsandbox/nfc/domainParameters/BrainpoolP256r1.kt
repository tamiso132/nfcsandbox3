package com.id365.nfcsandbox.nfc.domainParameters

import com.id365.nfcsandbox.toBigInteger
import java.math.BigInteger


class BrainpoolP256r1: EllipticCurve() {
/*    override val p: BigInteger
        get() = "A9FB57DBA1EEA9BC3E660A909D838D726E3BF623D52620282013481D1F6E5377".toBigInteger()
    override val A: BigInteger
        get() = "7D5A0975FC2C3057EEF67530417AFFE7FB8055C126DC5C6CE94A4B44F330B5D9".toBigInteger()
    override val B: BigInteger
        get() = "26DC5C6CE94A4B44F330B5D9BBD77CBF958416295CF7E1CE6BCCDC18FF8C07B6".toBigInteger()
    override val x: BigInteger
        get() = "8BD2AEB9CB7E57CB2C4B482FFC81B7AFB9DE27E1E3BD23C23A4453BD9ACE3262".toBigInteger()
    override val y: BigInteger
        get() = "547EF835C3DAC4FD97F8461A14611DC9C27745132DED8E545C1D54C72F046997".toBigInteger()
    override val q: BigInteger
        get() = "A9FB57DBA1EEA9BC3E660A909D838D718C397AA3B561A6F7901E0E82974856A7".toBigInteger()
    override val h: BigInteger
        get() = BigInteger(byteArrayOf(1))
*/

    override val stdName: String
        get() = "brainpoolp256r1"
}
