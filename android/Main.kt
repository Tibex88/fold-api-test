package demo.foldie

import Foldie
import Ink
import android.app.Activity
import android.graphics.*
import android.hardware.*
import android.os.Bundle
import android.view.View

class Main : Activity(), SensorEventListener {
    private val sensors by lazy { getSystemService(SensorManager::class.java) }
    private lateinit var face: Face
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        face = Face()
        setContentView(face)
    }
    override fun onResume() {
        super.onResume()
        sensors.getDefaultSensor(Sensor.TYPE_HINGE_ANGLE)?.let {
            sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }
    override fun onPause() {
        sensors.unregisterListener(this)
        super.onPause()
    }
    override fun onSensorChanged(event: SensorEvent) {
        face.angle = event.values[0].toDouble()
        face.postInvalidateOnAnimation()
    }
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    inner class Face : View(this@Main), Ink {
        var angle = -1.0
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private lateinit var surface: Canvas
        override fun onDraw(canvas: Canvas) {
            canvas.drawColor(0xff16161e.toInt())
            val d = resources.displayMetrics.density
            canvas.save()
            canvas.scale(d,d)
            surface = canvas
            Foldie.draw(this, width.toDouble()/d, height.toDouble()/d, angle, 0)
            canvas.restore()
        }
        override fun pill(x: Double,y: Double,w: Double,h: Double,radius: Double,rgb: Int) {
            paint.color = rgb or Color.BLACK
            surface.drawRoundRect(x.toFloat(),y.toFloat(),(x+w).toFloat(),(y+h).toFloat(),radius.toFloat(),radius.toFloat(),paint)
        }
        override fun label(text: String,x: Double,y: Double,size: Double,rgb: Int,bold: Boolean) {
            paint.color = rgb or Color.BLACK
            paint.textSize = size.toFloat()
            paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            paint.textAlign = Paint.Align.CENTER
            surface.drawText(text,x.toFloat(),y.toFloat()-(paint.ascent()+paint.descent())/2,paint)
        }
    }
}
