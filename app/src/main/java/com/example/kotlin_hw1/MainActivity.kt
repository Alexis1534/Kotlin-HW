package com.example.kotlin_hw1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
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

// сетка из карточек + кнопка
@Composable
fun NumbersScreen() {
    // кол-во карточек
    // itemCount хранит кол-во карточек для поворота экрана
    var itemCount by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { itemCount++ }) {
                Text(text = stringResource(R.string.add_item))
            }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { innerPading ->
        val spacing = dimensionResource(R.dimen.grid_spacing)
        val padding = dimensionResource(R.dimen.grid_padding)

        LazyVerticalGrid(
            // кол-во колонок (3-портрект, 4-ландшафт)
            columns = GridCells.Fixed(integerResource(R.integer.grid_columns)),
            modifier = Modifier.fillMaxSize().padding(innerPading),

            // отступ в конце, что надпись не перекрывала карточки
            contentPadding = PaddingValues(
                start = padding,
                top = padding,
                end = padding,
                bottom = dimensionResource(R.dimen.list_bottom_padding)
            ),
            verticalArrangement = Arrangement.spacedBy(spacing),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            items(itemCount){
                index -> NumberCard(index = index)
            }
        }
    }
}