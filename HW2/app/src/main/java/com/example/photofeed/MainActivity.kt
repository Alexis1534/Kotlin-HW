package com.example.photofeed

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.photofeed.data.Photo

class MainActivity : ComponentActivity() {
    private val viewModel: GalleryViewModel by viewModels()
    private val notifications by lazy { PhotoNotifications(applicationContext) }
    private var pendingNotification: SelectedPhoto? = null

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val photo = pendingNotification
            pendingNotification = null
            if (photo != null) {
                if (granted) showNotification(photo) else showNotificationsDisabled()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val position = savedInstanceState?.getInt(NOTIFICATION_POSITION)
        val author = savedInstanceState?.getString(NOTIFICATION_AUTHOR)
        if (position != null && position > 0 && author != null) {
            pendingNotification = SelectedPhoto(position, author)
        }

        setContent {
            val state by viewModel.state.collectAsStateWithLifecycle()
            GalleryScreen(
                state = state,
                onRetryInitial = viewModel::loadInitial,
                onLoadNextPage = { viewModel.loadNextPage() },
                onRetryNextPage = { viewModel.loadNextPage(retry = true) },
                onPhotoSelected = ::onPhotoSelected,
            )
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // при повороте сохраняем фото, для которого запросили разрешение
        pendingNotification?.let { photo ->
            outState.putInt(NOTIFICATION_POSITION, photo.position)
            outState.putString(NOTIFICATION_AUTHOR, photo.author)
        }
    }

    private fun onPhotoSelected(photo: Photo) {
        if (pendingNotification != null) return
        val selection = SelectedPhoto(photo.position, photo.author)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            pendingNotification = selection
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            showNotification(selection)
        }
    }

    private fun showNotification(photo: SelectedPhoto) {
        if (!notifications.show(photo.position, photo.author)) showNotificationsDisabled()
    }

    private fun showNotificationsDisabled() {
        Toast.makeText(this, R.string.notifications_disabled, Toast.LENGTH_LONG).show()
    }

    private data class SelectedPhoto(val position: Int, val author: String)

    private companion object {
        const val NOTIFICATION_POSITION = "notification_position"
        const val NOTIFICATION_AUTHOR = "notification_author"
    }
}
