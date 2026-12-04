package livraria.modelo;

public final class Validacao {
    private Validacao() {
    }

    public static String obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " é obrigatório");
        return valor.trim();
    }

    public static int inteiro(String valor, String campo) {
        try {
            return Integer.parseInt(obrigatorio(valor, campo));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " deve ser um número inteiro");
        }
    }

    public static double decimal(String valor, String campo) {
        try {
            return Double.parseDouble(obrigatorio(valor, campo).replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(campo + " deve ser um número");
        }
    }
}
