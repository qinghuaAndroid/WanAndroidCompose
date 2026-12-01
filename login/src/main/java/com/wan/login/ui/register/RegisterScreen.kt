package com.wan.login.ui.register

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wan.core.ext.getThemeColor
import com.wan.login.R
import com.wan.common.R as CommonR
import com.wan.core.R as CoreR

@Composable
internal fun RegisterScreenTheme(
    themeColor: Color = Color(getThemeColor()),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = themeColor,
            onPrimary = Color.White,
            background = colorResource(CommonR.color.viewBackground),
            surface = colorResource(CommonR.color.viewBackground),
            onSurface = colorResource(CommonR.color.text_1),
            onSurfaceVariant = colorResource(CommonR.color.text_3),
            outlineVariant = colorResource(CommonR.color.division_line),
        ),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RegisterScreen(
    viewModel: RegisterViewModel,
    initialAccount: String,
    onNavigateUp: () -> Unit,
) {
    var username by remember { mutableStateOf(initialAccount.ifEmpty { viewModel.userName.get().orEmpty() }) }
    var password by remember { mutableStateOf(viewModel.passWord.get().orEmpty()) }
    var rePassword by remember { mutableStateOf(viewModel.rePassWord.get().orEmpty()) }
    var isPasswordShow by remember { mutableStateOf(false) }
    var isRePasswordShow by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.register),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateUp) {
                        Icon(
                            painter = painterResource(CoreR.mipmap.ic_back_white),
                            contentDescription = "返回",
                            tint = Color.Unspecified
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(horizontal = 30.dp)
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Username Field
            Box(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.TextField(
                    value = username,
                    onValueChange = {
                        username = it
                        viewModel.userName.set(it)
                        viewModel.verifyInput(it)
                    },
                    placeholder = { Text("请输入账号", color = colorResource(CommonR.color.text_3)) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = colorResource(CommonR.color.text_1),
                        unfocusedTextColor = colorResource(CommonR.color.text_1),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
                if (username.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            username = ""
                            viewModel.userName.set("")
                            viewModel.verifyInput("")
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(40.dp)
                    ) {
                        androidx.compose.foundation.Image(
                            painter = painterResource(R.mipmap.username_clear),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            HorizontalDivider(color = colorResource(CommonR.color.division_line))

            Spacer(modifier = Modifier.height(20.dp))

            // Password Field
            Box(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.TextField(
                    value = password,
                    onValueChange = {
                        password = it
                        viewModel.passWord.set(it)
                        viewModel.verifyInput(it)
                    },
                    placeholder = { Text("请输入密码", color = colorResource(CommonR.color.text_3)) },
                    singleLine = true,
                    visualTransformation = if (isPasswordShow) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = colorResource(CommonR.color.text_1),
                        unfocusedTextColor = colorResource(CommonR.color.text_1),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
                IconButton(
                    onClick = { isPasswordShow = !isPasswordShow },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(if (isPasswordShow) R.mipmap.password_hide else R.mipmap.password_show),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            HorizontalDivider(color = colorResource(CommonR.color.division_line))

            Spacer(modifier = Modifier.height(20.dp))

            // Re-Password Field
            Box(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.material3.TextField(
                    value = rePassword,
                    onValueChange = {
                        rePassword = it
                        viewModel.rePassWord.set(it)
                        viewModel.verifyInput(it)
                    },
                    placeholder = { Text("请再次输入密码", color = colorResource(CommonR.color.text_3)) },
                    singleLine = true,
                    visualTransformation = if (isRePasswordShow) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = colorResource(CommonR.color.text_1),
                        unfocusedTextColor = colorResource(CommonR.color.text_1),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                )
                IconButton(
                    onClick = { isRePasswordShow = !isRePasswordShow },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(40.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(if (isRePasswordShow) R.mipmap.password_hide else R.mipmap.password_show),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            HorizontalDivider(color = colorResource(CommonR.color.division_line))

            Spacer(modifier = Modifier.height(40.dp))

            // Register Button
            val isEnabled = viewModel.uiState.value?.enableRegisterButton ?: false
            Button(
                onClick = { viewModel.register() },
                enabled = isEnabled,
                shape = RoundedCornerShape(3.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = Color(0xFFBFBFBF),
                    contentColor = Color.White,
                    disabledContentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(45.dp)
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = stringResource(R.string.register),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
