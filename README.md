![ConfirmAí, Boy!](https://confirmaiboy.diegovansaviscabal.workers.dev/docs/banner.png)

# ConfirmAí, Boy! 🏍️

**Escaneia a comanda, monta a rota e confirma a entrega sem digitar o localizador na mão.**

Aplicativo Android feito para motoboy de verdade: você aponta a câmera para as
comandas da saída, o app lê tudo, calcula os km, monta a melhor rota no Google
Maps e, ao chegar no cliente, já abre a confirmação do iFood com o localizador
preenchido. Você só pede o código de 4 dígitos e confirma. Se o cliente não
souber o código ou não atender, um toque avisa o restaurante pelo WhatsApp e a
rota não trava.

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
e o cliente esperando. E ainda tem o cliente que não sabe o código, o que não
atende, a chuva e a capinha do celular.

O ConfirmAí, Boy! nasceu no turno real do Diego para acabar com isso. O
princípio do app é um só: **agilidade nas entregas, não perder muito tempo** —
poucos toques, pouca leitura, botões grandes e o app guiando sozinho. Funciona
em qualquer lugar com entrega própria: pizzaria, frango frito, marmitaria,
lanchonete, esfirraria — de dia e de noite.

## Versão atual: 1.36 (versionCode 84)

A versão atual reúne tudo o que o app faz hoje:

- **Tutorial de primeira abertura** com 6 itens (notificações, câmera,
  localização, liberar o aplicativo, preencher localizador e bateria sem
  restrição), cada botão **LIGAR** levando direto ao lugar certo, guia das
  configurações restritas com confirmação **Já liberei**, instruções por
  marca/versão do Android (Xiaomi/HyperOS, Samsung, Motorola e genérico),
  compatibilidade com Android 8+ e retorno sozinho ao tutorial com ✅
  verdinho ao ligar a acessibilidade. Ícone com pin dourado e check sobre fundo
  escuro em todos os tamanhos.
- **Escaneia qualquer comanda** — iFood, WhatsApp, escrita à mão e outras
  impressas — por **leitura ao vivo** (só apontar a câmera) ou por foto, com
  seletor de lente **0.6 | 1x | 2** e **IA de reforço** para comanda difícil.
- **CEP da comanda na tela** e **rua corrigida pelo CEP**: tendo CEP válido,
  rua, bairro e cidade vêm certinhos, sem apagar número da casa nem
  localizador.
- **Localizador dos dois lugares** da comanda do iFood, capturado de qualquer
  frame da leitura, tolerando erro de leitura.
- **Km e adicional automáticos**, **fila mista** (iFood, WhatsApp e manual na
  mesma saída) e **melhor rota no Google Maps**.
- **Chamada de chegada** com som em looping e vibração, **com ou sem
  localizador**, por cima da tela bloqueada; tocar em confirmar corta o som
  na hora.
- **Confirmação no iFood** com o localizador já preenchido: o boy só digita os
  4 dígitos do cliente; depois o app baixa a entrega da fila sozinho e já
  acompanha a próxima.
- **Cliente não sabe o código**: botão para o restaurante verificar com o
  cliente (tela aguardando), botão vermelho para fechar tudo e botão para
  seguir para a próxima entrega — sempre com mensagem pronta no WhatsApp da
  loja.
- **Cliente não atende**: um toque manda ao restaurante nome, endereço e o
  relato das tentativas (ligou, buzinou, campainha, interfone).
- **Conta do turno** com as regras de cada boy, **conta nova vazia**,
  **tutorial guiado** na primeira entrada, **simulações** com e sem
  localizador e **visual executivo** grafite com amarelo-ouro.

## Funcionalidades em detalhe

### 📷 Escanear comandas

- **Leitura ao vivo:** aponte a câmera para a comanda e o app preenche tudo
  sozinho, sem tirar foto. O botão de foto continua como alternativa.
- Lê comandas do **iFood, WhatsApp, escritas à mão** e de outros sistemas.
  Código do iFood **não é obrigatório**: comanda sem localizador entra na
  fila, calcula km e monta rota do mesmo jeito.
- **Seletor de lente 0.6 | 1x | 2**, igual ao app de câmera do celular, com a
  escolha lembrada no aparelho. O padrão é a câmera principal 1x; quem
  precisa da lente aberta usa a 0.6x.
- **IA de reforço para comanda difícil:** a leitura local vem primeiro, grátis
  e no aparelho. Só se ela não fechar rua e número é que a IA ajuda a ler a
  comanda — com aviso na tela e botão para cancelar e digitar na mão. A foto
  reduzida sai do aparelho só para essa leitura e não fica guardada.
- O **nome do cliente** é capturado e guardado internamente (ele entra na
  mensagem de "cliente não atende"), mas **não ocupa a tela**: na tela vai só
  endereço com número, km e mapa — o resto já está na comanda.
- Digitação manual continua disponível, com **sugestões de rua instantâneas**
  de uma base local com milhares de ruas de **Maringá e Sarandi** (que se
  atualiza sozinha uma vez por dia) e **campo separado para o número da
  casa**.

### 📮 CEP e endereço certinho

- A tela de conferir mostra o **campo "CEP da comanda"**, com o CEP que o app
  pegou, para o boy conferir se é o mesmo da comanda.
- O campo é **editável e não obrigatório**: comanda manual ou do WhatsApp pode
  não ter CEP, e CEP vazio não trava salvar, fila, km nem rota.
- **CEP válido manda no endereço:** escaneado, lido pela IA ou digitado, o app
  busca no ViaCEP e preenche/corrige **rua, bairro e cidade** automaticamente,
  com selo avisando que a rua veio pelo CEP — **sem apagar o número da casa
  nem o localizador**, e o km recalcula sozinho.
- Campo **"Cidade da entrega"** (Maringá/Sarandi), porque tem rua com o mesmo
  nome nas duas cidades; o app aprende pelo bairro nas próximas vezes.

### 🔢 Localizador dos dois lugares

- Na comanda do iFood o localizador aparece em dois lugares — **"Localizador:
  1234 5678"** (com espaço no meio) e **"ID: 12345678"** (junto, ao lado do
  0800) — e o app pega de **qualquer um dos dois**.
