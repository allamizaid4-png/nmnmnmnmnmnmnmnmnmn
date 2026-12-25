package com.example.win11desktop

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var imgWallpaper: ImageView
    private lateinit var startMenuCard: LinearLayout
    private lateinit var windowExplorer: LinearLayout
    private lateinit var txtClock: TextView
    private lateinit var txtDate: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val clockRunnable = object : Runnable {
        override fun run() {
            updateClockAndDate()
            handler.postDelayed(this, 1000)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        hideSystemBars()

        val desktopRoot = findViewById<ConstraintLayout>(R.id.desktopRoot)
        imgWallpaper = findViewById(R.id.imgWallpaper)
        startMenuCard = findViewById(R.id.startMenuCard)
        windowExplorer = findViewById(R.id.windowExplorer)
        txtClock = findViewById(R.id.txtClock)
        txtDate = findViewById(R.id.txtDate)

        val btnStart = findViewById<ImageButton>(R.id.btnStart)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnExplorer = findViewById<ImageButton>(R.id.btnExplorer)
        val btnCloseWindow = findViewById<ImageButton>(R.id.btnCloseWindow)
        val btnPower = findViewById<ImageButton>(R.id.btnPower)
        val iconThisPc = findViewById<LinearLayout>(R.id.iconThisPc)
        val iconRecycleBin = findViewById<LinearLayout>(R.id.iconRecycleBin)
        val windowHeader = findViewById<LinearLayout>(R.id.windowHeader)

        btnStart.setOnClickListener { toggleStartMenu() }

        desktopRoot.setOnClickListener {
            if (startMenuCard.visibility == View.VISIBLE) toggleStartMenu()
        }

        btnExplorer.setOnClickListener {
            startMenuCard.visibility = View.GONE
            setWallpaperBlur(false)
            windowExplorer.visibility = View.VISIBLE
        }

        iconThisPc.setOnClickListener { btnExplorer.performClick() }
        btnCloseWindow.setOnClickListener { windowExplorer.visibility = View.GONE }

        btnSearch.setOnClickListener {
            if (startMenuCard.visibility != View.VISIBLE) toggleStartMenu()
            findViewById<View>(R.id.edtStartSearch).requestFocus()
        }

        iconRecycleBin.setOnClickListener {
            Toast.makeText(this, "Recycle Bin is empty", Toast.LENGTH_SHORT).show()
        }

        btnPower.setOnClickListener {
            Toast.makeText(this, "Sleep / Shut down", Toast.LENGTH_SHORT).show()
        }

        var dX = 0f
        var dY = 0f
        windowHeader.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    dX = v.rootView.let { windowExplorer.x - event.rawX }
                    dY = windowExplorer.y - event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    windowExplorer.animate()
                        .x(event.rawX + dX)
                        .y(event.rawY + dY)
                        .setDuration(0)
                        .start()
                    true
                }
                else -> false
            }
        }

        handler.post(clockRunnable)
    }

    private fun toggleStartMenu() {
        val opening = startMenuCard.visibility != View.VISIBLE
        if (opening) {
            startMenuCard.alpha = 0f
            startMenuCard.translationY = 40f
            startMenuCard.visibility = View.VISIBLE
            startMenuCard.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(180)
                .
