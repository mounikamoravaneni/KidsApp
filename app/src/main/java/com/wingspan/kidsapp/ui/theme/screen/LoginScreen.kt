package com.wingspan.kidsapp.ui.theme.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wingspan.kidsapp.utils.Resource

import com.wingspan.kidsapp.viewmodel.AuthViewModel

@Composable
fun LoginRoute(
    onNavigateToHome: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {

    val loginStatus = viewModel.loginState
    val context = LocalContext.current

    LaunchedEffect(loginStatus) {
        when (loginStatus) {

            is Resource.Success -> {
                Toast.makeText(
                    context,
                    loginStatus.data?.message ?: "",
                    Toast.LENGTH_SHORT
                ).show()
                onNavigateToHome()
            }

            is Resource.Error -> {
                Toast.makeText(
                    context,
                    loginStatus.message ?: "",
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> {}
        }
    }

    LoginScreen(
        email = viewModel.email,
        password = viewModel.password,
        emailError = viewModel.emailError,
        passwordError = viewModel.passwordError,
        isLoading = loginStatus is Resource.Loading,

        onEmailChange = {
            viewModel.email = it
            viewModel.emailError = null
        },

        onPasswordChange = {
            viewModel.password = it
            viewModel.passwordError = null
        },

        onLoginClick = {
            if (viewModel.loginValidate()) {
                viewModel.login()
            }
        },

        onRegisterClick = onNavigateToRegister
    )
}
@Composable
fun LoginScreen(
    email: String,
    password: String,
    emailError: String?,
    passwordError: String?,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text("Welcome Back!")

        Spacer(modifier = Modifier.height(20.dp))

        CustomInputField(
            value = email,
            onValueChange = onEmailChange,
            error = emailError,
            placeholder = "Enter your email"
        )

        Spacer(modifier = Modifier.height(10.dp))

        CustomInputField(
            value = password,
            onValueChange = onPasswordChange,
            error = passwordError,
            placeholder = "Enter your password",
            isPassword = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onLoginClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Login")
        }

        if (isLoading) {
            Spacer(modifier = Modifier.height(16.dp))
            CircularProgressIndicator()
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Register now",
            modifier = Modifier.clickable { onRegisterClick() }
        )
    }
}
@Composable
fun CustomInputField(
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    isPassword: Boolean = false,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLength: Int? = null,
    onlyDigits: Boolean = false,
    onClick: (() -> Unit)? = null,
    isSingleLine: Boolean = true
) {

    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0xFFEFEFEF), // Light Grey
                    shape = RoundedCornerShape(10.dp)
                )

                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                BasicTextField(
                    value = value,
                    onValueChange = {
                        if (onClick != null) return@BasicTextField

                        var filtered = it
                        if (onlyDigits) filtered = filtered.filter { ch -> ch.isDigit() }
                        if (maxLength != null) filtered = filtered.take(maxLength)

                        onValueChange(filtered)

                    },


                    minLines = if (isSingleLine) 1 else 5,
                    textStyle = TextStyle(fontSize = 14.sp, color = Color.Black),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    visualTransformation =
                        if (isPassword && !passwordVisible)
                            PasswordVisualTransformation()
                        else
                            VisualTransformation.None,
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                color = Color(0xFF9E9E9E),
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                )


            }
        }

        if (!error.isNullOrEmpty()) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}


@Preview(name = "Phone", device = Devices.PIXEL_4)
@Preview(name = "Large Phone", device = Devices.PIXEL_4_XL)
@Preview(name = "Tablet", device = Devices.PIXEL_C)
@Composable
fun LoginScreenPreview() {
    LoginScreen(
        email = "",
        password = "",
        emailError = null,
        passwordError = null,
        isLoading = false,
        onEmailChange = {},
        onPasswordChange = {},
        onLoginClick = {},
        onRegisterClick = {}
    )
}