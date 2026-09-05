package com.hydrahd.hydratv.ui.player

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.hydrahd.hydratv.data.WatchProgressStore

class PlayerViewModel(
    application: Application
) : AndroidViewModel(application) {

    val watchProgressStore =
        WatchProgressStore(application)

    val player = HydraPlayer(
        application,
        watchProgressStore
    )

    override fun onCleared() {
        player.release()
        super.onCleared()
    }
}