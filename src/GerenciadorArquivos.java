import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GerenciadorArquivos {
    private final String diretorioBase;

    public GerenciadorArquivos(String diretorioBase) {
        this.diretorioBase = diretorioBase;
    }

    public GerenciadorArquivos() {
        this(".");
    }

    public GrafoAlocacao lerArquivoTeste(int numeroTeste) throws IOException {
        String nomeArquivo = String.format("TESTE-%02d.txt", numeroTeste);
        Path caminho = Path.of(diretorioBase, nomeArquivo);

        if (!Files.exists(caminho)) {
            return null;
        }

        try (BufferedReader reader = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            String cabecalho = lerProximaLinhaNaoVazia(reader);
            if (cabecalho == null) {
                return null;
            }
            if (!cabecalho.isEmpty() && cabecalho.charAt(0) == '\uFEFF') {
                cabecalho = cabecalho.substring(1).trim();
            }

            String[] dimensoes = cabecalho.split("\\s+");
            int totalProcessos = Integer.parseInt(dimensoes[0]);
            int totalRecursos = Integer.parseInt(dimensoes[1]);

            GrafoAlocacao grafo = new GrafoAlocacao(totalProcessos, totalRecursos);

            for (int i = 0; i < totalProcessos; i++) {
                String linhaAlocacao = lerProximaLinhaNaoVazia(reader);
                if (linhaAlocacao == null) {
                    break;
                }
                String[] partesAlocacao = linhaAlocacao.split("\\s+");
                NoGrafo processoAlocacao = NoGrafo.criar(partesAlocacao[0]);
                grafo.adicionarNo(processoAlocacao);
                for (int j = 1; j < partesAlocacao.length; j++) {
                    NoGrafo recurso = NoGrafo.criar(partesAlocacao[j]);
                    grafo.adicionarAlocacao(recurso, processoAlocacao);
                }

                String linhaRequisicao = lerProximaLinhaNaoVazia(reader);
                if (linhaRequisicao == null) {
                    break;
                }
                String[] partesRequisicao = linhaRequisicao.split("\\s+");
                NoGrafo processoRequisicao = NoGrafo.criar(partesRequisicao[0]);
                grafo.adicionarNo(processoRequisicao);
                for (int j = 1; j < partesRequisicao.length; j++) {
                    NoGrafo recurso = NoGrafo.criar(partesRequisicao[j]);
                    grafo.adicionarRequisicao(processoRequisicao, recurso);
                }
            }

            return grafo;
        }
    }

    public void salvarResultado(int numeroTeste, List<Impasse> impasses) throws IOException {
        String nomeArquivo = String.format("TESTE-%02d-RESULTADO.txt", numeroTeste);
        Path caminho = Path.of(diretorioBase, nomeArquivo);

        try (BufferedWriter writer = Files.newBufferedWriter(caminho, StandardCharsets.UTF_8)) {
            for (Impasse impasse : impasses) {
                writer.write(impasse.formatarLinha());
                writer.newLine();
            }
        }
    }

    private String lerProximaLinhaNaoVazia(BufferedReader reader) throws IOException {
        String linha = reader.readLine();
        while (linha != null && linha.trim().isEmpty()) {
            linha = reader.readLine();
        }
        return linha == null ? null : linha.trim();
    }
}
