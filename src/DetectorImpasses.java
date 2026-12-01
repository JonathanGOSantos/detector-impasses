import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class DetectorImpasses {

    private static class EstadoTarjan {
        final int no;
        int proximoVizinho;

        EstadoTarjan(int no) {
            this.no = no;
            this.proximoVizinho = 0;
        }
    }

    private static class EstadoBusca {
        final int no;
        int proximoVizinho;
        boolean encontrouCiclo;

        EstadoBusca(int no) {
            this.no = no;
            this.proximoVizinho = 0;
            this.encontrouCiclo = false;
        }
    }

    public List<Impasse> detectar(GrafoAlocacao grafo) {
        List<NoGrafo> nos = grafo.getNos();
        int totalNos = nos.size();
        if (totalNos == 0) {
            return Collections.emptyList();
        }

        Map<NoGrafo, Integer> indicePorNo = new HashMap<>(totalNos);
        for (int i = 0; i < totalNos; i++) {
            indicePorNo.put(nos.get(i), i);
        }

        Map<Integer, List<Integer>> grafoIndexado = new LinkedHashMap<>(totalNos);
        for (int i = 0; i < totalNos; i++) {
            List<Integer> vizinhos = new ArrayList<>();
            for (NoGrafo vizinho : grafo.getVizinhos(nos.get(i))) {
                vizinhos.add(indicePorNo.get(vizinho));
            }
            Collections.sort(vizinhos);
            grafoIndexado.put(i, vizinhos);
        }

        Set<Impasse> impasses = new TreeSet<>();
        Deque<List<Integer>> filaComponentes = new ArrayDeque<>(encontrarComponentesComCiclo(grafoIndexado));

        while (!filaComponentes.isEmpty()) {
            List<Integer> componente = filaComponentes.poll();
            Map<Integer, List<Integer>> subgrafo = extrairSubgrafo(grafoIndexado, componente);
            int noInicial = componente.get(0);

            buscarCiclosAPartirDe(noInicial, subgrafo, impasses, nos);

            if (componente.size() > 2) {
                List<Integer> restantes = componente.subList(1, componente.size());
                Map<Integer, List<Integer>> subgrafoRestante = extrairSubgrafo(grafoIndexado, restantes);
                filaComponentes.addAll(encontrarComponentesComCiclo(subgrafoRestante));
            }
        }

        return new ArrayList<>(impasses);
    }

    private Map<Integer, List<Integer>> extrairSubgrafo(
            Map<Integer, List<Integer>> grafoCompleto,
            List<Integer> nosSelecionados) {

        Set<Integer> conjuntoNos = new HashSet<>(nosSelecionados);
        Map<Integer, List<Integer>> subgrafo = new LinkedHashMap<>(nosSelecionados.size());

        for (int no : nosSelecionados) {
            List<Integer> vizinhosFiltrados = new ArrayList<>();
            for (int vizinho : grafoCompleto.get(no)) {
                if (conjuntoNos.contains(vizinho)) {
                    vizinhosFiltrados.add(vizinho);
                }
            }
            subgrafo.put(no, vizinhosFiltrados);
        }

        return subgrafo;
    }

    private List<List<Integer>> encontrarComponentesComCiclo(Map<Integer, List<Integer>> subgrafo) {
        List<List<Integer>> componentes = new ArrayList<>();
        Map<Integer, Integer> indice = new HashMap<>();
        Map<Integer, Integer> menorAlcance = new HashMap<>();
        Deque<Integer> pilhaTarjan = new ArrayDeque<>();
        Set<Integer> naPilhaTarjan = new HashSet<>();
        Deque<EstadoTarjan> pilhaDfs = new ArrayDeque<>();
        int tempo = 0;

        for (int noInicial : subgrafo.keySet()) {
            if (indice.containsKey(noInicial)) {
                continue;
            }

            indice.put(noInicial, tempo);
            menorAlcance.put(noInicial, tempo);
            tempo++;
            pilhaTarjan.push(noInicial);
            naPilhaTarjan.add(noInicial);
            pilhaDfs.push(new EstadoTarjan(noInicial));

            while (!pilhaDfs.isEmpty()) {
                EstadoTarjan estado = pilhaDfs.peek();
                int atual = estado.no;
                List<Integer> vizinhos = subgrafo.get(atual);

                if (estado.proximoVizinho < vizinhos.size()) {
                    int vizinho = vizinhos.get(estado.proximoVizinho++);
                    if (!indice.containsKey(vizinho)) {
                        indice.put(vizinho, tempo);
                        menorAlcance.put(vizinho, tempo);
                        tempo++;
                        pilhaTarjan.push(vizinho);
                        naPilhaTarjan.add(vizinho);
                        pilhaDfs.push(new EstadoTarjan(vizinho));
                    } else if (naPilhaTarjan.contains(vizinho)) {
                        menorAlcance.put(atual, Math.min(menorAlcance.get(atual), indice.get(vizinho)));
                    }
                } else {
                    pilhaDfs.pop();
                    if (!pilhaDfs.isEmpty()) {
                        int pai = pilhaDfs.peek().no;
                        menorAlcance.put(pai, Math.min(menorAlcance.get(pai), menorAlcance.get(atual)));
                    }

                    if (menorAlcance.get(atual).equals(indice.get(atual))) {
                        List<Integer> componente = new ArrayList<>();
                        int noRemovido;
                        do {
                            noRemovido = pilhaTarjan.pop();
                            naPilhaTarjan.remove(noRemovido);
                            componente.add(noRemovido);
                        } while (noRemovido != atual);

                        if (componente.size() >= 2 || subgrafo.get(atual).contains(atual)) {
                            Collections.sort(componente);
                            componentes.add(componente);
                        }
                    }
                }
            }
        }

        return componentes;
    }

    private void buscarCiclosAPartirDe(
            int inicio,
            Map<Integer, List<Integer>> subgrafo,
            Set<Impasse> impasses,
            List<NoGrafo> nos) {

        Set<Integer> bloqueados = new HashSet<>();
        Map<Integer, Set<Integer>> mapaBloqueio = new HashMap<>();
        List<Integer> caminho = new ArrayList<>();
        Deque<EstadoBusca> pilha = new ArrayDeque<>();

        pilha.push(new EstadoBusca(inicio));
        caminho.add(inicio);
        bloqueados.add(inicio);

        while (!pilha.isEmpty()) {
            EstadoBusca estado = pilha.peek();
            int atual = estado.no;
            List<Integer> vizinhos = subgrafo.get(atual);

            if (estado.proximoVizinho < vizinhos.size()) {
                int vizinho = vizinhos.get(estado.proximoVizinho++);
                if (vizinho == inicio) {
                    List<NoGrafo> nosDoCiclo = new ArrayList<>(caminho.size());
                    for (int idx : caminho) {
                        nosDoCiclo.add(nos.get(idx));
                    }
                    impasses.add(new Impasse(nosDoCiclo));
                    estado.encontrouCiclo = true;
                } else if (!bloqueados.contains(vizinho)) {
                    pilha.push(new EstadoBusca(vizinho));
                    caminho.add(vizinho);
                    bloqueados.add(vizinho);
                }
            } else {
                pilha.pop();
                if (estado.encontrouCiclo) {
                    desbloquear(atual, bloqueados, mapaBloqueio);
                    if (!pilha.isEmpty()) {
                        pilha.peek().encontrouCiclo = true;
                    }
                } else {
                    for (int vizinho : vizinhos) {
                        mapaBloqueio.computeIfAbsent(vizinho, k -> new HashSet<>()).add(atual);
                    }
                }
                caminho.remove(caminho.size() - 1);
            }
        }
    }

    private void desbloquear(int noInicial, Set<Integer> bloqueados, Map<Integer, Set<Integer>> mapaBloqueio) {
        Deque<Integer> pilha = new ArrayDeque<>();
        pilha.push(noInicial);

        while (!pilha.isEmpty()) {
            int atual = pilha.pop();
            bloqueados.remove(atual);
            Set<Integer> dependentes = mapaBloqueio.remove(atual);
            if (dependentes != null) {
                for (int dependente : dependentes) {
                    if (bloqueados.contains(dependente)) {
                        pilha.push(dependente);
                    }
                }
            }
        }
    }
}
