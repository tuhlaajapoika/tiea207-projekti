package tiea207.projekti.services.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import tiea207.projekti.MainActivity
import tiea207.projekti.R

/**
 * Foreground service that requests location updates and posts a persistent
 * notification so the system won't kill it on Android O+ when started with
 * startForegroundService(...).
 *
 * The service exposes start/stop actions via Intent extras and a companion
 * helper to simplify starting it.
 */
class LocationUpdateService : Service() {

    inner class LocationServiceBinder : Binder() {
        val service: LocationUpdateService
            get() = this@LocationUpdateService
    }

    private val binder = LocationServiceBinder()

    private val _locationUpdates = MutableStateFlow<Location?>(null)
    val locationUpdates = _locationUpdates.asStateFlow()

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    companion object {
        private const val CHANNEL_ID = "location_updates_channel"
        private const val NOTIFICATION_ID = 2001
        private const val ACTION_START = "tiea207.projekti.action.START_LOCATION_UPDATES"
        private const val ACTION_STOP = "tiea207.projekti.action.STOP_LOCATION_UPDATES"

        fun startService(context: Context) {
            // Check permissions; if missing, stop the service and remove notification.
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED ||
                ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.w("LocationUpdateService", "Missing permissions")
                Log.w("LocationUpdateService", "LocationUpdateService not started")
                return
            }

            val intent = Intent(context, LocationUpdateService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, LocationUpdateService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private var locationCallback: LocationCallback? = null

    override fun onCreate() {
        super.onCreate()

        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            // TODO: Check if these values are good
            .setMinUpdateDistanceMeters(5f)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startForegroundWithNotification()
            ACTION_STOP -> stopLocationUpdates()
            else -> {
                // If started without action, start updates by default.
                startForegroundWithNotification()
            }
        }
        return START_STICKY
    }

    @SuppressLint("ForegroundServiceType")
    private fun startForegroundWithNotification() {
        val notification =
            buildNotification(getString(R.string.app_name), "Location updates running")
        startForeground(NOTIFICATION_ID, notification)
        startLocationUpdates()
    }

    private fun buildNotification(title: String, text: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel(
                CHANNEL_ID,
                "Location Updates",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(chan)
        }
    }

    private fun startLocationUpdates() {
        if (locationCallback != null) return // already started no need to callAgain

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                for (loc in result.locations) {
                    handleNewLocation(loc)
                }
            }
        }

        fusedClient.requestLocationUpdates(
            locationRequest,
            locationCallback as LocationCallback,
            Looper.getMainLooper()
        )
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedClient.removeLocationUpdates(it) }
        locationCallback = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    @SuppressLint("MissingPermission")
    private fun handleNewLocation(location: Location) {
        _locationUpdates.value = location
        LocationRepository.setLatest(location)

        // Update the ongoing notification with latest coordinates.
        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        if (canPost) {
            val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            manager.notify(
                NOTIFICATION_ID,
                buildNotification(
                    getString(R.string.app_name),
                    "Lat: ${location.latitude}, Lon: ${location.longitude}"
                )
            )
        }
    }

    override fun onDestroy() {
        stopLocationUpdates()
        super.onDestroy()
    }
}