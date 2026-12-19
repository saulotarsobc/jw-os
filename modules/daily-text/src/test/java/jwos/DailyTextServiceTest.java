package jwos;

import java.io.IOException;
import java.time.LocalDate;
import org.jsoup.Jsoup;
import org.junit.Test;
import static org.junit.Assert.*;

public class DailyTextServiceTest {
    private final DailyTextService service = new DailyTextService(" t ");
    private final LocalDate date = LocalDate.of(2026, 12, 19);
    private final String html = "<input id=shareBaseUrl value='?wtlocale=T&date=x'>"
            + "<div id=dailyText><div class=tabContent data-date='2026-12-18T00:00:00Z'>Outro</div>"
            + "<div class=tabContent data-date='2026-12-19T00:00:00Z'>"
            + "<header><h2>Sábado</h2></header><p class=themeScrp>Teste <a>1</a></p>"
            + "<div class=bodyTxt>Comentário</div></div></div>";

    @Test public void selecionaDiaLocal() throws IOException {
        DailyTextService.Leitura l = service.ler(Jsoup.parse(html), date);
        assertEquals("Sábado", l.titulo);
        assertEquals("Teste 1", l.versiculo);
        assertEquals("Comentário", l.comentario);
        assertTrue(l.link.endsWith("date=20261219&wtlocale=T"));
    }
    @Test(expected=IOException.class) public void recusaOutroIdioma() throws IOException {
        new DailyTextService("LSB").ler(Jsoup.parse(html), date);
    }
    @Test(expected=IOException.class) public void recusaOutroDia() throws IOException {
        service.ler(Jsoup.parse(html), date.plusDays(1));
    }
    @Test(expected=IllegalArgumentException.class) public void recusaParametrosExtras() {
        new DailyTextService("T&date=1");
    }
}
