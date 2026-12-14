/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.screens

import androidx.compose.runtime.Composable

/**
 * The upstream contributor sponsorship prompt is intentionally disabled in Sargam.
 * Keep this composable as a no-op so existing call sites remain source-compatible.
 */
@Composable
fun SupportPrompt() = Unit
