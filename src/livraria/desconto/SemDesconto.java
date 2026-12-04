package livraria.desconto;

public class SemDesconto implements PoliticaDesconto {
    @Override
    public String getNome() {
        return "Sem desconto";
    }

    @Override
    public double calcularDesconto(double subtotal) {
        return 0;
    }
}
