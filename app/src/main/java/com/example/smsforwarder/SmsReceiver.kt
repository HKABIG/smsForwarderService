package com.example.smsforwarder

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.telephony.SmsMessage
import android.widget.Toast
import androidx.core.app.ActivityCompat

class SmsReceiver : BroadcastReceiver() {

    private val forwardNumber = "00000" // TODO: Change this to the number you want to forward to

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "android.provider.Telephony.SMS_RECEIVED") {
            val bundle: Bundle? = intent.extras
            try {
                if (bundle != null) {
                    val pdus = bundle["pdus"] as Array<*>
                    val messages = pdus.mapNotNull {
                        SmsMessage.createFromPdu(it as ByteArray, bundle["format"] as? String)
                    }

                    for (msg in messages) {
                        val body = msg.displayMessageBody
                        val sender = msg.displayOriginatingAddress

//                        if (body.contains("programmer", ignoreCase = true)) {
                            if (ActivityCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.SEND_SMS
                                ) == PackageManager.PERMISSION_GRANTED
                            ) {
                                SmsManager.getDefault()
                                    .sendTextMessage(forwardNumber, null, body, null, null)
                                Toast.makeText(
                                    context,
                                    "Forwarded SMS from $sender",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
//                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
