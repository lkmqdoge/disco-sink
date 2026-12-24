package com.example.discosink.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import com.example.discosink.R
import com.example.discosink.data.SortOrder
import com.example.discosink.viewmodel.LibraryViewModel
import kotlin.math.roundToInt

@Composable
fun LibraryTopBar(
    viewModel: LibraryViewModel,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var isSearch by remember { mutableStateOf(false) }
    val textFieldState = rememberTextFieldState("")

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text }
            .collect { query -> viewModel.onSearchQueryChange(query.toString()) }
    }

    Crossfade(
        modifier = Modifier.animateContentSize(), targetState = isSearch, label = "Search"
    ) { target ->
        if (!target) {
            TopAppBar(
                navigationIcon = {},
                actions = {
                    // sort
                    IconButton(
                        onClick = { showSortMenu = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort"
                        )
                    }

                    DropdownMenu(
                        expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(text = {
                                Text(stringResource(order.titleRes))
                            }, onClick = {
                                viewModel.setSortOrder(order)
                                showSortMenu = false
                            })
                        }
                    }

                    IconButton(
                        onClick = {
                            isSearch = !isSearch
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    }
                },
                title = {
                    Text(stringResource(R.string.app_name))
                },
                modifier = modifier,
                scrollBehavior = scrollBehavior,
            ) // TopAppBar
        } else {
            TextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(TopAppBarDefaults.windowInsets)
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val height = placeable.height * (1 - scrollBehavior.state.collapsedFraction)
                        layout(placeable.width, height.roundToInt()) {
                            placeable.place(0, 0)
                        }
                    },
                lineLimits = TextFieldLineLimits.SingleLine,
                state = textFieldState,
                placeholder = @Composable { Text("Search ...") },
                leadingIcon = {
                    IconButton(onClick = { isSearch = !isSearch }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                    }
                },
                trailingIcon = {
                    if (textFieldState.text.isNotBlank()) {
                        IconButton(onClick = { textFieldState.clearText() }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = null
                            )
                        }
                    }
                }
            ) // TextField
        }
    }
}