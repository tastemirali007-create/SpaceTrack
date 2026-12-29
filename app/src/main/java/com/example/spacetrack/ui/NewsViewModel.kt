package com.example.spacetrack.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.spacetrack.data.Article
import com.example.spacetrack.data.SpaceDatabase
import com.example.spacetrack.data.SpaceRepository
import com.example.spacetrack.translation.LanguageManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NewsViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val database =
        SpaceDatabase.getDatabase(application)

    private val repository =
        SpaceRepository(database.articleDao())

    // Тілді басқару
    private val languageManager =
        LanguageManager(application)

    // Таңдалған тіл
    val selectedLanguage: StateFlow<String> =
        languageManager.selectedLanguage.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = LanguageManager.ENGLISH
        )

    // Тілді өзгерту
    fun changeLanguage(language: String) {

        viewModelScope.launch {

            try {

                languageManager.setLanguage(language)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _errorMessage.value =
                    "Unable to change language"
            }
        }
    }

    // Барлық жаңалықтар
    val articles: StateFlow<List<Article>> =
        repository.allArticles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Сақталған жаңалықтар
    val savedArticles: StateFlow<List<Article>> =
        repository.savedArticles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Жүктелу күйі
    private val _isLoading = MutableStateFlow(false)

    val isLoading: StateFlow<Boolean> =
        _isLoading.asStateFlow()

    // Қате хабарламасы
    private val _errorMessage =
        MutableStateFlow<String?>(null)

    val errorMessage: StateFlow<String?> =
        _errorMessage.asStateFlow()

    init {
        refreshNews()
    }

    // Жаңалықтарды жаңарту
    fun refreshNews() {

        if (_isLoading.value) return

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {

            try {

                val result = repository.refreshArticles()

                result.onFailure { error ->

                    _errorMessage.value =
                        error.message ?: "Unable to load news"
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _errorMessage.value =
                    e.message ?: "Unexpected error"

            } finally {

                _isLoading.value = false
            }
        }
    }

    // Мақаланы сақтау немесе алып тастау
    fun toggleSaved(article: Article) {

        viewModelScope.launch {

            try {

                repository.toggleSaved(article)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                _errorMessage.value =
                    "Unable to save article"
            }
        }
    }

    // Қате хабарламасын тазалау
    fun clearError() {

        _errorMessage.value = null
    }
}