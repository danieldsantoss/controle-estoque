package estoque;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProdutoController {

    private final Estoque estoque;

    public ProdutoController(Estoque estoque) {
        this.estoque = estoque;
    }

    @GetMapping("/")
    public String inicio(@RequestParam(defaultValue = "") String busca, Model model) {
        List<Produto> produtos = estoque.todos();
        produtos.removeIf(p -> !p.getNome().toLowerCase().contains(busca.toLowerCase()));
        model.addAttribute("busca", busca);
        model.addAttribute("baixos", estoque.emFalta().size());
        model.addAttribute("produtos", produtos);
        model.addAttribute("vendas", formatarVendas());
        model.addAttribute("total", dinheiro(estoque.totalVendido()));
        return "index";
    }

    @PostMapping("/cadastrar")
    public String cadastrar(@RequestParam int codigo, @RequestParam String nome, @RequestParam BigDecimal preco,
                            @RequestParam int quantidade, @RequestParam int minimo, RedirectAttributes aviso) {
        if (estoque.buscar(codigo) != null) {
            return voltar(aviso, "Já existe um produto com esse código.");
        }
        preco = preco.setScale(2, RoundingMode.HALF_UP);
        if (nome.isBlank() || preco.signum() <= 0 || quantidade < 0 || minimo < 0) {
            return voltar(aviso, "Dados inválidos.");
        }
        String limpo = nome.replace(";", ",").replaceAll("[\\r\\n]", " ").trim();
        estoque.cadastrar(new Produto(codigo, limpo, preco, quantidade, minimo));
        return voltar(aviso, "Produto cadastrado!");
    }

    @PostMapping("/repor")
    public String repor(@RequestParam int codigo, @RequestParam int qtd, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        if (produto == null || qtd <= 0) {
            return voltar(aviso, "Dados inválidos.");
        }
        estoque.repor(produto, qtd);
        return voltar(aviso, "Estoque atualizado!");
    }

    @PostMapping("/vender")
    public String vender(@RequestParam int codigo, @RequestParam int qtd, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        if (produto == null || qtd <= 0) {
            return voltar(aviso, "Dados inválidos.");
        }
        try {
            BigDecimal total = estoque.vender(produto, qtd);
            return voltar(aviso, "Venda feita! Total: " + dinheiro(total));
        } catch (EstoqueInsuficienteException e) {
            return voltar(aviso, e.getMessage());
        }
    }

    @PostMapping("/preco")
    public String mudarPreco(@RequestParam int codigo, @RequestParam BigDecimal preco, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        preco = preco.setScale(2, RoundingMode.HALF_UP);
        if (produto == null || preco.signum() <= 0) {
            return voltar(aviso, "Dados inválidos.");
        }
        estoque.mudarPreco(produto, preco);
        return voltar(aviso, "Preço atualizado!");
    }

    @PostMapping("/excluir")
    public String excluir(@RequestParam int codigo, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        if (produto == null) {
            return voltar(aviso, "Produto não encontrado.");
        }
        estoque.excluir(produto);
        return voltar(aviso, "Produto excluído!");
    }

    // ex: 28/12/2026 - 4x Caneta - R$ 10,00
    private List<String> formatarVendas() {
        List<String> lista = new ArrayList<>();
        for (String venda : estoque.getVendas()) {
            String[] v = venda.split(";");
            String data = LocalDate.parse(v[0]).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            lista.add(data + " - " + v[2] + "x " + v[1] + " - " + dinheiro(new BigDecimal(v[3])));
        }
        return lista;
    }

    private String dinheiro(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %.2f", valor);
    }

    private String voltar(RedirectAttributes aviso, String mensagem) {
        aviso.addFlashAttribute("mensagem", mensagem);
        return "redirect:/";
    }
}
