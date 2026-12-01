import java.util.List;

public class Main {
    private static final String DIRETORIO_TESTES = "F:\\";

    public static void main(String[] args) {
        GerenciadorArquivos gerenciador = new GerenciadorArquivos(DIRETORIO_TESTES);
        DetectorImpasses detector = new DetectorImpasses();

        for (int numeroTeste = 1; numeroTeste <= 10; numeroTeste++) {
            try {
                GrafoAlocacao grafo = gerenciador.lerArquivoTeste(numeroTeste);
                if (grafo == null) {
                    continue;
                }

                List<Impasse> impasses = detector.detectar(grafo);
                gerenciador.salvarResultado(numeroTeste, impasses);
            } catch (Exception e) {
                System.err.printf("Erro ao processar TESTE-%02d.txt: %s%n", numeroTeste, e.getMessage());
            }
        }

        exibirAvestruz();
    }

    private static void exibirAvestruz() {
        System.out.println("""

                            .-""\""-.
                      _..--'        '-.
                    .'  .-'   .--.     '.
                   (   (     (    )      \\
                    '-. '-.   '--'    _   \\
                       '--.'---------' \\   \\
                            \\  \\        \\   \\
                             \\  \\        \\   \\
                             /  /         |   |
                            /  /          |   |
                          _/ _/_        .'|   |'.
                    _____(__/__/_______/  |   |  \\_____
                           . . .   . .   . . .   . .

                       [ ALGORITMO DO AVESTRUZ ATIVADO ]
                 Impasses detectados e salvos nos arquivos!
                 (Para resolver... finja que nao viu nada!)
                """);
    }
}
