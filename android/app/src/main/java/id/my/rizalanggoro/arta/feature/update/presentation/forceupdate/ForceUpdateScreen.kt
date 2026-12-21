package id.my.rizalanggoro.arta.feature.update.presentation.forceupdate

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import id.my.rizalanggoro.arta.shared.component.ArtaMiuixTheme
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ChevronBackward
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ForceUpdateScreen(vm: ForceUpdateVM = hiltViewModel()) {
    val uiState by vm.uiState.collectAsState()
    val context = LocalContext.current

    Content(
        uiState = uiState,
        onClickCheck = vm::onCheckClicked,
        onClickDownload = vm::onDownloadClicked,
        onClickInstall = vm::onInstallClicked,
        onClickBack = { (context as? Activity)?.finish() },
    )
}

@Composable
private fun Content(
    modifier: Modifier = Modifier,
    uiState: ForceUpdateUiState = ForceUpdateUiState(),
    onClickCheck: () -> Unit = {},
    onClickDownload: () -> Unit = {},
    onClickInstall: () -> Unit = {},
    onClickBack: () -> Unit = {},
) {
    ArtaMiuixTheme {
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
                )
            },
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .layerBackdrop(backdrop)
                    .background(MiuixTheme.colorScheme.surface)
                    .padding(bottom = innerPadding.calculateBottomPadding())
                    .verticalScroll(rememberScrollState())
                    .padding(top = innerPadding.calculateTopPadding() + 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Pembaruan wajib dipasang",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Versi terbaru harus dipasang untuk melanjutkan menggunakan Arta.",
                        fontSize = 16.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }

                Card(
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp),
                ) {
                    BasicComponent(
                        title = "Versi aplikasi",
                        summary = "${uiState.currentVersion}+${uiState.currentVersionCode}",
                    )

                    if (uiState.isUpdateAvailable)
                        BasicComponent(
                            title = "Pembaruan tersedia!",
                            startAction = {
                                Icon(
                                    MiuixIcons.Info, null,
                                    modifier = Modifier.padding(end = 8.dp)
                                )
                            },
                        )
                }

                when {
                    uiState.isChecking -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    uiState.isDownloading -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = uiState.downloadProgress / 100f,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                text = "Mengunduh ${uiState.downloadProgress}%",
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }

                    uiState.downloadedApkPath != null -> {
                        Button(
                            onClick = onClickInstall,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text("Instal pembaruan")
                        }
                    }

                    uiState.isUpdateAvailable -> {
                        Button(
                            onClick = onClickDownload,
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text("Unduh pembaruan")
                        }
                    }

                    else -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            uiState.errorMessage?.let { error ->
                                Text(
                                    text = error,
                                    fontSize = 13.sp,
                                    color = MiuixTheme.colorScheme.error,
                                )
                            }
                            Button(
                                onClick = onClickCheck,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColorsPrimary(),
                            ) {
                                Text(
                                    if (uiState.errorMessage != null) "Coba lagi"
                                    else "Periksa pembaruan"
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
private fun Preview() {
    Content(
        uiState = ForceUpdateUiState(
            currentVersion = "1.0",
            currentVersionCode = 1,
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun CheckingPreview() {
    Content(
        uiState = ForceUpdateUiState(
            isChecking = true
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun UpdateAvailablePreview() {
    Content(
        uiState = ForceUpdateUiState(
            currentVersionCode = 1,
            latestVersionCode = 2,
            isUpdateAvailable = true,
            statusMessage = "Pembaruan tersedia",
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun DownloadingPreview() {
    Content(
        uiState = ForceUpdateUiState(
            currentVersionCode = 1,
            latestVersionCode = 2,
            isDownloading = true,
            downloadProgress = 62,
            statusMessage = "Mengunduh pembaruan...",
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun NoUpdatePreview() {
    Content(
        uiState = ForceUpdateUiState(
            currentVersionCode = 2,
            latestVersionCode = 2,
            statusMessage = "Aplikasi sudah menggunakan versi terbaru",
        )
    )
}
