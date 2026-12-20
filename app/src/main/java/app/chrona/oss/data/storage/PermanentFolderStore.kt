package app.chrona.oss.data.storage

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class StorageSyncStatus(
    val locationLabel: String = "Documents/Chrona/chrona_data.json",
    val isCustomFolder: Boolean = false,
    val lastSyncedAt: Long? = null,
    val lastRecordCount: Int = 0,
    val message: String = "Ready"
)

/**
 * Manages Chrona's permanent, user-visible on-device data folder.
 *
 * - Default (zero setup, zero Play Store special permissions):
 *   Creates & maintains `Documents/Chrona/chrona_data.json` automatically via
 *   MediaStore (Android 10+) or direct File API (Android 8–9).
 * - Optional Custom Folder (SAF OpenDocumentTree):
 *   When the user picks a folder (e.g. to reconnect after a reinstall or sync with
 *   Syncthing / SD card), Chrona persists access and reads/writes it on every launch.
 */
class PermanentFolderStore(private val context: Context) {

    companion object {
        const val FOLDER_NAME = "Chrona"
        const val FILE_NAME = "chrona_data.json"
        private const val RELATIVE_PATH = "Documents/Chrona/"
    }

    suspend fun writeSnapshot(snapshot: ChronaBackupSnapshot, customTreeUri: String?): StorageSyncStatus =
        withContext(Dispatchers.IO) {
            val json = ChronaBackupCodec.encode(snapshot)
            try {
                if (!customTreeUri.isNullOrBlank()) {
                    val uri = Uri.parse(customTreeUri)
                    writeToSafTree(uri, json)
                    StorageSyncStatus(
                        locationLabel = friendlyTreeLabel(uri),
                        isCustomFolder = true,
                        lastSyncedAt = System.currentTimeMillis(),
                        lastRecordCount = snapshot.totalRecords,
                        message = "Saved to custom folder"
                    )
                } else {
                    writeToDocumentsChrona(json)
                    StorageSyncStatus(
                        locationLabel = "Documents/Chrona/$FILE_NAME",
                        isCustomFolder = false,
                        lastSyncedAt = System.currentTimeMillis(),
                        lastRecordCount = snapshot.totalRecords,
                        message = "Auto-saved locally"
                    )
                }
            } catch (e: Exception) {
                StorageSyncStatus(
                    locationLabel = if (!customTreeUri.isNullOrBlank()) "Custom folder" else "Documents/Chrona/$FILE_NAME",
                    isCustomFolder = !customTreeUri.isNullOrBlank(),
                    message = "Sync paused: ${e.message ?: "storage unavailable"}"
                )
            }
        }

    suspend fun readSnapshot(customTreeUri: String?): Pair<ChronaBackupSnapshot?, StorageSyncStatus> =
        withContext(Dispatchers.IO) {
            try {
                val raw = if (!customTreeUri.isNullOrBlank()) {
                    val uri = Uri.parse(customTreeUri)
                    readFromSafTree(uri)
                } else {
                    readFromDocumentsChrona()
                }
                if (raw.isNullOrBlank()) {
                    return@withContext null to StorageSyncStatus(
                        locationLabel = if (!customTreeUri.isNullOrBlank()) friendlyTreeLabel(Uri.parse(customTreeUri)) else "Documents/Chrona/$FILE_NAME",
                        isCustomFolder = !customTreeUri.isNullOrBlank(),
                        message = "Folder ready"
                    )
                }
                val parsed = ChronaBackupCodec.decode(raw)
                parsed to StorageSyncStatus(
                    locationLabel = if (!customTreeUri.isNullOrBlank()) friendlyTreeLabel(Uri.parse(customTreeUri)) else "Documents/Chrona/$FILE_NAME",
                    isCustomFolder = !customTreeUri.isNullOrBlank(),
                    lastSyncedAt = parsed.exportedAt,
                    lastRecordCount = parsed.totalRecords,
                    message = "Loaded ${parsed.totalRecords} records"
                )
            } catch (e: Exception) {
                null to StorageSyncStatus(
                    locationLabel = if (!customTreeUri.isNullOrBlank()) "Custom folder" else "Documents/Chrona/$FILE_NAME",
                    isCustomFolder = !customTreeUri.isNullOrBlank(),
                    message = "Read skipped: ${e.message ?: "unavailable"}"
                )
            }
        }

    private fun friendlyTreeLabel(treeUri: Uri): String {
        val docId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrDefault("")
        val clean = docId.substringAfter(':').ifBlank { "Selected folder" }
        return "$clean/$FILE_NAME"
    }

    // --- Default permanent folder: Documents/Chrona/chrona_data.json ---

    private fun writeToDocumentsChrona(json: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val existingUri = findMediaStoreFile()
            val targetUri = existingUri ?: run {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, FILE_NAME)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, RELATIVE_PATH)
                }
                resolver.insert(MediaStore.Files.getContentUri("external"), values)
                    ?: error("Could not create Documents/Chrona/$FILE_NAME")
            }
            resolver.openOutputStream(targetUri, "wt")?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open output stream")
        } else {
            @Suppress("DEPRECATION")
            val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val dir = File(docs, FOLDER_NAME)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, FILE_NAME)
            file.writeText(json, Charsets.UTF_8)
        }
    }

    private fun readFromDocumentsChrona(): String? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val uri = findMediaStoreFile() ?: return null
            context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
        } else {
            @Suppress("DEPRECATION")
            val docs = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val file = File(File(docs, FOLDER_NAME), FILE_NAME)
            if (file.exists()) file.readText(Charsets.UTF_8) else null
        }
    }

    private fun findMediaStoreFile(): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val collection = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.RELATIVE_PATH
        )
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?"
        val args = arrayOf(FILE_NAME, RELATIVE_PATH)
        context.contentResolver.query(collection, projection, selection, args, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                return ContentUris.withAppendedId(collection, id)
            }
        }
        return null
    }

    // --- SAF OpenDocumentTree (survives uninstall/reinstall & works anywhere) ---

    private fun findChildInSafTree(treeUri: Uri, displayName: String): Uri? {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME
        )
        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIdx) == displayName) {
                    return DocumentsContract.buildDocumentUriUsingTree(treeUri, cursor.getString(idIdx))
                }
            }
        }
        return null
    }

    private fun writeToSafTree(treeUri: Uri, json: String) {
        val resolver = context.contentResolver
        val existing = findChildInSafTree(treeUri, FILE_NAME)
        val target = existing ?: run {
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            DocumentsContract.createDocument(resolver, parentDocUri, "application/json", FILE_NAME)
                ?: error("Could not create $FILE_NAME in selected folder")
        }
        resolver.openOutputStream(target, "wt")?.use { out ->
            out.write(json.toByteArray(Charsets.UTF_8))
            out.flush()
        } ?: error("Could not write to selected folder")
    }

    private fun readFromSafTree(treeUri: Uri): String? {
        val child = findChildInSafTree(treeUri, FILE_NAME) ?: return null
        return context.contentResolver.openInputStream(child)?.use {
            it.readBytes().toString(Charsets.UTF_8)
        }
    }
}
