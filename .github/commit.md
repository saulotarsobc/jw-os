# Guia de mensagens de commit

Use este padrão para facilitar a leitura do histórico do repositório.

## Estilo da Mensagem

- Use uma linguagem clara e direta.
- O título do commit deve ter até 72 caracteres.
- O corpo deve explicar _por que_ a mudança foi feita, não apenas _o que_ foi mudado.
- Evite descrições vagas.
- As mensagens devem ser escritas em português (pt-br).

## Formato Sugerido

<type>: <resumo curto da mudança>

Contexto opcional explicando a motivação, o impacto ou detalhes relevantes.
Use listas curtas caso múltiplas mudanças relacionadas tenham sido feitas.

## Tipos Recomendados

| Tipo     | Descrição                                       |
| -------- | ----------------------------------------------- |
| feat     | Nova funcionalidade                             |
| fix      | Correção de bug                                 |
| refactor | Melhoria de código sem mudança de comportamento |
| docs     | Atualizações de documentação                    |
| test     | Adição ou melhoria de testes                    |
| chore    | Tarefas auxiliares (build, configurações, etc.) |

## Exemplo 1

feat: adiciona suporte a login baseado em token

Implementa um fluxo de autenticação baseado em token para permitir acesso
sem senha para clientes automatizados. Inclui lógica de validação e testes.

## Exemplo 2

fix: corrige erro de validação de formulário

O formulário de cadastro não estava validando corretamente o campo de email,
permitindo que endereços inválidos fossem aceitos. Esta correção adiciona uma validação mais robusta e testes unitários para garantir a integridade dos dados.

## Exemplo 3

refactor: reorganiza estrutura de pastas do projeto

A estrutura de pastas foi reorganizada para melhorar a legibilidade e facilitar a manutenção do código. Arquivos relacionados foram agrupados em diretórios específicos, e nomes de arquivos foram padronizados.

## Exemplo 4 - Para quando temos atualizações de libs

chore: atualiza dependências do projeto

| Lib             | Anterior | Nova    |
| --------------- | -------- | ------- |
| @nestjs/swagger | 11.4.6   | 11.4.7  |
| nodemailer      | 9.0.3    | 9.0.5   |
| tsx             | 4.23.1   | 4.23.12 |
| uuid            | 14.0.1   | 14.0.2  |
| webpack         | 5.109.1  | 5.109.2 |

## Recomendações

- Gere mensagens concisas, porém informativas.
- Sempre tente explicar a motivação por trás das mudanças.
- Nunca produza mensagens de commit genéricas como "update" ou "changes".
- Os tipos de commit (feat, fix, docs, etc.) devem permanecer em inglês; o restante da mensagem deve ser em português.
