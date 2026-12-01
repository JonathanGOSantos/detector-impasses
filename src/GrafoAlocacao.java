import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class GrafoAlocacao {
    private final int totalProcessos;
    private final int totalRecursos;
    private final Map<NoGrafo, Set<NoGrafo>> adjacencias;

    public GrafoAlocacao(int totalProcessos, int totalRecursos) {
        this.totalProcessos = totalProcessos;
        this.totalRecursos = totalRecursos;
        this.adjacencias = new TreeMap<>();
    }

    public void adicionarNo(NoGrafo no) {
        adjacencias.putIfAbsent(no, new LinkedHashSet<>());
    }

    public void adicionarAlocacao(NoGrafo recurso, NoGrafo processo) {
        adicionarAresta(recurso, processo);
    }

    public void adicionarRequisicao(NoGrafo processo, NoGrafo recurso) {
        adicionarAresta(processo, recurso);
    }

    private void adicionarAresta(NoGrafo origem, NoGrafo destino) {
        adjacencias.computeIfAbsent(origem, k -> new LinkedHashSet<>()).add(destino);
        adjacencias.putIfAbsent(destino, new LinkedHashSet<>());
    }

    public List<NoGrafo> getNos() {
        return new ArrayList<>(adjacencias.keySet());
    }

    public Set<NoGrafo> getVizinhos(NoGrafo no) {
        return adjacencias.getOrDefault(no, Collections.emptySet());
    }

    public int getTotalProcessos() {
        return totalProcessos;
    }

    public int getTotalRecursos() {
        return totalRecursos;
    }
}
