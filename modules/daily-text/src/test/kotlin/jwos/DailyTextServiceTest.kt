package jwos

import org.jsoup.Jsoup
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

class DailyTextServiceTest {
    private val service = DailyTextService(" t ")
    private val date = LocalDate.of(2026, 12, 19)
    private val pagina = Jsoup.parse("""
        <input id=shareBaseUrl value='?wtlocale=T&date=x'>
        <div id=dailyText>
            <div class=tabContent data-date='2026-12-18T00:00:00Z'>Outro</div>
            <div class=tabContent data-date='2026-12-19T00:00:00Z'>
                <header><h2>Sábado</h2></header>
                <p class=themeScrp>Teste <a>1</a></p>
                <div class=bodyTxt>Comentário</div>
            </div>
        </div>
    """)

    @Test fun selecionaDiaLocal() {
        val l = service.ler(pagina, date)
        assertEquals("Sábado", l.titulo)
        assertEquals("Teste 1", l.versiculo)
        assertEquals("Comentário", l.comentario)
        assertTrue(l.link.endsWith("date=20261219&wtlocale=T"))
    }

    @Test(expected = IOException::class) fun recusaOutroIdioma() {
        DailyTextService("LSB").ler(pagina, date)
    }

    @Test(expected = IOException::class) fun recusaOutroDia() {
        service.ler(pagina, date.plusDays(1))
    }

    @Test(expected = IllegalArgumentException::class) fun recusaParametrosExtras() {
        DailyTextService("T&date=1")
    }
}
