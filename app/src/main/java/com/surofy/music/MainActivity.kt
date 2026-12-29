package com.surofy.music

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private val Ink = Color(0xFF080B18)
private val Violet = Color(0xFF9B7BFF)
private val Cyan = Color(0xFF5DE2E7)
private val Glass = Color(0x24FFFFFF)

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val exo = ExoPlayer.Builder(this).build()
        player = exo
        setContent { SurofyApp(exo) }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@Composable
fun SurofyApp(player: ExoPlayer) {
    var tab by remember { mutableStateOf("Home") }
    var mode by remember { mutableStateOf("Offline") }
    var title by remember { mutableStateOf("Choose your first track") }
    var artist by remember { mutableStateOf("Your sound, your space") }
    var playing by remember { mutableStateOf(false) }
    var streamUrl by remember { mutableStateOf("") }
    var showUrl by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                player.setMediaItem(MediaItem.fromUri(uri))
                player.prepare()
                player.play()
                title = uri.lastPathSegment?.substringAfterLast('/') ?: "Local audio"
                artist = "Playing from your device"
                playing = true
                error = ""
            } catch (e: Exception) {
                error = "Could not open this audio file."
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Ink,
            surface = Color(0xFF171A2D),
            primary = Violet,
            secondary = Cyan
        )
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(Color(0xFF171638), Ink, Color(0xFF071D2C))))
        ) {
            Box(Modifier.size(230.dp).offset((-70).dp, 70.dp).blur(75.dp).background(Violet.copy(0.22f), CircleShape))
            Box(Modifier.size(200.dp).align(Alignment.BottomEnd).offset(65.dp, (-100).dp).blur(75.dp).background(Cyan.copy(0.16f), CircleShape))
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("SUROFY", fontSize = 26.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp, color = Color.White)
                        Text("FEEL EVERY FREQUENCY", fontSize = 9.sp, letterSpacing = 2.sp, color = Cyan)
                    }
                    GlassIcon(Icons.Default.NotificationsNone) {}
                    Spacer(Modifier.width(10.dp))
                    GlassIcon(Icons.Default.AccountCircle) {}
                }
                Row(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Good evening", color = Color.White.copy(0.65f), fontSize = 13.sp)
                        Text("Find your rhythm.", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        Modifier
                            .clip(CircleShape)
                            .background(Glass)
                            .border(1.dp, Color.White.copy(0.12f), CircleShape)
                            .padding(4.dp)
                    ) {
                        listOf("Online", "Offline").forEach { item ->
                            Text(
                                item,
                                Modifier
                                    .clip(CircleShape)
                                    .background(if (mode == item) Violet else Color.Transparent)
                                    .clickable { mode = item }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f).padding(horizontal = 20.dp)) {
                    GlassPanel(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (mode == "Offline") "YOUR MUSIC, EVERYWHERE" else "DISCOVER NEW SOUNDS",
                                    color = Cyan, fontSize = 9.sp, letterSpacing = 1.5.sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    if (mode == "Offline") "Play from your\nown collection." else "Stream your\nnext favourite.",
                                    color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(15.dp))
                                Button(
                                    onClick = {
                                        if (mode == "Offline") picker.launch(arrayOf("audio/*"))
                                        else showUrl = true
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(if (mode == "Offline") Icons.Default.FolderOpen else Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(7.dp))
                                    Text(if (mode == "Offline") "Choose music" else "Play stream")
                                }
                            }
                            Box(
                                Modifier
                                    .size(112.dp)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(Brush.linearGradient(listOf(Violet.copy(0.65f), Cyan.copy(0.35f)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.GraphicEq, null, tint = Color.White, modifier = Modifier.size(65.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(23.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (mode == "Offline") "Your library" else "Discover",
                            color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            if (mode == "Offline") "DEVICE AUDIO" else "ONLINE SOURCE",
                            color = Cyan, fontSize = 9.sp, letterSpacing = 1.sp
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    if (mode == "Offline") {
                        GlassPanel(Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LibraryMusic, null, tint = Cyan, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Local music", color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text("Choose audio stored on your phone", color = Color.White.copy(0.55f), fontSize = 11.sp)
                                }
                                IconButton(onClick = { picker.launch(arrayOf("audio/*")) }) {
                                    Icon(Icons.Default.Add, null, tint = Color.White)
                                }
                            }
                        }
                    } else {
                        GlassPanel(Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Wifi, null, tint = Cyan)
                            Spacer(Modifier.height(8.dp))
                            Text("Play a direct online stream", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Paste any direct MP3 / AAC / HLS audio URL to stream inside SUROFY.", color = Color.White.copy(0.6f), fontSize = 12.sp)
                            TextButton(onClick = { showUrl = true }) { Text("Enter stream URL") }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Made for your moments", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(listOf("Chill mode", "Focus flow", "Night drive")) { name ->
                            GlassPanel(Modifier.width(130.dp).height(86.dp)) {
                                Icon(Icons.Default.Waves, null, tint = Cyan)
                                Spacer(Modifier.height(7.dp))
                                Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            }
                        }
                    }
                    if (error.isNotBlank()) {
                        Text(error, color = Color(0xFFFF8B9B), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    }
                }
                GlassPanel(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(listOf(Violet, Cyan))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.MusicNote, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
                            Text(artist, color = Color.White.copy(0.55f), fontSize = 10.sp)
                        }
                        IconButton(onClick = {
                            if (player.isPlaying) {
                                player.pause()
                                playing = false
                            } else if (player.mediaItemCount > 0) {
                                player.play()
                                playing = true
                            }
                        }) {
                            Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 25.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Home", "Search", "Library", "Profile").forEach { item ->
                        Column(
                            Modifier.clickable { tab = item }.padding(5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                when (item) {
                                    "Search" -> Icons.Default.Search
                                    "Library" -> Icons.Default.LibraryMusic
                                    "Profile" -> Icons.Default.Person
                                    else -> Icons.Default.Home
                                },
                                null,
                                tint = if (tab == item) Cyan else Color.White.copy(0.5f)
                            )
                            Text(item, color = if (tab == item) Cyan else Color.White.copy(0.5f), fontSize = 9.sp)
                        }
                    }
                }
            }
            if (showUrl) {
                AlertDialog(
                    onDismissRequest = { showUrl = false },
                    title = { Text("Play an online stream") },
                    text = {
                        Column {
                            Text("Paste a direct audio stream URL (MP3/AAC/HLS).", fontSize = 12.sp)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = streamUrl,
                                onValueChange = { streamUrl = it },
                                label = { Text("https://...") },
                                singleLine = true
                            )
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            try {
                                val uri = Uri.parse(streamUrl.trim())
                                require(uri.scheme == "https" || uri.scheme == "http")
                                player.setMediaItem(MediaItem.fromUri(uri))
                                player.prepare()
                                player.play()
                                title = uri.lastPathSegment ?: "Online stream"
                                artist = "Online audio"
                                playing = true
                                error = ""
                                showUrl = false
                            } catch (e: Exception) {
                                error = "Please enter a valid direct audio URL."
                                showUrl = false
                            }
                        }) { Text("Play") }
                    },
                    dismissButton = { TextButton(onClick = { showUrl = false }) { Text("Cancel") } }
                )
            }
        }
    }
}

@Composable
fun GlassPanel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0x35FFFFFF), Color(0x12FFFFFF))))
            .border(1.dp, Color.White.copy(0.16f), RoundedCornerShape(24.dp))
            .padding(16.dp),
        content = content
    )
}

@Composable
fun GlassIcon(icon: ImageVector, onClick: () -> Unit) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(Glass)
            .border(1.dp, Color.White.copy(0.13f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = Color.White)
    }
}
