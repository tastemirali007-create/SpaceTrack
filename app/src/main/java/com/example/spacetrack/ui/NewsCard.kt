package com.example.spacetrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.spacetrack.data.Article
import com.example.spacetrack.translation.AppTranslations
import com.example.spacetrack.translation.TranslationManager

@Composable
fun NewsCard(
    article: Article,
    onClick: () -> Unit,
    onSaveClick: () -> Unit,
    language: String = "en"
) {

    // Интерфейс тілі
    val strings = AppTranslations.get(language)

    // Жаңалықтың аударылған тақырыбы
    var translatedTitle by remember(
        article.id,
        article.title,
        language
    ) {
        mutableStateOf(article.title)
    }

    // Жаңалықтың аударылған мазмұны
    var translatedSummary by remember(
        article.id,
        article.summary,
        language
    ) {
        mutableStateOf(article.summary)
    }

    // Аударма күйі
    var isTranslating by remember(
        article.id,
        language
    ) {
        mutableStateOf(false)
    }

    // Аударма сәтсіз болғанын көрсету
    var translationFailed by remember(
        article.id,
        language
    ) {
        mutableStateOf(false)
    }

    // Тіл өзгергенде автоматты аудару
    LaunchedEffect(
        article.id,
        article.title,
        article.summary,
        language
    ) {

        translatedTitle = article.title
        translatedSummary = article.summary
        translationFailed = false

        if (language == "kk") {

            isTranslating = true

            try {

                translatedTitle =
                    TranslationManager.translateToKazakh(
                        article.title
                    )

                translatedSummary =
                    TranslationManager.translateToKazakh(
                        article.summary
                    )

                translationFailed =
                    (article.title.isNotBlank() &&
                            translatedTitle == article.title) ||
                            (article.summary.isNotBlank() &&
                                    translatedSummary == article.summary)

            } finally {

                isTranslating = false
            }

        } else {

            isTranslating = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF151D30)
        )
    ) {

        Column {

            // Жаңалықтың суреті
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color(0xFF202B43))
            ) {

                AsyncImage(
                    model = article.imageUrl,
                    contentDescription = translatedTitle,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Сақтау батырмасы
                IconButton(
                    onClick = onSaveClick,

                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xCC101827))
                ) {

                    Icon(
                        imageVector = if (article.isSaved)
                            Icons.Filled.Bookmark
                        else
                            Icons.Outlined.BookmarkBorder,

                        contentDescription = if (article.isSaved)
                            strings.removeSaved
                        else
                            strings.saveOffline,

                        tint = if (article.isSaved)
                            Color(0xFF6989FF)
                        else
                            Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // Дереккөз және жарияланған күн
                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = article.newsSite,
                        color = Color(0xFF91A7FF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = article.publishedAt.take(10),
                        color = Color(0xFF9CA3AF),
                        fontSize = 11.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Аударма индикаторы
                if (isTranslating) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = Color(0xFF91A7FF),
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text(
                            text = "Қазақшаға аударылуда...",
                            color = Color(0xFF91A7FF),
                            fontSize = 11.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )
                }

                // Аударма қолжетімсіз болса
                if (translationFailed && !isTranslating) {

                    Text(
                        text = "Аударма қолжетімсіз болуы мүмкін",
                        color = Color(0xFFFFC107),
                        fontSize = 11.sp
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                }

                // Жаңалық тақырыбы
                Text(
                    text = translatedTitle,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                // Қысқаша мазмұны
                Text(
                    text = translatedSummary,
                    color = Color(0xFFB8C4D9),
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(
                    modifier = Modifier.height(14.dp)
                )

                // Толығырақ батырмасы
                Text(
                    text = strings.readMore,
                    color = Color(0xFF91A7FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}