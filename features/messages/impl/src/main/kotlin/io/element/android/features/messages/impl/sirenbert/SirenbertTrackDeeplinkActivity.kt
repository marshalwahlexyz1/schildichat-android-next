/*
 * Copyright (c) 2025 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 */

package io.element.android.features.messages.impl.sirenbert

import android.app.Activity
import android.os.Bundle
import timber.log.Timber

/**
 * SIRENBERT cross-app handoff — RECEIVE side (SchildiChat).
 *
 * Opened via the sirenbert://track?conv=<conversationKey> deeplink declared in
 * this module's AndroidManifest. Seeds the on-device engine's per-conversation
 * buffer under the handed-off key so SIRENBERT tracking CONTINUES here after a
 * handoff from another SIRENBERT-enabled Matrix client (e.g. Element X, whose
 * Platform_Migration badge emits this URI).
 *
 * No UI: this is a NoDisplay activity that seeds the buffer and finishes. Only
 * the opaque conversationKey is read from the link; no message body ever crosses
 * apps (per project logging/PII rules — Matrix IDs are safe to log, bodies are not).
 */
class SirenbertTrackDeeplinkActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent?.data
        val conv = data?.let { SirenbertHandoff.parseConv(it) }
        if (conv == null) {
            Timber.tag("SIRENBERT").w("handoff deeplink missing/invalid conv param")
        } else {
            val engine = OnDeviceSirenbertEngine.getOrNull(applicationContext)
            if (engine != null) {
                engine.seedConversation(conv)
                Timber.tag("SIRENBERT").i("handoff received; seeded conv=%s", conv)
            } else {
                // Engine bundle not present yet; record the intent so the user
                // knows tracking will resume once the model bundle is installed.
                Timber.tag("SIRENBERT").w(
                    "handoff received conv=%s but on-device engine unavailable (no model bundle)",
                    conv,
                )
            }
        }
        finish()
    }
}
