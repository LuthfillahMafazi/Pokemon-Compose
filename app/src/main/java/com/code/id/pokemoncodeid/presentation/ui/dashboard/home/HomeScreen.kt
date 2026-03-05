package com.code.id.pokemoncodeid.presentation.ui.dashboard.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.code.id.pokemoncodeid.presentation.viewmodel.HomeViewModel
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun HomeRoute(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToDetail: (String) -> Unit
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        onLoadMore = {
            viewModel.getPokemon()
        },
        onSearch = { viewModel.onSearchQueryChange(it) },
        onItemClicked = { onNavigateToDetail(it) }
    )
}

@Composable
fun HomeScreen(
    state: HomeUiState,
    onLoadMore: () -> Unit,
    onSearch: (String) -> Unit,
    onItemClicked: (String) -> Unit
) {

    val listState = rememberLazyListState()

    LaunchedEffect(listState, state.filteredList.size) {

        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }.collect { lastVisibleIndex ->

            val triggerIndex = maxOf(0, state.filteredList.lastIndex - 3)

            if (
                lastVisibleIndex != null &&
                lastVisibleIndex >= triggerIndex &&
                !state.isPaginationLoading &&
                !state.endReached &&
                state.searchQuery.isEmpty() &&
                state.isFromCached == false
            ) {
                onLoadMore()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { onSearch(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Search Pokemon...") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Box(Modifier.fillMaxSize()) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                state.error != null -> {
                    Text(
                        text = state.error,
                        color = Color.Red,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                else -> {
                    LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                        items(state.filteredList) { pokemon ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onItemClicked(pokemon.url.toString())
                                    }
                                    .padding(vertical = 6.dp, horizontal = 16.dp),
                                shape = RoundedCornerShape(16.dp),
                                elevation = CardDefaults.cardElevation(6.dp)
                            ) {
                                Text(
                                    text = pokemon.name ?: "",
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        if (state.isPaginationLoading) {
                            item {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    HomeScreen(
        state = HomeUiState(),
        onLoadMore = {},
        onSearch = {},
        onItemClicked = {}
    )
}