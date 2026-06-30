# Sistema Banco Java Completo (Versão Sem Banco de Dados)

## Descrição

O Sistema Banco Java Completo é uma aplicação desktop desenvolvida em Java utilizando os conceitos de Programação Orientada a Objetos (POO) e interface gráfica Swing.

Esta versão foi adaptada para funcionar totalmente em memória, dispensando a utilização de PostgreSQL, JDBC ou Docker. Todos os dados permanecem disponíveis enquanto a aplicação estiver em execução.

---

# Tecnologias Utilizadas

* Java 21
* Apache NetBeans
* Maven
* Swing
* Programação Orientada a Objetos

---

# Estrutura do Projeto

```
src/
└── banco/
    ├── app/
    ├── dao/
    ├── interfaces/
    ├── model/
    ├── service/
    └── ui/
```

---

# Funcionalidades

## Autenticação

* Login de usuários
* Controle de acesso

## Usuários

* Cadastro
* Alteração
* Exclusão
* Listagem

## Clientes

* Cadastro
* Consulta
* Alteração
* Exclusão

## Contas Bancárias

* Conta Corrente
* Conta Poupança

## Operações

* Depósito
* Saque
* Transferência
* Consulta de saldo

## Extrato

* Histórico das movimentações realizadas durante a execução do sistema.

## Relatórios

* Patrimônio total
* Quantidade de contas
* Informações gerais do banco

---

# Arquitetura

O projeto foi desenvolvido utilizando Programação Orientada a Objetos.

Foram utilizados os seguintes conceitos:

* Encapsulamento
* Herança
* Polimorfismo
* Interfaces
* Classes Abstratas
* Separação em camadas

---

# Organização dos Pacotes

## banco.app

Contém a classe principal responsável por iniciar o sistema.

## banco.model

Classes que representam as entidades do sistema.

Exemplos:

* Usuario
* Cliente
* ContaBancaria
* ContaCorrente
* ContaPoupanca
* Transacao

## banco.dao

Responsável pelo acesso aos dados.

Nesta versão os dados são armazenados em memória utilizando coleções Java.

## banco.service

Implementa as regras de negócio da aplicação.

## banco.interfaces

Interfaces utilizadas pelas classes do sistema.

## banco.ui

Contém todas as telas desenvolvidas em Swing.

---

# Como Executar

## Requisitos

* Java 21 instalado
* Apache NetBeans
* Maven

## Passos

1. Abra o Apache NetBeans.

2. Selecione:

```
File
Open Project
```

3. Escolha a pasta do projeto.

4. Aguarde o Maven carregar as dependências.

5. Clique em:

```
Clean and Build
```

6. Execute:

```
Run Project
```

---

# Login Inicial

Login:

```
guilherme
```

Senha:

```
123456
```

---

# Persistência

Esta versão não utiliza banco de dados.

Todos os registros são mantidos em memória utilizando estruturas como `ArrayList` e `HashMap`.

Ao encerrar a aplicação, os dados cadastrados são descartados.

---

# Principais Conceitos Aplicados

* Programação Orientada a Objetos
* Classes Abstratas
* Interfaces
* Encapsulamento
* Herança
* Polimorfismo
* Coleções Java
* Organização em Camadas
* Interface Gráfica Swing

---

# Desenvolvedor

**Guilherme Santos**

Curso: Informática

Instituição: CEFET-MG

Disciplina: Programação Orientada a Objetos

Professor: Rodrigo de Lima Cunha

