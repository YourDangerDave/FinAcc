package com.example.finacc.domain.model

data class User(
    val email: String,
    val id: String = email.hashCode().toString()
)