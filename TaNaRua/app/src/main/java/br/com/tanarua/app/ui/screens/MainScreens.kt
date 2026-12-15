package br.com.tanarua.app.ui.screens

import androidx.compose.material.icons.outlined.Info
import androidx.compose.foundation.Canvas
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import android.Manifest
import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.location.Geocoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.tanarua.app.model.CategoriaResponse
import br.com.tanarua.app.model.OcorrenciaRequest
import br.com.tanarua.app.model.OcorrenciaResponse
import br.com.tanarua.app.network.TaNaRuaApi
import br.com.tanarua.app.network.TokenManager
import br.com.tanarua.app.ui.components.*
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import java.util.Locale
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Star
import androidx.compose.foundation.layout.imePadding

private val FundoAzulSuave = Color(0xFFB3D2FA)
private val TextoInativo = Color(0xFFA0A8B8)

data class TipoProblemaUi(
    val titulo: String,
    val palavraChaveApi: String,
    val idFallback: Long,
    val icone: ImageVector,
    val corFundoIcone: Color
)

private val tiposDeProblema = listOf(
    TipoProblemaUi("Lixo", "lixo", 1L, Icons.Outlined.Delete, Color(0xFF7BC4E2)),
    TipoProblemaUi("Buraco", "buraco", 2L, Icons.Outlined.WarningAmber, Color(0xFFD9531E)),
    TipoProblemaUi("Falta de água", "agua", 3L, Icons.Outlined.WaterDrop, Color(0xFF2B84EA)),
    TipoProblemaUi("Falta de energia", "energia", 4L, Icons.Outlined.Bolt, Color(0xFFF5A623)),
    TipoProblemaUi("Iluminação pública", "ilumina", 5L, Icons.Outlined.Lightbulb, Color(0xFFF8B400)),
    TipoProblemaUi("Outros", "outro", 6L, Icons.Outlined.MoreHoriz, Color(0xFF607D8B))
)

