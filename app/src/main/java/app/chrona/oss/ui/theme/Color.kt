package app.chrona.oss.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Apple iOS 26 Liquid Glass & Human Interface Guidelines color tokens.
 */
object ChronaColors {
    // Light Mode — Porcelain Grouped Canvas & Crystal Glass
    val LightCanvas = Color(0xFFF2F2F7)
    val LightSurface = Color(0xB8FFFFFF)        // Translucent crystal fill
    val LightSurfaceSolid = Color(0xFFFFFFFF)
    val LightTonal = Color(0x18767680)          // iOS Tertiary System Fill
    val LightTonalStrong = Color(0x28767680)
    val LightGlass = Color(0xA6FFFFFF)
    val LightGlassBorderTop = Color(0xE6FFFFFF)
    val LightGlassBorderBottom = Color(0x1F3C3C43)
    val LightHairline = Color(0x1F3C3C43)       // iOS Separator
    val LightTextPrimary = Color(0xFF0A0A0D)
    val LightTextSecondary = Color(0xFF636369)
    val LightTextTertiary = Color(0xFF8E8E93)

    // Dark Mode — Obsidian Glass & Specular Refraction
    val DarkCanvas = Color(0xFF07070A)
    val AmoledCanvas = Color(0xFF000000)
    val DarkSurface = Color(0x9C1C1C22)         // Smoked Liquid Glass
    val DarkSurfaceSolid = Color(0xFF16161B)
    val DarkTonal = Color(0x2B787880)           // iOS Dark Fill
    val DarkTonalStrong = Color(0x45787880)
    val DarkGlass = Color(0x94191920)
    val DarkGlassBorderTop = Color(0x47FFFFFF)
    val DarkGlassBorderBottom = Color(0x12FFFFFF)
    val DarkHairline = Color(0x21EBEBF5)        // iOS Dark Separator
    val DarkTextPrimary = Color(0xFFFFFFFF)
    val DarkTextSecondary = Color(0xFFA2A2AA)
    val DarkTextTertiary = Color(0xFF6E6E76)

    // Apple System Semantic Palette
    val BlueLight = Color(0xFF007AFF)
    val BlueDark = Color(0xFF0A84FF)
    val BlueContainerLight = Color(0x1F007AFF)
    val BlueContainerDark = Color(0x2E0A84FF)

    val OrangeLight = Color(0xFFFF8800)         // Iconic Apple Calculator accent
    val OrangeDark = Color(0xFFFF9F0A)
    val OrangeContainerLight = Color(0x24FF8800)
    val OrangeContainerDark = Color(0x33FF9F0A)

    val GreenLight = Color(0xFF28CD41)
    val GreenDark = Color(0xFF30D158)
    val GreenContainerLight = Color(0x2028CD41)
    val GreenContainerDark = Color(0x2930D158)

    val AmberLight = Color(0xFFE08B00)
    val AmberDark = Color(0xFFFFD60A)
    val AmberContainerLight = Color(0x24E08B00)
    val AmberContainerDark = Color(0x29FFD60A)

    val PinkLight = Color(0xFFFF2D55)
    val PinkDark = Color(0xFFFF375F)
    val PinkContainerLight = Color(0x1FFF2D55)
    val PinkContainerDark = Color(0x29FF375F)

    val IndigoLight = Color(0xFF5856D6)
    val IndigoDark = Color(0xFF5E5CE6)
    val IndigoContainerLight = Color(0x1F5856D6)
    val IndigoContainerDark = Color(0x2B5E5CE6)

    // Luminous tinted summary glass
    val BannerLight = Color(0x24007AFF)
    val BannerDark = Color(0x330A84FF)
    val BannerBorderLight = Color(0x4A007AFF)
    val BannerBorderDark = Color(0x524DA3FF)
}
