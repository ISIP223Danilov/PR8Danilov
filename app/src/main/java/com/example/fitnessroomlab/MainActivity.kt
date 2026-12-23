package com.example.fitnessroomlab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.lifecycle.lifecycleScope
import com.example.fitnessroomlab.console.Console
import com.example.fitnessroomlab.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getInstance(applicationContext)
        val console = Console(db)

        val script = listOf(
            "list",
            "add trainer Иван PRO",
            "add trainer Пётр AMATEUR",
            "add trainer  AMATEUR",
            "add workout 1 Силовая 01.01.2024 90",
            "add workout 1 Кардио 02.01.2024 45",
            "add workout 2 Йога 03.01.2024 60",
            "add workout 999 Несуществующий 04.01.2024 30",
            "add workout 1  01.01.2024 30",
            "list",
            "update trainer 1 Иван PRO",
            "update trainer 999 Nobody PRO",
            "update workout 1 Силовая+ 100",
            "delete workout 2",
            "delete workout 999",
            "find trainer Иван",
            "find workout longer 50",
            "find bytrainer 1",
            "stat",
            "stat trainer 1",
            "join",
            "flow",
            "addmany 20",
            "stat",
            "compare",
            "list"
        )

        lifecycleScope.launch(Dispatchers.IO) {
            console.run(script)
        }

        setContent {
            Text("Room lab variant 6. Смотрите Logcat по тегу ROOM_LAB")
        }
    }
    //все
}