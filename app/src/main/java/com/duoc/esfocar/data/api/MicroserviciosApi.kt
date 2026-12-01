package com.duoc.esfocar.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Evaluación tal como la entrega y la recibe el microservicio ms-evaluaciones. */
data class EvaluacionRemota(
    val id: Long? = null,
    val aspirante: String,
    val rubricaId: String,
    val rubricaTitulo: String,
    val nota: Double,
    val observaciones: String,
    val fecha: Long = System.currentTimeMillis()
)

data class CriterioRemoto(
    val id: Long? = null,
    val descripcion: String,
    val ponderacion: Double,
    val orden: Int
)

/** Rúbrica tal como la entrega el microservicio ms-rubricas. */
data class RubricaRemota(
    val id: Long? = null,
    val codigo: String,
    val nombre: String,
    val materia: String,
    val descripcion: String?,
    val version: String?,
    val activa: Boolean = true,
    val criterios: List<CriterioRemoto> = emptyList()
)

interface EvaluacionesApi {

    @GET("api/evaluaciones")
    suspend fun listar(): List<EvaluacionRemota>

    @POST("api/evaluaciones")
    suspend fun crear(@Body evaluacion: EvaluacionRemota): EvaluacionRemota

    @PUT("api/evaluaciones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body evaluacion: EvaluacionRemota): EvaluacionRemota

    @DELETE("api/evaluaciones/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

interface RubricasApi {

    @GET("api/rubricas")
    suspend fun listar(): List<RubricaRemota>

    @GET("api/rubricas/{id}")
    suspend fun obtener(@Path("id") id: Long): RubricaRemota
}

object MicroserviciosClient {

    private fun <T> crear(baseUrl: String, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)

    val evaluaciones: EvaluacionesApi by lazy {
        crear(ServidorConfig.URL_EVALUACIONES, EvaluacionesApi::class.java)
    }

    val rubricas: RubricasApi by lazy {
        crear(ServidorConfig.URL_RUBRICAS, RubricasApi::class.java)
    }
}
