# Microsserviços — Etapa 1

Projeto com dois microsserviços Spring Boot: **User Service** (autenticação JWT) e **Email Service** (estrutura base).

## Pré-requisitos

- Java 17+
- Maven 3.8+
- MySQL 8+
- (Opcional) Postman para testar os endpoints

## Configuração do banco de dados

Execute o script abaixo no MySQL antes de iniciar os serviços:

```sql
CREATE DATABASE ms_user;
CREATE DATABASE ms_email;
```

O arquivo [`create-databases.sql`](create-databases.sql) contém esses comandos prontos.

## Configuração das aplicações

Cada serviço possui um arquivo `application.properties.example`. Copie-o e renomeie para `application.properties`, preenchendo com suas credenciais:

```bash
# User Service
cp user-service/src/main/resources/application.properties.example \
   user-service/src/main/resources/application.properties

# Email Service
cp email-service/src/main/resources/application.properties.example \
   email-service/src/main/resources/application.properties
```

> **Atenção:** `application.properties` está no `.gitignore` e nunca deve ser commitado.

## Como executar

Abra dois terminais e rode cada serviço separadamente:

```bash
# Terminal 1 — User Service (porta 8081)
cd user-service
mvn spring-boot:run

# Terminal 2 — Email Service (porta 8082)
cd email-service
mvn spring-boot:run
```

## Endpoints — User Service

| Método | Endpoint | Acesso | Descrição |
|--------|----------|--------|-----------|
| POST | `/users` | Público | Cria um novo usuário |
| POST | `/users/login` | Público | Autentica e retorna token JWT |
| GET | `/users/test/customer` | ROLE_CUSTOMER | Endpoint protegido |
| GET | `/users/test/admin` | ROLE_ADMIN | Endpoint protegido |

### Criar usuário

```json
POST /users
{
  "email": "usuario@email.com",
  "password": "senha123",
  "role": "ROLE_CUSTOMER"
}
```

### Login

```json
POST /users/login
{
  "email": "usuario@email.com",
  "password": "senha123"
}
```

Resposta:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### Usar token nos endpoints protegidos

```
Authorization: Bearer <token>
```

## Estrutura do projeto

```
entrega1_CP3025586/
├── user-service/               # Porta 8081 — JWT + MySQL
│   └── src/main/java/com/example/userservice/
│       ├── config/             # SecurityConfiguration
│       ├── controller/         # UserController
│       ├── dto/                # CreateUserDto, LoginUserDto, RecoveryJwtTokenDto
│       ├── entity/             # User, Role, RoleName
│       ├── filter/             # UserAuthenticationFilter
│       ├── repository/         # UserRepository, RoleRepository
│       ├── security/           # JwtTokenService, UserDetailsImpl, UserDetailsServiceImpl
│       └── service/            # UserService
│
├── email-service/              # Porta 8082 — estrutura base (Etapa 1)
│   └── src/main/java/com/example/emailservice/
│       └── EmailServiceApplication.java
│
├── create-databases.sql        # Script de criação dos bancos
└── README.md
```

## Critérios de aceite (Etapa 1)

- [x] User Service sobe sem erros e conecta ao banco `ms_user`
- [x] `POST /users` cria registro nas tabelas `users` e `roles`
- [x] `POST /users/login` retorna token JWT válido
- [x] Email Service sobe na porta 8082 sem erros
- [x] Código commitado com tag `entrega1`
