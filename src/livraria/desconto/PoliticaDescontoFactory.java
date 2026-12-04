package livraria.desconto;

import livraria.modelo.Cliente;

/** Escolhe a estratégia de desconto conforme o cliente. */
public final class PoliticaDescontoFactory {
    private PoliticaDescontoFactory() {
    }

    public static PoliticaDesconto paraCliente(Cliente cliente) {
        if (cliente == null) return new SemDesconto();
        if (cliente.isEstudante()) return new DescontoEstudante();
        return new DescontoProgressivo();
    }
}
