package com.ridecomp.feature.settings.ui

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ridecomp.core.config.StravaConfig
import com.ridecomp.core.usecase.StartStravaAuthUseCase
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ridecomp.core.model.SpoofDeviceInfo
import com.ridecomp.core.model.SpoofDevices
import com.ridecomp.core.model.StravaStatus
import com.ridecomp.core.usecase.StravaAuthRedirect
import com.ridecomp.feature.settings.R
import com.ridecomp.feature.settings.viewmodel.StravaEffect
import com.ridecomp.feature.settings.viewmodel.StravaMessage
import com.ridecomp.feature.settings.viewmodel.StravaUiEvent
import com.ridecomp.feature.settings.viewmodel.StravaUiState
import com.ridecomp.feature.settings.viewmodel.StravaViewModel
import com.ridecomp.ui.R as UiR
import com.ridecomp.ui.component.AlertBanner
import com.ridecomp.ui.component.AlertSeverity
import com.ridecomp.ui.component.BannerAction
import com.ridecomp.ui.component.BigButton
import com.ridecomp.ui.component.BigButtonStyle
import com.ridecomp.ui.component.CardTone
import com.ridecomp.ui.component.ConfirmDialog
import com.ridecomp.ui.component.IconTile
import com.ridecomp.ui.component.ListCard
import com.ridecomp.ui.component.ListCardRow
import com.ridecomp.ui.component.RideCompCard
import com.ridecomp.ui.component.ScreenScaffold
import com.ridecomp.ui.component.SwitchRow
import com.ridecomp.ui.preview.RideCompPreview
import com.ridecomp.ui.preview.ThemePreviews
import com.ridecomp.ui.theme.BrandColors
import com.ridecomp.ui.theme.RideCompDimens
import com.ridecomp.ui.theme.RideCompTheme
import com.ridecomp.ui.udf.ObserveEffects
import org.koin.androidx.compose.koinViewModel

/** Strava connection (Phase 5). [redirect] is the OAuth reply the app received, handled once. */
@Composable
fun StravaRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    redirect: StravaAuthRedirect? = null,
    onRedirectHandled: () -> Unit = {},
    viewModel: StravaViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showWebLogin by remember { mutableStateOf(false) }

    ObserveEffects(viewModel.effects) { effect ->
        when (effect) {
            is StravaEffect.OpenUrl -> showWebLogin = true
        }
    }
    LaunchedEffect(redirect) {
        redirect?.let {
            viewModel.onEvent(StravaUiEvent.Redirect(it))
            onRedirectHandled()
        }
    }
    if (showWebLogin) {
        StravaWebLoginDialog(
            onDismiss = { showWebLogin = false },
            onCookieCaptured = { cookie ->
                showWebLogin = false
                viewModel.onEvent(
                    StravaUiEvent.Redirect(
                        StravaAuthRedirect(
                            code = cookie,
                            state = StartStravaAuthUseCase.WEB_SESSION_STATE,
                            scope = StravaConfig.SCOPE,
                            error = null,
                        ),
                    ),
                )
            },
        )
    }
    StravaScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        modifier = modifier,
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun StravaWebLoginDialog(
    onDismiss: () -> Unit,
    onCookieCaptured: (String) -> Unit,
) {
    var isLoading by remember { mutableStateOf(true) }
    var captured by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = RideCompDimens.screenPaddingHorizontal,
                            vertical = RideCompDimens.spacingSm,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Login Strava WebSession",
                        style = RideCompTheme.typography.title,
                        color = RideCompTheme.colors.textPrimary,
                    )
                    Row {
                        TextButton(
                            onClick = {
                                val cookies = CookieManager.getInstance().getCookie("https://www.strava.com")
                                if (!cookies.isNullOrBlank() && cookies.contains("_strava4_session")) {
                                    captured = true
                                    CookieManager.getInstance().flush()
                                    onCookieCaptured(cookies)
                                }
                            },
                        ) {
                            Text("Simpan Sesi")
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Tutup")
                        }
                    }
                }
                if (isLoading) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            val cookieManager = CookieManager.getInstance()
                            cookieManager.setAcceptCookie(true)
                            cookieManager.setAcceptThirdPartyCookies(this, true)
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.userAgentString =
                                "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    if (captured || url == null) return
                                    if (url.contains("strava.com/dashboard") || url.contains("strava.com/athlete")) {
                                        val cookies = cookieManager.getCookie("https://www.strava.com")
                                        if (!cookies.isNullOrBlank() && cookies.contains("_strava4_session")) {
                                            captured = true
                                            cookieManager.flush()
                                            onCookieCaptured(cookies)
                                        }
                                    }
                                }
                            }
                            loadUrl("https://www.strava.com/login")
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun StravaScreen(
    state: StravaUiState,
    onEvent: (StravaUiEvent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = stringResource(R.string.strava_connect_title),
        subtitle = stringResource(R.string.strava_connect_subtitle),
        onBack = onBack,
        backLabel = stringResource(R.string.strava_back),
        banner = state.message?.let { message ->
            { MessageBanner(message, onShown = { onEvent(StravaUiEvent.MessageShown) }) }
        },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(
                    start = RideCompDimens.screenPaddingHorizontal,
                    end = RideCompDimens.screenPaddingHorizontal,
                    bottom = RideCompDimens.screenPaddingBottom,
                ),
            verticalArrangement = Arrangement.spacedBy(RideCompDimens.blockGap),
        ) {
            val status = state.status
            when (status) {
                null -> Unit
                StravaStatus.Unavailable -> UnavailableCard()
                StravaStatus.NotConnected -> ConnectCard(state, onEvent)
                is StravaStatus.Connected -> ConnectedCard(status, onEvent)
            }
            SpoofDeviceSection(
                selectedDeviceId = state.spoofDeviceId,
                onSelect = { onEvent(StravaUiEvent.SetSpoofDevice(it)) },
            )
            if (status is StravaStatus.NotConnected || status is StravaStatus.Connected) PoweredByStrava()
        }
    }
}

