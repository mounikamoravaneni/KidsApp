package com.wingspan.kidsapp.ui.theme.screen

import android.Manifest
import android.content.Context
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.wingspan.kidsapp.R
import com.wingspan.kidsapp.ui.theme.GradientButton
import com.wingspan.kidsapp.utils.AppTextStyles.MainHeadingBlack
import com.wingspan.kidsapp.utils.AppTextStyles.SmallBlack
import com.wingspan.kidsapp.utils.AppTextStyles.SmallPrimary
import com.wingspan.kidsapp.utils.NetworkUtils
import com.wingspan.kidsapp.utils.Resource
import com.wingspan.kidsapp.viewmodel.AuthViewModel


@Composable
fun  RegistrationScreen(onNavigateToLogin: ()->Unit,onNavigationBackScreen:()->Unit,viewModel: AuthViewModel = hiltViewModel()) {



    var otpFlag by remember { mutableStateOf(false)}
    var loader by remember { mutableStateOf(false) }
    val registrationState = viewModel.registrationState
    var context= LocalContext.current


    LaunchedEffect(registrationState) {
        when (val result = registrationState) {
            is Resource.Success -> {
                // Registration successful
                otpFlag = true
                loader=false
               Toast.makeText(context, "${result.data?.message}", Toast.LENGTH_SHORT).show()
                onNavigateToLogin()
            }
            is Resource.Error -> {
                loader=false
                // Registration failed

                Toast.makeText(context, result.message ?: "Unknown Error", Toast.LENGTH_SHORT).show()
            }
            is Resource.Loading -> {
                loader=true
            }
            null -> {
                // Initial state, do nothing
            }
        }
    }

    RegistrationUI(
        context = context,
        name = viewModel.name,
        nameError = viewModel.nameError,
        email = viewModel.email,
        password = viewModel.password,
        emailError = viewModel.emailError,
        passwordError = viewModel.passwordError,
        isLoading = registrationState is Resource.Loading,
        onBackButtionClick = { onNavigationBackScreen() },
        OnRegistrationButtionClick = {

            if (NetworkUtils.isNetworkAvailable(context)) {
                viewModel.registration()
            } else {
                Toast.makeText(context, "No internet connection", Toast.LENGTH_SHORT).show()
            }

        },
        onEmailChange = {
            viewModel.email = it
            viewModel.emailError = null
        },

        onPasswordChange = {
            viewModel.password = it
            viewModel.passwordError = null
        },

        onNameChanged = {
            viewModel.name = it
            viewModel.nameError = null
        },
        onLoginButtonClick = { onNavigateToLogin() },
    )

}

@Composable
fun RegistrationUI(context:Context,
    name:String,
    email: String,
    password: String,
    nameError:String?,
    emailError: String?,
    passwordError: String?,
    isLoading: Boolean,
    onNameChanged:(String) ->Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onBackButtionClick:()->Unit,
    OnRegistrationButtionClick:()->Unit,
                    onLoginButtonClick:()-> Unit
){


    val scrollState = rememberScrollState() // scroll state for the page
    var privacyPolicyAccepted   by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                WindowInsets.statusBars
                    .union(WindowInsets.navigationBars)
                    .asPaddingValues()
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .background(
                    color = Color(0xFFF2F2F2),   // light grey background
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable {
                    onBackButtionClick()

                }
                .padding(10.dp)                // inner padding
        ) {
            Icon(
                painter = painterResource(id= R.drawable.back_icon),
                contentDescription = "Back",
                tint = Color.Black, modifier = Modifier
                    .size(24.dp)
                    .padding(3.dp)
            )
        }

        Column(modifier = Modifier
            .verticalScroll(scrollState)
            .padding(26.dp)
            .imePadding(), horizontalAlignment = Alignment.CenterHorizontally,  verticalArrangement = Arrangement.Center){
            Text(text = "Registration", style = MainHeadingBlack)
            Spacer(modifier = Modifier.height(20.dp))
            //name
            CustomInputField(
                value = name,
                onValueChange =onNameChanged,
                error = nameError,
                placeholder = "Enter your name",
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            CustomInputField(
                value = email,
                onValueChange =onEmailChange,
                error = emailError,
                placeholder = "Enter your email",
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))

            CustomInputField(
                value = password,
                onValueChange = onPasswordChange,
                error =passwordError,
                placeholder = "Enter your password",
                modifier = Modifier.fillMaxWidth(),
                isPassword = true,
                keyboardType = KeyboardType.Password
            )
            Spacer(modifier = Modifier.height(10.dp))


            GradientButton(
                text = "Register",
                modifier = Modifier.fillMaxWidth(),
                onClick = @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE) {
                    OnRegistrationButtionClick()
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Don't have an account?", style = SmallBlack)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Login now",
                    style = SmallPrimary,
                    fontWeight = FontWeight.Bold, modifier = Modifier.clickable{
                        onLoginButtonClick()
                    }
                )
            }



            if(isLoading){
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 16.dp),
                    color = Color.Blue

                )
            }
        }

    }
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistrationPreview() {
    RegistrationUI(
        name = "",
        email = "",
        password = "",
        nameError = null,
        emailError = null,
        passwordError = null,
        isLoading = false,
        onEmailChange = {},
        onPasswordChange = {},
        onNameChanged = {},
        onBackButtionClick = {},
        OnRegistrationButtionClick = {},
        onLoginButtonClick = {},
        context =  LocalContext.current
    )
}