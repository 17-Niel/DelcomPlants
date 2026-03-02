package org.delcom.pam_p4_ifs23025.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import okhttp3.RequestBody
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportData
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseProfile
import org.delcom.pam_p4_ifs23025.network.sports.service.ISportRepository
import javax.inject.Inject
import kotlin.fold
import kotlin.runCatching

//sealed interface ProfileUIState {
//    data class Success(val data: ResponseProfile) : ProfileUIState
//    data class Error(val message: String) : ProfileUIState
//    object Loading : ProfileUIState
//}

sealed interface SportsUIState {
    data class Success(val data: List<ResponseSportData>) : SportsUIState
    data class Error(val message: String) : SportsUIState
    object Loading : SportsUIState
}

sealed interface SportUIState {
    data class Success(val data: ResponseSportData) : SportUIState
    data class Error(val message: String) : SportUIState
    object Loading : SportUIState
}

sealed interface SportActionUIState {
    data class Success(val message: String) : SportActionUIState
    data class Error(val message: String) : SportActionUIState
    object Loading : SportActionUIState
}

data class UIStateSport(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val sports: SportsUIState = SportsUIState.Loading,
    var sport: SportUIState = SportUIState.Loading,
    var sportAction: SportActionUIState = SportActionUIState.Loading
)

@HiltViewModel
@Keep
class SportViewModel @Inject constructor(
    private val repository: ISportRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateSport())
    val uiState = _uiState.asStateFlow()


    fun getAllSports(search: String? = null) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sports = SportsUIState.Loading
                )
            }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.getAllSports(search)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            SportsUIState.Success(it.data!!.sports)
                        } else {
                            SportsUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        SportsUIState.Error(it.message ?: "Unknown error")
                    }
                )

                it.copy(
                    sports = tmpState
                )
            }
        }
    }

    fun postSport(
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologi: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sportAction = SportActionUIState.Loading
                )
            }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.postSport(
                        nama = nama,
                        deskripsi = deskripsi,
                        kelebihan = kelebihan,
                        teknologi = teknologi,
                        tenaga = tenaga,
                        file = file
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            SportActionUIState.Success(it.data!!.sportId)
                        } else {
                            SportActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        SportActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                it.copy(
                    sportAction = tmpState
                )
            }
        }
    }

    fun getSportById(sportId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sport = SportUIState.Loading
                )
            }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.getSportById(sportId)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            SportUIState.Success(it.data!!.sport)
                        } else {
                            SportUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        SportUIState.Error(it.message ?: "Unknown error")
                    }
                )

                it.copy(
                    sport = tmpState
                )
            }
        }
    }

    fun putSport(
        sportId: String,
        nama: RequestBody,
        deskripsi: RequestBody,
        kelebihan: RequestBody,
        teknologi: RequestBody,
        tenaga: RequestBody,
        file: MultipartBody.Part?
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sportAction = SportActionUIState.Loading
                )
            }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.putSport(
                        sportId = sportId,
                        nama = nama,
                        deskripsi = deskripsi,
                        kelebihan = kelebihan,
                        teknologi = teknologi,
                        tenaga = tenaga,
                        file = file
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            SportActionUIState.Success(it.message)
                        } else {
                            SportActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        SportActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                it.copy(
                    sportAction = tmpState
                )
            }
        }
    }

    fun deleteSport(sportId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sportAction = SportActionUIState.Loading
                )
            }
            _uiState.update { it ->
                val tmpState = runCatching {
                    repository.deleteSport(
                        sportId = sportId
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            SportActionUIState.Success(it.message)
                        } else {
                            SportActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        SportActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                it.copy(
                    sportAction = tmpState
                )
            }
        }
    }
}