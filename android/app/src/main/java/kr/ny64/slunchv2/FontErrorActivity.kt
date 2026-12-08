package kr.ny64.slunchv2

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle

/**
 * Shown instead of React Native when the Pretendard font could not be loaded, so the app never
 * draws its screens in a fallback font. Retry loads the font again and opens the app if it works.
 */
class FontErrorActivity : Activity() {

  private var dialog: AlertDialog? = null

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Also covers a process the system restarted straight into this screen, where nothing has tried
    // to load the font yet.
    if (MainApplication.loadPretendard(applicationContext)) {
      openApp()
      return
    }
    val shown =
        AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
            .setTitle(R.string.font_error_title)
            .setMessage(R.string.font_error_message)
            .setCancelable(false)
            // Listener set after show() so a failed retry keeps the dialog open.
            .setPositiveButton(R.string.font_error_retry, null)
            .setNegativeButton(R.string.font_error_close) { _, _ -> finish() }
            .show()
    shown.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
      if (MainApplication.loadPretendard(applicationContext)) {
        openApp()
      } else {
        shown.setMessage(getString(R.string.font_error_retry_failed))
      }
    }
    dialog = shown
  }

  override fun onRestart() {
    super.onRestart()
    // A widget or notification can open MainActivity on top of this screen once storage is freed.
    // When the user comes back here from that working app, there is nothing left to report.
    if (MainApplication.isPretendardLoaded) finish()
  }

  private fun openApp() {
    dialog?.dismiss()
    dialog = null
    // A fresh task, so no stale error screen is left under the app.
    startActivity(
        Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
    finish()
  }

  override fun onDestroy() {
    dialog?.dismiss()
    dialog = null
    super.onDestroy()
  }
}
