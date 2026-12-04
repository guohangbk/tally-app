package io.github.guohangbk.tally.ui.backup

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.guohangbk.tally.data.preferences.TallySettings
import io.github.guohangbk.tally.data.storage.PublicDownloads
import io.github.guohangbk.tally.di.AppGraph
import io.github.guohangbk.tally.domain.model.BackupManifest
import io.github.guohangbk.tally.domain.model.TallyError
import io.github.guohangbk.tally.domain.model.WebDavConfig
import io.github.guohangbk.tally.domain.model.WebDavFile
import io.github.guohangbk.tally.domain.sha256Hex
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 恢复前的待确认状态：已经读到明文清单，等用户输入密码。 */
data class PendingRestore(
    val manifest: BackupManifest,
    val bytes: ByteArray,
    val sourceName: String,
)

/** 一个已经落在公共「下载/Tally」里的备份包。 */
data class SavedBackup(
    val fileName: String,
    val uri: Uri,
    val absolutePath: String,
    val sizeBytes: Long,
    val digest: String,
    val createdAt: Long,
    val billCount: Int,
    val includesImages: Boolean,
)

data class BackupUiState(
    val settings: TallySettings = TallySettings.DEFAULT,
    val webDav: WebDavConfig = WebDavConfig(),
    val hasWebDavPassword: Boolean = false,
    val imageEstimateBytes: Long = 0L,
    val includeImages: Boolean = false,
    val busy: Boolean = false,
    val notice: String? = null,
    val error: String? = null,
    val exportResult: SavedBackup? = null,
    val history: List<SavedBackup> = emptyList(),
    val pendingRestore: PendingRestore? = null,
    val remoteFiles: List<WebDavFile> = emptyList(),
    val remoteLoaded: Boolean = false,
)

/**
 * P19 备份与同步。导出的包写进公共「下载/Tally」，屏上印出完整路径——
 * 藏在应用私有目录里等于没备份，换机时拿不到那个文件。
 */
