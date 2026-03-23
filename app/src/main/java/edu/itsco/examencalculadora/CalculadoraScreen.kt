package edu.itsco.examencalculadora

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ── Colores iPhone ────────────────────────────────────────────────────────────
private val Negro        = Color(0xFF000000)
private val GrisOscuro   = Color(0xFF1C1C1E)
private val GrisBoton    = Color(0xFF333333)
private val GrisClaro    = Color(0xFFA5A5A5)
private val Naranja      = Color(0xFFFF9F0A)
private val Blanco       = Color(0xFFFFFFFF)
private val TextoApagado = Color(0xFF888888)

// ── Filas de botones ──────────────────────────────────────────────────────────
private val filaBotones = listOf(
    listOf("C", "+/-", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "=")
)
private val grupoOperadores = setOf("÷", "×", "−", "+", "=")
private val grupoSuperior   = setOf("C", "+/-", "%")

@Composable
fun CalculadoraScreen() {

    var numeroPantalla  by remember { mutableStateOf("0") }
    var numeroMemoria   by remember { mutableStateOf("0") }
    var operadorActivo  by remember { mutableStateOf("") }
    var ingresandoNuevo by remember { mutableStateOf(false) }
    var tapsCero        by remember { mutableIntStateOf(0) }

    fun limpiar(v: Double): String {
        if (v.isNaN() || v.isInfinite()) return "Error"
        val entero = v.toLong()
        return if (v == entero.toDouble()) entero.toString()
        else "%.8f".format(v).trimEnd('0').trimEnd('.')
    }

    fun resolver(a: Double, b: Double, op: String) = when (op) {
        "+"  -> a + b
        "−"  -> a - b
        "×"  -> a * b
        "÷"  -> if (b != 0.0) a / b else Double.NaN
        else -> b
    }

    fun procesarTecla(tecla: String) {
        if (numeroPantalla == "Error" && tecla != "C") {
            numeroPantalla = "0"
        }

        when (tecla) {

            "C" -> {
                tapsCero++
                val conteo = tapsCero
                CoroutineScope(Dispatchers.Main + Job()).launch {
                    delay(450)
                    if (tapsCero == conteo) tapsCero = 0
                }
                if (tapsCero >= 2) {
                    // Doble toque → borra memoria completa
                    numeroPantalla = "0"; numeroMemoria = "0"
                    operadorActivo = ""; ingresandoNuevo = false; tapsCero = 0
                } else {
                    // Un toque → limpia solo la pantalla
                    numeroPantalla = "0"; ingresandoNuevo = false
                }
            }

            "+/-" -> {
                if (numeroPantalla != "0")
                    numeroPantalla = if (numeroPantalla.startsWith("-"))
                        numeroPantalla.drop(1) else "-$numeroPantalla"
            }

            "%" -> {
                val v = numeroPantalla.toDoubleOrNull() ?: return
                numeroPantalla = limpiar(v / 100)
            }

            in grupoOperadores - "=" -> {
                // Si ya hay operación pendiente y no estamos esperando → calcula primero
                if (operadorActivo.isNotEmpty() && !ingresandoNuevo) {
                    val a = numeroMemoria.toDoubleOrNull() ?: 0.0
                    val b = numeroPantalla.toDoubleOrNull() ?: 0.0
                    numeroPantalla = limpiar(resolver(a, b, operadorActivo))
                }
                numeroMemoria  = numeroPantalla
                operadorActivo = tecla
                ingresandoNuevo = true   // pantalla se borrará al siguiente dígito
            }

            "=" -> {
                if (operadorActivo.isEmpty()) return
                val a = numeroMemoria.toDoubleOrNull() ?: 0.0
                val b = numeroPantalla.toDoubleOrNull() ?: 0.0
                numeroPantalla  = limpiar(resolver(a, b, operadorActivo))
                numeroMemoria   = "0"; operadorActivo = ""; ingresandoNuevo = false
            }

            "." -> {
                if (ingresandoNuevo) { numeroPantalla = "0."; ingresandoNuevo = false; return }
                if (!numeroPantalla.contains(".")) numeroPantalla += "."
            }

            else -> {
                // Dígito numérico
                numeroPantalla = if (ingresandoNuevo) {
                    ingresandoNuevo = false; tecla
                } else {
                    if (numeroPantalla == "0") tecla else numeroPantalla + tecla
                }
            }
        }
    }

    // ── UI ────────────────────────────────────────────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Negro)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.Bottom
        ) {

            // Display
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp, end = 6.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (operadorActivo.isNotEmpty()) {
                    Text(
                        text = "$numeroMemoria $operadorActivo",
                        color = TextoApagado,
                        fontSize = 20.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val tamano = when {
                    numeroPantalla.length > 11 -> 32.sp
                    numeroPantalla.length > 7  -> 52.sp
                    else                       -> 72.sp
                }
                Text(
                    text = numeroPantalla,
                    color = Blanco,
                    fontSize = tamano,
                    fontWeight = FontWeight.Thin,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Botones
            filaBotones.forEach { fila ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    fila.forEach { etiqueta ->
                        val esOp      = etiqueta in grupoOperadores
                        val esSuperior = etiqueta in grupoSuperior
                        val fondoBase = when {
                            esOp       -> Naranja
                            esSuperior -> GrisClaro
                            else       -> GrisBoton
                        }
                        // Operador activo se pone blanco
                        val fondo = if (esOp && etiqueta == operadorActivo && ingresandoNuevo)
                            Blanco else fondoBase
                        val tinte = when {
                            esOp && etiqueta == operadorActivo && ingresandoNuevo -> Naranja
                            esSuperior -> Negro
                            else       -> Blanco
                        }

                        if (etiqueta == "0") {
                            // Botón cero ancho doble
                            Box(
                                modifier = Modifier
                                    .width(133.dp)
                                    .height(62.dp)
                                    .clip(CircleShape)
                                    .background(GrisBoton)
                                    .pointerInput(Unit) {
                                        detectTapGestures(onTap = { procesarTecla("0") })
                                    },
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = "0",
                                    color = Blanco,
                                    fontSize = 24.sp,
                                    modifier = Modifier.padding(start = 24.dp)
                                )
                            }
                        } else if (etiqueta == "C") {
                            // Botón C — un toque limpia, doble toque borra memoria
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(GrisClaro)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap       = { procesarTecla("C") },
                                            onDoubleTap = {
                                                numeroPantalla = "0"; numeroMemoria = "0"
                                                operadorActivo = ""; ingresandoNuevo = false
                                                tapsCero = 0
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "C",
                                    color = Negro,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(fondo)
                                    .pointerInput(etiqueta) {
                                        detectTapGestures(onTap = { procesarTecla(etiqueta) })
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = etiqueta,
                                    color = tinte,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000)
@Composable
private fun Vista() {
    CalculadoraScreen()
}
