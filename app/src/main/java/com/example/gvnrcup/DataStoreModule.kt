package com.example.gvnrcup

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

// Singleton DataStore instance (must be declared only once)
val Context.dataStore by preferencesDataStore(name = "govcup")
