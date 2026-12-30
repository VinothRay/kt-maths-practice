package mathspractice.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

internal val Paper = Color(0xFFFFF9EE)
internal val Ink = Color(0xFF1C2B33)
internal val InkSoft = Color(0xFF55646B)
internal val Leaf = Color(0xFF0B6E69)
internal val LeafPale = Color(0xFFDDEFEA)
internal val Sun = Color(0xFFFFC247)
internal val SunPale = Color(0xFFFFEBC0)
internal val Right = Color(0xFF1E7446)
internal val RightPale = Color(0xFFDDF1E2)
internal val Wrong = Color(0xFFB2412A)
internal val WrongPale = Color(0xFFFFE6DC)
internal val Line = Color(0xFFE5DCCB)

private val colours = lightColorScheme(
    primary = Leaf,
    onPrimary = Color.White,
    primaryContainer = LeafPale,
    onPrimaryContainer = Ink,
    secondary = Leaf,
    onSecondary = Color.White,
    secondaryContainer = SunPale,
    onSecondaryContainer = Ink,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    onSurfaceVariant = InkSoft,
    surfaceVariant = LeafPale,
    outline = InkSoft,
    outlineVariant = Line,
    error = Wrong,
)

@Composable
fun MathsTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = colours,
    shapes = Shapes(small = RoundedCornerShape(12.dp), medium = RoundedCornerShape(18.dp)),
    content = content,
)
