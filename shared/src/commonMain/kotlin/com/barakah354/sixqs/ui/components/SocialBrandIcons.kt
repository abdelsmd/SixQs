package com.barakah354.sixqs.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * FontAwesome-style brand icons for social and reference links on WHO person cards.
 */
object SocialBrandIcons {

    fun forPlatform(platform: String): ImageVector = when (platform.lowercase().trim()) {
        "wikipedia" -> Wikipedia
        "x", "twitter" -> XTwitter
        "instagram" -> Instagram
        "facebook" -> Facebook
        "youtube" -> YouTube
        "tiktok" -> TikTok
        "linkedin" -> LinkedIn
        else -> Globe
    }

    val XTwitter: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeX",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 512f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(389.2f, 48f)
            horizontalLineToRelative(70.6f)
            lineTo(305.6f, 224.2f)
            lineTo(487f, 464f)
            horizontalLineTo(345f)
            lineTo(233.7f, 318.6f)
            lineTo(106.5f, 464f)
            horizontalLineTo(35.8f)
            lineTo(200.7f, 275.5f)
            lineTo(26.8f, 48f)
            horizontalLineTo(172.4f)
            lineTo(272.9f, 180.9f)
            close()
            moveTo(364.4f, 421.8f)
            horizontalLineToRelative(39.1f)
            lineTo(151.1f, 88f)
            horizontalLineToRelative(-42f)
            close()
        }.build()
    }

    val Instagram: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeInstagram",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 448f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(224.1f, 141f)
            curveToRelative(-63.6f, 0f, -114.9f, 51.3f, -114.9f, 114.9f)
            reflectiveCurveToRelative(51.3f, 114.9f, 114.9f, 114.9f)
            reflectiveCurveTo(339f, 319.5f, 339f, 255.9f)
            reflectiveCurveTo(287.7f, 141f, 224.1f, 141f)
            close()
            moveTo(224.1f, 330.6f)
            curveToRelative(-41.1f, 0f, -74.7f, -33.5f, -74.7f, -74.7f)
            reflectiveCurveToRelative(33.5f, -74.7f, 74.7f, -74.7f)
            reflectiveCurveToRelative(74.7f, 33.5f, 74.7f, 74.7f)
            reflectiveCurveToRelative(-33.6f, 74.7f, -74.7f, 74.7f)
            close()
            moveTo(370.5f, 136.3f)
            curveToRelative(0f, 14.9f, -12f, 26.8f, -26.8f, 26.8f)
            curveToRelative(-14.9f, 0f, -26.8f, -12f, -26.8f, -26.8f)
            reflectiveCurveToRelative(12f, -26.8f, 26.8f, -26.8f)
            reflectiveCurveToRelative(26.8f, 12f, 26.8f, 26.8f)
            close()
            moveTo(446.6f, 163.5f)
            curveToRelative(-1.7f, -35.9f, -9.9f, -67.7f, -36.2f, -93.9f)
            curveToRelative(-26.2f, -26.2f, -58f, -34.4f, -93.9f, -36.2f)
            curveToRelative(-37f, -2.1f, -147.9f, -2.1f, -184.9f, 0f)
            curveToRelative(-35.8f, 1.7f, -67.6f, 9.9f, -93.9f, 36.1f)
            reflectiveCurveTo(3.3f, 127.5f, 1.5f, 163.4f)
            curveToRelative(-2.1f, 37f, -2.1f, 147.9f, 0f, 184.9f)
            curveToRelative(1.7f, 35.9f, 9.9f, 67.7f, 36.2f, 93.9f)
            reflectiveCurveToRelative(58f, 34.4f, 93.9f, 36.2f)
            curveToRelative(37f, 2.1f, 147.9f, 2.1f, 184.9f, 0f)
            curveToRelative(35.9f, -1.7f, 67.7f, -9.9f, 93.9f, -36.2f)
            curveToRelative(26.2f, -26.2f, 34.4f, -58f, 36.2f, -93.9f)
            curveToRelative(2.1f, -37f, 2.1f, -147.8f, 0f, -184.8f)
            close()
            moveTo(398.8f, 388f)
            curveToRelative(-7.8f, 19.6f, -22.9f, 34.7f, -42.6f, 42.6f)
            curveToRelative(-29.5f, 11.7f, -99.5f, 9f, -132.1f, 9f)
            reflectiveCurveToRelative(-102.7f, 2.6f, -132.1f, -9f)
            curveToRelative(-19.6f, -7.8f, -34.7f, -22.9f, -42.6f, -42.6f)
            curveToRelative(-11.7f, -29.5f, -9f, -99.5f, -9f, -132.1f)
            reflectiveCurveToRelative(-2.6f, -102.7f, 9f, -132.1f)
            curveToRelative(7.8f, -19.6f, 22.9f, -34.7f, 42.6f, -42.6f)
            curveToRelative(29.5f, -11.7f, 99.5f, -9f, 132.1f, -9f)
            reflectiveCurveToRelative(102.7f, -2.6f, 132.1f, 9f)
            curveToRelative(19.6f, 7.8f, 34.7f, 22.9f, 42.6f, 42.6f)
            curveToRelative(11.7f, 29.5f, 9f, 99.5f, 9f, 132.1f)
            reflectiveCurveToRelative(2.7f, 102.7f, -9f, 132.1f)
            close()
        }.build()
    }

    val Facebook: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeFacebook",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 512f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(512f, 256f)
            curveTo(512f, 114.6f, 397.4f, 0f, 256f, 0f)
            reflectiveCurveTo(0f, 114.6f, 0f, 256f)
            curveTo(0f, 376f, 82.7f, 476.8f, 194.2f, 504.5f)
            verticalLineTo(334.2f)
            horizontalLineTo(141.4f)
            verticalLineTo(256f)
            horizontalLineToRelative(52.8f)
            verticalLineTo(222.3f)
            curveToRelative(0f, -87.1f, 39.4f, -127.5f, 125f, -127.5f)
            curveToRelative(16.2f, 0f, 44.2f, 3.2f, 55.7f, 6.4f)
            verticalLineTo(172f)
            curveToRelative(-6f, -0.6f, -16.5f, -1f, -29.6f, -1f)
            curveToRelative(-42f, 0f, -58.2f, 15.9f, -58.2f, 57.2f)
            verticalLineTo(256f)
            horizontalLineToRelative(83.6f)
            lineToRelative(-14.4f, 78.2f)
            horizontalLineTo(287f)
            verticalLineTo(510.1f)
            curveTo(413.8f, 494.8f, 512f, 386.9f, 512f, 256f)
            close()
        }.build()
    }

    val YouTube: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeYouTube",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 576f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(549.7f, 124.1f)
            curveToRelative(-6.3f, -23.7f, -24.8f, -42.3f, -48.3f, -48.6f)
            curveTo(458.8f, 64f, 288f, 64f, 288f, 64f)
            reflectiveCurveTo(117.2f, 64f, 74.6f, 75.5f)
            curveToRelative(-23.5f, 6.3f, -42f, 24.9f, -48.3f, 48.6f)
            curveToRelative(-11.4f, 42.9f, -11.4f, 132.3f, -11.4f, 132.3f)
            reflectiveCurveToRelative(0f, 89.4f, 11.4f, 132.3f)
            curveToRelative(6.3f, 23.7f, 24.8f, 41.5f, 48.3f, 47.8f)
            curveTo(117.2f, 448f, 288f, 448f, 288f, 448f)
            reflectiveCurveToRelative(170.8f, 0f, 213.4f, -11.5f)
            curveToRelative(23.5f, -6.3f, 42f, -24.2f, 48.3f, -47.8f)
            curveToRelative(11.4f, -42.9f, 11.4f, -132.3f, 11.4f, -132.3f)
            reflectiveCurveToRelative(0f, -89.4f, -11.4f, -132.3f)
            close()
            moveTo(232.1f, 337.6f)
            verticalLineTo(175.2f)
            lineToRelative(142.7f, 81.2f)
            close()
        }.build()
    }

    val TikTok: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeTikTok",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 448f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(448f, 209.9f)
            arcToRelative(210.1f, 210.1f, 0f,
                isMoreThanHalf = false,
                isPositiveArc = true,
                dx1 = -122.8f,
                dy1 = -39.3f
            )
            verticalLineTo(349.4f)
            arcTo(162.6f, 162.6f, 0f,
                isMoreThanHalf = true,
                isPositiveArc = true,
                x1 = 185f,
                y1 = 188.3f
            )
            verticalLineTo(278.2f)
            arcToRelative(74.6f, 74.6f, 0f,
                isMoreThanHalf = true,
                isPositiveArc = false,
                dx1 = 52.2f,
                dy1 = 71.2f
            )
            verticalLineTo(0f)
            horizontalLineToRelative(88f)
            arcToRelative(121.2f, 121.2f, 0f,
                isMoreThanHalf = false,
                isPositiveArc = false,
                dx1 = 1.9f,
                dy1 = 22.2f
            )
            horizontalLineToRelative(0f)
            arcTo(122.2f, 122.2f, 0f,
                isMoreThanHalf = false,
                isPositiveArc = false,
                x1 = 381f,
                y1 = 102.4f
            )
            arcToRelative(121.4f, 121.4f, 0f,
                isMoreThanHalf = false,
                isPositiveArc = false,
                dx1 = 67f,
                dy1 = 20.1f
            )
            close()
        }.build()
    }

    val LinkedIn: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeLinkedIn",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 448f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(416f, 32f)
            horizontalLineTo(31.9f)
            curveTo(14.3f, 32f, 0f, 46.5f, 0f, 64.3f)
            verticalLineTo(447.7f)
            curveTo(0f, 465.5f, 14.3f, 480f, 31.9f, 480f)
            horizontalLineTo(416f)
            curveToRelative(17.6f, 0f, 32f, -14.5f, 32f, -32.3f)
            verticalLineTo(64.3f)
            curveTo(448f, 46.5f, 433.6f, 32f, 416f, 32f)
            close()
            moveTo(135.4f, 416f)
            horizontalLineTo(66.4f)
            verticalLineTo(202.2f)
            horizontalLineToRelative(69f)
            verticalLineTo(416f)
            close()
            moveTo(100.9f, 172.8f)
            curveToRelative(-22.1f, 0f, -40f, -17.9f, -40f, -40f)
            reflectiveCurveToRelative(17.9f, -40f, 40f, -40f)
            reflectiveCurveToRelative(40f, 17.9f, 40f, 40f)
            reflectiveCurveToRelative(-17.9f, 40f, -40f, 40f)
            close()
            moveTo(384f, 416f)
            horizontalLineToRelative(-68.9f)
            verticalLineTo(302.4f)
            curveToRelative(0f, -27.1f, -0.5f, -61.9f, -37.7f, -61.9f)
            curveToRelative(-37.8f, 0f, -43.5f, 29.5f, -43.5f, 60f)
            verticalLineTo(416f)
            horizontalLineTo(165f)
            verticalLineTo(202.2f)
            horizontalLineToRelative(66.1f)
            verticalLineToRelative(29.2f)
            horizontalLineToRelative(0.9f)
            curveToRelative(9.2f, -17.4f, 31.7f, -35.8f, 65.2f, -35.8f)
            curveToRelative(69.8f, 0f, 86.8f, 45.9f, 86.8f, 105.7f)
            verticalLineTo(416f)
            close()
        }.build()
    }

    val Wikipedia: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeWikipedia",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 640f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(640f, 51.2f)
            lineToRelative(-0.3f, 12.2f)
            curveToRelative(-28.1f, 0.8f, -45f, 15.8f, -55.8f, 40.3f)
            lineTo(432.8f, 448f)
            horizontalLineToRelative(-25.6f)
            lineTo(318.4f, 248.3f)
            lineTo(222.5f, 448f)
            horizontalLineToRelative(-25.6f)
            lineTo(57.2f, 103.5f)
            curveTo(46.4f, 79f, 29.5f, 64f, 0f, 63.4f)
            verticalLineTo(51.2f)
            horizontalLineToRelative(152.9f)
            verticalLineToRelative(12.2f)
            curveToRelative(-24.2f, 1.4f, -36.3f, 12.2f, -26.5f, 35.1f)
            lineToRelative(91.7f, 223.9f)
            lineToRelative(72.5f, -155.1f)
            lineToRelative(-31.7f, -68.9f)
            curveToRelative(-9.7f, -21.2f, -24.1f, -33.7f, -48.6f, -35f)
            verticalLineTo(51.2f)
            horizontalLineToRelative(137.4f)
            verticalLineToRelative(12.2f)
            curveToRelative(-21.3f, 1.3f, -30.5f, 12.4f, -21f, 34.4f)
            lineToRelative(18.7f, 41.2f)
            lineToRelative(34.7f, -72.8f)
            curveToRelative(-10.1f, -2.1f, -20.5f, -2.9f, -30.1f, -2.8f)
            verticalLineTo(51.2f)
            horizontalLineToRelative(117.1f)
            verticalLineToRelative(12.2f)
            curveToRelative(-21.3f, 1.4f, -34.2f, 11.7f, -45.5f, 34.3f)
            lineTo(351.8f, 166f)
            lineToRelative(75.9f, 162.8f)
            lineToRelative(96.6f, -225.7f)
            curveToRelative(9.8f, -22.5f, -2.3f, -38.3f, -27.2f, -39.7f)
            verticalLineTo(51.2f)
            close()
        }.build()
    }

    val Globe: ImageVector by lazy {
        ImageVector.Builder(
            name = "FontAwesomeGlobe",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 512f,
            viewportHeight = 512f,
        ).path(fill = SolidColor(Color.Black)) {
            moveTo(352f, 256f)
            curveToRelative(0f, 22.2f, -1.2f, 43.6f, -3.3f, 64f)
            horizontalLineTo(163.3f)
            curveToRelative(-2.2f, -20.4f, -3.3f, -41.8f, -3.3f, -64f)
            reflectiveCurveToRelative(1.2f, -43.6f, 3.3f, -64f)
            horizontalLineTo(348.7f)
            curveToRelative(2.2f, 20.4f, 3.3f, 41.8f, 3.3f, 64f)
            close()
            moveTo(508.8f, 297.2f)
            curveTo(510.9f, 283.8f, 512f, 270f, 512f, 256f)
            reflectiveCurveToRelative(-1.1f, -27.8f, -3.2f, -41.2f)
            curveToRelative(-1.5f, -9.6f, -3.5f, -19.1f, -6f, -28.4f)
            horizontalLineTo(380.4f)
            curveToRelative(2.2f, 22.4f, 3.6f, 45.7f, 3.6f, 69.6f)
            reflectiveCurveToRelative(-1.3f, 47.2f, -3.6f, 69.6f)
            horizontalLineTo(502.8f)
            curveToRelative(2.5f, -9.3f, 4.5f, -18.8f, 6f, -28.4f)
            close()
        }.build()
    }
}
