package com.id365.nfcsandbox

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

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


fun ByteArray.formattedString(): String {
    return joinToString("") {
        String.format("%02X", it)
    }
}