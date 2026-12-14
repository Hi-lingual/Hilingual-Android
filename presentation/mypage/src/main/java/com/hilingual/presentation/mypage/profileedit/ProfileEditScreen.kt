/*
 * Copyright 2025 The Hilingual Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hilingual.presentation.mypage.profileedit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hilingual.core.common.extension.collectSideEffect
import com.hilingual.core.common.extension.noRippleClickable
import com.hilingual.core.common.extension.statusBarColor
import com.hilingual.core.common.extension.subScreenPadding
import com.hilingual.core.common.model.HilingualMessage
import com.hilingual.core.common.trigger.LocalDialogTrigger
import com.hilingual.core.common.trigger.LocalMessageController
import com.hilingual.core.common.util.UiState
import com.hilingual.core.designsystem.component.indicator.HilingualLoadingIndicator
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.ui.component.bottomsheet.HilingualProfileImageBottomSheet
import com.hilingual.core.ui.component.picker.ProfileImagePicker
import com.hilingual.core.ui.component.topappbar.BackTopAppBar
import com.hilingual.presentation.mypage.MyPageSideEffect
import com.hilingual.presentation.mypage.MyPageUiState
import com.hilingual.presentation.mypage.MyPageViewModel
import com.hilingual.presentation.mypage.component.ProfileItem
import com.hilingual.presentation.mypage.component.WithdrawDialog
import com.hilingual.core.designsystem.R as DesignSystemR

@Composable
internal fun ProfileEditRoute(
    paddingValues: PaddingValues,
    navigateUp: () -> Unit,
    navigateToNicknameEdit: () -> Unit,
    viewModel: MyPageViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSessionEnding by viewModel.isSessionEnding.collectAsStateWithLifecycle()
    val dialogTrigger = LocalDialogTrigger.current
    val messageController = LocalMessageController.current

    viewModel.sideEffect.collectSideEffect { sideEffect ->
        when (sideEffect) {
            is MyPageSideEffect.ShowErrorDialog -> dialogTrigger.show(onClick = navigateUp)
            is MyPageSideEffect.ShowToast -> messageController(HilingualMessage.Toast(sideEffect.message))
            else -> {}
        }
    }

    when (val state = uiState) {
        is UiState.Success -> {
            ProfileEditScreen(
                paddingValues = paddingValues,
                onBackClick = navigateUp,
                profileLoginInfo = state.data,
                onProfileImageUriChanged = viewModel::patchProfileImage,
                onWithdrawClick = viewModel::withdraw,
                onNicknameEditClick = navigateToNicknameEdit,
            )
        }

        else -> {}
    }

    if (isSessionEnding) {
        HilingualLoadingIndicator(
            backgroundColor = HilingualTheme.colors.dim1,
        )
    }
}

@Composable
private fun ProfileEditScreen(
    paddingValues: PaddingValues,
    profileLoginInfo: MyPageUiState,
    onBackClick: () -> Unit,
    onProfileImageUriChanged: (Uri?) -> Unit,
    onWithdrawClick: () -> Unit,
    onNicknameEditClick: () -> Unit,
) {
    var imageUri by remember { mutableStateOf<String?>(profileLoginInfo.profileImageUrl.takeIf { it.isNotBlank() }) }
    var isImageSheetVisible by remember { mutableStateOf(false) }
    var isWithdrawDialogVisible by remember { mutableStateOf(false) }

    val singlePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                imageUri = uri.toString()
                onProfileImageUriChanged(uri)
            }
        },
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarColor(HilingualTheme.colors.white)
            .background(HilingualTheme.colors.white)
            .subScreenPadding(paddingValues),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BackTopAppBar(
            title = "내 정보 수정",
            onBackClicked = onBackClick,
        )

        Spacer(modifier = Modifier.height(46.dp))

        ProfileImagePicker(
            onClick = { isImageSheetVisible = true },
            imageUrl = imageUri,
        )

        Spacer(modifier = Modifier.height(48.dp))

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ProfileItem(
                label = "닉네임",
                value = profileLoginInfo.profileNickname,
                onClick = onNicknameEditClick,
                trailingContent = {
                    Icon(
                        modifier = Modifier
                            .size(24.dp),
                        imageVector = ImageVector.vectorResource(DesignSystemR.drawable.ic_pen_24),
                        contentDescription = null,
                        tint = HilingualTheme.colors.gray300,
                    )
                },
            )
            ProfileItem(label = "연결된 소셜 계정", value = profileLoginInfo.profileProvider)
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "회원탈퇴",
            color = HilingualTheme.colors.gray400,
            style = HilingualTheme.typography.bodyR14,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .padding(vertical = 4.dp)
                .noRippleClickable(onClick = { isWithdrawDialogVisible = true }),
        )

        Spacer(modifier = Modifier.height(16.dp))
    }

    HilingualProfileImageBottomSheet(
        isVisible = isImageSheetVisible,
        onDismiss = { isImageSheetVisible = false },
        onDefaultImageClick = {
            isImageSheetVisible = false
            if (imageUri != null) {
                imageUri = null
                onProfileImageUriChanged(null)
            }
        },
        onGalleryImageClick = {
            isImageSheetVisible = false
            singlePhotoPickerLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly,
                ),
            )
        },
    )

    WithdrawDialog(
        isVisible = isWithdrawDialogVisible,
        onDismiss = { isWithdrawDialogVisible = false },
        onDeleteClick = {
            isWithdrawDialogVisible = false
            onWithdrawClick()
        },
    )
}

@Preview
@Composable
private fun ProfileEditScreenPreview() {
    HilingualTheme {
        ProfileEditScreen(
            paddingValues = PaddingValues(),
            profileLoginInfo = MyPageUiState(
                profileImageUrl = "",
                profileNickname = "하링이",
                profileProvider = "구글 로그인",
            ),
            onBackClick = {},
            onProfileImageUriChanged = {},
            onWithdrawClick = {},
            onNicknameEditClick = {},
        )
    }
}
