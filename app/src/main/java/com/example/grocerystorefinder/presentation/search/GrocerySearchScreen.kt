package com.example.grocerystorefinder.presentation.search

import android.graphics.fonts.FontStyle
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.grocerystorefinder.R
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.domain.model.UsStates
import com.example.grocerystorefinder.ui.theme.GroceryStoreFinderTheme
import kotlinx.coroutines.flow.first

// how many stores from the end of the list to start loading the next page
private const val LOAD_MORE_THRESHOLD = 10

@Composable
fun GrocerySearchScreen(
    state: SearchUIState,
    onQueryChange: (String) -> Unit,
    onStateSelected: (String) -> Unit,
    onErrorShown: () -> Unit,
    onLoadMore: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        onErrorShown()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.Start
        ) {
            SearchHeader()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 16.dp)
            ) {
                Text(
                    text = "Select a state:",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start =16.dp)
                    )
                ScrollableStateButtonList(
                    label = UsStates.codes,
                    selectedState = state.stateCode,
                    onButtonClick = onStateSelected
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .fillMaxWidth(),
                        value = state.query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = colorScheme.outline,
                            focusedLabelColor = colorScheme.primary,
                            unfocusedLabelColor = colorScheme.onSurfaceVariant,
                            cursorColor = colorScheme.primary,
                            focusedTextColor = colorScheme.onSurface,
                            unfocusedTextColor = colorScheme.onSurface,
                            focusedPlaceholderColor = colorScheme.onSurfaceVariant,
                            unfocusedPlaceholderColor = colorScheme.onSurfaceVariant,
                            focusedContainerColor = colorScheme.surface,
                            unfocusedContainerColor = colorScheme.surface
                        ),
                        label = { Text(text = "Enter Grocery Store Name", fontStyle = androidx.compose.ui.text.font.FontStyle.Italic) },
                        placeholder = { Text(text = "Type here...") }
                    )

                    if (state.isRefreshing || state.isLocating) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            color = colorScheme.primary,
                            trackColor = colorScheme.surfaceVariant
                        )
                    }

                    if (state.noResults) {
                        Text(
                            text = "No results found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 32.dp)
                        )
                    }

                    val list = state.stores
                    // a new search starts back at the top of the list
                    val listState = rememberSaveable(
                        state.stateCode, state.query, saver = LazyListState.Saver
                    ) { LazyListState() }
                    val currentOnLoadMore by rememberUpdatedState(onLoadMore)

                    // ask for the next page when the end of the list is close
                    LaunchedEffect(listState, state.nextOffset, list.size) {
                        if (state.nextOffset == null) return@LaunchedEffect
                        snapshotFlow {
                            val info = listState.layoutInfo
                            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
                            // the first check skips a layout that doesn't have the newest stores yet
                            info.totalItemsCount >= list.size &&
                                lastVisible >= info.totalItemsCount - LOAD_MORE_THRESHOLD
                        }.collect { nearEnd -> if (nearEnd) currentOnLoadMore() }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(list) { storeItem ->
                            StoreCard(storeItem = storeItem)
                        }
                        if (state.isLoadingMore) {
                            item {
                                LinearProgressIndicator(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    color = colorScheme.primary,
                                    trackColor = colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = colorScheme.inverseSurface,
                contentColor = colorScheme.inverseOnSurface
            )
        }
    }
}

