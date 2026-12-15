package br.com.tanarua.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.tanarua.app.model.CadastroRequest
import br.com.tanarua.app.model.LoginRequest
import br.com.tanarua.app.network.TaNaRuaApi
import br.com.tanarua.app.network.TokenManager
import br.com.tanarua.app.ui.components.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ==========================================
// 1. TELA DE ABERTURA (SPLASH RÁPIDO)
// ==========================================
@Composable
fun AberturaScreen(
    tokenManager: TokenManager?,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1600) // Carregamento rápido de 1,6s
        if (!tokenManager?.getToken().isNullOrBlank()) {
            onNavigateToHome()
        } else {
            onNavigateToLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TaNaRuaLogo(mostrarSubtitulo = true)
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(
                color = AzulPrimario,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }

        CidadeSkylineFooter(
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// ==========================================
// 2. TELA DE LOGIN
// ==========================================
@Composable
fun LoginScreen(
    api: TaNaRuaApi?,
    tokenManager: TokenManager?,
    onLoginSucesso: () -> Unit,
    onIrParaCadastro: () -> Unit
) {
    var login by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        TaNaRuaLogo(mostrarSubtitulo = false)
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Entrar na sua conta",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        TaNaRuaTextField(
            value = login,
            onValueChange = { login = it; mensagemErro = null },
            placeholder = "Email ou CPF",
            leadingIcon = Icons.Outlined.Person
        )

        Spacer(modifier = Modifier.height(14.dp))

        TaNaRuaTextField(
            value = senha,
            onValueChange = { senha = it; mensagemErro = null },
            placeholder = "Senha",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true
        )

        if (mensagemErro != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mensagemErro!!,
                color = Color(0xFFD32F2F),
                fontSize = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = {
                if (login.isBlank() || senha.isBlank()) {
                    mensagemErro = "Preencha seu e-mail/CPF e sua senha."
                    return@Button
                }
                if (api == null || tokenManager == null) return@Button

                scope.launch {
                    carregando = true
                    mensagemErro = null
                    try {
                        val response = api.login(LoginRequest(login.trim(), senha))
                        if (response.isSuccessful && response.body() != null) {
                            val body = response.body()!!
                            tokenManager.salvarSessao(
                                token = body.token,
                                nome = body.nomeCompleto ?: "Cidadão",
                                perfil = body.perfil ?: "CIDADAO",
                                email = login.trim()
                            )
                            onLoginSucesso()
                        } else {
                            mensagemErro = "E-mail/CPF ou senha inválidos."
                        }
                    } catch (e: Exception) {
                        mensagemErro = "Não foi possível conectar ao servidor."
                    } finally {
                        carregando = false
                    }
                }
            },
            enabled = !carregando,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (carregando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            } else {
                Text(
                    text = "Entrar",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textDecoration = TextDecoration.Underline
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Esqueci minha senha",
            color = AzulPrimario,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable {
                mensagemErro = "Recuperação de senha disponível em breve."
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = BordaCampo)
            Text(
                text = "  Ou continue com  ",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = BordaCampo)
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = { mensagemErro = "Login com Google disponível em breve." },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BordaCampo),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "G  ",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF4285F4)
            )
            Text(
                text = "Google",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onIrParaCadastro,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.5.dp, AzulPrimario),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Criar conta",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AzulPrimario,
                textDecoration = TextDecoration.Underline
            )
        }
    }
}

