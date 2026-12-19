package org.jwos.preview

import java.io.InputStream
import java.text.Normalizer

private val accents = Regex("\\p{M}+")
private val spaces = Regex("\\s+")
private fun String.searchKey() =
    Normalizer.normalize(lowercase(), Normalizer.Form.NFD).replace(accents, "")

internal class Language(val code: String, val name: String) {
    val key = name.searchKey()
    val label = if (code == "LSB") "Libras" else name
}

internal class LanguageCatalog(input: InputStream) {
    private val languages = input.bufferedReader().useLines { lines ->
        lines.map { line ->
            val (code, name) = line.split('\t', limit = 2)
            Language(code, name)
        }.sortedBy { it.key }.toList()
    }

    fun find(code: String) = languages.firstOrNull { it.code == code }

    fun search(query: String, current: String): List<Language> {
        val term = query.trim().searchKey()
        if (term.isEmpty()) return languages.sortedBy { it.code != current }

        val code = term.uppercase()
        val words = term.split(spaces)
        return languages.filter { language ->
            language.code.contains(code) || words.all { it in language.key }
        }.sortedBy {
            when {
                it.code == code -> 0
                it.key.startsWith(term) -> 1
                it.code.startsWith(code) -> 2
                else -> 3
            }
        }
    }
}
