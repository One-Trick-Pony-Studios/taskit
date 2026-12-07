package me.bhaad.taskit.ui.screens

import android.app.StatusBarManager
import android.content.ActivityNotFoundException
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.launch
import me.bhaad.taskit.R
import me.bhaad.taskit.ui.components.TaskItHeader
import me.bhaad.taskit.ui.theme.GradientGreen4D
import me.bhaad.taskit.ui.theme.GradientGreen66
import me.bhaad.taskit.ui.theme.GradientGreen80
import me.bhaad.taskit.ui.theme.GradientLime4D
import me.bhaad.taskit.ui.theme.GradientLime66
import me.bhaad.taskit.ui.theme.GradientLime80
import me.bhaad.taskit.ui.theme.GradientYellow4D
import me.bhaad.taskit.ui.theme.GradientYellow66
import me.bhaad.taskit.ui.theme.GradientYellow80
import me.bhaad.taskit.ui.theme.TaskItGreen

@Composable
fun HomeScreen(
    onCreateFromText: (String) -> Unit,
    onRequestAddTile: ((Int) -> Unit) -> Unit,
    onOpenOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sdkInt = Build.VERSION.SDK_INT
    val minLayeredSdk = 30
    var showManualTileDialog by remember { mutableStateOf(false) }

    val gifImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    val clipboardEmptyMsg = stringResource(R.string.clipboard_empty)
    val tileAddedMsg = stringResource(R.string.tile_added_success)
    val tileAlreadyAddedMsg = stringResource(R.string.tile_already_added)
    val noBrowserMsg = stringResource(R.string.no_browser_found)

    if (showManualTileDialog) {
        AlertDialog(
            onDismissRequest = { showManualTileDialog = false },
            title = { Text(text = stringResource(R.string.how_to_add_tile), fontWeight = FontWeight.Bold) },
            text = { Text(text = stringResource(R.string.manual_tile_guide)) },
            confirmButton = {
                TextButton(onClick = { showManualTileDialog = false }) {
                    Text(text = stringResource(R.string.done), color = TaskItGreen, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            TaskItHeader()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color.White)
            ) {
                // Base gradient layer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 24.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                0.0f to GradientYellow80,
                                0.5f to GradientLime80,
                                0.9f to GradientGreen80
                            )
                        )
                )

                // Additional layered gradients on Android 11+ (API 30+)
                if (sdkInt >= minLayeredSdk) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = 20.dp, y = 20.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    0.0f to GradientYellow4D,
                                    0.5f to GradientLime4D,
                                    0.9f to GradientGreen4D
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = 40.dp, y = 40.dp)
                            .clip(RoundedCornerShape(topStart = 24.dp))
                            .background(
                                brush = Brush.verticalGradient(
                                    0.0f to GradientYellow66,
                                    0.5f to GradientLime66,
                                    0.9f to GradientGreen66
                                )
                            )
                    )
                }

                // Foreground content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.weight(2f))

                    if (sdkInt >= minLayeredSdk) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(R.drawable.homepage_calendar_animated)
                                .build(),
                            imageLoader = gifImageLoader,
                            contentDescription = null,
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.homepage_calendar),
                            contentDescription = null,
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(R.string.home_title),
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 48.dp)
                    )

                    Spacer(modifier = Modifier.weight(2f))

                    ElevatedButton(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clipText = clipboard.primaryClip
                                ?.takeIf { it.itemCount > 0 }
                                ?.getItemAt(0)
                                ?.coerceToText(context)
                                ?.toString()
                                ?.trim()

                            if (clipText.isNullOrEmpty()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar(clipboardEmptyMsg)
                                }
                            } else {
                                onCreateFromText(clipText)
                            }
                        },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = Color.White,
                            contentColor = TaskItGreen
                        ),
                        elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 4.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AssignmentTurnedIn,
                            contentDescription = null,
                            tint = TaskItGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.create_from_clipboard),
                            color = TaskItGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (sdkInt >= Build.VERSION_CODES.TIRAMISU) {
                        ElevatedButton(
                            onClick = {
                                onRequestAddTile { statusCode ->
                                    val msg = when (statusCode) {
                                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED -> tileAddedMsg
                                        StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED -> tileAlreadyAddedMsg
                                        else -> null
                                    }
                                    if (msg != null) {
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color.White,
                                contentColor = TaskItGreen
                            ),
                            elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 3.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddCircleOutline,
                                contentDescription = null,
                                tint = TaskItGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.add_quick_settings_tile),
                                color = TaskItGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        ElevatedButton(
                            onClick = { showManualTileDialog = true },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.elevatedButtonColors(
                                containerColor = Color.White,
                                contentColor = TaskItGreen
                            ),
                            elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 3.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddCircleOutline,
                                contentDescription = null,
                                tint = TaskItGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.how_to_add_tile),
                                color = TaskItGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (sdkInt < minLayeredSdk) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://youtube.com/shorts/Q_Ia-PNysoE")
                                    )
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        scope.launch { snackbarHostState.showSnackbar(noBrowserMsg) }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TaskItGreen,
                                    contentColor = Color.White
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.watch_tutorial),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(2f))
                }

                // Help button (?) tucked in the bottom right corner
                ElevatedButton(
                    onClick = onOpenOnboarding,
                    shape = CircleShape,
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = Color.White,
                        contentColor = TaskItGreen
                    ),
                    elevation = ButtonDefaults.elevatedButtonElevation(defaultElevation = 4.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(end = 24.dp, bottom = 24.dp)
                        .size(36.dp)
                ) {
                    Text(
                        text = "?",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TaskItGreen
                    )
                }
            }
        }
    }
}