- O código é capturado de **qualquer frame** da leitura ao vivo ou da foto:
  frame parcial guarda o que leu, e comanda do iFood sem o código segura uns
  2 segundos procurando antes de fechar a leitura.
- Tolera erro comum de leitura perto do rótulo (letra lida no lugar de
  número) e **não confunde** com 0800, CEP, telefone, data/hora, valores nem
  com o código de 4 dígitos do cliente.
- Localizador **digitado na mão** (comanda apagada, câmera não leu) entra na
  fila igual ao lido pela câmera, com botão de confirmar e chamada de
  chegada.
- Nova comanda sem código **limpa o campo**, para nunca carregar o localizador
  da entrega anterior.

### 📍 Km, adicional, fila e rota

- **Km automático e rápido:** rua e número preenchidos calculam sozinhos, sem
  botão de calcular. Mostra a distância **da loja** (que vale para o
  adicional e fica salva) e **de onde você está**.
- **Faixas de adicional** configuráveis nas suas regras (ex.: até 5 km sem
  adicional; acima de 5 km, +R$ 3,00; acima de 8 km, +R$ 5,00).
- **Fila da saída** com todas as comandas escaneadas, paradas na **melhor
  ordem**, km por trecho e total, e botão grande para abrir a **melhor rota
  no Google Maps** com todas as paradas.
- **Fila mista de verdade:** iFood, WhatsApp e manual misturados na mesma
  saída. O acompanhamento passa direto pelas entregas sem localizador e chama
  em cada entrega com localizador, na ordem da rota — confirmou uma, já mira
  na próxima.
- Botões da tela de escanear **em ordem, explicando o que fazem**: **1 Salvar
  e escanear a próxima**, **2 Salvar e ver a fila** e **3 Iniciar rota
  agora**, cada um com uma frase curta.
- Endereço incompleto fica destacado para correção **sem travar** as outras
  entregas; se o mapa não achar o endereço, o km antigo sai da tela e o app
  avisa para conferir rua, número e cidade.

### 🔔 Chegada e confirmação

- Ao iniciar a rota, o app acompanha sua localização. Perto do destino, dispara
  a **chamada de chegada**: notificação fixa com **voz própria "Confirma aí,
  boy!" em looping**, vibração e **tela de chegada por cima da tela
  bloqueada**, com o endereço completo visível.
- **Tocar em confirmar corta o som e a vibração na hora** — nada fica tocando
  enquanto você digita os 4 dígitos. Tocar na notificação também corta o som
  e deixa a janela na tela.
