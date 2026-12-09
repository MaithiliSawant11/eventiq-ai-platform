package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.ui.screens.*
import com.example.ui.viewmodel.MicescapeViewModel
import kotlinx.coroutines.flow.collectLatest

enum class MicescapeScreen {
    DASHBOARD,
    EVENTS,
    VENDORS,
    CREATE_EVENT,
    AI_TOOLS,
    PROFILE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicescapeApp(
    viewModel: MicescapeViewModel
) {
    var currentScreen by remember { mutableStateOf(MicescapeScreen.DASHBOARD) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.userNotification.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { currentScreen = MicescapeScreen.DASHBOARD }
                    ) {
                        Text(
                            text = "MICESCAPE",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { currentScreen = MicescapeScreen.VENDORS },
                        modifier = Modifier.testTag("top_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { currentScreen = MicescapeScreen.PROFILE }
                            .testTag("top_user_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(viewModel.userName.take(1).uppercase())
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_navigation_bar")
            ) {
                NavigationBarItem(
                    selected = currentScreen == MicescapeScreen.DASHBOARD,
                    onClick = { currentScreen = MicescapeScreen.DASHBOARD },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_dashboard")
                )

                NavigationBarItem(
                    selected = currentScreen == MicescapeScreen.CREATE_EVENT,
                    onClick = { currentScreen = MicescapeScreen.CREATE_EVENT },
                    icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = "New Event") },
                    label = { Text("New Event", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_events")
                )

                NavigationBarItem(
                    selected = currentScreen == MicescapeScreen.VENDORS,
                    onClick = { currentScreen = MicescapeScreen.VENDORS },
                    icon = { Icon(Icons.Default.Storefront, contentDescription = "Vendors") },
                    label = { Text("Vendors", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_vendors")
                )

                NavigationBarItem(
                    selected = currentScreen == MicescapeScreen.AI_TOOLS,
                    onClick = { currentScreen = MicescapeScreen.AI_TOOLS },
                    icon = { Icon(Icons.Default.AutoAwesome, contentDescription = "AI Tools") },
                    label = { Text("AI Tools", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_ai_tools")
                )

                NavigationBarItem(
                    selected = currentScreen == MicescapeScreen.PROFILE,
                    onClick = { currentScreen = MicescapeScreen.PROFILE },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        },
        floatingActionButton = {
            if (currentScreen == MicescapeScreen.DASHBOARD || currentScreen == MicescapeScreen.VENDORS) {
                ExtendedFloatingActionButton(
                    onClick = { currentScreen = MicescapeScreen.CREATE_EVENT },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add Event") },
                    text = { Text("New Event", fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("fab_new_event")
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentScreen) {
                MicescapeScreen.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCreateEvent = { currentScreen = MicescapeScreen.CREATE_EVENT },
                    onNavigateToVendors = { currentScreen = MicescapeScreen.VENDORS }
                )
                MicescapeScreen.VENDORS -> VendorsScreen(
                    viewModel = viewModel,
                    onNavigateToCreateEvent = { currentScreen = MicescapeScreen.CREATE_EVENT }
                )
                MicescapeScreen.CREATE_EVENT -> CreateEventScreen(
                    viewModel = viewModel,
                    onEventCreated = { currentScreen = MicescapeScreen.DASHBOARD }
                )
                MicescapeScreen.AI_TOOLS -> AIToolsScreen(
                    viewModel = viewModel,
                    onNavigateToCreateEvent = { currentScreen = MicescapeScreen.CREATE_EVENT }
                )
                MicescapeScreen.PROFILE -> ProfileScreen(
                    viewModel = viewModel,
                    onSignOut = { currentScreen = MicescapeScreen.DASHBOARD }
                )
                else -> DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCreateEvent = { currentScreen = MicescapeScreen.CREATE_EVENT },
                    onNavigateToVendors = { currentScreen = MicescapeScreen.VENDORS }
                )
            }
        }
    }
}
