package vn.iostar.bt10

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val userId: Int // Để biết task này của user nào
)