package org.delcom.pam_p4_ifs23025.network.sports.service

import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23025.helper.SuspendHelper
import org.delcom.pam_p4_ifs23025.network.data.ResponseMessage
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSport
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportAdd
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSports
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseProfile

class SportRepository (private val sportApiService: SportApiService): ISportRepository {
    override suspend fun getProfile(): ResponseMessage<ResponseProfile?> {
        return SuspendHelper.safeApiCall {
            sportApiService.getProfile()
        }
    }

    override suspend fun getAllSports(search: String?): ResponseMessage<ResponseSports?> {
        return SuspendHelper.safeApiCall {
            sportApiService.getAllSports(search)
        }
    }

    override suspend fun postSport(
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologiyangdigunkan: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part
    ): ResponseMessage<ResponseSportAdd?> {
        return SuspendHelper.safeApiCall {
            sportApiService.postSport(

                nama = nama,
                deskripsi = deskripsi,
                kelebihan = kelebihan,
                teknologi = teknologiyangdigunkan,
                tenaga = tenaga,
                file = file
            )
        }
    }

    override suspend fun getSportById(sportId: String): ResponseMessage<ResponseSport?> {
        return SuspendHelper.safeApiCall {
            sportApiService.getSportById(sportId)
        }
    }

    override suspend fun putSport(
        sportId: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologi: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part?
    ): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            sportApiService.putSport(
                sportId = sportId,
                nama = nama,
                deskripsi = deskripsi,
                kelebihan = kelebihan,
                teknologi = teknologi,
                tenaga = tenaga,
                file = file
            )
        }
    }

    override suspend fun deleteSport(sportId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall {
            sportApiService.deleteSport(sportId)
        }
    }
}