package org.delcom.pam_p4_ifs23025.network.sports.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23025.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSport
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportAdd
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSports
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseProfile

interface ISportRepository {
    // Ambil profile developer
    suspend fun getProfile(): ResponseMessage<ResponseProfile?>

    // Ambil semua data tumbuhan
    suspend fun getAllSports(
        search: String? = null
    ): ResponseMessage<ResponseSports?>

    // Tambah data tumbuhan
    suspend fun postSport(
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologi: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part
    ): ResponseMessage<ResponseSportAdd?>

    // Ambil data tumbuhan berdasarkan ID
    suspend fun getSportById(
        sportId: String
    ): ResponseMessage<ResponseSport?>


    // Ubah data tumbuhan
    suspend fun putSport(
        sportId: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologi: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part? = null
    ): ResponseMessage<String?>

    // Hapus data tumbuhan
    suspend fun deleteSport(
        sportId: String
    ): ResponseMessage<String?>
}