// Produto representa um item do estoque do almoxarifado.
// Cada produto tem nome, quantidade atual e estoque minimo.
public class Produto {

    private String nome;
    private int quantidade;
    private int estoqueMinimo;

    // Construtor: cria o produto ja com os dados iniciais.
    public Produto(String nome, int quantidade, int estoqueMinimo) {
        this.nome = nome;
        this.quantidade = quantidade;
        this.estoqueMinimo = estoqueMinimo;
    }

    // Entrada de mercadoria: soma na quantidade.
    // Nao aceita valor zero ou negativo.
    public boolean entrada(int valor) {
        if (valor <= 0) {
            return false;
        }
        quantidade += valor;
        return true;
    }

    // Saida de mercadoria: subtrai da quantidade.
    // Nao aceita valor invalido nem deixa o estoque ficar negativo.
    public boolean saida(int valor) {
        if (valor <= 0 || valor > quantidade) {
            return false;
        }
        quantidade -= valor;
        return true;
    }

    // Alerta: verdadeiro quando a quantidade esta abaixo do minimo.
    public boolean estoqueBaixo() {
        return quantidade < estoqueMinimo;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public int getEstoqueMinimo() {
        return estoqueMinimo;
    }

    @Override
    public String toString() {
        String alerta = estoqueBaixo() ? "  <-- ESTOQUE BAIXO" : "";
        return nome + " | quantidade: " + quantidade
                + " | minimo: " + estoqueMinimo + alerta;
    }
}
