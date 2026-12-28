package com.example.grocerystorefinder.presentation.search

import android.graphics.fonts.FontStyle
import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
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
import androidx.compose.material3.ColorScheme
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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.grocerystorefinder.R
import com.example.grocerystorefinder.domain.model.Country
import com.example.grocerystorefinder.domain.model.Store
import com.example.grocerystorefinder.ui.theme.GroceryStoreFinderTheme
import kotlinx.coroutines.flow.first

// how many stores from the end of the list to start loading the next page
private const val LOAD_MORE_THRESHOLD = 10

@Composable
fun GrocerySearchScreen(
    state: SearchUIState,
    onQueryChange: (String) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onStateSelected: (String) -> Unit,
    onErrorShown: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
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
                val country = state.country
                Text(
                    text = "Select a country:",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp)
                )
                ScrollableButtonList(
                    options = Country.entries,
                    selectedOption = country,
                    label = { it.displayName },
                    onButtonClick = onCountrySelected
                )
                Text(
                    text = "Select a ${country.regionWord}:",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp)
                )
                // each country's list keeps its own scroll position
                key(country) {
                    ScrollableButtonList(
                        options = country.regionCodes,
                        selectedOption = state.stateCode,
                        label = country::regionLabel,
                        onButtonClick = onStateSelected
                    )
                }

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

                    // shown in place of the store cards when there are none to list
                    val listMessage = listMessage(state)
                    if (listMessage != null) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // "Select a state" slides in from the left, again for each new country.
                            // Other messages and Android Studio previews show right away
                            val slidesIn = state.stateCode.isBlank() && !LocalInspectionMode.current
                            key(country, listMessage) {
                                val visibleState = remember {
                                    MutableTransitionState(initialState = !slidesIn)
                                        .apply { targetState = true }
                                }
                                AnimatedVisibility(
                                    visibleState = visibleState,
                                    enter = slideInHorizontally(
                                        animationSpec = tween(durationMillis = 500),
                                        initialOffsetX = { fullWidth -> -fullWidth }
                                    ) + fadeIn(animationSpec = tween(durationMillis = 500))
                                ) {
                                    Text(
                                        text = listMessage,
                                        fontSize = 20.sp,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        // full width, so it starts from the edge of the screen
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if (state.loadFailed) {
                                Button(
                                    modifier = Modifier.padding(top = 16.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    onClick = onRetry
                                ) {
                                    Text(text = "Try again")
                                }
                            }
                        }

                    }

                    if (state.isOffline && state.stores.isNotEmpty()) {
                        OfflineBanner()
                    }

                    val list = state.stores
                    // a new search starts back at the top of the list
                    val listState = rememberSaveable(
                        state.country, state.stateCode, state.query, saver = LazyListState.Saver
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
private fun OfflineBanner() {
    val colorScheme = MaterialTheme.colorScheme
    Text(
        text = "You're offline. Showing saved stores",
        style = MaterialTheme.typography.bodyMedium,
        color = colorScheme.inverseOnSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(color = colorScheme.inverseSurface, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            // screen readers announce it when it appears
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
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
                .distinct()   // Mexico City is both the city and the state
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
                    PhoneNumberSection(phone = storeItem.phone, colorScheme = colorScheme)
                }
                if (!storeItem.openingHours.isNullOrBlank()) {
                    // follow the phone's 12-hour or 24-hour setting
                    val hours = formatOpeningHours(
                        raw = storeItem.openingHours,
                        use24Hour = DateFormat.is24HourFormat(LocalContext.current)
                    )


                    HoursSection(hours = hours, colorScheme = colorScheme)



                    }
                if (!storeItem.website.isNullOrBlank()) {
                    WebsiteSection(website = storeItem.website, colorScheme = colorScheme)
                }
            }
        }
    }
}

@Composable
fun WebsiteSection(website: String, colorScheme: ColorScheme) {
    val url = websiteUrl(website)
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("Website: ") }
            if (url == null) {
                append(website)
            } else {
                // opens in the user's browser when tapped
                val linkStyle = SpanStyle(
                    color = colorScheme.primary,
                    textDecoration = TextDecoration.Underline
                )
                withLink(LinkAnnotation.Url(url, TextLinkStyles(linkStyle))) {
                    append(website)
                }
            }
        },
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.onSurface
    )
}

@Composable
fun HoursSection(hours:String, colorScheme: ColorScheme){
    Text(
        fontWeight = FontWeight.Bold,
        text = "Hours (local time):",
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.onSurface
    )

    Text(
        text = hours,
        style = MaterialTheme.typography.bodySmall,
        color = colorScheme.onSurface
    )
}

@Composable
fun PhoneNumberSection(phone: String, colorScheme: ColorScheme) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            modifier = Modifier,
            fontWeight = FontWeight.Bold,
            text = "Phone:",
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurface
        )
        // Phone Number data
        Text(
            text = phone,
            style = MaterialTheme.typography.bodySmall,
            color = colorScheme.onSurface
        )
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
fun <T> ScrollableButtonList(
    options: List<T>,
    selectedOption: T,
    label: (T) -> String,
    onButtonClick: (T) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val rowState = rememberLazyListState()

    // bring the selected option into view when it was selected automatically
    LaunchedEffect(selectedOption) {
        val index = options.indexOf(selectedOption)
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
        items(options) { option ->
            val isSelected = option == selectedOption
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
                onClick = { onButtonClick(option) }
            ) {
                Text(
                    text = label(option),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Preview(name = "No state selected", showBackground = true)
@Composable
private fun GrocerySearchScreenNoStatePreview() {
    GroceryStoreFinderTheme(darkTheme = false) {
        GrocerySearchScreen(
            state = SearchUIState(country = Country.CANADA, stateCode = ""),
            onQueryChange = {},
            onCountrySelected = {},
            onStateSelected = {},
            onErrorShown = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Offline, nothing saved", showBackground = true)
@Composable
private fun GrocerySearchScreenOfflinePreview() {
    GroceryStoreFinderTheme(darkTheme = false) {
        GrocerySearchScreen(
            state = SearchUIState(stateCode = "AL", isOffline = true, loadFailed = true),
            onQueryChange = {},
            onCountrySelected = {},
            onStateSelected = {},
            onErrorShown = {},
            onLoadMore = {},
            onRetry = {}
        )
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
            onCountrySelected = {},
            onStateSelected = {},
            onErrorShown = {},
            onLoadMore = {},
            onRetry = {}
        )
    }
}
