package com.id365.nfcsandbox

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import java.math.BigInteger

internal object CommonUtils {
    /**
     * This adds a new property "DebugTAG" to all Kotlin objects/classes. This makes debugging on
     * android easier, since we can just call e.g. Log.d(DebugTAG, "message") from anywhere and get
     * an appropriately named TAG.
     */
    val Any.DebugTAG: String
        get() = this::class.java.simpleName
}


/**
 * Helper function to get an activity reference from a context.
 */
internal fun Context.getActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.getActivity()
    else -> null
}


fun String.toHexArray(): ByteArray {
    val list = mutableListOf<String>()
    var remainder = this
    while (remainder.isNotEmpty()) {
        val part = remainder.take(2)
        remainder = remainder.drop(2)
        list.add(part)
    }
    return list.map { it.toUByte(radix = 16).toByte() }.toByteArray()
}

fun ByteArray.toBigInteger(): BigInteger = BigInteger(1, this)

fun String.toBigInteger() = toHexArray().toBigInteger()

internal val ByteArray.formatString: String
    get() = joinToString("") { String.format("%02X", it) }

internal val List<Byte>.formatString: String
    get() = toByteArray().formatString

internal val Array<Byte>.formatString: String
    get() = toByteArray().formatString

internal val BigInteger.formatString: String
    get() = toByteArray().dropIf(1){it == 0x0.toByte()}.formatString

internal fun BigInteger.toUByteArray(): ByteArray {
    val ba = toByteArray()
    return if (ba[0] == 0.toByte()) {
        ba.drop(1).toByteArray()
    } else ba
}

fun ByteArray.dropIf(n: Int, predicate: (Byte) -> Boolean): ByteArray {
    var ba = toList()
    for (i in 0..n) {
        if (predicate.invoke(get(i))) ba = drop(1)
    }
    return ba.toByteArray()
}