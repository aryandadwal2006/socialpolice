package com.aryandadwal.socialpolice.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aryandadwal.socialpolice.SocialPoliceViewModel
import com.aryandadwal.socialpolice.data.AppSettings
import com.aryandadwal.socialpolice.data.FilterControl
import com.aryandadwal.socialpolice.data.ModePreset

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    MODES("Modes", Icons.Outlined.Tune),
    ACTIVITY("Activity", Icons.Outlined.Insights),
    SETTINGS("Settings", Icons.Outlined.Settings)
}

@Composable
fun SocialPoliceApp(
    viewModel: SocialPoliceViewModel,
    onEnableFiltering: () -> Unit
) {
    val settings by viewModel.settings.collectAsState(initial = AppSettings())
    val accessibilityEnabled by viewModel.accessibilityEnabled.collectAsState()
    val diagnostics by viewModel.diagnostics.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(MainTab.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { androidx.compose.material3.Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (selectedTab) {
                MainTab.HOME -> HomeScreen(
                    settings = settings,
                    accessibilityEnabled = accessibilityEnabled,
                    onEnableFiltering = onEnableFiltering,
                    onOpenModes = { selectedTab = MainTab.MODES }
                )
                MainTab.MODES -> ModesScreen(
                    settings = settings,
                    accessibilityEnabled = accessibilityEnabled,
                    onEnableFiltering = onEnableFiltering,
                    onSelectPreset = viewModel::selectPreset,
                    onToggleFilter = viewModel::setFilter
                )
                MainTab.ACTIVITY -> ActivityScreen(diagnostics = diagnostics)
                MainTab.SETTINGS -> SettingsScreen(
                    accessibilityEnabled = accessibilityEnabled,
                    onEnableFiltering = onEnableFiltering
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    settings: AppSettings,
    accessibilityEnabled: Boolean,
    onEnableFiltering: () -> Unit,
    onOpenModes: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        BrandHeader()

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Your social life,",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "without the scroll.",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Keep the people. Leave the feed behind.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        FriendsModeHero(
            preset = settings.preset,
            onClick = onOpenModes
        )

        ImplementationNotice(
            accessibilityEnabled = accessibilityEnabled,
            onEnableFiltering = onEnableFiltering
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading(
                title = "Your social apps",
                action = "Configure",
                onAction = onOpenModes
            )
            AppSummaryCard(
                name = "Instagram",
                subtitle = settings.preset.title + " profile",
                icon = Icons.Outlined.Message,
                status = if (accessibilityEnabled) "Instagram filtering service enabled" else "Filtering service not enabled",
                onClick = onOpenModes
            )
            AppSummaryCard(
                name = "YouTube",
                subtitle = "Shorts filtering",
                icon = Icons.Outlined.PlayCircle,
                status = "Planned next",
                onClick = onOpenModes,
                subdued = true
            )
        }

    }
}

@Composable
private fun BrandHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                Text("socialpolice", fontWeight = FontWeight.Bold, fontSize = 17.sp, letterSpacing = (-0.4).sp)
                Text("ATTENTION, ON YOUR TERMS", fontSize = 8.sp, letterSpacing = 1.2.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                Text("ON DEVICE", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
            }
        }
    }
}

