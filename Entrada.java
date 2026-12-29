import java.util.Scanner;

// metodos para ler o que o usuario digita
public class Entrada {

    private static Scanner sc = new Scanner(System.in);

    // nao deixa vazio e troca ';' porque ele separa os campos no arquivo
    public static String texto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String valor = sc.nextLine().trim().replace(";", ",");
            if (!valor.isEmpty()) {
                return valor;
            }
            System.out.println("Esse campo nao pode ficar vazio.");
        }
    }

    public static int inteiro(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(texto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um numero valido.");
            }
        }
    }
}
