# E'PETS — como ligar o Angular nesta API

A API devolve e recebe JSON **com os mesmos nomes de campos dos models do Angular**
(`models/product.ts` e `models/user.ts`). Assim, nos services do front, basta trocar o
`localStorage` por `HttpClient`: as telas não precisam mudar.

## Como rodar

1. Rode `epets_banco.sql` no MySQL Workbench. Ele cria o banco e os 44 produtos do `seed.ts`.
2. Confira o `.env` **na raiz do projeto**, ao lado do `pom.xml`. Use o `.env.example` como modelo.
3. Suba a API (`mvn spring-boot:run` ou o botão Run do IntelliJ, com o Working directory na raiz do projeto).
4. Na primeira vez, a API cria o admin com `ADMIN_EMAIL` e `ADMIN_SENHA` do `.env`.
5. Teste as rotas com o `requisicoes-api.http`.

## Rotas, por service do Angular

| Service do Angular | Método de hoje | Rota da API | Quem pode |
|---|---|---|---|
| `auth.ts` | `login(email, senha)` | `POST /api/auth/login` `{ email, senha }` | todos |
| `auth.ts` | `cadastrar({ name, email, password })` | `POST /api/auth/cadastro` | todos |
| `auth.ts` | `alterarSenha(atual, nova)` | `PUT /api/auth/senha` `{ atual, nova }` | logado |
| `auth.ts` | conferir a sessão | `GET /api/auth/me` | logado |
| `products.ts` | `items` (loja) | `GET /api/produtos` | todos |
| `products.ts` | `byId(id)` | `GET /api/produtos/{id}` | todos |
| `products.ts` | `items` (painel, com `cost`) | `GET /api/admin/produtos` | admin |
| `products.ts` | `add(data)` | `POST /api/admin/produtos` | admin |
| `products.ts` | `update(id, data)` | `PUT /api/admin/produtos/{id}` | admin |
| `products.ts` | `remove(id)` | `DELETE /api/admin/produtos/{id}` | admin |
| `stock.ts` | `list` | `GET /api/admin/movimentacoes` | admin |
| `stock.ts` | `register(productId, type, quantity, reason)` | `POST /api/admin/movimentacoes` | admin |
| `orders.ts` | `create(order)` | `POST /api/pedidos` | todos |
| `orders.ts` | `byId(id)` | `GET /api/pedidos/{id}` | todos |
| `orders.ts` | `doUsuario(...)` | `GET /api/pedidos/meus` | cliente |
| `orders.ts` | `orders` (painel) | `GET /api/pedidos` | admin |
| — | avançar status do pedido | `PATCH /api/pedidos/{id}/status` | admin |
| `cart.ts` | cupom / frete | `POST /api/cupons/validar`, `GET /api/frete/{cep}` | todos |

**Token:** a resposta do login e do cadastro traz `{ token, tipo, expiraEm, user }`. O `user` tem
exatamente o formato `Usuario` do Angular (`role` vale `'admin'` ou `'cliente'`). Guarde o `token` junto da
sessão e envie em toda chamada com um interceptor: `Authorization: Bearer <token>`.

**Erros:** sempre `{ status, erro, detalhes }`. Mostre `erro` na tela; em erro de validação (400),
`detalhes` traz a lista `"campo: mensagem"`.

| Código | Quando |
|---|---|
| 400 | Dado inválido (ex.: CPF, CEP, telefone) |
| 401 | Login errado ou sem token |
| 403 | Logado, mas sem permissão (cliente numa rota de admin) |
| 404 | Produto ou pedido não encontrado |
| 409 | E-mail já cadastrado |
| 422 | Regra da loja (estoque insuficiente, senha atual errada, CEP fora da área) |

## O que muda no Angular (conflitos que sobram do lado do front)

1. **Nenhum service usa `HttpClient` ainda.** É preciso `provideHttpClient(withInterceptors([...]))` no
   `app.config.ts` e trocar o miolo dos services pelas rotas acima.
2. **Senha do admin:** o `auth.ts` tem o admin fixo `admin@epets.com.br` / `1234`. Com a API, vale a
   `ADMIN_SENHA` do `.env` (mínimo 8 caracteres). Apague o admin fixo do front.
3. **Pedido:** o front gera um id de 6 números. A API gera `EPT-2026-A7K3Q9` e devolve no campo `id`. A rota
   `/confirmacao/:id` continua igual: navegue com o `id` que a API devolveu.
4. **Valores do pedido:** o front manda `subtotal`, `frete` e `total`, mas a API **ignora** e recalcula com os
   preços do banco. Use os valores da resposta.
5. **Estoque:** finalizar a compra já dá baixa no estoque e registra a "Saída" na API. O `orders.ts` não deve
   mais chamar `stock.register(...)` sozinho.
6. **Produto novo:** o id (slug) é gerado pela API a partir do nome. Use o id da resposta.
7. **Excluir produto** só tira o produto do site (`ativo = 0`), para não quebrar os pedidos antigos.
8. **Custo:** o catálogo público (`/api/produtos`) não traz `cost`. O painel usa `/api/admin/produtos`.
9. **Pagamento:** o front manda `'cartao'`, que é gravado como `CREDITO` no banco e volta como `'cartao'`.
   `parcelas` aceita de 1 a 6 (o front oferece de 1 a 3).
10. **Entrega:** por padrão, a API entrega para qualquer CEP, como o front faz hoje. Para limitar, preencha
   `FRETE_CEP_PREFIXOS` no `.env` (ex.: `01,02,03,04,05`).
11. **Status do pedido:** a API devolve também `status`, `statusDescricao` e `etapas`. O `Order` do Angular
   ainda não tem esses campos, mas eles podem ser usados em "Meus pedidos".
