import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class Main {

    static Estoque estoque = new Estoque();

    public static void main(String[] args) {
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("\n=== CONTROLE DE ESTOQUE ===");
            System.out.println("1 - Cadastrar produto");
            System.out.println("2 - Listar produtos");
            System.out.println("3 - Repor estoque");
            System.out.println("4 - Vender");
            System.out.println("5 - Produtos com estoque baixo");
            System.out.println("6 - Relatorio de vendas");
            System.out.println("0 - Sair");
            opcao = Entrada.inteiro("Opcao: ");

            switch (opcao) {
                case 1:
                    cadastrar();
                    break;
                case 2:
                    mostrar(estoque.todos());
                    break;
                case 3:
                    repor();
                    break;
                case 4:
                    vender();
                    break;
                case 5:
                    mostrar(estoque.emFalta());
                    break;
                case 6:
                    relatorio();
                    break;
                case 0:
                    System.out.println("Ate logo!");
                    break;
                default:
                    System.out.println("Opcao invalida!");
            }
        }
    }

    static void cadastrar() {
        int codigo = Entrada.inteiro("Codigo: ");
        if (estoque.buscar(codigo) != null) {
            System.out.println("Ja existe um produto com esse codigo.");
            return;
        }
        String nome = Entrada.texto("Nome: ");
        BigDecimal preco = lerPreco();
        int quantidade = lerNaoNegativo("Quantidade: ");
        int minimo = lerNaoNegativo("Quantidade minima: ");

        estoque.cadastrar(new Produto(codigo, nome, preco, quantidade, minimo));
        System.out.println("Produto cadastrado!");
    }

    static void repor() {
        Produto p = pedirProduto();
        if (p != null) {
            estoque.repor(p, lerPositivo("Quantidade que chegou: "));
            System.out.println(p);
        }
    }

    static void vender() {
        Produto p = pedirProduto();
        if (p == null) {
            return;
        }
        try {
            BigDecimal total = estoque.vender(p, lerPositivo("Quantidade: "));
            System.out.printf("Venda feita! Total: R$ %.2f%n", total);
            if (p.estoqueBaixo()) {
                System.out.println("Atencao: estoque baixo.");
            }
        } catch (EstoqueInsuficienteException e) {
            System.out.println(e.getMessage());
        }
    }

    static void relatorio() {
        if (estoque.getVendas().isEmpty()) {
            System.out.println("Nenhuma venda ainda.");
            return;
        }
        for (String venda : estoque.getVendas()) {
            String[] v = venda.split(";");
            System.out.println(v[0] + " - " + v[2] + "x " + v[1] + " = R$ " + v[3]);
        }
        System.out.printf("Total vendido: R$ %.2f%n", estoque.totalVendido());
    }

    static void mostrar(List<Produto> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum produto.");
        }
        for (Produto p : lista) {
            System.out.println(p);
        }
    }

    static Produto pedirProduto() {
        Produto p = estoque.buscar(Entrada.inteiro("Codigo do produto: "));
        if (p == null) {
            System.out.println("Produto nao encontrado.");
        }
        return p;
    }

    static BigDecimal lerPreco() {
        while (true) {
            try {
                BigDecimal preco = new BigDecimal(Entrada.texto("Preco: ").replace(",", "."))
                        .setScale(2, RoundingMode.HALF_UP);
                if (preco.signum() > 0) {
                    return preco;
                }
                System.out.println("O preco precisa ser maior que zero.");
            } catch (NumberFormatException e) {
                System.out.println("Preco invalido.");
            }
        }
    }

    static int lerNaoNegativo(String mensagem) {
        int n = Entrada.inteiro(mensagem);
        while (n < 0) {
            System.out.println("Nao pode ser negativo.");
            n = Entrada.inteiro(mensagem);
        }
        return n;
    }

    static int lerPositivo(String mensagem) {
        int n = Entrada.inteiro(mensagem);
        while (n <= 0) {
            System.out.println("Precisa ser maior que zero.");
            n = Entrada.inteiro(mensagem);
        }
        return n;
    }
}
