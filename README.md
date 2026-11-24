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

- `GET /api/anuncios`: lista os anúncios.
- `GET /api/anuncios/{id}`: retorna os detalhes de um anúncio específico.
- `GET /api/anuncios?busca=chapa`: busca por título, descrição, categoria, cidade ou vendedor.
- `GET /api/anuncios?categoria=Tubos`: filtra por categoria.
- `GET /api/anuncios?estado=SP`: filtra por estado (UF).
- `POST /api/anuncios`: cria um anúncio. Envie `titulo`, `categoria`, `descricao`, `preco`, `quantidade`, `unidade`, `cidade`, `estado` (UF válida), `vendedor` e `whatsapp` (10 a 13 dígitos com DDD, formatado ou somente números) em JSON.
- `POST /api/anuncios/{id}/imagem`: faz upload de uma foto do material (`multipart/form-data`, campo `arquivo`, formatos JPG/PNG/WebP até 5 MB). As imagens são salvas em `./uploads/` e servidas em `/uploads/{arquivo}`.

O banco H2 é persistido em `metalnexo.mv.db`, e seis anúncios de exemplo são inseridos automaticamente na primeira inicialização.
