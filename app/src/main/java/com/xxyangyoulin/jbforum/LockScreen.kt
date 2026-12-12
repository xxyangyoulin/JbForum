package com.xxyangyoulin.jbforum

import android.app.Activity
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.Window
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * 应用锁门卫：锁定时在正常内容之上叠加遮罩层（不销毁底层内容的状态）。
 * 未启用应用锁时一切照旧。
 */
@Composable
internal fun AppLockGate(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxSize()) {
        content()
        if (AppLockManager.enabled && AppLockManager.locked) {
            LockScreen()
        }
    }
}

@Composable
private fun LockScreen() {
    if (AppLockManager.maskEnabled) {
        MaskLockScreen()
    } else {
        PlainLockScreen()
    }
}

/**
 * 伪装锁屏：白色页面 + 居中搜索框，样式模仿百度搜索。
 * 输入密码即解锁；输入其他内容则跳转百度搜索结果页。
 */
@Composable
private fun MaskLockScreen() {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }

    // 强制白色页面使用深色状态栏图标
    val view = LocalView.current
    DisposableEffect(view) {
        val window = findWindow(view)
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = true
        onDispose {
            if (previous != null) {
                controller.isAppearanceLightStatusBars = previous
            }
        }
    }

    fun submit() {
        val text = query
        if (text.isBlank()) return
        if (AppLockManager.verify(text)) {
            AppLockManager.unlock()
        } else {
            runCatching {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://www.baidu.com/s?wd=" + Uri.encode(text))
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            // 拦截所有触摸，避免误触到底层内容
            .pointerInput(Unit) {
                detectTapGestures { }
            }
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "百度",
                color = Color(0xFF2932E1),
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "百度一下，你就知道",
                color = Color(0xFF999999),
                fontSize = 13.sp
            )
            Spacer(Modifier.height(30.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFF2F3F5))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = Color(0xFF9AA0A6),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        // 输入内容与密码完全一致的瞬间立即解锁，无需点击按钮
                        if (AppLockManager.verify(it)) {
                            AppLockManager.unlock()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color(0xFF222222),
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(Color(0xFF4E6EF2)),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submit() }),
                    decorationBox = { innerTextField ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = "请输入您要搜索的内容",
                                    color = Color(0xFF9AA0A6),
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    }
                )
                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF4E6EF2))
                        .clickable { submit() }
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "百度一下",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

/**
 * 普通锁屏：无伪装时的密码输入页
 */
@Composable
private fun PlainLockScreen() {
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }

    fun tryUnlock() {
        if (password.isBlank()) return
        if (AppLockManager.verify(password)) {
            AppLockManager.unlock()
        } else {
            error = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .pointerInput(Unit) {
                detectTapGestures { }
            }
            .statusBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Outlined.Lock,
                contentDescription = null,
                tint = MutedText,
                modifier = Modifier.size(42.dp)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "应用已锁定",
                color = TitleText,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(24.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    error = false
                    // 输入内容与密码完全一致的瞬间立即解锁，无需点击按钮
                    if (AppLockManager.verify(it)) {
                        AppLockManager.unlock()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("请输入密码") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { tryUnlock() }),
                isError = error
            )
            if (error) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "密码错误，请重试",
                    color = Color(0xFFD32F2F),
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = { tryUnlock() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen,
                    contentColor = Color.White
                )
            ) {
                Text("解锁")
            }
        }
    }
}

/**
 * 首次进入应用时的设置引导：
 * 1. 询问是否设置应用锁
 * 2. 设置密码
 * 3. 询问是否展示伪装遮罩页面
 */
@Composable
internal fun AppLockFirstRunPrompt() {
    if (AppLockManager.promptShown) return
    var step by rememberSaveable { mutableStateOf(0) }
    when (step) {
        0 -> AlertDialog(
            onDismissRequest = { AppLockManager.markPromptShown() },
            title = { Text("设置应用锁") },
            text = {
                Text(
                    "是否为应用设置应用锁？\n\n" +
                        "设置后打开应用需要输入密码解锁。" +
                        "可启用伪装锁屏页面（百度搜索样式）：输入密码即可解锁，输入其他内容将跳转百度搜索。"
                )
            },
            confirmButton = {
                TextButton(onClick = { step = 1 }) { Text("设置") }
            },
            dismissButton = {
                TextButton(onClick = { AppLockManager.markPromptShown() }) { Text("暂不") }
            }
        )
        1 -> AppLockSetPasswordDialog(
            onDismiss = { AppLockManager.markPromptShown() },
            onSuccess = { password ->
                AppLockManager.setPassword(password)
                step = 2
            }
        )
        else -> AlertDialog(
            onDismissRequest = { AppLockManager.markPromptShown() },
            title = { Text("伪装锁屏页面") },
            text = {
                Text(
                    "锁屏是否显示为百度搜索页面？\n\n" +
                        "显示：伪装更自然，输入密码解锁，输入其他内容会跳转百度搜索。\n" +
                        "不显示：仅显示普通密码输入框。"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        AppLockManager.updateMaskEnabled(true)
                        AppLockManager.markPromptShown()
                    }
                ) { Text("显示伪装页") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        AppLockManager.updateMaskEnabled(false)
                        AppLockManager.markPromptShown()
                    }
                ) { Text("不显示") }
            }
        )
    }
}

/**
 * 设置密码对话框（首次引导与设置页共用）
 */
@Composable
internal fun AppLockSetPasswordDialog(
    onDismiss: () -> Unit,
    onSuccess: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置应用锁密码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    singleLine = true,
                    label = { Text("密码（至少4位）") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        error = null
                    },
                    singleLine = true,
                    label = { Text("确认密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
                error?.let {
                    Text(it, color = Color(0xFFD32F2F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        password.length < 4 -> error = "密码至少需要4位"
                        password != confirm -> error = "两次输入不一致"
                        else -> onSuccess(password)
                    }
                }
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

/**
 * 修改密码对话框（设置页使用，需先验证旧密码）
 */
@Composable
internal fun AppLockChangePasswordDialog(
    onDismiss: () -> Unit
) {
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("修改应用锁密码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = oldPassword,
                    onValueChange = {
                        oldPassword = it
                        error = null
                    },
                    singleLine = true,
                    label = { Text("当前密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        error = null
                    },
                    singleLine = true,
                    label = { Text("新密码（至少4位）") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    )
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = {
                        confirm = it
                        error = null
                    },
                    singleLine = true,
                    label = { Text("确认新密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
                error?.let {
                    Text(it, color = Color(0xFFD32F2F), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        !AppLockManager.verify(oldPassword) -> error = "当前密码错误"
                        newPassword.length < 4 -> error = "新密码至少需要4位"
                        newPassword != confirm -> error = "两次输入不一致"
                        else -> {
                            AppLockManager.setPassword(newPassword)
                            onDismiss()
                            android.widget.Toast.makeText(context, "密码已修改", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            ) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

private fun findWindow(view: View): Window? {
    var context = view.context
    while (context is ContextWrapper) {
        if (context is Activity) return context.window
        context = context.baseContext
    }
    return null
}
