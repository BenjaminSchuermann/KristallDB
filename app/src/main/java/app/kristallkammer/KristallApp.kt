package app.kristallkammer

import android.app.Application
import app.kristallkammer.data.AppDatabase
import app.kristallkammer.data.BackupManager
import app.kristallkammer.data.PhotoStorage
import app.kristallkammer.data.Repository
import app.kristallkammer.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KristallApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    lateinit var repository: Repository
        private set
    lateinit var settings: Settings
        private set
    lateinit var backup: BackupManager
        private set

    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.create(this)
        repository = Repository(db, PhotoStorage(this))
        settings = Settings(this)
        backup = BackupManager(this, repository)
        appScope.launch {
            runCatching { repository.cleanupOrphanPhotos() }
        }
    }
}
