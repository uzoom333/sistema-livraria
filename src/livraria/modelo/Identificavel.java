package livraria.modelo;

import java.io.Serializable;

/** Tudo que o repositório guarda tem um código gerado por ele. */
public interface Identificavel extends Serializable {
    int getCodigo();

    void definirCodigo(int codigo);
}
