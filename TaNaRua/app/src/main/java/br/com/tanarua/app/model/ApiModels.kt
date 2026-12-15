package br.com.tanarua.app.model

// --- Autenticação ---
data class LoginRequest(
    val login: String,
    val senha: String
)

data class CadastroRequest(
    val nomeCompleto: String,
    val cpf: String,
    val email: String,
    val telefone: String? = null,
    val senha: String
)

data class AuthResponse(
    val token: String,
    val tipo: String? = "Bearer",
    val id: Long? = null,
    val nomeCompleto: String? = null,
    val email: String? = null,
    val perfil: String? = null
)

// --- Catálogos ---
data class OrgaoResponse(
    val id: Long,
    val nome: String,
    val sigla: String,
    val descricao: String? = null,
    val ativo: Boolean? = true
)

data class CategoriaResponse(
    val id: Long,
    val nome: String,
    val descricao: String? = null,
    val orgaoPadraoId: Long? = null,
    val orgaoPadraoSigla: String? = null
)

// --- Ocorrências e Histórico ---
data class OcorrenciaRequest(
    val descricao: String,
    val gravidade: String, // "BAIXA", "MEDIA" ou "ALTA"
    val latitude: Double,
    val longitude: Double,
    val enderecoTexto: String,
    val fotoUrl: String? = null,
    val categoriaId: Long
)

data class AtualizarStatusRequest(
    val novoStatus: String,
    val observacao: String
)

data class HistoricoOcorrenciaResponse(
    val id: Long,
    val statusAnterior: String?,
    val statusNovo: String,
    val observacao: String,
    val autorNome: String,
    val dataHora: String
)

data class OcorrenciaResponse(
    val id: Long,
    val protocolo: String,
    val descricao: String,
    val gravidade: String,
    val status: String,
    val latitude: Double,
    val longitude: Double,
    val enderecoTexto: String,
    val fotoUrl: String?,
    val cidadaoId: Long,
    val cidadaoNome: String,
    val categoriaId: Long,
    val categoriaNome: String,
    val orgaoResponsavelId: Long?,
    val orgaoResponsavelSigla: String?,
    val criadoEm: String,
    val atualizadoEm: String,
    val historico: List<HistoricoOcorrenciaResponse>? = emptyList()
)