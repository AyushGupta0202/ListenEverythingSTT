import android.util.Log
import com.eggdevs.listeneverythingstt.LOG_TAG

sealed class AudioRecordingResult {
    data class Data(val bytes: ByteArray) : AudioRecordingResult() {
        init {
            Log.d(LOG_TAG, "AudioRecordingResult.Data created: bytes.size=${'$'}{bytes.size}")
        }
    }
    data class Error(val message: String, val throwable: Throwable? = null) : AudioRecordingResult() {
        init {
            Log.e(LOG_TAG, "AudioRecordingResult.Error created: message=$message, throwable=$throwable")
        }
    }
} 