package livraria.repositorio;

/** Padrão Observer: quem quer saber quando os dados de um repositório mudam. */
@FunctionalInterface
public interface OuvinteRepositorio {
    void dadosAlterados();
}
