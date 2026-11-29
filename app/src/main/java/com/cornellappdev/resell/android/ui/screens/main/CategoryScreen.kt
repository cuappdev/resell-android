package com.cornellappdev.resell.android.ui.screens.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.cornellappdev.resell.android.R
import com.cornellappdev.resell.android.model.classes.Listing
import com.cornellappdev.resell.android.model.classes.ResellApiState
import com.cornellappdev.resell.android.model.classes.ResellFilter
import com.cornellappdev.resell.android.ui.components.global.ListingUi
import com.cornellappdev.resell.android.ui.components.global.ResellHeader
import com.cornellappdev.resell.android.ui.components.global.ResellListingsScroll
import com.cornellappdev.resell.android.ui.components.global.ResellLoadingListingScroll
import com.cornellappdev.resell.android.ui.components.main.FilterBottomSheet
import com.cornellappdev.resell.android.ui.components.main.ResellSearchBar
import com.cornellappdev.resell.android.ui.theme.ResellPreview
import com.cornellappdev.resell.android.ui.theme.Style
import com.cornellappdev.resell.android.util.defaultHorizontalPadding
import com.cornellappdev.resell.android.viewmodel.main.CategoryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    onExit: () -> Unit,
    categoryViewModel: CategoryViewModel = hiltViewModel(),
) {
    val uiState = categoryViewModel.collectUiStateValue()
    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val coroutineScope = rememberCoroutineScope()
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }

    CategoryScreenContent(
        loadedState = uiState.loadedState,
        category = uiState.category,
        listings = uiState.listings,
        filter = uiState.filter,
        showFilterSheet = showFilterSheet,
        sheetState = sheetState,
        onSearchPressed = categoryViewModel::onSearchPressed,
        onFilter = { showFilterSheet = true },
        onFilterChanged = {
            categoryViewModel.onFilterChanged(it)
            coroutineScope.launch {
                sheetState.hide()
            }.invokeOnCompletion {
                if (!sheetState.isVisible) showFilterSheet = false
            }
        },
        onListingPressed = categoryViewModel::onListingPressed,
        onDismissRequest = { showFilterSheet = false },
        onExit = onExit,
        bottomLoading = uiState.bottomLoading,
        onScrollBottom = categoryViewModel::onScrollBottom,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryScreenContent(
    loadedState: ResellApiState,
    category: ResellFilter.FilterCategory,
    listings: List<ListingUi>,
    filter: ResellFilter,
    showFilterSheet: Boolean,
    sheetState: SheetState,
    onSearchPressed: () -> Unit,
    onFilter: () -> Unit,
    onFilterChanged: (ResellFilter) -> Unit,
    onListingPressed: (Listing) -> Unit,
    onDismissRequest: () -> Unit,
    onExit: () -> Unit,
    bottomLoading: Boolean = false,
    onScrollBottom: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        ResellHeader(
            title = category.label,
            onBackClick = onExit,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier
                .defaultHorizontalPadding()
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ResellSearchBar(onClick = onSearchPressed, modifier = Modifier.weight(1f))
            Icon(
                painter = painterResource(R.drawable.ic_filter),
                contentDescription = stringResource(R.string.cd_filter),
                modifier = Modifier.clickable(onClick = onFilter)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        when (loadedState) {
            ResellApiState.Loading -> ResellLoadingListingScroll()
            ResellApiState.Success ->
                if (listings.isEmpty()) {
                    EmptyState()
                } else {
                    ResellListingsScroll(
                        listings = listings,
                        onListingPressed = onListingPressed,
                        onScrollBottom = onScrollBottom,
                        bottomLoading = bottomLoading,
                    )
                }

            ResellApiState.Error -> {}
        }
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = onDismissRequest,
                sheetState = sheetState,
                contentWindowInsets = { WindowInsets.statusBars }
            ) {
                FilterBottomSheet(
                    filter = filter,
                    onFilterChanged = onFilterChanged,
                    includeCategory = false,
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.search_no_results),
            style = Style.heading2
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.search_try_again),
            style = Style.body1.copy(color = Color.Gray)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun CategoryScreenPreview() = ResellPreview {
    CategoryScreenContent(
        loadedState = ResellApiState.Success,
        category = ResellFilter.FilterCategory.CLOTHING,
        listings = emptyList(),
        filter = ResellFilter(categoriesSelected = listOf(ResellFilter.FilterCategory.CLOTHING)),
        showFilterSheet = false,
        sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden),
        onSearchPressed = {},
        onFilter = {},
        onFilterChanged = {},
        onListingPressed = {},
        onDismissRequest = {},
        onExit = {},
    )
}