// BancoEstoque salva e carrega o estoque em um banco SQLite (estoque.db).
// SQLite e um banco de dados em um arquivo so, sem servidor: ideal para
// um programa pequeno de almoxarifado. A tabela "produtos" guarda uma
// linha por produto, com o nome como chave primaria (nao repete).
//
// Para funcionar, o driver JDBC do SQLite precisa estar na pasta lib/
// e no classpath ao rodar (veja o README). Sem ele, o Java nao sabe
// conversar com o banco.
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BancoEstoque implements AutoCloseable {

    private final Connection conexao;

    // Abre (ou cria) o arquivo do banco e garante que a tabela existe.
    public BancoEstoque(Path arquivoBanco) throws SQLException {
        String url = "jdbc:sqlite:" + arquivoBanco.toString();
        this.conexao = DriverManager.getConnection(url);
        try (Statement comando = conexao.createStatement()) {
            comando.execute(
                "CREATE TABLE IF NOT EXISTS produtos ("
                + "nome TEXT PRIMARY KEY, "
                + "quantidade INTEGER NOT NULL, "
                + "estoque_minimo INTEGER NOT NULL)");
        }
    }

    // Insere um produto novo ou atualiza se o nome ja existir (upsert).
    // PreparedStatement manda os valores separados do SQL: mais seguro
    // e sem problema com aspas ou acento no nome do produto.
    public void salvarProduto(Produto produto) throws SQLException {
        String sql = "INSERT INTO produtos (nome, quantidade, estoque_minimo) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT(nome) DO UPDATE SET "
                + "quantidade = excluded.quantidade, "
                + "estoque_minimo = excluded.estoque_minimo";
        try (PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, produto.getNome());
            comando.setInt(2, produto.getQuantidade());
            comando.setInt(3, produto.getEstoqueMinimo());
            comando.executeUpdate();
        }
    }

    // Salva o estoque inteiro de uma vez, dentro de uma transacao:
    // ou grava tudo, ou nao grava nada (nao fica salvo pela metade).
    public void salvarTodos(Estoque estoque) throws SQLException {
        boolean autoCommitAnterior = conexao.getAutoCommit();
        conexao.setAutoCommit(false);
        try {
            try (Statement comando = conexao.createStatement()) {
                comando.execute("DELETE FROM produtos");
            }
            for (Produto produto : estoque.getProdutos()) {
                salvarProduto(produto);
            }
            conexao.commit();
        } catch (SQLException erro) {
            conexao.rollback();
            throw erro;
        } finally {
            conexao.setAutoCommit(autoCommitAnterior);
        }
    }

    // Carrega todos os produtos do banco para dentro do estoque.
    // Retorna quantos produtos foram carregados.
    public int carregar(Estoque estoque) throws SQLException {
        int carregados = 0;
        String sql = "SELECT nome, quantidade, estoque_minimo FROM produtos "
                + "ORDER BY nome";
        try (Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {
            while (resultado.next()) {
                Produto produto = new Produto(
                        resultado.getString("nome"),
                        resultado.getInt("quantidade"),
                        resultado.getInt("estoque_minimo"));
                if (estoque.cadastrar(produto)) {
                    carregados++;
                }
            }
        }
        return carregados;
    }

    // Quantos produtos existem no banco agora.
    public int contar() throws SQLException {
        try (Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(
                     "SELECT COUNT(*) AS total FROM produtos")) {
            return resultado.next() ? resultado.getInt("total") : 0;
        }
    }

    // Fecha a conexao com o banco. O try-with-resources chama sozinho.
    @Override
    public void close() throws SQLException {
        conexao.close();
    }
}
