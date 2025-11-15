package model

data class Task(
    var text: String,
    var isDone: Boolean = false,
    var isSelected: Boolean = false
)
