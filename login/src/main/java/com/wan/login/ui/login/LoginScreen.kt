package com.wan.login.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wan.login.R
import com.wan.common.R as CommonR
import com.wan.core.R as CoreR

@Composable
internal fun LoginScreenTheme(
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
fun AppLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.size(80.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val paint = Paint().apply {
                shader = LinearGradientShader(
                    from = Offset(0f, 0f),
                    to = Offset(width, height),
                    colors = listOf(Color(0xFF4388F6), Color(0xFF1B63E3))
                )
            }
            val path = Path().apply {
                moveTo(width * 0.15f, height * 0.65f)
                cubicTo(
                    width * 0.2f, height * 0.35f,
                    width * 0.35f, height * 0.2f,
                    width * 0.48f, height * 0.5f
                )
                cubicTo(
                    width * 0.62f, height * 0.8f,
                    width * 0.78f, height * 0.3f,
                    width * 0.85f, height * 0.4f
                )
                cubicTo(
                    width * 0.85f, height * 0.75f,
                    width * 0.5f, height * 0.9f,
                    width * 0.15f, height * 0.65f
                )
                close()
            }
            drawContext.canvas.drawPath(path, paint)
        }
    }
}

@Composable
fun AuthInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, Color(0xFFEAF0F8))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                leadingIcon()
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = Color(0xFFB0B8C4),
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    visualTransformation = visualTransformation,
                    textStyle = TextStyle(
                        color = Color(0xFF1E293B),
                        fontSize = 15.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingIcon()
            }
        }
    }
}

@Composable
internal fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateUp: () -> Unit,
) {
    var username by remember { mutableStateOf(viewModel.userName.get().orEmpty()) }
    var password by remember { mutableStateOf(viewModel.passWord.get().orEmpty()) }
    var isPasswordShow by remember { mutableStateOf(false) }

    val uiState by viewModel.uiState.observeAsState()
    val showProgress = uiState?.showProgress == true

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
                .padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            AppLogo()

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "欢迎回来",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "登录后，开启更好的体验",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Username Field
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
                },
                trailingIcon = if (username.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = {
                                username = ""
                                viewModel.userName.set("")
                                viewModel.verifyInput("")
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.mipmap.username_clear),
                                contentDescription = null,
                                tint = Color.Unspecified,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else null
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

            Spacer(modifier = Modifier.height(32.dp))

            // Login Button
            val isEnabled = uiState?.enableLoginButton ?: false
            Button(
                onClick = { viewModel.login() },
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
                        text = stringResource(R.string.login),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Register Text
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "还没有账号？",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
                Text(
                    text = "立即注册",
                    color = Color(0xFF1B63E3),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onNavigateToRegister)
                        .padding(4.dp)
                )
            }
        }

        if (showProgress) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
                    .pointerInput(Unit) {},
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF1B63E3))
            }
        }
    }
}
