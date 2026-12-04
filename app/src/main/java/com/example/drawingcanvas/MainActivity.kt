package com.example.drawingcanvas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.drawingcanvas.ui.theme.DrawingCanvasTheme
import androidx.lifecycle.viewmodel.compose.viewModel


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrawingCanvasTheme {
                Scaffold( modifier = Modifier) { innerPadding ->
                    val viewModel = viewModel<CanvasViewModel>() //use view model instead of remember when state needs to live a bit longer
                    val state by viewModel.state.collectAsStateWithLifecycle()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ){
                        DrawingCanvas(
                            paths = state.paths,
                            currentPath = state.currentPath,
                            onAction = viewModel::onAction,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        ToolBar(
                            name = "Android",
                            modifier = Modifier
                                .padding(innerPadding),
                            selectedColor = state.selectedColor,
                            onSelectColor = {
                                viewModel.onAction(DrawingAction.OnSelectColor(it))
                            },
                            thickness = state.selectedThickness,
                            onSelectThickness = {
                                viewModel.onAction(DrawingAction.OnSelectThickness(it))
                            },
                            onSelectClear = {
                                viewModel.onAction(DrawingAction.OnClearCanvasClick)
                            }

                        )
                    }
                }
            }
        }
    }
}


@Composable
fun ToolBar(name: String, modifier: Modifier = Modifier,
             selectedColor: Color, onSelectColor: (Color) -> Unit,
            thickness: Float, onSelectThickness: (Float) -> Unit, onSelectClear: ()-> Unit) {
    Box(
        modifier = modifier
            .background(Color(0xFF4A4D54))
            .fillMaxWidth()
            .padding(10.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row() //color bar
            {
                Spacer(modifier = Modifier.weight(1f))
                colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(color, CircleShape)
                            .border(
                                width = 2.dp,
                                color = if(selectedColor == color) {
                                    Color.Black
                                } else {
                                    Color.Transparent
                                }
                            )
                            .combinedClickable(
                                onClick = { onSelectColor(color) },
                                onLongClick = { // TODO: selectable color

                                }
                            )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Slider(
                value = thickness,
                onValueChange = { onSelectThickness(it) },
                valueRange = 1f..150f,
                steps = 0
            )
            Text("Thickness: $thickness")
            Button(
                onClick = {onSelectClear}
            ){
                Text("restart")
            }
        }
    }
}

@Composable
fun ColorOptions(){

}


@Preview
@Composable
fun ToolBarPreview() {
    DrawingCanvasTheme {
        val viewModel = viewModel<CanvasViewModel>()
        val state by viewModel.state.collectAsStateWithLifecycle()
        ToolBar(name = "Android",
            modifier = Modifier,
            selectedColor = state.selectedColor,
            onSelectColor = {
                viewModel.onAction(DrawingAction.OnSelectColor(it))
            },
            thickness = state.selectedThickness,
            onSelectThickness = {
                viewModel.onAction(DrawingAction.OnSelectThickness(it))
            },
            onSelectClear = {
                viewModel.onAction(DrawingAction.OnClearCanvasClick)
            }

        )
    }
}