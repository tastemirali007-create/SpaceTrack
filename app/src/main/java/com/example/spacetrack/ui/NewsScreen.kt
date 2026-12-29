package com.example.spacetrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun NewsScreen(
    viewModel: NewsViewModel,
    onArticleClick: (Int) -> Unit
) {

    // Жаңалықтар тізімі
    val articles by viewModel.articles
        .collectAsStateWithLifecycle()

    // Жүктелу күйі
    val isLoading by viewModel.isLoading
        .collectAsStateWithLifecycle()

    // Қате хабарламасы
    val errorMessage by viewModel.errorMessage
        .collectAsStateWithLifecycle()

    // Таңдалған тіл
    val selectedLanguage by viewModel.selectedLanguage
        .collectAsStateWithLifecycle()

    // Интерфейс аудармасы
    val strings = AppTranslations.get(selectedLanguage)

    // Тіл таңдау мәзірінің күйі
    var languageMenuExpanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080E1C))
            .padding(horizontal = 16.dp)
    ) {

        // Қосымшаның тақырыпшасы
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),

            horizontalArrangement =
                Arrangement.SpaceBetween,

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = "SPACETRACK",
                    color = Color.White,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                Text(
                    text = strings.subtitle,
                    color = Color(0xFF91A7FF),
                    fontSize = 13.sp
                )
            }

            // Тіл таңдау батырмасы
            Box {

                OutlinedButton(
                    onClick = {
                        languageMenuExpanded = true
                    },

                    contentPadding = PaddingValues(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    ),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults
                        .outlinedButtonColors(
                            contentColor = Color(0xFF91A7FF)
                        )
                ) {

                    Text(
                        text = if (selectedLanguage == "kk")
                            "KZ ▼"
                        else
                            "EN ▼",

                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Тіл таңдау мәзірі
                DropdownMenu(
                    expanded = languageMenuExpanded,

                    onDismissRequest = {
                        languageMenuExpanded = false
                    },

                    modifier = Modifier.background(
                        Color(0xFF202B43)
                    )
                ) {

                    // Қазақ тілі
                    DropdownMenuItem(

                        text = {

                            Text(
                                text = if (
                                    selectedLanguage == "kk"
                                )
                                    "🇰🇿 Қазақша ✓"
                                else
                                    "🇰🇿 Қазақша",

                                color = Color.White,
                                fontSize = 15.sp
                            )
                        },

                        onClick = {

                            viewModel.changeLanguage("kk")

                            languageMenuExpanded = false
                        }
                    )

                    // Ағылшын тілі
                    DropdownMenuItem(

                        text = {

                            Text(
                                text = if (
                                    selectedLanguage == "en"
                                )
                                    "🇬🇧 English ✓"
                                else
                                    "🇬🇧 English",

                                color = Color.White,
                                fontSize = 15.sp
                            )
                        },

                        onClick = {

                            viewModel.changeLanguage("en")

                            languageMenuExpanded = false
                        }
                    )
                }
            }

            // Жаңарту батырмасы
            IconButton(
                onClick = {
                    viewModel.refreshNews()
                },

                enabled = !isLoading
            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = strings.refresh,
                    tint = Color(0xFF91A7FF)
                )
            }
        }

        // Жаңалықтар бөлімінің атауы
        Text(
            text = strings.latestNews,
            color = Color.White,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        // Жаңалықтар саны
        Text(
            text = "${articles.size} ${strings.articlesAvailable}",
            color = Color(0xFF9CA3AF),
            fontSize = 13.sp
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Жүктелу индикаторы
        if (isLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF6989FF),
                trackColor = Color(0xFF202B43)
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        // Қате туралы хабарлама
        errorMessage?.let { message ->

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF35212C)
                )
            ) {

                Column(
                    modifier = Modifier.padding(14.dp)
                ) {

                    Text(
                        text = AppTranslations.translateError(
                            message,
                            selectedLanguage
                        ),

                        color = Color(0xFFFFA7A7),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Офлайн жаңалықтар
                    if (articles.isNotEmpty()) {

                        Spacer(
                            modifier = Modifier.height(5.dp)
                        )

                        Text(
                            text = strings.cachedArticles,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }

                    // Қайталап көру батырмасы
                    TextButton(
                        onClick = {
                            viewModel.refreshNews()
                        },

                        enabled = !isLoading
                    ) {

                        Text(
                            text = strings.tryAgain,
                            color = Color(0xFF91A7FF)
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        // Жаңалықтар жоқ болса
        if (articles.isEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    if (isLoading) {

                        CircularProgressIndicator(
                            color = Color(0xFF6989FF)
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text(
                            text = strings.loading,
                            color = Color.White,
                            fontSize = 16.sp
                        )

                    } else {

                        Text(
                            text = strings.noArticles,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )

                        Text(
                            text = strings.checkConnection,
                            color = Color(0xFF9CA3AF),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Button(
                            onClick = {
                                viewModel.refreshNews()
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4564DC)
                            )
                        ) {

                            Text(
                                text = strings.refresh
                            )
                        }
                    }
                }
            }

        } else {

            // Жаңалықтар тізімі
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
                    items = articles,

                    key = { article ->
                        article.id
                    }

                ) { article ->

                    NewsCard(

                        article = article,

                        // Жаңалықтың аударма тілі
                        language = selectedLanguage,

                        // Мақаланы ашу
                        onClick = {
                            onArticleClick(article.id)
                        },

                        // Мақаланы сақтау
                        onSaveClick = {
                            viewModel.toggleSaved(article)
                        }
                    )
                }
            }
        }
    }
}