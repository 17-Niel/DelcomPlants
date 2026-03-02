package org.delcom.pam_p4_ifs23025.network.sports.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseSports (
    val sports: List<ResponseSportData>
)

@Serializable
data class ResponseSport (
    val sport: ResponseSportData
)

@Serializable
data class ResponseSportAdd (
    val sportId: String
)

@Serializable
data class ResponseSportData(
    val id: String,
    val nama: String,
    val deskripsi: String,
    val kelebihan: String,
    val teknologi: String,
    val tenaga: String,
    val createdAt: String,
    val updatedAt: String
)