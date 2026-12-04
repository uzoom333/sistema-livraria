package livraria.repositorio;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import livraria.modelo.Identificavel;

/**
 * Padrão Repository, genérico para qualquer entidade Identificavel.
 * Também é o "sujeito" do Observer: avisa os ouvintes a cada alteração.
 */
public class Repositorio<T extends Identificavel> implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<T> itens = new ArrayList<>();
    private int proximoCodigo = 1;
    private transient List<OuvinteRepositorio> ouvintes; // não vai para o arquivo

    private List<OuvinteRepositorio> ouvintes() {
        if (ouvintes == null) ouvintes = new ArrayList<>();
        return ouvintes;
    }

    public void adicionarOuvinte(OuvinteRepositorio ouvinte) {
        ouvintes().add(ouvinte);
    }

    public void removerOuvinte(OuvinteRepositorio ouvinte) {
        ouvintes().remove(ouvinte);
    }

    public T adicionar(T item) {
        item.definirCodigo(proximoCodigo++);
        itens.add(item);
        notificar();
        return item;
    }

    /** Troca um registro por outro, mantendo o código. */
    public T substituir(T antigo, T novo) {
        int i = itens.indexOf(antigo);
        if (i < 0) throw new IllegalArgumentException("Registro não encontrado");
        novo.definirCodigo(antigo.getCodigo());
        itens.set(i, novo);
        notificar();
        return novo;
    }

    public void remover(T item) {
        if (itens.remove(item)) notificar();
    }

    public List<T> listar() {
        return Collections.unmodifiableList(itens);
    }

    public Optional<T> buscar(int codigo) {
        return itens.stream().filter(i -> i.getCodigo() == codigo).findFirst();
    }

    public int tamanho() {
        return itens.size();
    }

    public void notificar() {
        for (OuvinteRepositorio o : new ArrayList<>(ouvintes())) {
            o.dadosAlterados();
        }
    }
}
