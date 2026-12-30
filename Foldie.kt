import kotlin.math.*

// Coordinates are in points (iOS) or dp (Android). Both platforms draw the same scene.
interface Ink {
    fun pill(x: Double, y: Double, w: Double, h: Double, radius: Double, rgb: Int)
    fun label(text: String, x: Double, y: Double, size: Double, rgb: Int, bold: Boolean)
}

object Foldie {
    // Apple's status overrides the thresholds used for Android's continuous angle sensor.
    fun draw(ink: Ink, width: Double, height: Double, degrees: Double, status: Int) = with(ink) {
        val angle = degrees.coerceIn(0.0, 180.0)
        val mode = when {
            status in 1..3 -> status
            degrees < 0 -> 0
            angle <= 30 -> 1
            angle >= 150 -> 3
            else -> 2
        }
        val accent = when (mode) { 1 -> 0xBAADFF; 2 -> 0xFFAD69; 3 -> 0xC4F978; else -> 0xACB5CF }
        val dark = 0x16161E
        val cx = width/2
        val cy = height/2
        val scale = minOf(width/350, height/510, 1.35)
        fun box(x: Double, y: Double, w: Double, h: Double, r: Double, color: Int) =
            pill(cx+(x-w/2)*scale, cy+(y-h/2)*scale, w*scale, h*scale, r*scale, color)
        fun word(text: String, y: Double, size: Double, color: Int, bold: Boolean = true) =
            label(text, cx, cy+y*scale, size*scale, color, bold)
        word("F O L D I E", -216.0, 14.0, 0xF8F7FE)
        val open = angle/180
        val faceWidth = 184+92*open
        box(0.0,-76.0,faceWidth,154.0,65.0,accent)
        for (side in listOf(-1,1)) {
            val x = side * faceWidth * .225
            val sleepy = mode == 1 || (mode == 2 && side == 1)
            if (sleepy) box(x,-81.0,31.0,7.0,3.5,dark)
            else {
                box(x,-90.0,23.0,31+16*open,12.0,dark)
                box(x+3,-97.0,7.0,9.0,3.5,0xFFFFFF)
            }
        }
        if (mode == 1) {
            box(0.0,-52.0,13.0,16.0,6.5,dark)
            word("z", -161.0, 19.0, accent)
            label("Z", cx+21*scale, cy-178*scale, 22*scale, accent, true)
        } else {
            // A curved smile follows the hinge continuously.
            for (i in -24..24) box(i.toDouble(), -57+open*14*(1-i*i/576.0),7.0,7.0,3.5,dark)
        }
        word(listOf("Waiting…","Asleep","Peeking","Wide awake")[mode],52.0,37.0,0xF8F7FE)
        word(listOf("No hinge reading","Closed","Partially open","Fully open")[mode],91.0,17.0,0xB3B2C3,false)
        val value = if (degrees < 0) "—" else "${angle.roundToInt()}°"
        word(value,161.0,31.0,accent)
        for (i in 0..36) {
            val h = if (i%6==0) 23.0 else 12.0
            box((i-18)*7.2,207.0,3.4,h,1.7,if (degrees>=i*5) accent else 0x42414F)
        }
    }
}
