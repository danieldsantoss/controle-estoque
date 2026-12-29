package estoque;

import java.math.BigDecimal;

public class Produto {

    private int codigo;
    private String nome;
    private BigDecimal preco;
    private int quantidade;
    private int minimo;

    public Produto(int codigo, String nome, BigDecimal preco, int quantidade, int minimo) {
        this.codigo = codigo;
        this.nome = nome;
        this.preco = preco;
        this.quantidade = quantidade;
        this.minimo = minimo;
    }

    public void adicionar(int qtd) {
        quantidade += qtd;
    }

    public void retirar(int qtd) throws EstoqueInsuficienteException {
        if (qtd > quantidade) {
            throw new EstoqueInsuficienteException("Só tem " + quantidade + " unidades de " + nome);
        }
        quantidade -= qtd;
    }

    public boolean estoqueBaixo() {
        return quantidade <= minimo;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }

    public String paraLinha() {
        return codigo + ";" + nome + ";" + preco + ";" + quantidade + ";" + minimo;
    }

    public static Produto deLinha(String linha) {
        String[] p = linha.split(";");
        return new Produto(Integer.parseInt(p[0]), p[1], new BigDecimal(p[2]),
                Integer.parseInt(p[3]), Integer.parseInt(p[4]));
    }

    @Override
    public String toString() {
        return String.format("%d - %s | R$ %.2f | qtd: %d (mínimo %d)", codigo, nome, preco, quantidade, minimo);
    }
}
