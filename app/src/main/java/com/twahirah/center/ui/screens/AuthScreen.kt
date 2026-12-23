package com.twahirah.center.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.twahirah.center.R
import com.twahirah.center.auth.GoogleAuthResult
import com.twahirah.center.auth.attemptAutoGoogleSignIn
import com.twahirah.center.auth.onGoogleSignInClicked
import com.twahirah.center.model.Course
import com.twahirah.center.model.Role
import com.twahirah.center.model.SetupStatus
import com.twahirah.center.ui.NoticeBanner
import com.twahirah.center.ui.components.CourseThumbnail
import com.twahirah.center.ui.components.EmeraldPrimaryButton
import com.twahirah.center.ui.components.LabeledTextField
import com.twahirah.center.ui.components.NoticeBannerView
import com.twahirah.center.ui.components.PortalCard
import com.twahirah.center.ui.components.SegmentedControl
import com.twahirah.center.ui.components.SubtleSecondaryButton
import com.twahirah.center.ui.theme.AmiriFamily
import com.twahirah.center.ui.theme.CanvasBg
import com.twahirah.center.ui.theme.EmeraldBorder
import com.twahirah.center.ui.theme.EmeraldBrand
import com.twahirah.center.ui.theme.EmeraldHeroOverlay
import com.twahirah.center.ui.theme.EmeraldWash
import com.twahirah.center.ui.theme.FrauncesFamily
import com.twahirah.center.ui.theme.Hairline
import com.twahirah.center.ui.theme.IbmPlexMonoFamily
import com.twahirah.center.ui.theme.Ink
import com.twahirah.center.ui.theme.InkMuted
import com.twahirah.center.ui.theme.SurfaceWhite
import com.twahirah.center.util.Formatters

private enum class AuthTab { LOGIN, REGISTER, ADMIN_SETUP }

