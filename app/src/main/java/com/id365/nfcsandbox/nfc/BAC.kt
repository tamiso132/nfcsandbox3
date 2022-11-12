package com.id365.nfcsandbox.nfc

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.formatString
import com.id365.nfcsandbox.toHexArray
import kotlin.random.Random

class BAC(
    val rndIc: ByteArray,
    private val mrzInfo: String
) {

    fun getChallengeResponse(
        rndIfd: ByteArray = Random.nextBytes(8),
        kIfd: ByteArray = Random.nextBytes(16)
    ): ByteArray {

        Log.d(DebugTAG, "rndIc: ${rndIc.formatString}")
        val s = rndIfd + rndIc + kIfd

        Log.d(DebugTAG, "Generating keys from MRZ: $mrzInfo")
        val mrz = mrzInfo.toByteArray()
        val hSha1 = Utils.generateSha1(mrz)
        val kSeed = hSha1.take(16).toByteArray()

        val kEnc = Utils.getEncryptionKey(kSeed)
        val kMac = Utils.getMACcomputationKey(kSeed)

        val eifd = TripleDES(kEnc).encrypt(s)
        val mifd = Hmac(kMac).encrypt(eifd)

        return "0082000028".toHexArray() + eifd + mifd + "289000".toHexArray()
    }

    fun verifyResponse(input: ByteArray): Boolean {
        return false
    }

    companion object {
        fun getSeed(): ByteArray = Random.nextBytes(16)

        val encryptionKeyC = Random.nextBytes(8)
    }
}