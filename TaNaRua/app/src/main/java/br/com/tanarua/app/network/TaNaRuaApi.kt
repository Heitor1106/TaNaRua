package br.com.tanarua.app.network

import br.com.tanarua.app.model.*
import retrofit2.Response
import retrofit2.http.*

interface TaNaRuaApi {

    // Autenticação
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/cadastro")
    suspend fun cadastro(@Body request: CadastroRequest): Response<AuthResponse>

    // Catálogos
    @GET("api/orgaos")
    suspend fun listarOrgaos(): Response<List<OrgaoResponse>>

    @GET("api/categorias")
    suspend fun listarCategorias(): Response<List<CategoriaResponse>>

    // Ocorrências
    @POST("api/ocorrencias")
    suspend fun criarOcorrencia(@Body request: OcorrenciaRequest): Response<OcorrenciaResponse>

    @GET("api/ocorrencias")
    suspend fun listarTodasOcorrencias(
        @Query("categoriaId") categoriaId: Long? = null
    ): Response<List<OcorrenciaResponse>>

    @GET("api/ocorrencias/minhas")
    suspend fun listarMinhasOcorrencias(): Response<List<OcorrenciaResponse>>

    @GET("api/ocorrencias/{id}")
    suspend fun buscarOcorrenciaPorId(@Path("id") id: Long): Response<OcorrenciaResponse>

    @PATCH("api/ocorrencias/{id}/status")
    suspend fun atualizarStatus(
        @Path("id") id: Long,
        @Body request: AtualizarStatusRequest
    ): Response<OcorrenciaResponse>
}