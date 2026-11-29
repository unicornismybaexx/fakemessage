package com.swiftchat.android.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiftchat.android.ui.theme.Inter
import com.swiftchat.android.ui.theme.IosBlue
import com.swiftchat.android.ui.theme.IosBlueDark
import com.swiftchat.android.ui.theme.Label
import com.swiftchat.android.ui.theme.LabelDark
import com.swiftchat.android.ui.theme.SecondaryLabel
import com.swiftchat.android.ui.theme.SecondaryLabelDark
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactEditorSheet(
    currentName: String,
    avatar: ImageBitmap?,
    avatarRes: Int,
    isSavingAvatar: Boolean,
    onPickAvatar: (Uri) -> Unit,
    onSaveName: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val dark = isSystemInDarkTheme()
    val label = if (dark) LabelDark else Label
    val secondary = if (dark) SecondaryLabelDark else SecondaryLabel
    val accent = if (dark) IosBlueDark else IosBlue
    val fieldBackground = if (dark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val sheetTint = if (dark) Color(0xF21C1C1E) else Color(0xF7FFFFFF)
    val sheetShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val interaction = remember { MutableInteractionSource() }
    var draftName by rememberSaveable { mutableStateOf(currentName) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onPickAvatar(uri)
    }

    val openPicker: () -> Unit = {
        picker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val saveAndDismiss: () -> Unit = {
        onSaveName(draftName)
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = {
            onSaveName(draftName)
            onDismiss()
        },
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        scrimColor = Color.Black.copy(alpha = 0.32f),
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .liquidGlass(shape = sheetShape, tint = sheetTint, elevation = 0.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp)
                .padding(top = 10.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(secondary.copy(alpha = 0.35f)),
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(modifier = Modifier.fillMaxWidth().height(28.dp)) {
                Text(
                    text = "Edit Contact",
                    color = label,
                    fontFamily = Inter,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier.align(Alignment.Center),
                )
                Text(
                    text = "Done",
                    color = accent,
                    fontFamily = Inter,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.2).sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = saveAndDismiss,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = openPicker,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.size(96.dp)) {
                    ContactAvatarImage(
                        avatar = avatar,
                        fallbackRes = avatarRes,
                        contentDescription = "Profile picture",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                    )

                    if (isSavingAvatar) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (dark) Color(0xFF2C2C2E) else Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        CameraIcon(
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Choose Photo",
                color = accent,
                fontFamily = Inter,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.1).sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = openPicker,
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))

            BasicTextField(
                value = draftName,
                onValueChange = { draftName = it.replace('\n', ' ').take(40) },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = Inter,
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    letterSpacing = (-0.2).sp,
                    color = label,
                ),
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { saveAndDismiss() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(fieldBackground)
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (draftName.isEmpty()) {
                            Text(
                                text = "Name",
                                color = secondary,
                                fontFamily = Inter,
                                fontSize = 17.sp,
                                lineHeight = 22.sp,
                                letterSpacing = (-0.2).sp,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Saved on this device",
                color = secondary,
                fontFamily = Inter,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = 0.sp,
            )
        }
    }
}
