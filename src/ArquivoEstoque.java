// ArquivoEstoque salva e carrega o estoque em um arquivo CSV simples.
// Cada linha do arquivo e um produto: nome;quantidade;estoqueMinimo
// Assim o estoque nao zera quando o programa fecha.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ArquivoEstoque {

    // Salva todos os produtos no arquivo. Retorna true se deu certo.
    public static boolean salvar(Estoque estoque, Path arquivo) {
        List<String> linhas = new ArrayList<>();
        for (Produto produto : estoque.getProdutos()) {
            // O ponto e virgula separa os campos. Se o nome tiver ponto e
            // virgula, trocamos por virgula para nao quebrar o arquivo.
            String nome = produto.getNome().replace(";", ",");
            linhas.add(nome + ";" + produto.getQuantidade()
                    + ";" + produto.getEstoqueMinimo());
        }
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
            return true;
        } catch (IOException erro) {
            System.out.println("Nao consegui salvar o estoque: " + erro.getMessage());
            return false;
        }
    }

    // Carrega os produtos do arquivo para dentro do estoque.
    // Se o arquivo nao existir, comeca vazio, sem quebrar.
    // Linhas corrompidas sao ignoradas com aviso, sem quebrar.
    // Retorna quantos produtos foram carregados.
    public static int carregar(Estoque estoque, Path arquivo) {
        if (!Files.exists(arquivo)) {
            return 0;
        }
        int carregados = 0;
        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (String linha : linhas) {
                String texto = linha.trim();
                if (texto.isEmpty()) {
                    continue;
                }
                String[] partes = texto.split(";");
                if (partes.length != 3) {
                    System.out.println("Linha ignorada no arquivo: " + linha);
                    continue;
                }
                try {
                    String nome = partes[0].trim();
                    int quantidade = Integer.parseInt(partes[1].trim());
                    int minimo = Integer.parseInt(partes[2].trim());
                    if (nome.isEmpty() || quantidade < 0 || minimo < 0) {
                        System.out.println("Linha ignorada no arquivo: " + linha);
                        continue;
                    }
                    if (estoque.cadastrar(new Produto(nome, quantidade, minimo))) {
                        carregados++;
                    }
                } catch (NumberFormatException erro) {
                    System.out.println("Linha ignorada no arquivo: " + linha);
                }
            }
        } catch (IOException erro) {
            System.out.println("Nao consegui ler o estoque salvo: " + erro.getMessage());
        }
        return carregados;
    }
}
