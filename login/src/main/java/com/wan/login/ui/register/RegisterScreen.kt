package com.wan.login.ui.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wan.login.ui.login.AppLogo
import com.wan.login.ui.login.AuthInputField

@Composable
internal fun RegisterScreenTheme(
    themeColor: Color = Color(0xFF1B63E3),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = themeColor,
            onPrimary = Color.White,
            background = Color(0xFFF4F7FC),
            surface = Color.White,
            onSurface = Color(0xFF1E293B),
            onSurfaceVariant = Color(0xFF94A3B8),
            outlineVariant = Color(0xFFE2E8F0),
        ),
        content = content,
    )
}

@Composable
internal fun RegisterScreen(
    viewModel: RegisterViewModel,
    initialAccount: String,
    onNavigateUp: () -> Unit,
) {
    var username by remember { mutableStateOf(initialAccount) }
    var password by remember { mutableStateOf(viewModel.passWord.get().orEmpty()) }
    var rePassword by remember { mutableStateOf(viewModel.rePassWord.get().orEmpty()) }
    var isPasswordShow by remember { mutableStateOf(false) }
    var isRePasswordShow by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.observeAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF5F8FF),
                        Color(0xFFFFFFFF),
                        Color(0xFFF0F5FF)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Back button
            IconButton(
                onClick = onNavigateUp,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = Color(0xFF1E293B)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AppLogo()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "注册账号",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "创建账号，开启全新体验",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Username / Email Field
            AuthInputField(
                value = username,
                onValueChange = {
                    username = it
                    viewModel.userName.set(it)
                    viewModel.verifyInput(it)
                },
                placeholder = "请输入邮箱地址",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Field
            AuthInputField(
                value = password,
                onValueChange = {
                    password = it
                    viewModel.passWord.set(it)
                    viewModel.verifyInput(it)
                },
                placeholder = "请输入密码",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                },
                visualTransformation = if (isPasswordShow) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { isPasswordShow = !isPasswordShow },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isPasswordShow) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Re-Password Field
            AuthInputField(
                value = rePassword,
                onValueChange = {
                    rePassword = it
                    viewModel.rePassWord.set(it)
                    viewModel.verifyInput(it)
                },
                placeholder = "请再次输入密码",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                },
                visualTransformation = if (isRePasswordShow) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(
                        onClick = { isRePasswordShow = !isRePasswordShow },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (isRePasswordShow) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Register Button
            val isEnabled = uiState?.enableRegisterButton ?: false
            Button(
                onClick = { viewModel.register() },
                enabled = isEnabled,
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    disabledContainerColor = Color(0xFFE2E8F0)
                ),
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = if (isEnabled) 8.dp else 0.dp,
                        shape = RoundedCornerShape(28.dp),
                        spotColor = Color(0xFF3B82F6).copy(alpha = 0.4f)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = if (isEnabled) {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF5390F5), Color(0xFF1B63E3))
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "注册",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}
