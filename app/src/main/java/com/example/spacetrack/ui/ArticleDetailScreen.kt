package com.example.spacetrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.spacetrack.translation.AppTranslations
import com.example.spacetrack.translation.TranslationManager

@Composable
fun ArticleDetailScreen(
    articleId: Int,
    viewModel: NewsViewModel,
    onBack: () -> Unit
) {

    // Барлық жаңалықтар
    val articles by viewModel.articles
        .collectAsStateWithLifecycle()

    // Сақталған жаңалықтар
    val savedArticles by viewModel.savedArticles
        .collectAsStateWithLifecycle()

    // Таңдалған тіл
    val selectedLanguage by viewModel.selectedLanguage
        .collectAsStateWithLifecycle()

    // Интерфейс аудармасы
    val strings = AppTranslations.get(selectedLanguage)

    // Қажетті мақаланы табу
    val article = articles.find {
        it.id == articleId
    } ?: savedArticles.find {
        it.id == articleId
    }

    val uriHandler = LocalUriHandler.current

    var linkError by remember(articleId) {
        mutableStateOf(false)
    }

    // Аударылған тақырып
    var translatedTitle by remember(
        articleId,
        article?.title,
        selectedLanguage
    ) {
        mutableStateOf(article?.title.orEmpty())
    }

    // Аударылған мазмұн
    var translatedSummary by remember(
        articleId,
        article?.summary,
        selectedLanguage
    ) {
        mutableStateOf(article?.summary.orEmpty())
    }

    // Аударма күйі
    var isTranslating by remember(
        articleId,
        selectedLanguage
    ) {
        mutableStateOf(false)
    }

    // Аударма қатесі
    var translationFailed by remember(
        articleId,
        selectedLanguage
    ) {
        mutableStateOf(false)
    }

    // Мақаланы автоматты аудару
    LaunchedEffect(
        articleId,
        article?.title,
        article?.summary,
        selectedLanguage
    ) {

        translatedTitle = article?.title.orEmpty()

        translatedSummary = article?.summary.orEmpty()

        translationFailed = false

        isTranslating = false

        if (article != null && selectedLanguage == "kk") {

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
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080E1C))
    ) {

        // Жоғарғы навигация
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick = onBack
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = strings.goBack,
                    tint = Color.White
                )
            }

            Text(
                text = strings.articleDetails,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            if (article != null) {

                IconButton(
                    onClick = {
                        viewModel.toggleSaved(article)
                    }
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

                        tint = Color(0xFF91A7FF)
                    )
                }
            }
        }

        // Мақала табылмаған жағдайда
        if (article == null) {

            Box(
                modifier = Modifier
                    .fillMaxSize(),

                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = strings.articleUnavailable,
                        color = Color.White,
                        fontSize = 20.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Button(
                        onClick = onBack
                    ) {

                        Text(strings.goBack)
                    }
                }
            }

        } else {

            // Мақаланың негізгі мазмұны
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(16.dp)
            ) {

                // Жаңалықтың үлкен суреті
                AsyncImage(
                    model = article.imageUrl,

                    contentDescription = translatedTitle,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .clip(
                            RoundedCornerShape(20.dp)
                        )
                        .background(
                            Color(0xFF202B43)
                        ),

                    contentScale = ContentScale.Crop
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                // Жаңалық дереккөзі
                Text(
                    text = article.newsSite,
                    color = Color(0xFF91A7FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(6.dp)
                )

                // Жарияланған күні
                Text(
                    text = article.publishedAt.take(10),
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                // Аударма индикаторы
                if (isTranslating) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color(0xFF91A7FF),
                            strokeWidth = 2.dp
                        )

                        Spacer(
                            modifier = Modifier.width(10.dp)
                        )

                        Text(
                            text = "Қазақшаға аударылуда...",
                            color = Color(0xFF91A7FF),
                            fontSize = 13.sp
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )
                }

                // Аударма қолжетімсіз болса
                if (translationFailed && !isTranslating) {

                    Text(
                        text = "Аударма қолжетімсіз болуы мүмкін",
                        color = Color(0xFFFFC107),
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )
                }

                // Мақаланың аударылған тақырыбы
                Text(
                    text = translatedTitle,
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 36.sp
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                HorizontalDivider(
                    color = Color(0xFF202B43)
                )

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(
                    text = strings.aboutArticle,
                    color = Color(0xFF91A7FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Мақаланың аударылған мазмұны
                Text(
                    text = translatedSummary,
                    color = Color(0xFFB8C4D9),
                    fontSize = 17.sp,
                    lineHeight = 28.sp
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )

                // Мақаланы сақтау батырмасы
                OutlinedButton(
                    onClick = {
                        viewModel.toggleSaved(article)
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults
                        .outlinedButtonColors(
                            contentColor = Color(0xFF91A7FF)
                        )
                ) {

                    Icon(
                        imageVector = if (article.isSaved)
                            Icons.Filled.Bookmark
                        else
                            Icons.Outlined.BookmarkBorder,

                        contentDescription = null
                    )

                    Spacer(
                        modifier = Modifier.width(10.dp)
                    )

                    Text(
                        text = if (article.isSaved)
                            strings.removeSaved
                        else
                            strings.saveOffline
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // Түпнұсқа мақаланы браузерде ашу
                Button(
                    onClick = {

                        linkError = false

                        try {

                            if (
                                article.url.startsWith("https://") ||
                                article.url.startsWith("http://")
                            ) {

                                uriHandler.openUri(article.url)

                            } else {

                                linkError = true
                            }

                        } catch (e: Exception) {

                            linkError = true
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4564DC)
                    )
                ) {

                    Text(
                        text = strings.readFullArticle,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }

                // Сілтемені ашу қатесі
                if (linkError) {

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = strings.linkError,
                        color = Color(0xFFFFA7A7),
                        fontSize = 14.sp
                    )
                }

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = strings.internetRequired,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )

                Spacer(
                    modifier = Modifier.height(24.dp)
                )
            }
        }
    }
}