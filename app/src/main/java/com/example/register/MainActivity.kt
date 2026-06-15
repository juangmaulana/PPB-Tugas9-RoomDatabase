package com.example.register

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.register.data.AppDatabase
import com.example.register.navigation.NavigasiApp
import com.example.register.ui.theme.RegisterTheme
import com.example.register.viewmodel.StudentViewModel
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "pengaturan")
private val INTRO_KEY = booleanPreferencesKey("sudah_lihat_intro")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        val dao = AppDatabase.getDatabase(applicationContext).siswaDao()
        val viewModel = ViewModelProvider(this, StudentViewModel.factory(dao))[StudentViewModel::class.java]

        val sudahLihatIntro = false

        setContent {
            RegisterTheme {
                NavigasiApp(
                    sudahLihatIntro = sudahLihatIntro,
                    onTandaiIntroSelesai = {
                        lifecycleScope.launch {
                            applicationContext.dataStore.edit { it[INTRO_KEY] = true }
                        }
                    },
                    viewModel = viewModel
                )
            }
        }
    }
}
