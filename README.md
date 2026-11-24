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

O banco H2 é persistido em `metalnexo.mv.db`, e seis anúncios de exemplo são inseridos automaticamente na primeira inicialização.
