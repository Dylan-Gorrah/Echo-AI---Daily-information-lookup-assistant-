package com.echoai.echoai.feature.auth

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberRipple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.echoai.echoai.R
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction

private val SandLight = Color(0xFFECD1B4)
private val SandMid = Color(0xFFF5E6D3)
private val SandSoft = Color(0xFFFAF0E6)
private val Cocoa = Color(0xFF9E7758)
private val Truffle = Color(0xFF705748)
private val Espresso = Color(0xFF4A4240)
private val Ink = Color(0xFF302D2E)

@Composable
fun EchoAuthScreen(
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    listOf(SandLight, SandMid, SandSoft)
                )
            )
            .padding(16.dp)
    ) {
        AmbientBlobs()

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthCard(
                uiState = uiState,
                onEmailChange = viewModel::updateEmail,
                onPasswordChange = viewModel::updatePassword,
                onSubmit = {
                    focusManager.clearFocus()
                    viewModel.submit()
                },
                onToggleMode = viewModel::toggleMode
            )
        }
    }
}

@Composable
private fun AuthCard(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onToggleMode: () -> Unit
) {
    val shimmerTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -400f,
        targetValue = 400f,
        animationSpec = infiniteRepeatable(animation = tween(3000, easing = FastOutSlowInEasing)),
        label = "shimmerOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .wrapContentHeight()
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(24.dp, RoundedCornerShape(36.dp)),
            color = Color.White.copy(alpha = 0.75f),
            shape = RoundedCornerShape(36.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(36.dp))
            ) {
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.4f)
                ) {
                    val gradient = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent
                        )
                    )
                    drawRect(
                        brush = gradient,
                        topLeft = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f),
                        size = size.copy(width = size.width / 1.5f)
                    )
                }

                Column(
                    modifier = Modifier
                        .padding(horizontal = 28.dp, vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PulseLogo()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Echo AI",
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = Ink
                        )
                    )
                    Text(
                        text = "Your Daily Intelligence Companion",
                        fontSize = 14.sp,
                        color = Truffle,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(32.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        EchoInputField(
                            value = uiState.email,
                            onValueChange = onEmailChange,
                            placeholder = "Email address",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Email,
                                    contentDescription = null,
                                    tint = Truffle
                                )
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next
                            )
                        )

                        EchoInputField(
                            value = uiState.password,
                            onValueChange = onPasswordChange,
                            placeholder = "Password",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Truffle
                                )
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { onSubmit() })
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(onClick = { /* TODO */ }) {
                            Text(
                                text = "Forgot password?",
                                color = Truffle,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    GradientButton(
                        text = if (uiState.mode == AuthMode.Login) "Log In" else "Create Account",
                        loading = uiState.isLoading,
                        onClick = onSubmit
                    )

                    uiState.errorMessage?.let { error ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = error,
                            color = Color(0xFFB00020),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    uiState.successMessage?.let { message ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = message,
                            color = Color(0xFF1B5E20),
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DividerLabel(label = if (uiState.mode == AuthMode.Login) "New to Echo AI?" else "Already have an account?")

                    Spacer(modifier = Modifier.height(8.dp))

                    ToggleModeButton(
                        text = if (uiState.mode == AuthMode.Login) "Create Account" else "Log In Instead",
                        onClick = onToggleMode
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "By continuing, you agree to Echo AI's Terms of Service and Privacy Policy",
                        color = Truffle.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 24.dp)
                .size(width = 220.dp, height = 24.dp)
                .background(Espresso.copy(alpha = 0.12f), shape = CircleShape)
                .blur(40.dp)
        )
    }
}

@Composable
private fun PulseLogo() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 0, easing = FastOutSlowInEasing),
            repeatDelay = 2000
        ),
        label = "pulse1"
    )
    val pulse2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatDelay = 2000
        ),
        label = "pulse2"
    )
    val pulse3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatDelay = 2000
        ),
        label = "pulse3"
    )

    Box(
        modifier = Modifier
            .size(140.dp),
        contentAlignment = Alignment.Center
    ) {
        PulseRing(progress = pulse1, color = Cocoa)
        PulseRing(progress = pulse2, color = Truffle)
        PulseRing(progress = pulse3, color = Espresso)

        Box(
            modifier = Modifier
                .size(112.dp)
                .background(
                    brush = Brush.linearGradient(listOf(Cocoa, Truffle, Espresso)),
                    shape = CircleShape
                )
                .shadow(16.dp, CircleShape)
                .border(
                    width = 2.dp,
                    color = Color.White.copy(alpha = 0.1f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .background(
                        brush = Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.25f), Color.Transparent)
                        ),
                        shape = CircleShape
                    )
            )
            Icon(
                imageVector = Icons.Rounded.Podcasts,
                contentDescription = null,
                tint = SandLight,
                modifier = Modifier.size(42.dp)
            )
        }
    }
}

@Composable
private fun PulseRing(progress: Float, color: Color) {
    val scale = 1f + progress * 1.6f
    val alpha = 1f - progress
    Box(
        modifier = Modifier
            .matchParentSize()
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                alpha = alpha.coerceAtLeast(0f)
            )
            .border(
                width = 2.dp,
                color = color.copy(alpha = 0.6f),
                shape = CircleShape
            )
    )
}

@Composable
private fun EchoInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: @Composable () -> Unit,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val shape = RoundedCornerShape(24.dp)
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        textStyle = TextStyle(
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color.White.copy(alpha = 0.55f))
                    .border(
                        width = 1.dp,
                        color = Cocoa.copy(alpha = 0.35f),
                        shape = shape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(12.dp))
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = Truffle.copy(alpha = 0.4f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}

@Composable
private fun GradientButton(
    text: String,
    loading: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    androidx.compose.material3.Button(
        onClick = onClick,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                brush = Brush.linearGradient(listOf(Cocoa, Truffle, Espresso)),
                shape = shape
            ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun DividerLabel(label: String) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Cocoa.copy(alpha = 0.25f))
        )
        Text(
            text = label,
            color = Truffle,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(listOf(SandLight, SandSoft)),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ToggleModeButton(
    text: String,
    onClick: () -> Unit
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, Cocoa.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(
            text = text,
            color = Espresso,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AmbientBlobs() {
    Box(modifier = Modifier.fillMaxSize()) {
        Blob(
            color = Cocoa,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-40).dp, y = 60.dp)
                .size(220.dp),
            alpha = 0.12f
        )
        Blob(
            color = Espresso,
            modifier = Modifier
                .align(Alignment.Center)
                .size(420.dp),
            alpha = 0.07f
        )
        Blob(
            color = Truffle,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 40.dp, y = (-40).dp)
                .size(300.dp),
            alpha = 0.12f
        )
    }
}

@Composable
private fun Blob(color: Color, modifier: Modifier = Modifier, alpha: Float) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = alpha), shape = CircleShape)
            .blur(60.dp)
    )
}
