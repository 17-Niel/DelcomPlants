package org.delcom.pam_p4_ifs23025.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23025.R
import org.delcom.pam_p4_ifs23025.helper.*
import org.delcom.pam_p4_ifs23025.helper.SuspendHelper.SnackBarType
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper.toRequestBodyText
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper.uriToMultipart
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportData
import org.delcom.pam_p4_ifs23025.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23025.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23025.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportActionUIState
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SportsAddScreen(
    navController: NavHostController,
    snackbarHost: SnackbarHostState,
    sportViewModel: SportViewModel
) {
    val uiStateSport by sportViewModel.uiState.collectAsState()
    var isLoading by remember { mutableStateOf(false) }
    var tmpSport by remember { mutableStateOf<ResponseSportData?>(null) }

    LaunchedEffect(Unit) {
        uiStateSport.sportAction = SportActionUIState.Loading
    }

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

        sportViewModel.postSport(
            nama = nama.toRequestBodyText(),
            deskripsi = deskripsi.toRequestBodyText(),
            kelebihan = kelebihan.toRequestBodyText(),
            teknologi = teknologi.toRequestBodyText(),
            tenaga = tenaga.toRequestBodyText(),
            file = uriToMultipart(context, file, "file"),
        )
    }

    LaunchedEffect(uiStateSport.sportAction) {
        when (val state = uiStateSport.sportAction) {
            is SportActionUIState.Success -> {
                SuspendHelper.showSnackBar(
                    snackbarHost,
                    SnackBarType.SUCCESS,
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

    if (isLoading) {
        LoadingUI()
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.05f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.05f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            TopAppBarComponent(
                navController = navController,
                title = "Tambah Data Mobil Sport",
                showBackButton = true,
            )

            Box(modifier = Modifier.weight(1f)) {
                SportsAddUI(
                    tmpSport = tmpSport,
                    onSave = ::onSave
                )
            }

            BottomNavComponent(navController = navController)
        }

        // Decorative elements
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )

        Box(
            modifier = Modifier
                .size(150.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-50).dp, y = 50.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                            Color.Transparent
                        )
                    ),
                    CircleShape
                )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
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
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState() // Fixed: renamed from scrollstate to scrollState

    // Form states
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    var dataNama by remember { mutableStateOf(tmpSport?.nama ?: "") }
    var dataDeskripsi by remember { mutableStateOf(tmpSport?.deskripsi ?: "") }
    var datakelebihan by remember { mutableStateOf(tmpSport?.kelebihan ?: "") }
    var datateknologi by remember { mutableStateOf(tmpSport?.teknologi ?: "") }
    var datatenaga by remember { mutableStateOf(tmpSport?.tenaga ?: "") }

    // Focus states
    var focusedField by remember { mutableStateOf<FieldType?>(null) }

    // Focus requesters
    val focusRequesters = remember {
        FocusRequesters(
            nama = FocusRequester(),
            deskripsi = FocusRequester(),
            kelebihan = FocusRequester(),
            teknologi = FocusRequester(),
            tenaga = FocusRequester()
        )
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        dataFile = uri
    }

    // Animation progress
    val progress by animateFloatAsState(
        targetValue = if (dataFile != null) 1f else 0f,
        animationSpec = tween(1000),
        label = "image_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState) // Fixed: using scrollState correctly
            .padding(horizontal = 20.dp)
            .padding(bottom = 80.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Header with icon
        AnimatedHeader()

        Spacer(modifier = Modifier.height(24.dp))

        // Image Picker Card
        ImagePickerCard(
            dataFile = dataFile,
            progress = progress,
            onImageClick = {
                imagePicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Form Section
        FormSection(
            title = "Informasi Dasar",
            icon = Icons.Outlined.Info
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Form Fields with animations
        AnimatedFormFields(
            dataNama = dataNama,
            onNamaChange = { dataNama = it },
            dataDeskripsi = dataDeskripsi,
            onDeskripsiChange = { dataDeskripsi = it },
            datakelebihan = datakelebihan,
            onKelebihanChange = { datakelebihan = it },
            datateknologi = datateknologi,
            onTeknologiChange = { datateknologi = it },
            datatenaga = datatenaga,
            onTenagaChange = { datatenaga = it },
            focusRequesters = focusRequesters,
            focusedField = focusedField,
            onFocusChange = { focusedField = it },
            focusManager = focusManager
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Info Card
        InfoCard()

        Spacer(modifier = Modifier.height(24.dp))
    }

    // Floating Action Button with animation
    AnimatedSaveButton(
        isFormValid = dataFile != null &&
                dataNama.isNotEmpty() &&
                dataDeskripsi.isNotEmpty() &&
                datakelebihan.isNotEmpty() &&
                datateknologi.isNotEmpty() &&
                datatenaga.isNotEmpty(),
        onClick = {
            validateAndSave(
                dataFile = dataFile,
                dataNama = dataNama,
                dataDeskripsi = dataDeskripsi,
                datakelebihan = datakelebihan,
                datateknologi = datateknologi,
                datatenaga = datatenaga,
                context = context,
                alertState = alertState,
                onSave = onSave
            )
        }
    )

    // Alert Dialog
    AlertDialogComponent(alertState = alertState)

    // Auto-request focus for first field
    LaunchedEffect(Unit) {
        focusRequesters.nama.requestFocus()
    }
}

@Composable
private fun AnimatedHeader() {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(1000)) +
                slideInVertically(
                    initialOffsetY = { -40 },
                    animationSpec = tween(800)
                )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                shadowElevation = 8.dp,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.SportsSoccer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Tambah Data Olahraga",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Lengkapi informasi di bawah ini",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ImagePickerCard(
    dataFile: Uri?,
    progress: Float,
    onImageClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(100f, 100f)
                        )
                    )
                    .clickable { onImageClick() }
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(20.dp),
                        clip = false
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (dataFile != null) {
                    AsyncImage(
                        model = dataFile,
                        contentDescription = "Pratinjau Gambar",
                        placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (progress > 0) {
                                    Modifier.alpha(progress)
                                } else {
                                    Modifier
                                }
                            )
                    )

                    // Overlay with icon
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.3f))
                    )

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Pilih Gambar",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tap untuk memilih dari galeri",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (dataFile != null) {
                Spacer(modifier = Modifier.height(12.dp))

                // Progress indicator or success message
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth(0.6f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Gambar berhasil dipilih",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    icon: ImageVector
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(8.dp)
        ) {}
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedFormFields(
    dataNama: String,
    onNamaChange: (String) -> Unit,
    dataDeskripsi: String,
    onDeskripsiChange: (String) -> Unit,
    datakelebihan: String,
    onKelebihanChange: (String) -> Unit,
    datateknologi: String,
    onTeknologiChange: (String) -> Unit,
    datatenaga: String,
    onTenagaChange: (String) -> Unit,
    focusRequesters: FocusRequesters,
    focusedField: FieldType?,
    onFocusChange: (FieldType?) -> Unit,
    focusManager: androidx.compose.ui.focus.FocusManager
) {
    val fields = listOf(
        FieldConfig(
            type = FieldType.NAMA,
            value = dataNama,
            onValueChange = onNamaChange,
            label = "Nama Olahraga",
            placeholder = "Contoh: Lamborgini",
            icon = Icons.Default.Person,
            focusRequester = focusRequesters.nama,
            nextAction = { focusRequesters.deskripsi.requestFocus() },
            isLast = false
        ),
        FieldConfig(
            type = FieldType.DESKRIPSI,
            value = dataDeskripsi,
            onValueChange = onDeskripsiChange,
            label = "Deskripsi",
            placeholder = "Jelaskan tentang Mobil ini ",
            icon = Icons.Default.Description,
            focusRequester = focusRequesters.deskripsi,
            nextAction = { focusRequesters.kelebihan.requestFocus() },
            isLast = false,
            isMultiline = true
        ),
        FieldConfig(
            type = FieldType.KELEBIHAN,
            value = datakelebihan,
            onValueChange = onKelebihanChange,
            label = "Kelebihan",
            placeholder = "Sebutkan kelebihan mobil ini",
            icon = Icons.Default.ThumbUp,
            focusRequester = focusRequesters.kelebihan,
            nextAction = { focusRequesters.teknologi.requestFocus() },
            isLast = false,
            isMultiline = true
        ),
        FieldConfig(
            type = FieldType.TEKNOLOGI,
            value = datateknologi,
            onValueChange = onTeknologiChange,
            label = "Teknologi yang Digunakan",
            placeholder = "Contoh: Mesin V8",
            icon = Icons.Default.Computer,
            focusRequester = focusRequesters.teknologi,
            nextAction = { focusRequesters.tenaga.requestFocus() },
            isLast = false,
            isMultiline = true
        ),
        FieldConfig(
            type = FieldType.TENAGA,
            value = datatenaga,
            onValueChange = onTenagaChange,
            label = "Tenaga",
            placeholder = "Informasi Berapa Hourse Power dia",
            icon = Icons.Default.FitnessCenter,
            focusRequester = focusRequesters.tenaga,
            nextAction = { focusManager.clearFocus() },
            isLast = true,
            isMultiline = true
        )
    )

    fields.forEachIndexed { index, config ->
        val isFocused = focusedField == config.type

        AnimatedVisibility(
            visible = true,
            enter = fadeIn(
                animationSpec = tween(delayMillis = index * 100)
            ) + slideInHorizontally(
                initialOffsetX = { 50 },
                animationSpec = tween(delayMillis = index * 100)
            )
        ) {
            LuxuryTextField(
                config = config,
                isFocused = isFocused,
                onFocusChange = { onFocusChange(if (it) config.type else null) }
            )
        }

        if (index < fields.lastIndex) {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LuxuryTextField(
    config: FieldConfig,
    isFocused: Boolean,
    onFocusChange: (Boolean) -> Unit
) {
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused) 2.dp else 1.dp,
        animationSpec = tween(200),
        label = "border_width"
    )

    val elevation by animateDpAsState(
        targetValue = if (isFocused) 8.dp else 2.dp,
        animationSpec = tween(200),
        label = "elevation"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(elevation),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = config.value,
            onValueChange = config.onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (config.isMultiline) {
                        Modifier.height(140.dp)
                    } else {
                        Modifier
                    }
                )
                .focusRequester(config.focusRequester)
                .onFocusChanged { onFocusChange(it.isFocused) },
            label = {
                Text(
                    text = config.label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            placeholder = {
                Text(
                    text = config.placeholder,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = config.icon,
                    contentDescription = null,
                    tint = if (isFocused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            },
            trailingIcon = if (config.value.isNotEmpty()) {
                {
                    IconButton(onClick = { config.onValueChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Clear",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
                unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (config.isMultiline) KeyboardType.Text else KeyboardType.Text,
                imeAction = if (config.isLast) ImeAction.Done else ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onNext = { config.nextAction() },
                onDone = { config.nextAction() }
            ),
            maxLines = if (config.isMultiline) 5 else 1,
            minLines = if (config.isMultiline) 3 else 1,
            singleLine = !config.isMultiline,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun InfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Informasi",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Semua field harus diisi dan gambar harus dipilih sebelum menyimpan data.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
private fun AnimatedSaveButton(
    isFormValid: Boolean,
    onClick: () -> Unit
) {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isVisible = true
    }

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(animationSpec = tween(1000)) +
                slideInVertically(initialOffsetY = { 100 }),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = onClick,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(72.dp)
                    .shadow(
                        elevation = if (isFormValid) 16.dp else 8.dp,
                        shape = CircleShape,
                        clip = true
                    ),
                containerColor = if (isFormValid) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                },
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Outlined.Save,
                    contentDescription = "Simpan Data",
                    modifier = Modifier.size(32.dp)
                )
            }

            // Tooltip
            if (!isFormValid) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-80).dp, y = (-10).dp)
                ) {
                    Text(
                        text = "Lengkapi semua field!",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertDialogComponent(
    alertState: androidx.compose.runtime.MutableState<AlertState>
) {
    if (alertState.value.isVisible) {
        AlertDialog(
            onDismissRequest = { AlertHelper.dismiss(alertState) },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (alertState.value.type == AlertType.ERROR) {
                            Icons.Default.Error
                        } else {
                            Icons.Default.Info
                        },
                        contentDescription = null,
                        tint = if (alertState.value.type == AlertType.ERROR) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(alertState.value.type.title)
                }
            },
            text = {
                Text(
                    text = alertState.value.message,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { AlertHelper.dismiss(alertState) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "OK",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

private fun validateAndSave(
    dataFile: Uri?,
    dataNama: String,
    dataDeskripsi: String,
    datakelebihan: String,
    datateknologi: String,
    datatenaga: String,
    context: Context,
    alertState: androidx.compose.runtime.MutableState<AlertState>,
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
    when {
        dataFile == null -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Gambar tidak boleh kosong!")
        }
        dataNama.isEmpty() -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Nama tidak boleh kosong!")
        }
        dataDeskripsi.isEmpty() -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Deskripsi tidak boleh kosong!")
        }
        datakelebihan.isEmpty() -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Informasi kelebihan tidak boleh kosong!")
        }
        datateknologi.isEmpty() -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Informasi teknologi tidak boleh kosong!")
        }
        datatenaga.isEmpty() -> {
            AlertHelper.show(alertState, AlertType.ERROR, "Informasi tenaga tidak boleh kosong!")
        }
        else -> {
            onSave(
                context,
                dataNama,
                dataDeskripsi,
                datakelebihan,
                datateknologi,
                datatenaga,
                dataFile
            )
        }
    }
}

// Data classes
private enum class FieldType {
    NAMA, DESKRIPSI, KELEBIHAN, TEKNOLOGI, TENAGA
}

private data class FocusRequesters(
    val nama: FocusRequester,
    val deskripsi: FocusRequester,
    val kelebihan: FocusRequester,
    val teknologi: FocusRequester,
    val tenaga: FocusRequester
)

private data class FieldConfig(
    val type: FieldType,
    val value: String,
    val onValueChange: (String) -> Unit,
    val label: String,
    val placeholder: String,
    val icon: ImageVector,
    val focusRequester: FocusRequester,
    val nextAction: () -> Unit,
    val isLast: Boolean,
    val isMultiline: Boolean = false
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewSportsAddUI() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SportsAddUI(
                tmpSport = null,
                onSave = { _, _, _, _, _, _, _ -> }
            )
        }
    }
}