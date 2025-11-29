package tiea207.projekti

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Manages permission to access location. Combine all seperate location permissions here.
 *
 * @param context The application context.
 */
class PermissionManager(private val context: Context) {
    private val _hasPermissions = MutableStateFlow(checkPermissions())
    val hasPermissions: StateFlow<Boolean> = _hasPermissions
    private fun checkPermissions(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse =
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        return fine && coarse
    }

    fun updatePermissions(result: Map<String, Boolean>) {
        _hasPermissions.value = result.values.all { it }
    }
}