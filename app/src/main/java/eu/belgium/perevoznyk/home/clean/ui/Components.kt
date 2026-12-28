package eu.belgium.perevoznyk.home.clean.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalLaundryService
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Toys
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.belgium.perevoznyk.home.clean.data.RoomEntity
import eu.belgium.perevoznyk.home.clean.data.RoomPhotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

fun roomIconVector(key: String): ImageVector = when (key) {
    "living" -> Icons.Default.Weekend
    "kids" -> Icons.Default.Toys
    "study" -> Icons.Default.MenuBook
    "bed" -> Icons.Default.Bed
    "garage" -> Icons.Default.Garage
    "laundry" -> Icons.Default.LocalLaundryService
    "kitchen" -> Icons.Default.Kitchen
    "wc" -> Icons.Default.Wc
    "bath" -> Icons.Default.Bathtub
    "stairs" -> Icons.Default.Stairs
    "garden" -> Icons.Default.Park
    "hall" -> Icons.Default.DoorFront
    "storage" -> Icons.Default.Inventory2
    "dining" -> Icons.Default.Restaurant
    "wardrobe" -> Icons.Default.Checkroom
    else -> Icons.Default.Home
}

/** Suggests a predefined icon for a typical room name. */
fun suggestIconKey(roomName: String): String {
    val n = roomName.lowercase()
    return when {
        "living" in n -> "living"
        "kid" in n -> "kids"
        "study" in n -> "study"
        "bedroom" in n -> "bed"
        "garage" in n -> "garage"
        "laundry" in n -> "laundry"
        "kitchen" in n -> "kitchen"
        n == "wc" || "toilet" in n -> "wc"
        "bath" in n -> "bath"
        "stair" in n -> "stairs"
        "garden" in n -> "garden"
        "entrance" in n || "hall" in n -> "hall"
        "storage" in n -> "storage"
        "dining" in n -> "dining"
        "wardrobe" in n -> "wardrobe"
        else -> "home"
    }
}

/** Shows a room's gallery picture if it has one, otherwise its predefined icon. A null room is the whole house. */
@Composable
fun RoomIcon(room: RoomEntity?, size: Dp = 40.dp) {
    val context = LocalContext.current
    val photoPath = room?.galleryPhotoUri
    val bitmap by produceState<ImageBitmap?>(initialValue = null, photoPath) {
        value = if (photoPath == null) null else withContext(Dispatchers.IO) {
            RoomPhotos.loadBitmap(context, photoPath, 192)?.asImageBitmap()
        }
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image,
            contentDescription = room?.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = roomIconVector(room?.predefinedIconKey ?: "home"),
                contentDescription = room?.name,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(if (size < 30.dp) size * 0.72f else size * 0.55f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HcDatePickerDialog(
    initial: LocalDate,
    onDismiss: () -> Unit,
    onPick: (LocalDate) -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    onPick(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                }
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = state)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HcTimePickerDialog(
    hour: Int,
    minute: Int,
    onDismiss: () -> Unit,
    onPick: (Int, Int) -> Unit
) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select time") },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onPick(state.hour, state.minute) }) { Text("OK") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
