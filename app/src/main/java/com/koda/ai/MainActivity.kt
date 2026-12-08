package com.koda.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.koda.ai.ui.chat.ChatScreen
import com.koda.ai.ui.chat.ChatViewModel
import com.koda.ai.ui.home.HomeScreen
import com.koda.ai.ui.projects.ProjectsScreen
import com.koda.ai.ui.providers.ProvidersScreen
import com.koda.ai.ui.settings.SettingsScreen
import com.koda.ai.ui.theme.KodaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as KodaApp
        val repo = app.container.repository
        setContent {
            val settings by repo.settingsStore.settings.collectAsState(initial = com.koda.ai.data.AppSettings())
            KodaTheme(darkTheme = settings.darkTheme) {
                val navController = rememberNavController()
                val chatViewModel: ChatViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            ChatViewModel(repo) as T
                    }
                )
                val backStack by navController.currentBackStackEntryAsState()
                val route = backStack?.destination?.route ?: "home"
                val showBottomBar = route == "home" || route == "projects" || route == "providers" || route == "settings"

                Scaffold(
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = route == "home",
                                    onClick = { navController.navigate("home") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Filled.Chat, contentDescription = null) },
                                    label = { Text("Chat") }
                                )
                                NavigationBarItem(
                                    selected = route == "projects",
                                    onClick = { navController.navigate("projects") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Filled.Folder, contentDescription = null) },
                                    label = { Text("Projects") }
                                )
                                NavigationBarItem(
                                    selected = route == "providers",
                                    onClick = { navController.navigate("providers") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Filled.Code, contentDescription = null) },
                                    label = { Text("Providers") }
                                )
                                NavigationBarItem(
                                    selected = route == "settings",
                                    onClick = { navController.navigate("settings") { launchSingleTop = true } },
                                    icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                                    label = { Text("Settings") }
                                )
                            }
                        }
                    }
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(padding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                viewModel = chatViewModel,
                                onOpenChat = { chat ->
                                    chatViewModel.selectChat(chat)
                                    navController.navigate("chat/${chat.id}")
                                },
                                onNewChat = {
                                    chatViewModel.selectChat(null)
                                    navController.navigate("chat/new")
                                }
                            )
                        }
                        composable(
                            route = "chat/{chatId}",
                            arguments = listOf(navArgument("chatId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val chatId = backStackEntry.arguments?.getString("chatId")
                            val current by chatViewModel.currentChat.collectAsState()
                            // "new" means: chat is created lazily on first send.
                            if (chatId != "new" && current?.id != chatId) {
                                val chats by chatViewModel.chats.collectAsState()
                                chats.firstOrNull { it.id == chatId }?.let { chatViewModel.selectChat(it) }
                            }
                            ChatScreen(
                                viewModel = chatViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("projects") { ProjectsScreen(repo = repo) }
                        composable("providers") { ProvidersScreen(repo = repo) }
                        composable("settings") { SettingsScreen(repo = repo) }
                    }
                }
            }
        }
    }
}
