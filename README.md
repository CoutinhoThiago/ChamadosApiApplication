# API de Gerenciamento de Chamados — Trabalho 02

**Disciplina:** Linguagens para Aplicação Comercial  
**Tecnologias:** Java 17, Spring Boot, Spring Data JPA, PostgreSQL e JSON.

Esta versão evolui a API do Trabalho 01: substitui o armazenamento em memória por PostgreSQL, utiliza Repository e Service, separa os contratos JSON por DTOs e oferece CRUD completo.

## 1. Requisitos

- JDK 17.
- PostgreSQL instalado e em execução (testado como configuração local em Windows).
- Maven Wrapper incluído (`mvnw.cmd`); não é necessário instalar Maven globalmente.
- Acesso à internet na primeira execução para baixar dependências.

## 2. Configuração do PostgreSQL

Na raiz do projeto, copie o exemplo:

```powershell
Copy-Item .env.example .env
```

Edite `.env` e informe a senha configurada para o usuário PostgreSQL `postgres`:

```properties
DB_URL=jdbc:postgresql://127.0.0.1:5432/chamados_db
DB_ADMIN_URL=jdbc:postgresql://127.0.0.1:5432/postgres
DB_NAME=chamados_db
DB_USERNAME=postgres
DB_PASSWORD=SUA_SENHA_LOCAL
```

O arquivo `.env` é ignorado pelo Git. **Não envie sua senha ao GitHub.**

Confirme que o serviço está ativo (exemplo PostgreSQL 18 no Windows):

```powershell
Get-Service postgresql-x64-18
```

Se estiver parado, abra o PowerShell como administrador e execute:

```powershell
Start-Service postgresql-x64-18
```

## 3. Criação automática do banco e da tabela

Antes de iniciar o Spring Boot pela classe principal, `DatabaseBootstrap` lê as configurações locais e conecta ao banco administrativo `postgres`. Ele consulta `pg_database` e cria `chamados_db` se ainda não existir. O usuário informado precisa ter permissão `CREATEDB`.

Depois, o Spring Boot configura o datasource e o Hibernate, com `spring.jpa.hibernate.ddl-auto=update`, cria a tabela `chamados` se necessário. O bootstrap não instala nem inicia o serviço PostgreSQL: o servidor precisa estar funcionando antes da aplicação.

`ChamadoDataInitializer` cadastra dez chamados fictícios somente se a tabela estiver vazia. Ao reiniciar, não duplica nem sobrescreve os registros existentes.

## 4. Executar no VS Code

Abra a pasta que contém `pom.xml` e `mvnw.cmd`. No terminal PowerShell integrado:

```powershell
java -version
.\mvnw.cmd clean test
```

Para iniciar a aplicação:

```powershell
.\mvnw.cmd spring-boot:run
```

Ao iniciar corretamente, o terminal deve apresentar mensagens indicando que o Hikari conectou ao banco e que o Tomcat subiu na porta 8080.

## 5. Arquitetura

- `controller`: recebe requisições HTTP e devolve respostas/DTOs.
- `service`: valida dados, aplica regras de negócio e converte entidade/DTO.
- `repository`: Spring Data JPA (`JpaRepository` e `JpaSpecificationExecutor`).
- `model`: entidade JPA `Chamado`, enums `Prioridade` e `StatusChamado`.
- `dto`: `ChamadoRequest` (entrada), `ChamadoResponse` (saída) e `ApiErrorResponse` (erros).
- `config`: criação prévia do database e carga de dados iniciais.
- `exception`: exceções de negócio e tratamento HTTP centralizado.

A busca combinada do `GET /chamados` utiliza `Specification`, adicionando somente os predicados dos filtros informados. Isso evita parâmetros nulos em expressões `LOWER()`/`LIKE()` e corrige o erro PostgreSQL `function lower(bytea) does not exist`.

## 6. Endpoints

| Método | Caminho | Descrição | HTTP de sucesso |
|---|---|---|---:|
| GET | `/chamados` | Lista todos; aceita filtros opcionais combinados `setor`, `prioridade` e `texto`. | 200 |
| GET | `/chamados/{id}` | Consulta por ID. | 200 |
| GET | `/chamados/setor?nome=financeiro` | Filtra por setor. | 200 |
| GET | `/chamados/prioridade?nivel=alta` | Filtra por prioridade. | 200 |
| GET | `/chamados/busca?texto=impressora` | Busca parcial pelo título. | 200 |
| GET | `/chamados/criticos` | Prioridade ALTA e status diferente de RESOLVIDO. | 200 |
| GET | `/chamados/resumo` | Quantidade por status e total. | 200 |
| POST | `/chamados` | Cadastra um chamado. | 201 |
| PUT | `/chamados/{id}` | Atualiza um chamado existente, mantendo seu ID. | 200 |
| DELETE | `/chamados/{id}` | Exclui um chamado. | 204 |

Códigos adicionais: `400` para dados ou parâmetros inválidos e `404` quando o ID não existe.

## 7. Exemplos JSON

### POST `/chamados`

```json
{
  "titulo": "Notebook não inicia",
  "solicitante": "Marcos Silva",
  "setor": "Suporte",
  "prioridade": "ALTA"
}
```

O `status` é opcional no cadastro e assume `ABERTO`. O ID é gerado pelo banco.

### PUT `/chamados/{id}`

```json
{
  "titulo": "Notebook com falha na inicialização",
  "solicitante": "Marcos Silva",
  "setor": "Suporte",
  "prioridade": "MEDIA",
  "status": "EM_ANDAMENTO"
}
```

O Service busca a entidade pelo ID, altera seus campos e salva a mesma entidade; não cria outro registro. Se o status não for informado no PUT, o status atual é mantido.

Prioridades aceitas: `BAIXA`, `MEDIA`, `ALTA`. Status aceitos: `ABERTO`, `EM_ANDAMENTO`, `RESOLVIDO`.

## 8. Swagger / OpenAPI

Com a API em execução:

- Swagger UI: http://localhost:8080/swagger-ui.html
- Documento OpenAPI: http://localhost:8080/v3/api-docs

## 9. Testes

Os testes automatizados usam H2 em memória com o perfil `test`, sem depender do PostgreSQL local. Execute:

```powershell
.\mvnw.cmd clean test
```

A suíte inclui o cenário que falhava (`GET /chamados` sem filtros), filtros combinados, prioridade inválida, CRUD e IDs inexistentes.

Além dos testes automatizados, a demonstração manual deve incluir as dez requisições pedidas no enunciado e a persistência: cadastre um chamado, anote o ID, pare a aplicação com `Ctrl+C`, inicie novamente e consulte o mesmo ID.

## 10. Evidências para entrega

Salve capturas reais do Swagger ou Postman em `docs/evidencias/`, mostrando requisição, código HTTP, resposta JSON (quando houver) e uma explicação curta. Inclua pelo menos:

1. GET `/chamados`;
2. GET `/chamados/{id}`;
3. filtro por setor;
4. filtro por prioridade;
5. busca por título;
6. chamados críticos;
7. resumo;
8. POST;
9. PUT;
10. DELETE;
11. persistência após reinicialização;
12. respostas 404 para GET, PUT e DELETE de IDs inexistentes.

As capturas devem ser geradas no ambiente local após a execução. Não foram incluídas evidências fictícias.