// ==========================================
// SHELL PRINCIPAL COM MENU LATERAL E BARRA INFERIOR
// ==========================================
@Composable
fun MainAppShell(
    api: TaNaRuaApi,
    tokenManager: TokenManager,
    onAbrirRegistrar: () -> Unit,
    onAbrirDetalhes: (Long) -> Unit,
    onSair: () -> Unit
) {
    var abaSelecionada by remember { mutableIntStateOf(0) }
    var ocorrencias by remember { mutableStateOf<List<OcorrenciaResponse>>(emptyList()) }
    var minhasOcorrencias by remember { mutableStateOf<List<OcorrenciaResponse>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var mostrarSobre by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    fun recarregarDados() {
        scope.launch {
            carregando = true
            try {
                val resMinhas = api.listarMinhasOcorrencias()
                if (resMinhas.isSuccessful && resMinhas.body() != null) {
                    val listaDoUsuario = resMinhas.body()!!
                    ocorrencias = listaDoUsuario
                    minhasOcorrencias = listaDoUsuario
                }
            } catch (_: Exception) {
            } finally {
                carregando = false
            }
        }
    }

    LaunchedEffect(Unit) {
        recarregarDados()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        scrimColor = Color.Black.copy(alpha = 0.45f),
        drawerContent = {
            MenuLateralDrawer(
                nomeUsuario = tokenManager.getNome(),
                emailUsuario = tokenManager.getEmail().ifBlank { "cidadao@tanarua.com.br" },
                onSelecionarInicio = {
                    mostrarSobre = false
                    abaSelecionada = 0
                    scope.launch { drawerState.close() }
                },
                onAbrirRegistrar = {
                    scope.launch { drawerState.close() }
                    onAbrirRegistrar()
                },
                onSelecionarMapa = {
                    mostrarSobre = false
                    abaSelecionada = 2
                    scope.launch { drawerState.close() }
                },
                onSelecionarMinhas = {
                    mostrarSobre = false
                    abaSelecionada = 1
                    scope.launch { drawerState.close() }
                },
                onSelecionarPerfil = {
                    mostrarSobre = false
                    abaSelecionada = 3
                    scope.launch { drawerState.close() }
                },
                onAbrirSobre = {
                    scope.launch { drawerState.close() }
                    mostrarSobre = true
                },
                onSair = {
                    scope.launch { drawerState.close() }
                    onSair()
                }
            )
        }
    ) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                TaNaRuaBottomBar(
                    abaSelecionada = abaSelecionada,
                    onSelecionarAba = {
                        mostrarSobre = false
                        abaSelecionada = it
                    }
                )
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                if (mostrarSobre) {
                    SobreAppScreen(onVoltar = { mostrarSobre = false })
                } else {
                    when (abaSelecionada) {
                        0 -> HomeScreen(
                            nomeUsuario = tokenManager.getNome(),
                            ocorrencias = ocorrencias,
                            carregando = carregando,
                            onAbrirMenu = { scope.launch { drawerState.open() } },
                            onRegistrarClick = onAbrirRegistrar,
                            onVerTodasClick = { abaSelecionada = 1 },
                            onOcorrenciaClick = onAbrirDetalhes,
                            onAtualizar = { recarregarDados() }
                        )
                        1 -> MinhasOcorrenciasScreen(
                            ocorrencias = minhasOcorrencias,
                            carregando = carregando,
                            onOcorrenciaClick = onAbrirDetalhes,
                            onAtualizar = { recarregarDados() }
                        )
                        2 -> MapaCompletoScreen(
                            ocorrencias = ocorrencias,
                            onOcorrenciaClick = onAbrirDetalhes
                        )
                        3 -> PerfilScreen(
                            nomeUsuario = tokenManager.getNome(),
                            emailUsuario = tokenManager.getEmail().ifBlank { "cidadao@tanarua.com.br" },
                            onAbrirMinhas = { abaSelecionada = 1 },
                            onAbrirSobre = { mostrarSobre = true },
                            onSair = onSair
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// MENU LATERAL (PROTOTIPO CANVA)
// ==========================================
@Composable
fun MenuLateralDrawer(
    nomeUsuario: String,
    emailUsuario: String = "cidadao@tanarua.com.br",
    onSelecionarInicio: () -> Unit,
    onAbrirRegistrar: () -> Unit,
    onSelecionarMapa: () -> Unit,
    onSelecionarMinhas: () -> Unit,
    onSelecionarPerfil: () -> Unit,
    onAbrirSobre: () -> Unit,
    onSair: () -> Unit
) {
    val nomeExibicao = nomeUsuario.trim().ifBlank { "Cidadão" }
    val vermelhoSair = Color(0xFFC53030)

    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerShape = RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxWidth(0.76f)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .imePadding()// <-- Faz a tela subir junto com o teclado
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Cabeçalho com onda azul e marca Tá na Rua
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val wavePath = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.62f)
                        cubicTo(
                            w * 0.72f, h * 0.88f,
                            w * 0.32f, h * 0.35f,
                            0f, h * 0.78f
                        )
                        close()
                    }
                    drawPath(
                        path = wavePath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF90CDF4),
                                Color(0xFF4299E1)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        )
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(AzulEscuro),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Tá na ",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AzulEscuro
                            )
                            Text(
                                text = "Rua",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AzulPrimario
                            )
                        }
                        Text(
                            text = "GESTÃO URBANA E\nSUSTENTABILIDADE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulPrimario,
                            lineHeight = 11.sp
                        )
                    }
                }
            }

            // 2. Perfil resumido (Avatar + Nome + E-mail)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF666666)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFFD9D9D9),
                        modifier = Modifier.size(34.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nomeExibicao,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = emailUsuario,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoInativo,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                color = BordaCampo,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Itens de navegação
            DrawerNavItem(
                icone = Icons.Default.Home,
                titulo = "Início",
                onClick = onSelecionarInicio
            )
            DrawerNavItem(
                icone = Icons.Default.AddCircle,
                titulo = "Registrar ocorrência",
                onClick = onAbrirRegistrar
            )
            DrawerNavItem(
                icone = Icons.Outlined.Map,
                titulo = "Mapa de ocorrências",
                onClick = onSelecionarMapa
            )
            DrawerNavItem(
                icone = Icons.Outlined.Assignment,
                titulo = "Minhas ocorrências",
                onClick = onSelecionarMinhas
            )
            DrawerNavItem(
                icone = Icons.Default.Person,
                titulo = "Meu perfil",
                onClick = onSelecionarPerfil
            )
            DrawerNavItem(
                icone = Icons.Outlined.ErrorOutline,
                titulo = "Sobre o app",
                onClick = onAbrirSobre
            )

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                color = BordaCampo,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // 4. Botão Sair da conta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSair() }
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Sair da conta",
                    tint = vermelhoSair,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Sair da conta",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = vermelhoSair,
                    textDecoration = TextDecoration.Underline
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // 5. Frase de rodapé + Ilustração urbana com ponte
            Text(
                text = "Uma cidade melhor,\ncomeça com você!",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 10.dp)
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val w = size.width
                val h = size.height

                // Céu azul suave
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFEBF5FF), Color(0xFFBEE3F8))
                    ),
                    size = size
                )

                // Prédios ao fundo
                val corPredioFundo = Color(0xFF90CDF4)
                val corPredioFrente = Color(0xFF63B3ED)
                drawRect(corPredioFundo, Offset(w * 0.05f, h * 0.25f), Size(w * 0.12f, h * 0.60f))
                drawRect(corPredioFrente, Offset(w * 0.14f, h * 0.14f), Size(w * 0.13f, h * 0.71f))
                drawRect(corPredioFundo, Offset(w * 0.29f, h * 0.30f), Size(w * 0.11f, h * 0.55f))
                drawRect(corPredioFrente, Offset(w * 0.58f, h * 0.22f), Size(w * 0.12f, h * 0.63f))
                drawRect(corPredioFundo, Offset(w * 0.72f, h * 0.12f), Size(w * 0.14f, h * 0.73f))
                drawRect(corPredioFrente, Offset(w * 0.87f, h * 0.28f), Size(w * 0.10f, h * 0.57f))

                // Rio
                drawRect(
                    color = Color(0xFF4299E1),
                    topLeft = Offset(0f, h * 0.74f),
                    size = Size(w, h * 0.26f)
                )

                // Ponte em arco
                val pontePath = Path().apply {
                    moveTo(w * 0.15f, h * 0.78f)
                    quadraticTo(w * 0.50f, h * 0.52f, w * 0.85f, h * 0.78f)
                    lineTo(w * 0.85f, h * 0.84f)
                    quadraticTo(w * 0.50f, h * 0.60f, w * 0.15f, h * 0.84f)
                    close()
                }
                drawPath(path = pontePath, color = Color(0xFFE2E8F0))

                // Vegetação nas margens
                drawCircle(Color(0xFF68D391), radius = h * 0.16f, center = Offset(w * 0.08f, h * 0.86f))
                drawCircle(Color(0xFF48BB78), radius = h * 0.13f, center = Offset(w * 0.20f, h * 0.90f))
                drawCircle(Color(0xFF68D391), radius = h * 0.16f, center = Offset(w * 0.92f, h * 0.86f))
                drawCircle(Color(0xFF48BB78), radius = h * 0.13f, center = Offset(w * 0.80f, h * 0.90f))
            }
        }
    }
}

