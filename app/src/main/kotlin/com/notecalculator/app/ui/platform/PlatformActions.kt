package com.notecalculator.app.ui.platform

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Android platform integrations for clipboard copy and sharing PNG summary cards.
 */
object PlatformActions {
    fun copyToClipboard(context: Context, label: String, text: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        manager.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareImageCard(context: Context, imageUri: Uri, chooserTitle: String): Boolean {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            clipData = ClipData.newUri(context.contentResolver, chooserTitle, imageUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