@Composable
fun AuthScreen(
    setupStatus: SetupStatus,
    courses: List<Course>,
    busy: Boolean,
    error: String?,
    shouldAttemptAutoSignIn: Boolean,
    onMarkAutoSignInAttempted: () -> Unit,
    onClearError: () -> Unit,
    onSetBusy: (Boolean) -> Unit,
    onSetError: (String?) -> Unit,
    onGoogleAuthSuccess: (GoogleAuthResult, Role) -> Unit,
    onLogin: (identifier: String, password: String, expectedRole: Role) -> Unit,
    onRegister: (fullName: String, phone: String, email: String, password: String) -> Unit,
    onClaimAdmin: (fullName: String, phone: String, email: String, password: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var selectedRole by remember { mutableStateOf(Role.STUDENT) }

    LaunchedEffect(shouldAttemptAutoSignIn) {
        if (shouldAttemptAutoSignIn) {
            onMarkAutoSignInAttempted()
            attemptAutoGoogleSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { res -> onGoogleAuthSuccess(res, Role.STUDENT) },
                onUnauthenticated = {}
            )
        }
    }

    var tab by remember { mutableStateOf(AuthTab.LOGIN) }
    var showCatalog by remember { mutableStateOf(false) }

    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }

    if (showCatalog) {
        BackHandler { showCatalog = false }
        PublicCatalogScreen(
            courses = courses,
            onBackToAuth = { showCatalog = false },
            onStartRegister = {
                showCatalog = false
                tab = AuthTab.REGISTER
                onClearError()
            }
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 840.dp

        val formContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isWide) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = EmeraldBrand,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Ink
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    TextButton(
                        onClick = { showCatalog = true },
                        modifier = Modifier.testTag("browse_courses_public_button")
                    ) {
                        Text(
                            text = "Browse Courses",
                            style = MaterialTheme.typography.labelLarge,
                            color = InkMuted
                        )
                    }
                }

                // Compact editorial hero banner on phones
                if (!isWide) {
                    AuthHeroCard(courseCount = courses.size, compact = true)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = when (tab) {
                            AuthTab.LOGIN -> when (selectedRole) {
                                Role.STUDENT -> "Student Learning Portal"
                                Role.TEACHER -> "Teacher Sign In"
                                Role.ADMIN -> "Administrator Sign In"
                            }
                            AuthTab.REGISTER -> "Student Registration"
                            AuthTab.ADMIN_SETUP -> "Initial Admin Setup"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ink
                    )
                    Text(
                        text = when (tab) {
                            AuthTab.LOGIN -> when (selectedRole) {
                                Role.STUDENT -> "Sign in with Google, your phone number, or email to continue your studies."
                                Role.TEACHER -> "Sign in with your assigned Teacher account to lead live classes and mark attendance."
                                Role.ADMIN -> "Authorized center administrators sign in with Google or admin passcode."
                            }
                            AuthTab.REGISTER -> "Create your student account to receive your Student ID and start learning."
                            AuthTab.ADMIN_SETUP -> "Set up the first administrator account for Twahirah Islamic Center."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }

                // Role selector before signing in
                if (tab != AuthTab.ADMIN_SETUP) {
                    val roleOptions = listOf(Role.STUDENT, Role.TEACHER, Role.ADMIN)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Sign in as",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted
                        )
                        SegmentedControl(
                            options = roleOptions.map { it.label },
                            selectedIndex = roleOptions.indexOf(selectedRole).coerceAtLeast(0),
                            onSelect = { idx ->
                                selectedRole = roleOptions[idx]
                                if (selectedRole != Role.STUDENT && tab == AuthTab.REGISTER) {
                                    tab = AuthTab.LOGIN
                                }
                                onClearError()
                            }
                        )
                    }
                }

                val tabs = buildList {
                    add(AuthTab.LOGIN to "Sign In")
                    if (selectedRole == Role.STUDENT) {
                        add(AuthTab.REGISTER to "Register")
                    }
                    if (setupStatus.adminSetupRequired) {
                        add(AuthTab.ADMIN_SETUP to "Setup")
                    }
                }
                if (tabs.size > 1) {
                    val selectedIdx = tabs.indexOfFirst { it.first == tab }.coerceAtLeast(0)
                    SegmentedControl(
                        options = tabs.map { it.second },
                        selectedIndex = selectedIdx,
                        onSelect = { idx ->
                            tab = tabs[idx].first
                            onClearError()
                        }
                    )
                }

                if (error != null) {
                    NoticeBannerView(
                        notice = NoticeBanner(error, isError = true),
                        onDismiss = onClearError
                    )
                }

                if (tab == AuthTab.LOGIN || tab == AuthTab.REGISTER) {
                    GoogleSignInButton(
                        text = if (tab == AuthTab.LOGIN) "Continue with Google" else "Sign up with Google",
                        loading = busy,
                        enabled = !busy,
                        onClick = {
                            onClearError()
                            onSetBusy(true)
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onAuthSuccess = { result ->
                                    onGoogleAuthSuccess(result, selectedRole)
                                },
                                onAuthError = { msg ->
                                    onSetError(msg)
                                },
                                onAuthCancelled = {
                                    onSetBusy(false)
                                }
                            )
                        }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Hairline)
                        Text(
                            text = if (tab == AuthTab.LOGIN) "or sign in with phone or email" else "or register with phone",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = Hairline)
                    }
                }

                if (tab == AuthTab.LOGIN) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        LabeledTextField(
                            label = "Phone Number or Email",
                            value = identifier,
                            onValueChange = { identifier = it },
                            placeholder = "+256700123456",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            testTag = "login_identifier_input"
                        )
                        LabeledTextField(
                            label = "Password",
                            value = password,
                            onValueChange = { password = it },
                            placeholder = "Enter your password",
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = InkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            },
                            testTag = "login_password_input"
                        )
                        Spacer(Modifier.height(4.dp))
                        EmeraldPrimaryButton(
                            text = if (busy) "Signing in..." else "Sign In as ${selectedRole.label}",
                            enabled = !busy,
                            onClick = { onLogin(identifier, password, selectedRole) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "login_submit_button"
                        )
                        if (setupStatus.adminSetupRequired) {
                            HorizontalDivider(color = Hairline)
                            SubtleSecondaryButton(
                                text = "First-time setup: claim admin account",
                                onClick = {
                                    tab = AuthTab.ADMIN_SETUP
                                    onClearError()
                                },
                                tint = EmeraldBrand,
                                backgroundColor = EmeraldWash,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "claim_admin_shortcut_button",
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Shield,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (tab == AuthTab.ADMIN_SETUP) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = EmeraldWash,
                                border = BorderStroke(1.dp, EmeraldBorder)
                            ) {
                                Text(
                                    text = "No administrator has been configured yet. Create the center admin account below; this one-time form locks automatically afterward.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        LabeledTextField(
                            label = "Full Name",
                            value = fullName,
                            onValueChange = { fullName = it },
                            placeholder = "e.g. Mariam Namulondo",
                            testTag = "register_name_input"
                        )
                        LabeledTextField(
                            label = "Mobile Money / Phone Number",
                            value = phone,
                            onValueChange = { phone = it },
                            placeholder = "+256700123456",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            testTag = "register_phone_input"
                        )
                        LabeledTextField(
                            label = "Email",
                            optionalHint = "(Optional)",
                            value = email,
                            onValueChange = { email = it },
                            placeholder = "student@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            testTag = "register_email_input"
                        )
                        LabeledTextField(
                            label = "Password",
                            value = regPassword,
                            onValueChange = { regPassword = it },
                            placeholder = if (tab == AuthTab.ADMIN_SETUP) "Minimum 8 characters" else "Minimum 6 characters",
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            testTag = "register_password_input"
                        )
                        Spacer(Modifier.height(4.dp))
                        EmeraldPrimaryButton(
                            text = when {
                                busy -> "Saving..."
                                tab == AuthTab.ADMIN_SETUP -> "Create Administrator Account"
                                else -> "Register & Start Learning"
                            },
                            enabled = !busy,
                            onClick = {
                                if (tab == AuthTab.ADMIN_SETUP) {
                                    onClaimAdmin(fullName, phone, email, regPassword)
                                } else {
                                    onRegister(fullName, phone, email, regPassword)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "register_submit_button"
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Twahirah Islamic Center · Academic Portal",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .background(Ink)
                ) {
                    AuthHeroCard(
                        courseCount = courses.size,
                        compact = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(SurfaceWhite)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    formContent()
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceWhite)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                formContent()
            }
        }
    }
}

@Composable
private fun GoogleSignInButton(
    text: String,
    loading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, Hairline),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("google_sign_in_button")
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = EmeraldBrand
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_google_logo),
                    contentDescription = "Google logo",
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (loading) "Connecting to Google..." else text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Ink
            )
        }
    }
}

