package dev.mfm.ren.data

/** Supported deterministic ordering modes for a batch preview. */
enum class RenameOrder(val label: String) {
  OLDEST_FIRST("Modified date · oldest first"),
  NEWEST_FIRST("Modified date · newest first"),
  NAME_A_TO_Z("Name · A to Z"),
  NAME_Z_TO_A("Name · Z to A"),
}