@Composable
private fun FriendsModeHero(
    preset: ModePreset,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF183D31)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF214F3E), Color(0xFF142E26))
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = CircleShape
                    ) {
                        Text(
                            "YOUR CURRENT MODE",
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.1.sp,
                            color = Color(0xFFD7E9DE)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    androidx.compose.material3.Icon(
                        Icons.Outlined.Spa,
                        contentDescription = null,
                        tint = Color(0xFFB8DCC7),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = preset.title,
                    fontSize = 29.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Text(
                    text = when (preset) {
                        ModePreset.MESSAGES_ONLY -> "Just conversations. No feed to fall into."
                        ModePreset.STRICT -> "Only the interactions you choose to open."
                        ModePreset.FOLLOWING_ONLY -> "Followed posts. No story tray."
                        else -> "Keep up with people. Lose the noise."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFD0E0D6),
                    lineHeight = 21.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Customize mode",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.width(5.dp))
                    androidx.compose.material3.Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "PROFILE SAVED",
                        color = Color(0xFFB8DCC7),
                        fontSize = 9.sp,
                        letterSpacing = 0.9.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (action != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(action, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun AppSummaryCard(
    name: String,
    subtitle: String,
    icon: ImageVector,
    status: String,
    onClick: () -> Unit,
    subdued: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(43.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (subdued) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    icon,
                    contentDescription = null,
                    tint = if (subdued) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                Text(status, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f), fontSize = 10.sp)
            }
            androidx.compose.material3.Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = "Configure $name",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ImplementationNotice(
    accessibilityEnabled: Boolean,
    onEnableFiltering: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    if (accessibilityEnabled) "Instagram filtering is enabled" else "Connect Instagram filtering",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            Text(
                "Android sends lightweight app and window transition events so the service knows when Instagram becomes active or is left. It checks visible navigation controls and, on the Home feed only, temporarily compares accessible text with exact labels such as Sponsored and Suggested for you. This can include visible caption text in memory, but no inspected text is retained or uploaded. A blocking overlay appears only when one of your rules matches.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Text(
                "Processing stays on this device. SocialPolice does not save message bodies, captions, usernames, passwords, or screenshots. Screen content from other apps is never traversed. You can disable the service at any time in Android Accessibility settings.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
            Button(
                onClick = onEnableFiltering,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (accessibilityEnabled) "Review Android Accessibility settings"
                    else "I understand, open Accessibility settings"
                )
            }
            Text(
                if (accessibilityEnabled) "Service status: enabled on this device"
                else "The filter does nothing until you enable the SocialPolice service in the next screen.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun ModesScreen(
    settings: AppSettings,
    accessibilityEnabled: Boolean,
    onEnableFiltering: () -> Unit,
    onSelectPreset: (ModePreset) -> Unit,
    onToggleFilter: (FilterControl, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeading(
            eyebrow = "INSTAGRAM",
            title = "Choose your mode",
            description = "Keep the parts you came for. Turn off the parts that keep you there."
        )

        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            listOf(
                ModePreset.FRIENDS,
                ModePreset.MESSAGES_ONLY,
                ModePreset.FOLLOWING_ONLY,
                ModePreset.STRICT
            ).forEach { preset ->
                ModeOptionCard(
                    preset = preset,
                    selected = settings.preset == preset,
                    onClick = { onSelectPreset(preset) }
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionHeading(title = "Fine-tune your filters")
            Text(
                "Choose exactly what disappears from Instagram.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    FilterToggleRow(
                        title = "Reels",
                        description = "Short-form video feed",
                        icon = Icons.Outlined.PlayCircle,
                        checked = settings.blockReels,
                        onCheckedChange = { onToggleFilter(FilterControl.REELS, it) }
                    )
                    ToggleDivider()
                    FilterToggleRow(
                        title = "Explore",
                        description = "Discovery and search feed",
                        icon = Icons.Outlined.Explore,
                        checked = settings.blockExplore,
                        onCheckedChange = { onToggleFilter(FilterControl.EXPLORE, it) }
                    )
                    ToggleDivider()
                    FilterToggleRow(
                        title = "Suggested posts",
                        description = "Posts from accounts you don't follow",
                        icon = Icons.Outlined.AutoAwesome,
                        checked = settings.blockSuggestedPosts,
                        onCheckedChange = { onToggleFilter(FilterControl.SUGGESTED_POSTS, it) }
                    )
                    ToggleDivider()
                    FilterToggleRow(
                        title = "Sponsored content",
                        description = "Ads and promoted posts",
                        icon = Icons.Outlined.Block,
                        checked = settings.blockSponsoredContent,
                        onCheckedChange = { onToggleFilter(FilterControl.SPONSORED_CONTENT, it) }
                    )
                    ToggleDivider()
                    FilterToggleRow(
                        title = "Stories",
                        description = "Hide the stories tray and viewer",
                        icon = Icons.Outlined.VisibilityOff,
                        checked = settings.hideStories,
                        onCheckedChange = { onToggleFilter(FilterControl.STORIES, it) }
                    )
                    ToggleDivider()
                    FilterToggleRow(
                        title = "Home feed",
                        description = "Keep messages, hide the main feed",
                        icon = Icons.Outlined.Home,
                        checked = settings.hideHomeFeed,
                        onCheckedChange = { onToggleFilter(FilterControl.HOME_FEED, it) }
                    )
                }
            }
        }

        ImplementationNotice(
            accessibilityEnabled = accessibilityEnabled,
            onEnableFiltering = onEnableFiltering
        )
    }
}

@Composable
private fun ModeOptionCard(
    preset: ModePreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    val detail = when (preset) {
        ModePreset.FRIENDS -> "Followed posts, stories and DMs. No discovery."
        ModePreset.MESSAGES_ONLY -> "DMs only. No feed, stories or discovery."
        ModePreset.FOLLOWING_ONLY -> "Followed posts and DMs. Story tray hidden."
        ModePreset.STRICT -> "DMs and content opened from a direct share."
        ModePreset.CUSTOM -> "Your own combination."
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            width = if (selected) 1.4.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(
                    when (preset) {
                        ModePreset.FRIENDS -> Icons.Outlined.Spa
                        ModePreset.MESSAGES_ONLY -> Icons.Outlined.Message
                        ModePreset.FOLLOWING_ONLY -> Icons.Outlined.AutoAwesome
                        ModePreset.STRICT -> Icons.Outlined.Lock
                        ModePreset.CUSTOM -> Icons.Outlined.Tune
                    },
                    contentDescription = null,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(preset.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    detail,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (selected) {
                androidx.compose.material3.Icon(
                    Icons.Outlined.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun FilterToggleRow(
    title: String,
    description: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 13.sp)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = Color.White
            )
        )
    }
}

@Composable
private fun ToggleDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        thickness = 0.7.dp
    )
}

@Composable
private fun ActivityScreen(diagnostics: com.aryandadwal.socialpolice.service.FilterDiagnosticsSnapshot) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeading(
            eyebrow = "YOUR ATTENTION",
            title = "Activity",
            description = "Understand your habits without turning your habits into another score."
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(
                        Icons.Outlined.Insights,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(27.dp)
                    )
                }
                Text("On-device filter diagnostics", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(
                    "This screen stores only coarse surface names and filter event counts. No post text or private messages are saved.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                DiagnosticRow("Last detected surface", diagnostics.lastSurface)
                DiagnosticRow("Last filter action", diagnostics.lastAction)
                DiagnosticRow("Filter events", diagnostics.blockedEvents.toString())
                DiagnosticRow(
                    "Service connection",
                    if (diagnostics.serviceConnected) "Connected" else "Not currently connected"
                )
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 11.sp, maxLines = 2)
    }
}

@Composable
private fun SettingsScreen(
    accessibilityEnabled: Boolean,
    onEnableFiltering: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ScreenHeading(
            eyebrow = "CONTROL CENTRE",
            title = "Settings",
            description = "Your rules, your permissions, your data."
        )
        ImplementationNotice(
            accessibilityEnabled = accessibilityEnabled,
            onEnableFiltering = onEnableFiltering
        )
        SettingsGroup(title = "Device protection") {
            SettingsInfoRow(
                icon = Icons.Outlined.Shield,
                title = "Instagram filtering",
                subtitle = if (accessibilityEnabled) "Accessibility service enabled" else "Accessibility service disabled"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            SettingsInfoRow(
                icon = Icons.Outlined.Lock,
                title = "Accessibility permission",
                subtitle = "Managed by Android. You can revoke it at any time in system settings."
            )
        }
        SettingsGroup(title = "Privacy") {
            SettingsInfoRow(
                icon = Icons.Outlined.CheckCircle,
                title = "Local settings",
                subtitle = "Mode and filter preferences stay on this device"
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            SettingsInfoRow(
                icon = Icons.Outlined.VisibilityOff,
                title = "Message privacy",
                subtitle = "Message bodies, captions, usernames and screenshots are not stored or inspected"
            )
        }
        SettingsGroup(title = "About") {
            SettingsInfoRow(
                icon = Icons.Outlined.Info,
                title = "SocialPolice",
                subtitle = "Android preview · version 0.1.0"
            )
        }
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            title.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
        ) {
            Column(modifier = Modifier.padding(horizontal = 15.dp)) {
                content()
            }
        }
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun ScreenHeading(
    eyebrow: String,
    title: String,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            eyebrow,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            title,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.6).sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            description,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