// ==========================================
// 3. TELA DE CADASTRO (CRIAR CONTA)
// ==========================================
@Composable
fun CadastroScreen(
    api: TaNaRuaApi?,
    tokenManager: TokenManager?,
    onCadastroSucesso: () -> Unit,
    onVoltarParaLogin: () -> Unit
) {
    var nomeCompleto by remember { mutableStateOf("") }
    var cpf by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var carregando by remember { mutableStateOf(false) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    var termosAceitos by remember { mutableStateOf(false) }
    var mostrarTermosDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        // Topo com seta voltar e título centralizado
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            IconButton(
                onClick = onVoltarParaLogin,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color.Black
                )
            }
            Text(
                text = "Criar conta",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Vamos começar!",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Preencher os dados abaixo\npara criar sua conta.",
            fontSize = 14.sp,
            color = TextoCinza,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        TaNaRuaTextField(
            value = nomeCompleto,
            onValueChange = { nomeCompleto = it; mensagemErro = null },
            placeholder = "Nome completo",
            leadingIcon = Icons.Outlined.Person
        )

        Spacer(modifier = Modifier.height(14.dp))

        TaNaRuaTextField(
            value = cpf,
            onValueChange = { cpf = it; mensagemErro = null },
            placeholder = "CPF",
            leadingIcon = Icons.Outlined.Badge,
            keyboardType = KeyboardType.Number
        )

        Spacer(modifier = Modifier.height(14.dp))

        TaNaRuaTextField(
            value = email,
            onValueChange = { email = it; mensagemErro = null },
            placeholder = "E-mail",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email
        )

        Spacer(modifier = Modifier.height(14.dp))

        TaNaRuaTextField(
            value = senha,
            onValueChange = { senha = it; mensagemErro = null },
            placeholder = "Senha",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Checkbox e link clicável para abrir os Termos de Uso
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = termosAceitos,
                onCheckedChange = {
                    termosAceitos = it
                    mensagemErro = null
                },
                colors = CheckboxDefaults.colors(
                    checkedColor = AzulPrimario,
                    uncheckedColor = AzulEscuro,
                    checkmarkColor = Color.White
                )
            )
            Text(
                text = "Li e concordo com os ",
                fontSize = 13.sp,
                color = Color.Black,
                modifier = Modifier.clickable {
                    termosAceitos = !termosAceitos
                    mensagemErro = null
                }
            )
            Text(
                text = "Termos de Uso",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AzulPrimario,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { mostrarTermosDialog = true }
            )
        }

        if (mensagemErro != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mensagemErro!!,
                color = Color(0xFFD32F2F),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val cpfLimpo = cpf.filter { it.isDigit() }
                if (nomeCompleto.isBlank() || cpfLimpo.length != 11 || email.isBlank() || senha.length < 6) {
                    mensagemErro = "Preencha todos os campos (CPF com 11 dígitos e senha com 6+ caracteres)."
                    return@Button
                }
                if (!termosAceitos) {
                    mensagemErro = "Você precisa ler e aceitar os Termos de Uso para concluir o cadastro."
                    return@Button
                }
                if (api == null || tokenManager == null) return@Button

                scope.launch {
                    carregando = true
                    mensagemErro = null
                    try {
                        val response = api.cadastro(
                            CadastroRequest(
                                nomeCompleto = nomeCompleto.trim(),
                                cpf = cpfLimpo,
                                email = email.trim(),
                                senha = senha
                            )
                        )
                        if (response.isSuccessful && response.body() != null) {
                            val body = response.body()!!
                            tokenManager.salvarSessao(
                                token = body.token,
                                nome = body.nomeCompleto ?: nomeCompleto.trim(),
                                perfil = body.perfil ?: "CIDADAO",
                                email = email.trim()
                            )
                            onCadastroSucesso()
                        } else {
                            mensagemErro = "Erro ao cadastrar: verifique se CPF ou e-mail já existem."
                        }
                    } catch (e: Exception) {
                        mensagemErro = "Não foi possível conectar ao servidor."
                    } finally {
                        carregando = false
                    }
                }
            },
            enabled = !carregando,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AzulPrimario),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (carregando) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
            } else {
                Text(
                    text = "Cadastrar",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textDecoration = TextDecoration.Underline
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Já tem uma conta? ",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                text = "Entrar",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = AzulPrimario,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier.clickable { onVoltarParaLogin() }
            )
        }
    }

    if (mostrarTermosDialog) {
        TermosDeUsoDialog(
            onConcordar = {
                termosAceitos = true
                mensagemErro = null
                mostrarTermosDialog = false
            },
            onFechar = {
                mostrarTermosDialog = false
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewAbertura() {
    AberturaScreen(tokenManager = null, onNavigateToLogin = {}, onNavigateToHome = {})
}

@Preview(showBackground = true)
@Composable
fun PreviewLogin() {
    LoginScreen(api = null, tokenManager = null, onLoginSucesso = {}, onIrParaCadastro = {})
}

@Preview(showBackground = true)
@Composable
fun PreviewCadastro() {
    CadastroScreen(api = null, tokenManager = null, onCadastroSucesso = {}, onVoltarParaLogin = {})
}

// ==========================================
// MODAL DE TERMOS DE USO E PRIVACIDADE (LGPD)
// ==========================================
@Composable
fun TermosDeUsoDialog(
    onConcordar: () -> Unit,
    onFechar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onFechar,
        containerColor = Color.White,
        title = {
            Text(
                text = "Termos de Uso e Privacidade",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AzulEscuro
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ao criar uma conta no aplicativo Tá na Rua, você concorda com as condições abaixo, elaboradas em conformidade com a Lei Geral de Proteção de Dados Pessoais (LGPD — Lei nº 13.709/2018):",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )

                Text(
                    text = "1. Finalidade e Dados Coletados",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro
                )
                Text(
                    text = "• Dados cadastrais: nome, e-mail e credenciais de acesso (armazenadas de forma criptografada) para autenticação e identificação do autor das solicitações.\n" +
                            "• Geolocalização (GPS): latitude, longitude e endereço coletados exclusivamente no momento do registro de uma ocorrência urbana para mapeamento do problema.\n" +
                            "• Registros enviados: descrições, categorias e fotografias anexadas pelo cidadão.",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )

                Text(
                    text = "2. Base Legal e Compartilhamento",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro
                )
                Text(
                    text = "O tratamento dos dados baseia-se no seu consentimento (Art. 7º, I da LGPD). Seus dados pessoais nunca serão vendidos ou utilizados para fins comerciais. As informações da ocorrência poderão ser encaminhadas estritamente aos órgãos públicos responsáveis pela zeladoria e manutenção urbana.",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )

                Text(
                    text = "3. Segurança e Privacidade",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro
                )
                Text(
                    text = "Adotamos controles técnicos de autenticação e isolamento de acesso para garantir que apenas você visualize o histórico completo vinculado à sua conta.",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )

                Text(
                    text = "4. Direitos do Titular (Art. 18 da LGPD)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro
                )
                Text(
                    text = "Você pode, a qualquer momento, solicitar a confirmação de tratamento, correção de dados incompletos ou a revogação do consentimento com a exclusão definitiva da sua conta e registros pessoais.",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )

                Text(
                    text = "5. Responsabilidade pelo Conteúdo",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulEscuro
                )
                Text(
                    text = "O usuário compromete-se a registrar informações verídicas e a não publicar imagens de terceiros sem autorização ou conteúdo ofensivo e ilícito.",
                    fontSize = 13.sp,
                    color = Color.Black,
                    lineHeight = 18.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConcordar) {
                Text(
                    text = "Li e Concordo",
                    fontWeight = FontWeight.Bold,
                    color = AzulPrimario
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onFechar) {
                Text(
                    text = "Fechar",
                    color = Color.DarkGray
                )
            }
        }
    )
}