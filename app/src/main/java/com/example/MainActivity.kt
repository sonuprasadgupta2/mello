package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.DarkModePreference
import com.example.data.MelloRepository
import com.example.data.ThemePreferences
import com.example.data.ThemePreferencesRepository
import com.example.ui.auth.MelloAuthScreen
import com.example.ui.auth.signOut
import com.example.ui.screens.HabitsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.LocalMelloColors
import com.example.ui.theme.MelloTheme
import com.example.ui.theme.PastelThemeOption
import com.example.viewmodel.MelloViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class MelloDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    Tasks(
        labelRes = R.string.tab_tasks,
        selectedIcon = Icons.Filled.CheckCircle,
        unselectedIcon = Icons.Outlined.CheckCircle,
        testTag = "nav_tab_tasks"
    ),
    Habits(
        labelRes = R.string.tab_habits,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_habits"
    ),
    Insights(
        labelRes = R.string.tab_insights,
        selectedIcon = Icons.Filled.Insights,
        unselectedIcon = Icons.Outlined.Insights,
        testTag = "nav_tab_insights"
    ),
    Settings(
        labelRes = R.string.tab_settings,
        selectedIcon = Icons.Filled.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_tab_settings"
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.dark(0xFF171A23.toInt()),
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(0xFF1D2230.toInt())
        )
        setContent {
            val context = LocalContext.current
            val themeRepo = remember(context) { ThemePreferencesRepository(context) }
            val themePrefs by themeRepo.themePreferencesFlow.collectAsStateWithLifecycle(
                initialValue = ThemePreferences()
            )
            val systemDark = isSystemInDarkTheme()
            val isDark = when (themePrefs.darkMode) {
                DarkModePreference.Dark -> true
                DarkModePreference.System -> systemDark
                DarkModePreference.Light -> false
            }

            androidx.compose.runtime.SideEffect {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = androidx.activity.SystemBarStyle.dark(0xFF171A23.toInt()),
                        navigationBarStyle = androidx.activity.SystemBarStyle.dark(0xFF1D2230.toInt())
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = androidx.activity.SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        ),
                        navigationBarStyle = androidx.activity.SystemBarStyle.light(
                            android.graphics.Color.TRANSPARENT,
                            android.graphics.Color.TRANSPARENT
                        )
                    )
                }
            }

            MelloTheme(
                pastelTheme = themePrefs.pastelTheme,
                darkTheme = isDark
            ) {
                MelloAppContent(
                    themePreferences = themePrefs,
                    themeRepository = themeRepo
                )
            }
        }
    }
}

