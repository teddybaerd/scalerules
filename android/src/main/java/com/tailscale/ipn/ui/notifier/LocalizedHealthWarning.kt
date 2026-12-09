// Copyright (c) 2026 ScaleRules contributors
// SPDX-License-Identifier: BSD-3-Clause
package com.tailscale.ipn.ui.notifier

import android.content.Context
import android.text.format.DateFormat
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.model.Health
import java.text.DateFormat as LocalizedDateFormat
import java.time.Instant
import java.time.format.DateTimeParseException
import java.util.Date

/** Localize known codes at display time; retain original diagnostics for copying. */
fun localizedHealthWarning(context: Context, warning: Health.UnhealthyState): Pair<String, String> =
    when (warning.WarnableCode) {
      "dns-forward-failing" ->
          context.getString(R.string.sr_dns_unavailable_title) to
              context.getString(R.string.sr_dns_unavailable_text)
      "exit-node-unresponsive" ->
          context.getString(R.string.sr_exit_node_unresponsive_title) to
              exitNodeUnresponsiveText(context, warning.Args)
      else -> warning.Title to warning.Text
    }

private fun exitNodeUnresponsiveText(context: Context, args: Map<String, String>?): String {
  val name = args?.get("exit-node-name")?.takeIf { it.isNotBlank() }
  val lastResponse =
      args?.get("last-response-time")?.let { timestamp ->
        try {
          Date.from(Instant.parse(timestamp))
        } catch (_: DateTimeParseException) {
          null
        }
      }

  return when {
    name == null -> context.getString(R.string.sr_exit_node_unresponsive_text)
    lastResponse == null -> context.getString(R.string.sr_exit_node_unresponsive_named_text, name)
    else ->
        context.getString(
            R.string.sr_exit_node_unresponsive_since_text,
            name,
            LocalizedDateFormat.getDateInstance(
                    LocalizedDateFormat.MEDIUM,
                    context.resources.configuration.locales[0],
                )
                .format(lastResponse),
            DateFormat.getTimeFormat(context).format(lastResponse),
        )
  }
}
