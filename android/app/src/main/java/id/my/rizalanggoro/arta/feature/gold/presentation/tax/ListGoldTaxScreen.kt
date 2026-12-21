package id.my.rizalanggoro.arta.feature.gold.presentation.tax

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import id.my.rizalanggoro.arta.core.application.route.GoldRoute
import id.my.rizalanggoro.arta.core.utils.LocalBackStack
import id.my.rizalanggoro.arta.openapi.models.DtoGoldTaxPreference
import id.my.rizalanggoro.arta.shared.component.ArtaMiuixTheme
import id.my.rizalanggoro.arta.shared.component.ConfirmDialog
import id.my.rizalanggoro.arta.shared.component.EmptyPlaceholder
import id.my.rizalanggoro.arta.shared.component.ErrorPlaceholder
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Add
import top.yukonga.miuix.kmp.icon.extended.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Delete
import top.yukonga.miuix.kmp.icon.extended.Edit
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowListPopup

@Composable
fun ListGoldTaxScreen(
    vm: ListGoldTaxVM = hiltViewModel(),
) {
    val uiState by vm.uiState.collectAsState()
    val backStack = LocalBackStack.current

    Content(
        uiState = uiState,
        onClickDelete = vm::onDeleteClicked,
        onClickBack = { backStack.removeLastOrNull() },
        onClickCreate = {
            backStack.add(
                GoldRoute.UpsertTax()
            )
        },
        onClickEdit = {
            backStack.add(
                GoldRoute.UpsertTax(
                    id = it.id
                )
            )
        },
        onClickRetry = vm::loadTaxPreferences,
    )

    if (uiState.deleteTarget != null)
        ConfirmDialog(
            title = "Hapus",
            description = "Apakah Anda yakin akan menghapus preferensi pajak untuk karat " +
                    "${uiState.deleteTarget!!.carat}? Tindakan ini tidak dapat dipulihkan",
            onDismissRequest = vm::onDialogDismissed,
            onConfirmRequest = vm::onDeleteClicked,
            isLoading = uiState.isDeleting,
            confirmText = "Hapus"
        )
}

@Composable
private fun Content(
    uiState: ListGoldTaxUiState = ListGoldTaxUiState(),
    onClickCreate: () -> Unit = {},
    onClickEdit: (DtoGoldTaxPreference) -> Unit = {},
    onClickDelete: (DtoGoldTaxPreference) -> Unit = {},
    onClickBack: () -> Unit = {},
    onClickRetry: () -> Unit = {},
) {
    var actionPreference by remember { mutableStateOf<DtoGoldTaxPreference?>(null) }
    val backdrop = rememberLayerBackdrop()

    ArtaMiuixTheme {
        Scaffold(
            topBar = {
                GlassTopAppBar(
                    title = "Pajak Emas",
                    expandable = false,
                    backdrop = backdrop,
                    navigationIcon = {
                        GlassIconButton(onClick = onClickBack) {
                            Icon(
                                MiuixIcons.ChevronBackward,
                                null,
                            )
                        }
                    },
                )
            },
            floatingActionButton = {
                if (uiState.isLoading.not() && uiState.errorMessage.isNullOrBlank())
                    FloatingActionButton(onClick = dropUnlessResumed { onClickCreate() }) {
                        Icon(
                            MiuixIcons.Add,
                            null,
                            tint = MiuixTheme.colorScheme.onPrimary
                        )
                    }
            }
        ) { paddingValues ->
            when {
                uiState.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center,
                ) {
                    InfiniteProgressIndicator(color = MiuixTheme.colorScheme.primary)
                }

                uiState.errorMessage != null -> ErrorPlaceholder(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    message = uiState.errorMessage,
                    onClickRetry = onClickRetry
                )

                uiState.preferences.isEmpty() -> EmptyPlaceholder(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .layerBackdrop(backdrop)
                        .background(MiuixTheme.colorScheme.surface),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = paddingValues.calculateTopPadding() + 12.dp,
                        bottom = paddingValues.calculateBottomPadding() + 96.dp,
                    ),
                ) {
                    item {
                        Card {
                            uiState.preferences.forEach { preference ->
                                Box {
                                    BasicComponent(
                                        title = "Karat ${preference.carat}",
                                        summary = "Rasio pajak ${preference.taxRate}%",
                                        onClick = { actionPreference = preference },
                                        modifier = Modifier.fillMaxWidth(),
                                    )

                                    if (actionPreference?.id == preference.id) {
                                        WindowListPopup(
                                            show = true,
                                            onDismissRequest = { actionPreference = null },
                                            alignment = PopupPositionProvider.Align.End,
                                        ) {
                                            ListPopupColumn {
                                                listOf(
                                                    DropdownItem(
                                                        text = "Ubah",
                                                        icon = { iconModifier ->
                                                            Icon(MiuixIcons.Edit, null, modifier = iconModifier)
                                                        },
                                                    ),
                                                    DropdownItem(
                                                        text = "Hapus",
                                                        icon = { iconModifier ->
                                                            Icon(
                                                                MiuixIcons.Delete,
                                                                null,
                                                                modifier = iconModifier,
                                                                tint = MiuixTheme.colorScheme.error
                                                            )
                                                        },
                                                    ),
                                                ).forEachIndexed { index, item ->
                                                    DropdownImpl(
                                                        item = item,
                                                        optionSize = 2,
                                                        isSelected = false,
                                                        index = index,
                                                        onSelectedIndexChange = {
                                                            actionPreference = null
                                                            when (index) {
                                                                0 -> onClickEdit(preference)
                                                                else -> onClickDelete(preference)
                                                            }
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Ketuk preferensi pajak untuk melihat opsi lainnya",
                            fontSize = 13.sp,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun Preview() {
    Content(
        uiState = ListGoldTaxUiState(
            isLoading = false,
            preferences = listOf(
                DtoGoldTaxPreference(
                    id = 1,
                    userId = 1,
                    carat = 24.0,
                    taxRate = 5.0,
                    createdAt = "",
                    updatedAt = ""
                ),
                DtoGoldTaxPreference(
                    id = 2,
                    userId = 1,
                    carat = 18.0,
                    taxRate = 3.5,
                    createdAt = "",
                    updatedAt = ""
                ),
            )
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun LoadingPreview() {
    Content(
        uiState = ListGoldTaxUiState(
            isLoading = true,
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun ErrorPreview() {
    Content(
        uiState = ListGoldTaxUiState(
            errorMessage = "Terjadi kesalahan tak terduga"
        ),
    )
}

@Preview(showBackground = true)
@Composable
private fun EmptyPreview() {
    Content(
        uiState = ListGoldTaxUiState(
            preferences = emptyList()
        ),
    )
}
