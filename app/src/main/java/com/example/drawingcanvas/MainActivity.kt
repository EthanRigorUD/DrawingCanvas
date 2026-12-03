package com.example.drawingcanvas

import android.os.Bundle
import android.service.autofill.OnClickAction
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toColorLong
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.drawingcanvas.ui.theme.DrawingCanvasTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrawingCanvasTheme {
                var selectedColor by remember { mutableStateOf(Color.Red) }
                Scaffold( modifier = Modifier) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier
                            .padding(innerPadding),
                        selectedColor = selectedColor,
                        onSelect = { selectedColor = it}
                    )
                }
            }
        }
    }
}

//colors
val colors = listOf(
    Color(0xFFE53935),
    Color(0xFF43A047),
    Color(0xFF1E88E5),
    Color(0xFFFDD835),
)

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier,
             selectedColor: Color, onSelect: (Color) -> Unit) {
    Box(
        modifier = Modifier
            .background(Color(0xFF4A4D54))
            .fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Text(
            text = "Select color $name!",
            modifier = modifier.align(Alignment.Center),
            color = selectedColor
        )
        Row() //color bar
        {
            Spacer(modifier = Modifier.weight(1f))
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(color, CircleShape)
                        .combinedClickable(
                            onClick = { onSelect(color) },
                            onLongClick = {

                            }
                        )
                )
                Spacer(modifier = Modifier.weight(1f))
            }
            Box( // TODO: selectable color
                modifier = Modifier
                    .size(24.dp)
                    .background(Color.White, CircleShape)
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ColorOptions(){

}


@Preview
@Composable
fun GreetingPreview() {
    DrawingCanvasTheme {
        var selectedColor by remember { mutableStateOf(Color(0xFFE53935)) }
        Greeting(name = "Android",
            modifier = Modifier,
            selectedColor = selectedColor,
            onSelect = {selectedColor = it})
    }
}