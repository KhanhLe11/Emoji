package com.at1consult.emojibattery.common.extension

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.annotation.StringRes

/** Walks the ContextWrapper chain (e.g. Compose's LocalContext) up to the hosting Activity. */
tailrec fun Context.findActivity(): Activity? =
    this as? Activity
        ?: (this as? ContextWrapper)?.baseContext?.findActivity()

/** [duration] is [Toast.LENGTH_SHORT] or [Toast.LENGTH_LONG]. Call on the main thread. */
fun Context.showToast(message: CharSequence, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

/** [duration] is [Toast.LENGTH_SHORT] or [Toast.LENGTH_LONG]. Call on the main thread. */
fun Context.showToast(@StringRes messageRes: Int, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, messageRes, duration).show()
}

/** Android 13+ already shows its own "copied" confirmation. [label] describes the content to the system. */
fun Context.copyToClipboard(text: CharSequence, label: CharSequence = "") {
    val clipboard = getSystemService(ClipboardManager::class.java) ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
