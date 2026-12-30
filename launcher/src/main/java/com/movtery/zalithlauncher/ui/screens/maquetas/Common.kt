// Modificado por 71x7 (2026). GPL-3.0
package com.movtery.zalithlauncher.ui.screens.maquetas

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.movtery.zalithlauncher.R

internal val Panel = Color(0xD90E0E0E)
internal val Line = Color.White.copy(alpha = 0.28f)
internal val PanelShape = RoundedCornerShape(12.dp)

/** Caja oscura con borde fino, base de todas las pantallas. */
@Composable
internal fun PanelBox(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(modifier, shape = PanelShape, color = Panel, contentColor = Color.White,
        border = BorderStroke(1.dp, Line)) {
        Column(content = content)
    }
}

/** Fila de la barra lateral: marca blanca a la izquierda cuando está elegida. */
@Composable
internal fun SideRow(icon: Int, title: String, count: Int? = null, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(44.dp).clip(PanelShape)
            .background(if (selected) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).height(28.dp).background(if (selected) Color.White else Color.Transparent))
        Icon(painterResource(icon), null, Modifier.padding(start = 12.dp).size(22.dp))
        Text(title, Modifier.weight(1f).padding(start = 12.dp), maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
        if (count != null) Text("$count", Modifier.padding(end = 12.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
internal fun SearchField(value: String, hint: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier, singleLine = true,
        shape = PanelShape,
        placeholder = { Text(hint) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), null) },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Panel, unfocusedContainerColor = Panel,
            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
            focusedBorderColor = Color.White, unfocusedBorderColor = Line
        )
    )
}

/** Botón con menú desplegable de opciones. */
@Composable
internal fun Choice(label: String, options: List<String>, onPick: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, shape = PanelShape,
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Panel, contentColor = Color.White)) {
            Text(label, maxLines = 1)
            Icon(painterResource(R.drawable.ic_keyboard_arrow_down), null)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { index, text ->
                DropdownMenuItem(text = { Text(text) }, onClick = { open = false; onPick(index) })
            }
        }
    }
}
