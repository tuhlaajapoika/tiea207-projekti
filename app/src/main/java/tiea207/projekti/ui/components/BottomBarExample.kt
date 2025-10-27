package tiea207.projekti.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import tiea207.projekti.ui.theme.ProjektiTheme


/**
 * A composable that creates a bottom bar with icons for navigation.
 *
 * This function is left as a reference to demonstrate the use of icons and alignment in Compose,
 * and will be removed in the future.
 */
// https://developer.android.com/develop/ui/compose/components/icon-button#basic-example
@Deprecated("Replaced by NavigationBar()", level = DeprecationLevel.WARNING)
@Composable
fun BottomBarExample() {
    BottomAppBar(
        modifier = Modifier.consumeWindowInsets(
            androidx.compose.foundation.layout.WindowInsets.safeContent.only(
                WindowInsetsSides.Horizontal
            )
        ),
        actions = {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ },
                        //modifier = Modifier.size(40.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Show favourites")
                    }
                    Text(
                        text = "Favourites", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ }, // onClick >> change to FilledIconButton for eg.
                        //modifier = Modifier.padding(vertical = 12.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Filled.FiberManualRecord, contentDescription = "Record trail")
                    }
                    Text(
                        text = "Record", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
                Column(
                    modifier = Modifier.weight(0.33f),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    FilledTonalIconButton(
                        onClick = { /* do something */ },
                        //modifier = Modifier.size(40.dp),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.List,
                            contentDescription = "List trails",
                        )
                    }
                    Text(
                        text = "List", style = TextStyle(
                            platformStyle = PlatformTextStyle(
                                includeFontPadding = false
                            )
                        )
                    )
                }
            }
        }
    )
}

@Preview()
@Composable
fun BottomBarPreview() {
    ProjektiTheme {
        BottomBarExample()
    }
}