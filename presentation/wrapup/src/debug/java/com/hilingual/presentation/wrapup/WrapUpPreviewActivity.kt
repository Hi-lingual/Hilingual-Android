package com.hilingual.presentation.wrapup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hilingual.core.designsystem.theme.HilingualTheme
import com.hilingual.core.ui.util.rememberImageExporter
import com.hilingual.presentation.wrapup.model.WrapUpUiModel
import com.hilingual.presentation.wrapup.motion.LocalWrapUpMotionEnabled

class WrapUpPreviewActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val page = WrapUpPage.entries.firstOrNull { it.name == intent.getStringExtra("page") } ?: WrapUpPage.COVER
        val entries = intent.getIntExtra("entries", 36)
        val sealed = intent.getBooleanExtra("sealed", false)
        val motionEnabled = intent.getBooleanExtra("motion", false)
        val singleDiary = intent.getBooleanExtra("singleDiary", false)
        setContent {
            HilingualTheme {
                CompositionLocalProvider(LocalWrapUpMotionEnabled provides motionEnabled) {
                    val state = remember { WrapUpState(page = page) }
                    var capsule by remember { mutableStateOf(TimeCapsuleUiState()) }
                    var data by remember {
                        val sample = if (entries == 0) {
                            WrapUpUiModel.FakeEmpty
                        } else {
                            WrapUpUiModel.Fake.copy(
                                numbers = WrapUpUiModel.Fake.numbers.copy(entries = entries.toLong()),
                            )
                        }
                        mutableStateOf(
                            sample.copy(
                                firstDiary = if (singleDiary) sample.longestDiary else sample.firstDiary,
                                timeCapsule = sample.timeCapsule.copy(isSealed = sealed),
                            ),
                        )
                    }
                    val exporter = rememberImageExporter()
                    WrapUpScreen(
                        data = data,
                        capsule = capsule,
                        state = state,
                        onClose = ::finish,
                        onTextChanged = { if (it.length <= 300) capsule = capsule.copy(text = it) },
                        onDiscardCapsule = { capsule = TimeCapsuleUiState() },
                        onSealCapsule = {
                            state.isSealingAnimationPlaying = true
                            data = data.copy(timeCapsule = data.timeCapsule.copy(isSealed = true))
                        },
                        onSaveImage = { exporter.saveToGallery("wrapup_preview", onSuccess = {}) },
                        onShareImage = { exporter.share("wrapup_preview") },
                        onWriteDiary = ::finish,
                        onOpenSurvey = {},
                        exportContent = {
                            WrapUpExportLayout(data = data, page = state.page, modifier = exporter.recordModifier)
                        },
                    )
                }
            }
        }
    }
}
