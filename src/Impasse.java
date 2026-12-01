import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Impasse implements Comparable<Impasse> {
    private final List<NoGrafo> processos;
    private final List<NoGrafo> recursos;

    public Impasse(Collection<NoGrafo> nosDoCiclo) {
        List<NoGrafo> listaProcessos = new ArrayList<>();
        List<NoGrafo> listaRecursos = new ArrayList<>();

        for (NoGrafo no : nosDoCiclo) {
            if (no.isProcesso()) {
                listaProcessos.add(no);
            } else {
                listaRecursos.add(no);
            }
        }

        Collections.sort(listaProcessos);
        Collections.sort(listaRecursos);

        this.processos = Collections.unmodifiableList(listaProcessos);
        this.recursos = Collections.unmodifiableList(listaRecursos);
    }

    public List<NoGrafo> getProcessos() {
        return processos;
    }

    public List<NoGrafo> getRecursos() {
        return recursos;
    }

    public String formatarLinha() {
        StringBuilder sb = new StringBuilder();
        for (NoGrafo processo : processos) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(processo);
        }
        for (NoGrafo recurso : recursos) {
            if (!sb.isEmpty()) {
                sb.append(' ');
            }
            sb.append(recurso);
        }
        return sb.toString();
    }

    @Override
    public int compareTo(Impasse outro) {
        int cmp = compararListas(this.processos, outro.processos);
        if (cmp != 0) {
            return cmp;
        }
        return compararListas(this.recursos, outro.recursos);
    }

    private static int compararListas(List<NoGrafo> a, List<NoGrafo> b) {
        int tamanhoMinimo = Math.min(a.size(), b.size());
        for (int i = 0; i < tamanhoMinimo; i++) {
            int cmp = a.get(i).compareTo(b.get(i));
            if (cmp != 0) {
                return cmp;
            }
        }
        return Integer.compare(a.size(), b.size());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Impasse outro)) {
            return false;
        }
        return processos.equals(outro.processos) && recursos.equals(outro.recursos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(processos, recursos);
    }

    @Override
    public String toString() {
        return formatarLinha();
    }
}
