package com.id365.nfcsandbox.nfc

class Mrz(
    val doc: String,
    val dob: String,
    val doe: String,
) {
    override fun toString(): String {
        return doc + getCheckedNumber(doc) + dob + getCheckedNumber(dob) + doe + getCheckedNumber(doe)
    }

    fun toByteArray(): ByteArray = toString().encodeToByteArray()

    companion object {
        private val weightingNumbers = listOf(7, 3, 1)

        fun getCheckedNumber(input: String): Int {
            val remapped = input.map { numericMapping[it] }
            val weighted = remapped.mapIndexed{index, value ->
                if (value != null) {
                    weightingNumbers[index % weightingNumbers.size] * value
                } else 0
            }
            return weighted.sum() % 10
        }

        private val numericMapping = mapOf(
            '<' to 0,
            '0' to 0,
            '1' to 1,
            '2' to 2,
            '3' to 3,
            '4' to 4,
            '5' to 5,
            '6' to 6,
            '7' to 7,
            '8' to 8,
            '9' to 9,
            'A' to 10,
            'B' to 11,
            'C' to 12,
            'D' to 13,
            'E' to 14,
            'F' to 15,
            'G' to 16,
            'H' to 17,
            'I' to 18,
            'J' to 19,
            'K' to 20,
            'L' to 21,
            'M' to 22,
            'N' to 23,
            'O' to 24,
            'P' to 25,
            'Q' to 26,
            'R' to 27,
            'S' to 28,
            'T' to 29,
            'U' to 30,
            'V' to 31,
            'W' to 32,
            'X' to 33,
            'Y' to 34,
            'Z' to 35
        )
    }
}