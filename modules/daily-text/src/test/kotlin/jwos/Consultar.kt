package jwos

fun main(args: Array<String>) {
    val service = DailyTextService(args.firstOrNull() ?: "T")
    val leitura = service.hoje()
    println(leitura.titulo)
    println(leitura.versiculo)
    println("Comentário recebido (${leitura.comentario.length} caracteres)")
    println(leitura.link)
    check(service.hoje() === leitura) { "Falha no cache" }
}