- **Entrega com localizador (iFood):** tocar em **Confirmar agora** abre a
  página oficial do iFood, toca em "Cheguei no local" e **preenche os 8
  dígitos sozinho**, sem tela intermediária. O boy só digita o **código de 4
  dígitos do cliente** e confirma — dá para fazer com o celular no suporte da
  moto, sem tirar da capinha na chuva.
- Depois que o boy confirma, o app **percebe a conclusão** (sem nunca ler,
  guardar ou preencher o código de 4 dígitos), **baixa a entrega da fila
  sozinho**, fecha o confirmador, volta ao ConfirmAí e já acompanha a
  próxima entrega.
- **Entrega sem localizador (WhatsApp/manual)** também dispara a chamada de
  chegada, com janela própria: **"✅ Entreguei — confirmar"** fecha, baixa e
  vai para a próxima; **"📞 Não consegui falar com o cliente"** manda a
  mensagem pronta ao restaurante.
- A automação do localizador é ativada **uma vez só**, com um passo por vez,
  botão gigante e progresso claro ("Passo 1 de 2" / "Só falta ligar a
  chave"). Quem não quiser ativar continua usando o app colando o localizador
  na mão.

### ⚠️ Problemas na porta do cliente

Cliente sem código e cliente que não atende não travam mais a rota. Tudo em
**botão grande, um toque só** — nada para digitar na chuva:

- **📲 Enviar para o restaurante verificar com o cliente** (botão dourado, na
  fila, na tela de chegada e na simulação): abre o **WhatsApp do restaurante**
  com mensagem pronta pedindo para a loja verificar/conseguir o código com
  quem fez o pedido — a loja pode tentar falar com o cliente pelo chat do
  iFood. A tela **fica aguardando**, sem baixar a entrega; quando a loja
  conseguir o código, o boy digita os 4 dígitos e confirma normal.
- **⚠️ Cliente não sabe o código** (botão grande **vermelho, texto branco**):
  se mesmo assim não conseguir, fecha tudo — baixa a entrega como **sem
  código do cliente** (entregue, mas **não confirmada no iFood**), corta o
  looping, avisa o restaurante pelo WhatsApp com mensagem pronta e **libera a
  rota** para a próxima entrega. A entrega entra na conta do turno com selo
  de "sem código do cliente".
- **➡️ Seguir para a próxima entrega**: se nem o restaurante conseguir o
  código, envia outra mensagem pronta ao dono avisando que não conseguiu e
  está indo para a próxima, sem travar o acompanhamento da próxima entrega.
- **📞 Cheguei, cliente não atende** (na fila e na janela de chegada, para
  iFood, WhatsApp e comanda manual): um toque abre o WhatsApp do restaurante
  com **nome do cliente, endereço com número, bairro, cidade, localizador se
  houver** e o relato completo — o boy já ligou, buzinou várias vezes, tocou
  a campainha e chamou no interfone, e ninguém atendeu nem saiu para receber.
  Com nome e endereço na mensagem, a loja acha o pedido e tenta falar com o
  cliente. A entrega **não baixa**: dá para aguardar, seguir para a próxima
  sem travar a rota e voltar nela depois.
- O **número de WhatsApp do restaurante** é opcional, em **Turno → Minhas
  regras**; sem número, o app abre para escolher o contato. As mensagens são
  links de WhatsApp com texto pronto: o boy só toca em enviar.

### 💰 Turno e conta

- **Conta do turno** calculada pelas suas regras: diária, valor por entrega a
  partir de certa quantidade, adicionais por distância, dias e horários de
  trabalho, folga e lembrete do dia do Pix.
- **Conta nova nasce vazia:** quem cria a conta preenche as próprias regras,
  sem herdar dados de outra pessoa. Cada motoboy tem login próprio e dados
  isolados dos outros.
- **Apagar entrega confirmada:** em **Confirmadas hoje**, cada entrega tem
  botão de apagar (com confirmação) — sai do sistema e o total do turno
  recalcula na hora. Bom para apagar teste ou confirmação errada.
- **Virada do dia:** ao chegar o outro dia, as confirmadas do dia anterior
  somem e a lista mostra só as daquele dia; o total recomeça.
- Os valores que aparecem na comanda **não são tratados como ganho do boy** —
  a conta do turno é só o pagamento combinado com a loja.

### 🧪 Tutorial, simulações e visual

- **Tutorial guiado na primeira entrada:** ao entrar pela primeira vez, o app
  mostra o caminho inteiro passo a passo — automação, escanear, salvar, fila
  e rota, chegada e confirmação, turno e simulação — com frase curta, botão
  grande e a tela de verdade destacada atrás. Fechou ou concluiu, não aparece
  de novo (dá para rever em **Mais → Tutorial do app**).
- **Simulação com localizador:** gera uma entrega de teste, dispara a chamada
  de chegada e abre telas falsas do confirmador (com faixa **SIMULAÇÃO**) para
  ver o ciclo inteiro — localizador preenchido sozinho, só digitar os 4
  dígitos de teste — incluindo os botões de cliente sem código. Sem abrir o
  iFood de verdade e sem mexer na fila real.
- **Simulação sem localizador:** testa a chamada de chegada de entrega
  manual/WhatsApp, o "Entreguei — confirmar" e o "Não consegui falar com o
  cliente", sem entrega real.
- **Visual executivo:** grafite profundo com amarelo-ouro só na ação, no km e
  no estado ativo; cabeçalho escuro com fio dourado, cartões limpos, números
  em destaque e barra inferior sólida e estável.
- **Arrastar para trocar de aba:** arraste para a esquerda ou direita para
  alternar entre **Escanear, Fila, Turno e Mais**, com transição leve; os
  ícones da barra continuam funcionando, e o gesto não atrapalha rolagem,
  campos nem câmera.
- **Teclado sem cobrir o campo**, sessão que não cai ao atualizar e **log de
  erros** dentro do app, com botões de copiar e compartilhar (sem dados de
  clientes nem códigos).

## Como usar

### 1. Instalar e entrar

1. Baixe o [APK](https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk)
   e toque nele para instalar (veja os avisos de instalação mais abaixo).
2. Abra o app, crie sua conta com nome completo, e-mail e senha, e confirme
   pelo e-mail que chega para você.
3. Permita **câmera** e **localização** quando o app pedir — é o que ele usa
   para ler as comandas e acompanhar sua chegada.
4. Na primeira entrada, siga o **tutorial guiado** — ele mostra o caminho
   inteiro em poucos passos.

### 2. Ativar a automação (uma vez só)

Na primeira abertura o app mostra **um passo por vez**, com botão gigante. É
só seguir:

1. Se aparecer **"Passo 1 de 2"**: toque em **Abrir e liberar** e, na tela
   que abrir, toque nos **⋮ → Permitir configurações restritas**. Volte ao
   app — ele avança sozinho. (Se a trava já estiver liberada, o app percebe e
   pula este passo.)
2. Toque em **Ligar agora** e **ligue a chave do ConfirmAí**. Se cair na
   lista geral (comum no POCO/Xiaomi), role até **Apps baixados → ConfirmAí,
   Boy! — preencher localizador**. ⚠️ **Não ative o "Menu de
   acessibilidade"** — ele é do Android, não é o ConfirmAí.
3. Na primeira abertura, aceite liberar a **bateria sem restrições** quando o
   app oferecer — assim o Android não fecha o acompanhamento no meio da rota.

Pronto. Isso é uma vez só; depois é só trabalhar. Quem não quiser ativar
continua usando o app normalmente, colando o localizador na mão.

### 3. Na saída: escanear as comandas

1. Toque em **Escanear comanda** e aponte a câmera para cada comanda da saída
   — iFood, WhatsApp, escrita à mão ou outra impressa. A leitura ao vivo
   preenche sozinha; o botão de foto é a alternativa.
2. Confira o que o app leu: **localizador, endereço com número, bairro, cidade
   e CEP**. Com CEP válido, a rua já vem corrigida pelo CEP. Corrija o que
   precisar — comanda escrita à mão é a mais difícil de ler, confira com
   calma.
3. Toque em **1 Salvar e escanear a próxima** até escanear todas; depois
   **2 Salvar e ver a fila**. Saiu com uma entrega só? **3 Iniciar rota
   agora**.

### 4. Na rota

- A **Fila desta saída** mostra as paradas na melhor ordem, com os km de cada
  uma e o adicional de distância — iFood, WhatsApp e manual misturados.
- Toque em **Abrir a melhor rota no Google Maps** e siga a navegação normal.
- Durante o caminho, o ConfirmAí acompanha sua localização em segundo plano
  (aparece uma notificação discreta, com botão **Parar**).

### 5. Na porta do cliente

1. Ao chegar perto do cliente, a **chamada de chegada** toca em looping e
   vibra, mesmo com a tela bloqueada.
2. **Entrega do iFood:** toque em **Confirmar agora** — o som corta na hora,
   a página oficial do iFood abre já com os **8 dígitos do localizador
   preenchidos**. Confira, peça o **código de 4 dígitos** ao cliente, digite e
   confirme na página oficial. O app baixa a entrega da fila sozinho e já
   acompanha a próxima.
3. **Entrega sem localizador:** toque em **✅ Entreguei — confirmar** e siga
   para a próxima.
4. **Cliente não sabe o código?** Peça para conferir no app de quem pediu
   (geralmente são os últimos 4 dígitos do celular cadastrado, se não foi
   alterado). Se não der, toque em **📲 Enviar para o restaurante verificar
   com o cliente** e aguarde a loja conseguir o código. Se mesmo assim não
   conseguir, toque no botão vermelho **⚠️ Cliente não sabe o código** ou em
   **➡️ Seguir para a próxima entrega** — a rota é liberada e o restaurante é
   avisado pelo WhatsApp.
5. **Cliente não atende?** Depois de ligar, buzinar, tocar a campainha e
   chamar no interfone, toque em **📞 Cheguei, cliente não atende**: a
   mensagem pronta vai para o restaurante com nome, endereço e o relato das
   tentativas, para a loja tentar falar com o cliente.

Antes do primeiro turno, vale testar tudo nas **simulações** em **Mais** —
com e sem localizador, sem entrega real.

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
- ❌ **Não usa o som oficial do iFood.** A chamada "Confirma aí, boy!" é um som
  próprio do app.

## Segurança e privacidade

- **Foto da comanda não fica guardada em servidor** — a leitura normal
  acontece no celular. Só se a leitura local não fechar o endereço é que a
  foto reduzida vai para a IA de reforço, sem ficar guardada.
- **Código do cliente nunca é guardado** — nem no celular, nem na nuvem. O app
  só percebe que a confirmação foi concluída depois que o boy confirma.
- **Conta separada por motoboy** — cada login enxerga só as próprias entregas,
  regras e histórico; conta nova nasce vazia, sem dados de outra pessoa.
- **Acessibilidade com um trabalho só** — o serviço de acessibilidade serve
  apenas para tocar em "Cheguei no local" e preencher o localizador na página
  oficial do iFood. Ele é ativado por você, manualmente, e pode ser desligado
  quando quiser nas configurações do Android.
- **Localização só durante a rota** — usada para perceber que você chegou no
  cliente; o acompanhamento pode ser parado a qualquer momento pela
  notificação.
- **Log de erros sem dado sensível** — números longos são apagados do log; ele
  só é compartilhado se o boy quiser.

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
   o ConfirmAí, Boy!, o aviso não aparece de novo e as atualizações seguintes
   instalam direto, só com seu toque de confirmação. Se um dia o aplicativo
   for publicado na Play Store, esse aviso some de vez.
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
  `apksigner`. Contém a WebView em tela cheia, a câmera nativa com seletor de
  lente, o serviço de acessibilidade que preenche o localizador, o
  acompanhamento de chegada (serviço em primeiro plano de localização, chamada
  em looping e janela por cima da tela bloqueada) e o atualizador automático.
- **Parte web:** a interface (scanner, fila, km, rota, turno) é uma versão web
  hospedada na Cloudflare, carregada dentro do app e atualizada sozinha a cada
  abertura. Os dados de cada motoboy ficam no Supabase, isolados por conta. O
  reforço de IA de leitura roda no Worker da Cloudflare, exigindo login.
- **Update automático:** ao abrir, o app consulta o `version.json` na
  Cloudflare; se houver versão nova, baixa o APK e abre o instalador do
  Android. A versão atual é a **1.36**.
- **Repositório público:** o código nativo fica aberto para consulta; o update
  do aplicativo continua vindo da Cloudflare.

## Créditos

O ConfirmAí, Boy! foi criado pelo **Diego Vansavis**, motoboy em Maringá – PR,
junto com a **IA Muse** (Meta AI), a partir do trabalho real no turno: cada
função nasceu de uma necessidade da rua — escanear a comanda em vez de digitar,
saber o km e o adicional na hora, montar a rota da saída e confirmar a entrega
sem perder tempo na porta do cliente.

**ConfirmAí, Boy!** — porque motoboy não tem tempo a perder. 🏍️💨
