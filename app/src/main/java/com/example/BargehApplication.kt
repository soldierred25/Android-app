package com.example

import android.app.Application
import com.example.data.local.BargehDatabase
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.NotesRepository

class AppContainer(application: Application) {
  val database: BargehDatabase by lazy { BargehDatabase.getInstance(application) }
  val notesRepository: NotesRepository by lazy { NotesRepository(database) }
  val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(application) }
}

class BargehApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
