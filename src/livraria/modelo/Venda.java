package livraria.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venda implements Identificavel {
    private static final long serialVersionUID = 1L;

    private int codigo;
    private final Cliente cliente;
    private final List<ItemVenda> itens;
    private final LocalDateTime data;
    private final String politicaDesconto;
    private final double desconto;

    public Venda(Cliente cliente, List<ItemVenda> itens, String politicaDesconto, double desconto) {
        this.cliente = cliente;
        this.itens = new ArrayList<>(itens);
        this.data = LocalDateTime.now();
        this.politicaDesconto = politicaDesconto;
        this.desconto = desconto;
    }

    @Override
    public int getCodigo() {
        return codigo;
    }

    @Override
    public void definirCodigo(int codigo) {
        if (this.codigo != 0) throw new IllegalStateException("Código já definido");
        this.codigo = codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<ItemVenda> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public LocalDateTime getData() {
        return data;
    }

    public String getPoliticaDesconto() {
        return politicaDesconto;
    }

    public double getDesconto() {
        return desconto;
    }

    public double getSubtotal() {
        return itens.stream().mapToDouble(ItemVenda::getSubtotal).sum();
    }

    public double getTotal() {
        return getSubtotal() - desconto;
    }

    public int getQuantidadeItens() {
        return itens.stream().mapToInt(ItemVenda::getQuantidade).sum();
    }
}
