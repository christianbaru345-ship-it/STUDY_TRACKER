package com.studytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF080D20)
private val CardBlue = Color(0xFF151F3D)
private val ElectricBlue = Color(0xFF3987FF)
private val Purple = Color(0xFF8957FF)
private val White = Color(0xFFF4F6FF)
private val Muted = Color(0xFF9AA8C7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyTrackerApp()
        }
    }
}

@Composable
fun StudyTrackerApp() {
    var selectedTab by remember { mutableStateOf("Beranda") }

    MaterialTheme {
        Scaffold(
            containerColor = Navy,
            bottomBar = {
                NavigationBar(
                    containerColor = CardBlue,
                    contentColor = White
                ) {
                    val menus = listOf(
                        "Beranda", "Belajar", "Nilai", "Prestasi", "Profil"
                    )

                    menus.forEach { menu ->
                        NavigationBarItem(
                            selected = selectedTab == menu,
                            onClick = { selectedTab = menu },
                            icon = {
                                Text(
                                    when (menu) {
                                        "Beranda" -> "⌂"
                                        "Belajar" -> "▣"
                                        "Nilai" -> "▤"
                                        "Prestasi" -> "★"
                                        else -> "●"
                                    },
                                    fontSize = 20.sp
                                )
                            },
                            label = {
                                Text(menu, fontSize = 10.sp)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricBlue,
                                selectedTextColor = ElectricBlue,
                                indicatorColor = Color(0xFF263B70),
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                "Beranda" -> HomeScreen(Modifier.padding(padding))
                else -> OtherScreen(
                    selectedTab,
                    Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(ElectricBlue, Purple)
                        ),
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "ST",
                    color = White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "STUDY TRACKER",
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Belajar Lebih Mudah, Raih Masa Depan Lebih Baik.",
                    color = Muted,
                    fontSize = 9.sp
                )
            }
        }

        Spacer(Modifier.height(30.dp))

        Text(
            "Selamat datang! 👋",
            color = White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Siap meningkatkan kemampuan belajarmu hari ini?",
            color = Muted,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(22.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF174C9A),
                            Color(0xFF5935A8)
                        )
                    ),
                    RoundedCornerShape(22.dp)
                )
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "PERJALANAN BELAJARMU",
                    color = White.copy(alpha = 0.8f),
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Level 1",
                    color = White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "0 Poin Pengalaman (XP)",
                    color = White,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(15.dp))

                LinearProgressIndicator(
                    progress = { 0f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = White,
                    trackColor = White.copy(alpha = 0.25f)
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    "Mulai belajar untuk mendapatkan XP!",
                    color = White,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoCard(
                title = "STREAK",
                value = "0 Hari",
                modifier = Modifier.weight(1f)
            )
            InfoCard(
                title = "TOTAL SOAL",
                value = "0",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            "Target Hari Ini",
            color = White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardBlue, RoundedCornerShape(18.dp))
                .padding(18.dp)
        ) {
            Column {
                Text(
                    "📚 Selesaikan soal harian",
                    color = White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    "Kerjakan latihan untuk meningkatkan kemampuanmu.",
                    color = Muted,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            "Konsistensi adalah kunci keberhasilan.",
            color = Muted,
            fontSize = 12.sp
        )
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(CardBlue, RoundedCornerShape(17.dp))
            .padding(16.dp)
    ) {
        Text(title, color = Muted, fontSize = 10.sp)
        Spacer(Modifier.height(7.dp))
        Text(
            value,
            color = White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OtherScreen(
    title: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Navy)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            color = White,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Fitur sedang dalam tahap pengembangan.",
            color = Muted,
            fontSize = 14.sp
        )
    }
}
