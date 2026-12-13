@file:OptIn(ComposeToolingApi::class)

package com.hilingual.devtools.inspector

import android.content.Context
import androidx.compose.runtime.tooling.ComposeToolingApi
import androidx.compose.runtime.tooling.CompositionData
import androidx.compose.runtime.tooling.CompositionGroup
import androidx.compose.runtime.tooling.parseSourceInformation
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutInfo
import androidx.compose.ui.layout.boundsInWindow
import dalvik.system.DexFile
import kotlin.math.absoluteValue

internal data class ComposableName(val functionName: String, val fileName: String)

internal data class ComposableBounds(val name: ComposableName, val bounds: Rect)

internal class ComposableInspector(private val appPackageHashes: Set<String>) {

    private val nameCache = mutableMapOf<String, ComposableName?>()

    fun inspect(tables: Collection<CompositionData>): List<ComposableBounds> = buildList {
        tables.toList().forEach { table ->
            table.compositionGroups.forEach { collect(it, this) }
        }
    }

    private fun collect(group: CompositionGroup, result: MutableList<ComposableBounds>): Rect? {
        var childBounds: Rect? = null
        group.compositionGroups.forEach { child ->
            val bounds = collect(child, result) ?: return@forEach
            childBounds = childBounds?.union(bounds) ?: bounds
        }

        val node = group.node
        val bounds = if (node is LayoutInfo) node.visibleBounds() else childBounds
        if (bounds != null) {
            group.sourceInfo?.let(::findName)?.let { result += ComposableBounds(it, bounds) }
        }
        return bounds
    }

    private fun findName(sourceInfo: String): ComposableName? {
        if (sourceInfo !in nameCache) nameCache[sourceInfo] = parseName(sourceInfo)
        return nameCache[sourceInfo]
    }

    private fun parseName(sourceInfo: String): ComposableName? {
        val source = parseSourceInformation(sourceInfo) ?: return null
        val functionName = source.functionName?.takeIf { it.isNotBlank() } ?: return null
        val fileName = source.sourceFile ?: return null
        return if (source.packageHash in appPackageHashes) ComposableName(functionName, fileName) else null
    }

    private fun LayoutInfo.visibleBounds(): Rect? {
        if (!isAttached || !isPlaced) return null
        return coordinates.boundsInWindow().takeUnless { it.isEmpty }
    }

    private fun Rect.union(other: Rect) = Rect(
        left = minOf(left, other.left),
        top = minOf(top, other.top),
        right = maxOf(right, other.right),
        bottom = maxOf(bottom, other.bottom),
    )

    companion object {
        private const val APP_PACKAGE_PREFIX = "com.hilingual."

        @Suppress("DEPRECATION")
        fun loadAppPackageHashes(context: Context): Set<String> {
            val dexFile = DexFile(context.applicationInfo.sourceDir)
            return try {
                dexFile.entries().asSequence()
                    .filter { it.startsWith(APP_PACKAGE_PREFIX) }
                    .map { it.substringBeforeLast('.') }
                    .distinct()
                    .map(::packageHash)
                    .toSet()
            } finally {
                dexFile.close()
            }
        }

        private fun packageHash(packageName: String): String =
            packageName.fold(0) { hash, char -> hash * 31 + char.code }.absoluteValue.toString(36)
    }
}
