package com.example.educatorapp

import android.app.Application
import com.example.educatorapp.domain.repository.EducatorRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class EducatorApplication : Application() {
    @Inject
    lateinit var repository: EducatorRepository

    companion object {
        lateinit var instance: EducatorApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }
}
