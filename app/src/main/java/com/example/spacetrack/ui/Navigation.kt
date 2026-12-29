package com.example.spacetrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spacetrack.translation.AppTranslations

@Composable
fun SpaceNavigation(
    viewModel: NewsViewModel
) {

    // Таңдалған тіл
    val selectedLanguage by viewModel.selectedLanguage
        .collectAsStateWithLifecycle()

    // Интерфейс аудармасы
    val strings = AppTranslations.get(selectedLanguage)

    // Навигация контроллері
    val navController = rememberNavController()

    // Қазіргі ашық экран
    val backStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        backStackEntry?.destination?.route

    // Төменгі мәзірді көрсету
    val showBottomBar =
        currentRoute == "news" ||
                currentRoute == "saved"

    Scaffold(

        containerColor = Color(0xFF080E1C),

        bottomBar = {

            if (showBottomBar) {

                NavigationBar(

                    containerColor = Color(0xFF151D30),

                    contentColor = Color.White

                ) {

                    // Жаңалықтар батырмасы
                    NavigationBarItem(

                        selected = currentRoute == "news",

                        onClick = {

                            navController.navigate("news") {

                                popUpTo("news") {
                                    saveState = true
                                }

                                launchSingleTop = true

                                restoreState = true
                            }
                        },

                        icon = {

                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = strings.news
                            )
                        },

                        label = {

                            Text(
                                text = strings.news,
                                fontSize = 12.sp
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(

                            selectedIconColor =
                                Color(0xFF91A7FF),

                            selectedTextColor =
                                Color(0xFF91A7FF),

                            unselectedIconColor =
                                Color(0xFF9CA3AF),

                            unselectedTextColor =
                                Color(0xFF9CA3AF),

                            indicatorColor =
                                Color(0xFF26375F)
                        )
                    )

                    // Сақталғандар батырмасы
                    NavigationBarItem(

                        selected = currentRoute == "saved",

                        onClick = {

                            navController.navigate("saved") {

                                popUpTo("news") {
                                    saveState = true
                                }

                                launchSingleTop = true

                                restoreState = true
                            }
                        },

                        icon = {

                            Icon(
                                imageVector = Icons.Default.Bookmark,
                                contentDescription = strings.saved
                            )
                        },

                        label = {

                            Text(
                                text = strings.saved,
                                fontSize = 12.sp
                            )
                        },

                        colors = NavigationBarItemDefaults.colors(

                            selectedIconColor =
                                Color(0xFF91A7FF),

                            selectedTextColor =
                                Color(0xFF91A7FF),

                            unselectedIconColor =
                                Color(0xFF9CA3AF),

                            unselectedTextColor =
                                Color(0xFF9CA3AF),

                            indicatorColor =
                                Color(0xFF26375F)
                        )
                    )
                }
            }
        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = "news",

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF080E1C))

        ) {

            // Негізгі жаңалықтар экраны
            composable("news") {

                NewsScreen(

                    viewModel = viewModel,

                    onArticleClick = { articleId ->

                        navController.navigate(
                            "article/$articleId"
                        )
                    }
                )
            }

            // Сақталған жаңалықтар экраны
            composable("saved") {

                SavedScreen(

                    viewModel = viewModel,

                    onArticleClick = { articleId ->

                        navController.navigate(
                            "article/$articleId"
                        )
                    }
                )
            }

            // Мақаланы оқу экраны
            composable(

                route = "article/{articleId}",

                arguments = listOf(

                    navArgument("articleId") {

                        type = NavType.IntType
                    }
                )

            ) { entry ->

                val articleId =
                    entry.arguments?.getInt("articleId")

                if (articleId != null) {

                    ArticleDetailScreen(

                        articleId = articleId,

                        viewModel = viewModel,

                        onBack = {

                            navController.popBackStack()
                        }
                    )

                } else {

                    Box(

                        modifier = Modifier.fillMaxSize(),

                        contentAlignment = Alignment.Center

                    ) {

                        Button(
                            onClick = {
                                navController.popBackStack()
                            }
                        ) {

                            Text(strings.goBack)
                        }
                    }
                }
            }
        }
    }
}