/** This build has no Strava app configured (D-82). */
@Composable
private fun UnavailableCard() {
    RideCompCard {
        Text(
            text = stringResource(R.string.strava_unavailable),
            style = RideCompTheme.typography.body,
            color = RideCompTheme.colors.textSecondary,
        )
    }
}

/** Not linked yet: what linking gives, then one button. */
@Composable
private fun ConnectCard(state: StravaUiState, onEvent: (StravaUiEvent) -> Unit) {
    val colors = RideCompTheme.colors
    RideCompCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = RideCompDimens.spacingS),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RideCompDimens.spacingSm),
        ) {
            LinkVisual()
            Text(
                text = stringResource(R.string.strava_hero_title),
                style = RideCompTheme.typography.title,
                color = colors.textPrimary,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.strava_hero_text),
                style = RideCompTheme.typography.body,
                color = colors.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
    ListCard {
        Benefit(UiR.drawable.ic_upload, R.string.strava_benefit_tap_title, R.string.strava_benefit_tap_text)
        Benefit(UiR.drawable.ic_play, R.string.strava_benefit_auto_title, R.string.strava_benefit_auto_text)
        Benefit(
            UiR.drawable.ic_check,
            R.string.strava_benefit_private_title,
            R.string.strava_benefit_private_text,
            tint = colors.ok,
            hasDivider = false,
        )
    }
    ConnectWithStravaButton(isEnabled = !state.isWorking, onClick = { onEvent(StravaUiEvent.Connect) })
    Text(
        text = stringResource(R.string.strava_connect_hint),
        style = RideCompTheme.typography.caption,
        color = colors.textTertiary,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

/**
 * Strava's own "Connect with Strava" button (brand guidelines 1.1): the official artwork at its 48 dp
 * height, never redrawn or stretched; the touch area around it keeps the 56 dp minimum (UI-07).
 */
@Composable
private fun ConnectWithStravaButton(isEnabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(R.string.strava_connect)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = RideCompDimens.touchTargetMin)
            .clickable(enabled = isEnabled, role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label }
            .alpha(if (isEnabled) 1f else DISABLED_ALPHA),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(UiR.drawable.btn_strava_connect_orange),
            contentDescription = null,
            modifier = Modifier.height(RideCompDimens.stravaButtonHeight),
            contentScale = ContentScale.FillHeight,
        )
    }
}

/** "Powered by Strava" (brand guidelines 1.2), apart from and smaller than RideComp's own name. */
@Composable
private fun PoweredByStrava() {
    // The white logo on the dark theme, the black one on the light theme (T11.10).
    val logo = if (RideCompTheme.colors.isDark) {
        UiR.drawable.logo_powered_by_strava_white
    } else {
        UiR.drawable.logo_powered_by_strava_black
    }
    Image(
        painter = painterResource(logo),
        contentDescription = stringResource(R.string.strava_powered_by),
        modifier = Modifier
            .fillMaxWidth()
            .height(RideCompDimens.poweredByHeight),
    )
}

private const val DISABLED_ALPHA = 0.5f

