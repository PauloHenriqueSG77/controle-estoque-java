# Controle de Estoque em Java

Projeto de estudo de Paulo Henrique: um controle de estoque pequeno em Java,
ligado ao trabalho real dele com almoxarifado e logística.

## O que ele faz

- Cadastra produto (nome, quantidade, estoque mínimo), recusando duplicado pelo nome
- Registra entrada de mercadoria, recusando valor zero ou negativo
- Registra saída, sem deixar o estoque ficar negativo
- Busca produto pelo nome
- Lista todos os produtos e só os em estoque baixo
- Testes simples das regras principais, sem biblioteca externa
- Salva o estoque em banco **SQLite** (`estoque.db`) e carrega ao abrir: não zera ao fechar
- Migra automaticamente os dados do antigo `estoque.csv` na primeira vez

## Estrutura

- `src/Produto.java` — a classe do produto, com entrada e saída validadas
- `src/Estoque.java` — a lista de produtos: cadastrar, buscar, entrada/saída pelo nome, listar
- `src/Main.java` — menu interativo no terminal (Scanner)
- `src/BancoEstoque.java` — salvar/carregar o estoque no SQLite (JDBC, PreparedStatement)
- `src/ArquivoEstoque.java` — CSV antigo, mantido para migração/exportação
- `lib/` — driver JDBC do SQLite (baixado do Maven Central, não vai para o GitHub)
- `src/TesteEstoque.java` — testes das regras e da persistência (OK/FALHOU)

## Ambiente

JDK 21 LTS instalado em 29/12/2026 (Microsoft Build of OpenJDK 21.0.13.1).
Conferir com `java -version` e `javac -version`.

## Driver do SQLite (uma vez só)

O Java precisa do driver JDBC do SQLite para conversar com o banco.
Baixe do Maven Central (fonte oficial) e coloque na pasta `lib/`:

- `sqlite-jdbc-3.49.1.0.jar` — https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.49.1.0/sqlite-jdbc-3.49.1.0.jar
- `slf4j-api-2.0.16.jar` (dependência do driver) — https://repo1.maven.org/maven2/org/slf4j/slf4j-api/2.0.16/slf4j-api-2.0.16.jar
- `slf4j-simple-2.0.16.jar` (só para não aparecer aviso de log) — https://repo1.maven.org/maven2/org/slf4j/slf4j-simple/2.0.16/slf4j-simple-2.0.16.jar

Nada é instalado no sistema: os jars ficam só na pasta do projeto.

## Como compilar e rodar

Na pasta do projeto (o `;` separa os jars no classpath do Windows):

```
javac -cp "lib/*" -d out src\Produto.java src\Estoque.java src\ArquivoEstoque.java src\BancoEstoque.java src\Main.java src\TesteEstoque.java
java -cp "out;lib/*" Main
java -cp "out;lib/*" TesteEstoque
```

Resultado em 29/12/2026: menu interativo rodando, persistência em SQLite
(`estoque.db`, com migração do `estoque.csv` antigo) e testes das regras,
do CSV e do banco passando (23/23).

## Como usar o menu

Rode `java -cp "out;lib/*" Main` na pasta do projeto. Na primeira vez ele
migra o antigo `estoque.csv` para o banco (ou cria 3 produtos de exemplo,
se não houver nada); nas próximas, carrega do `estoque.db`. Cada cadastro,
entrada e saída já salva no banco na hora, e ao sair salva de novo. Digite o número da opção e aperte Enter:

- `1` cadastrar produto (nome, quantidade inicial, estoque mínimo)
- `2` entrada de mercadoria (nome e quantidade)
- `3` saída de mercadoria (nome e quantidade)
- `4` listar todos os produtos
- `5` listar só os em estoque baixo
- `0` sair

Se digitar letra onde vai número, ele avisa e pede de novo, sem quebrar.

## Próximo passo

Buscar produto por parte do nome, relatório de estoque baixo e histórico de movimentações no banco.

## Sobre o projeto

Projeto de estudo, construído com assistência de IA e revisão/teste de Paulo. Sem claim de senioridade em Java: é o primeiro projeto dele na linguagem, feito para aprender fazendo.

## Parâmetros de segurança e código limpo

Regra permanente dos meus projetos (definida em 30/12/2026): revisar antes de publicar — nenhum segredo no frontend, entradas validadas, consultas parametrizadas, saída escapada contra XSS, permissão conferida em acesso por id (IDOR/BOLA), servidor sem chamar endereço arbitrário (SSRF), senha só com hash forte e salt, limite contra abuso de requisições, rotas administrativas sem exposição/enumeração e erro genérico para o usuário. Código limpo: nomes claros, funções pequenas com uma responsabilidade, erro explícito, testes das regras e refatoração sem mudar comportamento. Abaixo, o que se aplica **neste** projeto — sem afirmar proteção que ele não tem.

- **Aplica:** nenhum segredo no código; entradas do menu validadas (quantidade zero/negativa recusada, saída sem deixar estoque negativo, letra onde vai número pede de novo); SQLite via `PreparedStatement` com valores separados do SQL.
- **Não se aplica:** login/senha, frontend web/XSS, IDOR/BOLA, SSRF, rate limit, rota administrativa e erro HTTP — é programa de terminal local, um usuário, sem rede. Quem tem acesso ao computador tem acesso ao `estoque.db`; não é controle de acesso.
- **Código limpo:** classes com responsabilidade separada (`Produto`, `Estoque`, `BancoEstoque`, `Main`), regras testadas (23/23) e migração CSV→SQLite documentada.
