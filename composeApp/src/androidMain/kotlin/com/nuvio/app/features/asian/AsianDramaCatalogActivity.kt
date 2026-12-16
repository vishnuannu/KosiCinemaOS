package com.nuvio.app.features.asian

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

/** Curated series catalogue. Every playlist URL points to a publisher's official YouTube playlist. */
class AsianDramaCatalogActivity : AppCompatActivity() {
    private data class Drama(
        val country: String,
        val title: String,
        val originalTitle: String,
        val episodes: String,
        val synopsis: String,
        val language: String,
        val subtitle: String,
        val playlistUrl: String,
    )

    private val dramas = listOf(
        Drama("Thailand", "Second Chance", "ชีวิตภาคสอง", "19 episodes", "Official one31 full-episode series playlist.", "Thai", "No human English subtitles confirmed; Thai captions may be available.", "https://www.youtube.com/playlist?list=PLXopbKxiivxpvavsACxaY4N7V3Ej-vfCZ"),
        Drama("Thailand", "The Killer ดาวโจร", "เพชฌฆาตดาวโจร", "15 episodes (episode 10 missing)", "Official one31 full-episode playlist; one episode is missing from the playlist.", "Thai", "No human English subtitles confirmed.", "https://www.youtube.com/playlist?list=PLXopbKxiivxpaNotNI66F8EKa2MEXG7C8"),
    )

    private var country = "All"
    private lateinit var list: LinearLayout
    private lateinit var count: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = Color.rgb(12, 10, 20)
        window.navigationBarColor = Color.rgb(12, 10, 20)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
            setBackgroundColor(Color.rgb(12, 10, 20))
        }
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply {
            text = "‹"
            textSize = 34f
            setTextColor(Color.WHITE)
            setPadding(0, 0, dp(16), 0)
            setOnClickListener { finish() }
        })
        header.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(label("ASIAN DRAMA CATALOGUE", 20f, Color.WHITE, true))
            addView(label("Real series • Official episode playlists", 12f, Color.LTGRAY, false))
        })
        root.addView(header)

        val filters = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        listOf("All", "Korea", "China", "Japan", "Thailand").forEach { name ->
            val b = Button(this).apply {
                text = name
                isAllCaps = false
                textSize = 10f
                setTextColor(Color.WHITE)
                background = pill(name == country)
                setPadding(dp(4), 0, dp(4), 0)
                setOnClickListener { country = name; refresh(); for (i in 0 until filters.childCount) (filters.getChildAt(i) as Button).background = pill((filters.getChildAt(i) as Button).text.toString() == country) }
            }
            filters.addView(b, LinearLayout.LayoutParams(0, dp(38), 1f).apply { marginEnd = dp(4) })
        }
        val fp = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)).apply { topMargin = dp(12) }
        root.addView(filters, fp)
        count = label("", 12f, Color.LTGRAY, false)
        root.addView(count)
        val scroll = ScrollView(this)
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(8), 0, dp(16)) }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(label("Episode playlists are hosted by official rights holders on YouTube. Playback, subtitle tracks and regional access are controlled by the publisher.", 11f, Color.GRAY, false))
        setContentView(root)
        refresh()
    }

    private fun refresh() {
        list.removeAllViews()
        val rows = dramas.filter { country == "All" || it.country.equals(country, true) }
        count.text = "${rows.size} verified series playlists currently listed"
        if (rows.isEmpty()) {
            list.addView(label("No verified full-episode playlist has been added for this country yet. We will add titles only after confirming the official publisher and episode list.", 14f, Color.LTGRAY, false).apply { setPadding(dp(12), dp(24), dp(12), dp(24)) })
        }
        rows.forEach { drama ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.rgb(28, 24, 39)); cornerRadius = dp(14).toFloat() }
            }
            val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            top.addView(label(drama.title, 17f, Color.WHITE, true), LinearLayout.LayoutParams(0, -2, 1f))
            top.addView(label(drama.country.uppercase(), 10f, Color.rgb(202, 165, 255), true))
            card.addView(top)
            card.addView(label(drama.originalTitle, 13f, Color.rgb(177, 157, 208), false))
            card.addView(label(drama.episodes, 12f, Color.rgb(202, 165, 255), true).apply { setPadding(0, dp(6), 0, dp(4)) })
            card.addView(label(drama.synopsis, 13f, Color.LTGRAY, false))
            card.addView(label("Audio: ${drama.language}  •  Subtitles: ${drama.subtitle}", 11f, Color.rgb(190, 180, 200), false).apply { setPadding(0, dp(6), 0, dp(8)) })
            card.addView(Button(this).apply {
                text = "View episodes on official YouTube ↗"
                isAllCaps = false
                setTextColor(Color.WHITE)
                background = android.graphics.drawable.GradientDrawable().apply { setColor(Color.rgb(105, 55, 170)); cornerRadius = dp(10).toFloat() }
                setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(drama.playlistUrl))) }
            }, LinearLayout.LayoutParams(-1, dp(44)))
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(10) })
        }
    }

    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }
    private fun pill(selected: Boolean) = android.graphics.drawable.GradientDrawable().apply {
        setColor(if (selected) Color.rgb(116, 66, 190) else Color.rgb(39, 34, 51)); cornerRadius = dp(24).toFloat()
    }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
