package livraria.desconto;

/** Padrão Strategy: cada política calcula o desconto de um jeito. */
public interface PoliticaDesconto {
    String getNome();

    double calcularDesconto(double subtotal);
}
