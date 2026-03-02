package org.delcom.pam_p4_ifs23025.network.sports.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23025.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSport
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportAdd
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSports
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseProfile
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query


interface SportApiService {
    // Ambil profile developer
    @GET("profile")
    suspend fun getProfile(): ResponseMessage<ResponseProfile?>

    // Ambil semua data sport
    @GET("sports")
    suspend fun getAllSports(
        @Query("search") search: String? = null
    ): ResponseMessage<ResponseSports?>

    // Tambah sport
    @Multipart
    @POST("/sports")
    suspend fun postSport(
        @Part("nama") nama: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("kelebihan") kelebihan: RequestBody,
        @Part("teknologi") teknologi: RequestBody,
        @Part("tenaga") tenaga: RequestBody,
        @Part file: MultipartBody.Part
    ): ResponseMessage<ResponseSportAdd?>

    // Ambil sport berdasarkan ID
    @GET("sports/{sportId}")
    suspend fun getSportById(
        @Path("sportId") sportId: String
    ): ResponseMessage<ResponseSport?>

    // Update sport
    @Multipart
    @PUT("/sports/{sportId}")
    suspend fun putSport(
        @Path("sportId") sportId: String,
        @Part("nama") nama: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part("kelebihan") kelebihan: RequestBody,
        @Part("teknologi") teknologi: RequestBody,
        @Part("tenaga") tenaga: RequestBody,
        @Part file: MultipartBody.Part? = null
    ): ResponseMessage<String?>

    // Hapus sport
    @DELETE("sports/{sportId}")
    suspend fun deleteSport(
        @Path("sportId") sportId: String
    ): ResponseMessage<String?>
}