package kr.ny64.slunchv2

import android.content.Intent
import android.os.Bundle
import com.facebook.react.ReactActivity
import com.facebook.react.ReactActivityDelegate
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.fabricEnabled
import com.facebook.react.defaults.DefaultReactActivityDelegate
import com.splashview.SplashView

class MainActivity : ReactActivity() {

  /**
   * Returns the name of the main component registered from JavaScript. This is used to schedule
   * rendering of the component.
   */
  override fun getMainComponentName(): String = "slunchv2"

  override fun onCreate(savedInstanceState: Bundle?) {
    // Loads the font on the first launch in this process. The process often outlives the error
    // screen, so a reopened app tries again.
    if (!MainApplication.loadPretendard(applicationContext)) {
      // The delegate below skips loadApp, so React Native never starts. Finishing here skips
      // onResume, so the React host only sees onCreate and onDestroy.
      super.onCreate(null)
      startActivity(
          Intent(this, FontErrorActivity::class.java)
              .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
      finish()
      return
    }
    SplashView.showSplashView(this) // Show the splash screen
    super.onCreate(null)
  }

  override fun onBackPressed() {
    // Let React Native handle back press
    super.onBackPressed()
  }

  override fun finish() {
    // Override exit animation before calling super.finish()
    overridePendingTransition(0, 0)
    super.finish()
  }

  /**
   * Returns the instance of the [ReactActivityDelegate]. We use [DefaultReactActivityDelegate]
   * which allows you to enable New Architecture with a single boolean flags [fabricEnabled]
   */
  override fun createReactActivityDelegate(): ReactActivityDelegate =
      object : DefaultReactActivityDelegate(this, mainComponentName, fabricEnabled) {
        override fun loadApp(appKey: String?) {
          if (MainApplication.isPretendardLoaded) super.loadApp(appKey)
        }
      }
}
