package tiea207.projekti.utils

import java.util.Locale
import kotlin.text.format


/**
 * Formats an integer representing total seconds into a HH:MM:SS time string.
 *
 * Example: 3661 seconds will be formatted as "01:01:01".
 *
 * @return A formatted string in HH:MM:SS format.
 */
fun Int.toFormattedTimeString(): String {
    val hours = this / 3600
    val minutes = (this % 3600) / 60
    val seconds = this % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}