package estoque;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    public String inicio(Model model) {
        model.addAttribute("produtos", estoque.todos());
        model.addAttribute("vendas", estoque.getVendas());
        model.addAttribute("total", estoque.totalVendido());
        return "index";
    }

    @PostMapping("/cadastrar")
    public String cadastrar(@RequestParam int codigo, @RequestParam String nome, @RequestParam BigDecimal preco,
                            @RequestParam int quantidade, @RequestParam int minimo, RedirectAttributes aviso) {
        if (estoque.buscar(codigo) != null) {
            return voltar(aviso, "Ja existe um produto com esse codigo.");
        }
        preco = preco.setScale(2, RoundingMode.HALF_UP);
        if (nome.isBlank() || preco.signum() <= 0 || quantidade < 0 || minimo < 0) {
            return voltar(aviso, "Dados invalidos.");
        }
        String limpo = nome.replace(";", ",").replaceAll("[\\r\\n]", " ").trim();
        estoque.cadastrar(new Produto(codigo, limpo, preco, quantidade, minimo));
        return voltar(aviso, "Produto cadastrado!");
    }

    @PostMapping("/repor")
    public String repor(@RequestParam int codigo, @RequestParam int qtd, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        if (produto == null || qtd <= 0) {
            return voltar(aviso, "Dados invalidos.");
        }
        estoque.repor(produto, qtd);
        return voltar(aviso, "Estoque atualizado!");
    }

    @PostMapping("/vender")
    public String vender(@RequestParam int codigo, @RequestParam int qtd, RedirectAttributes aviso) {
        Produto produto = estoque.buscar(codigo);
        if (produto == null || qtd <= 0) {
            return voltar(aviso, "Dados invalidos.");
        }
        try {
            BigDecimal total = estoque.vender(produto, qtd);
            return voltar(aviso, "Venda feita! Total: R$ " + total);
        } catch (EstoqueInsuficienteException e) {
            return voltar(aviso, e.getMessage());
        }
    }

    private String voltar(RedirectAttributes aviso, String mensagem) {
        aviso.addFlashAttribute("mensagem", mensagem);
        return "redirect:/";
    }
}
