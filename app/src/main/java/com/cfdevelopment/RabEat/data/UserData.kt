package com.cfdevelopment.RabEat.data

data class UserData(
    val userId: String,
    val userName: String?,
    val email: String?, // <--- ¡ESTA ES LA CLAVE DE LA VINCULACIÓN!
    val profilePictureUrl: String?
)