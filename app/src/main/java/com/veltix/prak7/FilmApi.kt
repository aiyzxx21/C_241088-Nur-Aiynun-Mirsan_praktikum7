package com.veltix.prak7

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FilmApi {

    // Daftar film
    @GET("films")
    suspend fun getFilms(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): ApiResponse<FilmListData>

    // Detail film
    @GET("films/{id}")
    suspend fun getFilm(
        @Path("id") id: Int
    ): ApiResponse<Film>

    // Profil member
    @GET("auth/member/me")
    suspend fun me(): ApiResponse<Member>

    // Registrasi member
    @POST("auth/member/register")
    suspend fun register(
        @Body body: RegisterRequest
    ): ApiResponse<LoginData>

    // Login member
    @POST("auth/member/login")
    suspend fun login(
        @Body body: LoginRequest
    ): ApiResponse<LoginData>

    // Logout member
    @POST("auth/member/logout")
    suspend fun logout(): Response<Unit>
}

