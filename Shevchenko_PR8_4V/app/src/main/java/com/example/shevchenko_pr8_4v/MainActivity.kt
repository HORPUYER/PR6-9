package com.example.shevchenko_room_v4

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.shevchenko_room_v4.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val db = AppDatabase.get(applicationContext)
        val console = Console(db)

        // Подписка на Flow в Logcat
        val flowJob = console.observeChanges(lifecycleScope)

        val testScript = listOf(
            // 1-2. Добавление врачей
            "add doctor Смирнов_А.В. Терапевт",
            "add doctor Козлова_Е.И. Кардиолог",
            // 3. Ошибочная команда: пустое имя врача
            "add doctor",
            // 4-5. Добавление одиночных приёмов
            "add app 1 Иванов_Иван 2026-12-10 PLANNED",
            "add app 2 Петрова_Мария 2026-12-12 PLANNED",
            // 6. Ошибочная команда: несуществующий id врача
            "add app 999 Сидоров_Пётр 2026-12-15 PLANNED",
            // 7. Массовое добавление в транзакции (withTransaction)
            "addmany 1 Соколов_Д.:2026-12-11:PLANNED Волкова_А.:2026-12-14:COMPLETED Морозов_К.:2026-12-20:PLANNED",
            // 8. Вывод всех записей (filter/sortedBy/map в Kotlin)
            "list",
            // 9. Обновление статуса записи
            "update 1 COMPLETED",
            // 10. Ошибочная команда: обновление несуществующего id
            "update 777 CANCELLED",
            // 11. Поиск по пациенту (@Query с параметром)
            "find Иванов",
            // 12. Ошибочная команда: пустой запрос поиска
            "find",
            // 13. Особый запрос Варианта 4: приёмы врача #1 за период
            "period 1 2026-12-10 2026-12-15",
            // 14. Агрегат Варианта 4: количество приёмов по врачам
            "stat",
            // 15. Запрос с JOIN
            "join",
            // 16. Удаление записи
            "delete 2",
            // 17. Ошибочная команда: удаление несуществующего id
            "delete 888",
            // 18. Этап 7: сравнение скорости Kotlin filter vs SQL @Query на 1200+ записях
            "benchmark"
        )

        lifecycleScope.launch(Dispatchers.IO) {
            console.run(testScript)
            flowJob.cancel()
        }
    }
}