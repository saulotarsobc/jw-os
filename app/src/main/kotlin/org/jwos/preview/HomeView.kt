package org.jwos.preview

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.*
import android.widget.LinearLayout.LayoutParams as LP
import kotlin.math.roundToInt

internal fun Context.dp(n: Int) = (n * resources.displayMetrics.density).roundToInt()

class HomeView(private val host: MainActivity) : FrameLayout(host) {
    private val white = Color.WHITE
    private val compact = resources.configuration.screenHeightDp < 750
    private val verse = label("", if (compact) 18 else 20)
    private val citation = label("", 14, white, true)
    private val date = label("", 20, white)
    private val meetingButton = Button(host).apply {
        isAllCaps = false
        textSize = 13f
        letterSpacing = 0f
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        includeFontPadding = false
        gravity = Gravity.CENTER
        stateListAnimator = null
        backgroundTintList = null
        minWidth = dp(48)
        minHeight = dp(48)
        setOnClickListener { host.meetingMode() }
    }
    private fun dp(n: Int) = host.dp(n)
    private fun label(value: String, size: Int, color: Int = white, bold: Boolean = false) =
        TextView(host).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            includeFontPadding = false
            if (bold) typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
    private fun icon(id: Int, tint: Int = white) = ImageView(host).apply {
        setImageResource(id)
        setColorFilter(tint)
    }
    private fun row() = LinearLayout(host).apply { gravity = Gravity.CENTER_VERTICAL }
    private fun column() = LinearLayout(host).apply { orientation = LinearLayout.VERTICAL }
    private fun LinearLayout.gap(n: Int) = addView(Space(host), dp(n), dp(n))
    private fun LinearLayout.flex(view: View) = addView(view, LP(0, WRAP_CONTENT, 1f))
    private fun TextView.shadow() = setShadowLayer(8f, 0f, 2f, 0x66000000)

