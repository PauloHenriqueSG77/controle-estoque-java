// Main e a tela do programa: um menu no terminal.
// O usuario digita um numero e o programa faz a acao escolhida.
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Estoque estoque = new Estoque();
        Scanner teclado = new Scanner(System.in);

        // Produtos de exemplo, para o menu ja comecar com dados.
        estoque.cadastrar(new Produto("Parafuso 8mm", 100, 20));
        estoque.cadastrar(new Produto("Luva de protecao", 15, 10));
        estoque.cadastrar(new Produto("Capacete", 30, 5));

        int opcao = -1;
        while (opcao != 0) {
            mostrarMenu();
            opcao = lerNumero(teclado, "Escolha uma opcao: ");

            if (opcao == 1) {
                cadastrar(teclado, estoque);
            } else if (opcao == 2) {
                movimentar(teclado, estoque, true);
            } else if (opcao == 3) {
                movimentar(teclado, estoque, false);
            } else if (opcao == 4) {
                System.out.println("\nProdutos cadastrados:");
                estoque.listarTodos();
            } else if (opcao == 5) {
                System.out.println("\nProdutos em estoque baixo:");
                estoque.listarEstoqueBaixo();
            } else if (opcao == 0) {
                System.out.println("Encerrando. Ate mais!");
            } else {
                System.out.println("Opcao invalida. Digite um numero de 0 a 5.");
            }
        }
        teclado.close();
    }

    // Mostra as opcoes do menu.
    private static void mostrarMenu() {
        System.out.println("\n=== CONTROLE DE ESTOQUE ===");
        System.out.println("1 - Cadastrar produto");
        System.out.println("2 - Entrada de mercadoria");
        System.out.println("3 - Saida de mercadoria");
        System.out.println("4 - Listar produtos");
        System.out.println("5 - Listar estoque baixo");
        System.out.println("0 - Sair");
    }

    // Le um numero inteiro sem quebrar se a pessoa digitar letra.
    // Se digitar algo invalido, avisa e pede de novo.
    private static int lerNumero(Scanner teclado, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String texto = teclado.nextLine().trim();
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException erro) {
                System.out.println("Isso nao e um numero. Tente de novo.");
            }
        }
    }

    // Opcao 1: pede os dados e cadastra um produto novo.
    private static void cadastrar(Scanner teclado, Estoque estoque) {
        System.out.print("Nome do produto: ");
        String nome = teclado.nextLine().trim();
        if (nome.isEmpty()) {
            System.out.println("Nome vazio nao pode. Cadastro cancelado.");
            return;
        }
        int quantidade = lerNumero(teclado, "Quantidade inicial: ");
        int minimo = lerNumero(teclado, "Estoque minimo: ");
        if (quantidade < 0 || minimo < 0) {
            System.out.println("Quantidade e minimo nao podem ser negativos.");
            return;
        }
        boolean cadastrou = estoque.cadastrar(new Produto(nome, quantidade, minimo));
        if (cadastrou) {
            System.out.println("Produto cadastrado: " + nome);
        } else {
            System.out.println("Ja existe produto com esse nome. Cadastro recusado.");
        }
    }

    // Opcoes 2 e 3: entrada (true) ou saida (false) pelo nome.
    private static void movimentar(Scanner teclado, Estoque estoque, boolean entrada) {
        System.out.print("Nome do produto: ");
        String nome = teclado.nextLine().trim();
        if (estoque.buscar(nome) == null) {
            System.out.println("Produto nao encontrado: " + nome);
            return;
        }
        int valor = lerNumero(teclado, "Quantidade: ");
        boolean deuCerto = entrada ? estoque.entrada(nome, valor)
                                   : estoque.saida(nome, valor);
        if (deuCerto) {
            System.out.println((entrada ? "Entrada" : "Saida") + " registrada.");
            System.out.println(estoque.buscar(nome));
        } else {
            System.out.println("Nao deu: valor invalido ou estoque insuficiente.");
        }
    }
}
