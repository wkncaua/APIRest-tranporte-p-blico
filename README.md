# Sistema de Transporte Publico

Trabalho de Implementacao de Software - Universidade do Vale do Rio dos Sinos (UNISINOS)

## Integrantes

- _______________________________________________
- _______________________________________________
- _______________________________________________

## Link do video de apresentacao

_______________________________________________

---

## Descricao do problema

O sistema gerencia a operacao de uma empresa de transporte publico. O dominio modelado
e composto por tres entidades principais:

- **Linha**: representa uma linha de onibus (numero, nome, origem, destino, status).
- **Onibus**: veiculo da frota, vinculado a uma linha (placa, modelo, capacidade, ano, status).
- **Horario**: horario de saida/chegada de uma linha em determinado dia da semana
  (SEG-SEX, SAB, DOM).

O backend (Trabalho do Grau A) expoe uma API RESTful para o gerenciamento dessas
entidades, e o frontend (Trabalho do Grau B) consome essa API atraves de uma interface
em Vue.js, cobrindo todas as operacoes CRUD.

---

## Estrutura do projeto

```
/
├── transporte-publico/     → Backend (Java + Spring Boot + PostgreSQL)
├── transporte-frontend/    → Frontend (Vue.js + Vite)
└── README.md                → este arquivo
```

---

## Como executar o Backend

### Pre-requisitos
- Java 17+
- Maven 3.8+
- PostgreSQL em execucao

### Passos

1. Crie o banco de dados:
```sql
CREATE DATABASE transporte_publico;
```

2. Configure as credenciais em `transporte-publico/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/transporte_publico
spring.datasource.username=postgres
spring.datasource.password=postgres
```

3. Entre na pasta do backend e execute:
```bash
cd transporte-publico
mvn spring-boot:run
```

4. A API estara disponivel em `http://localhost:8080`
   Documentacao Swagger: `http://localhost:8080/swagger-ui.html`

> O backend ja possui CORS configurado para aceitar requisicoes do frontend em
> `http://localhost:5173` (porta padrao do Vite).

---

## Como executar o Frontend

### Pre-requisitos
- Node.js 18+

### Passos

1. Entre na pasta do frontend e instale as dependencias:
```bash
cd transporte-frontend
npm install
```

2. Configure a URL do backend (arquivo `.env` na raiz do frontend):
```env
VITE_API_BASE_URL=http://localhost:8080/api
```
> Um arquivo `.env.example` esta disponivel como modelo.

3. Inicie a aplicacao:
```bash
npm run dev
```

4. Acesse no navegador: `http://localhost:5173`

---

## Variavel de ambiente da URL do backend

A URL base do backend e configurada atraves da variavel de ambiente
**`VITE_API_BASE_URL`**, definida no arquivo `transporte-frontend/.env`.
Nenhuma URL e fixada diretamente no codigo-fonte; todas as chamadas HTTP
passam pela camada de services (`src/services/`), que le essa variavel
atraves de `import.meta.env.VITE_API_BASE_URL`.

---

## Rotas implementadas no Frontend

| Rota | Tela | Finalidade |
|------|------|------------|
| `/` | Inicio | Pagina inicial com atalhos para as 3 entidades |
| `/linhas` | Lista de Linhas | Listagem com busca, filtro por status e ordenacao |
| `/linhas/novo` | Formulario de Linha | Cadastro de nova linha |
| `/linhas/:id` | Detalhe da Linha | Exibe dados da linha, onibus e horarios vinculados |
| `/linhas/:id/editar` | Formulario de Linha | Edicao de linha existente |
| `/onibus` | Lista de Onibus | Listagem com busca, filtro por linha e ordenacao |
| `/onibus/novo` | Formulario de Onibus | Cadastro de novo onibus |
| `/onibus/:id` | Detalhe do Onibus | Exibe dados completos do veiculo |
| `/onibus/:id/editar` | Formulario de Onibus | Edicao de onibus existente |
| `/horarios` | Lista de Horarios | Listagem com filtro por linha, dia da semana e ordenacao |
| `/horarios/novo` | Formulario de Horario | Cadastro de novo horario |
| `/horarios/:id/editar` | Formulario de Horario | Edicao de horario existente |

---

## Bibliotecas adicionais utilizadas no Frontend

| Biblioteca | Motivo |
|------------|--------|
| **vue-router** | Navegacao entre as telas (listagem, formulario e detalhe) de cada entidade, conforme exigido no enunciado. |
| **axios** | Cliente HTTP utilizado na camada de services para comunicacao centralizada com o backend REST. |

Nao foram utilizadas bibliotecas de UI ou gerenciamento de estado: a estilizacao foi
feita em CSS puro (arquivo `src/style.css`) e o estado das telas e gerenciado com a
Composition API do proprio Vue (`ref`, `reactive`, `computed`).

---

## Tratamento de estados

Todas as telas de listagem tratam quatro estados, exibidos atraves do componente
reutilizavel `StateBox`:

- **Carregando**: spinner enquanto os dados sao buscados na API.
- **Sucesso**: exibe a tabela com os dados.
- **Erro**: mensagem de erro com botao "Tentar novamente" caso a API esteja
  indisponivel.
- **Lista vazia**: mensagem orientando o usuario a ajustar filtros ou cadastrar
  um novo item.

Operacoes de criacao, edicao e exclusao exibem notificacoes (toasts) de sucesso
ou erro no canto superior direito da tela. A exclusao exige confirmacao explicita
do usuario atraves de um modal.
