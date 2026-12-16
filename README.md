# Muriba Market — Loja Digital (Android)

Plataforma Android em **Kotlin + Jetpack Compose** para venda de e-books, cursos e ficheiros digitais com pagamentos via **M-Pesa** e **e-Mola**, compra direta sem conta obrigatória, comentários moderados com avaliação por estrelas e painel privado de administrador.

## Como gerar e descarregar o APK automaticamente no GitHub

Este repositório inclui o workflow automático `.github/workflows/build-apk.yml`.

1. Exporte este projeto para o seu repositório no **GitHub**.
2. Aceda ao separador **Actions** do repositório no GitHub:
   - O workflow **Build Muriba Market APK** inicia automaticamente a cada `push` nas branches `main`/`master` (ou manualmente clicando em **Run workflow**).
3. Quando o build terminar com sucesso:
   - Abra a execução em **Actions** e descarregue o ficheiro **`MuribaMarket-APK`** na secção **Artifacts** (contém `MuribaMarket-release.apk` e `MuribaMarket-debug.apk`).
   - Opcionalmente, execute manualmente com a opção **"Criar GitHub Release pública com o APK anexado"** ativa (ou crie uma tag `v1.0.0`) para disponibilizar o APK diretamente na página **Releases**.

### Assinatura Oficial para Google Play (Opcional)

Sem nenhuma configuração extra, o GitHub Actions já gera APKs instaláveis sem falhas.  
Se pretender assinar `MuribaMarket-release.apk` e `MuribaMarket-release.aab` com a sua própria chave de publicação, adicione os seguintes **Repository Secrets** em *Settings → Secrets and variables → Actions*:

- `KEYSTORE_BASE64`: conteúdo da sua `.jks` (com alias `upload`) codificado em Base64 (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: palavra-passe da keystore
- `KEY_PASSWORD`: palavra-passe da chave `upload`

## Configuração Inicial da Loja

- **M-Pesa (padrão):** `858165268`
- **e-Mola (padrão):** `876699965`
- Ambos podem ser alterados a qualquer momento dentro do **Painel Privado do Administrador**.
- Enquanto um endpoint backend HTTPS com credenciais comerciais oficiais (Vodacom M-Pesa Open API / Movitel e-Mola API) não estiver configurado, as encomendas permanecem **Pendentes de confirmação** e são validadas manualmente pelo administrador antes da liberação do produto digital.
