package com.id365.nfcsandbox.communication

import com.id365.nfcsandbox.nfc.ProcessRequest
import com.id365.nfcsandbox.nfc.ProcessResponse

/**
 * Interface to describe how the client will communicate with the coordinator service
 */
internal interface ICommunicator {

    /**
     * Upload Nfc data to the frontend
     *
     * @param processRequest: The data to upload
     *
     * @return: List of commands to run on the Nfc tag
     */
    suspend fun processNfc(processRequest: ProcessRequest): ProcessResponse
}
