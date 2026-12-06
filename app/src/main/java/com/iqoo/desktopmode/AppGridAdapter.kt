package com.iqoo.desktopmode

import android.content.Context
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class AppGridAdapter(
    private val context: Context,
    private val apps: List<ResolveInfo>,
    private val onAppClick: (ResolveInfo) -> Unit
) : BaseAdapter() {

    override fun getCount(): Int = apps.size
    override fun getItem(position: Int): Any = apps[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val pm = context.packageManager
        val appInfo = apps[position]

        val itemLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
            setOnClickListener { onAppClick(appInfo) }
        }

        val iconView = ImageView(context).apply {
            layoutParams = LinearLayout.LayoutParams(96, 96)
            setImageDrawable(appInfo.loadIcon(pm))
        }

        val labelView = TextView(context).apply {
            text = appInfo.loadLabel(pm)
            setTextColor(Color.WHITE)
            textSize = 12f
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(0, 8, 0, 0)
        }

        itemLayout.addView(iconView)
        itemLayout.addView(labelView)
        return itemLayout
    }
}
