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
    // Pretendard is loaded in MainActivity, not here: widgets, pushes and WorkManager jobs also
    // start the process and never draw React Native text.
    SoLoader.init(this, OpenSourceMergedSoMapping)
    if (BuildConfig.IS_NEW_ARCHITECTURE_ENABLED) {
      // If you opted-in for the New Architecture, we load the native entry point for this app.
      load()
    }
  }

  companion object {
    private const val TAG = "MainApplication"
    private const val FONT_FAMILY = "pretendard"

    /** True once Pretendard is registered with React Native in this process. */
    @Volatile
    var isPretendardLoaded = false
      private set

    /**
     * Registers the Pretendard family with React Native, unless this process already did. Without
     * it, React Native only looks for assets/fonts/pretendard{,_bold}.ttf and ignores fontWeight.
     * On Android 7 AndroidX first copies the variable font into cacheDir, which fails when internal
     * storage is nearly full.
     *
     * @return true if the family is registered.
     */
    fun loadPretendard(context: Context): Boolean {
      if (isPretendardLoaded) return true
      val manager = ReactFontManager.getInstance()
      val error =
          try {
            manager.addCustomFont(context, FONT_FAMILY, R.font.pretendard)
            if (FONT_FAMILY in manager.customFontFamilies) null
            else IllegalStateException("Pretendard was not registered")
          } catch (e: Exception) {
            e
          }
      if (error != null) Log.e(TAG, "Failed to load the Pretendard font", error)
      isPretendardLoaded = error == null
      return isPretendardLoaded
    }
  }
}
