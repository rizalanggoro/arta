package id.my.rizalanggoro.arta.feature.wallet.presentation.createfirst

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import id.my.rizalanggoro.arta.core.application.route.HomeRoute
import id.my.rizalanggoro.arta.core.constant.walletTypes
import id.my.rizalanggoro.arta.core.utils.LocalBackStack
import id.my.rizalanggoro.arta.shared.component.ArtaMiuixTheme
import kotlinx.coroutines.flow.filterIsInstance
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState
import top.yukonga.miuix.kmp.basic.Text
import id.my.rizalanggoro.arta.shared.component.ArtaTextField
import top.yukonga.miuix.kmp.basic.TextFieldDefaults
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Theme
import top.yukonga.miuix.kmp.preference.RadioButtonPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val ErrorColor = Color(0xFFE53935)

@Composable
fun CreateFirstWalletScreen(vm: CreateFirstWalletVM = hiltViewModel()) {
    val uiState by vm.uiState.collectAsState()
    val backStack = LocalBackStack.current
    val context = LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.event
            .filterIsInstance<CreateFirstWalletUiState.Event.ShowMessage>()
            .collect { snackbarHostState.showSnackbar(it.message) }
    }

    LaunchedEffect(Unit) {
        vm.event
            .filterIsInstance<CreateFirstWalletUiState.Event.CreateSucceeded>()
            .collect {
                backStack.clear()
                backStack.add(HomeRoute.Index)
            }
    }

    Content(
        snackbarHostState = snackbarHostState,
        uiState = uiState,
        onChangeName = vm::onChangeName,
        onChangeType = vm::onChangeType,
        onClickSubmit = vm::create,
        onClickBack = {
            if (backStack.size > 1) backStack.removeLastOrNull()
            else (context as? Activity)?.finish()
        },
        onToggleTheme = vm::onToggleTheme,
    )
}

@Composable
private fun Content(
    snackbarHostState: SnackbarHostState = SnackbarHostState(),
    uiState: CreateFirstWalletUiState = CreateFirstWalletUiState(),
    onChangeName: (String) -> Unit = {},
    onChangeType: (String) -> Unit = {},
    onClickSubmit: () -> Unit = {},
    onClickBack: () -> Unit = {},
    onToggleTheme: () -> Unit = {},
) {
    val backdrop = rememberLayerBackdrop()
    Scaffold(
        topBar = {
            GlassTopAppBar(
                title = "",
                expandable = false,
                backdrop = backdrop,
                navigationIcon = {
                    GlassIconButton(onClick = onClickBack) {
                        Icon(
                            MiuixIcons.ChevronBackward,
                            null
                        )
                    }
                },
                actions = {
                    GlassIconButton(onClick = onToggleTheme) {
                        Icon(
                            MiuixIcons.Theme,
                            null
                        )
                    }
                },
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (uiState.isLoading) {
                    true -> CircularProgressIndicator()

                    else -> Button(
                        onClick = onClickSubmit,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColorsPrimary()
                    ) {
                        Text("Simpan")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(state = snackbarHostState) },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(MiuixTheme.colorScheme.surface)
                .padding(bottom = paddingValues.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    bottom = 16.dp
                )
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Buat dompet pertama yang siap dipakai untuk uang dan emas.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Pilih nama dan tipe wallet untuk mulai mencatat transaksi dan aset emasmu.",
                    fontSize = 16.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                ArtaTextField(
                    value = uiState.name,
                    onValueChange = onChangeName,
                    label = "Nama dompet",
                    useLabelAsPlaceholder = true,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading,
                    singleLine = true,
                    colors = if (uiState.nameError != null) {
                        TextFieldDefaults.textFieldColors(borderColor = ErrorColor)
                    } else {
                        TextFieldDefaults.textFieldColors()
                    },
                )
                uiState.nameError?.let { error ->
                    Text(error, fontSize = 13.sp, color = ErrorColor)
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    "Tipe wallet",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        walletTypes.forEach { walletType ->
                            RadioButtonPreference(
                                title = walletType.name,
                                selected = uiState.type == walletType.value,
                                onClick = { onChangeType(walletType.value) },
                                enabled = !uiState.isLoading,
                            )
                        }
                    }
                }
                uiState.typeError?.let { error ->
                    Text(text = error, color = MiuixTheme.colorScheme.error, fontSize = 13.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true, group = "Wallet")
@Composable
private fun CreateFirstWalletPreview() {
    ArtaMiuixTheme {
        Content(
            uiState = CreateFirstWalletUiState(
                type = "cash_savings"
            )
        )
    }
}

@Preview(showBackground = true, group = "Wallet")
@Composable
private fun CreateFirstWalletKeyboardPreview() {
    ArtaMiuixTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f)) {
                Content(
                    uiState = CreateFirstWalletUiState(
                        type = "cash_savings"
                    )
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(MiuixTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Keyboard",
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }
    }
}

@Preview(showBackground = true, group = "Wallet")
@Composable
private fun CreateFirstWalletLoadingPreview() {
    ArtaMiuixTheme {
        Content(
            uiState = CreateFirstWalletUiState(
                type = "cash_savings",
                isLoading = true
            )
        )
    }
}
