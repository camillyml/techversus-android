package br.ufu.techversus.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Laptop
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.vector.ImageVector

/** Ícone da categoria a partir da chave gravada na base de dados. */
fun categoryIcon(key: String): ImageVector = when (key.lowercase()) {
    "laptop", "notebook" -> Icons.Outlined.Laptop
    "smartphone", "phone" -> Icons.Outlined.Smartphone
    "car", "vehicle" -> Icons.Outlined.DirectionsCar
    "cloud" -> Icons.Outlined.Cloud
    else -> Icons.Outlined.Category
}

/** Ícone do critério a partir da chave gravada na base de dados. */
fun criterionIcon(key: String): ImageVector = when (key.lowercase()) {
    "price" -> Icons.Outlined.LocalOffer
    "performance" -> Icons.Outlined.Speed
    "battery" -> Icons.Outlined.BatteryFull
    "weight" -> Icons.Outlined.Scale
    "quality" -> Icons.Outlined.StarBorder
    "camera" -> Icons.Outlined.PhotoCamera
    "storage" -> Icons.Outlined.SdStorage
    else -> Icons.Outlined.Tune
}
