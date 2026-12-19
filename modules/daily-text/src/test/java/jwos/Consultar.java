package jwos;

public class Consultar {
    public static void main(String[] args) throws Exception {
        DailyTextService service = new DailyTextService(args[0]);
        DailyTextService.Leitura leitura = service.hoje();
        System.out.println(leitura.titulo);
        System.out.println(leitura.versiculo);
        System.out.println("Comentário recebido (" + leitura.comentario.length() + " caracteres)");
        System.out.println(leitura.link);
        if (service.hoje() != leitura) throw new AssertionError("Cache");
    }
}
