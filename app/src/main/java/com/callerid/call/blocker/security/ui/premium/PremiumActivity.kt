package com.callerid.call.blocker.security.ui.premium

import android.content.Context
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
import com.callerid.call.blocker.security.databinding.ActivityPremiumBinding
import com.callerid.call.blocker.security.ui.home.HomeActivity
import com.callerid.call.blocker.security.ui.permission.DefaultAppPermissionActivity
import com.callerid.call.blocker.security.ultil.ads.AdsConfig
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.remoteConfig
import com.nlbn.ads.billing.OnPurchaseListener
import com.nlbn.ads.util.Admob
import kotlin.or

class PremiumActivity : BaseActivity<ActivityPremiumBinding>() {

    override fun setBinding(layoutInflater: LayoutInflater): ActivityPremiumBinding {
        return ActivityPremiumBinding.inflate(layoutInflater)
    }

    override fun initView() {
        binding.tvCost.paintFlags =
            binding.tvCost.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        binding.tvTitle.text = Html.fromHtml(
            getString(
                R.string.string_get_premium
            ),
            Html.FROM_HTML_MODE_LEGACY
        )

        binding.tvFreeDayCost.isSelected = true
        binding.tvDueToday.isSelected = true

        binding.tvTermOfUse.isSelected = true
        binding.tvRestorePurchase.isSelected = true
        binding.tvPrivacyPolicy.isSelected = true


        Admob.getInstance().billingHelper.queryPremiumAccountInfo { sku ->
            Log.d("vtn", "initView: sku: $sku")
            binding.tvCost.text = getString(
                R.string.string_cost_week,
                sku.priceText
            )

            binding.tvDueToday.text = getString(
                R.string.string_due_today,
                sku.currency,
            )

            binding.tvFreeDayCost.text = getString(
                R.string.string_days_free,
                sku.priceText
            )
        }

        binding.imgClose.setOnClickListener {
            if (intent.getStringExtra("open") == "home") {
                finish()
            } else {
                if (checkRoleDialer() && checkDefaultCallerIdApp()) {

                    val intent = Intent(this@PremiumActivity, HomeActivity::class.java)
                    startActivity(
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    )

                } else {
                    startActivity(
                        DefaultAppPermissionActivity.newIntent(
                            this@PremiumActivity,
                            true
                        )
                    )
                    finish()
                }

            }
        }


        binding.tvRestorePurchase.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = "https://play.google.com/store/account/subscriptions".toUri()
            }
            startActivity(intent)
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

        binding.btnStartFreeTrial.setOnClickListener {
            Admob.getInstance().billingHelper
                .requestPremium(this@PremiumActivity, object : OnPurchaseListener {
                    override fun onProductPurchased() {
                        showDialogCongratulationPremium(this@PremiumActivity) {

                            AdsConfig.isSubPremiumSuccess = true

                            if (checkRoleDialer() && checkDefaultCallerIdApp()) {

                                val intent = Intent(this@PremiumActivity, HomeActivity::class.java)
                                startActivity(
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                                )

                            } else {
                                startActivity(
                                    DefaultAppPermissionActivity.newIntent(
                                        this@PremiumActivity,
                                        true
                                    )
                                )
                                finish()
                            }

                        }
                    }

                    override fun onBillingCancel() {
                        println("Billing Cancel")
                    }

                    override fun onBillingError(error: Throwable?) {
                        println("Billing error")
                    }
                })
        }
    }

    private fun showDialogCongratulationPremium(
        context: Context,
        continueFromDialog: ((boolean: Boolean) -> Unit)
    ) {
        val dialog = DialogCongratulationsPremium(context, listenerYes = {
            continueFromDialog.invoke(true)
        })

        dialog.show()
    }

    override fun onBackPressed() {
        if (intent.getStringExtra("open") == "home") {
            finish()
        } else {
        }
    }
}