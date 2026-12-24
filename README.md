# ConfirmAí, Boy! — aplicativo Android nativo 🏍️

Aplicativo Android do **ConfirmAí, Boy!**, feito para motoboys confirmarem
entregas próprias do iFood mais rápido. Não está na Play Store: o APK é
instalado direto no celular.

## Como funciona

- A tela principal carrega a versão web do ConfirmAí, Boy!
  (https://confirmaiboy.diegovansaviscabal.workers.dev) dentro do aplicativo.
  **Essa parte atualiza sozinha toda vez que o app abre** — scanner de
  comandas, fila, km, rota no Google Maps e conta do turno sempre na versão
  mais nova, sem precisar reinstalar nada.
- A parte **nativa** (este APK) existe para a automação que a web não permite:
  um serviço de acessibilidade que, na página oficial de confirmação do
  iFood, toca em **"Cheguei no local"** e **preenche os 8 dígitos do
  localizador sozinho**. Você só digita o código de 4 dígitos do cliente.
  O código do cliente **nunca** é guardado nem preenchido pelo app.

## Como instalar

1. Baixe o arquivo `ConfirmAiBoy.apk`.
2. Toque nele para instalar. O Android vai pedir para permitir
   **"instalar aplicativos desconhecidos"** para o app de onde você abriu o
   arquivo (navegador/arquivos) — permita, é uma vez só.
3. Abra o ConfirmAí, Boy!, faça login na sua conta e permita câmera e
   localização quando ele pedir.

## Como ativar a automação (uma vez só)

1. Dentro do app, na porta do cliente, o botão verde da entrega já guarda o
   localizador e abre a página do iFood.
2. Para a automação preencher sozinha, ative o serviço de acessibilidade:
   **Configurações → Acessibilidade → ConfirmAí, Boy! — preencher
   localizador → Ativar**. (O app também tem uma tela "Automação iFood" com
   um botão que abre essas configurações.)
3. Pronto: nas próximas entregas, ao abrir a página do iFood, o localizador
   já entra preenchido. Confira os dígitos e digite o código do cliente.

> Se o iFood mudar a página de confirmação, a automação pode parar de
> preencher até sair uma atualização do app. O botão verde continua copiando
> o localizador para colar na mão, como plano B.

## Atualização automática do APK

Ao abrir, o app consulta o arquivo `version.json` hospedado na Cloudflare
do Diego, junto da versão web
(https://confirmaiboy.diegovansaviscabal.workers.dev/version.json). O
projeto **não é público**: o GitHub do Diego serve só como backup privado
opcional do código-fonte, e o update não depende de repositório público.

```json
{
  "versionCode": 2,
  "versionName": "1.1",
  "apkUrl": "https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk",
  "notes": "O que mudou nesta versão"
}
```

Se o `versionCode` for maior que o instalado, o app baixa o APK do
`apkUrl` (Cloudflare) e abre o instalador. **O Android sempre pede a
confirmação do usuário** para instalar atualização fora da Play Store —
não existe instalação silenciosa. É só tocar em "Atualizar" e confirmar.

Para publicar uma versão nova:

1. Suba `versionCode`/`versionName` no `AndroidManifest.xml` e no
   `src/com/confirmaiboy/app/Config.java`.
2. Rode `./build.sh` (assina com a mesma keystore de sempre — atualizações
   precisam da mesma assinatura).
3. Copie o `ConfirmAiBoy.apk` e o `version.json` atualizado (novo
   `versionCode`) para a pasta da versão web
   (`~/workspace/confirma-ai-boy-supabase/`) e rode
   `node deploy-cloudflare.mjs` para publicar os dois na Cloudflare.

⚠️ **A keystore de assinatura (`confirmaiboy.keystore`) NUNCA vai para o
GitHub** — ela está no `.gitignore`. Quem tiver a keystore pode assinar
apps como se fosse você. Guarde uma cópia em lugar seguro: sem ela, não dá
para atualizar o app instalado (só desinstalar e instalar de novo).

## Como compilar

Requer JDK 17 e Android SDK (build-tools 34, platform android-34):

```bash
./build.sh
```

O script compila com `aapt2` + `javac` + `d8`, alinha com `zipalign` e
assina com `apksigner`, gerando `ConfirmAiBoy.apk` na raiz do projeto.
Sem Gradle, sem dependências externas.

## Estrutura

- `src/com/confirmaiboy/app/MainActivity.java` — WebView + ponte nativa
  (`window.ConfirmAiNative.setLocator(...)`)
- `src/com/confirmaiboy/app/LocatorAccessibilityService.java` — automação
  do localizador na página do iFood
- `src/com/confirmaiboy/app/Updater.java` — auto-update via `version.json`
- `src/com/confirmaiboy/app/SettingsActivity.java` — tela da automação
- `src/com/confirmaiboy/app/Config.java` — URL do app e do `version.json`
  (ambos na Cloudflare do Diego; GitHub só backup privado opcional)
