package livraria.desconto;

/** 15% para estudantes, em qualquer valor. */
public class DescontoEstudante implements PoliticaDesconto {
    public static final double PERCENTUAL = 0.15;

    @Override
    public String getNome() {
        return "Estudante (15%)";
    }

    @Override
    public double calcularDesconto(double subtotal) {
        return subtotal * PERCENTUAL;
    }
}
