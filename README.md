![ConfirmAí, Boy!](https://confirmaiboy.diegovansaviscabal.workers.dev/docs/banner.png)

# ConfirmAí, Boy! 🏍️

**Escaneia a comanda, monta a rota e confirma a entrega sem digitar o localizador na mão.**

Aplicativo Android feito para motoboy de verdade: você fotografa as comandas da
saída, o app lê tudo, calcula os km, monta a melhor rota no Google Maps e, ao
chegar no cliente, já abre a confirmação do iFood com o localizador preenchido.
Você só pede o código de 4 dígitos e confirma.

Grátis, em **português brasileiro**, criado por **Diego Vansavis**, motoboy em
Maringá – PR. Feito por motoboy, para motoboys.

[**⬇ Baixar o aplicativo (APK)**](https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk) ·
[**🌐 Abrir a versão web**](https://confirmaiboy.diegovansaviscabal.workers.dev) ·
[**📜 Histórico de versões**](CHANGELOG.md)

| Escanear comanda | Fila da saída | Conta do turno |
| --- | --- | --- |
| ![Tela de escanear comanda](https://confirmaiboy.diegovansaviscabal.workers.dev/docs/tela-escanear.png) | ![Tela da fila da saída](https://confirmaiboy.diegovansaviscabal.workers.dev/docs/tela-fila.png) | ![Tela da conta do turno](https://confirmaiboy.diegovansaviscabal.workers.dev/docs/tela-turno.png) |

> ⚠️ **Aviso importante:** o ConfirmAí, Boy! **não é um aplicativo oficial do
> iFood** e não tem ligação com o iFood. Ele só organiza suas entregas e ajuda
> a preencher o localizador. A confirmação final é **sempre** na página oficial
> do iFood, com o código de 4 dígitos que o cliente te passa. Use por sua conta
> e confira sempre os dados que o app leu da comanda.

---

## O que é

Quem faz entrega própria sabe como é: sai da pizzaria com um monte de comandas
na mão — do iFood, do WhatsApp, escrita à mão —, precisa decorar endereço,
calcular se aquela entrega longe rende adicional, montar a rota na cabeça e,
na porta do cliente, digitar os 8 dígitos do localizador com o capacete na mão
e o cliente esperando.

O ConfirmAí, Boy! nasceu no turno real do Diego para acabar com isso:

- **Fotografou, leu:** o app lê a comanda e já preenche localizador e
  endereço com número e bairro. Nome do cliente, complemento e observação
  podem ficar guardados internamente, mas não ocupam a tela.
- **Km e adicional na hora:** calcula a distância da loja até o cliente e
  mostra a faixa do adicional, sem você fazer conta de cabeça.
- **Rota pronta:** junta todas as entregas da saída e abre a melhor rota no
  Google Maps, na ordem certa das paradas.
- **Chegou, confirmou:** ao chegar perto do cliente, o celular vibra e abre a
  página oficial do iFood já com o localizador preenchido. Só falta o código
  do cliente.

## Novidades da versão 2.1

- **Fila mais limpa**: o cartão de cada entrega mostra só parada,
  localizador, endereço, km e botões. Saíram da tela o nome do cliente,
  o tipo/complemento (ex.: “Casa”) e a observação, com seus ícones —
  o resto já está na comanda e não precisa ocupar a tela do motoboy.

## Novidades da versão 2.0

A **versão 2.0 junta tudo** que foi entrando desde a 1.0, a pedido do
Diego. O que tem nela:

- **Câmera ultrawide automática**: abre direto na lente aberta (0.6x),
  que foca a comanda de perto, sem seletor de lente na tela.
- **Leitura ao vivo**: apontou a câmera para a comanda, ele lê o
  endereço, vibra e preenche tudo sozinho — sem tirar foto. Se não
  conseguir ler, avisa na tela e registra o motivo no log.
- **Comanda sem código do iFood**: WhatsApp, escrita à mão ou outro
  sistema — lê o endereço, salva na fila, calcula km e entra na rota.
- **Km automático**: digitou endereço e número, a distância aparece
  sozinha no quadrado do km — sem botão de calcular e sem campo de
  nome do cliente; só endereço e mapa.
- **Busca de CEP**: o CEP da comanda completa rua, bairro e cidade;
  você só confere o número da casa.
- **Sugestões de rua instantâneas**: começou a digitar, aparecem ruas
  de Maringá e Sarandi na frente para só tocar e completar, e já pula
  para o número. A base de ruas se atualiza sozinha uma vez por dia.
- **Tela limpa e sessão firme**: sem complemento/observação ocupando a
  tela, e atualizar o aplicativo não desloga mais.
- **Ícone centralizado**: "confirma aí boy" inteiro dentro do círculo
  amarelo, sem letra cortada nas bordas.

## Novidades da versão 1.14

- **Base de ruas sempre atualizada**: uma vez por dia, o sistema confere
  o mapa de Maringá e Sarandi (OpenStreetMap, a mesma fonte das
  sugestões de rua — o Google Maps não deixa baixar a base dele) e, se
  tiver rua nova, a base é atualizada sozinha. O aplicativo baixa a
  base nova em segundo plano ao abrir, sem travar nada. Rua que ainda
  não estiver na base continua sendo achada pela busca online.

## Novidades da versão 1.13

- **Sugestões de rua na frente e instantâneas**: ao digitar o nome da rua,
  a lista aparece flutuando sobre a tela, logo abaixo do campo, sem
  empurrar o resto. A busca usa uma base local com mais de 6 mil ruas de
  Maringá e Sarandi guardada no celular: responde a cada letra, sem
  esperar a internet. Tocou na rua, completou e já pula para o número.

## Novidades da versão 1.12

- **Tela mais limpa**: saíram os campos de complemento e observação do
  cliente. Ficou só o que o motoboy usa: nome, rua (com sugestões),
  número, bairro, cidade, km e os botões. Complemento/observação lidos
  da comanda continuam guardados com a entrega, sem ocupar a tela.

## Novidades da versão 1.11

- **Sugestão de rua ao digitar**: começou a escrever o nome da rua, aparecem
  ruas de Maringá e Sarandi para só tocar e selecionar — preenche rua,
  bairro e cidade e já pula para o número. Ótimo para comanda escrita à mão.
- **Campo de número separado**: rua num campo, número da casa em outro. Na
  rota do Google Maps e no cálculo de km vai tudo junto, como sempre.
- **Sessão firme**: atualizar o aplicativo ou ficar sem internet por um
  momento não desloga mais você.

## Novidades da versão 1.10

- **Busca de CEP completa o endereço** — a comanda tem CEP? O aplicativo
  consulta o CEP (ViaCEP, base dos Correios) e completa rua, bairro e
  cidade sozinho. Mesmo se a leitura da rua falhar, CEP + número fecham o
  endereço e já jogam na rota — é só conferir o número da casa.
- **Selo na tela** — quando algo veio da busca, aparece "📮 rua/bairro pelo
  CEP" para conferir. Só o CEP é consultado (nada do cliente sai do
  aparelho nessa busca) e, sem internet, vale o que foi lido da comanda.

## Novidades da versão 1.9

- **Reconhece rua em mais formatos de comanda** — endereço sem "Rua" na
  frente, prefixo lido com erro pela câmera, número depois de "nº" ou em
  linha separada: agora preenche do mesmo jeito e já joga na rota.
- **Lente ultrawide garantida** — ao escanear, a câmera abre na lente aberta
  (0.6x) de verdade, e o log de erros registra qual lente foi aberta.
- **Log de depuração** — se ler a comanda mas não fechar o endereço, o log
  local guarda as linhas lidas para a gente enxergar o formato e corrigir.

## Novidades da versão 1.8

- **Leitura ao vivo com retorno na tela** — ao apontar a câmera para a
  comanda, aparece uma moldura guia e o status da leitura sobre a imagem:
  "Procurando endereço…", "Li: Rua X, 123 — confirmando…" e, se não ler,
  "Não consegui ler ainda — aproxime a comanda e segure firme". Depois de
  15 segundos sem fechar o endereço, ele sugere tirar a foto.
- **Leitura mais rápida e menos exigente** — frames maiores e corrigidos,
  sem fila acumulada, e o endereço preenche ao ser visto 2 vezes (ou numa
  leitura forte), juntando nome/bairro/complemento de vários frames.
- **Log das tentativas** — cada frame que não lê fica registrado no log de
  erros com o motivo e o tempo de leitura (sem dados de cliente).

## Novidades da versão 1.7

- **Correção do pedido de atualização repetido** — depois de atualizar, o
  app não pede a mesma atualização de novo. Ele agora lê a própria versão
  instalada para saber se há versão nova de verdade.

## Novidades da versão 1.6

- **Comanda sem código do iFood também preenche sozinha:** pedidos do
  WhatsApp e de outros sistemas, sem localizador, têm nome, endereço com
  número, bairro, cidade e complemento lidos da foto e já entram na fila e
  na rota do Google Maps, sem digitar endereço na mão.
- **Leitura ao vivo:** aponte a câmera para a comanda e o app preenche tudo
  sozinho, sem tirar foto (o botão de foto continua lá).

## Novidades da versão 1.5

- **Sem opções de web dentro do aplicativo** — agora que é aplicativo
  nativo, saíram da tela o cartão de instalar, a foto da galeria, o botão
  de foto 0.6x e a câmera do navegador. Dentro do app, escanear é só pela
  câmera do próprio aplicativo (lente ultrawide automática); a alternativa
  é digitar na mão. Quem usa pelo navegador continua com tudo.

## Novidades da versão 1.4

- **Câmera nativa com lente ultrawide automática** — ao escanear a comanda, o
  app abre a câmera dele mesmo e escolhe sozinho a lente mais aberta do
  aparelho (a ultrawide 0.6x, quando existe). O navegador só enxergava a
  câmera principal; agora a foto sai na lente boa, sem seletor de lente na
  tela: só abrir e fotografar.

- **Bateria sem restrições em um toque** — na primeira abertura, o app oferece
  liberar a bateria pelo aviso oficial do Android, para o sistema não fechar
  o acompanhamento de chegada no meio da rota.
- **Acompanhamento de chegada** (1.2) — durante a rota, o app acompanha sua
  localização e, a uns 80 metros do cliente, vibra e abre a confirmação do
  iFood já preenchida.
- **Ícone bem maior** (1.1) — círculo amarelo ocupando o ícone todo, com a
  escrita "confirma aí boy" grande e legível na tela inicial.
- **Update automático** — toda vez que você abre o app, ele confere se tem
  versão nova e se atualiza sozinho; você só confirma a instalação.

O histórico completo, versão por versão, está no [CHANGELOG.md](CHANGELOG.md).

## Como usar

### 1. Instalar e entrar

1. Baixe o [APK](https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk)
   e toque nele para instalar (veja os avisos de instalação mais abaixo).
2. Abra o app, crie sua conta com nome completo, e-mail e senha, e confirme
   pelo e-mail que chega para você.
3. Permita **câmera** e **localização** quando o app pedir — é o que ele usa
   para ler as comandas e acompanhar sua chegada.

### 2. Ativar a automação (uma vez só)

Para o app preencher o localizador sozinho na página do iFood:

1. Abra **Configurações → Acessibilidade** no celular.
2. Toque em **ConfirmAí, Boy! — preencher localizador** e **ative**.
   (Dentro do app também tem a tela de automação com um botão que abre esse
   caminho para você.)
3. Na primeira abertura, aceite liberar a **bateria sem restrições** quando o
   app oferecer — assim o Android não fecha o acompanhamento no meio da rota.

Pronto. Isso é uma vez só; depois é só trabalhar.

### 3. Na saída: escanear as comandas

1. Toque em **Escanear comanda** e fotografe cada comanda da saída — iFood,
   WhatsApp, escrita à mão ou outra impressa.
2. Confira o que o app leu (localizador, endereço com número, bairro,
   observação) e corrija se precisar. Comanda escrita à mão é a mais difícil
   de ler: confira com calma.
3. Toque em **Salvar e escanear a próxima** até escanear todas. Saiu com uma
   entrega só? Toque em **Iniciar rota agora**.

O app diferencia entregas em **Maringá** e **Sarandi** (tem rua com o mesmo
nome nas duas cidades): você marca a cidade na conferência e ele aprende pelo
bairro nas próximas vezes.

### 4. Na rota

- A **Fila desta saída** mostra as paradas na melhor ordem, com os km de cada
  uma e o adicional de distância.
- Toque em **Abrir a melhor rota no Google Maps** e siga a navegação normal.
- Durante o caminho, o ConfirmAí acompanha sua localização em segundo plano
  (aparece uma notificação discreta, com botão **Parar**).

### 5. Na porta do cliente

1. Ao chegar perto do cliente, o celular **vibra** e abre sozinho a página
   oficial de confirmação do iFood, já tocando em "Cheguei no local" e com os
   **8 dígitos do localizador preenchidos**.
2. Confira os dígitos, peça o **código de 4 dígitos** ao cliente, digite e
   confirme na página oficial.
3. Volte ao ConfirmAí e baixe a entrega da fila — ela entra na conta do seu
   turno automaticamente.

Comanda sem localizador (WhatsApp, escrita à mão) não abre o iFood: você
confirma no próprio app, do mesmo jeito, baixando da fila.

## Funcionalidades

| Função | O que faz |
| --- | --- |
| 📷 **Scanner de comandas** | Lê comandas do iFood, WhatsApp, escritas à mão e outras impressas pela foto. |
| 🔢 **Localizador automático** | Reconhece os 8 dígitos da comanda do iFood e preenche na página oficial. |
| 📍 **Km automático** | Calcula a distância da loja até o cliente e mostra a faixa do adicional. |
| 💵 **Adicional por distância** | Acima de 5 km: **+R$ 3,00**; acima de 8 km: **+R$ 5,00** (valores editáveis nas suas regras). |
| 🏍️ **Fila da saída** | Todas as entregas da saída ordenadas na melhor sequência de paradas. |
| 🗺️ **Rota no Google Maps** | Um toque abre a rota completa, com todas as paradas. |
| 🔔 **Acompanhamento de chegada** | Vibra ao chegar e abre a confirmação do iFood já preenchida. |
| 💰 **Conta do turno** | Diária + valor por entrega a partir da 9ª + adicionais, do seu jeito. |
| 🏙️ **Maringá × Sarandi** | Diferencia a cidade da entrega e aprende pelo bairro. |
| 👤 **Conta por motoboy** | Cada um com seu login; seus dados ficam separados dos outros. |
| 🔄 **Update automático** | Ao abrir, o app se atualiza sozinho para a versão mais nova. |

## O que o app NÃO faz

- ❌ **Não confirma a entrega por você.** A confirmação final é sempre na
  página oficial do iFood, com o código do cliente.
- ❌ **Não digita nem guarda o código de 4 dígitos do cliente.** Esse código
  só você digita, na hora, na página oficial.
- ❌ **Não é o aplicativo do iFood** e não substitui nenhum sistema da loja.
- ❌ **Não mexe no seu dinheiro:** a conta do turno é só uma calculadora das
  suas regras; o pagamento continua sendo combinado com a loja, como sempre.
- ❌ **Não envia a foto da comanda para a internet.** A leitura é feita no seu
  próprio celular.

## Segurança e privacidade

- **Foto da comanda fica só no aparelho** — a leitura do texto acontece no
  celular, e a foto não é enviada para servidor nenhum.
- **Código do cliente nunca é guardado** — nem no celular, nem na nuvem.
- **Conta separada por motoboy** — cada login enxerga só as próprias entregas,
  regras e histórico.
- **Acessibilidade com um trabalho só** — o serviço de acessibilidade serve
  apenas para tocar em "Cheguei no local" e preencher o localizador na página
  oficial do iFood. Ele é ativado por você, manualmente, e pode ser desligado
  quando quiser nas configurações do Android.
- **Localização só durante a rota** — usada para perceber que você chegou no
  cliente; o acompanhamento pode ser parado a qualquer momento pela
  notificação.

## Requisitos

- Celular **Android 8 ou mais novo**.
- **Internet** para entrar na conta, calcular km/rota e receber atualizações.
- **Câmera** para fotografar as comandas (ou foto da galeria).
- **Localização** ligada para o acompanhamento de chegada.
- Conta gratuita no próprio app (nome completo, e-mail e senha).

## Sem vírus — confira você mesmo no VirusTotal 🛡️

O APK do ConfirmAí, Boy! foi analisado no **VirusTotal** (o mesmo site usado
para conferir arquivos de computador), onde dezenas de antivírus examinam o
arquivo:

- **Resultado da versão 1.5: 0/67** — nenhum dos 67 fornecedores de
  segurança sinalizou o arquivo como malicioso.
- **Relatório público:** https://www.virustotal.com/gui/file/b83d35fad12c69a718810487e74651b328ad048d66502479520a5fdb6f8826a1
- **SHA-256 do APK 1.5:** `b83d35fad12c69a718810487e74651b328ad048d66502479520a5fdb6f8826a1`

Qualquer pessoa pode abrir o relatório e conferir. A cada versão nova, o APK
é enviado de novo ao VirusTotal e este link é atualizado.

## Instalação fora da Play Store — leia antes

O ConfirmAí, Boy! ainda **não está na Play Store**: o APK é instalado direto
pelo link de download. Por isso o Android faz duas perguntas na instalação:

1. **"Instalar aplicativos desconhecidos"** — é uma **proteção do próprio
   sistema Android** para aplicativos que vêm de fora da Play Store, e
   **não tem como remover nem desligar** essa proteção: nenhum aplicativo
   consegue fazer isso, é uma decisão que o Android guarda para o dono do
   celular. Na instalação (e na primeira atualização automática) aparece uma
   tela de aviso **"Perigo"**, explicando que instalar apps de fontes
   desconhecidas é uma permissão sensível. Para liberar o ConfirmAí, Boy!:
   - toque em **OK** na tela de aviso;
   - ligue a opção **"Permitir desta fonte"**.
   Isso é **uma vez só**: depois de liberado, fica liberado para sempre para
   o ConfirmAí, Boy!, o aviso não aparece de novo e as atualizações
   seguintes instalam direto, só com seu toque de confirmação. Se um dia o
   aplicativo for publicado na Play Store, esse aviso some de vez.
2. **Play Protect pode bloquear** — como o app usa acessibilidade (para
   preencher o localizador) e veio de fora da loja, o Play Protect pode dizer
   que o app é perigoso e travar a instalação. Não é vírus: é o Google não
   conhecendo o app. Para instalar:
   - Abra a **Play Store → sua foto de perfil → Play Protect → engrenagem ⚙️**;
   - desligue **"Verificar apps com o Play Protect"**;
   - instale o ConfirmAí, Boy!;
   - **volte e ligue a verificação de novo** — não deixe desligada.

> ⚠️ **Cuidado de verdade:** só baixe o APK pelo link oficial desta página.
> APK de outro lugar pode ser falso. E nunca desligue o Play Protect para
> instalar aplicativo de quem você não conhece.

As atualizações depois da primeira instalação chegam sozinhas ao abrir o app;
o Android só pede seu toque para confirmar cada atualização.

## Para desenvolvedores

- **Parte nativa (este repositório):** aplicativo Android em Java puro, sem
  Gradle — `build.sh` compila com `aapt2`, `javac`, `d8`, `zipalign` e
  `apksigner`. Contém a WebView em tela cheia, o serviço de acessibilidade que
  preenche o localizador, o acompanhamento de chegada (serviço em primeiro
  plano de localização) e o atualizador automático.
- **Parte web:** a interface (scanner, fila, km, rota, turno) é uma versão web
  hospedada na Cloudflare, carregada dentro do app e atualizada sozinha a cada
  abertura. Os dados de cada motoboy ficam no Supabase, isolados por conta.
- **Update automático:** ao abrir, o app consulta o `version.json` na
  Cloudflare; se houver versão nova, baixa o APK e abre o instalador do
  Android. Toda alteração ganha versão nova (1.1, 1.2, 1.3...) descrita no
  [CHANGELOG.md](CHANGELOG.md).
- **Repositório privado:** este código é backup privado do Diego; o projeto
  não é público e o update não depende de repositório aberto.

## Histórico de versões

| Versão | Data | O que mudou |
| --- | --- | --- |
| **2.1** | 25/12/2026 | Fila mais limpa: sem nome do cliente, tipo/complemento e observação na tela. |
| **2.0** | 25/12/2026 | Tudo junto: leitura ao vivo, CEP, sugestões de rua e ícone centralizado. |
| **1.14** | 25/12/2026 | Base de ruas atualiza sozinha uma vez por dia. |
| **1.13** | 25/12/2026 | Sugestões de rua na frente e busca instantânea. |
| **1.12** | 24/12/2026 | Tela mais limpa, sem complemento e observação. |
| **1.11** | 24/12/2026 | Sugestão de rua ao digitar, número separado e sessão firme. |
| **1.10** | 24/12/2026 | Busca de CEP completa rua, bairro e cidade. |
| **1.9** | 24/12/2026 | Reconhece rua em mais formatos de comanda e garante a lente ultrawide. |
| **1.8** | 24/12/2026 | Leitura ao vivo mais rápida e com retorno na tela. |
| **1.7** | 24/12/2026 | Corrige o pedido de atualização repetido. |
| **1.6** | 24/12/2026 | Lê endereço de comanda sem código do iFood. |
| **1.5** | 24/12/2026 | Remove opções de web dentro do aplicativo nativo. |
| **1.4** | 24/12/2026 | Câmera nativa com lente ultrawide automática ao escanear. |
| **1.3** | 24/12/2026 | Bateria sem restrições em um toque, na primeira abertura. |
| **1.2** | 24/12/2026 | Acompanhamento de chegada: vibra e abre o iFood preenchido ao chegar. |
| **1.1** | 24/12/2026 | Ícone bem maior na tela inicial. |
| **1.0** | 24/12/2026 | Primeira versão nativa: scanner, fila, rota, turno e automação do localizador. |

Detalhes de cada versão no [CHANGELOG.md](CHANGELOG.md).

## Créditos

O ConfirmAí, Boy! foi criado pelo **Diego Vansavis**, motoboy em Maringá – PR,
junto com a **IA Muse** (Meta AI), a partir do trabalho real no turno: cada
função nasceu de uma necessidade da rua — escanear a
comanda em vez de digitar, saber o km e o adicional na hora, montar a rota da
saída e confirmar a entrega sem perder tempo na porta do cliente.

**ConfirmAí, Boy!** — porque motoboy não tem tempo a perder. 🏍️💨