@Composable
private fun AuthHeroCard(
    courseCount: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = if (compact) RoundedCornerShape(16.dp) else RoundedCornerShape(0.dp)
    Surface(
        shape = shape,
        color = Ink,
        modifier = modifier
            .fillMaxWidth()
            .then(if (compact) Modifier.height(210.dp) else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_courtyard),
                contentDescription = "Sunlit limestone courtyard at Twahirah Islamic Center",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                EmeraldHeroOverlay.copy(alpha = 0.35f),
                                EmeraldHeroOverlay.copy(alpha = 0.55f),
                                EmeraldHeroOverlay.copy(alpha = 0.90f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (compact) 20.dp else 44.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (!compact) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = SurfaceWhite,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = stringResource(R.string.center_full_name),
                            fontFamily = FrauncesFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = SurfaceWhite
                        )
                    }
                } else {
                    Spacer(Modifier.height(1.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 14.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = stringResource(R.string.auth_arabic_quote),
                            fontFamily = AmiriFamily,
                            fontSize = if (compact) 18.sp else 24.sp,
                            color = SurfaceWhite.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Start
                        )
                    }
                    Text(
                        text = stringResource(R.string.auth_hero_title),
                        fontFamily = FrauncesFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (compact) 20.sp else 38.sp,
                        lineHeight = if (compact) 25.sp else 44.sp,
                        color = SurfaceWhite
                    )
                    if (!compact) {
                        Text(
                            text = stringResource(R.string.auth_hero_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = SurfaceWhite.copy(alpha = 0.85f)
                        )
                    }
                    Text(
                        text = "$courseCount Programmes · Zoom & WhatsApp · Wakiso, Uganda",
                        fontFamily = IbmPlexMonoFamily,
                        fontSize = 11.sp,
                        color = SurfaceWhite.copy(alpha = 0.82f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicCatalogScreen(
    courses: List<Course>,
    onBackToAuth: () -> Unit,
    onStartRegister: () -> Unit
) {
    Scaffold(
        containerColor = CanvasBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = SurfaceWhite,
                border = BorderStroke(1.dp, Hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.center_full_name),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Ink,
                        modifier = Modifier.clickable(onClick = onBackToAuth)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onBackToAuth) {
                            Text("Sign In", color = InkMuted)
                        }
                        EmeraldPrimaryButton(
                            text = "Join",
                            onClick = onStartRegister,
                            testTag = "catalog_create_account_button"
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Structured Islamic learning for every stage",
                        style = MaterialTheme.typography.headlineLarge,
                        color = Ink
                    )
                    Text(
                        text = "Explore our current term courses. Register as a student to access lessons, attend live halaqahs, and submit Mobile Money tuition directly inside the portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
            }
            items(courses, key = { it.id }) { course ->
                PortalCard(contentPadding = PaddingValues(0.dp)) {
                    CourseThumbnail(
                        imageKey = course.imageKey,
                        contentDescription = course.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    )
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${course.category} · ${course.level} · ${course.durationWeeks} weeks",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                        Text(
                            text = course.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Ink
                        )
                        Text(
                            text = course.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkMuted
                        )
                        HorizontalDivider(color = Hairline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = course.instructorName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Ink
                                )
                                Text(
                                    text = Formatters.formatUgxMonthly(course.feeUgx),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = EmeraldBrand
                                )
                            }
                            SubtleSecondaryButton(
                                text = "Enroll",
                                onClick = onStartRegister,
                                tint = EmeraldBrand,
                                backgroundColor = EmeraldWash,
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
