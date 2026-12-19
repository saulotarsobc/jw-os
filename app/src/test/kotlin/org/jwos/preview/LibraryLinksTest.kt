package org.jwos.preview

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryLinksTest {
    @Test fun abreSelecaoDeLivrosSemCapitulo() {
        assertEquals("https://www.jw.org/finder?wtlocale=T&pub=nwtsty&srctype=wol&srcid=share",
            LibraryLinks.BIBLE)
    }

    @Test fun abreSemanaValidadaNoAparelho() {
        assertEquals("https://www.jw.org/finder?wtlocale=T&alias=meetings&date=2026-12-14&srcid=share",
            LibraryLinks.meetings(LocalDate.of(2026, 12, 19)))
    }

    @Test fun semanaAtravessaViradaDoAno() {
        val monday = LocalDate.of(2026, 12, 28)
        for (offset in 0L..6L) {
            assertEquals("https://www.jw.org/finder?wtlocale=T&alias=meetings&date=2026-12-28&srcid=share",
                LibraryLinks.meetings(monday.plusDays(offset)))
        }
        assertEquals("https://www.jw.org/finder?wtlocale=T&alias=meetings&date=2027-01-04&srcid=share",
            LibraryLinks.meetings(monday.plusDays(7)))
    }
}
