package com.aiv.domain.repository

import com.aiv.domain.model.RandomTextItem



interface RandomTextRepository {
    suspend fun generateRandomText(length: Int): Result<RandomTextItem>
}
