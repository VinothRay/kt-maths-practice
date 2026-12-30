package mathspractice.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun BigButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 64.dp),
        shape = RoundedCornerShape(20.dp),
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

/** Digits, delete, and an optional OK key. */
@Composable
internal fun NumberPad(
    onDigit: (Int) -> Unit,
    onDelete: () -> Unit,
    onOk: (() -> Unit)?,
    okEnabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier.widthIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (row in listOf(listOf(1, 2, 3), listOf(4, 5, 6), listOf(7, 8, 9))) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                for (digit in row) DigitKey(digit, onDigit, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Key(
                "⌫", onDelete, Modifier.weight(1f).testTag("key-delete").semantics { contentDescription = "Delete" },
                container = Line,
            )
            DigitKey(0, onDigit, Modifier.weight(1f))
            if (onOk != null) {
                Key(
                    "OK", onOk, Modifier.weight(1f).testTag("key-ok"),
                    container = Leaf, content = Color.White, enabled = okEnabled,
                )
            } else {
                Surface(Modifier.weight(1f), color = Color.Transparent) {}
            }
        }
    }
}

@Composable
private fun DigitKey(digit: Int, onDigit: (Int) -> Unit, modifier: Modifier) =
    Key("$digit", { onDigit(digit) }, modifier.testTag("key-$digit"))

@Composable
private fun Key(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    container: Color = Color.White,
    content: Color = Ink,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp),
    ) {
        Text(label, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun Star(filled: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val centre = size.minDimension / 2
        val path = Path()
        for (point in 0 until 10) {
            val radius = if (point % 2 == 0) centre else centre * 0.45f
            val angle = PI / 5 * point - PI / 2
            val x = size.width / 2 + radius * cos(angle).toFloat()
            val y = size.height / 2 + radius * sin(angle).toFloat()
            if (point == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, if (filled) Sun else Line)
    }
}

internal fun daysText(days: Int) = if (days == 1) "1 day" else "$days days"

internal val centred = Alignment.CenterHorizontally
