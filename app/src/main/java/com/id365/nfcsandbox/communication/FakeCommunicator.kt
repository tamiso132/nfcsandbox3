package com.id365.nfcsandbox.communication

import android.util.Log
import com.id365.nfcsandbox.CommonUtils.DebugTAG
import com.id365.nfcsandbox.nfc.*
import com.id365.nfcsandbox.nfc.ChipRequest
import com.id365.nfcsandbox.nfc.ProcessRequest
import com.id365.nfcsandbox.nfc.ProcessResponse
import com.id365.nfcsandbox.toHexArray
import com.id365.nfcsandbox.viewmodel.ConsoleViewModel
import com.id365.nfcsandbox.viewmodel.INfcViewModel
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject


internal class FakeCommunicator : ICommunicator, KoinComponent {

    private val consoleViewModel: ConsoleViewModel by inject()
    private val nfcViewModel: INfcViewModel by inject()

    override suspend fun processNfc(processRequest: ProcessRequest): ProcessResponse {
        Log.d(DebugTAG, "$processRequest")

        for (response in processRequest.responses) {
            consoleViewModel.addLine(response.asString())
        }

        val state = mapping[processRequest.state]!!

        var bac: BAC?

        when (state) {
            nfcState.initial -> {

                return ProcessResponse(
                    state = nfcState.second.toString(),
                    requests = listOf(
                        // Select Application LDS1 eMRTD
                        //ChipRequest("00a4040c07a00000024710019000"),
                        // Get Challenge
                        //ChipRequest("00840000089000"),

                        // 00-82-00-00-28-82-16-f3-89-9a-49-5f-b9-c4-c9-21-56-aa-c8-de-0d-cb-95-e5-42-32-5f-b9-a4-bc-1d-af-0f-f0-f4-e9-57-bc-07-16-99-65-c3-d0-38-28-90-00
                        // 00 82 00 00 28 ec c9 67 4c 39 9e 51 34 56 53 9f 6d ec 30 84 94 14 03 4f df 53 23 68 28 1b e2 04 a6 57 e0 ee 9c e7 12 ff a0 25 51 1a 6c 28
                        // Read Binary (EF.SOD) (short ID)
                        // ChipRequest("00b01d009000"),

                        //ChipRequest("00a4020c0221109000"),

                        //ChipRequest("00a4040c07a00000024802009000"),

                        // Read Binary (EF.DIR)
                        //ChipRequest("00b01e009000"),
                        //ChipRequest("00a4000c9000"),
                        // Read Binary (EF.CardAccess) (short ID)
                        //ChipRequest("00b01c00009000"),
                        ChipRequest(
                            apdu = ChipRequest.Apdu(
                                cla = 0x00,
                                ins = 0xb1.toByte(),
                                p1 = 0x01,
                                p2 = 0x1c,
                                le = 0x00,
                            ),
                            sw1 = 0x90.toByte(),
                            sw2 = 0x00,
                        ),
                        // Read EF.DIR
                        ChipRequest(
                            apdu = ChipRequest.Apdu(
                                cla = 0x00,
                                ins = 0xb1.toByte(),
                                p1 = 0x2f,
                                p2 = 0x00,
                                le = 0x00,
                            ),
                            sw1 = 0x90.toByte(),
                            sw2 = 0x00,
                        )

                        // Select EF.CardAccess (full ID)
                        //ChipRequest("00a4020c022f019000"),
                        // Read Binary
                        //ChipRequest("00b000009000"),
                    )
                )
            }
            nfcState.second -> {



                return ProcessResponse(
                    state = nfcState.third.toString(),
                    requests = listOf(
                        ChipRequest("00840000089000")
                    )
                )
            }
            nfcState.third -> {
                val mrzInfo = Mrz(
                    doc = nfcViewModel.mrzDocNumber.value,
                    dob = nfcViewModel.mrzBirthDate.value,
                    doe = nfcViewModel.mrzExpiryDate.value,
                )
                bac = BAC(
                    processRequest.responses[0].dropLast(2).toByteArray(),
                    mrzInfo.toString(),
                )

                return ProcessResponse(
                    state = "${nfcState.derp}",
                    requests = listOf(
                        ChipRequest(bac.getChallengeResponse())
                    ),
                )
            }
            nfcState.derp -> {

                return ProcessResponse(isCompleted = true)
            }
        }
    }

    private fun Array<Byte>.asString(): String {
        var t = ""
        for (b in this) {
            t += String.format("%02X", b)
        }
        return t
    }

    private fun String.toUByte(): UByte {
        val s = takeLast(2)
        return s.toUByte(radix = 16)
    }


    enum class nfcState {
        initial,
        second,
        third,
        derp
    }

    companion object {
        private val mapping = mapOf(
            "" to nfcState.initial,
            "${nfcState.second}" to nfcState.second,
            "${nfcState.third}" to nfcState.third,
            "${nfcState.derp}" to nfcState.derp
        )
    }
}