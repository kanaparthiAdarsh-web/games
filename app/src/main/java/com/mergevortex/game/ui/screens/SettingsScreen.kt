package com.mergevortex.game.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mergevortex.game.game.SoundEngine
import com.mergevortex.game.ui.components.BackgroundParticleSystem
import com.mergevortex.game.ui.components.BannerAdView
import com.mergevortex.game.ui.theme.BackgroundDark
import com.mergevortex.game.ui.theme.NeonCyan
import com.mergevortex.game.ui.theme.NeonMagenta
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: com.mergevortex.game.game.GameViewModel,
    soundEngine: SoundEngine,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val isSoundEnabled by soundEngine.soundEnabledFlow.collectAsState(initial = true)
    val coroutineScope = rememberCoroutineScope()

    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize().background(BackgroundDark)) {
        BackgroundParticleSystem()
        
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            BannerAdView()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "SETTINGS",
                    color = NeonCyan,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 64.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "SOUND EFFECTS", color = androidx.compose.ui.graphics.Color.White, fontSize = 20.sp)
                    Switch(
                        checked = isSoundEnabled,
                        onCheckedChange = {
                            coroutineScope.launch {
                                soundEngine.toggleSound()
                            }
                            if (it) soundEngine.playClick()
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = BackgroundDark,
                            checkedTrackColor = NeonCyan,
                            uncheckedThumbColor = androidx.compose.ui.graphics.Color.Gray,
                            uncheckedTrackColor = BackgroundDark
                        )
                    )
                }

                Text(
                    text = "COLOR SCHEME",
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp).align(Alignment.Start)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    com.mergevortex.game.game.ColorSchemeMode.entries.forEach { mode ->
                        val isSelected = state.colorSchemeMode == mode
                        Button(
                            onClick = {
                                soundEngine.playClick()
                                viewModel.setColorSchemeMode(mode)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) NeonMagenta else BackgroundDark
                            ),
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, NeonCyan),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = mode.name.replace("_", " "),
                                color = if (isSelected) BackgroundDark else NeonCyan,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

                Button(
                    onClick = {
                        soundEngine.playClick()
                        uriHandler.openUri("https://doc-hosting.flycricket.io/hydrochronos-privacy-policy/401d10cd-2478-4793-9a49-2cdef52823ab/privacy")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(text = "PRIVACY POLICY", color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                }

                Button(
                    onClick = {
                        soundEngine.playClick()
                        onBackClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta)
                ) {
                    Text(text = "BACK TO MENU", color = BackgroundDark, fontWeight = FontWeight.Bold)
                }
            }

            BannerAdView()
        }
    }
}
