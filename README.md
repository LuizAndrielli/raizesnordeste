# 🌵 Raízes do Nordeste — API Back-end

> **Projeto Multidisciplinar — Trilha Back-End**  
> Centro Universitário Internacional UNINTER — 2026/1  
> **Aluno:** Luiz Augusto Andrielli | **RU:** 4679100  
> **Polo:** São Carlos - SP

---

## 📋 Sobre o Projeto

API RESTful desenvolvida em **Java 17 + Spring Boot 3.3** para a rede de lanchonetes **Raízes do Nordeste**.  
Suporta múltiplos canais de atendimento (APP, TOTEM, BALCÃO, PICKUP, WEB), controle de estoque por unidade, programa de fidelização e integração simulada com gateway de pagamento (mock).

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Finalidade |
|---|---|---|
| Java | 17 | Linguagem principal |
| Spring Boot | 3.3.4 | Framework base |
| Spring Security | 6.x | Autenticação e autorização |
| Spring Data JPA | 3.x | Persistência / ORM |
| H2 Database | Runtime | Banco em memória (desenvolvimento) |
| Flyway | 9.x | Migrations e versionamento do banco |
| JWT (jjwt) | 0.12.6 | Tokens de autenticação |
| SpringDoc OpenAPI | 2.6.0 | Documentação Swagger |
| Lombok | Latest | Redução de boilerplate |
| Maven | 3.9+ | Gerenciador de dependências |

---

## ✅ Pré-requisitos

