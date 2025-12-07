package com.example.aiary

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aiary.ui.theme.AiaryLoginTheme
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.aiary.R
import kotlinx.coroutines.launch
import com.example.aiary.data.LoginRequest
import com.example.aiary.network.RetrofitClient

val PrimaryBlue = Color(0xFFa7c5eb)
val DarkGray = Color(0xFF333333)
val BackgroundBeige = Color(0xFFFDF5E6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AiaryLoginTheme {
                // 화면 상태 관리
                // 0: 로그인 화면, 1: 홈 화면, 2: 사진 업로드 화면 3: 회원가입
                var currentScreen by remember { mutableIntStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Color(0xFFFDF5E6),
                    contentWindowInsets = WindowInsets(0.dp)
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentScreen) {
                            // 👇 0번 로그인 화면을 이렇게 수정하세요!
                            0 -> LoginScreen(
                                onLoginSuccess = { currentScreen = 1 },
                                onSignUpClick = { currentScreen = 3 } // ⭐ 회원가입 버튼 누르면 3번으로 이동
                            )

                            1 -> HomeScreen(onNavigateToUpload = { currentScreen = 2 })
                            2 -> ImageUploadScreen(onBack = { currentScreen = 1 })
                            3 -> SignUpScreen(onNavigateToLogin = { currentScreen = 0 })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit,
                onSignUpClick: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current
    val logoFontFamily = FontFamily(Font(R.font.jalnan))
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBeige)
            .padding(horizontal = 32.dp), // 좌우 여백
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 로고 및 제목

        Image(
                painter = painterResource(id = R.drawable.baby_icon),
                contentDescription = "AIary Logo",
                modifier = Modifier
                    .size(100.dp)
                    .padding(bottom = 8.dp)
        )

        Text(
            text = "AIary",
            fontSize = 36.sp,
            fontWeight = FontWeight.Black,
            color = DarkGray,
            fontFamily = logoFontFamily
        )
        Text(
            text = "우리아이의 소중한 하루 기록",
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.padding(bottom = 48.dp)
        )

        // 입력 필드

        // 이메일 입력
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("이메일 주소") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = Color.Gray
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 비밀번호 입력
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("비밀번호") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(32.dp))

        // 로그인 버튼

        Button(
            onClick = {
                /// 1. 간단한 유효성 검사
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "이메일과 비밀번호를 입력해주세요.", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                // 2. 서버 로그인 요청 (비동기)
                coroutineScope.launch {
                    try {
                        val request = LoginRequest(email, password)
                        val response = RetrofitClient.api.login(request)

                        if (response.isSuccessful) {
                            val body = response.body()
                            // 로그인 성공!
                            Toast.makeText(context, "로그인 성공! (ID: ${body?.user_id})", Toast.LENGTH_SHORT).show()

                            // TODO: 나중엔 여기서 user_id를 저장해둬야 함 (SharedPreferences 등)

                            onLoginSuccess() // 홈 화면으로 이동
                        } else {
                            // 로그인 실패 (비번 틀림 등)
                            Toast.makeText(context, "로그인 실패: 아이디/비번을 확인하세요.", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        // 에러 (서버 꺼짐, 인터넷 연결 안됨 등)
                        Toast.makeText(context, "서버 연결 오류: ${e.message}", Toast.LENGTH_SHORT).show()
                        e.printStackTrace() // 로그창에 에러 출력
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("로그인", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 비번 찾기 및 회원가입

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { /* TODO: 비밀번호 찾기 화면 이동 */ }) {
                Text(
                    text = "비밀번호 찾기",
                    color = Color.Gray,
                    textDecoration = TextDecoration.Underline,
                    fontSize = 13.sp
                )
            }
            TextButton(onClick = { onSignUpClick() }) {
                Text(
                    text = "회원가입",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// LoginScreen 미리보기
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    AiaryLoginTheme {
        LoginScreen(onLoginSuccess = {}, onSignUpClick = {}) // 빈 함수 전달
    }
}