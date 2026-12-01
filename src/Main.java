import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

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
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        BufferedImage imagem = carregarImagemAvestruz();
        if (imagem == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Algoritmo do Avestruz");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            JPanel painel = new JPanel(new BorderLayout(0, 12));
            painel.setBackground(Color.WHITE);
            painel.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

            JLabel labelImagem = new JLabel(new ImageIcon(imagem), SwingConstants.CENTER);
            JLabel labelTexto = new JLabel(
                "<html><div style='text-align:center;'>Algoritmo do Avestruz ativado!<br>Impasses detectados e salvos nos arquivos.</div></html>",
                SwingConstants.CENTER
            );
            labelTexto.setFont(new Font("SansSerif", Font.BOLD, 14));

            painel.add(labelImagem, BorderLayout.CENTER);
            painel.add(labelTexto, BorderLayout.SOUTH);

            janela.setContentPane(painel);
            janela.pack();
            janela.setResizable(false);
            janela.setLocationRelativeTo(null);
            janela.setAlwaysOnTop(true);
            janela.setVisible(true);
        });
    }

    private static BufferedImage carregarImagemAvestruz() {
        try (InputStream stream = Main.class.getResourceAsStream("/avestruz.png")) {
            if (stream != null) {
                return ImageIO.read(stream);
            }
        } catch (IOException ignored) {
        }

        List<Path> caminhosAlternativos = List.of(
            Path.of("src", "avestruz.png"),
            Path.of("avestruz.png")
        );
        for (Path caminho : caminhosAlternativos) {
            if (Files.exists(caminho)) {
                try {
                    return ImageIO.read(caminho.toFile());
                } catch (IOException ignored) {
                }
            }
        }

        return null;
    }
}