class BackupViewModel(
    private val graph: AppGraph,
    private val context: Context,
) : ViewModel() {
    private val local = MutableStateFlow(BackupUiState())
    private val remote = MutableStateFlow<List<WebDavFile>>(emptyList())
    private val remoteLoaded = MutableStateFlow(false)

    val state: StateFlow<BackupUiState> = combine(
        combine(graph.preferences.settings, graph.webDavRepository.config) { settings, webDav ->
            settings to webDav
        },
        combine(local, remote, remoteLoaded) { current, files, loaded ->
            Triple(current, files, loaded)
        },
    ) { (settings, webDav), (current, files, loaded) ->
        current.copy(
            settings = settings,
            webDav = webDav,
            hasWebDavPassword = graph.webDavRepository.hasPassword(),
            remoteFiles = files,
            remoteLoaded = loaded,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BackupUiState())

    init {
        refreshHistory()
        refreshEstimate()
    }

    fun setIncludeImages(value: Boolean) {
        local.value = local.value.copy(includeImages = value)
        refreshEstimate()
    }

    fun clearMessages() {
        local.value = local.value.copy(notice = null, error = null)
    }

    fun dismissExport() {
        local.value = local.value.copy(exportResult = null)
    }

    /** 备份历史就是下载目录里那批 .tally 文件：本地优先，不额外建表。 */
    fun refreshHistory() {
        viewModelScope.launch {
            val rows = withContext(Dispatchers.IO) {
                runCatching {
                    PublicDownloads.list(context, ".tally").map { file ->
                        SavedBackup(
                            fileName = file.name,
                            uri = file.uri,
                            absolutePath = file.location,
                            sizeBytes = file.sizeBytes,
                            digest = "",
                            createdAt = file.writtenAt,
                            billCount = 0,
                            includesImages = false,
                        )
                    }
                }.getOrDefault(emptyList())
            }
            local.value = local.value.copy(history = rows)
        }
    }

    fun export(password: String) = runAction {
        val result = withContext(Dispatchers.IO) {
            graph.backupService.export(
                io.github.guohangbk.tally.domain.model.BackupOptions(
                    password = password,
                    includeImages = local.value.includeImages,
                ),
            )
        }
        val saved = withContext(Dispatchers.IO) {
            write(result.fileName, result.bytes).copy(digest = sha256Hex(result.bytes).take(12))
        }
        graph.preferences.setLastBackupAt(result.manifest.createdAt)
        local.value = local.value.copy(
            exportResult = saved.copy(
                billCount = result.manifest.billCount,
                includesImages = result.manifest.includesImages,
            ),
            notice = "备份已生成 · ${result.manifest.billCount} 笔账单",
        )
        refreshHistory()
    }

    /** 先读清单，不要求密码；确认页展示备份时间与是否含图片。 */
    fun prepareRestore(bytes: ByteArray, sourceName: String) {
        viewModelScope.launch {
            try {
                val manifest = withContext(Dispatchers.IO) { graph.backupService.inspect(bytes) }
                local.value = local.value.copy(pendingRestore = PendingRestore(manifest, bytes, sourceName), error = null)
            } catch (error: TallyError) {
                local.value = local.value.copy(error = error.message)
            } catch (error: Exception) {
                local.value = local.value.copy(error = error.message ?: "无法读取该备份包")
            }
        }
    }

    fun cancelRestore() {
        local.value = local.value.copy(pendingRestore = null)
    }

    /**
     * 恢复成功后顺带替用户收尾首次引导：库里已经有账本和账单了，
     * 再把 `onboarding_completed` 留着 false 会让每次冷启动都退回引导页。
     */
    fun restore(password: String, onRestored: () -> Unit = {}) {
        val pending = local.value.pendingRestore ?: return
        runAction {
            // 恢复会整库替换，重活留在 IO；completeOnboarding、状态回流与导航必须回主线程。
            val result = withContext(Dispatchers.IO) {
                graph.backupService.restore(pending.bytes, password)
            }
            graph.preferences.completeOnboarding()
            graph.notifyDataReplaced()
            local.value = local.value.copy(
                pendingRestore = null,
                notice = "恢复完成 · ${result.restoredBills} 笔账单",
            )
            onRestored()
        }
    }

    fun testWebDav(config: WebDavConfig, password: String) = runAction {
        val result = withContext(Dispatchers.IO) { graph.webDavRepository.test(config, password) }
        local.value = local.value.copy(notice = result.message)
        if (!result.success) throw IllegalStateException(result.message)
    }

    /** 配置页的「测试并保存」：只有测试通过，WebDavRepository 才写入 DataStore 与 Keystore。 */
    fun saveWebDav(config: WebDavConfig, password: String) = testWebDav(config, password)

    fun refreshRemote() = runAction {
        remote.value = withContext(Dispatchers.IO) { graph.webDavRepository.list() }
        remoteLoaded.value = true
        local.value = local.value.copy(notice = "远端文件 ${remote.value.size} 个")
    }

    fun uploadToWebDav(password: String) = runAction {
        val result = withContext(Dispatchers.IO) {
            graph.backupService.export(
                io.github.guohangbk.tally.domain.model.BackupOptions(
                    password = password,
                    includeImages = local.value.includeImages,
                ),
            )
        }
        withContext(Dispatchers.IO) {
            write(result.fileName, result.bytes)
            graph.webDavRepository.upload(result.fileName, result.bytes)
        }
        remote.value = withContext(Dispatchers.IO) {
            runCatching { graph.webDavRepository.list() }.getOrDefault(remote.value)
        }
        remoteLoaded.value = true
        local.value = local.value.copy(notice = "已上传 ${result.fileName}")
        refreshHistory()
    }

    fun downloadFromWebDav(file: WebDavFile) = runAction {
        val (bytes, manifest) = withContext(Dispatchers.IO) {
            val data = graph.webDavRepository.download(file.name)
            data to graph.backupService.inspect(data)
        }
        local.value = local.value.copy(
            pendingRestore = PendingRestore(manifest, bytes, file.name),
            notice = "已下载 ${file.name}，请确认后恢复",
        )
    }

    private suspend fun write(fileName: String, bytes: ByteArray): SavedBackup {
        val saved = PublicDownloads.write(context, fileName, "application/octet-stream", bytes)
        return SavedBackup(
            fileName = saved.name,
            uri = saved.uri,
            absolutePath = saved.location,
            sizeBytes = saved.sizeBytes,
            digest = "",
            createdAt = saved.writtenAt,
            billCount = 0,
            includesImages = false,
        )
    }

    private fun refreshEstimate() {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) { graph.backupService.estimate(local.value.includeImages) }
            local.value = local.value.copy(imageEstimateBytes = bytes)
        }
    }

    private fun runAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            local.value = local.value.copy(busy = true, error = null)
            try {
                // 这里保持主线程：block 里的状态回流与 onRestored 导航都在主线程执行；
                // 真正读写磁盘、数据库与网络的片段由各 action 自己 withContext(IO)。
                block()
                local.value = local.value.copy(busy = false)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: TallyError) {
                local.value = local.value.copy(busy = false, error = error.message)
            } catch (error: Exception) {
                local.value = local.value.copy(busy = false, error = error.message ?: "操作没有完成")
            }
        }
    }
}
