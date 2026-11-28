package com.example.kotlin_hw1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import com.example.kotlin_hw1.ui.theme.KotlinHW1Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KotlinHW1Theme {
                NumbersScreen()
            }
        }
    }
}

// для сохранения списка н. при повороте
private val NumbersSaver = listSaver<SnapshotStateList<Int>, Int>(
    save = { it.toList() },
    restore = { it.toMutableStateList() }
)

// сетка из карточек + кнопки
@Composable
fun NumbersScreen() {
    // н. карточек, которые сейчас на экране, в порядке показа
    val numbers = rememberSaveable(saver = NumbersSaver) { mutableStateListOf<Int>() }
    // стек удаленных номеров
    val deleted = rememberSaveable(saver = NumbersSaver) { mutableStateListOf<Int>() }
    // н., который получит след карточка
    var nextNumber by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.button_spacing))) {
                // кнопка возврата показана, только если есть удаленные
                if (deleted.isNotEmpty()) {
                    ExtendedFloatingActionButton(onClick = {
                        // последнего удаленного помещаем в конец
                        numbers.add(deleted.removeAt(deleted.lastIndex))
                    }) {
                        Text(text = stringResource(R.string.restore_item))
                    }
                }
                ExtendedFloatingActionButton(onClick = {
                    numbers.add(nextNumber)
                    nextNumber++
                }) {
                    Text(text = stringResource(R.string.add_item))
                }
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPadding ->
        val spacing = dimensionResource(R.dimen.grid_spacing)
        val padding = dimensionResource(R.dimen.grid_padding)

        LazyVerticalGrid(
            // кол-во колонок (3-портрет, 4-ландшафт)
            columns = GridCells.Fixed(integerResource(R.integer.grid_columns)),
            modifier = Modifier.fillMaxSize().padding(innerPadding),

            contentPadding = PaddingValues(
                start = padding,
                top = padding,
                end = padding,
                bottom = dimensionResource(R.dimen.list_bottom_padding)
            ),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            items(numbers, key = { it }) { number ->
                NumberCard(
                    index = number,
                    onClick = {
                        // удаление карты и запоминаем ее н.
                        numbers.remove(number)
                        deleted.add(number)
                    }
                )
            }
        }
    }
}