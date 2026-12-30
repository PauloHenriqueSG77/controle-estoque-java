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

## Estrutura

- `src/Produto.java` — a classe do produto, com entrada e saída validadas
- `src/Estoque.java` — a lista de produtos: cadastrar, buscar, entrada/saída pelo nome, listar
- `src/Main.java` — menu interativo no terminal (Scanner)
- `src/TesteEstoque.java` — testes das regras (10 verificações, OK/FALHOU)

## Ambiente

JDK 21 LTS instalado em 29/12/2026 (Microsoft Build of OpenJDK 21.0.13.1).
Conferir com `java -version` e `javac -version`.

## Como compilar e rodar

Na pasta do projeto:

```
javac src\Produto.java src\Estoque.java src\Main.java src\TesteEstoque.java
java -cp src Main
java -cp src TesteEstoque
```

Resultado em 29/12/2026: menu interativo rodando e **10/10 testes passaram**.

## Como usar o menu

Rode `java -cp src Main`. O programa já abre com 3 produtos de exemplo
e mostra o menu. Digite o número da opção e aperte Enter:

- `1` cadastrar produto (nome, quantidade inicial, estoque mínimo)
- `2` entrada de mercadoria (nome e quantidade)
- `3` saída de mercadoria (nome e quantidade)
- `4` listar todos os produtos
- `5` listar só os em estoque baixo
- `0` sair

Se digitar letra onde vai número, ele avisa e pede de novo, sem quebrar.

## Próximo passo

Salvar os dados em arquivo, para o estoque não zerar ao fechar.

## Sobre o projeto

Projeto de estudo, construído com assistência de IA e revisão/teste de Paulo. Sem claim de senioridade em Java: é o primeiro projeto dele na linguagem, feito para aprender fazendo.
