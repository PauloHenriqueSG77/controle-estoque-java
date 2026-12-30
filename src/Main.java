// Main e a tela do programa: um menu no terminal.
// O usuario digita um numero e o programa faz a acao escolhida.
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Estoque estoque = new Estoque();
        Scanner teclado = new Scanner(System.in);

        // O estoque fica salvo no banco SQLite estoque.db, na pasta do
        // projeto. Ao abrir, carrega o que estava salvo. Se o banco
        // estiver vazio mas existir o antigo estoque.csv, migra os
        // dados dele. Se nao houver nada (primeira vez), comeca com
        // produtos de exemplo.
        BancoEstoque banco;
        try {
            banco = new BancoEstoque(Path.of("estoque.db"));
            int carregados = banco.carregar(estoque);
            if (carregados > 0) {
                System.out.println("Estoque carregado do banco estoque.db: "
                        + carregados + " produto(s).");
            } else if (ArquivoEstoque.carregar(estoque, Path.of("estoque.csv")) > 0) {
                banco.salvarTodos(estoque);
                System.out.println("Dados migrados do estoque.csv para o banco estoque.db.");
            } else {
                estoque.cadastrar(new Produto("Parafuso 8mm", 100, 20));
                estoque.cadastrar(new Produto("Luva de protecao", 15, 10));
                estoque.cadastrar(new Produto("Capacete", 30, 5));
                banco.salvarTodos(estoque);
                System.out.println("Primeira vez: produtos de exemplo criados e salvos no banco.");
            }
        } catch (SQLException erro) {
            System.out.println("Nao consegui abrir o banco estoque.db: " + erro.getMessage());
            System.out.println("Confira se o driver do SQLite esta na pasta lib (veja o README).");
            teclado.close();
            return;
        }

        int opcao = -1;
        while (opcao != 0) {
            mostrarMenu();
            opcao = lerNumero(teclado, "Escolha uma opcao: ");

            if (opcao == 1) {
                cadastrar(teclado, estoque, banco);
            } else if (opcao == 2) {
                movimentar(teclado, estoque, true, banco);
            } else if (opcao == 3) {
                movimentar(teclado, estoque, false, banco);
            } else if (opcao == 4) {
                System.out.println("\nProdutos cadastrados:");
                estoque.listarTodos();
            } else if (opcao == 5) {
                System.out.println("\nProdutos em estoque baixo:");
                estoque.listarEstoqueBaixo();
            } else if (opcao == 0) {
                salvarNoBanco(banco, estoque);
                System.out.println("Estoque salvo no banco estoque.db. Encerrando. Ate mais!");
            } else {
                System.out.println("Opcao invalida. Digite um numero de 0 a 5.");
            }
        }
        teclado.close();
        try {
            banco.close();
        } catch (SQLException erro) {
            System.out.println("Erro ao fechar o banco: " + erro.getMessage());
        }
    }

    // Salva o estoque inteiro no banco, avisando se der erro.
    private static void salvarNoBanco(BancoEstoque banco, Estoque estoque) {
        try {
            banco.salvarTodos(estoque);
        } catch (SQLException erro) {
            System.out.println("Nao consegui salvar no banco: " + erro.getMessage());
        }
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
    private static void cadastrar(Scanner teclado, Estoque estoque, BancoEstoque banco) {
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
            salvarNoBanco(banco, estoque);
            System.out.println("Produto cadastrado e salvo: " + nome);
        } else {
            System.out.println("Ja existe produto com esse nome. Cadastro recusado.");
        }
    }

    // Opcoes 2 e 3: entrada (true) ou saida (false) pelo nome.
    private static void movimentar(Scanner teclado, Estoque estoque, boolean entrada, BancoEstoque banco) {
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
            salvarNoBanco(banco, estoque);
            System.out.println((entrada ? "Entrada" : "Saida") + " registrada e salva.");
            System.out.println(estoque.buscar(nome));
        } else {
            System.out.println("Nao deu: valor invalido ou estoque insuficiente.");
        }
    }
}
