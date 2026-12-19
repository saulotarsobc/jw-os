package jwos

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.IOException
import java.net.URL
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.net.ssl.HttpsURLConnection

/** Reutilize uma instância por idioma e chame hoje() fora da thread de interface. */
class DailyTextService(codigo: String) {
    val idioma = codigo.trim().uppercase().also {
        require(it.matches(Regex("[A-Z0-9_-]{1,16}"))) { "Código de idioma inválido" }
    }
    private var cache: Leitura? = null

    data class Leitura(
        val dia: LocalDate,
        val titulo: String,
        val versiculo: String,
        val comentario: String,
        val link: String
    )

    @Synchronized
    fun hoje(): Leitura {
        val dia = LocalDate.now()
        return cache?.takeIf { it.dia == dia }
            ?: ler(baixar(URL(link(dia))), dia).also { cache = it }
    }

    fun link(dia: LocalDate) =
        "https://www.jw.org/finder?srcid=jwlshare&alias=daily-text&date=" +
            dia.format(DateTimeFormatter.BASIC_ISO_DATE) + "&wtlocale=$idioma"

    private fun baixar(inicio: URL): Document {
        var url = inicio
        repeat(5) {
            if (url.protocol != "https" || url.host !in setOf("www.jw.org", "wol.jw.org"))
                throw IOException("Destino inesperado")
            val conexao = url.openConnection() as HttpsURLConnection
            try {
                conexao.connectTimeout = 10000
                conexao.readTimeout = 15000
                conexao.instanceFollowRedirects = false
                val status = conexao.responseCode
                val destino = conexao.getHeaderField("Location")
                if (status in 300..399 && destino != null) {
                    url = URL(url, destino)
                    return@repeat
                }
                if (status != 200) throw IOException("HTTP $status")
                return conexao.inputStream.use { Jsoup.parse(it, "UTF-8", url.toString()) }
            } finally {
                conexao.disconnect()
            }
        }
        throw IOException("Excesso de redirecionamentos")
    }

    internal fun ler(pagina: Document, dia: LocalDate): Leitura {
        val origem = pagina.select("input#shareBaseUrl").attr("value")
        if (!Regex("[?&]wtlocale=$idioma(&|$)", RegexOption.IGNORE_CASE).containsMatchIn(origem))
            throw IOException("A página não confirmou o idioma $idioma")
        val bloco = pagina.selectFirst("#dailyText .tabContent[data-date^=${dia}T]")
            ?: throw IOException("Leitura indisponível para $dia")
        return Leitura(dia, bloco.campo("header h2"), bloco.campo(".themeScrp"),
            bloco.campo(".bodyTxt"), link(dia))
    }

    private fun Element.campo(seletor: String) = select(seletor).text().ifEmpty {
        throw IOException("Campo ausente na leitura: $seletor")
    }
}
