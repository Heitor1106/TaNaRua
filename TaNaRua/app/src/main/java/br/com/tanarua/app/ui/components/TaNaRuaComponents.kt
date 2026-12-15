package br.com.tanarua.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val AzulPrimario = Color(0xFF0E6EE8)
val AzulEscuro = Color(0xFF091B36)
val AzulOnda = Color(0xFF2B84EA)
val PrediosSilhueta = Color(0xFFC5C9EB)
val BordaCampo = Color(0xFFD0D7E6)
val TextoCinza = Color(0xFF7A828E)

@Composable
fun TaNaRuaLogo(
    mostrarSubtitulo: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Ícone composto: Pin de localização urbano + Celular com check azul
        Canvas(modifier = Modifier.size(width = 150.dp, height = 120.dp)) {
            val w = size.width
            val h = size.height

            // Pin azul-marinho
            val pinCenterX = w * 0.44f
            val pinCenterY = h * 0.42f
            val pinRadius = h * 0.34f

            val pinPath = Path().apply {
                moveTo(pinCenterX, h * 0.94f)
                cubicTo(
                    pinCenterX - pinRadius * 0.5f, h * 0.72f,
                    pinCenterX - pinRadius, pinCenterY + pinRadius * 0.4f,
                    pinCenterX - pinRadius, pinCenterY
                )
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(
                        left = pinCenterX - pinRadius,
                        top = pinCenterY - pinRadius,
                        right = pinCenterX + pinRadius,
                        bottom = pinCenterY + pinRadius
                    ),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 180f,
                    forceMoveTo = false
                )
                cubicTo(
                    pinCenterX + pinRadius, pinCenterY + pinRadius * 0.4f,
                    pinCenterX + pinRadius * 0.5f, h * 0.72f,
                    pinCenterX, h * 0.94f
                )
                close()
            }
            drawPath(pinPath, color = AzulEscuro)

            // Interior branco do pin
            drawCircle(
                color = Color.White,
                radius = pinRadius * 0.78f,
                center = Offset(pinCenterX, pinCenterY)
            )

            // Prédios ao fundo no pin
            drawRect(
                color = Color(0xFF9AC5F4),
                topLeft = Offset(pinCenterX - pinRadius * 0.48f, pinCenterY - pinRadius * 0.15f),
                size = Size(pinRadius * 0.28f, pinRadius * 0.55f)
            )
            drawRect(
                color = Color(0xFFB5D5F8),
                topLeft = Offset(pinCenterX - pinRadius * 0.16f, pinCenterY - pinRadius * 0.28f),
                size = Size(pinRadius * 0.30f, pinRadius * 0.68f)
            )

            // Árvore verde à direita dentro do pin
            drawCircle(
                color = Color(0xFF199A58),
                radius = pinRadius * 0.24f,
                center = Offset(pinCenterX + pinRadius * 0.35f, pinCenterY - pinRadius * 0.05f)
            )

            // Poste de iluminação e luz amarela
            drawLine(
                color = AzulEscuro,
                start = Offset(pinCenterX - pinRadius * 0.35f, pinCenterY + pinRadius * 0.42f),
                end = Offset(pinCenterX - pinRadius * 0.35f, pinCenterY - pinRadius * 0.45f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = AzulEscuro,
                start = Offset(pinCenterX - pinRadius * 0.35f, pinCenterY - pinRadius * 0.45f),
                end = Offset(pinCenterX - pinRadius * 0.05f, pinCenterY - pinRadius * 0.45f),
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFFFFC107),
                radius = 5f,
                center = Offset(pinCenterX - pinRadius * 0.05f, pinCenterY - pinRadius * 0.38f)
            )

            // Smartphone inclinado à direita
            rotate(degrees = 12f, pivot = Offset(w * 0.72f, h * 0.62f)) {
                val phoneLeft = w * 0.58f
                val phoneTop = h * 0.34f
                val phoneW = w * 0.25f
                val phoneH = h * 0.54f

                drawRoundRect(
                    color = AzulEscuro,
                    topLeft = Offset(phoneLeft, phoneTop),
                    size = Size(phoneW, phoneH),
                    cornerRadius = CornerRadius(16f, 16f)
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(phoneLeft + 7f, phoneTop + 14f),
                    size = Size(phoneW - 14f, phoneH - 28f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                // Círculo azul com check dentro da tela
                val checkCenter = Offset(phoneLeft + phoneW / 2f, phoneTop + phoneH / 2f)
                drawCircle(
                    color = AzulPrimario,
                    radius = phoneW * 0.30f,
                    center = checkCenter
                )
                val checkPath = Path().apply {
                    moveTo(checkCenter.x - 8f, checkCenter.y)
                    lineTo(checkCenter.x - 2f, checkCenter.y + 7f)
                    lineTo(checkCenter.x + 10f, checkCenter.y - 6f)
                }
                drawPath(
                    path = checkPath,
                    color = Color.White,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round)
                )
            }

            // Três traços azuis de sinal no canto superior direito
            drawLine(AzulPrimario, Offset(w * 0.80f, h * 0.22f), Offset(w * 0.85f, h * 0.13f), 5f, StrokeCap.Round)
            drawLine(AzulPrimario, Offset(w * 0.86f, h * 0.27f), Offset(w * 0.94f, h * 0.22f), 5f, StrokeCap.Round)
            drawLine(AzulPrimario, Offset(w * 0.88f, h * 0.34f), Offset(w * 0.96f, h * 0.33f), 5f, StrokeCap.Round)
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Título "Tá na Rua"
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Tá na ",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro,
                letterSpacing = (-1).sp
            )
            Text(
                text = "Rua",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulPrimario,
                letterSpacing = (-1).sp
            )
        }

        if (mostrarSubtitulo) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "GESTÃO URBANA E\nSUSTENTABILIDADE",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = AzulPrimario,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun CidadeSkylineFooter(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
    ) {
        val w = size.width
        val h = size.height

        // Prédios e guindaste em lilás claro
        drawRect(PrediosSilhueta, Offset(0f, h * 0.38f), Size(w * 0.16f, h * 0.62f))
        drawRect(PrediosSilhueta, Offset(w * 0.18f, h * 0.28f), Size(w * 0.18f, h * 0.72f))
        drawRect(PrediosSilhueta, Offset(w * 0.38f, h * 0.45f), Size(w * 0.14f, h * 0.55f))
        drawRect(PrediosSilhueta, Offset(w * 0.54f, h * 0.34f), Size(w * 0.15f, h * 0.66f))
        drawRect(PrediosSilhueta, Offset(w * 0.71f, h * 0.24f), Size(w * 0.16f, h * 0.76f))
        drawRect(PrediosSilhueta, Offset(w * 0.89f, h * 0.40f), Size(w * 0.12f, h * 0.60f))

        // Guindaste à esquerda
        drawLine(PrediosSilhueta, Offset(w * 0.10f, h * 0.38f), Offset(w * 0.10f, h * 0.12f), 6f)
        drawLine(PrediosSilhueta, Offset(w * 0.02f, h * 0.15f), Offset(w * 0.42f, h * 0.15f), 5f)
        drawLine(PrediosSilhueta, Offset(w * 0.10f, h * 0.12f), Offset(w * 0.38f, h * 0.15f), 3f)

        // Onda azul na base
        val wavePath = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(
                w * 0.28f, h * 0.60f,
                w * 0.45f, h * 0.88f,
                w * 0.75f, h * 0.78f
            )
            cubicTo(
                w * 0.88f, h * 0.74f,
                w * 0.95f, h * 0.72f,
                w, h * 0.70f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(wavePath, color = AzulOnda)
    }
}

@Composable
fun TaNaRuaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    var senhaVisivel by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        placeholder = {
            Text(text = placeholder, color = Color(0xFFB0B7C3), fontSize = 15.sp)
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = AzulEscuro,
                modifier = Modifier.size(22.dp)
            )
        },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { senhaVisivel = !senhaVisivel }) {
                    Icon(
                        imageVector = if (senhaVisivel) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
                        contentDescription = "Mostrar ou ocultar senha",
                        tint = AzulEscuro
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !senhaVisivel) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AzulPrimario,
            unfocusedBorderColor = BordaCampo,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedTextColor = AzulEscuro,
            unfocusedTextColor = AzulEscuro
        )
    )
}