// Main e a tela do programa: um menu no terminal.
// O usuario digita um numero e o programa faz a acao escolhida.
import java.nio.file.Path;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Estoque estoque = new Estoque();
        Scanner teclado = new Scanner(System.in);

        // O estoque fica salvo em estoque.csv, na pasta do projeto.
        // Ao abrir, carrega o que estava salvo. Se o arquivo ainda nao
        // existir (primeira vez), comeca com produtos de exemplo.
        Path arquivo = Path.of("estoque.csv");
        int carregados = ArquivoEstoque.carregar(estoque, arquivo);
        if (carregados > 0) {
            System.out.println("Estoque carregado de estoque.csv: "
                    + carregados + " produto(s).");
        } else {
            estoque.cadastrar(new Produto("Parafuso 8mm", 100, 20));
            estoque.cadastrar(new Produto("Luva de protecao", 15, 10));
            estoque.cadastrar(new Produto("Capacete", 30, 5));
            ArquivoEstoque.salvar(estoque, arquivo);
            System.out.println("Primeira vez: produtos de exemplo criados e salvos.");
        }

        int opcao = -1;
        while (opcao != 0) {
            mostrarMenu();
            opcao = lerNumero(teclado, "Escolha uma opcao: ");

            if (opcao == 1) {
                cadastrar(teclado, estoque, arquivo);
            } else if (opcao == 2) {
                movimentar(teclado, estoque, true, arquivo);
            } else if (opcao == 3) {
                movimentar(teclado, estoque, false, arquivo);
            } else if (opcao == 4) {
                System.out.println("\nProdutos cadastrados:");
                estoque.listarTodos();
            } else if (opcao == 5) {
                System.out.println("\nProdutos em estoque baixo:");
                estoque.listarEstoqueBaixo();
            } else if (opcao == 0) {
                ArquivoEstoque.salvar(estoque, arquivo);
                System.out.println("Estoque salvo em estoque.csv. Encerrando. Ate mais!");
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
    private static void cadastrar(Scanner teclado, Estoque estoque, Path arquivo) {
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
            ArquivoEstoque.salvar(estoque, arquivo);
            System.out.println("Produto cadastrado e salvo: " + nome);
        } else {
            System.out.println("Ja existe produto com esse nome. Cadastro recusado.");
        }
    }

    // Opcoes 2 e 3: entrada (true) ou saida (false) pelo nome.
    private static void movimentar(Scanner teclado, Estoque estoque, boolean entrada, Path arquivo) {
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
            ArquivoEstoque.salvar(estoque, arquivo);
            System.out.println((entrada ? "Entrada" : "Saida") + " registrada e salva.");
            System.out.println(estoque.buscar(nome));
        } else {
            System.out.println("Nao deu: valor invalido ou estoque insuficiente.");
        }
    }
}
