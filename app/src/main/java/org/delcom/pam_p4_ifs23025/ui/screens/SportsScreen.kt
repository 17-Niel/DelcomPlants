package org.delcom.pam_p4_ifs23025.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23025.R
import org.delcom.pam_p4_ifs23025.helper.ConstHelper
import org.delcom.pam_p4_ifs23025.helper.RouteHelper
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper
import org.delcom.pam_p4_ifs23025.network.sports.data.ResponseSportData
import org.delcom.pam_p4_ifs23025.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23025.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23025.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportViewModel
import org.delcom.pam_p4_ifs23025.ui.viewmodels.SportsUIState

@Composable
fun SportsScreen(
    navController: NavHostController,
    sportViewModel: SportViewModel
) {
    val uiStateSport by sportViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    var sports by remember { mutableStateOf<List<ResponseSportData>>(emptyList()) }

    fun fetchSportsData() {
        isLoading = true
        sportViewModel.getAllSports(searchQuery.text)
    }

    LaunchedEffect(Unit) {
        fetchSportsData()
    }

    LaunchedEffect(uiStateSport.sports) {
        if (uiStateSport.sports !is SportsUIState.Loading) {
            isLoading = false
            sports = if (uiStateSport.sports is SportsUIState.Success) {
                (uiStateSport.sports as SportsUIState.Success).data
            } else {
                emptyList()
            }
        }
    }

    if (isLoading) {
        LoadingUI()
        return
    }

    fun onOpen(sportId: String) {
        RouteHelper.to(navController, "sports/${sportId}")
    }

    Scaffold(
        topBar = {
            TopAppBarComponent(
                navController = navController,
                title = "Sports Activity",
                showBackButton = false,
                withSearch = true,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSearchAction = { fetchSportsData() }
            )
        },
        bottomBar = { BottomNavComponent(navController = navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.SportsAdd.path) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Sport Car", fontWeight = FontWeight.Bold) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                    )
                )
        ) {
            SportsUI(
                sports = sports, 
                onOpen = ::onOpen,
                searchQuery = searchQuery.text
            )
        }
    }
}

@Composable
fun SportsUI(
    sports: List<ResponseSportData>,
    onOpen: (String) -> Unit,
    searchQuery: String
) {
    if (sports.isEmpty()) {
        EmptySportsView()
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Summary Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.SportsScore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (searchQuery.isEmpty()) "All Activities" else "Results for \"$searchQuery\"",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${sports.size} Items",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            itemsIndexed(sports) { index, sport ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(animationSpec = tween(300 + (index * 50))) + 
                            slideInVertically(initialOffsetY = { 50 }, animationSpec = tween(300 + (index * 50)))
                ) {
                    SportItemUI(sport, onOpen)
                }
            }
        }
    }
}

@Composable
fun EmptySportsView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(140.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.SearchOff,
                    contentDescription = null,
                    modifier = Modifier.size(70.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Oops! No Sports Found",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "We couldn't find what you're looking for. Try a different search or add a new activity to the list.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp),
            lineHeight = 22.sp
        )
    }
}

@Composable
fun SportItemUI(
    sport: ResponseSportData,
    onOpen: (String) -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val primaryColor = MaterialTheme.colorScheme.primary

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = primaryColor.copy(alpha = 0.2f),
                spotColor = primaryColor.copy(alpha = 0.4f)
            )
            .clickable { onOpen(sport.id) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Luxurious Image Container
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .drawWithCache {
                        val gradient = Brush.linearGradient(
                            colors = listOf(primaryColor, Color.Transparent),
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(size.width, size.height)
                        )
                        onDrawWithContent {
                            drawContent()
                            drawRect(gradient, blendMode = BlendMode.Overlay, alpha = 0.3f)
                        }
                    }
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = ToolsHelper.getSportImageUrl(sport.id),
                    contentDescription = sport.nama,
                    placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                // Category/Tag Style Header
                if (sport.tenaga.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = primaryColor
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = sport.tenaga.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = primaryColor,
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }

                Text(
                    text = sport.nama,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = sport.deskripsi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 20.sp
                )

                if (sport.teknologi.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "TECH: ${sport.teknologi}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            IconButton(
                onClick = { onOpen(sport.id) },
                modifier = Modifier
                    .padding(start = 4.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        CircleShape
                    )
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSportsUI() {
    // Preview logic
}
