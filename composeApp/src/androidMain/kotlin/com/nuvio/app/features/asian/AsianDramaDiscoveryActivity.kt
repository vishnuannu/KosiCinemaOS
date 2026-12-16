package com.nuvio.app.features.asian

import android.content.Intent
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

/**
 * Curated directory of official Asian-drama publishers.
 * Channel links are opened at the source; this screen does not scrape or rehost streams.
 */
class AsianDramaDiscoveryActivity : AppCompatActivity() {
    private data class Channel(
        val country: String,
        val name: String,
        val handle: String,
        val description: String,
        val url: String,
        val note: String,
    )

    private val channels = listOf(
        Channel("Korea", "KBS Drama", "@KBSdrama", "Official KBS broadcaster drama channel.", "https://www.youtube.com/@KBSdrama", "Episodes, clips and highlights; availability varies."),
        Channel("Korea", "Korean Film Archive", "@KoreanFilm", "Korean classic films from the national film archive.", "https://www.youtube.com/@KoreanFilm", "Classic films, not a current-series catalogue."),
        Channel("China", "iQIYI", "@iQIYIofficial", "Official iQIYI channel for Asian dramas and short dramas.", "https://www.youtube.com/@iQIYIofficial", "Some full episodes are free; others require the iQIYI app or membership."),
        Channel("China", "China Huace TV", "@huace", "Verified official drama publisher and production company channel.", "https://www.youtube.com/@huace", "Full episodes and playlists; subtitles vary by title."),
        Channel("China", "WeTV English", "@WeTVEnglish", "Tencent Video's international channel.", "https://www.youtube.com/@WeTVEnglish", "Selected episodes and clips; regional restrictions may apply."),
        Channel("China", "YOUKU English", "@youkuenglish", "Official international channel for YOUKU dramas.", "https://www.youtube.com/@youkuenglish", "Some first episodes free; later episodes may be members-only."),
        Channel("China", "Croton MEGA HIT", "@CrotonMEGAHIT", "Official Chinese drama publisher channel.", "https://www.youtube.com/@CrotonMEGAHIT", "Full episodes and subtitles vary by series."),
        Channel("Japan", "DRAMA JAPAN", "@DRAMAJAPAN", "Official licensed Japanese drama channel by SPO Entertainment.", "https://www.youtube.com/@DRAMAJAPAN", "Selected licensed series; catalogue and availability change."),
        Channel("Japan", "TV TOKYO Worldwide", "@tvtokyoww8950", "TV TOKYO's official channel for drama and anime.", "https://www.youtube.com/@tvtokyoww8950", "Original launch targeted Indonesia and Malaysia; India access may vary."),
        Channel("Thailand", "GMMTV", "@GMMTV", "Official Thai studio channel with selected full drama episodes.", "https://www.youtube.com/@GMMTV", "Often publishes episodes in parts with English subtitles."),
        Channel("Thailand", "one31", "@one31", "Official Thai broadcaster channel with drama playlists.", "https://www.youtube.com/@one31", "Full-episode playlists may have missing episodes or region limits."),
        Channel("Thailand", "Mandee Channel", "@MandeeWork", "Official Thai production channel.", "https://www.youtube.com/@MandeeChannel", "Selected series and episodes; verify playlist completeness."),
    )

