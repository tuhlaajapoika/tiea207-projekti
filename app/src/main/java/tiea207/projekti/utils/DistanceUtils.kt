package tiea207.projekti.utils

import java.util.Locale

/**
 * Converts a float representing distance in meters to a formatted string with two decimal places.
 */
fun Float.toFormattedKilometersString(): String {
    return String.format(Locale.US, "%.2f km", this / 1000)
}