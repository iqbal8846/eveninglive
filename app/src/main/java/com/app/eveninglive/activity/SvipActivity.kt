package com.app.eveninglive.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import com.app.eveninglive.R
import com.app.eveninglive.SessionManager
import com.app.eveninglive.databinding.ActivitySvipBinding
import com.app.eveninglive.dilog.CustomDialogClass
import com.app.eveninglive.modelclass.SVipPlanRoot
import com.app.eveninglive.modelclass.SVipPlanRoot.SVipPlanItem
import com.app.eveninglive.retrofit.RetrofitBuilder
import com.app.eveninglive.retrofit.UserApiCall
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.URL

class SvipActivity : AppCompatActivity() {
    lateinit var binding : ActivitySvipBinding
    var userApiCall: UserApiCall? = null
    var sessionManager: SessionManager? = null
    var svipList: MutableList<SVipPlanItem> = ArrayList<SVipPlanItem>()

    var svipItem = SVipPlanItem()
    lateinit var customDialogClass: CustomDialogClass

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_svip)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_svip)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        customDialogClass = CustomDialogClass(this, R.style.customStyle)
        customDialogClass.setCancelable(false)
        customDialogClass.setCanceledOnTouchOutside(false)
        customDialogClass.show()
        binding.backBtn.setOnClickListener { 
            finish()
        }

        userApiCall = UserApiCall(this)
        sessionManager = SessionManager(this)
        val call = RetrofitBuilder.create().getSVipList(sessionManager?.getUser()?.getId())
        call.enqueue(object : Callback<SVipPlanRoot> {

            override fun onResponse(
                call: Call<SVipPlanRoot>,
                response: Response<SVipPlanRoot>
            ) {
                if (response!!.body() != null && response.isSuccessful()) {
                    customDialogClass.dismiss()
                    svipList = response.body()!!.vipPlan
                    svipItem = svipList.get(0)
                    setVipVisibility()
                    setData(svipList.get(0))


                }
            }

            override fun onFailure(
                call: Call<SVipPlanRoot>,
                t: Throwable
            ) {
                Log.d("Throwable",t.message.toString())
            }
        })
        vipSelectListner()
    }

    fun setData(sVipPlanItem: SVipPlanItem){
        binding.ivBorderSvg.clearAnimation()
        binding.ivFramSvg.clearAnimation()
        binding.ivBadge.clearAnimation()
        binding.ivBorderSvg.clear()
        binding.ivFramSvg.clear()
        binding.ivBadge.clear()

        Glide.with(applicationContext)
            .load("https://admin.cutelive.site/" + sVipPlanItem.getmsgBox())
            .into(binding.ivBox)
        setSvgImage(sVipPlanItem.frame, binding.ivFramSvg)
        setSvgImage(sVipPlanItem.badge, binding.ivBadge)
        setSvgImage(sVipPlanItem.getborderFinal(), binding.ivBorderSvg)
        setSvgImage(sVipPlanItem.getentryEffect(), binding.ivEntrySvg)
        Glide.with(applicationContext)
            .load("https://admin.cutelive.site/" + sVipPlanItem.getroomBg())
            .into(binding.ivFramSvgBg)
        binding.tvVipName.setText(sVipPlanItem.name)
        binding.tvValidity.setText(""+ sVipPlanItem.getdiamond()+" / "+sVipPlanItem.validity+" "+sVipPlanItem.getvalidityType())
        binding.btnpurchase.setImageResource(R.drawable.purchase_btn)

        if (sVipPlanItem.getisPurchase()) binding.btnpurchase.setImageResource(R.drawable.select_btn)
        if (sVipPlanItem.getisSelected()) binding.btnpurchase.setImageResource(R.drawable.selected_btn)
    }

    fun setSvgImage(url : String, imageView: SVGAImageView){
        val parser = SVGAParser(this)
        parser.decodeFromURL(URL("https://admin.cutelive.site/"+url),
            object : SVGAParser.ParseCompletion {
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    imageView.setImageDrawable(SVGADrawable(videoItem))
                    imageView.startAnimation()
                }

                override fun onError() {
                    setSvgImage(url,imageView)
//                    Toast.makeText(this@SvipActivity, "Failed to load animation", Toast.LENGTH_SHORT).show()
                }
            })
    }

    fun vipSelectListner(){
        binding.tvVip1.setOnClickListener{
            svipItem = svipList.get(0)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip1)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip1)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip1)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip1))
            setData(svipList.get(0))
            setVipTextColor(binding.tvVip1)
        }
        binding.tvVip2.setOnClickListener{
            svipItem = svipList.get(1)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip2)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip2)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip2)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip2))
            setData(svipList.get(1))
            setVipTextColor(binding.tvVip2)
        }
        binding.tvVip3.setOnClickListener{
            svipItem = svipList.get(2)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip3)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip3)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip3)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip3))
            setData(svipList.get(2))
            setVipTextColor(binding.tvVip3)
        }
        binding.tvVip4.setOnClickListener{
            svipItem = svipList.get(3)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip4)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip4)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip4)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip4))
            setData(svipList.get(3))
            setVipTextColor(binding.tvVip4)
        }
        binding.tvVip5.setOnClickListener{
            svipItem = svipList.get(4)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip5)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip5)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip5)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip5))
            setData(svipList.get(4))
            setVipTextColor(binding.tvVip5)
        }
        binding.tvVip6.setOnClickListener{
            svipItem = svipList.get(5)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip6)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip6)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip6)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip6))
            setData(svipList.get(5))
            setVipTextColor(binding.tvVip6)
        }
        binding.tvVip7.setOnClickListener{
            svipItem = svipList.get(6)
            binding.ivNobel.setImageResource(R.drawable.nb_id_vip7)
            binding.ivPrivVip.setImageResource(R.drawable.pr_vip7)
            binding.ivExcPv.setImageResource(R.drawable.ex_pv_vip7)
            binding.ivPrivVip.setBackgroundColor(getColor(R.color.pr_vip7))
            setData(svipList.get(6))
            setVipTextColor(binding.tvVip7)
        }

        binding.btnpurchase.setOnClickListener {
            if (!svipItem.getisPurchase()) {
                svgPurchase(svipItem.id)
                customDialogClass.show()
            } else {
                // Modified: Allow toggling selection (unselect if already selected)
                svgSelect(svipItem.id, !svipItem.getisSelected())
                customDialogClass.show()
            }
        }
    }

    fun setVipVisibility(){
        if (svipList.size==6)
            binding.tvVip7.visibility = View.GONE
        else if (svipList.size==5) {
            binding.tvVip7.visibility = View.GONE
            binding.tvVip6.visibility = View.GONE
        }
        else if (svipList.size==4) {
            binding.tvVip7.visibility = View.GONE
            binding.tvVip6.visibility = View.GONE
            binding.tvVip5.visibility = View.GONE
        }
        else if (svipList.size==3) {
            binding.tvVip7.visibility = View.GONE
            binding.tvVip6.visibility = View.GONE
            binding.tvVip5.visibility = View.GONE
            binding.tvVip4.visibility = View.GONE
        }
        else if (svipList.size==2) {
            binding.tvVip7.visibility = View.GONE
            binding.tvVip6.visibility = View.GONE
            binding.tvVip5.visibility = View.GONE
            binding.tvVip4.visibility = View.GONE
            binding.tvVip3.visibility = View.GONE
        }
        else if (svipList.size==1) {
            binding.tvVip7.visibility = View.GONE
            binding.tvVip6.visibility = View.GONE
            binding.tvVip5.visibility = View.GONE
            binding.tvVip4.visibility = View.GONE
            binding.tvVip3.visibility = View.GONE
            binding.tvVip2.visibility = View.GONE
        }
    }

    fun setVipTextColor(tv : TextView){
        binding.tvVip1.setTextColor(getColor(R.color.white))
        binding.tvVip2.setTextColor(getColor(R.color.white))
        binding.tvVip3.setTextColor(getColor(R.color.white))
        binding.tvVip4.setTextColor(getColor(R.color.white))
        binding.tvVip5.setTextColor(getColor(R.color.white))
        binding.tvVip6.setTextColor(getColor(R.color.white))
        binding.tvVip7.setTextColor(getColor(R.color.white))
        tv.setTextColor(getColor(R.color.black))
    }


    fun svgPurchase(id: String) {
        val jsonObject = JsonObject()
        jsonObject.addProperty("userId", sessionManager!!.getUser().getId())
        jsonObject.addProperty("Id", id)
        val call = RetrofitBuilder.create().svipPurchase(jsonObject)
        call.enqueue(object : Callback<SVipPlanRoot?> {
            override fun onResponse(
                call: Call<SVipPlanRoot?>,
                response: Response<SVipPlanRoot?>
            ) {
                customDialogClass.dismiss()
                Log.d("SvipActivity", "svgPurchase status: ${response.code()}")
                if (response.isSuccessful) {
                    Toast.makeText(applicationContext, response.body()?.message ?: response.message(), Toast.LENGTH_LONG).show()
                    recreate()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SvipActivity", "svgPurchase error body: $errorBody")
                    try {
                        val jsonObject = Gson().fromJson(errorBody, JsonObject::class.java)
                        val message = jsonObject.get("message").asString
                        Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(applicationContext, response.message(), Toast.LENGTH_LONG).show()
                    }
                }
            }

            override fun onFailure(
                call: Call<SVipPlanRoot?>,
                t: Throwable
            ) {
                customDialogClass.dismiss()
                Toast.makeText(applicationContext,t.message, Toast.LENGTH_LONG).show()
            }
        })
    }
    fun svgSelect(id: String, isSelect: Boolean) {
        val jsonObject = JsonObject()
        jsonObject.addProperty("userId", sessionManager!!.getUser().getId())
        jsonObject.addProperty("Id", id)
        jsonObject.addProperty("selectType", isSelect)
        val call = RetrofitBuilder.create().svipSelect(jsonObject)
        call.enqueue(object : Callback<SVipPlanRoot?> {
            override fun onResponse(
                call: Call<SVipPlanRoot?>,
                response: Response<SVipPlanRoot?>
            ) {
                customDialogClass.dismiss()
                Log.d("SvipActivity", "svgSelect status: ${response.code()}")
                if (response.isSuccessful) {
                    Toast.makeText(applicationContext, response.body()?.message ?: response.message(), Toast.LENGTH_LONG).show()
                    recreate()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("SvipActivity", "svgSelect error body: $errorBody")
                    try {
                        val jsonObject = Gson().fromJson(errorBody, JsonObject::class.java)
                        val message = jsonObject.get("message").asString
                        Toast.makeText(applicationContext, message, Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(applicationContext, response.message(), Toast.LENGTH_LONG).show()
                    }
                }
            }

            override fun onFailure(
                call: Call<SVipPlanRoot?>,
                t: Throwable
            ) {
                customDialogClass.dismiss()
                Toast.makeText(applicationContext,t.message, Toast.LENGTH_LONG).show()
            }
        })
    }
}
