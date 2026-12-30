// Estoque guarda a lista de produtos do almoxarifado.
// Ele cadastra, busca, movimenta e lista, reutilizando as regras do Produto.
import java.util.ArrayList;
import java.util.List;

public class Estoque {

    private List<Produto> produtos = new ArrayList<>();

    // Cadastra um produto novo. Recusa se ja existir outro com o mesmo nome.
    public boolean cadastrar(Produto produto) {
        if (buscar(produto.getNome()) != null) {
            return false;
        }
        produtos.add(produto);
        return true;
    }

    // Busca pelo nome (sem diferenciar maiuscula/minuscula).
    // Retorna null se nao encontrar.
    public Produto buscar(String nome) {
        for (Produto produto : produtos) {
            if (produto.getNome().equalsIgnoreCase(nome)) {
                return produto;
            }
        }
        return null;
    }

    // Entrada pelo nome do produto.
    public boolean entrada(String nome, int valor) {
        Produto produto = buscar(nome);
        if (produto == null) {
            return false;
        }
        return produto.entrada(valor);
    }

    // Saida pelo nome do produto.
    public boolean saida(String nome, int valor) {
        Produto produto = buscar(nome);
        if (produto == null) {
            return false;
        }
        return produto.saida(valor);
    }

    // Lista de produtos, usada para salvar em arquivo.
    public List<Produto> getProdutos() {
        return produtos;
    }

    // Lista todos os produtos cadastrados.
    public void listarTodos() {
        if (produtos.isEmpty()) {
            System.out.println("(estoque vazio)");
            return;
        }
        for (Produto produto : produtos) {
            System.out.println(produto);
        }
    }

    // Lista so os produtos abaixo do estoque minimo.
    public void listarEstoqueBaixo() {
        boolean achou = false;
        for (Produto produto : produtos) {
            if (produto.estoqueBaixo()) {
                System.out.println(produto);
                achou = true;
            }
        }
        if (!achou) {
            System.out.println("(nenhum produto em estoque baixo)");
        }
    }
}
