package com.id365.nfcsandbox.nfc

import com.id365.nfcsandbox.nfc.PaceObjectIdentifiers
import com.id365.nfcsandbox.nfc.PaceObjectIdentifiers.Companion.PaceOids
import com.id365.nfcsandbox.nfc.domainParameters.StandardizedDomainParameters.Companion.sdpEnum
import com.id365.nfcsandbox.nfc.nodes.PACEOid

class PaceProcessor(
    val oid: PaceObjectIdentifiers
) {
    val spec: String
    get() = PaceOids[oid]!!

    companion object {
        val mapping = mapOf(
            sdpEnum.BrainpoolP256r1 to "brainpoolp256r1",
            sdpEnum.BrainpoolP256r1 to "brainpoolp256r1",
        )
    }
}