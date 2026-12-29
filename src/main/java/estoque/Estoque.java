package estoque;

import org.springframework.stereotype.Service;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class Estoque {

    private Path arquivoProdutos = Path.of("produtos.txt");
    private Path arquivoVendas = Path.of("vendas.txt");

    private Map<Integer, Produto> produtos = new LinkedHashMap<>();
    // cada venda: data;produto;quantidade;total
    private List<String> vendas = new ArrayList<>();

    public Estoque() {
        for (String linha : ler(arquivoProdutos)) {
            Produto p = Produto.deLinha(linha);
            produtos.put(p.getCodigo(), p);
        }
        vendas = ler(arquivoVendas);
    }

    public Produto buscar(int codigo) {
        return produtos.get(codigo);
    }

    public void cadastrar(Produto p) {
        produtos.put(p.getCodigo(), p);
        salvar();
    }

    public List<Produto> todos() {
        return new ArrayList<>(produtos.values());
    }

    public List<Produto> emFalta() {
        List<Produto> lista = todos();
        lista.removeIf(p -> !p.estoqueBaixo());
        return lista;
    }

    public void repor(Produto p, int qtd) {
        p.adicionar(qtd);
        salvar();
    }

    public BigDecimal vender(Produto p, int qtd) throws EstoqueInsuficienteException {
        p.retirar(qtd);
        BigDecimal total = p.getPreco().multiply(BigDecimal.valueOf(qtd));
        vendas.add(LocalDate.now() + ";" + p.getNome() + ";" + qtd + ";" + total);
        salvar();
        return total;
    }

    public List<String> getVendas() {
        return vendas;
    }

    public BigDecimal totalVendido() {
        BigDecimal soma = BigDecimal.ZERO;
        for (String venda : vendas) {
            soma = soma.add(new BigDecimal(venda.split(";")[3]));
        }
        return soma;
    }

    public void mudarPreco(Produto p, BigDecimal preco) {
        p.setPreco(preco);
        salvar();
    }

    public void excluir(Produto p) {
        produtos.remove(p.getCodigo());
        salvar();
    }

    private List<String> ler(Path arquivo) {
        if (!Files.exists(arquivo)) {
            return new ArrayList<>();
        }
        try {
            return new ArrayList<>(Files.readAllLines(arquivo));
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler " + arquivo, e);
        }
    }

    private void salvar() {
        List<String> linhas = new ArrayList<>();
        for (Produto p : produtos.values()) {
            linhas.add(p.paraLinha());
        }
        try {
            Files.write(arquivoProdutos, linhas);
            Files.write(arquivoVendas, vendas);
        } catch (IOException e) {
            System.out.println("Erro ao salvar: " + e.getMessage());
        }
    }
}
