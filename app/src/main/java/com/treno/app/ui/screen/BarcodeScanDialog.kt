package com.treno.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.treno.app.data.entity.FoodItemEntity
import com.treno.app.data.nutrition.BarcodeLookupResult
import com.treno.app.data.nutrition.normalizarCodigoBarras
import com.treno.app.ui.theme.Amber
import com.treno.app.ui.theme.BrandGreen
import com.treno.app.ui.theme.TrenoBorder
import com.treno.app.ui.theme.TrenoMuted
import com.treno.app.ui.theme.TrenoSurface
import com.treno.app.ui.theme.TrenoSurface2
import com.treno.app.ui.theme.TrenoText
import kotlinx.coroutines.launch

private fun opcionesEscaneo(): ScanOptions = ScanOptions()
    .setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
    .setPrompt("Apunta al código de barras del producto")
    .setBeepEnabled(false)
    .setOrientationLocked(false)
    .setBarcodeImageEnabled(false)

/**
 * Busca un alimento por código de barras: con la cámara (ZXing, escaneo local sin conexión)
 * o escribiendo el número EAN/UPC a mano como alternativa. Al encontrarlo [onFound] recibe
 * el alimento para abrir directamente el diálogo de añadir al diario.
 */
@Composable
internal fun BarcodeLookupDialog(
    pais: String?,
    onDismiss: () -> Unit,
    onLookup: suspend (String, String?) -> BarcodeLookupResult,
    onFound: (FoodItemEntity) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var manual by remember { mutableStateOf("") }
    var buscando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val buscar: (String) -> Unit = { entrada ->
        if (!buscando) {
            val codigo = normalizarCodigoBarras(entrada)
            if (codigo == null) {
                error = "Código no válido: escribe entre 8 y 14 dígitos."
            } else {
                manual = codigo
                scope.launch {
                    buscando = true
                    error = null
                    val res = runCatching { onLookup(codigo, pais) }.getOrElse {
                        BarcodeLookupResult(aviso = "No se pudo consultar el producto. Revisa la conexión.")
                    }
                    buscando = false
                    val food = res.food
                    if (food != null) {
                        onFound(food)
                    } else {
                        error = res.aviso ?: "No encontramos ese producto o no tiene datos de calorías."
                    }
                }
            }
        }
    }

    val scanLauncher = rememberLauncherForActivityResult(ScanContract()) { result ->
        val contenido = result.contents?.trim()
        if (!contenido.isNullOrEmpty()) {
            manual = contenido.take(20)
            buscar(contenido)
        }
    }
    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { concedido ->
        if (concedido) {
            scanLauncher.launch(opcionesEscaneo())
        } else {
            error = "Sin permiso de cámara no se puede escanear. Puedes escribir el código a mano."
        }
    }
    val lanzarEscaner: () -> Unit = {
        if (buscando) {
            // Hay una consulta en curso; se ignora el toque.
        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            scanLauncher.launch(opcionesEscaneo())
        } else {
            permisoCamara.launch(Manifest.permission.CAMERA)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!buscando) onDismiss() },
        containerColor = TrenoSurface,
        title = {
            Column {
                Text("Código de barras", color = TrenoText, fontWeight = FontWeight.Bold)
                Text(
                    "Escanea el envase o escribe el número EAN/UPC.",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                )
            }
        },
        text = {
            Column {
                val scanShape = RoundedCornerShape(13.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(scanShape)
                        .background(if (buscando) TrenoSurface2 else BrandGreen)
                        .clickable(enabled = !buscando, onClick = lanzarEscaner)
                        .padding(vertical = 12.dp, horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = if (buscando) TrenoMuted else Color(0xFF182108),
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        if (buscando) "Buscando…" else "Escanear con la cámara",
                        color = if (buscando) TrenoMuted else Color(0xFF182108),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "O escribe el código a mano:",
                    color = TrenoMuted,
                    fontSize = 11.sp,
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = manual,
                    onValueChange = { texto ->
                        manual = texto.filter { it.isDigit() || it == ' ' || it == '-' }.take(20)
                        error = null
                    },
                    label = { Text("Código de barras", fontSize = 12.sp) },
                    placeholder = { Text("Ej. 7702001010299", fontSize = 12.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    enabled = !buscando,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Se consulta Open Food Facts solo con el código; si ya lo buscaste antes, funciona sin conexión.",
                    color = TrenoMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                )
                error?.let { mensaje ->
                    Spacer(Modifier.height(8.dp))
                    val shape = RoundedCornerShape(10.dp)
                    Text(
                        mensaje,
                        color = Amber,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .border(1.dp, TrenoBorder, shape)
                            .background(TrenoSurface2)
                            .padding(8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { buscar(manual) },
                enabled = manual.isNotBlank() && !buscando,
            ) {
                Text(
                    if (buscando) "Buscando…" else "Buscar",
                    color = if (manual.isNotBlank() && !buscando) BrandGreen else TrenoMuted,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !buscando) {
                Text("Cancelar", color = TrenoMuted)
            }
        },
    )
}
