package br.com.tanarua.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.tanarua.app.network.RetrofitClient
import br.com.tanarua.app.network.TaNaRuaApi
import br.com.tanarua.app.network.TokenManager
import br.com.tanarua.app.ui.screens.*
import br.com.tanarua.app.ui.theme.TaNaRuaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaNaRuaTheme {
                val context = LocalContext.current
                val tokenManager = remember { TokenManager(context) }
                val api = remember {
                    RetrofitClient.criarRetrofit(tokenManager).create(TaNaRuaApi::class.java)
                }
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "abertura"
                ) {
                    composable("abertura") {
                        AberturaScreen(
                            tokenManager = tokenManager,
                            onNavigateToLogin = {
                                navController.navigate("login") {
                                    popUpTo("abertura") { inclusive = true }
                                }
                            },
                            onNavigateToHome = {
                                navController.navigate("home") {
                                    popUpTo("abertura") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("login") {
                        LoginScreen(
                            api = api,
                            tokenManager = tokenManager,
                            onLoginSucesso = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onIrParaCadastro = {
                                navController.navigate("cadastro")
                            }
                        )
                    }

                    composable("cadastro") {
                        CadastroScreen(
                            api = api,
                            tokenManager = tokenManager,
                            onCadastroSucesso = {
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            },
                            onVoltarParaLogin = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable("home") {
                        MainAppShell(
                            api = api,
                            tokenManager = tokenManager,
                            onAbrirRegistrar = { navController.navigate("registrar") },
                            onAbrirDetalhes = { id -> navController.navigate("detalhes/$id") },
                            onSair = {
                                tokenManager.limparSessao()
                                navController.navigate("login") {
                                    popUpTo("home") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("registrar") {
                        RegistrarOcorrenciaScreen(
                            api = api,
                            onVoltar = { navController.popBackStack() },
                            onOcorrenciaCriada = {
                                navController.popBackStack()
                            }
                        )
                    }

                    composable(
                        route = "detalhes/{id}",
                        arguments = listOf(navArgument("id") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getLong("id") ?: 0L
                        DetalhesOcorrenciaScreen(
                            api = api,
                            ocorrenciaId = id,
                            onVoltar = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}