package com.alpha.freefiretraining

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import kotlin.math.*

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 10, 15)
    private val panel = Color.rgb(20, 22, 31)
    private val red = Color.rgb(255, 51, 79)
    private var score = 0
    private var shots = 0
    private lateinit var scoreText: TextView
    private lateinit var accuracyText: TextView
    private lateinit var arena: TrainingArena

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(20), dp(18), dp(24))
        }
        scroll.addView(page)
        val brand = label("🤖 ALPHA", 30f, red, true)
        page.addView(brand)
        page.addView(label("AIM TRAINING SYSTEM", 12f, Color.LTGRAY, true))
        page.addView(space(18))
        val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        scoreText = statCard("SCORE", "0")
        accuracyText = statCard("ACCURACY", "0%")
        stats.addView(scoreText, LinearLayout.LayoutParams(0, dp(78), 1f).apply { marginEnd = dp(6) })
        stats.addView(accuracyText, LinearLayout.LayoutParams(0, dp(78), 1f).apply { marginStart = dp(6) })
        page.addView(stats)
        page.addView(space(16))
        page.addView(label("TRAINING ARENA", 16f, Color.WHITE, true))
        page.addView(label("Tap the moving targets. This is a standalone practice simulator.", 12f, Color.LTGRAY, false))
        page.addView(space(10))
        arena = TrainingArena()
        page.addView(arena, LinearLayout.LayoutParams(-1, dp(330)))
        page.addView(space(14))
        page.addView(label("TARGET RADAR", 16f, Color.WHITE, true))
        page.addView(RadarView(), LinearLayout.LayoutParams(-1, dp(150)))
        page.addView(space(16))
        page.addView(label("AIM SETTINGS", 16f, Color.WHITE, true))
        page.addView(space(8))
        addSlider(page, "Look sensitivity", 50)
        addSlider(page, "Red-dot sensitivity", 75)
        addSlider(page, "2x scope sensitivity", 65)
        addSlider(page, "4x scope sensitivity", 55)
        page.addView(space(12))
        val reset = Button(this).apply {
            text = "RESET TRAINING"
            setTextColor(Color.WHITE)
            setBackgroundColor(red)
            setOnClickListener { score = 0; shots = 0; updateStats(); arena.resetTargets() }
        }
        page.addView(reset, LinearLayout.LayoutParams(-1, dp(50)))
        page.addView(space(12))
        page.addView(label("Practice tool only. It does not read, modify, or control Free Fire.", 11f, Color.GRAY, false))
        setContentView(scroll)
    }

    private fun statCard(title: String, value: String): TextView =
        TextView(this).apply {
            text = "$title\\n$value"
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(panel)
            typeface = Typeface.DEFAULT_BOLD
        }

    private fun updateStats() {
        scoreText.text = "SCORE\\n$score"
        val accuracy = if (shots == 0) 0 else (score.toFloat() / shots * 100).roundToInt()
        accuracyText.text = "HITS\\n$score / $shots"
    }

    private fun addSlider(parent: LinearLayout, title: String, initial: Int) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(panel)
        }
        box.addView(label(title, 13f, Color.WHITE, true))
        val seek = SeekBar(this).apply { max = 100; progress = initial }
        box.addView(seek)
        parent.addView(box, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(7) })
    }

    private fun label(s: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = s; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    inner class TrainingArena : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        private val targets = mutableListOf<Pair<Float, Float>>()
        private var tick = 0f
        init { setBackgroundColor(Color.rgb(14, 17, 25)); resetTargets() }
        fun resetTargets() {
            targets.clear()
            repeat(5) { targets.add(Pair(.15f + Math.random().toFloat() * .7f, .15f + Math.random().toFloat() * .7f)) }
            invalidate()
        }
        override fun onDraw(c: Canvas) {
            super.onDraw(c)
            val w = width.toFloat(); val h = height.toFloat()
            p.color = Color.rgb(35, 40, 52); p.strokeWidth = 1f
            for (i in 1..4) { c.drawLine(w*i/5, 0f, w*i/5, h, p); c.drawLine(0f, h*i/5, w, h*i/5, p) }
            p.color = red; p.style = Paint.Style.STROKE; p.strokeWidth = 2f
            c.drawRoundRect(RectF(8f,8f,w-8f,h-8f), 12f,12f,p)
            p.style = Paint.Style.FILL
            targets.forEachIndexed { i, t ->
                val x = t.first*w; val y = t.second*h
                p.color = Color.argb(50,255,51,79); c.drawCircle(x,y,30f,p)
                p.color = red; c.drawCircle(x,y,17f,p)
                p.color = Color.WHITE; c.drawCircle(x,y,7f,p)
                p.color = Color.DKGRAY; c.drawCircle(x,y,2.5f,p)
            }
            p.color = Color.LTGRAY; p.textSize = 12f
            c.drawText("TAP TARGETS  •  TRAINING MODE", 16f, h-16f, p)
        }
        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.action == MotionEvent.ACTION_DOWN) {
                shots++
                val hit = targets.indexOfFirst { hypot(e.x-it.first*width, e.y-it.second*height) < 34f }
                if (hit >= 0) {
                    score++
                    targets[hit] = Pair(.12f + Math.random().toFloat()*.76f, .12f + Math.random().toFloat()*.72f)
                }
                updateStats(); invalidate(); performClick(); return true
            }
            return true
        }
        override fun performClick(): Boolean { super.performClick(); return true }
    }

    inner class RadarView : View(this@MainActivity) {
        private val p = Paint(Paint.ANTI_ALIAS_FLAG)
        override fun onDraw(c: Canvas) {
            val w=width.toFloat(); val h=height.toFloat()
            p.color=panel; c.drawRoundRect(0f,0f,w,h,18f,18f,p)
            p.color=Color.rgb(60,70,82); p.style=Paint.Style.STROKE; p.strokeWidth=2f
            val r=min(w,h)*.42f
            c.drawCircle(w/2,h/2,r,p); c.drawCircle(w/2,h/2,r*.65f,p); c.drawLine(w/2-r,h/2,w/2+r,h/2,p); c.drawLine(w/2,h/2-r,w/2,h/2+r,p)
            p.style=Paint.Style.FILL; p.color=Color.WHITE; c.drawCircle(w/2,h/2,5f,p)
            val dots=listOf(Pair(.28f,.30f),Pair(.72f,.36f),Pair(.61f,.72f),Pair(.34f,.68f))
            p.color=red
            dots.forEach { c.drawCircle(w*it.first,h*it.second,5f,p) }
            p.color=Color.LTGRAY; p.textSize=10f; c.drawText("SIMULATED TARGETS",12f,h-10f,p)
        }
    }
}
