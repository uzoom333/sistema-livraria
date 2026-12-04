package livraria.desconto;

/** 5% a partir de R$ 100 e 10% a partir de R$ 300. */
public class DescontoProgressivo implements PoliticaDesconto {
    @Override
    public String getNome() {
        return "Progressivo (5% de R$ 100, 10% de R$ 300)";
    }

    @Override
    public double calcularDesconto(double subtotal) {
        if (subtotal >= 300) return subtotal * 0.10;
        if (subtotal >= 100) return subtotal * 0.05;
        return 0;
    }
}
