package livraria.modelo;

import java.util.LinkedHashMap;
import java.util.Map;

/** Tipos de produto e os campos que cada um tem além dos comuns. */
public enum TipoProduto {
    LIVRO("Livro", "autor", "Autor", "ano", "Ano"),
    REVISTA("Revista", "editora", "Editora", "edicao", "Edição");

    private final String nome;
    private final Map<String, String> camposEspecificos = new LinkedHashMap<>();

    TipoProduto(String nome, String... chavesERotulos) {
        this.nome = nome;
        for (int i = 0; i < chavesERotulos.length; i += 2) {
            camposEspecificos.put(chavesERotulos[i], chavesERotulos[i + 1]);
        }
    }

    public String getNome() {
        return nome;
    }

    /** chave -> rótulo, na ordem do formulário. */
    public Map<String, String> getCamposEspecificos() {
        return camposEspecificos;
    }
}
