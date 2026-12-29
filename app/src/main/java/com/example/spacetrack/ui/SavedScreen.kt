package com.example.spacetrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spacetrack.translation.AppTranslations

@Composable
fun SavedScreen(
    viewModel: NewsViewModel,
    onArticleClick: (Int) -> Unit
) {

    // Room базасынан сақталған мақалаларды алу
    val savedArticles by viewModel.savedArticles
        .collectAsStateWithLifecycle()

    val errorMessage by viewModel.errorMessage
        .collectAsStateWithLifecycle()

    // Таңдалған тіл
    val selectedLanguage by viewModel.selectedLanguage
        .collectAsStateWithLifecycle()

    // Интерфейс аудармасы
    val strings = AppTranslations.get(selectedLanguage)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080E1C))
            .padding(horizontal = 16.dp)
    ) {

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // Экранның тақырыпшасы
        Text(
            text = strings.savedArticles,
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = strings.savedSubtitle,
            color = Color(0xFF91A7FF),
            fontSize = 14.sp
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // Сақталған мақалалар саны
        Text(
            text = "${savedArticles.size} ${strings.savedCount}",
            color = Color(0xFF9CA3AF),
            fontSize = 14.sp
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Қате туралы хабарлама
        errorMessage?.let { message ->

            Text(
                text = AppTranslations.translateError(
                    message,
                    selectedLanguage
                ),

                color = Color(0xFFFFA7A7),
                fontSize = 14.sp
            )

            TextButton(
                onClick = {
                    viewModel.clearError()
                }
            ) {

                Text(
                    text = strings.dismiss,
                    color = Color(0xFF91A7FF)
                )
            }
        }

        // Сақталған мақалалар болмаса
        if (savedArticles.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                contentAlignment = Alignment.Center
            ) {

                Column(
                    modifier = Modifier.padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Icon(
                        imageVector = Icons.Filled.Bookmark,

                        contentDescription = null,

                        tint = Color(0xFF6989FF),

                        modifier = Modifier.size(76.dp)
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    Text(
                        text = strings.noSavedArticles,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = strings.noSavedDescription,

                        color = Color(0xFF9CA3AF),

                        fontSize = 14.sp,

                        lineHeight = 22.sp,

                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {

            // Сақталған мақалалардың тізімі
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp),

                contentPadding = PaddingValues(
                    bottom = 20.dp
                )
            ) {

                items(
                    items = savedArticles,
                    key = { article -> article.id }
                ) { article ->

                    NewsCard(

                        article = article,

                        // Таңдалған тіл
                        language = selectedLanguage,

                        onClick = {
                            onArticleClick(article.id)
                        },

                        onSaveClick = {
                            viewModel.toggleSaved(article)
                        }
                    )
                }
            }
        }
    }
}