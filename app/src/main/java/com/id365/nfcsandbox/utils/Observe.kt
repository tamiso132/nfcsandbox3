package com.id365.nfcsandbox.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.lifecycle.MutableLiveData


/**
 * Helper function to help improve readability when using
 * MutableLiveData<Boolean> inside composable functions
 */
@Composable
internal fun <T> observe(
    data: MutableLiveData<T>?,
    initial: T
): T {
    return data?.observeAsState(initial)?.value ?: initial
}

