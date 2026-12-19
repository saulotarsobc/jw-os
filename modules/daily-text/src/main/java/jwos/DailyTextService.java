package jwos;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.net.ssl.HttpsURLConnection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

/** Reutilize uma instância por idioma e chame hoje() fora da thread de interface. */
public final class DailyTextService {
    private final String idioma;
    private Leitura cache;

    public DailyTextService(String codigo) {
        idioma = codigo.trim().toUpperCase(Locale.ROOT);
        if (!idioma.matches("[A-Z0-9_-]{1,16}")) {
            throw new IllegalArgumentException("Código de idioma inválido");
        }
    }

    public synchronized Leitura hoje() throws IOException {
        LocalDate dia = LocalDate.now();
        if (cache != null && cache.dia.equals(dia)) return cache;
        cache = ler(baixar(new URL(link(dia))), dia);
        return cache;
    }

    private static Document baixar(URL url) throws IOException {
        for (int i = 0; i < 5; i++) {
            if (!"https".equals(url.getProtocol()) ||
                    !("www.jw.org".equals(url.getHost()) || "wol.jw.org".equals(url.getHost()))) {
                throw new IOException("Destino inesperado");
            }
            HttpsURLConnection c = (HttpsURLConnection) url.openConnection();
            try {
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setInstanceFollowRedirects(false);
                int status = c.getResponseCode();
                String destino = c.getHeaderField("Location");
                if (status >= 300 && status < 400 && destino != null) {
                    url = new URL(url, destino);
                    continue;
                }
                if (status != 200) throw new IOException("HTTP " + status);
                try (InputStream in = c.getInputStream()) {
                    return Jsoup.parse(in, "UTF-8", url.toString());
                }
            } finally {
                c.disconnect();
            }
        }
        throw new IOException("Excesso de redirecionamentos");
    }

    public String link(LocalDate dia) {
        return "https://www.jw.org/finder?srcid=jwlshare&alias=daily-text&date="
                + dia.format(DateTimeFormatter.BASIC_ISO_DATE) + "&wtlocale=" + idioma;
    }

    Leitura ler(Document pagina, LocalDate dia) throws IOException {
        String origem = pagina.select("input#shareBaseUrl").attr("value");
        if (!Pattern.compile("[?&]wtlocale=" + Pattern.quote(idioma) + "(&|$)",
                Pattern.CASE_INSENSITIVE).matcher(origem).find()) {
            throw new IOException("A página não confirmou o idioma " + idioma);
        }
        Element bloco = pagina.selectFirst("#dailyText .tabContent[data-date^=" + dia + "T]");
        if (bloco == null) throw new IOException("Leitura indisponível para " + dia);
        return new Leitura(dia, campo(bloco, "header h2"), campo(bloco, ".themeScrp"),
                campo(bloco, ".bodyTxt"), link(dia));
    }

    private static String campo(Element bloco, String seletor) throws IOException {
        String valor = bloco.select(seletor).text();
        if (valor.isEmpty()) throw new IOException("Campo ausente na leitura: " + seletor);
        return valor;
    }

    public static final class Leitura {
        public final LocalDate dia;
        public final String titulo, versiculo, comentario, link;
        private Leitura(LocalDate dia, String titulo, String versiculo, String comentario, String link) {
            this.dia = dia;
            this.titulo = titulo;
            this.versiculo = versiculo;
            this.comentario = comentario;
            this.link = link;
        }
    }
}