    val scroll = ScrollView(host)
    init {
        addView(ImageView(host).apply {
            setImageResource(R.drawable.lake)
            scaleType = ImageView.ScaleType.CENTER_CROP
        })
        addView(View(host).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x3905222b, 0x5905222b, 0x80062229.toInt(), 0x3805222b,
                    0, 0x18021e19, 0x66021e19))
        })
        addView(scroll)
        scroll.isFillViewport = true
        scroll.isVerticalScrollBarEnabled = false
        scroll.setOnApplyWindowInsetsListener { v, i ->
            @Suppress("DEPRECATION")
            v.setPadding(i.systemWindowInsetLeft, i.systemWindowInsetTop,
                i.systemWindowInsetRight, i.systemWindowInsetBottom)
            i
        }
        val content = column().apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(16), dp(if (compact) 4 else 21), dp(16), 0)
        }
        scroll.addView(content)
        content.apply {
            addView(TextClock(host).apply {
                gravity = Gravity.CENTER
                format12Hour = "HH:mm"
                format24Hour = "HH:mm"
                textSize = if (compact) 60f else 82f
                typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
                setTextColor(white)
                includeFontPadding = false
                shadow()
            })
            date.shadow()
            date.gravity = Gravity.CENTER
            addView(date)
            gap(if (compact) 20 else 38)
            addView(dailyText(), MATCH_PARENT, WRAP_CONTENT)
            addView(Space(host), LP(1, dp(36), 1f))
            addView(row().apply {
                flex(shortcut("JW Library", R.drawable.ic_book, 0xff745f99.toInt(), host::openLibrary))
                flex(shortcut("Bíblia", R.drawable.ic_bible, 0xff966448.toInt(), host::openBible))
                flex(shortcut("Reuniões", R.drawable.ic_calendar, 0xff628465.toInt(), host::openMeetings))
                flex(shortcut("Ajustes", R.drawable.ic_settings, 0xff607984.toInt(), host::settings))
            }, MATCH_PARENT, WRAP_CONTENT)
            addView(row().apply {
                // As laterais têm a mesma largura para manter a seta no centro.
                flex(Space(host))
                addView(icon(R.drawable.ic_up).apply {
                    contentDescription = "Todos os aplicativos"
                    setPadding(0, dp(10), 0, dp(8))
                    setOnClickListener { host.drawer() }
                }, dp(88), dp(48))
                flex(row().apply {
                    gravity = Gravity.END or Gravity.CENTER_VERTICAL
                    addView(meetingButton, WRAP_CONTENT, WRAP_CONTENT)
                    gap(16)
                })
            }, MATCH_PARENT, WRAP_CONTENT)
        }
    }

    private fun dailyText() = column().apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(12), 0, dp(12), 0)
        addView(verse.apply {
            typeface = Typeface.SERIF
            gravity = Gravity.CENTER
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                breakStrategy = android.graphics.text.LineBreaker.BREAK_STRATEGY_BALANCED
            }
            setLineSpacing(dp(2).toFloat(), 1f)
            maxLines = 4
            ellipsize = android.text.TextUtils.TruncateAt.END
            minimumHeight = dp(48)
            shadow()
            setOnClickListener { host.comment() }
        })
        addView(row().apply {
            gravity = Gravity.CENTER
            minimumHeight = dp(48)
            addView(citation.apply { shadow(); gravity = Gravity.CENTER })
            gap(5)
            addView(icon(R.drawable.ic_arrow).apply { rotation = -45f }, dp(17), dp(17))
            setOnClickListener { host.openDaily() }
        }, MATCH_PARENT, WRAP_CONTENT)
    }

    private fun shortcut(title: String, id: Int, color: Int, click: () -> Unit) = column().apply {
        gravity = Gravity.CENTER
        val side = dp(if (compact) 50 else 59)
        addView(icon(id).apply {
            val pad = side / 5
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.argb(255, Color.red(color)+30, Color.green(color)+30,
                    Color.blue(color)+30), color)).apply {
                cornerRadius = side * .26f
                setStroke(2, 0x44ffffff)
            }
            elevation = dp(3).toFloat()
        }, side, side)
        gap(7)
        addView(label(title, 13, white, true).apply { shadow(); gravity = Gravity.CENTER })
        setOnClickListener { click() }
    }

    fun showDate(text: String) { date.text = text }
    fun showVerse(text: String) {
        val parts = text.split(" — ", limit = 2)
        verse.text = parts.first().trim()
        val reference = parts.getOrNull(1)?.trim()?.removeSuffix(".").orEmpty()
        citation.text = if (reference.isBlank()) "Ler no JW Library" else "$reference   ·   JW Library"
    }
    internal fun showMode(status: MeetingMode.Status?) = with(meetingButton) {
        val active = status?.active == true
        val title = when {
            !active -> "Modo Reunião"
            status?.until != null -> "Modo Reunião · até ${status.until}"
            else -> "Modo Reunião ativo"
        }
        val description = when {
            active -> "$title. Toque para encerrar."
            status == null -> "$title. Configurar Não perturbe."
            else -> "$title. Ativar Não perturbe."
        }
        if (contentDescription == description) return@with
        val time = status?.until
        text = if (time == null) "" else "Até $time"
        tooltipText = title
        contentDescription = description
        val ink = if (active) 0xffd5ffea.toInt() else 0xd9ffffff.toInt()
        setTextColor(ink)
        val bell = host.getDrawable(if (active) R.drawable.ic_bell else R.drawable.ic_bell_outline)!!.mutate()
        bell.setTint(ink)
        bell.setBounds(0, 0, dp(20), dp(20))
        compoundDrawablePadding = if (time == null) 0 else dp(6)
        setCompoundDrawablesRelative(null, null, bell, null)
        val pill = GradientDrawable().apply {
            cornerRadius = dp(24).toFloat()
            setColor(if (active) 0x336ad9ab else Color.TRANSPARENT)
        }
        val ripple = ColorStateList.valueOf(0x33ffffff)
        val mask = GradientDrawable().apply {
            cornerRadius = dp(24).toFloat()
            setColor(white)
        }
        background = InsetDrawable(RippleDrawable(ripple, pill, mask), 0, dp(7), 0, dp(7))
        setPadding(dp(14), dp(10), dp(14), dp(10))
    }
}
