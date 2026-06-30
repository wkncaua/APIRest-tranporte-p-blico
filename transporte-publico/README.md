# Sistema de Transporte Público - API RESTful

## Tecnologias
- Java 17
- Spring Boot 3.2.3
- Spring Data JPA
- PostgreSQL
- Swagger/OpenAPI 3
- Lombok

## Como executar

### 1. Pré-requisitos
- Java 17+
- Maven 3.8+
- PostgreSQL instalado e rodando

### 2. Criar o banco de dados
```sql
CREATE DATABASE transporte_publico;
```

### 3. Configurar credenciais
Edite o arquivo `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/transporte_publico
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
```

### 4. Executar o projeto
```bash
mvn spring-boot:run
```

### 5. Acessar o Swagger
Abra no navegador: http://localhost:8080/swagger-ui.html

---

## Entidades

### Linha
Representa uma linha de ônibus (ex: Linha 101 - Centro/Aeroporto)

### Ônibus
Veículo associado a uma linha

### Horário
Horário de saída/chegada de uma linha em determinado dia da semana

---

## Rotas da API

### Linhas `/api/linhas`
| Método | URL | Descrição |
|--------|-----|-----------|
| GET | /api/linhas | Listar todas as linhas |
| GET | /api/linhas/ativas | Listar linhas ativas |
| GET | /api/linhas/{id} | Buscar linha por ID |
| POST | /api/linhas | Criar nova linha |
| PUT | /api/linhas/{id} | Atualizar linha |
| DELETE | /api/linhas/{id} | Deletar linha |

### Ônibus `/api/onibus`
| Método | URL | Descrição |
|--------|-----|-----------|
| GET | /api/onibus | Listar todos os ônibus |
| GET | /api/onibus/{id} | Buscar ônibus por ID |
| GET | /api/onibus/linha/{linhaId} | Listar ônibus por linha |
| POST | /api/onibus | Cadastrar ônibus |
| PUT | /api/onibus/{id} | Atualizar ônibus |
| DELETE | /api/onibus/{id} | Deletar ônibus |

### Horários `/api/horarios`
| Método | URL | Descrição |
|--------|-----|-----------|
| GET | /api/horarios | Listar todos os horários |
| GET | /api/horarios/{id} | Buscar horário por ID |
| GET | /api/horarios/linha/{linhaId} | Horários de uma linha |
| GET | /api/horarios/dia/{diaSemana} | Horários por dia (SEG-SEX, SAB, DOM) |
| POST | /api/horarios | Criar horário |
| PUT | /api/horarios/{id} | Atualizar horário |
| DELETE | /api/horarios/{id} | Deletar horário |

---

## Exemplos de JSON

### Criar Linha
```json
POST /api/linhas
{
  "numero": "101",
  "nome": "Centro / Aeroporto",
  "origem": "Terminal Central",
  "destino": "Aeroporto Internacional",
  "ativa": true
}
```

### Criar Ônibus
```json
POST /api/onibus
{
  "placa": "ABC-1234",
  "capacidade": 80,
  "modelo": "Volvo B270F",
  "anoFabricacao": 2020,
  "ativo": true,
  "linhaId": 1
}
```

### Criar Horário
```json
POST /api/horarios
{
  "horarioSaida": "06:00:00",
  "horarioChegada": "06:45:00",
  "diaSemana": "SEG-SEX",
  "linhaId": 1
}
```
