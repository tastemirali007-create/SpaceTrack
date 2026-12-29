package com.example.spacetrack.translation

data class AppStrings(

    val subtitle: String,
    val latestNews: String,
    val articlesAvailable: String,
    val news: String,
    val saved: String,
    val savedArticles: String,
    val savedSubtitle: String,
    val savedCount: String,
    val readMore: String,
    val loading: String,
    val noArticles: String,
    val noSavedArticles: String,
    val noSavedDescription: String,
    val refresh: String,
    val tryAgain: String,
    val checkConnection: String,
    val cachedArticles: String,
    val articleDetails: String,
    val articleUnavailable: String,
    val aboutArticle: String,
    val saveOffline: String,
    val removeSaved: String,
    val readFullArticle: String,
    val internetRequired: String,
    val goBack: String,
    val dismiss: String,
    val language: String,
    val linkError: String

)

object AppTranslations {

    // Ағылшын тілі
    private val english = AppStrings(

        subtitle = "Explore beyond Earth",
        latestNews = "Latest Space News",
        articlesAvailable = "articles available",
        news = "News",
        saved = "Saved",
        savedArticles = "SAVED ARTICLES",
        savedSubtitle = "Your personal space collection",
        savedCount = "saved articles",
        readMore = "Read more →",
        loading = "Loading space news...",
        noArticles = "No articles available",
        noSavedArticles = "No saved articles",
        noSavedDescription =
            "Save your favorite space news and read them anytime.",
        refresh = "Refresh",
        tryAgain = "Try again",
        checkConnection =
            "Check your connection and try again.",
        cachedArticles = "Showing cached articles",
        articleDetails = "ARTICLE DETAILS",
        articleUnavailable = "Article unavailable",
        aboutArticle = "ABOUT THIS ARTICLE",
        saveOffline = "Save for offline reading",
        removeSaved = "Remove from saved",
        readFullArticle = "Read full article",
        internetRequired =
            "Full article requires an internet connection.",
        goBack = "Go back",
        dismiss = "Dismiss",
        language = "Language",
        linkError = "Unable to open article"

    )

    // Қазақ тілі
    private val kazakh = AppStrings(

        subtitle = "Ғарыш әлемін зертте",
        latestNews = "Соңғы ғарыш жаңалықтары",
        articlesAvailable = "жаңалық қолжетімді",
        news = "Жаңалықтар",
        saved = "Сақталғандар",
        savedArticles = "САҚТАЛҒАН МАҚАЛАЛАР",
        savedSubtitle = "Жеке ғарыш топтамаңыз",
        savedCount = "сақталған мақала",
        readMore = "Толығырақ →",
        loading = "Жаңалықтар жүктелуде...",
        noArticles = "Жаңалықтар табылмады",
        noSavedArticles = "Сақталған мақалалар жоқ",
        noSavedDescription =
            "Ұнаған жаңалықтарды сақтап, кез келген уақытта оқыңыз.",
        refresh = "Жаңарту",
        tryAgain = "Қайталап көру",
        checkConnection =
            "Интернет байланысын тексеріп, қайталап көріңіз.",
        cachedArticles = "Сақталған жаңалықтар көрсетілуде",
        articleDetails = "МАҚАЛА ТУРАЛЫ",
        articleUnavailable = "Мақала қолжетімсіз",
        aboutArticle = "МАҚАЛАНЫҢ МАЗМҰНЫ",
        saveOffline = "Офлайн оқу үшін сақтау",
        removeSaved = "Сақталғандардан алып тастау",
        readFullArticle = "Толық мақаланы оқу",
        internetRequired =
            "Толық мақаланы оқу үшін интернет қажет.",
        goBack = "Артқа қайту",
        dismiss = "Жабу",
        language = "Тіл",
        linkError = "Мақаланы ашу мүмкін болмады"

    )

    // Таңдалған тілге сәйкес мәтіндерді қайтару
    fun get(language: String): AppStrings {

        return if (language == "kk") {

            kazakh

        } else {

            english
        }
    }

    // Қате хабарламаларын аудару
    fun translateError(
        message: String,
        language: String
    ): String {

        if (language != "kk") {
            return message
        }

        return when {

            message == "No internet connection" ->
                "Интернет байланысы жоқ"

            message == "Connection timeout" ->
                "Байланыс уақыты аяқталды"

            message == "No news available" ->
                "Жаңалықтар табылмады"

            message == "Unable to load news" ->
                "Жаңалықтарды жүктеу мүмкін болмады"

            message == "Unable to save article" ->
                "Мақаланы сақтау мүмкін болмады"

            message.startsWith("Server error") ->
                "Сервер қатесі"

            else ->
                "Белгісіз қате пайда болды"
        }
    }
}