# Muriba Market — Loja Digital (Android)

Plataforma Android em **Kotlin + Jetpack Compose** para venda de e-books, cursos e ficheiros digitais com pagamentos via **M-Pesa** e **e-Mola**, compra direta sem conta obrigatória, comentários moderados com avaliação por estrelas e painel privado de administrador.

## Como gerar e descarregar o APK no GitHub

Este repositório inclui o workflow automático `.github/workflows/build-apk.yml` configurado com permissões mínimas (`contents: read`) para não ser negado por políticas do GitHub.

### Opção 1: Exportação direta + GitHub Actions
1. Exporte o projeto (ou envie via Git / **Export as ZIP** para o seu repositório no GitHub).
2. Se o envio automático pelo AI Studio for negado especificamente por conter `.github/workflows/build-apk.yml` (restrição de permissão `workflow` do GitHub em aplicações OAuth):
   - Descarregue via **Export as ZIP** no menu do AI Studio e carregue os ficheiros no GitHub (ou crie `.github/workflows/build-apk.yml` diretamente no site do GitHub com **Add file → Create new file**).
3. No GitHub, abra **Actions → Build Muriba Market APK → Run workflow**.
4. No final da execução, descarregue o ficheiro **`MuribaMarket-APK`** em **Artifacts** (contém `MuribaMarket-release.apk` e `MuribaMarket-debug.apk`).

### Opção 2: Gerar APK localmente ou em qualquer servidor Linux/macOS
```bash
bash scripts/build-apks.sh
```

### Assinatura Oficial para Google Play (Opcional)
Para assinar com a sua própria keystore em *Settings → Secrets and variables → Actions*:
- `KEYSTORE_BASE64`: ficheiro `.jks` (com alias `upload`) em Base64
- `STORE_PASSWORD`: palavra-passe da keystore
- `KEY_PASSWORD`: palavra-passe da chave `upload`

## Configuração Inicial da Loja
- **M-Pesa (padrão):** `858165268`
- **e-Mola (padrão):** `876699965`
- Editáveis no **Painel Privado do Administrador**.
