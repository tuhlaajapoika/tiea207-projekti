package tiea207.projekti.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * A composable that requests the essential permissions from the user via system's permission request dialog.
 * Use to block the screen and inform the user why the app needs the permissions.
 *
 * @param getMissingPermissions A lambda that returns the list of permissions to request.
 * @param onPermissionResult A lambda callback to handle the results from the permission dialog.
 */
@Deprecated("Prefer the standard system dialog instead")
@Composable
fun PermissionsPrompt(
    getMissingPermissions: () -> Array<String>,
    onPermissionResult: (result: Map<String, Boolean>) -> Unit,
) {
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = onPermissionResult // Passed ViewModel function
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp), // Add padding for the content inside
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sijaintilupa vaaditaan paikannuksen ja reittien tallennuksen käyttämiseksi.",
            style = MaterialTheme.typography.titleMedium, // Use themed typography
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Button(onClick = {
            val missingPermissions = getMissingPermissions()
            if (missingPermissions.isNotEmpty()) {
                permissionLauncher.launch(missingPermissions)
            }
        }) {
            Text("Myönnä luvat")
        }
    }
//    Box {
//        Column(
//            modifier = Modifier.fillMaxSize(),
//            verticalArrangement = Arrangement.Center,
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            Text(
//                text = "Sijaintilupa vaaditaan kartan ja reittien tallennuksen käyttämiseksi.",
//                textAlign = TextAlign.Center,
//                modifier = Modifier.padding(16.dp)
//            )
//            Button(onClick = {
//                val missingPermissions = getMissingPermissions() // Passed ViewModel function
//                if (missingPermissions.isNotEmpty()) {
//                    permissionLauncher.launch(missingPermissions)
//                }
//            }) {
//                Text("Hyväksy Käyttöoikeudet")
//            }
//        }
//    }
}