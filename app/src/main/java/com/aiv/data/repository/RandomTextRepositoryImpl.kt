package com.aiv.data.repository

import android.content.ContentResolver
import android.net.Uri
import android.os.Bundle
import com.aiv.data.model.RandomTextResponse
import com.aiv.domain.model.RandomTextItem
import com.aiv.domain.repository.RandomTextRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RandomTextRepositoryImpl(
    private val contentResolver: ContentResolver,
    private val gson: Gson = Gson()
) : RandomTextRepository {

    companion object {
        private const val AUTHORITY = "com.iav.contestdataprovider"
        private const val MIME_TYPE = "vnd.android.cursor.dir/text"
        private const val DATA_COLUMN_NAME = "data"
        private val CONTENT_URI = Uri.parse("content://$AUTHORITY/text")
    }

    override suspend fun generateRandomText(length: Int): Result<RandomTextItem> = withContext(Dispatchers.IO) {
        try {

            val queryArgs = Bundle().apply {
                putInt(ContentResolver.QUERY_ARG_LIMIT, length)
            }

            val cursor = contentResolver.query(
                CONTENT_URI,
                arrayOf(DATA_COLUMN_NAME),
                queryArgs,
                null
            )

            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val dataColumnIndex = c.getColumnIndexOrThrow(DATA_COLUMN_NAME)
                    val jsonData = c.getString(dataColumnIndex)

                    val response = gson.fromJson(jsonData, RandomTextResponse::class.java)
                    val randomTextData = response.randomText

                    val randomTextItem = RandomTextItem(
                        value = randomTextData.value,
                        length = randomTextData.length,
                        created = randomTextData.created
                    )
                    Result.success(randomTextItem)
                } else {
                    Result.failure(Exception("No data received from provider"))
                }
            } ?: run {
                Result.failure(Exception("Failed to query the provider"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
