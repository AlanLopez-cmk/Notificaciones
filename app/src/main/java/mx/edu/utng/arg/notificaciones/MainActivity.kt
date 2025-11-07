package mx.edu.utng.arg.notificaciones


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.edu.utng.arg.notificaciones.domain.models.NotificationCategory
import mx.edu.utng.arg.notificaciones.utils.AppNotificationManager

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configurar la UI de Jetpack Compose
        setContent {
            MaterialTheme {
                NotificationScreen()
            }
        }
    }
}

/**
 *  Pantalla principal con categorías y estadísticas 🧠
 */
@Composable
fun NotificationScreen() {
    var notificationCount by remember { mutableStateOf(0) }
    var selectedCategory by remember { mutableStateOf<NotificationCategory?>(null) }
    val context = LocalContext.current
    val notificationManager = remember { AppNotificationManager(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado
        Text(
            text = "🔔 Notificaciones Inteligentes",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Elige tu tipo de motivación favorita",
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Selector de Categorías
        CategorySelector(
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Botón Principal
        Button(
            onClick = {
                if (selectedCategory != null) {
                    notificationManager.sendNotificationByCategory(selectedCategory!!)
                } else {
                    notificationManager.sendRandomNotification()
                }
                notificationCount++
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = if (selectedCategory != null) {
                    "📬 Enviar ${getCategoryName(selectedCategory!!)}"
                } else {
                    "🎲 Sorpréndeme"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Estadísticas
        StatsCard(
            notificationCount = notificationCount,
            availableMessages = notificationManager.getAvailableMessagesCount()
        )

        // Consejo
        TipCard()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategorySelector(
    selectedCategory: NotificationCategory?,
    onCategorySelected: (NotificationCategory?) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Categorías:",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(12.dp))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryChip(
                label = "🌟 Todas",
                isSelected = selectedCategory == null,
                onClick = { onCategorySelected(null) }
            )

            NotificationCategory.values().forEach { category ->
                CategoryChip(
                    label = "${getCategoryEmoji(category)} ${getCategoryName(category)}",
                    isSelected = selectedCategory == category,
                    onClick = { onCategorySelected(category) }
                )
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text = label, fontSize = 13.sp) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Composable
fun StatsCard(notificationCount: Int, availableMessages: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(icon = "📨", value = "$notificationCount", label = "Enviadas")
            Divider(
                modifier = Modifier
                    .height(60.dp)
                    .width(1.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f)
            )
            StatItem(icon = "📚", value = "$availableMessages", label = "Disponibles")
        }
    }
}

@Composable
fun StatItem(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = icon, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
fun TipCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "💡", fontSize = 28.sp, modifier = Modifier.padding(end = 12.dp))
            Column {
                Text(
                    text = "¿Sabías qué?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Puedes personalizar los mensajes en NotificationRepository.kt",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

fun getCategoryName(category: NotificationCategory): String = when (category) {
    NotificationCategory.REMINDER -> "Recordatorio"
    NotificationCategory.MOTIVATION -> "Motivación"
    NotificationCategory.ACHIEVEMENT -> "Logro"
    NotificationCategory.WARNING -> "Advertencia"
    NotificationCategory.TIP -> "Consejo"
}

fun getCategoryEmoji(category: NotificationCategory): String = when (category) {
    NotificationCategory.REMINDER -> "⏰"
    NotificationCategory.MOTIVATION -> "💪"
    NotificationCategory.ACHIEVEMENT -> "🏆"
    NotificationCategory.WARNING -> "⚠️"
    NotificationCategory.TIP -> "💡"
}
