package com.vutx.fluxtv.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

enum class FluxIconStyle {
    LINE,
    SOLID
}

object FluxIcons {

    fun play(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxPlayLine") {
            moveTo(6f, 4f); lineTo(20f, 12f); lineTo(6f, 20f); close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxPlaySolid") {
            moveTo(6.5f, 4.27f)
            curveTo(5.83f, 3.89f, 5f, 4.37f, 5f, 5.14f)
            verticalLineTo(18.86f)
            curveTo(5f, 19.63f, 5.83f, 20.11f, 6.5f, 19.73f)
            lineTo(18.52f, 12.87f)
            curveTo(19.16f, 12.5f, 19.16f, 11.5f, 18.52f, 11.13f)
            close()
        }
    }

    fun pause(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxPauseLine") {
            roundRect(6f, 4f, 4f, 16f, 1.5f)
            roundRect(14f, 4f, 4f, 16f, 1.5f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxPauseSolid") {
            roundRect(5.5f, 4f, 4.5f, 16f, 2f)
            roundRect(14f, 4f, 4.5f, 16f, 2f)
        }
    }

    fun skipPrevious(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxPrevLine") {
            moveTo(19f, 20f); lineTo(9f, 12f); lineTo(19f, 4f); close()
            moveTo(5f, 5f); verticalLineTo(19f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxPrevSolid") {
            moveTo(18.45f, 4.17f); lineTo(8.95f, 11.17f)
            curveTo(8.4f, 11.58f, 8.4f, 12.42f, 8.95f, 12.83f)
            lineTo(18.45f, 19.83f)
            curveTo(19.12f, 20.32f, 20f, 19.84f, 20f, 19f)
            verticalLineTo(5f)
            curveTo(20f, 4.16f, 19.12f, 3.68f, 18.45f, 4.17f); close()
            roundRect(4f, 4.5f, 2.2f, 15f, 1.1f)
        }
    }

    fun skipNext(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxNextLine") {
            moveTo(5f, 4f); lineTo(15f, 12f); lineTo(5f, 20f); close()
            moveTo(19f, 5f); verticalLineTo(19f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxNextSolid") {
            moveTo(5.55f, 4.17f)
            curveTo(4.88f, 3.68f, 4f, 4.16f, 4f, 5f)
            verticalLineTo(19f)
            curveTo(4f, 19.84f, 4.88f, 20.32f, 5.55f, 19.83f)
            lineTo(15.05f, 12.83f)
            curveTo(15.6f, 12.42f, 15.6f, 11.58f, 15.05f, 11.17f)
            close()
            roundRect(17.8f, 4.5f, 2.2f, 15f, 1.1f)
        }
    }

    fun library(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxLibraryLine") {
            moveTo(9f, 18f); verticalLineTo(5f); lineTo(21f, 3f); verticalLineTo(16f)
            circle(6f, 18f, 3f)
            circle(18f, 16f, 3f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxLibrarySolid") {
            moveTo(8f, 5f); lineTo(21f, 2.8f); verticalLineTo(16f)
            curveTo(21f, 18.2f, 19.2f, 20f, 17f, 20f)
            curveTo(14.8f, 20f, 13f, 18.2f, 13f, 16f)
            curveTo(13f, 13.8f, 14.8f, 12f, 17f, 12f)
            curveTo(17.7f, 12f, 18.4f, 12.2f, 19f, 12.5f)
            verticalLineTo(7.2f); lineTo(10f, 8.7f); verticalLineTo(18f)
            curveTo(10f, 20.2f, 8.2f, 22f, 6f, 22f)
            curveTo(3.8f, 22f, 2f, 20.2f, 2f, 18f)
            curveTo(2f, 15.8f, 3.8f, 14f, 6f, 14f)
            curveTo(6.7f, 14f, 7.4f, 14.2f, 8f, 14.5f)
            close()
        }
    }

    fun folder(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxFolderLine") {
            moveTo(3f, 7f)
            curveTo(3f, 5.9f, 3.9f, 5f, 5f, 5f)
            horizontalLineTo(9.6f)
            lineTo(11.6f, 7.6f)
            horizontalLineTo(19f)
            curveTo(20.1f, 7.6f, 21f, 8.5f, 21f, 9.6f)
            verticalLineTo(17.5f)
            curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
            horizontalLineTo(5f)
            curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f)
            close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxFolderSolid") {
            moveTo(2.5f, 6.8f)
            curveTo(2.5f, 5.25f, 3.75f, 4f, 5.3f, 4f)
            horizontalLineTo(9.5f)
            lineTo(11.7f, 6.8f)
            horizontalLineTo(18.7f)
            curveTo(20.25f, 6.8f, 21.5f, 8.05f, 21.5f, 9.6f)
            verticalLineTo(17.2f)
            curveTo(21.5f, 18.75f, 20.25f, 20f, 18.7f, 20f)
            horizontalLineTo(5.3f)
            curveTo(3.75f, 20f, 2.5f, 18.75f, 2.5f, 17.2f)
            close()
        }
    }

    fun playlist(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxPlaylistLine") {
            moveTo(3f, 6f); horizontalLineTo(16f)
            moveTo(3f, 12f); horizontalLineTo(12f)
            moveTo(3f, 18f); horizontalLineTo(12f)
            moveTo(21f, 15f); verticalLineTo(6f)
            circle(18.5f, 18f, 2.5f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxPlaylistSolid") {
            roundRect(2.5f, 5f, 13.5f, 2.2f, 1.1f)
            roundRect(2.5f, 11f, 9.5f, 2.2f, 1.1f)
            roundRect(2.5f, 17f, 8.5f, 2.2f, 1.1f)
            roundRect(19.5f, 5f, 2.2f, 12.5f, 1.1f)
            circle(18f, 18f, 3.2f)
        }
    }

    fun search(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxSearchLine") {
            circle(11f, 11f, 7.5f)
            moveTo(20.5f, 20.5f); lineTo(16.3f, 16.3f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxSearchSolid", PathFillType.EvenOdd) {
            circle(11f, 11f, 8.5f)
            circle(11f, 11f, 4.2f)
            moveTo(16.2f, 17.6f); lineTo(19.7f, 21.1f)
            curveTo(20.2f, 21.6f, 21f, 21.6f, 21.4f, 21.1f)
            curveTo(21.9f, 20.7f, 21.9f, 19.9f, 21.4f, 19.4f)
            lineTo(17.9f, 15.9f); close()
        }
    }

    fun favorite(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxFavoriteLine") {
            moveTo(12f, 20.2f)
            lineTo(4.5f, 12.8f)
            curveTo(2.4f, 10.7f, 2.4f, 7.3f, 4.5f, 5.2f)
            curveTo(6.6f, 3.1f, 10f, 3.1f, 12f, 5.5f)
            curveTo(14f, 3.1f, 17.4f, 3.1f, 19.5f, 5.2f)
            curveTo(21.6f, 7.3f, 21.6f, 10.7f, 19.5f, 12.8f)
            close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxFavoriteSolid") {
            moveTo(12f, 21f)
            lineTo(4.2f, 13.3f)
            curveTo(2f, 11.1f, 2f, 7.4f, 4.2f, 5.2f)
            curveTo(6.4f, 3f, 10f, 3f, 12f, 5.4f)
            curveTo(14f, 3f, 17.6f, 3f, 19.8f, 5.2f)
            curveTo(22f, 7.4f, 22f, 11.1f, 19.8f, 13.3f)
            close()
        }
    }

    fun audioCd(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxCdLine") {
            circle(12f, 12f, 9f)
            circle(12f, 12f, 2.6f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxCdSolid", PathFillType.EvenOdd) {
            circle(12f, 12f, 9.8f)
            circle(12f, 12f, 3.2f)
        }
    }

    fun video(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxVideoLine") {
            roundRect(3f, 5f, 18f, 14f, 3f)
            moveTo(10f, 9f); lineTo(15f, 12f); lineTo(10f, 15f); close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxVideoSolid", PathFillType.EvenOdd) {
            roundRect(2.2f, 4.2f, 19.6f, 15.6f, 3.5f)
            moveTo(10f, 8.8f); lineTo(15.6f, 12f); lineTo(10f, 15.2f); close()
        }
    }

    fun equalizer(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxEqLine") {
            moveTo(6f, 20f); verticalLineTo(14f); moveTo(6f, 10f); verticalLineTo(4f); circle(6f, 12f, 2f)
            moveTo(12f, 20f); verticalLineTo(10f); moveTo(12f, 6f); verticalLineTo(4f); circle(12f, 8f, 2f)
            moveTo(18f, 20f); verticalLineTo(16f); moveTo(18f, 12f); verticalLineTo(4f); circle(18f, 14f, 2f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxEqSolid") {
            roundRect(5f, 3.5f, 2f, 17f, 1f); circle(6f, 12f, 2.8f)
            roundRect(11f, 3.5f, 2f, 17f, 1f); circle(12f, 8f, 2.8f)
            roundRect(17f, 3.5f, 2f, 17f, 1f); circle(18f, 14f, 2.8f)
        }
    }

    fun settings(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxSettingsLine") {
            circle(12f, 12f, 3f)
            circle(12f, 12f, 6.8f)
            // 8 symmetric gear teeth (cardinal + diagonal)
            moveTo(12f, 2.2f); verticalLineTo(4.6f)
            moveTo(12f, 19.4f); verticalLineTo(21.8f)
            moveTo(2.2f, 12f); horizontalLineTo(4.6f)
            moveTo(19.4f, 12f); horizontalLineTo(21.8f)
            moveTo(5.1f, 5.1f); lineTo(6.8f, 6.8f)
            moveTo(17.2f, 17.2f); lineTo(18.9f, 18.9f)
            moveTo(18.9f, 5.1f); lineTo(17.2f, 6.8f)
            moveTo(6.8f, 17.2f); lineTo(5.1f, 18.9f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxSettingsSolid", PathFillType.EvenOdd) {
            circle(12f, 12f, 8.8f)
            circle(12f, 12f, 3.4f)
        }
    }

    fun sleepTimer(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxSleepLine") {
            moveTo(20.5f, 14.5f)
            curveTo(19.3f, 18.2f, 15.8f, 20.8f, 11.7f, 20.8f)
            curveTo(6.6f, 20.8f, 2.5f, 16.7f, 2.5f, 11.6f)
            curveTo(2.5f, 7.5f, 5.1f, 4f, 8.8f, 2.8f)
            curveTo(7.4f, 7.2f, 10.2f, 12.1f, 14.7f, 13.7f)
            curveTo(16.6f, 14.4f, 18.7f, 14.7f, 20.5f, 14.5f)
            close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxSleepSolid") {
            moveTo(20.8f, 14.5f)
            curveTo(19.6f, 18.5f, 16f, 21.2f, 11.6f, 21.2f)
            curveTo(6.3f, 21.2f, 2f, 16.9f, 2f, 11.6f)
            curveTo(2f, 7.2f, 4.9f, 3.5f, 9f, 2.3f)
            curveTo(7.3f, 7.2f, 10.2f, 12.4f, 15f, 14f)
            curveTo(17f, 14.6f, 19f, 14.8f, 20.8f, 14.5f)
            close()
        }
    }

    // ==================== DIRECTIONAL ARROWS & CHEVRONS ====================

    fun arrowRight(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxArrowRightLine") {
            moveTo(5f, 12f); horizontalLineTo(19f)
            moveTo(13f, 6f); lineTo(19f, 12f); lineTo(13f, 18f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxArrowRightSolid") {
            moveTo(4.5f, 10.75f); horizontalLineTo(13f); verticalLineTo(6.5f)
            curveTo(13f, 5.65f, 14f, 5.2f, 14.65f, 5.75f)
            lineTo(20.3f, 11.2f)
            curveTo(20.75f, 11.63f, 20.75f, 12.37f, 20.3f, 12.8f)
            lineTo(14.65f, 18.25f)
            curveTo(14f, 18.8f, 13f, 18.35f, 13f, 17.5f)
            verticalLineTo(13.25f); horizontalLineTo(4.5f)
            curveTo(3.8f, 13.25f, 3.25f, 12.7f, 3.25f, 12f)
            curveTo(3.25f, 11.3f, 3.8f, 10.75f, 4.5f, 10.75f); close()
        }
    }

    fun arrowLeft(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxArrowLeftLine") {
            moveTo(19f, 12f); horizontalLineTo(5f)
            moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxArrowLeftSolid") {
            moveTo(19.5f, 10.75f); horizontalLineTo(11f); verticalLineTo(6.5f)
            curveTo(11f, 5.65f, 10f, 5.2f, 9.35f, 5.75f)
            lineTo(3.7f, 11.2f)
            curveTo(3.25f, 11.63f, 3.25f, 12.37f, 3.7f, 12.8f)
            lineTo(9.35f, 18.25f)
            curveTo(10f, 18.8f, 11f, 18.35f, 11f, 17.5f)
            verticalLineTo(13.25f); horizontalLineTo(19.5f)
            curveTo(20.2f, 13.25f, 20.75f, 12.7f, 20.75f, 12f)
            curveTo(20.75f, 11.3f, 20.2f, 10.75f, 19.5f, 10.75f); close()
        }
    }

    fun arrowUp(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxArrowUpLine") {
            moveTo(12f, 19f); verticalLineTo(5f)
            moveTo(6f, 11f); lineTo(12f, 5f); lineTo(18f, 11f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxArrowUpSolid") {
            moveTo(10.75f, 19.5f); verticalLineTo(11f); horizontalLineTo(6.5f)
            curveTo(5.65f, 11f, 5.2f, 10f, 5.75f, 9.35f)
            lineTo(11.2f, 3.7f)
            curveTo(11.63f, 3.25f, 12.37f, 3.25f, 12.8f, 3.7f)
            lineTo(18.25f, 9.35f)
            curveTo(18.8f, 10f, 18.35f, 11f, 17.5f, 11f)
            horizontalLineTo(13.25f); verticalLineTo(19.5f)
            curveTo(13.25f, 20.2f, 12.7f, 20.75f, 12f, 20.75f)
            curveTo(11.3f, 20.75f, 10.75f, 20.2f, 10.75f, 19.5f); close()
        }
    }

    fun arrowDown(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxArrowDownLine") {
            moveTo(12f, 5f); verticalLineTo(19f)
            moveTo(6f, 13f); lineTo(12f, 19f); lineTo(18f, 13f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxArrowDownSolid") {
            moveTo(10.75f, 4.5f); verticalLineTo(13f); horizontalLineTo(6.5f)
            curveTo(5.65f, 13f, 5.2f, 14f, 5.75f, 14.65f)
            lineTo(11.2f, 20.3f)
            curveTo(11.63f, 20.75f, 12.37f, 20.75f, 12.8f, 20.3f)
            lineTo(18.25f, 14.65f)
            curveTo(18.8f, 14f, 18.35f, 13f, 17.5f, 13f)
            horizontalLineTo(13.25f); verticalLineTo(4.5f)
            curveTo(13.25f, 3.8f, 12.7f, 3.25f, 12f, 3.25f)
            curveTo(11.3f, 3.25f, 10.75f, 3.8f, 10.75f, 4.5f); close()
        }
    }

    fun chevronRight(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxChevronRightLine") {
            moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxChevronRightSolid") {
            moveTo(8.5f, 6.2f)
            curveTo(8.5f, 5.3f, 9.55f, 4.85f, 10.2f, 5.45f)
            lineTo(16.2f, 11.2f)
            curveTo(16.65f, 11.63f, 16.65f, 12.37f, 16.2f, 12.8f)
            lineTo(10.2f, 18.55f)
            curveTo(9.55f, 19.15f, 8.5f, 18.7f, 8.5f, 17.8f); close()
        }
    }

    fun chevronLeft(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxChevronLeftLine") {
            moveTo(15f, 6f); lineTo(9f, 12f); lineTo(15f, 18f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxChevronLeftSolid") {
            moveTo(15.5f, 6.2f)
            curveTo(15.5f, 5.3f, 14.45f, 4.85f, 13.8f, 5.45f)
            lineTo(7.8f, 11.2f)
            curveTo(7.35f, 11.63f, 7.35f, 12.37f, 7.8f, 12.8f)
            lineTo(13.8f, 18.55f)
            curveTo(14.45f, 19.15f, 15.5f, 18.7f, 15.5f, 17.8f); close()
        }
    }

    fun chevronDown(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxChevronDownLine") {
            moveTo(6f, 9f); lineTo(12f, 15f); lineTo(18f, 9f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxChevronDownSolid") {
            moveTo(6.2f, 8.5f)
            curveTo(5.3f, 8.5f, 4.85f, 9.55f, 5.45f, 10.2f)
            lineTo(11.2f, 16.2f)
            curveTo(11.63f, 16.65f, 12.37f, 16.65f, 12.8f, 16.2f)
            lineTo(18.55f, 10.2f)
            curveTo(19.15f, 9.55f, 18.7f, 8.5f, 17.8f, 8.5f); close()
        }
    }

    fun chevronUp(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxChevronUpLine") {
            moveTo(6f, 15f); lineTo(12f, 9f); lineTo(18f, 15f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxChevronUpSolid") {
            moveTo(6.2f, 15.5f)
            curveTo(5.3f, 15.5f, 4.85f, 14.45f, 5.45f, 13.8f)
            lineTo(11.2f, 7.8f)
            curveTo(11.63f, 7.35f, 12.37f, 7.35f, 12.8f, 7.8f)
            lineTo(18.55f, 13.8f)
            curveTo(19.15f, 14.45f, 18.7f, 15.5f, 17.8f, 15.5f); close()
        }
    }

    fun plus(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxPlusLine") {
            moveTo(12f, 5f); verticalLineTo(19f)
            moveTo(5f, 12f); horizontalLineTo(19f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxPlusSolid") {
            roundRect(10.75f, 4.5f, 2.5f, 15f, 1.25f)
            roundRect(4.5f, 10.75f, 15f, 2.5f, 1.25f)
        }
    }

    fun delete(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxDeleteLine") {
            moveTo(3f, 6f); horizontalLineTo(21f)
            moveTo(8f, 6f); verticalLineTo(4.5f)
            curveTo(8f, 3.7f, 8.7f, 3f, 9.5f, 3f)
            horizontalLineTo(14.5f)
            curveTo(15.3f, 3f, 16f, 3.7f, 16f, 4.5f)
            verticalLineTo(6f)
            moveTo(6f, 6f); lineTo(7f, 19.2f)
            curveTo(7.1f, 20.2f, 7.9f, 21f, 9f, 21f)
            horizontalLineTo(15f)
            curveTo(16.1f, 21f, 16.9f, 20.2f, 17f, 19.2f)
            lineTo(18f, 6f)
            moveTo(10f, 10.5f); verticalLineTo(16.5f)
            moveTo(14f, 10.5f); verticalLineTo(16.5f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxDeleteSolid", PathFillType.EvenOdd) {
            // Top lid + handle
            moveTo(9.5f, 2.5f); horizontalLineTo(14.5f)
            curveTo(15.88f, 2.5f, 17f, 3.62f, 17f, 5f)
            horizontalLineTo(20.5f)
            curveTo(21.1f, 5f, 21.5f, 5.45f, 21.5f, 6f)
            curveTo(21.5f, 6.55f, 21.1f, 7f, 20.5f, 7f)
            horizontalLineTo(3.5f)
            curveTo(2.9f, 7f, 2.5f, 6.55f, 2.5f, 6f)
            curveTo(2.5f, 5.45f, 2.9f, 5f, 3.5f, 5f)
            horizontalLineTo(7f)
            curveTo(7f, 3.62f, 8.12f, 2.5f, 9.5f, 2.5f); close()
            // Bin body
            moveTo(5.5f, 8.5f); horizontalLineTo(18.5f)
            lineTo(17.55f, 19.3f)
            curveTo(17.45f, 20.8f, 16.2f, 21.8f, 14.7f, 21.8f)
            horizontalLineTo(9.3f)
            curveTo(7.8f, 21.8f, 6.55f, 20.8f, 6.45f, 19.3f); close()
            // Optical cutout ribs (EvenOdd)
            roundRect(9.2f, 11f, 1.8f, 7.2f, 0.9f)
            roundRect(13f, 11f, 1.8f, 7.2f, 0.9f)
        }
    }

    fun repeatAll(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxRepeatAllLine") {
            // Top loop arrow -> right
            moveTo(17f, 2f); lineTo(21f, 6f); lineTo(17f, 10f)
            moveTo(3f, 11f); verticalLineTo(10f)
            curveTo(3f, 7.79f, 4.79f, 6f, 7f, 6f)
            horizontalLineTo(21f)
            // Bottom loop arrow -> left
            moveTo(7f, 22f); lineTo(3f, 18f); lineTo(7f, 14f)
            moveTo(21f, 13f); verticalLineTo(14f)
            curveTo(21f, 16.21f, 19.21f, 18f, 17f, 18f)
            horizontalLineTo(3f)
        }
        FluxIconStyle.SOLID -> lineIcon("FluxRepeatAllSolid") {
            moveTo(17f, 2f); lineTo(21f, 6f); lineTo(17f, 10f)
            moveTo(3f, 11f); verticalLineTo(10f)
            curveTo(3f, 7.79f, 4.79f, 6f, 7f, 6f)
            horizontalLineTo(21f)
            moveTo(7f, 22f); lineTo(3f, 18f); lineTo(7f, 14f)
            moveTo(21f, 13f); verticalLineTo(14f)
            curveTo(21f, 16.21f, 19.21f, 18f, 17f, 18f)
            horizontalLineTo(3f)
        }
    }

    fun repeatOne(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> lineIcon("FluxRepeatOneLine") {
            // Top loop arrow -> right
            moveTo(17f, 2f); lineTo(21f, 6f); lineTo(17f, 10f)
            moveTo(3f, 11f); verticalLineTo(10f)
            curveTo(3f, 7.79f, 4.79f, 6f, 7f, 6f)
            horizontalLineTo(21f)
            // Bottom loop arrow -> left
            moveTo(7f, 22f); lineTo(3f, 18f); lineTo(7f, 14f)
            moveTo(21f, 13f); verticalLineTo(14f)
            curveTo(21f, 16.21f, 19.21f, 18f, 17f, 18f)
            horizontalLineTo(3f)
            // Centered numeral "1"
            moveTo(11f, 10.6f); lineTo(12.3f, 9.6f); verticalLineTo(14.6f)
        }
    }

    fun shuffle(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> lineIcon("FluxShuffleLine") {
            moveTo(16f, 3f); horizontalLineTo(21f); verticalLineTo(8f)
            moveTo(4f, 20f); lineTo(21f, 3f)
            moveTo(21f, 16f); verticalLineTo(21f); horizontalLineTo(16f)
            moveTo(15f, 15f); lineTo(21f, 21f)
            moveTo(4f, 4f); lineTo(9f, 9f)
        }
    }

    fun queueList(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> lineIcon("FluxQueueListLine") {
            moveTo(4f, 6f); horizontalLineTo(20f)
            moveTo(4f, 12f); horizontalLineTo(13f)
            moveTo(4f, 18f); horizontalLineTo(13f)
            moveTo(17f, 12f); lineTo(21f, 15f); lineTo(17f, 18f); close()
        }
        FluxIconStyle.SOLID -> solidIcon("FluxQueueListSolid") {
            roundRect(3f, 5f, 18f, 2f, 1f)
            roundRect(3f, 11f, 11f, 2f, 1f)
            roundRect(3f, 17f, 11f, 2f, 1f)
            moveTo(16.6f, 11.4f)
            lineTo(21.2f, 14.3f)
            curveTo(21.7f, 14.6f, 21.7f, 15.4f, 21.2f, 15.7f)
            lineTo(16.6f, 18.6f)
            curveTo(16.05f, 18.95f, 15.3f, 18.55f, 15.3f, 17.9f)
            verticalLineTo(12.1f)
            curveTo(15.3f, 11.45f, 16.05f, 11.05f, 16.6f, 11.4f); close()
        }
    }

    fun moreVertical(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> solidIcon("FluxMoreVerticalLine") {
            circle(12f, 5f, 1.6f)
            circle(12f, 12f, 1.6f)
            circle(12f, 19f, 1.6f)
        }
        FluxIconStyle.SOLID -> solidIcon("FluxMoreVerticalSolid") {
            circle(12f, 5f, 2f)
            circle(12f, 12f, 2f)
            circle(12f, 19f, 2f)
        }
    }

    fun rewind10(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> ImageVector.Builder(
            name = "FluxRewind10",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Counter-clockwise arc with top arrow pointing left
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.8f, 9.6f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = false, 11.4f, 5f)
                moveTo(13.8f, 2.5f); lineTo(10.8f, 5f); lineTo(13.8f, 7.5f)
            }
            // Crisp "10" label centered inside the ring
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.7f, 11.4f); lineTo(9.8f, 10.6f); verticalLineTo(15.8f)
                roundRect(12.2f, 10.6f, 3.2f, 5.2f, 1.5f)
            }
        }.build()
    }

    fun forward10(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> ImageVector.Builder(
            name = "FluxForward10",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Clockwise arc with top arrow pointing right
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19.2f, 9.6f)
                arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12.6f, 5f)
                moveTo(10.2f, 2.5f); lineTo(13.2f, 5f); lineTo(10.2f, 7.5f)
            }
            // Crisp "10" label centered inside the ring
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.7f, 11.4f); lineTo(9.8f, 10.6f); verticalLineTo(15.8f)
                roundRect(12.2f, 10.6f, 3.2f, 5.2f, 1.5f)
            }
        }.build()
    }

    fun pipMode(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE -> ImageVector.Builder(
            name = "FluxPipModeLine",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                roundRect(2.5f, 4.5f, 19f, 15f, 2.5f)
            }
            path(fill = SolidColor(Color.White)) {
                roundRect(11.5f, 11.5f, 7.5f, 5.5f, 1.2f)
            }
        }.build()
        FluxIconStyle.SOLID -> solidIcon("FluxPipModeSolid", PathFillType.EvenOdd) {
            roundRect(2f, 4f, 20f, 16f, 2.8f)
            roundRect(11f, 11f, 8f, 6f, 1.2f)
        }
    }

    fun fullScreen(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> lineIcon("FluxFullScreenLine") {
            moveTo(4f, 9f); verticalLineTo(4f); horizontalLineTo(9f)
            moveTo(15f, 4f); horizontalLineTo(20f); verticalLineTo(9f)
            moveTo(20f, 15f); verticalLineTo(20f); horizontalLineTo(15f)
            moveTo(9f, 20f); horizontalLineTo(4f); verticalLineTo(15f)
        }
    }

    fun exitFullScreen(style: FluxIconStyle = FluxIconStyle.LINE): ImageVector = when (style) {
        FluxIconStyle.LINE, FluxIconStyle.SOLID -> lineIcon("FluxExitFullScreenLine") {
            moveTo(9f, 4f); verticalLineTo(9f); horizontalLineTo(4f)
            moveTo(15f, 4f); verticalLineTo(9f); horizontalLineTo(20f)
            moveTo(15f, 20f); verticalLineTo(15f); horizontalLineTo(20f)
            moveTo(9f, 20f); verticalLineTo(15f); horizontalLineTo(4f)
        }
    }

    private fun lineIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block
            )
        }.build()

    private fun solidIcon(
        name: String,
        fillType: PathFillType = PathFillType.NonZero,
        block: PathBuilder.() -> Unit
    ): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = fillType,
                pathBuilder = block
            )
        }.build()

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx + r, cy)
        arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx - r, cy)
        arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, cx + r, cy)
        close()
    }

    private fun PathBuilder.roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
        val rr = r.coerceAtMost(minOf(w, h) / 2f)
        moveTo(x + rr, y)
        lineTo(x + w - rr, y)
        arcTo(rr, rr, 0f, isMoreThanHalf = false, isPositiveArc = true, x + w, y + rr)
        lineTo(x + w, y + h - rr)
        arcTo(rr, rr, 0f, isMoreThanHalf = false, isPositiveArc = true, x + w - rr, y + h)
        lineTo(x + rr, y + h)
        arcTo(rr, rr, 0f, isMoreThanHalf = false, isPositiveArc = true, x, y + h - rr)
        lineTo(x, y + rr)
        arcTo(rr, rr, 0f, isMoreThanHalf = false, isPositiveArc = true, x + rr, y)
        close()
    }
}
