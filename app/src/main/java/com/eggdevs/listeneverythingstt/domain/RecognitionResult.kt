import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

data class RecognitionResult(
    val text: String,
    val isFinal: Boolean,
    val error: String? = null
) {
    init {
        Log.d(LOG_TAG, "RecognitionResult created: text=$text, isFinal=$isFinal, error=$error")
    }
} 