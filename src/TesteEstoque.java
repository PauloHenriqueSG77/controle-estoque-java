// Testes simples das regras do estoque, sem biblioteca externa.
// Cada verificacao imprime OK ou FALHOU, e no fim o total.
import java.nio.file.Files;
import java.nio.file.Path;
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

        // Persistencia: salvar em arquivo e carregar de volta (round-trip).
        try {
            Path arquivoTeste = Files.createTempFile("estoque-teste", ".csv");
            verificar("salvar em arquivo", ArquivoEstoque.salvar(estoque, arquivoTeste));

            Estoque recarregado = new Estoque();
            int carregados = ArquivoEstoque.carregar(recarregado, arquivoTeste);
            verificar("carregar do arquivo traz os produtos", carregados == 2);
            verificar("quantidade mantida apos recarregar",
                    recarregado.buscar("Parafuso 8mm").getQuantidade() == 150
                    && recarregado.buscar("Luva de protecao").getQuantidade() == 7);
            verificar("estoque minimo mantido apos recarregar",
                    recarregado.buscar("Luva de protecao").getEstoqueMinimo() == 10);

            // Arquivo que nao existe: carrega zero, sem quebrar.
            Estoque vazio = new Estoque();
            verificar("arquivo inexistente nao quebra",
                    ArquivoEstoque.carregar(vazio, Path.of("nao-existe-estoque.csv")) == 0);

            // Arquivo corrompido: linha ruim e ignorada, linha boa entra.
            Path corrompido = Files.createTempFile("estoque-corrompido", ".csv");
            Files.writeString(corrompido,
                    "linha quebrada\nTrena;5;2\nQuantidade errada;abc;1\n");
            Estoque parcial = new Estoque();
            verificar("arquivo corrompido nao quebra e aproveita linha boa",
                    ArquivoEstoque.carregar(parcial, corrompido) == 1
                    && parcial.buscar("Trena").getQuantidade() == 5);

            Files.deleteIfExists(arquivoTeste);
            Files.deleteIfExists(corrompido);
        } catch (Exception erro) {
            verificar("persistencia sem excecao (" + erro.getMessage() + ")", false);
        }

        // Banco SQLite: salvar em arquivo temporario e carregar de volta.
        try {
            Path arquivoBanco = Files.createTempFile("estoque-teste", ".db");
            Files.delete(arquivoBanco); // o SQLite cria o arquivo do zero

            try (BancoEstoque banco = new BancoEstoque(arquivoBanco)) {
                verificar("banco novo comeca vazio", banco.contar() == 0);
                banco.salvarTodos(estoque);
                verificar("salvar todos no banco", banco.contar() == 2);

                // Salvar o mesmo produto de novo atualiza, nao duplica
                // (o nome e a chave primaria da tabela).
                banco.salvarProduto(new Produto("Parafuso 8mm", 200, 20));
                verificar("atualizar produto nao duplica", banco.contar() == 2);
            }

            // Fechar e reabrir: os dados continuam la.
            Estoque doBanco = new Estoque();
            int carregadosBanco;
            try (BancoEstoque banco = new BancoEstoque(arquivoBanco)) {
                carregadosBanco = banco.carregar(doBanco);
            }
            verificar("carregar do banco traz os produtos", carregadosBanco == 2);
            verificar("quantidade atualizada mantida no banco",
                    doBanco.buscar("Parafuso 8mm").getQuantidade() == 200);
            verificar("estoque minimo mantido no banco",
                    doBanco.buscar("Luva de protecao").getEstoqueMinimo() == 10);
            verificar("estoque baixo mantido no banco",
                    doBanco.buscar("Luva de protecao").estoqueBaixo());

            Files.deleteIfExists(arquivoBanco);
        } catch (Exception erro) {
            verificar("banco sem excecao (" + erro.getMessage() + ")", false);
        }

        System.out.println("\nResultado: " + passaram + "/" + total + " testes passaram");
    }
}