    private var selectedCountry = "All"
    private var query = ""
    private lateinit var listContainer: LinearLayout
    private lateinit var countLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = Color.rgb(12, 10, 20)
        window.navigationBarColor = Color.rgb(12, 10, 20)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 10, 20))
            setPadding(dp(18), dp(14), dp(18), dp(12))
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val back = text("‹", 34f, Color.WHITE, true).apply {
            setPadding(dp(4), 0, dp(18), 0)
            setOnClickListener { finish() }
        }
        top.addView(back)
        top.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("ASIAN DRAMA", 22f, Color.WHITE, true))
            addView(text("Official channels • Free & licensed sources", 12f, Color.LTGRAY, false))
        }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        root.addView(top)

        val catalogueButton = Button(this).apply {
            text = "Browse real dramas & episodes"
            isAllCaps = false
            setTextColor(Color.WHITE)
            background = rounded(Color.rgb(105, 55, 170), dp(10))
            setOnClickListener { startActivity(Intent(this@AsianDramaDiscoveryActivity, AsianDramaCatalogActivity::class.java)) }
        }
        val catalogueParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44))
        catalogueParams.topMargin = dp(12)
        root.addView(catalogueButton, catalogueParams)

        val search = EditText(this).apply {
            hint = "Search country or channel..."
            setSingleLine(true)
            textSize = 15f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = rounded(Color.rgb(32, 28, 43), dp(12))
            addTextChangedListener(SimpleTextWatcher { query = it; renderChannels() })
        }
        val searchParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(48))
        searchParams.topMargin = dp(16)
        root.addView(search, searchParams)

        val countryRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        listOf("All", "Korea", "China", "Japan", "Thailand").forEach { country ->
            val button = Button(this).apply {
                text = country
                textSize = 11f
                isAllCaps = false
                setTextColor(Color.WHITE)
                background = rounded(if (country == selectedCountry) Color.rgb(116, 66, 190) else Color.rgb(39, 34, 51), dp(20))
                setPadding(dp(8), 0, dp(8), 0)
                setOnClickListener {
                    selectedCountry = country
                    for (i in 0 until countryRow.childCount) {
                        val child = countryRow.getChildAt(i) as Button
                        child.background = rounded(
                            if (child.text.toString() == selectedCountry) Color.rgb(116, 66, 190) else Color.rgb(39, 34, 51),
                            dp(20),
                        )
                    }
                    renderChannels()
                }
            }
            countryRow.addView(button, LinearLayout.LayoutParams(0, dp(38), 1f).apply {
                marginEnd = dp(5)
            })
        }
        val countryParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(40))
        countryParams.topMargin = dp(12)
        root.addView(countryRow, countryParams)

        countLabel = text("", 12f, Color.LTGRAY, false)
        val countParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        countParams.topMargin = dp(10)
        root.addView(countLabel, countParams)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(18))
        }
        scroll.addView(listContainer)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        val footer = text("Only publisher-uploaded videos are linked. Playback, subtitles and country availability are controlled by YouTube and each rights holder.", 11f, Color.GRAY, false)
        val footerParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        footerParams.topMargin = dp(8)
        root.addView(footer, footerParams)
        setContentView(root)
        renderChannels()
    }

    private fun renderChannels() {
        listContainer.removeAllViews()
        val filtered = channels.filter {
            (selectedCountry == "All" || it.country == selectedCountry) &&
                (query.isBlank() || it.name.contains(query, true) ||
                    it.country.contains(query, true) || it.description.contains(query, true))
        }
        countLabel.text = "${filtered.size} official source channels"
        if (filtered.isEmpty()) {
            listContainer.addView(text("No channels found. Try another search.", 14f, Color.LTGRAY, false).apply {
                setPadding(dp(12), dp(24), dp(12), dp(24))
            })
            return
        }
        filtered.forEach { channel ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(12), dp(14), dp(12))
                background = rounded(Color.rgb(28, 24, 39), dp(14))
            }
            val heading = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            heading.addView(text(channel.name, 16f, Color.WHITE, true), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            heading.addView(text(channel.country.uppercase(), 10f, Color.rgb(202, 165, 255), true))
            card.addView(heading)
            card.addView(text(channel.handle, 12f, Color.rgb(177, 157, 208), false).apply {
                setPadding(0, dp(3), 0, dp(5))
            })
            card.addView(text(channel.description, 13f, Color.LTGRAY, false))
            card.addView(text(channel.note, 11f, Color.rgb(190, 180, 200), false).apply {
                setPadding(0, dp(6), 0, dp(8))
            })
            val open = Button(this).apply {
                text = "Open official channel  ↗"
                isAllCaps = false
                textSize = 12f
                setTextColor(Color.WHITE)
                background = rounded(Color.rgb(105, 55, 170), dp(10))
                setOnClickListener {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(channel.url)))
                }
            }
            card.addView(open, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)))
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.bottomMargin = dp(10)
            listContainer.addView(card, params)
        }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    private fun rounded(color: Int, radius: Int) =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius.toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_OPEN = "com.kosicinemaos.app.asian.OPEN"
    }
}

private class SimpleTextWatcher(private val onChanged: (String) -> Unit) : TextWatcher {
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        onChanged(s?.toString().orEmpty())
    }
    override fun afterTextChanged(s: Editable?) = Unit
}
