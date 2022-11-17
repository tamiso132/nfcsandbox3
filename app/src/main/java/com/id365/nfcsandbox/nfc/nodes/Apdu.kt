package com.id365.nfcsandbox.nfc.nodes

class Apdu(val input: ByteArray) {
    val cla: Byte
    get() = input[0]

    val ins: Byte
    get() = input[1]

    val p1: Byte
    get() = input[2]

    val p2: Byte
    get() = input[3]

    val lc: Byte
    get() = input[4]

    val data: ITag
    get() = DynamicAuthenticationData(input.drop(5).take(lc.toInt()).toByteArray())

    val le: Byte
    get() = input.drop(5).drop(lc.toInt())[0]
}