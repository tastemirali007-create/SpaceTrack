package com.example.spacetrack.translation

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class TranslationData(
    val translatedText: String
)

data class TranslationResponse(
    val responseData: TranslationData?,
    val responseStatus: Int
)

interface TranslationApi {

    @GET("get")
    suspend fun translate(

        @Query("q")
        text: String,

        @Query("langpair")
        languages: String = "en|kk"

    ): TranslationResponse
}

object TranslationManager {

    private val api: TranslationApi =
        Retrofit.Builder()
            .baseUrl("https://api.mymemory.translated.net/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(TranslationApi::class.java)

    // Аудармаларды уақытша сақтау
    private val translationCache =
        mutableMapOf<String, String>()

    private val mutex = Mutex()

    // Қазақшаға аудару
    suspend fun translateToKazakh(
        text: String
    ): String {

        if (text.isBlank()) {
            return text
        }

        return mutex.withLock {

            translationCache[text]?.let {
                return@withLock it
            }

            try {

                // API мәтін көлеміне шектеу қояды
                val parts = text.chunked(150)

                val translatedParts =
                    mutableListOf<String>()

                for (part in parts) {

                    val response = api.translate(part)

                    if (response.responseStatus != 200) {
                        return@withLock text
                    }

                    val translated =
                        response.responseData?.translatedText

                    if (translated.isNullOrBlank()) {
                        return@withLock text
                    }

                    translatedParts.add(translated)
                }

                val translatedText =
                    translatedParts.joinToString(" ")

                translationCache[text] = translatedText

                translatedText

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                // Қате болса түпнұсқаны көрсету
                text
            }
        }
    }

    // Таңдалған тіл бойынша мәтінді көрсету
    suspend fun translateText(
        text: String,
        language: String
    ): String {

        return if (language == "kk") {

            translateToKazakh(text)

        } else {

            text
        }
    }
}