@Composable
fun MelloAppContent(
    themePreferences: ThemePreferences,
    themeRepository: ThemePreferencesRepository
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        MelloAuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: MelloViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        MelloViewModel(
                            repository = MelloRepository(db),
                            currentUserId = uid
                        )
                    }
                }
            )
            MelloAuthenticatedMainScreen(
                currentUser = user,
                viewModel = viewModel,
                themePreferences = themePreferences,
                themeRepository = themeRepository,
                onSignedOut = {
                    currentUser = null
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MelloAuthenticatedMainScreen(
    currentUser: FirebaseUser,
    viewModel: MelloViewModel,
    themePreferences: ThemePreferences,
    themeRepository: ThemePreferencesRepository,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val melloColors = LocalMelloColors.current

    val tasksState by viewModel.tasksState.collectAsStateWithLifecycle()
    val habitsState by viewModel.habitsState.collectAsStateWithLifecycle()
    val habitLogsState by viewModel.habitLogsState.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDateFilter by viewModel.selectedDateFilter.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedPriority by viewModel.selectedPriority.collectAsStateWithLifecycle()
    val selectedHabitEpochDay by viewModel.selectedHabitEpochDay.collectAsStateWithLifecycle()
    val showInactiveHabits by viewModel.showInactiveHabits.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MelloDestination.Tasks) }
    val snackbarHostState = remember { SnackbarHostState() }

    if (currentTab != MelloDestination.Tasks) {
        BackHandler {
            currentTab = MelloDestination.Tasks
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedbackMessage()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(melloColors.mainBackground)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = melloColors.mainBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = melloColors.elevatedSurfaceBackground,
                        contentColor = melloColors.primaryText,
                        actionColor = melloColors.primaryAccent,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            topBar = {
                Column(modifier = Modifier.background(melloColors.mainBackground)) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(melloColors.elevatedSurfaceBackground)
                                        .border(
                                            width = 1.dp,
                                            color = melloColors.borderColor,
                                            shape = RoundedCornerShape(11.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = melloColors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = melloColors.primaryText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        actions = {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = melloColors.primaryCardBackground,
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .border(
                                        width = 1.dp,
                                        color = melloColors.borderColor,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Spacer(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(melloColors.primaryAccent)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = themePreferences.pastelTheme.key,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = melloColors.primaryText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = melloColors.mainBackground,
                            titleContentColor = melloColors.primaryText
                        )
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = melloColors.borderColor
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = melloColors.borderColor
                        )
                        NavigationBar(
                            containerColor = melloColors.sidebarBackground,
                            tonalElevation = 0.dp
                        ) {
                            MelloDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = melloColors.elevatedSurfaceBackground,
                                        selectedIconColor = melloColors.primaryAccent,
                                        selectedTextColor = melloColors.primaryAccent,
                                        unselectedIconColor = melloColors.secondaryText,
                                        unselectedTextColor = melloColors.secondaryText
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .background(melloColors.mainBackground)
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = melloColors.sidebarBackground,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxHeight(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            MelloDestination.entries.forEach { dest ->
                                val selected = currentTab == dest
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = dest },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        indicatorColor = melloColors.elevatedSurfaceBackground,
                                        selectedIconColor = melloColors.primaryAccent,
                                        selectedTextColor = melloColors.primaryAccent,
                                        unselectedIconColor = melloColors.secondaryText,
                                        unselectedTextColor = melloColors.secondaryText
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                    VerticalDivider(
                        thickness = 1.dp,
                        color = melloColors.borderColor,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                val screenModifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(melloColors.mainBackground)

                when (currentTab) {
                    MelloDestination.Tasks -> {
                        TasksScreen(
                            tasksState = tasksState,
                            searchQuery = searchQuery,
                            selectedDateFilter = selectedDateFilter,
                            selectedCategory = selectedCategory,
                            selectedPriority = selectedPriority,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onDateFilterSelect = viewModel::setDateFilter,
                            onCategoryFilterSelect = viewModel::setCategoryFilter,
                            onPriorityFilterSelect = viewModel::setPriorityFilter,
                            onToggleTaskCompleted = { task ->
                                viewModel.toggleTaskCompleted(context, task)
                            },
                            onSaveTask = { existing, title, desc, cat, prio, dueDay, dueTime, reminder ->
                                viewModel.saveTask(
                                    context = context,
                                    existingTask = existing,
                                    title = title,
                                    description = desc,
                                    category = cat,
                                    priority = prio,
                                    dueDateEpochDay = dueDay,
                                    dueTime = dueTime,
                                    hasReminder = reminder
                                )
                            },
                            onDeleteTask = { task ->
                                viewModel.deleteTask(context, task)
                            },
                            modifier = screenModifier
                        )
                    }
                    MelloDestination.Habits -> {
                        HabitsScreen(
                            habitsState = habitsState,
                            habitLogsState = habitLogsState,
                            selectedEpochDay = selectedHabitEpochDay,
                            showInactiveHabits = showInactiveHabits,
                            onSelectEpochDay = viewModel::selectHabitEpochDay,
                            onToggleShowInactive = viewModel::toggleShowInactiveHabits,
                            onToggleHabitOnDate = viewModel::toggleHabitOnDate,
                            onSaveHabit = { existing, title, desc, color, iconName, isActive ->
                                viewModel.saveHabit(
                                    existingHabit = existing,
                                    title = title,
                                    description = desc,
                                    color = color,
                                    iconName = iconName,
                                    isActive = isActive
                                )
                            },
                            onDeleteHabit = { habit, logs ->
                                viewModel.deleteHabit(habit, logs)
                            },
                            modifier = screenModifier
                        )
                    }
                    MelloDestination.Insights -> {
                        InsightsScreen(
                            tasksState = tasksState,
                            habitsState = habitsState,
                            habitLogsState = habitLogsState,
                            modifier = screenModifier
                        )
                    }
                    MelloDestination.Settings -> {
                        SettingsScreen(
                            currentUser = currentUser,
                            themePreferences = themePreferences,
                            onSelectPastelTheme = { option: PastelThemeOption ->
                                scope.launch {
                                    themeRepository.setPastelTheme(option)
                                }
                            },
                            onSelectDarkMode = { mode: DarkModePreference ->
                                scope.launch {
                                    themeRepository.setDarkModePreference(mode)
                                }
                            },
                            onSignOut = {
                                signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onSignOutComplete = onSignedOut
                                )
                            },
                            modifier = screenModifier
                        )
                    }
                }
            }
        }
    }
}
