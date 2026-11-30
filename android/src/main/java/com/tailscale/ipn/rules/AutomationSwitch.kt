// Copyright (c) 2026 ScaleRules contributors
// SPDX-License-Identifier: BSD-3-Clause
package com.tailscale.ipn.rules

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.core.content.ContextCompat
import com.tailscale.ipn.R
import com.tailscale.ipn.ui.notifier.Notifier

@Composable
fun AutomationSwitch(failover: Boolean) {
  val context = LocalContext.current
  val store = remember(context) { RulesStore(context) }
  var revision by remember(store) { mutableIntStateOf(0) }
  DisposableEffect(store) {
    val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
      if (key == "rules_enabled" || key == "failover") revision++
    }
    store.preferences.registerOnSharedPreferenceChangeListener(listener)
    onDispose { store.preferences.unregisterOnSharedPreferenceChangeListener(listener) }
  }
  val running by RulesService.running.collectAsState()
  val config = remember(revision) { store.failover() }
  val rulesEnabled = remember(revision) { store.rulesEnabled() }
  val netmap by Notifier.netmap.collectAsState()
  val prefs by Notifier.prefs.collectAsState()
  val sameProfile =
      netmap?.SelfNode?.StableID == config.selfID && prefs?.ControlURL == config.controlURL
  val checked = running && (if (failover) sameProfile && config.enabled else rulesEnabled)
  val nodes = netmap?.Peers.orEmpty().filter { it.isExitNode }.map { it.StableID }
  val canEnable =
      !failover ||
          (sameProfile &&
              config.copy(enabled = true).valid &&
              config.primaryID in nodes &&
              config.fallbackID in nodes &&
              (config.secondaryID.isEmpty() || config.secondaryID in nodes))

  fun start() {
    if (!canEnable) return
    // Starting one feature from a stopped service should not resume the other implicitly.
    if (failover) {
      if (!running) store.setRulesEnabled(false)
      store.saveFailover(config.copy(enabled = true))
      if (running) return
    } else {
      if (!running && config.enabled) store.saveFailover(config.copy(enabled = false))
      store.setRulesEnabled(true)
    }
    ContextCompat.startForegroundService(context, Intent(context, RulesService::class.java))
  }

  val vpnRequest =
      rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (VpnService.prepare(context) == null) start()
      }
  fun prepareVpn() {
    val intent = VpnService.prepare(context)
    if (intent == null) start() else vpnRequest.launch(intent)
  }

  val permissionRequest =
      rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (
            !failover &&
                store.needsSsid() &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ) != PackageManager.PERMISSION_GRANTED
        ) {
          Toast.makeText(context, R.string.sr_permission_needed, Toast.LENGTH_LONG).show()
        } else prepareVpn()
      }

  val label = stringResource(if (failover) R.string.sr_failover_title else R.string.sr_rules_title)
  Switch(
      checked = checked,
      enabled = checked || canEnable,
      modifier = Modifier.semantics { contentDescription = label },
      colors =
          SwitchDefaults.colors(
              checkedTrackColor = Color(0xFF267A43),
              checkedThumbColor = Color.White,
              uncheckedTrackColor = Color(0xFF666666),
              uncheckedThumbColor = Color.White,
          ),
      onCheckedChange = { enabled ->
        if (enabled) {
          val permissions = mutableListOf<String>()
          if (!failover && store.needsSsid()) {
            permissions += Manifest.permission.ACCESS_COARSE_LOCATION
            permissions += Manifest.permission.ACCESS_FINE_LOCATION
          }
          if (Build.VERSION.SDK_INT >= 33) permissions += Manifest.permission.POST_NOTIFICATIONS
          val missing = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
          }
          if (missing.isEmpty()) prepareVpn() else permissionRequest.launch(missing.toTypedArray())
        } else {
          if (failover) store.saveFailover(config.copy(enabled = false))
          else store.setRulesEnabled(false)
          store.stopIfIdle(context)
        }
      },
  )
}
