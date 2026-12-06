package com.example.pr8fitnessroom

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.pr8fitnessroom.console.Console
import com.example.pr8fitnessroom.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.get(applicationContext)
            val script = listOf(
                "addtrainer|Иван|BEGINNER",
                "addtrainer|Мария|SENIOR",
                "addtrainer||MIDDLE",
                "addworkout|1|Йога|2026-01-10|45",
                "addworkout|2|Силовая|2026-01-11|90",
                "addworkout|99|Ошибка|2026-01-12|30",
                "addworkout|1|Пусто|2026-01-13|0",
                "list",
                "updateworkout|1|1|Йога обновлено|2026-01-15|50",
                "updateworkout|999|1|Нет|2026-01-15|50",
                "deleteworkout|999",
                "deletetrainer|999",
                "addmany|5",
                "find|60",
                "stat",
                "join",
                "deleteworkout|2"
            )
            Console(db).run(script)
        }
    }
}
