package es.juancarlos.brewlog.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.brewLogDataStore: DataStore<Preferences> by preferencesDataStore(name = "brewlog_prefs")
