package com.vxnkat.calleycount

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.vxnkat.calleycount.data.Reminders
import com.vxnkat.calleycount.ui.CalleyApp

class MainActivity : ComponentActivity() {

    private lateinit var state: AppState

    private val createBackup = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        state.onExportTarget(uri)
    }
    private val openBackup = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        state.onImportPicked(uri)
    }
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        state.onImagePicked(uri)
    }
    private val pickSound = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        state.onSoundPicked(uri)
    }
    private val askNotifications = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        state = AppState(this).also { s ->
            s.launchExport = { name -> createBackup.launch(name) }
            s.launchImport = { openBackup.launch(arrayOf("application/json", "text/plain", "*/*")) }
            s.launchPickImage = { pickImage.launch("image/*") }
            s.launchPickSound = { pickSound.launch(arrayOf("audio/*")) }
            s.launchNotifPermission = { askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS) }
        }
        Reminders.ensureChannel(this)
        Reminders.scheduleAll(this, state.store.items)
        setContent { CalleyApp(state) }
    }
}