- **Java 17** instalado ([Download](https://adoptium.net/))
- **Maven 3.9+** instalado ([Download](https://maven.apache.org/download.cgi))
- Git (opcional, para clonar)

Verifique as versões:
```bash
java -version   # deve mostrar 17.x
mvn -version    # deve mostrar 3.9.x
```

---

## 🚀 Como executar

### 1. Clone ou extraia o projeto

```bash
git clone https://github.com/seu-usuario/raizes-do-nordeste.git
cd raizes-do-nordeste
```

### 2. Configure as variáveis de ambiente (opcional)

O projeto já possui um `application.properties` configurado para rodar **sem nenhuma configuração adicional** com H2 em memória.

Caso queira customizar, crie um arquivo `.env` ou edite `src/main/resources/application.properties`:

```properties
# JWT (opcional — já configurado com valor padrão)
app.jwt.secret=seu-segredo-aqui
app.jwt.expiration-ms=86400000

# Porta (padrão: 8080)
server.port=8080
```

### 3. Instale as dependências e compile

```bash
mvn clean install -DskipTests
```

### 4. Execute as migrations e inicie a API

```bash
mvn spring-boot:run
```

> As migrations Flyway são executadas **automaticamente** na inicialização.  
> O banco H2 é criado em memória e populado com dados de seed (V2).

### 5. Verifique que a API subiu

```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
...
Started RaizesDoNordesteApplication in X.XXXs
```

---

## 📖 Documentação da API (Swagger)

Acesse no navegador após iniciar:

| URL | Descrição |
|---|---|
| http://localhost:8080/swagger-ui.html | Interface Swagger UI |
| http://localhost:8080/api-docs | JSON da especificação OpenAPI |
| http://localhost:8080/h2-console | Console do banco H2 |

**Configuração do H2 Console:**
- JDBC URL: `jdbc:h2:mem:raizesdb`
- User: `sa`
- Password: *(deixar em branco)*

---

## 🔐 Autenticação

A API usa **JWT Bearer Token**. Fluxo:

1. Faça login em `POST /auth/login`
2. Copie o `accessToken` da resposta
3. Em todas as requisições protegidas, adicione o header:
   ```
   Authorization: Bearer {accessToken}
   ```

### Usuários do seed (senha padrão: `Senha@123`)

| E-mail | Perfil | Permissões principais |
|---|---|---|
| admin@raizes.com | ADMIN | Acesso total |
| gerente@raizes.com | GERENTE | Pedidos, estoque, relatórios |
| atendente@raizes.com | ATENDENTE | Criar/atualizar pedidos |
| cozinha@raizes.com | COZINHA | Atualizar status de pedidos |
| cliente@raizes.com | CLIENTE | Pedidos, fidelidade |

---

## 🧪 Como testar com Postman/Insomnia

1. Importe o arquivo `raizes-nordeste-collection.json` (na raiz do projeto)
2. Configure a variável de ambiente `base_url = http://localhost:8080`
3. Execute na ordem sugerida:
   - **Auth** → Login (salva o token automaticamente)
   - **Produtos/Unidades** → Consultas públicas
   - **Pedidos** → Criar pedido (fluxo crítico)
   - **Pedidos** → Atualizar status
   - **Estoque** → Consultar e repor
   - **Fidelidade** → Saldo e histórico
   - **Erros** → Cenários negativos

---

## 🗂️ Estrutura do Projeto

```
src/main/java/br/com/raizesdonordeste/
├── RaizesDoNordesteApplication.java     # Ponto de entrada
│
├── domain/                              # Camada de Domínio
│   ├── entity/                          # Entidades JPA
│   │   ├── Usuario.java
│   │   ├── Unidade.java
│   │   ├── Produto.java
│   │   ├── Pedido.java
│   │   ├── ItemPedido.java
│   │   ├── Pagamento.java
│   │   ├── Estoque.java
│   │   ├── MovimentacaoEstoque.java
│   │   ├── Fidelidade.java
│   │   ├── HistoricoFidelidade.java
│   │   └── AuditLog.java
│   ├── enums/                           # Enumeradores do domínio
│   │   ├── CanalPedido.java             # APP, TOTEM, BALCAO, PICKUP, WEB
│   │   ├── StatusPedido.java
│   │   ├── PerfilUsuario.java
│   │   └── ...
│   └── repository/                      # Interfaces Spring Data JPA
│
├── application/                         # Camada de Aplicação
│   └── service/                         # Casos de uso / regras de negócio
│       ├── AuthService.java
│       ├── PedidoService.java           # Fluxo crítico
│       ├── EstoqueService.java
│       └── FidelidadeService.java
│
├── infrastructure/                      # Camada de Infraestrutura
│   ├── security/                        # JWT + Spring Security
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityConfig.java
│   ├── integration/                     # Gateway de pagamento (mock)
│   │   └── GatewayPagamentoMockClient.java
│   └── audit/                           # Auditoria de ações sensíveis
│       └── AuditService.java
│
└── api/                                 # Camada de API
    ├── controller/                      # Controllers REST
    │   ├── AuthController.java
    │   ├── PedidoController.java
    │   ├── ProdutoController.java
    │   ├── UnidadeController.java
    │   ├── EstoqueController.java
    │   └── FidelidadeController.java
    ├── exception/
    │   └── GlobalExceptionHandler.java  # Tratamento padronizado de erros
    └── config/
        └── OpenApiConfig.java           # Swagger/OpenAPI

src/main/resources/
├── application.properties
└── db/migration/
    ├── V1__criar_tabelas.sql            # Criação das tabelas
    └── V2__seed_dados_iniciais.sql      # Dados de teste
```

---

## 🔄 Fluxo Crítico (Fluxo A)

```
POST /pedidos
    │
    ├── Valida unidade e produtos
    ├── Verifica e reserva estoque (lock pessimista)
    ├── Cria pedido (status: AGUARDANDO_PAGAMENTO)
    ├── Solicita pagamento → GatewayPagamentoMockClient
    │       ├── APROVADO → status: PAGO → acumula pontos fidelidade
    │       └── RECUSADO → status permanece AGUARDANDO_PAGAMENTO
    ├── Registra auditoria
    └── Retorna HTTP 201 com PedidoResponseDTO
```

---

## 📊 Endpoints principais

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| POST | /auth/login | Login | Público |
| POST | /auth/cadastro | Cadastro | Público |
| GET | /produtos | Listar produtos | Público |
| GET | /unidades | Listar unidades | Público |
| POST | /pedidos | Criar pedido | JWT |
| GET | /pedidos | Listar pedidos (filtros: canalPedido, status) | JWT |
| GET | /pedidos/{id} | Buscar pedido | JWT |
| PATCH | /pedidos/{id}/status | Atualizar status | JWT (COZINHA+) |
| DELETE | /pedidos/{id} | Cancelar pedido | JWT |
| GET | /estoque/unidades/{id} | Consultar estoque | JWT (GERENTE+) |
| POST | /estoque/entrada | Entrada de estoque | JWT (GERENTE+) |
| GET | /fidelidade/clientes/{id}/saldo | Saldo de pontos | JWT |
| POST | /fidelidade/clientes/{id}/resgatar | Resgatar pontos | JWT |

---

## 🧪 Rodar testes automatizados

```bash
mvn test
```

---

## 🔒 Segurança e LGPD

- Senhas armazenadas com **BCrypt** (fator 10)
- Autenticação via **JWT** com expiração de 24h
- Autorização por **perfis/roles** em todos os endpoints sensíveis
- Coleta mínima de dados pessoais com **consentimento explícito** para fidelização
- **AuditLog** registra: login, criação/cancelamento de pedidos, mudança de status, movimentação de estoque
- H2 Console desabilitado em produção (habilitar apenas em `dev`)

---

## ⚠️ Observações

- O banco H2 é **em memória**: os dados são perdidos ao reiniciar a aplicação. Isso é intencional para o MVP.
- Para usar PostgreSQL em produção, altere as configurações de `datasource` no `application.properties`.
- O gateway de pagamento é um **mock** que aprova 80% das transações aleatoriamente.

---

*Projeto desenvolvido para fins acadêmicos — UNINTER 2026/1*
