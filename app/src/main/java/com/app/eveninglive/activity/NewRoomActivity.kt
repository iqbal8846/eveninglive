package com.app.eveninglive.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.eveninglive.R
import com.app.eveninglive.SessionManager
import com.app.eveninglive.adapter.OthersListAdapter
import com.app.eveninglive.databinding.ActivityNewRoomBinding
import com.app.eveninglive.dilog.CustomDialogClass
import com.app.eveninglive.modelclass.CharmRankingRoot
import com.app.eveninglive.modelclass.RoomRankingRoot
import com.app.eveninglive.retrofit.RetrofitBuilder
import com.bumptech.glide.Glide
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAVideoEntity
import com.stripe.android.customersheet.injection.CustomerSheetViewModelModule_Companion_ContextFactory.context
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.net.URL

class NewRoomActivity : AppCompatActivity() {
    lateinit var binding : ActivityNewRoomBinding
    lateinit var customDialogClass: CustomDialogClass
    lateinit var sessionManager: SessionManager
    var type : String = "room"
    lateinit var othersListAdapter : OthersListAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_new_room)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_new_room)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }

        sessionManager = SessionManager(this)
        binding.rvOtherList.setLayoutManager(LinearLayoutManager(applicationContext))
        othersListAdapter = OthersListAdapter(applicationContext,type)
        val tvRoom = findViewById<TextView>(R.id.tvRoom)
        val tvGit =  findViewById<TextView>(R.id.tvGit)
        val tvCharm = findViewById<TextView>(R.id.tvCharm)
        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
            finish()
        }
        binding.tvRoom.setOnClickListener {
            type = "room"
            othersListAdapter = OthersListAdapter(applicationContext,type)
            binding.ivBg.setImageResource(R.drawable.room_bg1)
            tvRoom.setTextColor(resources.getColor(R.color.yellow))
            tvGit.setTextColor(resources.getColor(R.color.white))
            tvCharm.setTextColor(resources.getColor(R.color.white))
            setTextView(binding.tvDaily)
            getApiCallRoomRanking("daily")
        }
        binding.tvGit.setOnClickListener {
            type = "receiver"
            othersListAdapter = OthersListAdapter(applicationContext,type)
            binding.ivBg.setImageResource(R.drawable.room_bg2)
            tvRoom.setTextColor(resources.getColor(R.color.white))
            tvGit.setTextColor(resources.getColor(R.color.yellow))
            tvCharm.setTextColor(resources.getColor(R.color.white))
            setTextView(binding.tvDaily)
            getApiCallCharmRanking("daily",type)
        }
        binding.tvCharm.setOnClickListener {
            type = "sender"
            othersListAdapter = OthersListAdapter(applicationContext,type)
            binding.ivBg.setImageResource(R.drawable.room_bg3)
            tvRoom.setTextColor(resources.getColor(R.color.white))
            tvGit.setTextColor(resources.getColor(R.color.white))
            tvCharm.setTextColor(resources.getColor(R.color.yellow))
            setTextView(binding.tvDaily)
            getApiCallCharmRanking("daily",type)
        }

        binding.tvDaily.setOnClickListener {
            setTextView(binding.tvDaily)
            if (type=="room"){
                getApiCallRoomRanking("daily")
            }else
                getApiCallCharmRanking("daily",type)
        }

        binding.tvWeekly.setOnClickListener {
            setTextView(binding.tvWeekly)
            if (type=="room"){
                getApiCallRoomRanking("weekly")
            }else
                getApiCallCharmRanking("weekly",type)
        }
        binding.tvMonthly.setOnClickListener {
            setTextView(binding.tvMonthly)
            if (type=="room"){
                getApiCallRoomRanking("monthly")
            }else
                getApiCallCharmRanking("monthly",type)
        }

        customDialogClass = CustomDialogClass(this, R.style.customStyle)
        customDialogClass.setCancelable(false)
        customDialogClass.setCanceledOnTouchOutside(false)
        getApiCallRoomRanking("daily")

        binding.ivUser.setUserImage(sessionManager.user?.image,"",10)
        binding.tvUserName.setText(sessionManager.user?.name)
        binding.tvUserCoins.setText(sessionManager.user?.getrCoin().toString())
    }

    fun setSvgTop1Image(url : String, imageView: SVGAImageView,image : String, name : String, coins : String){
        val parser = SVGAParser(this)
        parser.decodeFromURL(URL("https://admin.cutelive.site/"+url),
            object : SVGAParser.ParseCompletion {
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    imageView.setImageDrawable(SVGADrawable(videoItem))
                    imageView.startAnimation()
                    binding.ivTopUserImg.setUserImage(image,"",10)
                    binding.ivTopUserImg.visibility = View.VISIBLE
                    binding.tvTop1.setText(name)
                    binding.ivTop1Coin.visibility = View.VISIBLE
                    binding.tvTop1Coin.setText(coins)
                }

                override fun onError() {
                    setSvgTop1Image(url,imageView,image,name,coins)
                }
            })
    }
    fun setSvgTop2Image(url : String, imageView: SVGAImageView,image : String, name : String, coins : String){
        val parser = SVGAParser(this)
        parser.decodeFromURL(URL("https://admin.cutelive.site/"+url),
            object : SVGAParser.ParseCompletion {
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    imageView.setImageDrawable(SVGADrawable(videoItem))
                    imageView.startAnimation()
                    binding.tvTop2.setText(name)
                    binding.ivTop2UserImg.setUserImage(image,"",10)
                    binding.tvTop2Coin.setText(coins)
                    binding.ivTop2UserImg.visibility = View.VISIBLE
                    binding.ivTop2Coin.visibility = View.VISIBLE
                }

                override fun onError() {
                    setSvgTop2Image(url,imageView,image,name,coins)
                }
            })
    }
    fun setSvgTop3Image(url : String, imageView: SVGAImageView,image : String, name : String, coins : String){
        val parser = SVGAParser(this)
        parser.decodeFromURL(URL("https://admin.cutelive.site/"+url),
            object : SVGAParser.ParseCompletion {
                override fun onComplete(videoItem: SVGAVideoEntity) {
                    imageView.setImageDrawable(SVGADrawable(videoItem))
                    imageView.startAnimation()
                    binding.tvTop3.setText(name)
                    binding.ivTop3UserImg.setUserImage(image,"",10)
                    binding.tvTop3Coin.setText(coins.toString())
                    binding.ivTop3UserImg.visibility = View.VISIBLE
                    binding.ivTop3Coin.visibility = View.VISIBLE
                }

                override fun onError() {
                    setSvgTop3Image(url,imageView,image,name,coins)
                }
            })
    }

    fun setTextView(textView: TextView){
        binding.tvDaily.setTextColor(resources.getColor(R.color.yellow))
        binding.tvDaily.setBackgroundResource(0)
        binding.tvMonthly.setTextColor(resources.getColor(R.color.yellow))
        binding.tvMonthly.setBackgroundResource(0)
        binding.tvWeekly.setTextColor(resources.getColor(R.color.yellow))
        binding.tvWeekly.setBackgroundResource(0)
        textView.setTextColor(resources.getColor(R.color.black))
        textView.setBackgroundResource(R.drawable.bg_yellow_border_fill_25)

    }

    fun getApiCallRoomRanking(type : String){
        customDialogClass.show()
        clearView()

        val call = RetrofitBuilder.create().getRoomRanking(type)
        call.enqueue(object : Callback<RoomRankingRoot> {

            override fun onResponse(
                call: Call<RoomRankingRoot>,
                response: Response<RoomRankingRoot>
            ) {
                if (response!!.body() != null && response.isSuccessful()) {
                    customDialogClass.dismiss()
                    if (response.body()!!.top1!=null) {
                        setSvgTop1Image(response.body()!!.top1.frame, binding.ivTop1,
                            response.body()!!.top1.room.image,
                            response.body()!!.top1.room.name,
                            response.body()!!.top1.total.toString())

                    }
                    if (response.body()!!.top2!=null) {
                        setSvgTop2Image(response.body()!!.top2.frame,binding.ivTop2,
                            response.body()!!.top2.room.image,
                            response.body()!!.top2.room.name,
                            response.body()!!.top2.total.toString())
                    }
                    if (response.body()!!.top3!=null) {
                        setSvgTop3Image(response.body()!!.top3.frame,binding.ivTop3,
                            response.body()!!.top3.room.image,
                            response.body()!!.top3.room.name,
                            response.body()!!.top3.total.toString())
                    }
                    if (response.body()?.others!=null){
                        othersListAdapter.addDataRoom(response.body()?.others)
                        binding.rvOtherList.adapter = othersListAdapter

                    }
                }
            }
            override fun onFailure(
                call: Call<RoomRankingRoot>,
                t: Throwable
            ) {
                customDialogClass.dismiss()
                Log.d("Throwable",t.message.toString())
            }
        })
    }

    fun getApiCallCharmRanking(type : String,role : String){
        customDialogClass.show()
        clearView()

        val call = RetrofitBuilder.create().getCharmRanking(type,role,sessionManager?.getUser()?.getId())
        call.enqueue(object : Callback<CharmRankingRoot> {

            override fun onResponse(
                call: Call<CharmRankingRoot>,
                response: Response<CharmRankingRoot>
            ) {
                if (response!!.body() != null && response.isSuccessful()) {
                    customDialogClass.dismiss()
                    if (response.body()?.top1!=null && response.body()?.top1?.user!=null) {
                        setSvgTop1Image(response.body()!!.top1.frame, binding.ivTop1,
                            response.body()!!.top1.user.image,
                            response.body()!!.top1.user.name,
                            response.body()!!.top1.total.toString())
                    }
                    if (response.body()?.top2!=null && response.body()?.top2?.user!=null) {
                        setSvgTop2Image(response.body()!!.top2.frame,binding.ivTop2,
                            response.body()!!.top2.user.image,
                            response.body()!!.top2.user.name,
                            response.body()!!.top2.total.toString())

                    }
                    if (response.body()?.top3!=null && response.body()?.top3?.user!=null) {
                        setSvgTop3Image(response.body()!!.top3.frame,binding.ivTop3,
                            response.body()!!.top3.user.image,
                            response.body()!!.top3.user.name,
                            response.body()!!.top3.total.toString())
                    }

                    if (response.body()?.others!=null){
                        othersListAdapter.addDataUser(response.body()?.others)
                        binding.rvOtherList.adapter = othersListAdapter
                    }

                }
            }
            override fun onFailure(
                call: Call<CharmRankingRoot>,
                t: Throwable
            ) {
                customDialogClass.dismiss()
                Log.d("Throwable",t.message.toString())
            }
        })
    }

    private fun clearView(){
        binding.ivTop1.clearAnimation()
        binding.ivTop1.clear()
        binding.ivTopUserImg.visibility = View.INVISIBLE
        binding.ivTop1Coin.visibility = View.INVISIBLE
        binding.tvTop1.setText("")
        binding.tvTop1Coin.setText("")

        binding.ivTop2.clearAnimation()
        binding.ivTop2.clear()
        binding.tvTop2.setText("")
        binding.tvTop2Coin.setText("")
        binding.ivTop2UserImg.visibility = View.INVISIBLE
        binding.ivTop2Coin.visibility = View.INVISIBLE

        binding.ivTop3.clearAnimation()
        binding.ivTop3.clear()
        binding.tvTop3Coin.setText("")
        binding.tvTop3.setText("")
        binding.ivTop3UserImg.visibility = View.INVISIBLE
        binding.ivTop3Coin.visibility = View.INVISIBLE
    }
}
