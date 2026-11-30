# MetalNexo

Classificados para compra e venda de peças metálicas, sobras industriais e rebarbas. O backend Spring Boot também publica o frontend em HTML, CSS e JavaScript; assim, a interface e a API compartilham a mesma origem.

## Requisitos

- Java 25 (LTS) ou superior
- Maven 3.6+ (ou use o Maven Wrapper `.\mvnw.cmd` incluso no projeto)

## Executar

No PowerShell, na pasta do projeto, com `JAVA_HOME` apontando para o JDK 25:

```powershell
.\mvnw.cmd spring-boot:run
```

Abra `http://localhost:8080` no navegador. A API fica em `http://localhost:8080/api/anuncios`.

Para executar os testes automatizados:

```powershell
.\mvnw.cmd test
```

Os anúncios iniciais usam um número fictício de WhatsApp como exemplo. Substitua-o pelos dados reais da empresa ao publicar.

## API

- `GET /api/anuncios`: lista os anúncios ativos (aceita `busca`, `categoria`, `estado`, `tipoMetal`, `condicao`, `incluirVendidos=true` e `ordenar` = `recentes` | `menor_preco` | `maior_preco`).
- `GET /api/anuncios/paginado`: retorna os anúncios paginados (`pagina`, `tamanho` + os mesmos filtros e ordenação).
- `GET /api/anuncios/{id}`: retorna os detalhes de um anúncio específico.
- `POST /api/anuncios`: cria um anúncio e retorna o `codigoGerenciamento` (exibido apenas na criação) para gestão futura.
- `POST /api/anuncios/{id}/imagem`: faz upload de uma foto do material (`multipart/form-data`, campo `arquivo`, formatos JPG/PNG/WebP até 5 MB). As imagens são salvas em `./uploads/` e servidas em `/uploads/{arquivo}`.
- `PATCH /api/anuncios/{id}/status`: altera o status entre `ATIVO` e `VENDIDO` enviando `{"codigo": "MN-XXXX-XXXX", "status": "VENDIDO"}`.
- `DELETE /api/anuncios/{id}`: exclui o anúncio (e sua foto local) enviando o cabeçalho `X-Codigo-Gerenciamento: MN-XXXX-XXXX`.
- `GET /actuator/health`: endpoint de verificação de saúde para Docker, Render e Railway.

O banco H2 local é persistido em `metalnexo.mv.db`, e seis anúncios de exemplo são inseridos automaticamente na primeira inicialização em desenvolvimento (`metalnexo.seed.enabled=true`).

## Deploy em Produção

O projeto já está preparado com perfil `prod` (`application-prod.properties`), **PostgreSQL**, migrações **Flyway** (`src/main/resources/db/migration/V1__criar_tabela_anuncios.sql`), proteção anti-spam por IP (`RateLimitFilter`) e `Dockerfile` multi-stage.

### 1. Subir localmente com Docker + PostgreSQL

```powershell
Copy-Item .env.example .env
docker compose up --build
```

Acesse `http://localhost:8080`. Os dados do PostgreSQL e as fotos em `/app/uploads` ficam salvos em volumes Docker persistentes.

### 2. Publicar 100% na Vercel (Container Docker + Neon Postgres)

A Vercel detecta automaticamente o `Dockerfile` e executa a aplicação Spring Boot (API + frontend) como um **Container Function**:

1. Importe o repositório na **Vercel** (o projeto já é detectado como `container`).
2. Na aba **Storage** do projeto na Vercel, clique em **Create Database → Neon (Serverless Postgres)** e conecte ao projeto.
   - O `application-prod.properties` já lê automaticamente `PGHOST_UNPOOLED` / `PGHOST`, `PGDATABASE`, `PGUSER` e `PGPASSWORD` com SSL negociado (`sslmode=prefer`) e aplica as migrações **Flyway** na primeira inicialização.
3. Confirme as variáveis de ambiente do projeto:
   - `PORT=8080`
   - `METALNEXO_UPLOADS_DIR=/tmp/uploads`
   - `METALNEXO_SEED_ENABLED=false` (mude para `true` apenas se quiser popular os 6 anúncios de demonstração na primeira subida).
4. Faça **Redeploy** após conectar o banco Neon.
5. Para fotos permanentes (já que containers serverless têm disco efêmero ao escalar para zero), integre **Vercel Blob** ou **Cloudflare R2 / S3** implementando a interface `ImagemStorage`.

### 3. Alternativa: Render / Railway / Fly.io

1. No **Render**, crie um **Blueprint** apontando para o repositório (ele lerá o arquivo `render.yaml` automaticamente, criando o serviço Docker + banco PostgreSQL com `DB_HOST`, `DB_PORT`, `DB_NAME`, usuário e senha já conectados em JDBC).
2. Para fotos permanentes no plano gratuito do Render, monte um Persistent Disk em `/app/uploads` ou implemente `ImagemStorage` em nuvem.
