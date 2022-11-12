package com.id365.nfcsandbox.nfc.domainParameters


class StandardizedDomainParameters(
    val id: com.id365.nfcsandbox.nfc.nodes.Integer
) {
    private val value = id.value.toUInt().toInt()

    val ec: EllipticCurve
        get() = when (value) {
            13 -> BrainpoolP256r1()
            16 -> BrainpoolP384r1()
            else -> throw Exception("Unsupported domain parameters")
        }

    companion object {
        enum class sdpEnum(val id: Int) {
            MODP_Group_160bit_Prime_1024(0),
            MODP_Group_224bit_Prime_2048(1),
            MODP_Group_256bit_Prime_2048(2),
            secp192r1(8),
            BrainpoolP192r1(9),
            secp224r1(10),
            BrainpoolP224r1(11),
            secp256r1(12),
            BrainpoolP256r1(13),
            BrainpoolP320r1(14),
            secp384r1(15),
            BrainpoolP384r1(16),
            BrainpoolP512r1(17),
            secp521r1(18),
        }

        val mapToEnum = mapOf(
            0 to sdpEnum.MODP_Group_160bit_Prime_1024,
            1 to sdpEnum.MODP_Group_224bit_Prime_2048,
            2 to sdpEnum.MODP_Group_256bit_Prime_2048,
            8 to sdpEnum.secp192r1,
            9 to sdpEnum.BrainpoolP192r1,
            10 to sdpEnum.secp224r1,
            11 to sdpEnum.BrainpoolP224r1,
            12 to sdpEnum.secp256r1,
            13 to sdpEnum.BrainpoolP256r1,
            14 to sdpEnum.BrainpoolP320r1,
            15 to sdpEnum.secp384r1,
            16 to sdpEnum.BrainpoolP384r1,
            17 to sdpEnum.BrainpoolP512r1,
            18 to sdpEnum.secp521r1,
        )

        val enumMapping = mapOf(
            sdpEnum.MODP_Group_160bit_Prime_1024 to 0,
            sdpEnum.MODP_Group_224bit_Prime_2048 to 1,
            sdpEnum.MODP_Group_256bit_Prime_2048 to 2,
            sdpEnum.secp192r1 to 8,
            sdpEnum.BrainpoolP192r1 to 9,
            sdpEnum.secp224r1 to 10,
            sdpEnum.BrainpoolP224r1 to 11,
            sdpEnum.secp256r1 to 12,
            sdpEnum.BrainpoolP256r1 to 13,
            sdpEnum.BrainpoolP320r1 to 14,
            sdpEnum.secp384r1 to 15,
            sdpEnum.BrainpoolP384r1 to 16,
            sdpEnum.BrainpoolP512r1 to 17,
            sdpEnum.secp521r1 to 18,
        )

        val supportedParameters =
            listOf(BrainpoolP256r1().stdName, BrainpoolP384r1().stdName)
    }
}


