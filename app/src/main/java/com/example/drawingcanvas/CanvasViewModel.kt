package com.example.drawingcanvas

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DrawingState(
    val selectedColor: Color = Color.Black,
    val currentPath: PathData? = null,
    val paths: List<PathData> =emptyList(),
    val selectedThickness: Float = 10f,
    val colorPalette: List<Color> = listOf(
        Color.Red,
        Color.Blue,
        Color.Green,
        Color.Yellow,
    )
)

data class PathData(
    val id: String,
    val color: Color,
    val path: List<Offset>, //offset as in coordinate from top left
    val thickness: Float
)

//sealed interface are the user actions
sealed interface DrawingAction {
    data object OnNewPathStart: DrawingAction
    data class OnDraw(val offset: Offset): DrawingAction
    data object OnPathEnd: DrawingAction
    data class OnSelectColor(val color: Color): DrawingAction
    data object OnClearCanvasClick: DrawingAction
    data class OnSelectThickness(val thickness: Float): DrawingAction
    data class OnEditColorPalette(val index: Int, val color: Color) : DrawingAction
}

class CanvasViewModel: ViewModel() {
    private  val _state = MutableStateFlow(DrawingState())
    val state = _state.asStateFlow()

    fun onAction(action: DrawingAction) {
        when(action) {
            DrawingAction.OnClearCanvasClick -> onClearCanvasClick()
            is DrawingAction.OnDraw -> onDraw(action.offset)
            DrawingAction.OnNewPathStart -> onNewPathStart()
            DrawingAction.OnPathEnd -> onPathEnd()
            is DrawingAction.OnSelectColor -> onSelectColor(action.color)
            is DrawingAction.OnSelectThickness -> onSelectThickness(action.thickness)
            is DrawingAction.OnEditColorPalette -> onEditColorPalette(action.index, action.color)
        }
    }

    private fun onEditColorPalette(index: Int, color: Color) {
        _state.update {
            val old = it.colorPalette[index]
            it.copy(
                colorPalette = it.colorPalette.toMutableList().apply { set(index, color) },
                selectedColor = if (it.selectedColor == old) color else it.selectedColor
            )
        }
    }


    private fun onSelectColor(color: Color) {
        _state.update { it.copy(
            //it is the passed current state of DrawingState
            //uses copy because the DrawingState cannot change. Makes new one with changes
            selectedColor = color
        ) }
    }

    private fun onSelectThickness(thickness: Float) {
        _state.update { it.copy(
            //it is the passed current state of DrawingState
            //uses copy because the DrawingState cannot change. Makes new one with changes
            selectedThickness = thickness
        ) }
    }

    private fun onPathEnd() {
        val currentPathData = state.value.currentPath ?: return //if finger-up even happens without a matching finger down
        _state.update { it.copy(
            currentPath = null,
            paths = it.paths + currentPathData
        ) }
    }

    private fun onNewPathStart() {
        _state.update {
            it.copy(
                currentPath = PathData(
                    id = System.currentTimeMillis().toString(),
                    color = it.selectedColor,
                    path = emptyList(),
                    thickness = it.selectedThickness
                )
            )
        }
    }

    private fun onDraw(offset: Offset) {
        val currentPathData = state.value.currentPath ?: return
        _state.update { it.copy(
            currentPath = currentPathData.copy(
                path = currentPathData.path + offset
            )
        ) }
    }
    private fun onClearCanvasClick() {
        _state.update { it.copy(
            currentPath = null,
            paths = emptyList()
        ) }
    }
}