/** RideComp, three dots, Strava: the two apps being linked. */
@Composable
private fun LinkVisual() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingS),
        // Decorative: the title below says what happens.
        modifier = Modifier.clearAndSetSemantics {},
    ) {
        LinkBadge(UiR.drawable.ic_nav_ride, RideCompTheme.colors.accentTint, RideCompTheme.colors.accent)
        repeat(LINK_DOTS) {
            Box(
                modifier = Modifier
                    .size(RideCompDimens.linkDotSize)
                    .clip(CircleShape)
                    .background(RideCompTheme.colors.textTertiary),
            )
        }
        LinkBadge(UiR.drawable.ic_upload, BrandColors.StravaOrange, BrandColors.OnStravaOrange)
    }
}

@Composable
private fun LinkBadge(@DrawableRes iconRes: Int, background: Color, tint: Color) {
    Box(
        modifier = Modifier
            .size(RideCompDimens.linkBadgeSize)
            .clip(RoundedCornerShape(RideCompDimens.cornerRadiusCard))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(RideCompDimens.iconSize),
        )
    }
}

@Composable
private fun Benefit(
    @DrawableRes iconRes: Int,
    @StringRes titleRes: Int,
    @StringRes textRes: Int,
    tint: Color = RideCompTheme.colors.accent,
    hasDivider: Boolean = true,
) {
    ListCardRow(
        title = stringResource(titleRes),
        subtitle = stringResource(textRes),
        hasDivider = hasDivider,
        leading = { IconTile(iconRes, tint = tint) },
    )
}

private const val LINK_DOTS = 3

/** Linked: who, auto-upload, and a quiet way out. */
@Composable
private fun ConnectedCard(status: StravaStatus.Connected, onEvent: (StravaUiEvent) -> Unit) {
    val colors = RideCompTheme.colors
    val name = status.athleteName ?: stringResource(R.string.strava_connected)
    RideCompCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingSm),
        ) {
            Box(
                modifier = Modifier
                    .size(RideCompDimens.avatarSizeLarge)
                    .clip(CircleShape)
                    .background(BrandColors.StravaOrange),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = name.initials(),
                    style = RideCompTheme.typography.cardTitle,
                    color = BrandColors.OnStravaOrange,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = RideCompTheme.typography.cardTitle, color = colors.textPrimary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RideCompDimens.spacingXs),
                ) {
                    Box(
                        modifier = Modifier
                            .size(RideCompDimens.linkDotSize)
                            .clip(CircleShape)
                            .background(colors.ok),
                    )
                    Text(
                        text = stringResource(R.string.strava_connected),
                        style = RideCompTheme.typography.caption,
                        color = colors.ok,
                    )
                }
            }
        }
    }
    ListCard {
        SwitchRow(
            label = stringResource(R.string.strava_auto_upload),
            description = stringResource(R.string.strava_auto_upload_hint),
            isChecked = status.isAutoUpload,
            onCheckedChange = { onEvent(StravaUiEvent.SetAutoUpload(it)) },
        )
    }
    Text(
        text = stringResource(R.string.strava_connected_hint),
        style = RideCompTheme.typography.caption,
        color = colors.textTertiary,
    )
    var isConfirmShown by rememberSaveable { mutableStateOf(false) }
    BigButton(
        text = stringResource(R.string.strava_disconnect),
        onClick = { isConfirmShown = true },
        style = BigButtonStyle.TEXT_DANGER,
    )
    if (isConfirmShown) {
        ConfirmDialog(
            title = stringResource(R.string.strava_disconnect_title),
            message = stringResource(R.string.strava_disconnect_message),
            confirmLabel = stringResource(R.string.strava_disconnect),
            dismissLabel = stringResource(R.string.strava_cancel),
            onConfirm = {
                isConfirmShown = false
                onEvent(StravaUiEvent.Disconnect)
            },
            onDismiss = { isConfirmShown = false },
        )
    }
}

/** Dummy device selector for FIT/GPX export and Strava uploads (FakeStrava device catalog). */
@Composable
private fun SpoofDeviceSection(selectedDeviceId: String, onSelect: (String) -> Unit) {
    var isPickerOpen by rememberSaveable { mutableStateOf(false) }
    val resolved = remember(selectedDeviceId) { SpoofDevices.resolve(selectedDeviceId) }
    val subtitle = if (resolved.isSpoofed) {
        stringResource(R.string.strava_spoof_device_summary, resolved.gpxCreatorName, resolved.productId)
    } else {
        stringResource(R.string.strava_spoof_device_original)
    }
    ListCard {
        ListCardRow(
            title = stringResource(R.string.strava_spoof_device_title),
            subtitle = subtitle,
            value = stringResource(R.string.strava_spoof_device_change),
            onClick = { isPickerOpen = true },
            hasDivider = false,
        )
    }
    if (isPickerOpen) {
        SpoofDevicePickerDialog(
            selectedDeviceId = selectedDeviceId,
            onSelect = {
                isPickerOpen = false
                onSelect(it)
            },
            onDismiss = { isPickerOpen = false },
        )
    }
}

