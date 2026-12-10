package dev.mfm.ren.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.text.Normalizer
import java.util.Locale

/**
 * SAF-backed file listing, deterministic preview generation, and sequential
 * rename execution. Existing direct-child names are reserved throughout a
 * batch: Ren never depends on rename order or temporary intermediate names.
 */
object FileRenamer {

  private val forbiddenBaseNameCharacters =
    setOf('/', '\\', ':', '*', '?', '"', '<', '>', '|')

  fun validateBaseName(value: String): String? {
    if (value.isBlank()) return "Enter a base name."
    if (value.any { it in forbiddenBaseNameCharacters }) {
      return "The base name contains a character that isn't allowed."
    }
    return null
  }

  data class RenameResult(
    val attemptedCount: Int,
    val successCount: Int,
    val unchangedCount: Int,
    val failures: List<String>,
    val uncertain: List<String> = emptyList(),
  )

  private data class Entry(
    val document: DocumentFile,
    val name: String,
    val modified: Long,
  )

  /**
   * Preview uses all direct-child names (including directories and unsupported
   * entries) as reserved names, while only files with readable names enter the
   * rename candidate list. Subdirectories are never traversed.
   */
  fun buildPreview(
    context: Context,
    treeUri: Uri,
    baseName: String,
    order: RenameOrder,
  ): List<RenamePreview> {
    if (validateBaseName(baseName) != null) return emptyList()
    val root = DocumentFile.fromTreeUri(context, treeUri) ?: return emptyList()
    val children =
      try {
        root.listFiles().toList()
      } catch (_: Exception) {
        return emptyList()
      }

    val reserved =
      children.mapNotNull { it.name }.mapTo(mutableSetOf(), ::collisionKey)
    val files =
      children.mapNotNull { doc ->
        try {
          if (!doc.isFile) return@mapNotNull null
          val name = doc.name ?: return@mapNotNull null
          Entry(doc, name, doc.lastModified())
        } catch (_: Exception) {
          null
        }
      }

    val sorted =
      when (order) {
        RenameOrder.OLDEST_FIRST ->
          files.sortedWith(
            compareBy<Entry> { it.modified <= 0L }
              .thenBy { if (it.modified <= 0L) Long.MAX_VALUE else it.modified }
              .thenComparator { a, b -> naturalCompare(a.name, b.name) }
              .thenBy { it.name })
        RenameOrder.NEWEST_FIRST ->
          files.sortedWith(
            compareBy<Entry> { it.modified <= 0L }
              .thenByDescending { if (it.modified <= 0L) 0L else it.modified }
              .thenComparator { a, b -> naturalCompare(a.name, b.name) }
              .thenBy { it.name })
        RenameOrder.NAME_A_TO_Z ->
          files.sortedWith { a, b ->
            naturalCompare(a.name, b.name).takeIf { it != 0 }
              ?: a.name.compareTo(b.name)
          }
        RenameOrder.NAME_Z_TO_A ->
          files.sortedWith { a, b ->
            naturalCompare(b.name, a.name).takeIf { it != 0 }
              ?: b.name.compareTo(a.name)
          }
      }

    var number = 1
    return sorted.map { entry ->
      val extension = extensionOf(entry.name)
      var target: String
      do {
        target = "$baseName-${number.toString().padStart(3, '0')}$extension"
        number++
      } while (collisionKey(target) in reserved && target != entry.name)
      reserved.add(collisionKey(target))

      RenamePreview(
        uri = entry.document.uri,
        originalName = entry.name,
        newName = target,
        lastModified = entry.modified,
      )
    }
  }

  /**
   * Rechecks source identity and target availability immediately before each
   * operation. If a target became occupied after preview, numbering advances
   * until an unused name is found. No overwrite or batch-wide temporary rename.
   */
  fun applyRenames(
    context: Context,
    treeUri: Uri,
    previews: List<RenamePreview>,
  ): RenameResult {
    val root =
      DocumentFile.fromTreeUri(context, treeUri)
        ?: return RenameResult(
          previews.size, 0, 0, previews.map { it.originalName })

    val unchanged = previews.count { it.originalName == it.newName }
    val pending = previews.filter { it.originalName != it.newName }
    val failures = mutableListOf<String>()
    val uncertain = mutableListOf<String>()
    var successes = 0
    val batchReserved =
      try {
        root
          .listFiles()
          .mapNotNull { it.name }
          .mapTo(mutableSetOf(), ::collisionKey)
      } catch (_: Exception) {
        return RenameResult(
          previews.size, 0, unchanged, pending.map { it.originalName })
      }
    // Reserve all planned targets too, so a late collision cannot steal a
    // name already assigned to a later item in this batch.
    previews.forEach { batchReserved += collisionKey(it.newName) }

    pending.forEach { preview ->
      try {
        val children = root.listFiles()
        children
          .mapNotNull { it.name }
          .forEach { batchReserved += collisionKey(it) }
        val source = children.firstOrNull { it.uri == preview.uri }
        if (source == null ||
          source.name != preview.originalName ||
          (preview.lastModified > 0L &&
            source.lastModified() != preview.lastModified)) {
          failures += preview.originalName
          return@forEach
        }

        val extension = extensionOf(preview.originalName)
        val base =
          preview.newName.removeSuffix(extension).substringBeforeLast('-')
        val initialNumber =
          preview.newName
            .removeSuffix(extension)
            .substringAfterLast('-')
            .toIntOrNull() ?: 1

        batchReserved.remove(collisionKey(preview.newName))
        var number = initialNumber
        var target: String
        do {
          target = "$base-${number.toString().padStart(3, '0')}$extension"
          number++
        } while (collisionKey(target) in batchReserved)
        batchReserved += collisionKey(target)

        val renamed = source.renameTo(target)
        if (!renamed) {
          failures += preview.originalName
        } else {
          val verified =
            try {
              root.listFiles().firstOrNull { it.name == target }
            } catch (_: Exception) {
              null
            }
          if (verified != null) successes++
          else uncertain += preview.originalName
        }
      } catch (_: Exception) {
        failures += preview.originalName
      }
    }

    return RenameResult(
      attemptedCount = pending.size,
      successCount = successes,
      unchangedCount = unchanged,
      failures = failures,
      uncertain = uncertain,
    )
  }

  private fun extensionOf(name: String): String {
    val dot = name.lastIndexOf('.')
    return if (dot > 0) name.substring(dot) else ""
  }

  private fun collisionKey(name: String): String =
    Normalizer.normalize(name, Normalizer.Form.NFC).lowercase(Locale.ROOT)

  /** Case-insensitive, numeric-aware comparison (file2 sorts before file10). */
  private fun naturalCompare(left: String, right: String): Int {
    var i = 0
    var j = 0
    while (i < left.length && j < right.length) {
      val a = left[i]
      val b = right[j]
      if (a.isDigit() && b.isDigit()) {
        val aStart = i
        val bStart = j
        while (i < left.length && left[i].isDigit()) i++
        while (j < right.length && right[j].isDigit()) j++
        val aDigits = left.substring(aStart, i).trimStart('0').ifEmpty { "0" }
        val bDigits = right.substring(bStart, j).trimStart('0').ifEmpty { "0" }
        val lengthCompare = aDigits.length.compareTo(bDigits.length)
        if (lengthCompare != 0) return lengthCompare
        val numberCompare = aDigits.compareTo(bDigits)
        if (numberCompare != 0) return numberCompare
      } else {
        val compare = a.lowercaseChar().compareTo(b.lowercaseChar())
        if (compare != 0) return compare
        i++
        j++
      }
    }
    return (left.length - i).compareTo(right.length - j)
  }
}
