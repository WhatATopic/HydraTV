package com.hydrahd.hydratv

import android.app.Application
import com.hydrahd.hydratv.data.HydraRepository

class HydraApplication : Application() {
    val repository by lazy {
        HydraRepository(this)
    }
}