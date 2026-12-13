package com.hilingual.devtools.inspector

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.TextView
import androidx.compose.runtime.tooling.CompositionData
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.children
import com.hilingual.core.common.util.suspendRunCatching
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import androidx.compose.ui.R as ComposeUiR

@SuppressLint("ViewConstructor", "AppCompatCustomView", "SetTextI18n")
internal class ComposableNameView(
    context: Context,
    private val contentView: ViewGroup,
) : TextView(context) {

    private var scope: CoroutineScope? = null
    private var inspector: ComposableInspector? = null
    private var screenText = "화면 확인 중"
    private var touchText = "화면을 터치하면 컴포넌트 이름이 표시됩니다."

    init {
        setBackgroundColor(Color.argb(180, 0, 0, 0))
        setTextColor(Color.WHITE)
        textSize = 11f
        setPadding(16, 8, 16, 8)
        render()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        scope = MainScope().also { scope ->
            scope.launch {
                suspendRunCatching {
                    val hashes = withContext(Dispatchers.IO) { ComposableInspector.loadAppPackageHashes(context) }
                    val inspector = ComposableInspector(hashes).also { inspector = it }
                    while (isActive) {
                        updateScreen(inspector)
                        delay(REFRESH_INTERVAL_MILLIS)
                    }
                }.onFailure(Timber::e)
            }
        }
    }

    override fun onDetachedFromWindow() {
        scope?.cancel()
        scope = null
        super.onDetachedFromWindow()
    }

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        translationY = insets.getInsets(WindowInsets.Type.statusBars()).top.toFloat()
        return super.onApplyWindowInsets(insets)
    }

    fun onTouchDown(x: Float, y: Float) {
        val inspector = inspector ?: return
        runCatching {
            val name = inspector.inspect(findTables())
                .filter { it.bounds.contains(Offset(x, y)) }
                .minByOrNull { it.bounds.width * it.bounds.height }
                ?.name
                ?: return
            touchText = "터치: ${name.functionName} (${name.fileName})"
            render()
        }.onFailure(Timber::e)
    }

    private fun updateScreen(inspector: ComposableInspector) {
        val screens = inspector.inspect(findTables())
            .map { it.name.functionName }
            .filter { it.endsWith(SCREEN_SUFFIX) }
            .distinct()
        val visibleScreens = screens.filterNot { it == ROOT_SCREEN }.ifEmpty { screens }
        screenText = "화면: ${visibleScreens.joinToString().ifEmpty { "없음" }}"
        render()
    }

    @Suppress("UNCHECKED_CAST")
    private fun findTables(): Set<CompositionData> =
        contentView.children
            .filterIsInstance<ComposeView>()
            .mapNotNull {
                it.getChildAt(0)?.getTag(ComposeUiR.id.inspection_slot_table_set) as? Set<CompositionData>
            }
            .flatten()
            .toSet()

    private fun render() {
        text = "$screenText\n$touchText"
    }

    private companion object {
        const val REFRESH_INTERVAL_MILLIS = 1_000L
        const val SCREEN_SUFFIX = "Screen"
        const val ROOT_SCREEN = "MainScreen"
    }
}
