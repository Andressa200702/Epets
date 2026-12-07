# 🐾 EPETS

Loja virtual de rações e acessórios para pets, com painel administrativo para gestão de produtos e estoque. Projeto integrador (Back + Front) desenvolvido no curso de Análise e Desenvolvimento de Sistemas do Centro Universitário Senac.

<img width="1892" height="907" alt="image" src="https://github.com/user-attachments/assets/178a9900-953c-4cde-b3a7-3b15cdc99f7c" />

<img width="1888" height="880" alt="image" src="https://github.com/user-attachments/assets/c888e42e-eca3-469c-818e-7a7b2ac18064" />

## ✨ Funcionalidades

**Loja**
- Catálogo de produtos e página de detalhe
- Sacola de compras com controle de quantidade
- Checkout com validação de CPF e cálculo de frete
- Cupom de desconto
- Tela de confirmação do pedido
- Formulário de contato

**Painel administrativo (ADMIN)**
- Login protegido por JWT
- Visão geral
- Gestão de produtos
- Controle de estoque com histórico de movimentações

## 🛠️ Tecnologias

| Camada | Tecnologias |
| --- | --- |
| Front-end | Angular, TypeScript, CSS |
| Back-end | Java 17, Spring Boot, Spring Security, Spring Data JPA, Bean Validation |
| Autenticação | JWT |
| Banco de dados | H2 (local, em arquivo) com suporte a MySQL |
| Infra | Docker, Maven |

## 📁 Estrutura

```
Epets/
├── EPETS-Angular-dev/epets-angular   # Front-end (Angular)
└── EPETS-SpringBoot                  # API REST (Spring Boot)
```

## 🚀 Como rodar

### Pré-requisitos
- Java 17+
- Node.js e npm
- Maven (ou o wrapper do projeto)

### 1. Back-end

```bash
cd EPETS-SpringBoot
cp .env.example .env     # no Windows: copy .env.example .env
```

Abra o `.env` e preencha os valores (principalmente `JWT_SECRET` com no mínimo 32 caracteres e `ADMIN_SENHA` com no mínimo 8). Depois:

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. O banco H2 é criado automaticamente na pasta `data/`.

### 2. Front-end

```bash
cd EPETS-Angular-dev/epets-angular
npm install
npm start
```

O site abre em `http://localhost:4200`.

## ⚙️ Variáveis de ambiente

Veja o arquivo [`.env.example`](EPETS-SpringBoot/.env.example). As principais:

| Variável | Para que serve |
| --- | --- |
| `JWT_SECRET` | Segredo que assina os tokens de login |
| `JWT_EXPIRACAO_MINUTOS` | Quanto tempo o login vale |
| `ADMIN_EMAIL` / `ADMIN_SENHA` | Credenciais do painel administrativo |
| `CORS_ORIGENS` | Endereços do front liberados na API |
| `FRETE_VALOR` | Valor do frete |
| `CUPOM_CODIGO` / `CUPOM_PERCENTUAL` | Cupom de desconto e seu percentual |

> ⚠️ O arquivo `.env` real nunca deve ser enviado ao GitHub. Ele já está no `.gitignore`.

## 🐳 Docker (back-end)

```bash
cd EPETS-SpringBoot
docker build -t epets-backend .
docker run -p 8080:8080 --env-file .env epets-backend
```

## 👩‍💻 Autores

**Andressa, Ana Clara Chagas, Alex Casuo, Vinicius Maia e Tais Akemi** 
