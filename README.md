# Controle de Estoque

Controle de produtos e vendas no navegador, com login.

## O que faz

- Cadastrar produtos, repor e vender
- Avisar quando o estoque está baixo
- Relatório de vendas com total
- Pesquisar, mudar preço e excluir produtos

## Como rodar

Precisa do Java 21 e do Maven. Dentro desta pasta:

```
mvn spring-boot:run
```

Depois abra http://localhost:8081. O login de teste está em `src/main/resources/application.properties`.

## Evolução

A primeira versão rodava no terminal (veja o histórico de commits). Depois passei para web com Spring Boot, Thymeleaf e Spring Security.

## Conceitos usados

- Classes, Map, BigDecimal para dinheiro, exceção própria, arquivos

## O que quero melhorar

- Editar o nome do produto
- Usar banco de dados

