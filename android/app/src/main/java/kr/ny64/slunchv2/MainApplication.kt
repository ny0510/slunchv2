package kr.ny64.slunchv2

import android.app.Application
import android.content.Context
import android.util.Log
import com.facebook.react.PackageList
import com.facebook.react.ReactApplication
import com.facebook.react.ReactHost
import com.facebook.react.common.assets.ReactFontManager
import kr.ny64.slunchv2.widget.bridge.WidgetBridgePackage
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.load
import com.facebook.react.defaults.DefaultReactHost.getDefaultReactHost
import com.facebook.react.soloader.OpenSourceMergedSoMapping
import com.facebook.soloader.SoLoader

class MainApplication : Application(), ReactApplication {

  override val reactHost: ReactHost by lazy {
    getDefaultReactHost(
        context = applicationContext,
        packageList =
            PackageList(this).packages.apply {
              // Packages that cannot be autolinked yet can be added manually here, for example:
              add(WidgetBridgePackage())
            },
        jsMainModulePath = "index",
        useDevSupport = BuildConfig.DEBUG,
    )
  }

  override fun onCreate() {
    super.onCreate()
    // Without this, React Native only looks for assets/fonts/pretendard{,_bold}.ttf and ignores fontWeight.
    // A failure must not crash the process: widgets, pushes and WorkManager jobs also start here.
    // MainActivity shows FontErrorActivity instead of React Native while fontLoadError is set.
    loadPretendard(this)
    SoLoader.init(this, OpenSourceMergedSoMapping)
    if (BuildConfig.IS_NEW_ARCHITECTURE_ENABLED) {
      // If you opted-in for the New Architecture, we load the native entry point for this app.
      load()
    }
  }

  companion object {
    private const val TAG = "MainApplication"
    private const val FONT_FAMILY = "pretendard"

    /** The error from the last failed attempt to register Pretendard, or null once it is registered. */
    @Volatile
    var fontLoadError: Throwable? = null
      private set

    /**
     * Registers the Pretendard family with React Native. On Android 7 AndroidX first copies the
     * variable font into cacheDir, which fails when internal storage is nearly full.
     *
     * @return true if the family is registered.
     */
    fun loadPretendard(context: Context): Boolean {
      val manager = ReactFontManager.getInstance()
      fontLoadError =
          try {
            manager.addCustomFont(context, FONT_FAMILY, R.font.pretendard)
            if (FONT_FAMILY in manager.customFontFamilies) null
            else IllegalStateException("Pretendard was not registered")
          } catch (e: Exception) {
            e
          }
      fontLoadError?.let { Log.e(TAG, "Failed to load the Pretendard font", it) }
      return fontLoadError == null
    }
  }
}