@Composable
private fun DrawerNavItem(
    icone: ImageVector,
    titulo: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icone,
            contentDescription = titulo,
            tint = AzulPrimario,
            modifier = Modifier.size(23.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = titulo,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = AzulPrimario,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(20.dp)
        )
    }
}

// ==========================================
// 1. TELA INICIAL (COM GOOGLE MAPS E BOTÃO DO MENU)
// ==========================================
@Composable
fun HomeScreen(
    nomeUsuario: String,
    ocorrencias: List<OcorrenciaResponse>,
    carregando: Boolean,
    onAbrirMenu: () -> Unit,
    onRegistrarClick: () -> Unit,
    onVerTodasClick: () -> Unit,
    onOcorrenciaClick: (Long) -> Unit,
    onAtualizar: () -> Unit
) {
    val primeiroNome = nomeUsuario.trim().split(" ").firstOrNull()?.takeIf { it.isNotBlank() } ?: "cidadão"
    val centroInicial = remember(ocorrencias) {
        ocorrencias.firstOrNull()?.let { LatLng(it.latitude, it.longitude) }
            ?: LatLng(-8.05428, -34.8813)
    }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centroInicial, 13.5f)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        // Topo: Menu (abre drawer) + Logo Tá na Rua + Sino
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onAbrirMenu) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Abrir menu lateral",
                        tint = Color.Black,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = AzulEscuro,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Tá na ",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulEscuro
                    )
                    Text(
                        text = "Rua",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AzulPrimario
                    )
                }

                IconButton(onClick = onAtualizar) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Notificações",
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Saudação
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Olá, $primeiroNome!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "Juntos por uma cidade melhor.",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoInativo
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Botão grande "Registrar ocorrência"
        item {
            Button(
                onClick = onRegistrarClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(26.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = AzulPrimario,
                        modifier = Modifier.padding(3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Registrar ocorrência",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textDecoration = TextDecoration.Underline
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Card com Google Maps interativo e pinos das ocorrências
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, BordaCampo, RoundedCornerShape(18.dp))
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState,
                    uiSettings = MapUiSettings(
                        zoomControlsEnabled = false,
                        myLocationButtonEnabled = false
                    )
                ) {
                    ocorrencias.forEach { oc ->
                        key(oc.id) {
                            Marker(
                                state = rememberMarkerState(position = LatLng(oc.latitude, oc.longitude)),
                                title = oc.categoriaNome,
                                snippet = oc.enderecoTexto
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
        }

        // Cabeçalho "Ocorrências recentes" + "Ver todas"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ocorrências recentes",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "Ver todas",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulPrimario,
                    modifier = Modifier.clickable { onVerTodasClick() }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (carregando && ocorrencias.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AzulPrimario)
                }
            }
        } else if (ocorrencias.isEmpty()) {
            item {
                Text(
                    text = "Nenhuma ocorrência registrada ainda. Toque em \"Registrar ocorrência\" para criar a primeira!",
                    color = TextoCinza,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            }
        } else {
            items(ocorrencias.take(10)) { ocorrencia ->
                OcorrenciaCard(
                    ocorrencia = ocorrencia,
                    onClick = { onOcorrenciaClick(ocorrencia.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun OcorrenciaCard(
    ocorrencia: OcorrenciaResponse,
    onClick: () -> Unit
) {
    val visual = remember(ocorrencia.categoriaNome) {
        tiposDeProblema.firstOrNull {
            ocorrencia.categoriaNome.lowercase().contains(it.palavraChaveApi)
        } ?: tiposDeProblema.last()
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BordaCampo),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(visual.corFundoIcone),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icone,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ocorrencia.categoriaNome,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = ocorrencia.enderecoTexto,
                    fontSize = 13.sp,
                    color = TextoInativo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = ocorrencia.status.replace("_", " "),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoInativo
            )
        }
    }
}

// ==========================================
// 2. TELA REGISTRAR OCORRÊNCIA
// ==========================================
@SuppressLint("MissingPermission")
@Composable
fun RegistrarOcorrenciaScreen(
    api: TaNaRuaApi,
    onVoltar: () -> Unit,
    onOcorrenciaCriada: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var categoriasApi by remember { mutableStateOf<List<CategoriaResponse>>(emptyList()) }
    var tipoSelecionado by remember { mutableStateOf(tiposDeProblema.first()) }
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var enderecoTexto by remember { mutableStateOf("") }
    var latitude by remember { mutableDoubleStateOf(-8.05428) }
    var longitude by remember { mutableDoubleStateOf(-34.8813) }
    var localizacaoCapturada by remember { mutableStateOf(false) }
    var buscandoGps by remember { mutableStateOf(false) }

    var descricao by remember { mutableStateOf("") }
    var gravidade by remember { mutableStateOf("MEDIA") }
    var enviando by remember { mutableStateOf(false) }
    var erroMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val res = api.listarCategorias()
            if (res.isSuccessful && res.body() != null) {
                categoriasApi = res.body()!!
            }
        } catch (_: Exception) {
        }
    }

    // Seletor de foto da galeria do celular
    val galeriaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        fotoUri = uri
    }

    // Função para capturar localização GPS atual
    fun obterLocalizacaoAtual() {
        buscandoGps = true
        erroMsg = null
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.lastLocation
            .addOnSuccessListener { location ->
                val lat = location?.latitude ?: -8.05428
                val lng = location?.longitude ?: -34.8813
                latitude = lat
                longitude = lng

                val enderecoResolvido = try {
                    @Suppress("DEPRECATION")
                    val lista = Geocoder(context, Locale("pt", "BR")).getFromLocation(lat, lng, 1)
                    lista?.firstOrNull()?.getAddressLine(0)
                } catch (_: Exception) {
                    null
                }

                enderecoTexto = enderecoResolvido ?: "Recife - PE (${String.format(Locale.US, "%.4f, %.4f", lat, lng)})"
                localizacaoCapturada = true
                buscandoGps = false
            }
            .addOnFailureListener {
                latitude = -8.05428
                longitude = -34.8813
                enderecoTexto = "Av. Conde da Boa Vista - Recife, PE"
                localizacaoCapturada = true
                buscandoGps = false
            }
    }

    val permissaoGpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissoes ->
        val concedida = permissoes[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissoes[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedida) {
            obterLocalizacaoAtual()
        } else {
            erroMsg = "Permissão de GPS negada. Digite o endereço manualmente abaixo."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        // Cabeçalho com seta voltar e título centralizado
        Box(modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = onVoltar,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color.Black
                )
            }
            Text(
                text = "Registrar ocorrência",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Tipo de problema",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Grade 2x3 fiel ao protótipo do Canva
        tiposDeProblema.chunked(2).forEach { linha ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                linha.forEach { item ->
                    val selecionado = item.titulo == tipoSelecionado.titulo
                    Surface(
                        onClick = { tipoSelecionado = item },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selecionado) FundoAzulSuave else Color.White,
                        border = BorderStroke(
                            width = if (selecionado) 1.5.dp else 1.dp,
                            color = if (selecionado) AzulPrimario else BordaCampo
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (selecionado) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(AzulPrimario),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.icone,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.icone,
                                    contentDescription = null,
                                    tint = AzulEscuro,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = item.titulo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AzulEscuro,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Seção "Foto do problema" com borda azul tracejada
        Text(
            text = "Foto do problema",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(10.dp))

        val bitmapPreview = remember(fotoUri) {
            fotoUri?.let { uri ->
                try {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.asImageBitmap()
                    }
                } catch (_: Exception) {
                    null
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(FundoAzulSuave)
                .drawBehind {
                    drawRoundRect(
                        color = AzulPrimario,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                        ),
                        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                    )
                }
                .clickable { galeriaLauncher.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (bitmapPreview != null) {
                Image(
                    bitmap = bitmapPreview,
                    contentDescription = "Foto selecionada",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Toque para adicionar uma foto\nou tirar uma foto agora",
                        fontSize = 13.sp,
                        color = AzulEscuro,
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Seção "Localização" -> "Usar minha localização atual"
        Text(
            text = "Localização",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            onClick = {
                permissaoGpsLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            border = BorderStroke(1.dp, BordaCampo),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = AzulEscuro,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = when {
                        buscandoGps -> "Obtendo sua localização GPS..."
                        localizacaoCapturada -> enderecoTexto
                        else -> "Usar minha localização atual"
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (localizacaoCapturada) AzulEscuro else TextoInativo,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = FundoAzulSuave
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Descrição rápida e Gravidade (para atender ao contrato do Spring Boot)
        OutlinedTextField(
            value = descricao,
            onValueChange = { descricao = it; erroMsg = null },
            placeholder = { Text("Descreva brevemente o problema...", fontSize = 14.sp) },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Gravidade:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            listOf("BAIXA", "MEDIA", "ALTA").forEach { nivel ->
                FilterChip(
                    selected = gravidade == nivel,
                    onClick = { gravidade = nivel },
                    label = { Text(nivel, fontSize = 12.sp) }
                )
            }
        }

        if (erroMsg != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = erroMsg!!, color = Color(0xFFD32F2F), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Botão "Enviar ocorrência"
        Button(
            onClick = {
                val enderecoFinal = enderecoTexto.ifBlank { "Recife - PE" }
                val descricaoFinal = descricao.ifBlank { "${tipoSelecionado.titulo} relatado pelo cidadão." }

                fun normalizar(texto: String): String =
                    java.text.Normalizer.normalize(texto.lowercase().trim(), java.text.Normalizer.Form.NFD)
                        .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

                val chaveBusca = normalizar(tipoSelecionado.palavraChaveApi)
                val tituloBusca = normalizar(tipoSelecionado.titulo)

                // Mapeia o card selecionado ignorando acentos e usando idFallback se não achar
                val categoriaIdReal = categoriasApi.firstOrNull { cat ->
                    val nomeBanco = normalizar(cat.nome)
                    nomeBanco.contains(chaveBusca) ||
                            nomeBanco.contains(tituloBusca) ||
                            tituloBusca.contains(nomeBanco)
                }?.id
                    ?: categoriasApi.firstOrNull { it.id == tipoSelecionado.idFallback }?.id
                    ?: tipoSelecionado.idFallback

                scope.launch {
                    enviando = true
                    erroMsg = null
                    try {
                        val fotoBase64 = fotoUri?.let { uriParaBase64(context, it) }

                        val response = api.criarOcorrencia(
                            OcorrenciaRequest(
                                descricao = descricaoFinal,
                                gravidade = gravidade,
                                latitude = latitude,
                                longitude = longitude,
                                enderecoTexto = enderecoFinal,
                                fotoUrl = fotoBase64,
                                categoriaId = categoriaIdReal
                            )
                        )
                        if (response.isSuccessful) {
                            onOcorrenciaCriada()
                        } else {
                            erroMsg = "Erro ao registrar ocorrência (código ${response.code()})."
                        }
                    } catch (_: Exception) {
                        erroMsg = "Falha de conexão com o servidor."
                    } finally {
                        enviando = false
                    }
                }
            },
            enabled = !enviando,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (enviando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp))
            } else {
                Text(
                    text = "Enviar ocorrência",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textDecoration = TextDecoration.Underline
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ==========================================
// 3. ABAS COMPLEMENTARES (MINHAS, MAPA, PERFIL) E DETALHES
// ==========================================
@Composable
fun MinhasOcorrenciasScreen(
    ocorrencias: List<OcorrenciaResponse>,
    carregando: Boolean,
    onOcorrenciaClick: (Long) -> Unit,
    onAtualizar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Minhas ocorrências", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = AzulEscuro)
            TextButton(onClick = onAtualizar) { Text("Atualizar", color = AzulPrimario) }
        }
        Spacer(modifier = Modifier.height(12.dp))
        if (carregando && ocorrencias.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AzulPrimario)
            }
        } else if (ocorrencias.isEmpty()) {
            Text("Você ainda não registrou nenhuma ocorrência.", color = TextoCinza)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(ocorrencias) { oc ->
                    OcorrenciaCard(ocorrencia = oc, onClick = { onOcorrenciaClick(oc.id) })
                }
            }
        }
    }
}

@Composable
fun MapaCompletoScreen(
    ocorrencias: List<OcorrenciaResponse>,
    onOcorrenciaClick: (Long) -> Unit
) {
    val centro = ocorrencias.firstOrNull()?.let { LatLng(it.latitude, it.longitude) }
        ?: LatLng(-8.05428, -34.8813)
    val cameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(centro, 13.5f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraState
        ) {
            ocorrencias.forEach { oc ->
                key(oc.id) {
                    Marker(
                        state = rememberMarkerState(position = LatLng(oc.latitude, oc.longitude)),
                        title = "${oc.categoriaNome} (${oc.protocolo})",
                        snippet = oc.enderecoTexto,
                        onInfoWindowClick = { onOcorrenciaClick(oc.id) }
                    )
                }
            }
        }
    }
}

// ==========================================
// 4. TELA DE PERFIL (PROTÓTIPO CANVA)
// ==========================================
@Composable
fun PerfilScreen(
    nomeUsuario: String,
    emailUsuario: String = "cidadao@tanarua.com.br",
    onAbrirMinhas: () -> Unit,
    onAbrirSobre: () -> Unit,
    onSair: () -> Unit
) {
    val nomeExibicao = nomeUsuario.trim().ifBlank { "Cidadão" }
    var notificacoesAtivas by remember { mutableStateOf(true) }
    val vermelhoSair = Color(0xFFC53030)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
    ) {
        // Título superior
        Text(
            text = "Perfil",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Cabeçalho com Avatar + Nome + E-mail
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4F4F4F)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Avatar do usuário",
                    tint = Color(0xFFBDBDBD),
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nomeExibicao,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = emailUsuario,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoInativo,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Card 1: Minhas ocorrências
        PerfilMenuCard(
            icone = Icons.Outlined.Assignment,
            titulo = "Minhas ocorrências",
            sublinhado = true,
            onClick = onAbrirMinhas,
            trailingContent = {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Card 2: Notificação (com Switch)
        PerfilMenuCard(
            icone = Icons.Outlined.Notifications,
            titulo = "Notificação",
            sublinhado = false,
            onClick = { notificacoesAtivas = !notificacoesAtivas },
            trailingContent = {
                Switch(
                    checked = notificacoesAtivas,
                    onCheckedChange = { notificacoesAtivas = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AzulPrimario,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFFCBD5E1),
                        uncheckedBorderColor = Color.Transparent
                    )
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Card 3: Sobre o app
        PerfilMenuCard(
            icone = Icons.Outlined.Info,
            titulo = "Sobre o app",
            sublinhado = true,
            onClick = onAbrirSobre,
            trailingContent = {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(24.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(34.dp))

        // Botão Sair
        Row(
            modifier = Modifier
                .clickable { onSair() }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Sair",
                tint = vermelhoSair,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Sair",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = vermelhoSair
            )
        }
    }
}

@Composable
private fun PerfilMenuCard(
    icone: ImageVector,
    titulo: String,
    sublinhado: Boolean,
    onClick: () -> Unit,
    trailingContent: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BordaCampo, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icone,
            contentDescription = titulo,
            tint = Color.Black,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = titulo,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textDecoration = if (sublinhado) TextDecoration.Underline else TextDecoration.None,
            modifier = Modifier.weight(1f)
        )
        trailingContent()
    }
}
//////////
@Composable
fun DetalhesOcorrenciaScreen(
    api: TaNaRuaApi,
    ocorrenciaId: Long,
    onVoltar: () -> Unit
) {
    var ocorrencia by remember { mutableStateOf<OcorrenciaResponse?>(null) }
    var carregando by remember { mutableStateOf(true) }

    LaunchedEffect(ocorrenciaId) {
        try {
            val res = api.buscarOcorrenciaPorId(ocorrenciaId)
            if (res.isSuccessful) {
                ocorrencia = res.body()
            }
        } catch (_: Exception) {
        } finally {
            carregando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVoltar) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text("Detalhes da ocorrência", fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (carregando) {
            CircularProgressIndicator(color = AzulPrimario)
        } else if (ocorrencia != null) {
            val oc = ocorrencia!!
            Text("Protocolo: ${oc.protocolo}", fontWeight = FontWeight.Bold, color = AzulPrimario, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(oc.categoriaNome, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = AzulEscuro)
            Text("Órgão responsável: ${oc.orgaoResponsavelSigla ?: "Em análise"}", color = TextoCinza, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))
            Text("Status: ${oc.status}  •  Gravidade: ${oc.gravidade}", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Endereço: ${oc.enderecoTexto}", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Endereço: ${oc.enderecoTexto}", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Descrição: ${oc.descricao}", fontSize = 14.sp)

            if (!oc.fotoUrl.isNullOrBlank()) {
                val bitmap = remember(oc.fotoUrl) {
                    try {
                        val base64Puro = oc.fotoUrl.substringAfter("base64,")
                        val bytes = android.util.Base64.decode(base64Puro, android.util.Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    } catch (_: Exception) {
                        null
                    }
                }
                if (bitmap != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto da ocorrência",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("Histórico de acompanhamento", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))

            oc.historico?.forEach { h ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, BordaCampo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(h.statusNovo, fontWeight = FontWeight.Bold, color = AzulPrimario, fontSize = 13.sp)
                        Text(h.observacao, fontSize = 13.sp)
                        Text("Por ${h.autorNome}", fontSize = 11.sp, color = TextoCinza)
                    }
                }
            }
        }
    }
}

@Composable
private fun TaNaRuaBottomBar(
    abaSelecionada: Int,
    onSelecionarAba: (Int) -> Unit
) {
    val itens = listOf(
        Pair("Início", Icons.Default.Home),
        Pair("Minhas", Icons.Default.List),
        Pair("Mapa", Icons.Outlined.Map),
        Pair("Perfil", Icons.Default.Person)
    )

    Surface(
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BordaCampo),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(vertical = 10.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            itens.forEachIndexed { index, (label, icone) ->
                val ativo = abaSelecionada == index
                val cor = if (ativo) AzulPrimario else TextoInativo
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelecionarAba(index) }
                ) {
                    Icon(imageVector = icone, contentDescription = label, tint = cor, modifier = Modifier.size(26.dp))
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = cor,
                        textDecoration = if (!ativo) TextDecoration.Underline else TextDecoration.None
                    )
                }
            }
        }
    }
}

// ==========================================
// 5. TELA SOBRE O APLICATIVO (PROTÓTIPO CANVA)
// ==========================================
@Composable
fun SobreAppScreen(
    onVoltar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabeçalho com seta de voltar e título centralizado
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVoltar) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Voltar",
                    tint = AzulEscuro,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = "Sobre o aplicativo",
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.size(48.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Ilustração do Pin urbano + Celular com check
        Canvas(modifier = Modifier.size(138.dp)) {
            val w = size.width
            val h = size.height

            val pinPath = Path().apply {
                moveTo(w * 0.46f, h * 0.90f)
                cubicTo(w * 0.14f, h * 0.60f, w * 0.10f, h * 0.42f, w * 0.10f, h * 0.34f)
                cubicTo(w * 0.10f, h * 0.14f, w * 0.26f, h * 0.04f, w * 0.46f, h * 0.04f)
                cubicTo(w * 0.66f, h * 0.04f, w * 0.82f, h * 0.14f, w * 0.82f, h * 0.34f)
                cubicTo(w * 0.82f, h * 0.42f, w * 0.78f, h * 0.60f, w * 0.46f, h * 0.90f)
                close()
            }
            drawPath(path = pinPath, color = AzulEscuro)

            drawCircle(
                color = Color(0xFFEBF5FF),
                radius = w * 0.28f,
                center = Offset(w * 0.46f, h * 0.35f)
            )

            drawRect(
                color = Color(0xFF90CDF4),
                topLeft = Offset(w * 0.31f, h * 0.25f),
                size = Size(w * 0.10f, h * 0.24f)
            )
            drawRect(
                color = Color(0xFF63B3ED),
                topLeft = Offset(w * 0.42f, h * 0.30f),
                size = Size(w * 0.09f, h * 0.19f)
            )
            drawCircle(
                color = Color(0xFF38A169),
                radius = w * 0.08f,
                center = Offset(w * 0.62f, h * 0.33f)
            )
            drawRect(
                color = AzulPrimario,
                topLeft = Offset(w * 0.52f, h * 0.38f),
                size = Size(w * 0.09f, h * 0.13f)
            )

            drawRoundRect(
                color = AzulEscuro,
                topLeft = Offset(w * 0.56f, h * 0.38f),
                size = Size(w * 0.30f, h * 0.48f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(w * 0.59f, h * 0.44f),
                size = Size(w * 0.24f, h * 0.35f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
            )
            drawCircle(
                color = AzulPrimario,
                radius = w * 0.075f,
                center = Offset(w * 0.71f, h * 0.61f)
            )
            drawLine(
                color = AzulPrimario,
                start = Offset(w * 0.72f, h * 0.33f),
                end = Offset(w * 0.74f, h * 0.25f),
                strokeWidth = 5f
            )
            drawLine(
                color = AzulPrimario,
                start = Offset(w * 0.80f, h * 0.36f),
                end = Offset(w * 0.86f, h * 0.30f),
                strokeWidth = 5f
            )
        }

        // Marca Tá na Rua
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Tá na ",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro
            )
            Text(
                text = "Rua",
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulPrimario
            )
        }
        Text(
            text = "GESTÃO URBANA E\nSUSTENTABILIDADE",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = AzulPrimario,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Seção 1: O que é o Tá na Rua?
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AzulPrimario),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "i",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "O que é o Tá na Rua?",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "O Tá na Rua é um aplicativo criado para conectar você à sua cidade. Aqui, você pode registrar ocorrências, acompanhar soluções e contribuir para uma cidade mais organizada, segura e sustentável.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            lineHeight = 20.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Seção 2: Qual é o nosso objetivo?
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = AzulPrimario,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Qual é o nosso objetivo?",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Melhorar a gestão urbana, facilitar a comunicação entre o cidadão e a prefeitura e promover uma cidade melhor para todos.",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Selo de versão do aplicativo
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFCDE2FF))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val w = size.width
                val h = size.height
                val topo = Path().apply {
                    moveTo(w * 0.50f, h * 0.08f)
                    lineTo(w * 0.90f, h * 0.28f)
                    lineTo(w * 0.50f, h * 0.48f)
                    lineTo(w * 0.10f, h * 0.28f)
                    close()
                }
                val esquerda = Path().apply {
                    moveTo(w * 0.10f, h * 0.28f)
                    lineTo(w * 0.50f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.10f, h * 0.72f)
                    close()
                }
                val direita = Path().apply {
                    moveTo(w * 0.90f, h * 0.28f)
                    lineTo(w * 0.50f, h * 0.48f)
                    lineTo(w * 0.50f, h * 0.92f)
                    lineTo(w * 0.90f, h * 0.72f)
                    close()
                }
                drawPath(topo, color = Color(0xFF4299E1))
                drawPath(esquerda, color = AzulPrimario)
                drawPath(direita, color = AzulEscuro)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Versão do aplicativo",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = "v1.0.0",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}


fun uriParaBase64(context: android.content.Context, uri: android.net.Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = android.graphics.BitmapFactory.decodeStream(inputStream) ?: return null
        val maxLado = 800
        val escala = minOf(maxLado.toFloat() / original.width, maxLado.toFloat() / original.height, 1f)
        val largura = (original.width * escala).toInt()
        val altura = (original.height * escala).toInt()
        val redimensionada = android.graphics.Bitmap.createScaledBitmap(original, largura, altura, true)

        val outputStream = java.io.ByteArrayOutputStream()
        redimensionada.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, outputStream)
        val bytes = outputStream.toByteArray()
        "data:image/jpeg;base64," + android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        null
    }
}