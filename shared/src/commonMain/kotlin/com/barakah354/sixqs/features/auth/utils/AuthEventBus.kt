package com.barakah354.sixqs.features.auth.utils

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * Session-end notifications.
 *
 * Backed by a conflated [Channel] instead of a replay-less SharedFlow: if the event is emitted while
 * nothing is collecting (app in background, screen in transition) it is kept and delivered to the
 * next collector, and a burst of parallel 401s collapses into a single pending event.
 * There is a single consumer (AppViewModel), which is what a channel-backed flow expects.
 */
class AuthEventBus {
    private val _sessionEndEvents = Channel<SessionEndReason>(Channel.CONFLATED)
    val sessionEndEvents: Flow<SessionEndReason> = _sessionEndEvents.receiveAsFlow()

    private val _sessionClaimsUpdatedEvents = Channel<Unit>(Channel.CONFLATED)
    val sessionClaimsUpdatedEvents: Flow<Unit> = _sessionClaimsUpdatedEvents.receiveAsFlow()

    // Call
    fun notifySessionEnd(reason: SessionEndReason) {
        _sessionEndEvents.trySend(reason)
    }

    fun notifySessionClaimsUpdated() {
        _sessionClaimsUpdatedEvents.trySend(Unit)
    }
}