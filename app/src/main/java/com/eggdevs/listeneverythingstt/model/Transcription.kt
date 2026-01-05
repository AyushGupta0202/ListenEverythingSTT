import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

data class Transcription(
    val id: String,
    val text: String,
    val timestamp: Long
) {
    init {
        Log.d(LOG_TAG, "Transcription created: id=$id, text=$text, timestamp=$timestamp")
    }
} 