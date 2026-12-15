package br.com.tanarua.app.network

import android.content.Context

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences("tanarua_prefs", Context.MODE_PRIVATE)

    fun salvarSessao(
        token: String,
        nome: String,
        perfil: String = "CIDADAO",
        email: String = ""
    ) {
        prefs.edit()
            .putString("jwt_token", token)
            .putString("user_nome", nome)
            .putString("user_perfil", perfil)
            .putString("user_email", email)
            .apply()
    }

    fun getToken(): String? = prefs.getString("jwt_token", null)

    fun getNome(): String = prefs.getString("user_nome", "") ?: ""

    fun getPerfil(): String = prefs.getString("user_perfil", "CIDADAO") ?: "CIDADAO"

    fun getEmail(): String = prefs.getString("user_email", "") ?: ""

    fun limparSessao() {
        prefs.edit().clear().apply()
    }
}