
package com.studytracker.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val Navy = Color(0xFF10152D)
private val Blue = Color(0xFF246BFD)
private val Purple = Color(0xFF7B61FF)
private val CardColor = Color(0xFF191F3D)
private val White = Color.White
private val Muted = Color(0xFFB8C5E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Blue,
                    secondary = Purple,
                    background = Navy,
                    surface = CardColor
                )
            ) {
                StudyTrackerApp()
            }
        }
    }
}

@Composable
fun StudyTrackerApp() {
    val auth = remember { FirebaseAuth.getInstance() }
    var user by remember { mutableStateOf(auth.currentUser) }

    if (user == null) {
        AuthScreen(
            onLoginSuccess = { user = auth.currentUser }
        )
    } else {
        HomeScreen(
            email = user?.email ?: "",
            onLogout = {
                auth.signOut()
                user = null
            }
        )
    }
}

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var isRegister by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("STUDY TRACKER", color = Blue, fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("Belajar Lebih Mudah, Raih Masa Depan Lebih Baik.",
            color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(30.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardColor),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    if (isRegister) "Buat Akun Baru" else "Selamat Datang",
                    color = White, fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(20.dp))

                if (isRegister) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nama lengkap") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata sandi (minimal 6 karakter)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = if (showPassword)
                        VisualTransformation.None
                    else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(if (showPassword) "Sembunyikan" else "Lihat")
                        }
                    }
                )

                Spacer(Modifier.height(16.dp))

                if (message.isNotBlank()) {
                    Text(message, color = Color(0xFFFFA6A6),
                        fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                }

                Button(
                    onClick = {
                        if (email.isBlank() || password.length < 6 ||
                            (isRegister && name.isBlank())) {
                            message = "Lengkapi data. Kata sandi minimal 6 karakter."
                            return@Button
                        }

                        loading = true
                        message = ""

                        if (isRegister) {
                            auth.createUserWithEmailAndPassword(
                                email.trim(), password
                            ).addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    val uid = auth.currentUser?.uid
                                    if (uid == null) {
                                        loading = false
                                        message = "Akun dibuat, tetapi UID tidak ditemukan."
                                    } else {
                                        val profile = hashMapOf(
                                            "name" to name.trim(),
                                            "email" to email.trim(),
                                            "createdAt" to System.currentTimeMillis()
                                        )
                                        db.collection("users").document(uid)
                                            .set(profile)
                                            .addOnSuccessListener {
                                                loading = false
                                                onLoginSuccess()
                                            }
                                            .addOnFailureListener { error ->
                                                loading = false
                                                message = "Profil gagal disimpan: ${error.localizedMessage}"
                                            }
                                    }
                                } else {
                                    loading = false
                                    message = task.exception?.localizedMessage
                                        ?: "Registrasi gagal."
                                }
                            }
                        } else {
                            auth.signInWithEmailAndPassword(
                                email.trim(), password
                            ).addOnCompleteListener { task ->
                                loading = false
                                if (task.isSuccessful) {
                                    onLoginSuccess()
                                } else {
                                    message = task.exception?.localizedMessage
                                        ?: "Login gagal."
                                }
                            }
                        }
                    },
                    enabled = !loading,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (isRegister) "DAFTAR SEKARANG" else "MASUK",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                TextButton(
                    onClick = {
                        isRegister = !isRegister
                        message = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (isRegister) "Sudah punya akun? Masuk"
                        else "Belum punya akun? Daftar"
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(email: String, onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("STUDY TRACKER", color = Blue, fontSize = 27.sp,
            fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(20.dp))
        Text("Login berhasil!", color = White, fontSize = 24.sp,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(email, color = Muted)
        Spacer(Modifier.height(28.dp))
        Text("Akunmu sudah terhubung dengan Firebase Authentication.",
            color = White)
        Spacer(Modifier.height(28.dp))
        Button(onClick = onLogout) {
            Text("KELUAR")
        }
    }
}
