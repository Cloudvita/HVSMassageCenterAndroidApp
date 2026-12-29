package com.hanumanvyayamshala.satyamassage.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.hanumanvyayamshala.satyamassage.model.PractitionerInfo

/** Outgoing intents to reach the practitioner. */
object PractitionerContact {

    /** Opens WhatsApp chat with the message pre-filled; falls back to the share sheet. */
    fun sendWhatsApp(context: Context, message: String) {
        val uri = Uri.parse(
            "https://wa.me/${PractitionerInfo.WHATSAPP_NUMBER}?text=${Uri.encode(message)}"
        )
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            shareText(context, message)
        }
    }

    /** Opens the dialer pre-filled (user taps Call). Needs no permission. */
    fun dial(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${PractitionerInfo.PHONE_NUMBER}"))
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No phone app found on this device", Toast.LENGTH_LONG).show()
        }
    }

    fun shareText(context: Context, message: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        try {
            context.startActivity(Intent.createChooser(send, "Send booking via"))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to share", Toast.LENGTH_LONG).show()
        }
    }
}
