package com.twahirah.center.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.LocalLibrary
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VideoCall
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.twahirah.center.model.NavRoute
import com.twahirah.center.model.Role
import com.twahirah.center.model.UserProfile
import com.twahirah.center.ui.NoticeBanner
import com.twahirah.center.ui.components.NoticeBannerView
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.ErrorAccent
import com.twahirah.center.ui.theme.ErrorBg
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.OrangeBorder
import com.twahirah.center.ui.theme.OrangeDeep
import com.twahirah.center.ui.theme.OrangeWash
import com.twahirah.center.ui.theme.SurfaceWhite
import kotlinx.coroutines.launch

private data class DrawerNavItem(
    val route: NavRoute,
    val label: String,
    val icon: ImageVector
)

@Composable
fun PortalShell(
    user: UserProfile,
    activeRoute: NavRoute,
    portalError: String?,
    notice: NoticeBanner?,
    onDismissNotice: () -> Unit,
    onRetryError: () -> Unit,
    onNavigate: (NavRoute) -> Unit,
    onLogout: () -> Unit,
    content: @Composable () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val mainItems = when (user.role) {
        Role.ADMIN -> listOf(
            DrawerNavItem(NavRoute.DASHBOARD, "Admin Dashboard", Icons.Outlined.Dashboard),
            DrawerNavItem(NavRoute.ADMIN_ENROLLMENTS, "Approve Students", Icons.Outlined.HowToReg),
            DrawerNavItem(NavRoute.ADMIN_PAYMENTS, "Verify MoMo", Icons.Outlined.VerifiedUser),
            DrawerNavItem(NavRoute.ATTENDANCE, "Student Attendance", Icons.Outlined.CalendarToday),
            DrawerNavItem(NavRoute.LIVE_CLASSES, "Live Study & Chat", Icons.Outlined.VideoCall),
            DrawerNavItem(NavRoute.ISLAMIC_TOOLS, "Islamic Tools", Icons.Outlined.Explore),
            DrawerNavItem(NavRoute.ADMIN_USERS, "Accounts & Teachers", Icons.Outlined.Group)
        )
        Role.TEACHER -> listOf(
            DrawerNavItem(NavRoute.DASHBOARD, "Teacher Dashboard", Icons.Outlined.Dashboard),
            DrawerNavItem(NavRoute.LIVE_CLASSES, "Live Study & Chat", Icons.Outlined.VideoCall),
            DrawerNavItem(NavRoute.ATTENDANCE, "Student Attendance", Icons.Outlined.CalendarToday),
            DrawerNavItem(NavRoute.ADMIN_ADD_LESSON, "Add Lesson", Icons.Outlined.NoteAdd),
            DrawerNavItem(NavRoute.ISLAMIC_TOOLS, "Islamic Tools", Icons.Outlined.Explore),
            DrawerNavItem(NavRoute.FEEDBACK, "Student Questions", Icons.Outlined.Forum)
        )
        Role.STUDENT -> listOf(
            DrawerNavItem(NavRoute.DASHBOARD, "Dashboard", Icons.Outlined.Dashboard),
            DrawerNavItem(NavRoute.ISLAMIC_TOOLS, "Islamic Tools", Icons.Outlined.Explore),
            DrawerNavItem(NavRoute.LIVE_CLASSES, "Live Study & Chat", Icons.Outlined.VideoCall),
            DrawerNavItem(NavRoute.COURSES, "All Courses", Icons.Outlined.LocalLibrary),
            DrawerNavItem(NavRoute.PAYMENTS, "Payments", Icons.Outlined.AccountBalanceWallet),
            DrawerNavItem(NavRoute.ATTENDANCE, "Attendance", Icons.Outlined.CalendarToday),
            DrawerNavItem(NavRoute.FEEDBACK, "Teacher Feedback", Icons.Outlined.Forum)
        )
    }

    val staffItems = when (user.role) {
        Role.ADMIN -> listOf(
            DrawerNavItem(NavRoute.ADMIN_ADD_LESSON, "Add Lesson", Icons.Outlined.NoteAdd),
            DrawerNavItem(NavRoute.FEEDBACK, "Student Questions", Icons.Outlined.Forum),
            DrawerNavItem(NavRoute.COURSES, "Course Catalog", Icons.Outlined.LocalLibrary)
        )
        Role.TEACHER -> listOf(
            DrawerNavItem(NavRoute.COURSES, "Course Catalog", Icons.Outlined.LocalLibrary)
        )
        Role.STUDENT -> emptyList()
    }

    val sidebarContent: @Composable (showClose: Boolean) -> Unit = { showClose ->
        SidebarPanel(
            user = user,
            activeRoute = activeRoute,
            mainItems = mainItems,
            staffItems = staffItems,
            showClose = showClose,
            onClose = { scope.launch { drawerState.close() } },
            onSelect = { route ->
                onNavigate(route)
                scope.launch { drawerState.close() }
            },
            onLogout = {
                scope.launch { drawerState.close() }
                onLogout()
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasBg)
    ) {
        val isWide = maxWidth >= 900.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Surface(
                    color = SurfaceWhite,
                    modifier = Modifier
                        .width(256.dp)
                        .fillMaxHeight()
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f)) { sidebarContent(false) }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Hairline)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(CanvasBg)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 1200.dp)
                            .align(Alignment.TopCenter)
                            .padding(horizontal = 28.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (portalError != null) {
                            NoticeBannerView(
                                notice = NoticeBanner(portalError, isError = true),
                                onDismiss = onRetryError
                            )
                        }
                        if (notice != null) {
                            NoticeBannerView(notice = notice, onDismiss = onDismissNotice)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            content()
                        }
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = SurfaceWhite,
                        drawerContentColor = Ink,
                        modifier = Modifier.width(280.dp)
                    ) {
                        sidebarContent(true)
                    }
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CanvasBg)
                ) {
                    // Compact top bar mirroring original mobile header
                    Surface(
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, Hairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.safeDrawing)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Menu,
                                        contentDescription = "Open navigation menu",
                                        tint = Ink
                                    )
                                }
                                Text(
                                    text = activeRoute.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (user.role == Role.ADMIN || user.role == Role.TEACHER) OrangeWash else EmeraldWash,
                                border = BorderStroke(
                                    1.dp,
                                    if (user.role == Role.ADMIN || user.role == Role.TEACHER) OrangeBorder else Hairline
                                ),
                                modifier = Modifier.padding(end = 10.dp)
                            ) {
                                Text(
                                    text = when (user.role) {
                                        Role.ADMIN -> "ADMIN"
                                        Role.TEACHER -> "TEACHER"
                                        Role.STUDENT -> user.studentCode
                                    },
                                    fontFamily = IbmPlexMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = if (user.role == Role.ADMIN || user.role == Role.TEACHER) OrangeDeep else EmeraldBrand,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (portalError != null) {
                            Spacer(Modifier.height(4.dp))
                            NoticeBannerView(
                                notice = NoticeBanner(portalError, isError = true),
                                onDismiss = onRetryError
                            )
                        }
                        if (notice != null) {
                            Spacer(Modifier.height(4.dp))
                            NoticeBannerView(notice = notice, onDismiss = onDismissNotice)
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            content()
                        }
                    }

                    // Bottom NavigationBar for quick primary access on handheld devices
                    Surface(
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, Hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        NavigationBar(
                            containerColor = SurfaceWhite,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            val bottomBarItems = when (user.role) {
                                Role.ADMIN -> listOf(
                                    DrawerNavItem(NavRoute.DASHBOARD, "Home", Icons.Outlined.Dashboard),
                                    DrawerNavItem(NavRoute.ADMIN_ENROLLMENTS, "Approve", Icons.Outlined.HowToReg),
                                    DrawerNavItem(NavRoute.ADMIN_PAYMENTS, "Verify", Icons.Outlined.VerifiedUser),
                                    DrawerNavItem(NavRoute.LIVE_CLASSES, "Live", Icons.Outlined.VideoCall)
                                )
                                Role.TEACHER -> listOf(
                                    DrawerNavItem(NavRoute.DASHBOARD, "Home", Icons.Outlined.Dashboard),
                                    DrawerNavItem(NavRoute.LIVE_CLASSES, "Live", Icons.Outlined.VideoCall),
                                    DrawerNavItem(NavRoute.ATTENDANCE, "Attend", Icons.Outlined.CalendarToday),
                                    DrawerNavItem(NavRoute.ADMIN_ADD_LESSON, "Lesson", Icons.Outlined.NoteAdd)
                                )
                                Role.STUDENT -> listOf(
                                    DrawerNavItem(NavRoute.DASHBOARD, "Home", Icons.Outlined.Dashboard),
                                    DrawerNavItem(NavRoute.LIVE_CLASSES, "Live", Icons.Outlined.VideoCall),
                                    DrawerNavItem(NavRoute.ISLAMIC_TOOLS, "Tools", Icons.Outlined.Explore),
                                    DrawerNavItem(NavRoute.COURSES, "Courses", Icons.Outlined.LocalLibrary)
                                )
                            }
                            bottomBarItems.forEach { item ->
                                val isToolSubroute = activeRoute == NavRoute.PRAYER_TIMES ||
                                    activeRoute == NavRoute.QURAN ||
                                    activeRoute == NavRoute.QIBLA ||
                                    activeRoute == NavRoute.ISLAMIC_CALENDAR ||
                                    activeRoute == NavRoute.DUAS
                                val selected = activeRoute == item.route ||
                                    (activeRoute == NavRoute.CLASSROOM && item.route == NavRoute.DASHBOARD) ||
                                    (activeRoute == NavRoute.STUDY_ROOM && item.route == NavRoute.LIVE_CLASSES) ||
                                    (isToolSubroute && item.route == NavRoute.ISLAMIC_TOOLS)
                                val shortLabel = item.label
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { onNavigate(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = shortLabel,
                                            maxLines = 1,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldBrand,
                                        selectedTextColor = EmeraldBrand,
                                        indicatorColor = EmeraldWash,
                                        unselectedIconColor = InkMuted,
                                        unselectedTextColor = InkMuted
                                    ),
                                    modifier = Modifier.testTag("bottom_nav_${item.route.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarPanel(
    user: UserProfile,
    activeRoute: NavRoute,
    mainItems: List<DrawerNavItem>,
    staffItems: List<DrawerNavItem>,
    showClose: Boolean,
    onClose: () -> Unit,
    onSelect: (NavRoute) -> Unit,
    onLogout: () -> Unit
) {
    val initial = user.fullName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .navigationBarsPadding()
    ) {
        // Brand header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.clickable { onSelect(NavRoute.DASHBOARD) }
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = null,
                    tint = EmeraldBrand,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Twahirah",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink
                )
            }
            if (showClose) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close navigation menu",
                        tint = InkMuted
                    )
                }
            }
        }
        HorizontalDivider(color = Hairline)

        // User summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EmeraldBrand),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.headlineSmall,
                    color = SurfaceWhite
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = user.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${user.studentCode} · ${user.role.label}",
                    fontFamily = IbmPlexMonoFamily,
                    fontSize = 11.sp,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalDivider(color = Hairline)

        // Nav groups
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            mainItems.forEach { item ->
                val isActive = activeRoute == item.route ||
                    (activeRoute == NavRoute.CLASSROOM && item.route == NavRoute.DASHBOARD)
                SidebarRow(
                    item = item,
                    active = isActive,
                    onClick = { onSelect(item.route) }
                )
            }

            if (staffItems.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Hairline)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Staff Tools",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
                staffItems.forEach { item ->
                    SidebarRow(
                        item = item,
                        active = activeRoute == item.route,
                        onClick = { onSelect(item.route) }
                    )
                }
            }
        }

        HorizontalDivider(color = Hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onLogout)
                .background(Color.Transparent)
                .padding(horizontal = 12.dp, vertical = 12.dp)
                .testTag("sign_out_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Logout,
                contentDescription = null,
                tint = ErrorAccent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Sign Out",
                style = MaterialTheme.typography.labelLarge,
                color = ErrorAccent
            )
        }
        Spacer(Modifier.height(4.dp).background(ErrorBg.copy(alpha = 0f)))
    }
}

@Composable
private fun SidebarRow(
    item: DrawerNavItem,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) EmeraldWash else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag("drawer_nav_${item.route.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = if (active) EmeraldBrand else InkMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (active) EmeraldBrand else InkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
