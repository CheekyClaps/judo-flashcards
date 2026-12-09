package dev.judocards.app

import android.app.Application
import dev.judocards.app.data.Store

class JudoApp : Application() {

    lateinit var store: Store
        private set

    override fun onCreate() {
        super.onCreate()
        store = Store(this)
    }
}