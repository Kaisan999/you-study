package com.ka17aan.youstudy

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.ka17aan.youstudy.data.StudyRepository
import java.util.Locale

class BlockedShieldActivity : ComponentActivity() {

    private var blockedPkgState = mutableStateOf("")
    private var blockedAppNameState = mutableStateOf("This app")
    private var isShortsOnlyState = mutableStateOf(false)
    private var wasPipState = mutableStateOf(false)
    private var reasonTypeState = mutableStateOf("app")

    private val bgObsidian = Color(0xFF0B0B0C)
    private val surfaceObsidian = Color(0xFF141416)
    private val elevatedObsidian = Color(0xFF1D1D21)
    private val borderHairline = Color(0xFF2B2B30)
    private val textPrimary = Color(0xFFF5F5F7)
    private val textSecondary = Color(0xFF9898A0)
    private val calmAmber = Color(0xFFE07A2F)
    private val calmSage = Color(0xFF5E9E5E)
    private val calmRed = Color(0xFFB44C47)

    private fun readIntentData(intent: Intent?) {
        if (intent == null) return
        blockedPkgState.value = intent.getStringExtra("blocked_pkg") ?: ""
        blockedAppNameState.value = intent.getStringExtra("blocked_app_name")?.takeIf { it.isNotBlank() } ?: "This app"
        isShortsOnlyState.value = intent.getBooleanExtra("is_shorts_only", false)
        wasPipState.value = intent.getBooleanExtra("was_pip", false)
        reasonTypeState.value = intent.getStringExtra("reason_type") ?: "app"
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readIntentData(intent)
    }

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }

        readIntentData(intent)

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = false
        controller.isAppearanceLightNavigationBars = false

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isShortsOnlyState.value) {
                    dismissSheetOnly()
                } else {
                    returnToFocus()
                }
            }
        })

        setContent {
            val blockedPkg = blockedPkgState.value
            val blockedAppName = blockedAppNameState.value
            val isShortsOnly = isShortsOnlyState.value
            val wasPip = wasPipState.value
            val reasonType = reasonTypeState.value
            val appIconBitmap = remember(blockedPkg) { loadAppIconBitmap(blockedPkg) }

            LaunchedEffect(isShortsOnly) {
                if (isShortsOnly) {
                    window.statusBarColor = android.graphics.Color.TRANSPARENT
                    window.navigationBarColor = android.graphics.Color.TRANSPARENT
                } else {
                    window.statusBarColor = android.graphics.Color.parseColor("#0B0B0C")
                    window.navigationBarColor = android.graphics.Color.parseColor("#0B0B0C")
                }
            }

            val remSec = StudyRepository.remainingSeconds
            val hrs = remSec / 3600
            val mins = (remSec % 3600) / 60
            val secs = remSec % 60
            val timeStr = if (hrs > 0) {
                String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            } else {
                String.format(Locale.US, "%02d:%02d", mins, secs)
            }

            if (isShortsOnly) {
                // Translucent Bottom Sheet mode for Shorts / Reels / Spotlight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.58f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { dismissSheetOnly() }
                ) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                        color = surfaceObsidian,
                        border = BorderStroke(1.dp, borderHairline),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 22.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Drag handle
                            Box(
                                modifier = Modifier
                                    .width(40.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(borderHairline)
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Surface(
                                        shape = CircleShape,
                                        color = elevatedObsidian,
                                        border = BorderStroke(1.dp, borderHairline),
                                        modifier = Modifier.size(54.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (appIconBitmap != null) {
                                                Image(
                                                    bitmap = appIconBitmap.asImageBitmap(),
                                                    contentDescription = blockedAppName,
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Rounded.Shield,
                                                    contentDescription = null,
                                                    tint = textSecondary,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = calmAmber,
                                        border = BorderStroke(2.dp, surfaceObsidian),
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.PauseCircle,
                                                contentDescription = "Paused",
                                                tint = bgObsidian,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = elevatedObsidian,
                                        border = BorderStroke(1.dp, borderHairline)
                                    ) {
                                        Text(
                                            text = "SHORTS / REELS ONLY",
                                            color = calmAmber,
                                            fontSize = 10.sp,
                                            letterSpacing = 0.7.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "$blockedAppName blocked",
                                        color = textPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = elevatedObsidian,
                                border = BorderStroke(1.dp, borderHairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                                    Text(
                                        text = "Video paused. Only short-form feeds are blocked — full lectures and normal app use stay allowed.",
                                        color = textSecondary,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                    if (StudyRepository.isSessionActive) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = calmSage,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${StudyRepository.activeFocusSubject} • $timeStr remaining",
                                                color = calmSage,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Button(
                                onClick = { dismissSheetOnly() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = textPrimary,
                                    contentColor = bgObsidian
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "Got it, Back to Feed",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { returnToFocus() },
                                border = BorderStroke(1.dp, borderHairline),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = textPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                            ) {
                                Text(
                                    text = "Return to Study",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "${StudyRepository.pickupsBlocked} distractions blocked • Developed by Ka17aan Apps",
                                color = Color(0xFF6E7681),
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            } else {
                // Full-screen opaque instant Shield for apps / split screen / popup / uninstall / adult content
                val headlineText = when {
                    reasonType == "uninstall" -> "Cannot uninstall ApexStudy\nUninstall Protection is ON"
                    reasonType == "split_screen" -> "Split screen is blocked\nfor $blockedAppName"
                    reasonType == "floating" || wasPip -> "Popup window blocked\nfor $blockedAppName"
                    reasonType == "adult" -> "Adult content blocked\nStay focused"
                    reasonType == "yt_study" -> "Blocked by\nYouTube Study Mode"
                    else -> "$blockedAppName is blocked\nduring deep focus"
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(bgObsidian)
                        .padding(horizontal = 24.dp, vertical = 32.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_you_study_logo),
                            contentDescription = "ApexStudy",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ApexStudy Shield",
                            color = textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = surfaceObsidian,
                        border = BorderStroke(1.dp, borderHairline),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Surface(
                                    shape = CircleShape,
                                    color = elevatedObsidian,
                                    border = BorderStroke(1.dp, borderHairline),
                                    modifier = Modifier.size(82.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (appIconBitmap != null) {
                                            Image(
                                                bitmap = appIconBitmap.asImageBitmap(),
                                                contentDescription = blockedAppName,
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .clip(CircleShape)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = textSecondary,
                                                modifier = Modifier.size(40.dp)
                                            )
                                        }
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = calmRed,
                                    border = BorderStroke(2.dp, surfaceObsidian),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Block,
                                            contentDescription = "Blocked",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = headlineText,
                                color = textPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                lineHeight = 26.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = when (reasonType) {
                                    "uninstall" -> "Disable Uninstall Protection inside ApexStudy Blocks settings when you intentionally want to remove the app."
                                    "split_screen" -> "You cannot use blocked apps in split screen during your focus session."
                                    "floating" -> "You cannot use blocked apps in a floating or PiP window during focus."
                                    "adult" -> "Offline 18+ filter is active to protect your focus."
                                    "yt_study" -> "Only educational lectures and study videos are allowed while YouTube Study Mode is ON."
                                    else -> "Stay locked in. Your focus session protects your study time."
                                },
                                color = textSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 18.sp
                            )

                            if (StudyRepository.isSessionActive) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = elevatedObsidian,
                                    border = BorderStroke(1.dp, borderHairline)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = calmAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${StudyRepository.activeFocusSubject} • $timeStr remaining",
                                            color = calmAmber,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "${StudyRepository.pickupsBlocked} distractions blocked total",
                                color = calmSage,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(
                            onClick = { returnToFocus() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = textPrimary,
                                contentColor = bgObsidian
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Return to Focus Session",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Developed by Ka17aan Apps",
                            color = Color(0xFF6E7681),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }

    private fun dismissSheetOnly() {
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    private fun returnToFocus() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION
            )
            putExtra("blocked_redirect", true)
        }
        startActivity(intent)
        finish()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        }
    }

    private fun loadAppIconBitmap(pkg: String): Bitmap? {
        if (pkg.isBlank()) return null
        return try {
            val drawable: Drawable = packageManager.getApplicationIcon(pkg)
            val w = drawable.intrinsicWidth.coerceAtLeast(128)
            val h = drawable.intrinsicHeight.coerceAtLeast(128)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bmp
        } catch (_: Exception) {
            null
        }
    }
}
