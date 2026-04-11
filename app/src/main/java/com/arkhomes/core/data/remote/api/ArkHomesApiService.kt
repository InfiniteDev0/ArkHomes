package com.arkhomes.core.data.remote.api

import com.arkhomes.core.data.remote.dto.AuthRequest
import com.arkhomes.core.data.remote.dto.AuthResponse
import com.arkhomes.core.data.remote.dto.PropertyDto
import com.arkhomes.core.data.remote.dto.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ArkHomesApiService {

    // ─── Auth ─────────────────────────────────────────────────────────────────
    @POST("auth/login") suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body body: Map<String, String>): Response<AuthResponse>

    // ─── Properties ───────────────────────────────────────────────────────────
    @GET("properties")
    suspend fun getProperties(
            @Query("page") page: Int = 1,
            @Query("limit") limit: Int = 20,
            @Query("type") listingType: String? = null,
            @Query("city") city: String? = null,
            @Query("minPrice") minPrice: Double? = null,
            @Query("maxPrice") maxPrice: Double? = null
    ): Response<List<PropertyDto>>

    @GET("properties/{id}")
    suspend fun getPropertyById(@Path("id") id: String): Response<PropertyDto>

    @GET("properties/featured") suspend fun getFeaturedProperties(): Response<List<PropertyDto>>

    @GET("properties/search")
    suspend fun searchProperties(@Query("q") query: String): Response<List<PropertyDto>>
}
