package mathspractice.app

import android.app.Application
import androidx.room.Room
import mathspractice.app.data.PracticeDatabase
import mathspractice.app.data.PracticeRepository

class MathsPracticeApp : Application() {
    val repository by lazy {
        PracticeRepository(
            Room.databaseBuilder(this, PracticeDatabase::class.java, PracticeDatabase.FILE_NAME).build(),
        )
    }
}
