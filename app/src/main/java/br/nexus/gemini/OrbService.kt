package br.nexus.gemini

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Shader
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import kotlin.math.abs

/** Bolha arrastavel (estilo gravador de tela). Serve apenas enquanto o usuario mantem o servico ligado. */
class OrbService : Service() {
    companion object {
        const val ACTION_STOP = "br.nexus.gemini.STOP"
        private const val CH = "nexus_orb"
    }

    private lateinit var wm: WindowManager
    private var orb: View? = null
    private var panelView: View? = null
    private var panel: PanelUi? = null

    private class OrbView(c: Context) : View(c) {
        private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = Color.parseColor("#00E5FF") }
        private val txt = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#C6FF00"); textAlign = Paint.Align.CENTER; isFakeBoldText = true }
        override fun onDraw(c: Canvas) {
            val r = width / 2f
            fill.shader = RadialGradient(r, r, r, intArrayOf(Color.parseColor("#12301E"), Color.parseColor("#05070A")), null, Shader.TileMode.CLAMP)
            c.drawCircle(r, r, r - 3f, fill)
            c.drawCircle(r, r, r - 3f, ring)
            txt.textSize = r * 0.7f
            c.drawText("NX", r, r + r * 0.25f, txt)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP || !Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        startFg()
        if (orb == null) addOrb()
        return START_NOT_STICKY
    }

    private fun startFg() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(CH, "NEXUS painel flutuante", NotificationManager.IMPORTANCE_LOW))
        val stop = PendingIntent.getService(this, 1, Intent(this, OrbService::class.java).setAction(ACTION_STOP), PendingIntent.FLAG_IMMUTABLE)
        val n: Notification = Notification.Builder(this, CH)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("NEXUS GEMINI X ativo")
            .setContentText("Toque na bolha para abrir o painel")
            .addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this, android.R.drawable.ic_delete), "Parar", stop).build())
            .setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(7, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE) else startForeground(7, n)
    }

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun addOrb() {
        val v = OrbView(this)
        val size = dp(52)
        val lp = WindowManager.LayoutParams(size, size, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        lp.gravity = Gravity.TOP or Gravity.START
        lp.x = Store.orbX(this)
        lp.y = Store.orbY(this)
        attachDrag(v, lp)
        wm.addView(v, lp)
        orb = v
    }

    private fun attachDrag(v: View, lp: WindowManager.LayoutParams) {
        val slop = ViewConfiguration.get(this).scaledTouchSlop
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0; var moved = false
        v.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = e.rawX; sy = e.rawY; ox = lp.x; oy = lp.y; moved = false; true }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - sx).toInt(); val dy = (e.rawY - sy).toInt()
                    if (abs(dx) > slop || abs(dy) > slop) moved = true
                    if (moved) { lp.x = ox + dx; lp.y = oy + dy; wm.updateViewLayout(v, lp) }
                    true
                }
                MotionEvent.ACTION_UP -> { if (!moved) togglePanel() else Store.saveOrb(this, lp.x, lp.y); true }
                else -> false
            }
        }
    }

    private fun togglePanel() { if (panelView != null) closePanel() else openPanel() }

    private fun openPanel() {
        val dm = resources.displayMetrics
        val w = minOf((dm.widthPixels * 0.94f).toInt(), dp(420))
        val h = (dm.heightPixels * 0.72f).toInt()
        val ui = PanelUi(this, h, { closePanel() }, { stopSelf() })
        val lp = WindowManager.LayoutParams(w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT)
        lp.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        lp.y = dp(60)
        wm.addView(ui.root, lp)
        panel = ui
        panelView = ui.root
    }

    private fun closePanel() {
        panelView?.let { try { wm.removeView(it) } catch (t: Throwable) { } }
        panel?.destroy()
        panelView = null
        panel = null
    }

    override fun onDestroy() {
        closePanel()
        orb?.let { try { wm.removeView(it) } catch (t: Throwable) { } }
        orb = null
        super.onDestroy()
    }
}
