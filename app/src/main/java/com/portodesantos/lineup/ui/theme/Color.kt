package com.portodesantos.lineup.ui.theme

import androidx.compose.ui.graphics.Color
import com.portodesantos.lineup.data.model.CargoCategory

val PortNavy = Color(0xFF102D43)
val PortTeal = Color(0xFF006B70)
val PortBackground = Color(0xFFF2F6F8)

fun CargoCategory.color(): Color = when (this) {
    CargoCategory.CONTEINERES -> Color(0xFF27679A)
    CargoCategory.GRANEL_SOLIDO -> Color(0xFF806018)
    CargoCategory.GRANEL_LIQUIDO -> Color(0xFF7953A5)
    CargoCategory.CARGA_GERAL -> Color(0xFF14766A)
    CargoCategory.VEICULOS -> Color(0xFF9B4833)
}
