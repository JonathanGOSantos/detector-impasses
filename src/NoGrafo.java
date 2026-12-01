public record NoGrafo(TipoNo tipo, int numero) implements Comparable<NoGrafo> {

    public static NoGrafo criar(String identificador) {
        String texto = identificador.trim().toUpperCase();
        if (texto.length() < 2) {
            throw new IllegalArgumentException("Identificador de no invalido: " + identificador);
        }

        char prefixo = texto.charAt(0);
        int numero = Integer.parseInt(texto.substring(1));

        if (prefixo == 'P') {
            return new NoGrafo(TipoNo.PROCESSO, numero);
        }
        if (prefixo == 'R') {
            return new NoGrafo(TipoNo.RECURSO, numero);
        }
        throw new IllegalArgumentException("Identificador de no invalido: " + identificador);
    }

    public boolean isProcesso() {
        return tipo == TipoNo.PROCESSO;
    }

    public boolean isRecurso() {
        return tipo == TipoNo.RECURSO;
    }

    @Override
    public int compareTo(NoGrafo outro) {
        int comparacaoTipo = this.tipo.compareTo(outro.tipo);
        if (comparacaoTipo != 0) {
            return comparacaoTipo;
        }
        return Integer.compare(this.numero, outro.numero);
    }

    @Override
    public String toString() {
        return (tipo == TipoNo.PROCESSO ? "P" : "R") + numero;
    }
}
