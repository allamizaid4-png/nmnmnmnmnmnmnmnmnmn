package com.example.win11desktop

import android.annotation.SuppressLint
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.PointerIcon
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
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
    private lateinit var txtExplorerContent: TextView
    private lateinit var txtClock: TextView
    private lateinit var txtDate: TextView

    private var isMaximized = false
    private var savedScale = 1f
    private var savedX = 0f
    private var savedY = 0f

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
        txtExplorerContent = findViewById(R.id.txtExplorerContent)
        txtClock = findViewById(R.id.txtClock)
        txtDate = findViewById(R.id.txtDate)

        val btnStart = findViewById<ImageButton>(R.id.btnStart)
        val btnSearch = findViewById<ImageButton>(R.id.btnSearch)
        val btnExplorer = findViewById<ImageButton>(R.id.btnExplorer)
        val btnMinimizeWindow = findViewById<TextView>(R.id.btnMinimizeWindow)
        val btnMaximizeWindow = findViewById<TextView>(R.id.btnMaximizeWindow)
        val btnCloseWindow = findViewById<ImageButton>(R.id.btnCloseWindow)
        val btnPower = findViewById<ImageButton>(R.id.btnPower)
        val iconThisPc = findViewById<LinearLayout>(R.id.iconThisPc)
        val iconRecycleBin = findViewById<LinearLayout>(R.id.iconRecycleBin)
        val windowHeader = findViewById<LinearLayout>(R.id.windowHeader)

        val navDesktop = findViewById<TextView>(R.id.navDesktop)
        val navDocuments = findViewById<TextView>(R.id.navDocuments)
        val navDownloads = findViewById<TextView>(R.id.navDownloads)
        val navPictures = findViewById<TextView>(R.id.navPictures)

        setHoverHandCursor(
            btnStart, btnSearch, btnExplorer, btnMinimizeWindow, btnMaximizeWindow,
            btnCloseWindow, btnPower, iconThisPc, iconRecycleBin,
            navDesktop, navDocuments, navDownloads, navPictures
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            windowHeader.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_GRAB)
        }

        btnStart.setOnClickListener { toggleStartMenu() }

        desktopRoot.setOnClickListener {
            if (startMenuCard.visibility == View.VISIBLE) toggleStartMenu()
        }

        desktopRoot.setOnTouchListener { v, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN &&
                (event.buttonState and MotionEvent.BUTTON_SECONDARY) != 0
            ) {
                showDesktopContextMenu(v, event.x, event.y)
                true
            } else {
                false
            }
        }

        btnExplorer.setOnClickListener {
            startMenuCard.visibility = View.GONE
            setWallpaperBlur(false)
            windowExplorer.visibility = View.VISIBLE
        }

        iconThisPc.setOnClickListener { btnExplorer.performClick() }
        btnCloseWindow.setOnClickListener { windowExplorer.visibility = View.GONE }

        btnMinimizeWindow.setOnClickListener {
            windowExplorer.scaleX = 1f
            windowExplorer.scaleY = 1f
            isMaximized = false
            windowExplorer.visibility = View.GONE
        }

        btnMaximizeWindow.setOnClickListener {
            if (!isMaximized) {
                savedScale = windowExplorer.scaleX
                savedX = windowExplorer.x
                savedY = windowExplorer.y
                windowExplorer.animate().scaleX(1.18f).scaleY(1.18f).setDuration(150).start()
                isMaximized = true
            } else {
                windowExplorer.animate()
                    .scaleX(savedScale)
                    .scaleY(savedScale)
                    .x(savedX)
                    .y(savedY)
                    .setDuration(150)
                    .start()
                isMaximized = false
            }
        }

        navDesktop.setOnClickListener {
            txtExplorerContent.text = "Desktop\n• Win11_Notes.txt\n• Wallpaper_Dark.png"
        }
        navDocuments.setOnClickListener {
            txtExplorerContent.text = "Documents\n• Project_Notes.docx\n• Budget_2026.xlsx"
        }
        navDownloads.setOnClickListener {
            txtExplorerContent.text = "Downloads\n• Win11DesktopAndroid-debug.apk"
        }
        navPictures.setOnClickListener {
            txtExplorerContent.text = "Pictures\n• Fluent_Bloom.png\n• Mica_Dark.jpg"
        }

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
        var isDragging = false
        windowHeader.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if ((event.buttonState and MotionEvent.BUTTON_SECONDARY) != 0) {
                        showWindowContextMenu(windowHeader)
                        return@setOnTouchListener true
                    }
                    dX = windowExplorer.x - event.rawX
                    dY = windowExplorer.y - event.rawY
                    isDragging = true
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        windowHeader.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_GRABBING)
                    }
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!isDragging) return@setOnTouchListener false
                    windowExplorer.x = event.rawX + dX
                    windowExplorer.y = event.rawY + dY
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    isDragging = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        windowHeader.pointerIcon = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_GRAB)
                    }
                    true
                }
                else -> false
            }
        }

        windowExplorer.setOnGenericMotionListener { _, event ->
            if (event.action == MotionEvent.ACTION_SCROLL) {
                val vScroll = event.getAxisValue(MotionEvent.AXIS_VSCROLL)
                val delta = if (vScroll > 0) 0.05f else -0.05f
                val nextScale = (windowExplorer.scaleX + delta).coerceIn(0.8f, 1.35f)
                windowExplorer.scaleX = nextScale
                windowExplorer.scaleY = nextScale
                true
            } else {
                false
            }
        }

        handler.post(clockRunnable)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when {
                event.keyCode == KeyEvent.KEYCODE_ESCAPE -> {
                    when {
                        windowExplorer.visibility == View.VISIBLE -> {
                            windowExplorer.visibility = View.GONE
                            return true
                        }
                        startMenuCard.visibility == View.VISIBLE -> {
                            toggleStartMenu()
                            return true
                        }
                    }
                }
                event.keyCode == KeyEvent.KEYCODE_F4 && event.isAltPressed -> {
                    if (windowExplorer.visibility == View.VISIBLE) {
                        windowExplorer.visibility = View.GONE
                    } else {
                        finish()
                    }
                    return true
                }
                event.keyCode == KeyEvent.KEYCODE_E && event.isCtrlPressed -> {
                    startMenuCard.visibility = View.GONE
                    setWallpaperBlur(false)
                    windowExplorer.visibility = View.VISIBLE
                    return true
                }
                event.keyCode == KeyEvent.KEYCODE_F && event.isCtrlPressed -> {
                    if (startMenuCard.visibility != View.VISIBLE) toggleStartMenu()
                    findViewById<View>(R.id.edtStartSearch).requestFocus()
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun setHoverHandCursor(vararg views: View) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            val hand = PointerIcon.getSystemIcon(this, PointerIcon.TYPE_HAND)
            views.forEach { it.pointerIcon = hand }
        }
    }

    private fun showDesktopContextMenu(anchor: View, x: Float, y: Float) {
        val anchorView = View(this).apply {
            this.x = x
            this.y = y
        }
        (anchor as? ConstraintLayout)?.addView(anchorView, 1, 1)
        val popup = PopupMenu(this, anchorView)
        popup.menu.add("Refresh")
        popup.menu.add("Open File Explorer")
        popup.menu.add("Toggle Start")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Refresh" -> Toast.makeText(this, "Desktop refreshed", Toast.LENGTH_SHORT).show()
                "Open File Explorer" -> {
                    startMenuCard.visibility = View.GONE
                    setWallpaperBlur(false)
                    windowExplorer.visibility = View.VISIBLE
                }
                "Toggle Start" -> toggleStartMenu()
            }
            true
        }
        popup.setOnDismissListener {
            (anchor as? ConstraintLayout)?.removeView(anchorView)
        }
        popup.show()
    }

    private fun showWindowContextMenu(anchor: View) {
        val popup = PopupMenu(this, anchor)
        popup.menu.add("Reset Size")
        popup.menu.add("Close Window")
        popup.setOnMenuItemClickListener { item ->
            when (item.title) {
                "Reset Size" -> {
                    windowExplorer.scaleX = 1f
                    windowExplorer.scaleY = 1f
                    isMaximized = false
                }
                "Close Window" -> windowExplorer.visibility = View.GONE
            }
            true
        }
        popup.show()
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
                .start()
            setWallpaperBlur(true)
        } else {
            startMenuCard.animate()
                .alpha(0f)
                .translationY(40f)
                .setDuration(140)
                .withEndAction { startMenuCard.visibility = View.GONE }
                .start()
            setWallpaperBlur(false)
        }
    }

    private fun setWallpaperBlur(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            imgWallpaper.setRenderEffect(
                if (enabled) RenderEffect.createBlurEffect(28f, 28f, Shader.TileMode.CLAMP)
                else null
            )
        }
    }

    private fun updateClockAndDate() {
        val now = Date()
        txtClock.text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(now)
        txtDate.text = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault()).format(now)
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(clockRunnable)
    }
}