@Composable
private fun SpoofDevicePickerDialog(
    selectedDeviceId: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedOption = remember(selectedDeviceId) { SpoofDevices.findOption(selectedDeviceId) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(RideCompDimens.spacingM),
            shape = RoundedCornerShape(RideCompDimens.cornerRadiusCard),
            color = RideCompTheme.colors.bg,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = RideCompDimens.screenPaddingHorizontal,
                            vertical = RideCompDimens.spacingSm,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.strava_spoof_device_dialog_title),
                        style = RideCompTheme.typography.title,
                        color = RideCompTheme.colors.textPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.strava_cancel))
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = RideCompDimens.screenPaddingHorizontal),
                    verticalArrangement = Arrangement.spacedBy(RideCompDimens.cardGap),
                ) {
                    items(SpoofDevices.ALL, key = { it.id }) { device ->
                        SpoofDeviceOptionCard(
                            device = device,
                            isSelected = device.id == selectedOption.id,
                            onClick = { onSelect(device.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpoofDeviceOptionCard(
    device: SpoofDeviceInfo,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = RideCompTheme.colors
    val metaText = when {
        device.id == SpoofDevices.ID_AUTO -> stringResource(R.string.strava_spoof_device_auto_meta)
        !device.isSpoofed -> stringResource(R.string.strava_spoof_device_original_meta)
        else -> stringResource(
            R.string.strava_spoof_device_meta,
            device.category,
            device.manufacturerId,
            device.productId,
        )
    }
    RideCompCard(
        tone = if (isSelected) CardTone.ACCENT else CardTone.NORMAL,
        onClick = onClick,
    ) {
        Text(
            text = device.displayLabel,
            style = RideCompTheme.typography.bodyStrong,
            color = colors.textPrimary,
        )
        Text(
            text = metaText,
            style = RideCompTheme.typography.caption,
            color = if (isSelected) colors.accent else colors.textSecondary,
        )
    }
}

/** "Wahyu Rama" → "WR". */
private fun String.initials(): String =
    split(" ").filter { it.isNotBlank() }.take(MAX_INITIALS).joinToString("") { it.first().uppercase() }

private const val MAX_INITIALS = 2

@Composable
private fun MessageBanner(message: StravaMessage, onShown: () -> Unit) {
    val (textRes, severity) = when (message) {
        StravaMessage.CONNECTED -> R.string.strava_message_connected to AlertSeverity.OK
        StravaMessage.DENIED -> R.string.strava_message_denied to AlertSeverity.WARN
        StravaMessage.MISSING_SCOPE -> R.string.strava_message_scope to AlertSeverity.WARN
        StravaMessage.OFFLINE -> R.string.strava_message_offline to AlertSeverity.WARN
        StravaMessage.REJECTED -> R.string.strava_message_rejected to AlertSeverity.DANGER
        StravaMessage.FAILED -> R.string.strava_message_failed to AlertSeverity.DANGER
        StravaMessage.NO_BROWSER -> R.string.strava_message_no_browser to AlertSeverity.WARN
        StravaMessage.DISCONNECTED -> R.string.strava_message_disconnected to AlertSeverity.OK
        StravaMessage.DISCONNECTED_LOCALLY -> R.string.strava_message_disconnected_locally to AlertSeverity.WARN
    }
    AlertBanner(
        message = stringResource(textRes),
        severity = severity,
        actions = listOf(BannerAction(stringResource(R.string.strava_ok), onShown)),
    )
}

@ThemePreviews
@Composable
private fun StravaSetupPreview() {
    RideCompPreview {
        StravaScreen(
            state = StravaUiState(status = StravaStatus.NotConnected),
            onEvent = {},
            onBack = {},
        )
    }
}

@ThemePreviews
@Composable
private fun StravaConnectedPreview() {
    RideCompPreview {
        StravaScreen(
            state = StravaUiState(status = StravaStatus.Connected("Rider")),
            onEvent = {},
            onBack = {},
        )
    }
}
