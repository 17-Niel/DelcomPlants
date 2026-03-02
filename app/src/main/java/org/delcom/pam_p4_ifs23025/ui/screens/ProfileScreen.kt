package org.delcom.pam_p4_ifs23025.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_p4_ifs23025.R
import org.delcom.pam_p4_ifs23025.helper.RouteHelper
import org.delcom.pam_p4_ifs23025.helper.ToolsHelper
import org.delcom.pam_p4_ifs23025.network.plants.data.ResponseProfile
import org.delcom.pam_p4_ifs23025.ui.components.BottomNavComponent
import org.delcom.pam_p4_ifs23025.ui.components.LoadingUI
import org.delcom.pam_p4_ifs23025.ui.components.TopAppBarComponent
import org.delcom.pam_p4_ifs23025.ui.viewmodels.PlantViewModel
import org.delcom.pam_p4_ifs23025.ui.viewmodels.ProfileUIState

@Composable
fun ProfileScreen(
    navController: NavHostController,
    plantViewModel: PlantViewModel
) {
    val uiStatePlant by plantViewModel.uiState.collectAsState()
    var profile by remember { mutableStateOf<ResponseProfile?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        isLoading = true
        plantViewModel.getProfile()
    }

    LaunchedEffect(uiStatePlant.profile) {
        if(uiStatePlant.profile !is ProfileUIState.Loading){
            isLoading = false
            if(uiStatePlant.profile is ProfileUIState.Success){
                profile = (uiStatePlant.profile as ProfileUIState.Success).data
            }
        }
    }

    if(isLoading || profile == null){
        LoadingUI()
        return
    }

    Scaffold(
        bottomBar = { BottomNavComponent(navController = navController) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { /* Action Hire */ },
                containerColor = Color.Cyan,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.ElectricBolt, contentDescription = null) },
                text = { Text("KONTRAK SAYA", fontWeight = FontWeight.Black, fontSize = 12.sp) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF020202))
        ) {
            NebulaBackground()
            ProfileUI(profile = profile!!)
        }
    }
}

@Composable
fun ProfileUI(profile: ResponseProfile) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // --- SECTION 1: IDENTITY RING ---
        Box(contentAlignment = Alignment.Center) {
            AnimatedGradientRing()
            Surface(
                modifier = Modifier.size(130.dp).padding(8.dp),
                shape = CircleShape,
                color = Color.Black
            ) {
                AsyncImage(
                    model = ToolsHelper.getProfilePhotoUrl(),
                    contentDescription = "Profile",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.clip(CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(profile.nama, fontSize = 26.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text("FULLSTACK SOFTWARE ENGINEER", fontSize = 12.sp, color = Color.Cyan, letterSpacing = 3.sp)

        Spacer(modifier = Modifier.height(24.dp))

        // --- CONTACT QUICK ACTIONS ---
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionIconBtn(Icons.Default.Terminal)
            ActionIconBtn(Icons.Default.Code)
            ActionIconBtn(Icons.Default.AlternateEmail)
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SECTION 2: EXPERIENCE TIMELINE (IT DEL RESTORED) ---
        SectionHeader("Pendidikan & Pengalaman")
        LuxuryGlassCard(Modifier.padding(horizontal = 24.dp)) {
            Column(modifier = Modifier.padding(20.dp)) {
                TimelineEntry("Institut Teknologi Del", "Informatics Student", "2023 - Sekarang", true)
                Spacer(modifier = Modifier.height(16.dp))
                TimelineEntry("Open Source Contributor", "Mobile Specialist", "2024", false)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SECTION 3: FEATURED PROJECTS ---
        SectionHeader("Projek Utama")
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(listOf("AgroTech AI", "Financier App", "Smart Campus ITD")) { project ->
                ProjectItem(project)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SECTION 4: SKILL MASTERY ---
        SectionHeader("Kemahiran Teknikal")
        LuxuryGlassCard(Modifier.padding(horizontal = 24.dp)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                SkillBar("Android (Kotlin/Compose)", 0.95f, Color(0xFF3DDC84))
                SkillBar("iOS (SwiftUI)", 0.80f, Color(0xFFE5E5E5)) // Silver Luxury
                SkillBar("Backend (Ktor/Node)", 0.75f, Color(0xFFB388FF))
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- SECTION 5: ABOUT ---
        SectionHeader("Mengenai Saya")
        LuxuryGlassCard(Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = profile.tentang.ifEmpty { "Pelajar Informatika di IT Del yang meminati pembinaan aplikasi mudah alih berprestasi tinggi dan seni bina perisian yang bersih." },
                modifier = Modifier.padding(20.dp),
                color = Color.White.copy(alpha = 0.6f),
                lineHeight = 26.sp,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 12.dp),
        fontSize = 11.sp,
        fontWeight = FontWeight.Black,
        color = Color.White.copy(0.4f),
        letterSpacing = 2.sp
    )
}

@Composable
fun TimelineEntry(title: String, role: String, date: String, isCurrent: Boolean) {
    Row(verticalAlignment = Alignment.Top) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(12.dp).background(if(isCurrent) Color.Cyan else Color.Gray, CircleShape).border(2.dp, Color.Black, CircleShape))
            Box(modifier = Modifier.width(2.dp).height(40.dp).background(Color.White.copy(0.1f)))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(role, color = Color.Cyan.copy(0.8f), fontSize = 12.sp)
            Text(date, color = Color.White.copy(0.4f), fontSize = 11.sp)
        }
    }
}

@Composable
fun ProjectItem(name: String) {
    Box(
        modifier = Modifier.size(180.dp, 110.dp)
            .background(Color.White.copy(0.05f), RoundedCornerShape(24.dp))
            .border(BorderStroke(1.dp, Color.White.copy(0.1f)), RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.align(Alignment.BottomStart)) {
            Icon(Icons.Default.RocketLaunch, null, tint = Color.Cyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Mobile Development", color = Color.White.copy(0.4f), fontSize = 10.sp)
        }
    }
}

@Composable
fun SkillBar(name: String, progress: Float, color: Color) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("${(progress * 100).toInt()}%", color = color, fontSize = 12.sp)
        }
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(5.dp).clip(CircleShape),
            color = color, trackColor = Color.White.copy(0.05f)
        )
    }
}

@Composable
fun ActionIconBtn(icon: ImageVector) {
    Surface(
        modifier = Modifier.size(50.dp),
        shape = CircleShape,
        color = Color.White.copy(0.05f),
        border = BorderStroke(1.dp, Color.White.copy(0.1f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun LuxuryGlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier.fillMaxWidth()
            .background(Color.White.copy(0.03f), RoundedCornerShape(28.dp))
            .border(BorderStroke(1.dp, Color.White.copy(0.08f)), RoundedCornerShape(28.dp))
    ) { content() }
}

@Composable
fun AnimatedGradientRing() {
    val angle by rememberInfiniteTransition().animateFloat(0f, 360f, infiniteRepeatable(tween(6000, easing = LinearEasing)))
    Box(Modifier.size(140.dp).rotate(angle).background(Brush.sweepGradient(listOf(Color.Cyan, Color.Magenta, Color.Cyan)), CircleShape))
}

@Composable
fun NebulaBackground() {
    val offset by rememberInfiniteTransition().animateFloat(0f, 1000f, infiniteRepeatable(tween(20000, easing = LinearEasing), RepeatMode.Reverse))
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(Brush.radialGradient(listOf(Color(0xFF0D0B24), Color.Transparent), center = Offset(offset, 400f), radius = 1200f))
    }
}