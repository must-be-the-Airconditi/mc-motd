package dev.mcmotd.app

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.random.Random

/** 4 月 1 日彩蛋：界面元素掉下来、可拖、会碰撞，但仍能正常点击输入。 */
object April {
    private const val KEY = "april"

    fun wanted(prefs: SharedPreferences): Boolean {
        val now = LocalDate.now()
        if (now.monthValue != 4 || now.dayOfMonth != 1) return false
        val year = now.year
        if (prefs.getString(KEY, "") == year.toString()) return false
        prefs.edit().putString(KEY, year.toString()).apply()
        return true
    }

    fun install(root: ViewGroup) {
        root.post { run(root, root.context.applicationContext) }
    }

    private class Body(val view: View) {
        var x = 0.0
        var y = 0.0
        var vx = 0.0
        var vy = 0.0
        var rot = 0f
        var vr = 0f
        var dragging = false
        var w = 0
        var h = 0
        val x0 get() = view.left.toDouble()
        val y0 get() = view.top.toDouble()
    }

    private var gx = 0.0
    private var gy = 1100.0

    private fun run(root: ViewGroup, ctx: Context) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sm != null && accel != null) {
            sm.registerListener(object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    // 屏幕坐标：x 向右、y 向下；设备竖屏时 accelerometer 的 y 轴负值代表“朝下”
                    gx = -e.values[0] * 110.0
                    gy = -e.values[1] * 110.0
                    val mag = kotlin.math.sqrt(e.values[0] * e.values[0] + e.values[1] * e.values[1] + e.values[2] * e.values[2])
                    if (mag > 26) {   // 摇一摇：给所有元素一个随机冲量
                        shake = 900.0
                    }
                }
                override fun onAccuracyChanged(s: Sensor?, a: Int) {}
            }, accel, SensorManager.SENSOR_DELAY_GAME)
        }
        val bodies = ArrayList<Body>()
        val rnd = Random(System.nanoTime())
        collect(root, bodies, rnd)
        if (bodies.isEmpty()) return
        val vw = root.width.toDouble()
        val vh = root.height.toDouble()

        var last = 0L
        val callback = object : Choreographer.FrameCallback {
            override fun doFrame(frameTimeNanos: Long) {
                if (last == 0L) { last = frameTimeNanos; Choreographer.getInstance().postFrameCallback(this); return }
                val dt = ((frameTimeNanos - last) / 1e9).coerceAtMost(0.04)
                last = frameTimeNanos
                step(bodies, vw, vh, dt)
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
        Choreographer.getInstance().postFrameCallback(callback)
    }

    private fun collect(group: ViewGroup, out: ArrayList<Body>, rnd: Random) {
        for (i in 0 until group.childCount) {
            val child = group.getChildAt(i)
            if (child is ViewGroup && child !is android.widget.LinearLayout) {
                collect(child, out, rnd)
                continue
            }
            if (child.visibility != View.VISIBLE || child.width < 24 || child.height < 24) continue
            val body = Body(child)
            body.w = child.width
            body.h = child.height
            body.x = child.left.toDouble()
            body.y = child.top.toDouble()
            body.vx = (rnd.nextDouble() - 0.5) * 200
            body.vy = -rnd.nextDouble() * 120
            body.vr = ((rnd.nextDouble() - 0.5) * 30).toFloat()
            out.add(body)
            wireDrag(body)
        }
    }

    private var shake = 0.0

    private fun step(bodies: List<Body>, vw: Double, vh: Double, dt: Double) {
        if (shake > 0) {
            val rnd = Random(System.nanoTime())
            for (b in bodies) {
                if (b.dragging) continue
                b.vx += (rnd.nextDouble() - 0.5) * shake
                b.vy -= rnd.nextDouble() * shake * 0.8
            }
            shake = 0.0
        }
        for (b in bodies) {
            if (b.dragging) continue
            b.vx += gx * dt
            b.vy += gy * dt
            b.x += b.vx * dt
            b.y += b.vy * dt
            if (b.x < 0) { b.x = 0.0; b.vx = abs(b.vx) * 0.55 }
            if (b.x + b.w > vw) { b.x = vw - b.w; b.vx = -abs(b.vx) * 0.55 }
            if (b.y + b.h > vh) {
                b.y = vh - b.h
                if (b.vy > 0) b.vy = -b.vy * 0.38
                b.vx *= 0.94
                if (abs(b.vy) < 30) b.vy = 0.0
            }
            if (b.y < 0) { b.y = 0.0; if (b.vy < 0) b.vy = -b.vy * 0.3 }
            b.rot += b.vr * dt.toFloat()
            b.vr *= 0.99f
            if (b.y + b.h > vh - 1 && abs(b.vy) < 30) {
                b.vr *= 0.9f
                b.rot += (0f - b.rot) * 0.12f
            }
        }
        for (i in bodies.indices) for (j in i + 1 until bodies.size) collide(bodies[i], bodies[j])
        for (b in bodies) {
            b.view.translationX = (b.x - b.x0).toFloat()
            b.view.translationY = (b.y - b.y0).toFloat()
            b.view.rotation = b.rot
        }
    }

    private fun collide(a: Body, b: Body) {
        if (a.dragging || b.dragging) return
        val ox = (minOf(a.x + a.w, b.x + b.w) - maxOf(a.x, b.x))
        val oy = (minOf(a.y + a.h, b.y + b.h) - maxOf(a.y, b.y))
        if (ox <= 0 || oy <= 0) return
        if (ox < oy) {
            val dir = if (a.x + a.w / 2 < b.x + b.w / 2) -1 else 1
            a.x += dir * ox / 2; b.x -= dir * ox / 2
            val tv = a.vx; a.vx = b.vx * 0.5; b.vx = tv * 0.5
        } else {
            val dir = if (a.y + a.h / 2 < b.y + b.h / 2) -1 else 1
            a.y += dir * oy / 2; b.y -= dir * oy / 2
            val tv = a.vy; a.vy = b.vy * 0.35; b.vy = tv * 0.35
        }
    }

    private fun wireDrag(b: Body) {
        val v = b.view
        var startX = 0f
        var startY = 0f
        var offX = 0f
        var offY = 0f
        var moved = false
        var lastX = 0f
        var lastY = 0f
        var lastT = 0L
        v.setOnTouchListener { view, ev ->
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = ev.rawX; startY = ev.rawY
                    offX = ev.rawX - b.x.toFloat(); offY = ev.rawY - b.y.toFloat()
                    moved = false; lastX = ev.rawX; lastY = ev.rawY; lastT = System.nanoTime()
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    if (!moved && hypot(ev.rawX - startX, ev.rawY - startY) < 12f) false
                    else {
                        if (!moved) {
                            moved = true; b.dragging = true
                            (view.parent as? ViewGroup)?.requestDisallowInterceptTouchEvent(true)
                            view.bringToFront()
                        }
                        val now = System.nanoTime()
                        val dt = ((now - lastT).coerceAtLeast(8_000_000L)) / 1e9
                        b.vx = ((ev.rawX - lastX) / dt).toDouble().coerceIn(-1200.0, 1200.0)
                        b.vy = ((ev.rawY - lastY) / dt).toDouble().coerceIn(-1600.0, 1200.0)
                        lastX = ev.rawX; lastY = ev.rawY; lastT = now
                        b.x = (ev.rawX - offX).toDouble()
                        b.y = (ev.rawY - offY).toDouble()
                        view.translationX = (b.x - b.x0).toFloat()
                        view.translationY = (b.y - b.y0).toFloat()
                        true
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { b.dragging = false; false }
                else -> false
            }
        }
    }
}
