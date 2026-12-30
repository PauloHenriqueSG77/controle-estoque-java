// Testes simples das regras do estoque, sem biblioteca externa.
// Cada verificacao imprime OK ou FALHOU, e no fim o total.
public class TesteEstoque {

    private static int total = 0;
    private static int passaram = 0;

    private static void verificar(String nome, boolean condicao) {
        total++;
        if (condicao) {
            passaram++;
            System.out.println("OK      - " + nome);
        } else {
            System.out.println("FALHOU  - " + nome);
        }
    }

    public static void main(String[] args) {
        Estoque estoque = new Estoque();

        // Cadastro normal funciona.
        verificar("cadastro de produto novo",
                estoque.cadastrar(new Produto("Parafuso 8mm", 100, 20)));

        // Cadastro duplicado pelo nome e recusado.
        verificar("cadastro duplicado recusado",
                !estoque.cadastrar(new Produto("Parafuso 8mm", 10, 5)));

        estoque.cadastrar(new Produto("Luva de protecao", 15, 10));

        // Saida maior que o estoque e recusada e nao muda a quantidade.
        boolean saidaGrande = estoque.saida("Luva de protecao", 50);
        verificar("saida maior que o estoque recusada",
                !saidaGrande && estoque.buscar("Luva de protecao").getQuantidade() == 15);

        // Entrada invalida (zero ou negativa) e recusada.
        verificar("entrada zero recusada", !estoque.entrada("Parafuso 8mm", 0));
        verificar("entrada negativa recusada", !estoque.entrada("Parafuso 8mm", -5));

        // Entrada e saida validas mudam a quantidade.
        estoque.entrada("Parafuso 8mm", 50);
        verificar("entrada valida soma", estoque.buscar("Parafuso 8mm").getQuantidade() == 150);

        estoque.saida("Luva de protecao", 8);
        verificar("saida valida subtrai", estoque.buscar("Luva de protecao").getQuantidade() == 7);

        // Estoque baixo e detectado abaixo do minimo.
        verificar("estoque baixo detectado", estoque.buscar("Luva de protecao").estoqueBaixo());
        verificar("estoque normal nao alerta", !estoque.buscar("Parafuso 8mm").estoqueBaixo());

        // Produto que nao existe nao movimenta.
        verificar("produto inexistente recusado", !estoque.entrada("Inexistente", 10));

        System.out.println("\nResultado: " + passaram + "/" + total + " testes passaram");
    }
}
