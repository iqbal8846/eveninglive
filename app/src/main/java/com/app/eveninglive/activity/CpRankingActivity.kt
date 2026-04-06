package com.app.eveninglive.activity

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import com.app.eveninglive.R
import com.opensource.svgaplayer.SVGADrawable
import com.opensource.svgaplayer.SVGAParser
import com.opensource.svgaplayer.SVGAImageView
import com.opensource.svgaplayer.SVGAVideoEntity

class CpRankingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cp_ranking)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val ivBottom : ImageView = findViewById<ImageView>(R.id.iv_bottom)
        val lytRankingElements : View = findViewById(R.id.lytRankingElements)
        val svgaRanking : SVGAImageView = findViewById(R.id.svga_ranking)

        findViewById<ImageView>(R.id.ivBack).setOnClickListener {
           finish()
        }
        findViewById<ImageView>(R.id.iv_cp_rank).setOnClickListener {
            ivBottom.setImageResource(R.drawable.cp_ranking_bottom)
            lytRankingElements.visibility = View.VISIBLE
            loadSvga(svgaRanking, "cp_rank_svga.svga")
        }
        findViewById<ImageView>(R.id.iv_cp_wall).setOnClickListener {
            ivBottom.setImageResource(R.drawable.cp_wall_bottom)
            lytRankingElements.visibility = View.GONE
        }
        findViewById<ImageView>(R.id.iv_cp_reward).setOnClickListener {
            ivBottom.setImageResource(R.drawable.cp_reward_bottom)
            lytRankingElements.visibility = View.GONE
        }
    }

    private fun loadSvga(svgaImageView: SVGAImageView, fileName: String) {
        val parser = SVGAParser(this)
        parser.decodeFromAssets(fileName, object : SVGAParser.ParseCompletion {
            override fun onComplete(videoEntity: SVGAVideoEntity) {
                val drawable = SVGADrawable(videoEntity)
                svgaImageView.setImageDrawable(drawable)
                svgaImageView.startAnimation()
            }

            override fun onError() {}
        })
    }
}
