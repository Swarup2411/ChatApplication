package com.mountrich.whatsapp_clone.Model

data class User(
    var profileImage: String = "",
    var userName: String = "",
    var password: String = "",
    var email: String = "",
    var userId: String = "",
    var lastMsg: String = "",
    var lastMsgTime: Long = 0,
    val about:String = ""
)
