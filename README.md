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
[**🌐 Abrir a versão web**](https://confirmaiboy.diegovansaviscabal.workers.dev)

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
- **Chegou, confirmou:** ao chegar perto do cliente, o celular vibra, toca e
  avisa "Chegou! Toque para confirmar". Tocar na notificação abre a página
  oficial do iFood já com o localizador preenchido — você só digita o código
  de 4 dígitos do cliente e confirma. Depois o app percebe a conclusão,
  baixa a entrega da fila sozinho, fecha o confirmador e já acompanha a
  próxima entrega.

## Versão atual: 1.12

- **Cliente não sabe o código**: primeiro o botão dourado **Enviar
  para o restaurante verificar com o cliente** (na simulação, na fila
  e na tela de chegada) abre o **WhatsApp do restaurante** com a
  mensagem pronta pedindo para a loja verificar/conseguir o código
  com quem fez o pedido — e a tela **fica aguardando**, sem baixar a
  entrega. Quando a loja conseguir, você digita os 4 dígitos e
  confirma normal. Se mesmo assim não conseguir, o botão grande
  **vermelho, texto branco**, **Cliente não sabe o código** (de
  baixo) fecha tudo: baixa como **sem código do cliente** (não
  confirmada no iFood), avisa o restaurante e segue para a próxima —
  nada para digitar na chuva. O número da loja é opcional em
  **Turno → Minhas regras**; sem número, abre para escolher o
  contato.

- **Localizador de qualquer frame**: a leitura captura o código 4+4 com
  espaço ("Localizador: 7562 8691") e o ID junto ("ID: 75628691"),
  tolerando erro de OCR, sem confundir com 0800, CEP ou telefone. Se o
  endereço fechar antes do código, o app procura mais uns 2s antes de
  fechar a leitura.

- **CEP da comanda na tela**: a tela de conferir mostra o **CEP** que o
  app pegou da comanda, para conferir se é o mesmo. O campo é editável:
  corrigindo o CEP, rua, bairro e cidade são buscados de novo, sem
  apagar o número da casa nem o localizador. CEP vazio não trava nada —
  comanda manual ou do WhatsApp pode não ter CEP.

- **Apagar entrega confirmada**: na aba **Turno**, cada entrega de
  **Confirmadas hoje** tem o botão **Apagar esta entrega** (com
  confirmação) — sai do sistema e o total do turno recalcula na hora.
  Bom para apagar teste ou confirmação errada. Ao virar o dia, a
  lista limpa sozinha: cada dia mostra só as confirmadas daquele dia.

- **Tutorial guiado na primeira entrada**: ao entrar pela primeira vez,
  o app mostra o caminho inteiro passo a passo — automação, escanear,
  fila, rota, confirmação na chegada e turno — com frase curta e botão
  grande, igual ao AgendaFio. Fechou ou concluiu, não aparece de novo
  (dá para rever em **Mais → Tutorial do app**).

- **Botões em ordem, explicando o que fazem**: na tela de escanear, os
  botões viraram **1 Salvar e escanear a próxima**, **2 Salvar e ver a
  fila** e **3 Iniciar rota agora**, cada um com uma frase curta do que
  acontece ao tocar — cores executivas, sem verde e amarelo berrantes.

- **Novo visual executivo**: grafite profundo com amarelo-ouro só na
  ação, cabeçalho escuro com fio dourado, cartões limpos e números
  (km e turno) em destaque — cara de app sério, sem perder a agilidade.

- **Arrastar para trocar de aba**: arraste para a esquerda ou para a
  direita para alternar entre **Escanear, Fila, Turno e Mais**, sem
  precisar tocar nos ícones da barra inferior — eles continuam
  funcionando do mesmo jeito. O gesto não atrapalha a rolagem da tela,
  os campos, a câmera nem as sugestões de rua.

- **Voz mais natural e animada**: a chamada "Confirma aí, boy!" ganhou
  voz nova, menos robótica, em entonação de chamada — som próprio do
  app, sem copiar áudio do iFood.

- **Looping corta ao tocar em confirmar**: tocar em "Confirmar agora"
  na notificação ou na tela de chegada corta o áudio na hora — ele não
  continua tocando enquanto você digita os 4 dígitos.

- **Som de chamada próprio**: na chegada, uma voz fala "Confirma aí,
  boy! Confirma aí, boy!" em looping — estilo chamada, som próprio do
  app — até você tocar em confirmar.

- **Chegou tocando em looping, igual ao AgendaFio**: ao chegar no
  cliente, a notificação toca sem parar (voz "Confirma aí, boy!"),
  com vibração e tela de chegada por cima da tela bloqueada, até você
  tocar em "Confirmar agora" — aí o som corta na hora.
  Na simulação funciona do mesmo jeito, com as telas falsas.

- **Simulação corrigida**: o aviso de confirmação concluída (da
  simulação e da entrega real) não falha mais nem repete erro no log;
  a entrega de teste baixa sozinha ao fim da simulação, e a automação
  ignora as telas da simulação para nunca mexer na fila real.

- **Simulação da confirmação**: na aba Mais, o botão "Testar confirmação
  (simulação)" gera uma entrega de teste, dispara a notificação de
  chegada e abre telas falsas do confirmador (com faixa SIMULAÇÃO) para
  ver o ciclo inteiro — localizador preenchido sozinho, só digitar os
  4 dígitos de teste — sem abrir o iFood de verdade nem mexer na fila.
- **Fluxo todo automático até baixar da fila**: ao chegar, notificação
  com vibração e toque; tocar abre o iFood e preenche o localizador. O
  boy só digita o código de 4 dígitos e confirma — o app percebe a
  confirmação concluída (sem nunca ler o código do cliente), baixa a
  entrega da fila sozinho, fecha o confirmador, volta ao ConfirmAí e já
  acompanha a próxima entrega com localizador. Comanda sem localizador
  passa direto, confirmando no próprio app.
- **Ativação da automação bem mais fácil**: um passo por vez, botão
  gigante e progresso claro ("Passo 1 de 2" / "Só falta ligar a
  chave"). O app detecta se as "configurações restritas" já foram
  liberadas e pula o passo 1; ao voltar de cada tela, avança sozinho.
  O botão abre direto a tela certa, sem tela intermediária, e o aviso
  da fila abre direto o próximo passo. Quem pular continua usando o
  app colando o localizador na mão. É uma vez só: depois o app
  preenche o localizador sozinho na porta do cliente.
- **Sem botão de calcular km na fila**: o km calcula tudo
  automaticamente ao escanear, ao abrir a fila e ao corrigir o endereço;
  se o mapa falhar, o app tenta de novo sozinho.
- **Fila mais limpa**: o cartão de cada entrega mostra só parada,
  localizador, endereço, km e botões. Saíram da tela o nome do cliente,
  o tipo/complemento (ex.: “Casa”) e a observação, com seus ícones —
  o resto já está na comanda e não precisa ocupar a tela do motoboy.
- **Leitura ao vivo e foto**: aponte a câmera para a comanda e o app lê o
  endereço sozinho; o botão de foto continua como alternativa. Funciona com
  comandas do iFood, WhatsApp, escritas à mão e de outros sistemas.
- **Seletor de lente 0.6 | 1x | 2**: igual ao app de câmera do celular, com
  a escolha lembrada no aparelho. O padrão é a câmera principal 1x; quem
  precisa da lente aberta usa a 0.6x.
- **IA de reforço para comanda difícil**: a leitura local vem primeiro; se
  ela não fechar rua e número, a IA ajuda a ler a comanda e preencher o
  endereço para conferência.
- **Endereço rápido**: busca de CEP, sugestões instantâneas de ruas de
  Maringá e Sarandi e campo de número separado.
- **Km automático**: endereço e número preenchidos calculam a distância e
  o adicional sozinhos, sem botão de calcular.
- **Conta nova vazia**: cada motoboy cria a conta e preenche as próprias
  regras do turno, sem herdar dados de outra pessoa.
- **Interface moderna e ícone legível**: visual amarelo e preto, botões
  grandes para usar com pressa e escrita “confirma aí boy” bem visível.

## Como usar

### 1. Instalar e entrar

1. Baixe o [APK](https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk)
   e toque nele para instalar (veja os avisos de instalação mais abaixo).
2. Abra o app, crie sua conta com nome completo, e-mail e senha, e confirme
   pelo e-mail que chega para você.
3. Permita **câmera** e **localização** quando o app pedir — é o que ele usa
   para ler as comandas e acompanhar sua chegada.

### 2. Ativar a automação (uma vez só)

Na primeira abertura o app mostra **um passo por vez**, com botão
gigante. É só seguir:

1. Se aparecer **"Passo 1 de 2"**: toque em **Abrir e liberar** e, na
   tela que abrir, toque nos **⋮ → Permitir configurações restritas**.
   Volte ao app — ele avança sozinho. (Se a trava já estiver liberada,
   o app percebe e pula este passo.)
2. Toque em **Ligar agora** e **ligue a chave do ConfirmAí**. Se cair
   na lista geral (comum no POCO/Xiaomi), role até **Apps baixados →
   ConfirmAí, Boy! — preencher localizador**. ⚠️ **Não ative o "Menu
   de acessibilidade"** — ele é do Android, não é o ConfirmAí.
3. Na primeira abertura, aceite liberar a **bateria sem restrições**
   quando o app oferecer — assim o Android não fecha o acompanhamento
   no meio da rota.

Pronto. Isso é uma vez só; depois é só trabalhar. Quem não quiser
ativar continua usando o app normalmente, colando o localizador na mão.

### 3. Na saída: escanear as comandas

1. Toque em **Escanear comanda** e fotografe cada comanda da saída — iFood,
   WhatsApp, escrita à mão ou outra impressa.
2. Confira o que o app leu (localizador, endereço com número e bairro)
   e corrija se precisar. Comanda escrita à mão é a mais difícil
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
4. **Cliente não sabe o código?** Peça para conferir no app de quem pediu.
   Se não der, toque no botão dourado **Enviar para o restaurante
   verificar com o cliente**: o WhatsApp da loja abre com a mensagem
   pronta e a tela fica aguardando, sem baixar a entrega. Quando a loja
   conseguir o código, digite os 4 dígitos e confirme normal. Se mesmo
   assim não conseguir, o botão vermelho **Cliente não sabe o código**
   fecha tudo: a entrega baixa sem confirmar no iFood, avisa o
   restaurante e você segue para a próxima.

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
- ❌ **Não guarda a foto da comanda em servidor.** A leitura normal é local;
  só no reforço de IA a foto reduzida sai do aparelho para leitura e não fica
  guardada.

## Segurança e privacidade

- **Foto da comanda não fica guardada em servidor** — a leitura normal
  acontece no celular. Só se a leitura local não fechar o endereço é que a
  foto reduzida vai para a IA de reforço, sem ficar guardada.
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
- **Câmera** para escanear as comandas.
- **Localização** ligada para o acompanhamento de chegada.
- Conta gratuita no próprio app (nome completo, e-mail e senha).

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
  Android. A versão atual é a **2.6**.
- **Repositório público:** o código nativo fica aberto para consulta; o
  update do aplicativo continua vindo da Cloudflare.

## Créditos

O ConfirmAí, Boy! foi criado pelo **Diego Vansavis**, motoboy em Maringá – PR,
junto com a **IA Muse** (Meta AI), a partir do trabalho real no turno: cada
função nasceu de uma necessidade da rua — escanear a
comanda em vez de digitar, saber o km e o adicional na hora, montar a rota da
saída e confirmar a entrega sem perder tempo na porta do cliente.

**ConfirmAí, Boy!** — porque motoboy não tem tempo a perder. 🏍️💨
