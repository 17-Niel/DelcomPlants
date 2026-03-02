package org.delcom.pam_p4_ifs23025.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23025.R
import org.delcom.pam_p4_ifs23025.helper.AlertHelper
import org.delcom.pam_p4_ifs23025.helper.AlertState
import org.delcom.pam_p4_ifs23025.helper.AlertType
import org.delcom.pam_p4_ifs23025.helper.ConstHelper
import org.delcom.pam_p4_ifs23025.helper.RouteHelper
import org.delcom.pam_p4_ifs23025.helper.SuspendHelper
import org.delcom.pam_p4_ifs23025.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23025.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23025.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23025.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportActionUIState
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportViewModel
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportData

@Composable
fun SportsAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    sportViewModel: SportViewModel
) {

    // Ambil data dari viewmodel
    val uiStateSport by sportViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var tmpSport by remember { mutableStateOf<ResponseSportData?>(null) }

    LaunchedEffect(Unit) {
        // Reset status novel action
        uiStateSport.sportAction = SportActionUIState.Loading
    }

    // Simpan data
    fun onSave(
        context: Context,
        nama: String,
        deskripsi: String,
        kelebihan: String,
        teknologi: String,
        tenaga: String,
        file: Uri
    ) {
        isLoading = true

        tmpSport = ResponseSportData(
            nama = nama,
            deskripsi = deskripsi,
            kelebihan = kelebihan,
            teknologi = teknologi,
            tenaga = tenaga,
            id = "",
            createdAt = "",
            updatedAt = ""
        )

        val namaBody = nama.toRequestBodyText()
        val deskripsiBody = deskripsi.toRequestBodyText()
        val kelebihanBody = kelebihan.toRequestBodyText()
        val teknologiBody = teknologi.toRequestBodyText()
        val tenagaBody = tenaga.toRequestBodyText()

        val filePart = uriToMultipart(context, file, "file")

        sportViewModel.postSport(
            nama = namaBody,
            deskripsi = deskripsiBody,
            kelebihan = kelebihanBody,
            teknologi = teknologiBody,
            tenaga = tenagaBody,
            file = filePart,
        )
    }

    LaunchedEffect(uiStateSport.sportAction) {
        when (val state = uiStateSport.sportAction) {
            is SportActionUIState.Success -> {
                SuspendHelper.showSnackBar(
                    snackbarHost,
                    SuspendHelper.SnackBarType.SUCCESS,
                    state.message
                )
                RouteHelper.to(
                    navController,
                    ConstHelper.RouteNames.Sports.path,
                    true
                )
                isLoading = false
            }
            is SportActionUIState.Error -> {
                SuspendHelper.showSnackBar(
                    snackbarHost = snackbarHost,
                    type = SnackBarType.ERROR,
                    message = state.message
                )
                isLoading = false
            }
            else -> {}
        }
    }

    // Tampilkan halaman loading
    if (isLoading) {
        LoadingUI()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBarComponent(
            navController = navController,
            title = "Tambah Data",
            showBackButton = true,
        )
        // Content
        Box(
            modifier = Modifier
                .weight(1f)
        ) {
            SportsAddUI(
                tmpSport = tmpSport,
                onSave = ::onSave
            )
        }
        // Bottom Nav
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun SportsAddUI(
    tmpSport: ResponseSportData?,
    onSave: (
        Context,
        String,
        String,
        String,
        String,
        String,
        Uri
    ) -> Unit
) {
    val alertState = remember { mutableStateOf(AlertState()) }

    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf(tmpSport?.nama ?: "") }
    var dataDeskripsi by remember { mutableStateOf(tmpSport?.deskripsi ?: "") }
    var datakelebihan by remember { mutableStateOf(tmpSport?.kelebihan ?: "") }
    var datateknologi by remember {
        mutableStateOf(tmpSport?.teknologi ?: "")
    }
    var datatenaga by remember { mutableStateOf(tmpSport?.tenaga ?: "") }
    val context = LocalContext.current

    // Focus manager
    val focusManager = LocalFocusManager.current

    val deskripsiFocus = remember { FocusRequester() }
    val kelebihanFocus = remember { FocusRequester() }
    val teknologiFocus = remember { FocusRequester() }
    val TenagaFocus = remember { FocusRequester() }


    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        dataFile = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // File Gambar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable {
                        imagePicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (dataFile != null) {
                    AsyncImage(
                        model = dataFile,
                        contentDescription = "Pratinjau Gambar",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = "Pilih Gambar",
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tap untuk mengganti gambar",
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Nama
        OutlinedTextField(
            value = dataNama,
            onValueChange = { dataNama = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = {
                Text(
                    text = "Nama",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { deskripsiFocus.requestFocus() }
            ),
        )

        // Deskripsi
        OutlinedTextField(
            value = dataDeskripsi,
            onValueChange = { dataDeskripsi = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = {
                Text(
                    text = "Deskripsi",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .focusRequester(deskripsiFocus),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { deskripsiFocus.requestFocus() }
            ),
            maxLines = 5,
            minLines = 3
        )

        //genre
        OutlinedTextField(
            value = datakelebihan,
            onValueChange = { datakelebihan = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = {
                Text(
                    text = "Kelebihan",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .focusRequester(kelebihanFocus),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { kelebihanFocus.requestFocus() }
            ),
            maxLines = 5,
            minLines = 3
        )

        //teknologi_yang_digunkan
        OutlinedTextField(
            value = datateknologi,
            onValueChange = { datateknologi = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = {
                Text(
                    text = "Teknologi Yang Digunakan",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .focusRequester(teknologiFocus),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus() // menutup keyboard
                }
            ),
            maxLines = 5,
            minLines = 3
        )

        // penulis
        OutlinedTextField(
            value = datatenaga,
            onValueChange = { datatenaga = it },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                focusedBorderColor = MaterialTheme.colorScheme.primaryContainer,
                cursorColor = MaterialTheme.colorScheme.primaryContainer,
                unfocusedBorderColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
            label = {
                Text(
                    text = "Tenaga",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .focusRequester(TenagaFocus),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus() // menutup keyboard
                }
            ),
            maxLines = 5,
            minLines = 3
        )

        Spacer(modifier = Modifier.height(64.dp))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Floating Action Button
        FloatingActionButton(
            onClick = {
                if (dataFile != null) {

                    if(dataNama.isEmpty()) {
                        AlertHelper.show(
                            alertState,
                            AlertType.ERROR,
                            "Nama tidak boleh kosong!"
                        )
                        return@FloatingActionButton
                    }

                    if(dataDeskripsi.isEmpty()) {
                        AlertHelper.show(
                            alertState,
                            AlertType.ERROR,
                            "Deskripsi tidak boleh kosong!"
                        )
                        return@FloatingActionButton
                    }

                    if(datakelebihan.isEmpty()) {
                        AlertHelper.show(
                            alertState,
                            AlertType.ERROR,
                            "Informasi genre tidak boleh kosong!"
                        )
                        return@FloatingActionButton
                    }

                    if(datateknologi.isEmpty()) {
                        AlertHelper.show(
                            alertState,
                            AlertType.ERROR,
                            "Informasi karakter utama tidak boleh kosong!"
                        )
                        return@FloatingActionButton
                    }

                    if(datatenaga.isEmpty()) {
                        AlertHelper.show(
                            alertState,
                            AlertType.ERROR,
                            "Informasi genre tidak boleh kosong!"
                        )
                        return@FloatingActionButton
                    }

                    onSave(
                        context,
                        dataNama,
                        dataDeskripsi,
                        datakelebihan,
                        datateknologi,
                        datatenaga,
                        dataFile!!
                    )
                } else {
                    AlertHelper.show(
                        alertState,
                        AlertType.ERROR,
                        "Gambar tidak boleh kosong!"
                    )
                    return@FloatingActionButton
                }

            },
            modifier = Modifier
                .align(Alignment.BottomEnd) // pojok kanan bawah
                .padding(16.dp) // jarak dari tepi
            ,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Default.Save,
                contentDescription = "Simpan Data"
            )
        }
    }

    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = {
                AlertHelper.dismiss(alertState)
            },
            title = {
                Text(alertState.value.type.title)
            },
            text = {
                Text(alertState.value.message)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        AlertHelper.dismiss(alertState)
                    }
                ) {
                    Text("OK")
                }
            }
        )
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewSportsAddUI() {
//    DelcomTheme {
//        NovelsAddUI(
//            novels = DummyData.getNovelsAddData(),
//            onOpen = {}
//        )
//    }
}