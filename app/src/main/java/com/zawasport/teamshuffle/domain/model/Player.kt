package com.zawasport.teamshuffle.domain.model

import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val skillLevel: Int = 3,
    val createdAt: Long = System.currentTimeMillis(),
)
