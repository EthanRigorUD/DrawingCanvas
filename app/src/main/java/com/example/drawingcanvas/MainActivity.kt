package com.example.drawingcanvas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
                            },
                            colorPalette = state.colorPalette,
                            onEditColorPalette = {
                                i, c -> viewModel.onAction(DrawingAction.OnEditColorPalette(i, c)) }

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
            thickness: Float, onSelectThickness: (Float) -> Unit, onSelectClear: ()-> Unit,
            colorPalette: List<Color>, onEditColorPalette: (Int, Color) -> Unit) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }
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
                colorPalette.forEachIndexed { index, color ->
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
                                onLongClick = { editingIndex = index }
                            )
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            editingIndex?.let { index ->
                ColorPickerDialog(
                    initial = colorPalette[index],
                    onDismiss = { editingIndex = null },
                    onConfirm = { newColor ->
                        onEditColorPalette(index, newColor)
                        editingIndex = null
                    }
                )
            }
            Slider(
                value = thickness,
                onValueChange = { onSelectThickness(it) },
                valueRange = 1f..150f,
                steps = 0
            )
            Text(text = "Thickness: $thickness", color = Color.White)
            Button(
                onClick = {onSelectClear()}
            ){
                Text("restart")
            }
        }
    }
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
            },
            colorPalette = state.colorPalette,
            onEditColorPalette = {
                    i, c -> viewModel.onAction(DrawingAction.OnEditColorPalette(i, c)) }


        )
    }
}

@Composable
fun ColorPickerDialog(initial: Color, onDismiss: () -> Unit, onConfirm: (Color) -> Unit) {
    var r by remember { mutableFloatStateOf(initial.red) }
    var g by remember { mutableFloatStateOf(initial.green) }
    var b by remember { mutableFloatStateOf(initial.blue) }
    val color = Color(r, g, b)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(color) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Pick a color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.fillMaxWidth().height(48.dp).background(color, RoundedCornerShape(8.dp)))
                Text("R ${(r * 255).toInt()}"); Slider(value = r, onValueChange = { r = it })
                Text("G ${(g * 255).toInt()}"); Slider(value = g, onValueChange = { g = it })
                Text("B ${(b * 255).toInt()}"); Slider(value = b, onValueChange = { b = it })
            }
        }
    )
}