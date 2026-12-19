package org.jwos.preview

import android.content.Context
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.*
import android.widget.LinearLayout.LayoutParams

internal fun Context.languagePicker(
    catalog: LanguageCatalog,
    current: String,
    choose: (Language) -> Unit
): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    isFocusableInTouchMode = true
    val margin = context.dp(20)
    val search = SearchView(context, null, 0, R.style.LanguageSearch).apply {
        setIconifiedByDefault(false)
        queryHint = context.getString(R.string.language_hint)
        background = GradientDrawable().apply {
            cornerRadius = context.dp(16).toFloat()
            setColor(0xffeef3f1.toInt())
        }
    }
    addView(search, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
        setMargins(margin, context.dp(12), margin, context.dp(8))
    })

    var results = catalog.search("", current)
    val rows = object : BaseAdapter() {
        override fun getCount() = results.size
        override fun getItem(position: Int) = results[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView as? LanguageRow ?: LanguageRow(context)
            row.bind(getItem(position), current)
            return row
        }
    }
    val empty = TextView(context).apply {
        gravity = Gravity.CENTER
        setText(R.string.language_empty)
        accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
    }
    val list = ListView(context).apply {
        divider = null
        emptyView = empty
        adapter = rows
        setOnItemClickListener { _, _, position, _ -> choose(rows.getItem(position)) }
    }
    addView(FrameLayout(context).apply {
        addView(empty, MATCH_PARENT, MATCH_PARENT)
        addView(list, MATCH_PARENT, MATCH_PARENT)
    }, LayoutParams(MATCH_PARENT, context.dp(368), 1f))
    search.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
        override fun onQueryTextChange(text: String): Boolean {
            results = catalog.search(text, current)
            rows.notifyDataSetChanged()
            list.setSelection(0)
            return true
        }
        override fun onQueryTextSubmit(text: String): Boolean {
            search.clearFocus()
            return true
        }
    })
}

private class LanguageRow(context: Context) : LinearLayout(context) {
    private val name = TextView(context).apply { textSize = 16f }
    private val code = TextView(context).apply { textSize = 14f }

    init {
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = context.dp(52)
        val side = context.dp(24)
        val vertical = context.dp(10)
        setPadding(side, vertical, side, vertical)
        addView(name, LayoutParams(0, WRAP_CONTENT, 1f).apply { marginEnd = context.dp(12) })
        addView(code)
    }

    fun bind(language: Language, current: String) {
        val selected = language.code == current
        val green = 0xff19604e.toInt()
        name.text = language.name
        name.setTextColor(if (selected) green else 0xff202926.toInt())
        name.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
        code.text = if (selected) context.getString(R.string.language_marked, language.code) else language.code
        code.setTextColor(if (selected) green else 0xff596761.toInt())
        contentDescription = context.getString(
            if (selected) R.string.language_selected else R.string.language_option, language.name, language.code)
    }
}