@Composable
private fun StoreCard(storeItem: Store) {
    val colorScheme = MaterialTheme.colorScheme
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceVariant,
            contentColor = colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = storeItem.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (!storeItem.address.isNullOrBlank()) {
                Text(
                    text = storeItem.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
            val cityState = listOfNotNull(storeItem.city, storeItem.state)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            if (cityState.isNotEmpty()) {
                Text(
                    text = cityState,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }
            if (!storeItem.zipCode.isNullOrBlank()) {
                Text(
                    text = storeItem.zipCode,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }

            val hasDetails = !storeItem.phone.isNullOrBlank() ||
                !storeItem.openingHours.isNullOrBlank() ||
                !storeItem.website.isNullOrBlank()
            if (hasDetails) {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    thickness = 1.dp,
                    color = colorScheme.outline.copy(alpha = 0.35f)
                )
                if (!storeItem.phone.isNullOrBlank()) {
                    Text(
                        text = "Phone: ${storeItem.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface
                    )
                }
                if (!storeItem.openingHours.isNullOrBlank()) {
                    Text(
                        text = "Hours (local time):\n${formatOpeningHours(storeItem.openingHours)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface
                    )
                }
                if (!storeItem.website.isNullOrBlank()) {
                    val url = websiteUrl(storeItem.website)
                    Text(
                        text = buildAnnotatedString {
                            append("Website: ")
                            if (url == null) {
                                append(storeItem.website)
                            } else {
                                // opens in the user's browser when tapped
                                val linkStyle = SpanStyle(
                                    color = colorScheme.primary,
                                    textDecoration = TextDecoration.Underline
                                )
                                withLink(LinkAnnotation.Url(url, TextLinkStyles(linkStyle))) {
                                    append(storeItem.website)
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchHeader() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(color = colorScheme.primary, shape = RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shopping_cart),
                contentDescription = null,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(28.dp)
            )
        }

        // Merged so screen readers announce "Grocery Store Finder" as one heading
        Column(
            modifier = Modifier.semantics(mergeDescendants = true) { heading() }
        ) {
            Text(
                text = "Grocery Store",
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = "Finder",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
                color = colorScheme.onBackground
            )
        }
    }
}

@Composable
fun ScrollableStateButtonList(
    label: List<String>,
    selectedState: String,
    onButtonClick: (String) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rowState = rememberLazyListState()

    // bring the selected state into view when it was selected automatically
    LaunchedEffect(selectedState) {
        val index = label.indexOf(selectedState)
        if (index < 0) return@LaunchedEffect
        val layout = snapshotFlow { rowState.layoutInfo }.first { it.visibleItemsInfo.isNotEmpty() }
        val isFullyVisible = layout.visibleItemsInfo.any {
            it.index == index && it.offset >= 0 && it.offset + it.size <= layout.viewportEndOffset
        }
        if (!isFullyVisible) rowState.scrollToItem(index)
    }

    LazyRow(
        state = rowState,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(label) { stateCode ->
            val isSelected = stateCode == selectedState
            Button(
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) colorScheme.onBackground else colorScheme.outline
                ),
                colors = if (isSelected) {
                    ButtonDefaults.buttonColors(
                        containerColor = colorScheme.primary,
                        contentColor = colorScheme.onPrimary
                    )
                } else {
                    ButtonDefaults.buttonColors(
                        containerColor = colorScheme.surfaceVariant,
                        contentColor = colorScheme.onSurface
                    )
                },
                modifier = Modifier.semantics { selected = isSelected },
                onClick = { onButtonClick(stateCode) }
            ) {
                Text(
                    text = stateCode,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GrocerySearchScreenPreview() {
    GroceryStoreFinderTheme(darkTheme = false) {
        GrocerySearchScreen(
            state = SearchUIState(
                query = "kro",
                stateCode = "AL",
                stores = listOf(
                    Store(
                        id = "1",
                        name = "Kroger",
                        address = "100 Example St",
                        city = "Atlanta",
                        state = "Georgia",
                        zipCode = "30303",
                        latitude = 33.75,
                        longitude = -84.39,
                        phone = "+1-404-262-0759",
                        website = "http://kroger.com",
                        openingHours = "Mo-Sa 10:00-21:00; Su 12:00-17:30"
                    ),
                    Store(
                        id = "2",
                        name = "Kroger Marketplace",
                        address = "200 Sample Ave",
                        city = "Marietta",
                        state = "Georgia",
                        zipCode = "30060",
                        latitude = 33.95,
                        longitude = -84.55,
                        phone = "+1-404-262-0992",
                        website = "http://kroger.com",
                        openingHours = "Mo-Sa 10:00-21:00; Su 12:00-17:30"
                    )
                )
            ),
            onQueryChange = {},
            onStateSelected = {},
            onErrorShown = {},
            onLoadMore = {}
        )
    }
}
