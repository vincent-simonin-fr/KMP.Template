package com.example.kmptemplate

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kmptemplate.core.domain.FavoriteRepository
import com.example.kmptemplate.core.domain.SettingsRepository
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

// Sans Activity : l'Application seule doit avoir démarré Koin (KMPTemplateApplication.onCreate).
@RunWith(AndroidJUnit4::class)
class KoinStartupTest {
    @Test
    fun applicationStartsKoin() {
        val koin = GlobalContext.get()
        assertNotNull(koin.getOrNull<SettingsRepository>())
        assertNotNull(koin.getOrNull<FavoriteRepository>())
    }
}
