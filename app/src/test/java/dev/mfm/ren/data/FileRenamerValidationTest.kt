package dev.mfm.ren.data

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FileRenamerValidationTest {

  @Test
  fun rejectsBlankBaseNames() {
    assertNotNull(FileRenamer.validateBaseName(""))
    assertNotNull(FileRenamer.validateBaseName("   "))
  }

  @Test
  fun rejectsEveryForbiddenCharacter() {
    for (character in listOf("/", "\\", ":", "*", "?", "\"", "<", ">", "|")) {
      assertNotNull(FileRenamer.validateBaseName("holiday$character photos"))
    }
  }

  @Test
  fun acceptsOrdinaryNamesAndHyphens() {
    assertNull(FileRenamer.validateBaseName("holiday-2026"))
    assertNull(FileRenamer.validateBaseName("Family Photos"))
  }
}
