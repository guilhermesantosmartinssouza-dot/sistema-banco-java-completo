# Sistema Banco Java Completo - Versao em Memoria

Projeto Java desktop desenvolvido com Swing para simular um sistema bancario.

Esta versao foi adaptada para funcionar sem PostgreSQL, sem Docker e sem JDBC. Os dados ficam salvos apenas em memoria durante a execucao do programa.

## Tecnologias

- Java 21
- Maven
- Swing
- Programacao Orientada a Objetos

## Login inicial

- Login: `guilherme`
- Senha: `123456`
- Perfil: `ADMIN`

## Como executar no NetBeans

1. Abra o Apache NetBeans.
2. Clique em **File > Open Project**.
3. Selecione a pasta do projeto.
4. Aguarde o Maven carregar.
5. Execute a classe `banco.app.SistemaBanco`.

## Observacao importante

Como esta versao usa memoria, os dados cadastrados sao perdidos quando o sistema e fechado.

## Pacotes

- `banco.app`: classe principal do sistema.
- `banco.model`: entidades como Usuario, Cliente, ContaCorrente, ContaPoupanca e Transacao.
- `banco.dao`: camada de acesso aos dados em memoria.
- `banco.service`: regras de negocio do sistema.
- `banco.interfaces`: contratos do sistema.
- `banco.ui`: telas Swing.
- `banco.util`: utilitarios de validacao, senha, moeda e tema.

## Funcionalidades

- Login de usuario.
- Cadastro e gerenciamento de usuarios.
- Cadastro de clientes.
- Cadastro de conta corrente.
- Cadastro de conta poupanca.
- Deposito.
- Saque.
- Transferencia.
- Extrato.
- Relatorio geral.
- Validacoes de campos, CPF, login unico, conta unica e valores monetarios.

## Hierarquia principal

- `ContaBancaria` e uma classe abstrata.
- `ContaCorrente` herda de `ContaBancaria`.
- `ContaPoupanca` herda de `ContaBancaria`.
- `ContaBancaria` implementa a interface `Operavel`.

## Aluno

Guilherme Santos
