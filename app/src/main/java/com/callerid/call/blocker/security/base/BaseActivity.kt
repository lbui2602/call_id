package com.callerid.call.blocker.security.base

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.viewbinding.ViewBinding
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.nlbn.ads.util.Admob
import com.simplemobiletools.commons.activities.BaseSimpleActivity
import com.simplemobiletools.commons.extensions.baseConfig
import com.simplemobiletools.commons.helpers.MyContextWrapper
import com.simplemobiletools.commons.helpers.SystemUtilCommon
import com.simplemobiletools.commons.helpers.isTiramisuPlus

abstract class BaseActivity<T : ViewBinding> : BaseSimpleActivity() {
    protected lateinit var binding: T
    private var mLoading: View? = null

    var currentApiVersion = 0

    var checkLoadNative = false
    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(getInflatedLayout(layoutInflater))
//        setFullScreen()

        currentApiVersion = Build.VERSION.SDK_INT
        val flags =
            (View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        if (currentApiVersion >= Build.VERSION_CODES.KITKAT) {
            window.decorView.systemUiVisibility = flags
            val decorView = window.decorView
            decorView
                .setOnSystemUiVisibilityChangeListener { visibility ->
                    if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                        decorView.systemUiVisibility = flags
                    }
                }
        }
        super.onCreate(savedInstanceState)
        window.setFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN
        )
        setContentView(getInflatedLayout(layoutInflater))

        initView()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
//        setFullScreen()
    }


    abstract fun setBinding(layoutInflater: LayoutInflater): T

    abstract fun initView()

    private fun getInflatedLayout(inflater: LayoutInflater): View {
        binding = setBinding(inflater)
        return binding.root
    }


    @Suppress("DEPRECATION")
    private fun setFullScreen() {
        window.decorView.systemUiVisibility = (
//                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
//                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                         View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                )
    }

    override fun attachBaseContext(newBase: Context) {
        if (newBase.baseConfig.useEnglish && !isTiramisuPlus()) {
            super.attachBaseContext(MyContextWrapper(newBase).wrap(newBase, "en"))
        } else {
            newBase.let { SystemUtilCommon.getLocalContext(it) }.let { super.attachBaseContext(it) }
        }
    }

    //
    override fun onResume() {
        super.onResume()
        Admob.getInstance().billingHelper.checkPremiumAccount() { isSub ->
            AdsConfig.isSubPremiumSuccess = isSub
        }
//        val windowInsetsController = if (Build.VERSION.SDK_INT >= 30) {
//            ViewCompat.getWindowInsetsController(window.decorView)
//        } else {
//            WindowInsetsControllerCompat(window, binding.root)
//        }
//        if (windowInsetsController == null) {
//            return
//        }
//        windowInsetsController.systemBarsBehavior =
//            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
//        windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
//        windowInsetsController.hide(WindowInsetsCompat.Type.systemGestures())
//        window.decorView.setOnSystemUiVisibilityChangeListener { i: Int ->
//            if (i == 0) {
//                Handler().postDelayed({
//                    val windowInsetsController1 = if (Build.VERSION.SDK_INT >= 30) {
//                        ViewCompat.getWindowInsetsController(window.decorView)
//                    } else {
//                        WindowInsetsControllerCompat(window, binding.root)
//                    }
//                    if (windowInsetsController1 != null) {
//                        windowInsetsController1.hide(WindowInsetsCompat.Type.navigationBars())
//                        windowInsetsController1.hide(WindowInsetsCompat.Type.systemGestures())
//                    }
//                }, 3000)
//            }
//        }

//        val controller = WindowInsetsControllerCompat(window, binding.root)
//        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
//        controller.hide(WindowInsetsCompat.Type.navigationBars())

    }

    override fun getAppIconIDs(): ArrayList<Int> = arrayListOf(R.mipmap.ic_launcher_foreground)
    override fun getAppLauncherName(): String = getString(R.string.app_name)
}