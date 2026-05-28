package com.callerid.call.blocker.security.ui.premium

import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.os.Bundle
import android.text.Html
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.callerid.call.blocker.security.R
import com.callerid.call.blocker.security.base.BaseActivity
import com.callerid.call.blocker.security.databinding.ActivitySubSuccessfullyBinding
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.nlbn.ads.util.Admob
import kotlin.or

class SubSuccessfullyActivity : BaseActivity<ActivitySubSuccessfullyBinding>() {

    override fun setBinding(layoutInflater: LayoutInflater): ActivitySubSuccessfullyBinding {
        return ActivitySubSuccessfullyBinding.inflate(layoutInflater)
    }

    override fun initView() {
//        binding.tvTermOfUse.paintFlags = binding.tvTermOfUse.paintFlags or Paint.UNDERLINE_TEXT_FLAG
//        binding.tvPrivacyPolicy.paintFlags =
//            binding.tvPrivacyPolicy.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        binding.tvTitle.isSelected = true

        binding.tvTitle.text = Html.fromHtml(
            getString(
                R.string.string_welcome_to_premium
            ),
            Html.FROM_HTML_MODE_LEGACY
        )

        Admob.getInstance().billingHelper.queryPremiumAccountInfo { sku ->
            Log.d("vtn", "initView: sku: ${sku.priceText}")
            binding.tvFreeDayCost.text = getString(
                R.string.string_you_are_using_the_week_package,
                sku.priceText
            )
        }

        binding.tvTermOfUse.setOnClickListener {
            val term = Firebase.remoteConfig.getString("term_app446y")
            if (term != "") {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(term)
                )
                startActivity(intent)
            }
        }

        binding.tvPrivacyPolicy.setOnClickListener {
            val policy = Firebase.remoteConfig.getString("link_policy")
            if (policy != "") {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(policy)
                )
                startActivity(intent)
            }
        }

        binding.btnGoToHome.setOnClickListener {

            if (checkRoleDialer() && checkDefaultCallerIdApp()) {

                val intent = Intent(this@SubSuccessfullyActivity, HomeActivity::class.java)
                intent.putExtra("isSub", true)
                startActivity(
                    intent
                )
                finishAffinity()

            } else {
                startActivity(
                    DefaultAppPermissionActivity.newIntent(
                        this@SubSuccessfullyActivity,
                        true
                    )
                )
                finish()
            }

//            val bundle = Bundle()
//            bundle.putBoolean("isSub", true)
//            startActivity(Intent(this@SubSuccessfullyActivity, HomeActivity::class.java))
//            finishAffinity()
        }

        binding.imgBack.setOnClickListener {
            onBackPressed()
        }

        binding.btnManageSub.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "https://play.google.com/store/account/subscriptions".toUri()
            }
            startActivity(intent)
        }
    }
}