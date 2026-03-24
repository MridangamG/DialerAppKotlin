package com.example.dialerapp.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dialerapp.model.CallState
import com.example.dialerapp.ui.screens.*
import com.example.dialerapp.viewmodel.CallViewModel

/** Navigation route constants. */
object Routes {
    const val DIAL_PAD = "dial_pad"
    const val OUTGOING = "outgoing"
    const val INCOMING = "incoming"
    const val ACTIVE   = "active"
}

@Composable
fun DialerNavHost(viewModel: CallViewModel) {
    val navController = rememberNavController()
    val callState by viewModel.callState.collectAsStateWithLifecycle()
    val dialedNumber by viewModel.dialedNumber.collectAsStateWithLifecycle()
    val isMuted by viewModel.isMuted.collectAsStateWithLifecycle()
    val isSpeakerOn by viewModel.isSpeakerOn.collectAsStateWithLifecycle()
    val durationSeconds by viewModel.callDurationSeconds.collectAsStateWithLifecycle()
    val callHistory by viewModel.callHistory.collectAsStateWithLifecycle()

    // ── Reactive navigation based on call state changes ─────────
    LaunchedEffect(callState) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        when (callState) {
            is CallState.Idle -> {
                if (currentRoute != Routes.DIAL_PAD) {
                    navController.navigate(Routes.DIAL_PAD) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
            is CallState.Calling -> {
                navController.navigate(Routes.OUTGOING) {
                    popUpTo(Routes.DIAL_PAD) { inclusive = false }
                }
            }
            is CallState.Ringing -> {
                navController.navigate(Routes.INCOMING) {
                    popUpTo(Routes.DIAL_PAD) { inclusive = false }
                }
            }
            is CallState.Active -> {
                navController.navigate(Routes.ACTIVE) {
                    popUpTo(Routes.DIAL_PAD) { inclusive = false }
                }
            }
            is CallState.Ended -> {
                // Stay on current screen briefly; ViewModel auto-resets to Idle
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.DIAL_PAD,
        enterTransition  = { fadeIn(animationSpec = tween(300)) + slideInVertically { it / 4 } },
        exitTransition   = { fadeOut(animationSpec = tween(200)) },
        popEnterTransition  = { fadeIn(animationSpec = tween(300)) },
        popExitTransition   = { fadeOut(animationSpec = tween(200)) + slideOutVertically { it / 4 } }
    ) {
        composable(Routes.DIAL_PAD) {
            DialPadScreen(
                dialedNumber = dialedNumber,
                callHistory = callHistory,
                onDigitPressed = viewModel::onDigitPressed,
                onBackspace = viewModel::onBackspace,
                onCallPressed = viewModel::initiateCall,
                onSimulateIncoming = viewModel::simulateIncomingCall,
                onRecentCallClicked = { number -> 
                    viewModel.clearNumber()
                    number.forEach { viewModel.onDigitPressed(it.toString()) }
                }
            )
        }

        composable(Routes.OUTGOING) {
            val state = callState
            val number = when (state) {
                is CallState.Calling -> state.number
                else -> dialedNumber
            }
            OutgoingCallScreen(
                dialedNumber = number,
                onEndCall = viewModel::endCall
            )
        }

        composable(Routes.INCOMING) {
            val state = callState
            val (number, name) = when (state) {
                is CallState.Ringing -> state.number to state.contactName
                else -> "" to null
            }
            IncomingCallScreen(
                callerNumber = number,
                callerName = name,
                onAccept = viewModel::acceptCall,
                onReject = viewModel::rejectCall
            )
        }

        composable(Routes.ACTIVE) {
            val state = callState
            val (number, name) = when (state) {
                is CallState.Active -> state.number to state.contactName
                else -> "" to null
            }
            ActiveCallScreen(
                number = number,
                contactName = name,
                durationSeconds = durationSeconds,
                isMuted = isMuted,
                isSpeakerOn = isSpeakerOn,
                onToggleMute = viewModel::toggleMute,
                onToggleSpeaker = viewModel::toggleSpeaker,
                onEndCall = viewModel::endCall
            )
        }
    }
}
