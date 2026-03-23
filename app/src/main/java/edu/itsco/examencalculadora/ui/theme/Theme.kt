package edu.itsco.examencalculadora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EsquemaOscuro = darkColorScheme(
    primary      = Naranja,
    secondary    = GrisClaro,
    tertiary     = GrisBoton,
    background   = Negro,
    surface      = GrisOscuro,
    onPrimary    = Blanco,
    onBackground = Blanco,
    onSurface    = Blanco
)

@Composable
fun CalculadoraAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaOscuro,
        typography  = Typography,
        content     = content
    )
}
