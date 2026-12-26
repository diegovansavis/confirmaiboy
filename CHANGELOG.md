# Histórico de versões — ConfirmAí, Boy!

## 1.36 — 26/12/2026

- Tutorial corrigido após teste do Diego no POCO instalando do zero:
  Liberar o aplicativo nasce desligado, LIGAR abre direto as informações
  do app com o caminho da marca e, ao voltar, o botão grande Já liberei
  marca ✅ e desbloqueia Preencher localizador. Se ainda estiver
  bloqueado, a confirmação é desfeita e o passo volta. Instruções
  adaptadas para Xiaomi/HyperOS, Samsung, Motorola e Android genérico;
  compatibilidade Android 8+, com permissão de notificações e passo de
  configurações restritas só do Android 13 em diante. Tutorial leve,
  botões grandes e frase curta para celular antigo/fraco. Correções do
  Kilo Code integradas na base atual da 1.35, sem regredir simulação,
  chegada, som e ícone. Service worker v109, versionCode 84.

## 1.35 — 26/12/2026

- Tutorial com 6 itens: novo passo Liberar o aplicativo entre Localização
  e Preencher localizador, com botão LIGAR abrindo direto as informações
  do app e instrução curta (⋮ → Permitir configurações restritas).
  Preencher localizador só libera depois desse passo e leva direto à
  chave em Acessibilidade → Apps baixados; ao ligar a acessibilidade, o
  tutorial reabre sozinho com ✅ verdinho. Feito pelo Kilo Code, testado
  no WSA e integrado na base atual da 1.34, sem regredir simulação,
  chegada, som e ícone. Ícone corrigido em todos os tamanhos e no
  adaptativo: pin dourado com check sobre fundo escuro, sem quadrado
  amarelo no Menu Iniciar/WSA. Service worker v108, versionCode 83.

## 1.34 — 26/12/2026

- Tutorial com acesso direto: cada botão LIGAR leva ao lugar certo de
  ativar, sem telas intermediárias. Notificações, câmera e localização
  pelo popup direto; bateria pelo diálogo direto; Preencher localizador
  detecta configurações restritas bloqueadas, abre direto as informações
  do app com instrução curta (⋮ → Permitir configurações restritas) e, ao
  voltar liberado, segue direto para a chave em Acessibilidade. Quando a
  acessibilidade é ligada vindo do tutorial, o serviço reabre o tutorial
  sozinho com o item ✅ verdinho e o próximo destacado. Integração feita
  na base atual da 1.33, sem regredir simulação, chegada, som e ícone.
  Service worker v107, versionCode 82.

## 1.33 — 26/12/2026

- Tutorial de primeira abertura com 5 itens (notificações, câmera,
  localização, automação de acessibilidade, bateria sem restrição), um
  item por vez com ✅ verde e avanço automático ao voltar das
  configurações. Visual executivo: botões pílula, caixinhas e cartões
  arredondados, conteúdo centralizado. Feito pelo Kilo Code, testado no
  WSA e visual aprovado pelo Diego.

- Economia de bateria (relato do Diego: app puxando muita bateria no
  turno). Vilão principal: GPS + rede de 5 em 5 s a rota inteira.
  Agora o ritmo acompanha a distância — longe (>2 km) 45 s, perto
  (<250 m) volta a 5 s/10 m igual a antes, chamada nos ~80 m intacta;
  provedor de rede só perto do destino. Automação de acessibilidade
  ignora eventos do Maps/Waze/sistema (redesenho constante acordava o
  serviço) e notificationTimeout 100→250 ms. Página dorme com o app
  em segundo plano (WebView onPause/onResume) e vigias web pulam com
  a tela escondida. Serviço reiniciado sem destino se encerra em vez
  de ficar fantasma. Service worker v107, versionCode 81.

## 1.32 — 25/12/2026

- Ícone novo e visivelmente diferente, mantendo preto e amarelo:
  fundo preto executivo com fio dourado, pino de localização amarelo
  com check de confirmação e risquinhos de velocidade. Aplicado no
  launcher Android (adaptive + mipmap), cabeçalho do app e favicon.
  Service worker v106, versionCode 80.

## 1.31 — 25/12/2026

- Ícone do celular trocado pelo ícone do cabeçalho (círculo amarelo
  "confirma aí boy"); Diego não percebeu diferença e pediu um novo.
  Service worker v105, versionCode 79.

## 1.30 — 25/12/2026

- Três ideias aprovadas pelo Diego (1, 6 e 7): aviso de bateria fraca
  antes do turno (ponte nativa nova `batteryStatus` + fallback web;
  só com horário de início configurado, até 3h antes, bateria <=30%
  e fora do carregador; dispensado não volta no dia), aviso de chuva
  ao iniciar a rota (Open-Meteo pré-carregado com cache de 30 min,
  modal de um toque para confirmar a capa, rota abre do mesmo jeito;
  sem chuva/sem rede nada trava) e comanda repetida (mesmo
  localizador ou mesmo endereço+número já na fila avisa com opção de
  manter só uma ou adicionar mesmo assim; dois pedidos no mesmo
  endereço com localizadores diferentes entram direto). Service
  worker v104, versionCode 78.

## 1.29 — 25/12/2026

- Retorno automático do WhatsApp corrigido de novo: com o teclado aberto, a conferência do envio lia a janela do teclado (janela ativa) em vez da do WhatsApp, o campo ficava "incerto" para sempre e o app não voltava sozinho (Diego, simulação com localizador às 15:03; retorno manual funcionava). Agora lê a janela do WhatsApp entre as janelas interativas, vigia o campo em ronda contínua enquanto a tela aguarda e detecta o toque em enviar também no ícone filho do botão.

As alterações são descritas aqui. Até a 1.14, cada ajuste ganhava uma
versão nova; na 2.0 (25/12/2026) os ajustes entraram sem trocar o
número. Depois, Diego pediu para voltar a subir a versão a cada
alteração (2.1, 2.2, 2.3...).

## 1.28 — 25/12/2026

- Rota abre na tela pronta do Google Maps, com botão Iniciar
  (capturas do Diego: a 1.27 navegando direto travava, e a mesma
  parada aparecia como intermediária e destino). Correção dele:
  modo CARRO, não moto — tem hora que a rota de moto não
  funciona. URL sem dir_action, travelmode=driving, sem origem
  (parte de "Seu local"), todas as paradas montadas e parada
  repetida (mesmo endereço, ignorando acento/caixa) entra uma
  vez só. Vale para iniciar rota, rota da fila, botão Maps da
  parada, continuação depois de confirmar e simulação de rota.
  Service worker v102, versionCode 76.

## 1.27 — 25/12/2026

- Rota abre já navegando no Google Maps (captura do Diego: ao
  escanear a comanda e tocar em iniciar rota, o Maps abria na tela
  de prévia, sem iniciar a navegação). Causa: a URL ia sem
  dir_action=navigate, com origem no restaurante (longe de onde ele
  estava, o Maps só mostra prévia) e em modo carro. Correção:
  dir_action=navigate + travelmode=two-wheeler (moto), sem origem
  na URL — a navegação parte da localização atual do boy; a origem
  do restaurante continua valendo para o km/adicional no app.
  Todas as paradas vão na rota (waypoints + destino). Vale para
  iniciar rota, rota da fila, botão Maps da parada, continuação
  depois de confirmar e simulação de rota, sempre abrindo pelo
  método nativo direto no Maps. Service worker v101, versionCode 75.

## 1.26 — 25/12/2026

- Simulação de rota completa, sem voltar ao app na mão (pedido do
  Diego: ele tinha que sair do Google Maps e confirmar no app, e o
  teste ficava incompleto). O Maps abre com as 2 paradas de teste
  e, em 8 segundos, a janela de confirmação volta sozinha por cima
  do Maps, com o mesmo alerta/janela de chegada do fluxo real,
  como se tivesse chegado na parada. Confirmando a primeira nela,
  o Maps reabre sozinho para a segunda e a janela volta sozinha de
  novo; confirmando a última, encerra sem reabrir o Maps. Botão de
  confirmar no app continua como plano B e cancelar na janela
  cancela só o teste. O retorno automático só agenda sem entrega
  real pendente, para nunca atropelar acompanhamento de verdade,
  e não toca na fila real. Service worker v100, versionCode 74.

## 1.25 — 25/12/2026

- Simulação de rota no Google Maps (pedido do Diego para testar a
  continuação da rota da 1.24): botão novo em Mais, "Simular rota
  no Google Maps (2 entregas)", com duas paradas de teste em
  lugares públicos de Maringá, fora da fila real. O Maps abre com
  as duas paradas; ao voltar ao app e confirmar a primeira entrega
  de teste, o Maps reabre sozinho para a segunda; ao confirmar a
  última, encerra sem reabrir o Maps e sem tocar na fila de
  verdade. A decisão usa a mesma lógica da rota real. Service
  worker v99, versionCode 73.

## 1.24 — 25/12/2026

- Continuação automática da rota depois de confirmar (pedido do
  Diego): confirmou o código do cliente/entrega e ainda há paradas,
  o app reabre o Google Maps já com a rota restante, partindo da
  posição atual do boy, e segue acompanhando a próxima chegada.
  Confirmou a última entrega, reconhece o fim da rota, não reabre o
  Maps e encerra o acompanhamento/GPS e as notificações do
  ConfirmAí para economizar memória e bateria. Limite honesto: o
  Android não deixa um app fechar/forçar a parada do Google Maps;
  ele fica em segundo plano sob controle do sistema. Se só ficar
  entrega adiada de cliente que não atendeu, o app avisa para voltar
  nela e não declara o fim da rota. Confirmação repetida do mesmo
  localizador é ignorada por alguns segundos para não reabrir o Maps
  de novo. Service worker v98, versionCode 72.

## 1.23 — 25/12/2026

- Retorno do WhatsApp no fluxo de verificar o código corrigido
  (capturas do Diego: na tela do código ele tocava em "Enviar para
  o restaurante verificar com o cliente", enviava no WhatsApp e
  caía de novo na tela do código). Agora volta para a tela de
  aguardando o restaurante responder — simulação com tela própria
  de aguardando, janela de chegada e fila do iFood no mesmo
  estado — com aviso curto, botão verde "Restaurante respondeu —
  digitar o código" para quando a resposta chegar, botão dourado
  para enviar de novo e botão vermelho "Cliente não sabe o
  código" se não conseguir. A tela do código só abre pelo toque
  do boy. Service worker v97, versionCode 71.

## 1.22 — 25/12/2026

- Telas da simulação refeitas no visual executivo do app (captura do
  Diego: a tela do código de 4 dígitos estava feia, fundo branco,
  botões berrantes e textão): grafite profundo, fio dourado, selo
  de simulação, cartão limpo e pouca leitura. Tela do código com
  campo dos 4 dígitos em destaque (borda dourada, números grandes),
  código de teste visível em cartão, aviso curto de mensagem
  enviada/aguardando e botões grandes em ordem (Confirmar entrega
  verde profundo, cliente não atende grafite com borda laranja,
  restaurante verificar dourado, cliente não sabe o código vermelho
  com texto branco e Sair da simulação discreto). Mesmo padrão nas
  telas de chegada, localizador, sem código e sucesso da simulação;
  conferidas as outras telas nativas (chegada, automação e câmera
  já estavam no padrão). Service worker v96, versionCode 70.

## 1.21 — 25/12/2026

- Tela de chegada refeita no visual executivo do app (capturas do
  Diego: estava feia, fora do padrão, com textão): grafite profundo,
  fio dourado, cartão com endereço em destaque, uma frase curta e
  botões grandes em ordem (Confirmar agora verde profundo, cliente
  não atende grafite com borda laranja, restaurante verificar
  dourado, cliente não sabe o código vermelho com texto branco e
  Parar o som discreto). A janela já abre rolada para os botões.

## 1.20 — 25/12/2026

- Correção do retorno do WhatsApp (captura do Diego): a mensagem
  foi enviada (campo vazio, microfone de volta), mas o app não
  voltou e ainda avisou errado "a mensagem ainda está no campo".
  Causa: a dica "Mensagem" do campo vazio podia vir como texto
  sem isShowingHintText, então o campo era lido como "com texto"
  para sempre e a conferência da 1.19 nunca confirmava. Agora a
  dica (hint) conta como campo vazio, o microfone reusando o id
  do enviar não conta como botão de enviar, um sinal sozinho
  persistente em 3 rondas (campo vazio OU botão ausente) também
  confirma, rondas mais rápidas (350 ms, volta em ~1,1 s) e a
  transição campo com texto → vazio é vigiada mesmo se o clique
  na setinha escapar da detecção. O aviso "ainda está no campo"
  só aparece com texto no campo E setinha visível (não enviou de
  verdade, caso da 1.18). Vale para manual/cliente não atende,
  iFood verificando o código, fila e simulações. Service worker
  v94, versionCode 68.

## 1.19 — 25/12/2026

- Correção do retorno do WhatsApp (captura do Diego): ele tocou na
  setinha de enviar, a janela do app voltou, mas a mensagem
  continuou no campo, sem ser enviada. Causa: o retorno disparava
  só pelo toque no botão, sem conferir o envio. Agora o toque só
  começa a conferência: o app só volta sozinho depois de ver, em
  duas rondas seguidas e pelo menos 1,5 s depois do toque, o campo
  de mensagem vazio e o botão de enviar ausente (virou microfone).
  Se o texto continuar no campo ou não der para ter certeza em
  8 s, não volta sozinho: avisa "a mensagem ainda está no campo,
  toque em enviar de novo" e o alvo continua guardado para o
  próximo toque; voltando na mão, o aviso pede para conferir o
  envio. Retorno automático agora diz "Mensagem enviada no
  WhatsApp". Nenhum conteúdo da conversa é guardado ou registrado
  — só campo vazio/não-vazio, e só na janela de 3 minutos. Vale
  para manual/cliente não atende, iFood verificando o código,
  fila e simulações. Service worker v93, versionCode 67.

## 1.18 — 25/12/2026

- Complemento do Diego ao retorno do WhatsApp, nos dois fluxos:
  comanda manual/cliente não atende volta para a janela de chegada
  aguardando; iFood verificando o código volta já abrindo a tela
  de confirmação do código (janela de chegada e fila), pronta para
  digitar quando o restaurante responder. Na simulação com
  localizador, volta para a tela do código de teste. Service
  worker v92, versionCode 66.

## 1.17 — 25/12/2026

- Retorno automático do WhatsApp (pedido do Diego com captura da
  tela de chegada): depois de enviar a mensagem pronta ao
  restaurante, o app volta sozinho para a tela que ficou aguardando
  (janela de chegada, simulação ou fila), sem alternar na mão.
  Com a automação ligada, a acessibilidade detecta só o toque no
  botão de enviar do WhatsApp, só na janela de 3 minutos depois de
  abrir a mensagem pronta — nenhum texto da conversa é lido — e
  traz a tela de volta em ~1 segundo com o aviso "Voltou do
  WhatsApp". Sem automação/sem detecção, ao voltar na mão o mesmo
  retorno claro aparece. O app não confirma envio por dentro do
  WhatsApp. Service worker v91, versionCode 65.

## 1.16 — 25/12/2026

- Campo Nome do cliente de volta na tela "Confira e corrija", como
  primeiro campo, antes do localizador (pedido do Diego com captura).
  A leitura da comanda (iFood, WhatsApp, manual e IA) preenche o nome
  sozinha para conferir/corrigir; na manual sem nome, o boy digita.
  O nome salvo é o do campo e vai nas mensagens prontas ao restaurante.
  Correção digitada não é sobrescrita por frame atrasado; nome da
  comanda anterior nunca sobra. Service worker v90, versionCode 64.

## 1.15 — 25/12/2026

- Correção do toque na notificação da chegada/simulação (relato do
  Diego com captura na 1.14: janela da simulação sem localizador já
  aberta atrás da notificação suspensa, toque em "Abrir a
  simulação" não fazia nada e o áudio ficou em loop até ele tocar
  em "Parar o som"). Causa: esse botão e o corpo da notificação só
  reabriam a mesma janela (singleTop), sem cortar o looping nem
  dispensar a notificação. Agora tocar na notificação corta som,
  vibração e a própria notificação na hora e deixa a janela na
  tela com os botões respondendo; a abertura automática na tela
  bloqueada (full-screen intent) continua tocando em looping até
  tocar em confirmar. Service worker v89, versionCode 63.

## 1.14 — 25/12/2026

- Correção da simulação sem localizador que "não abria" (relato do
  Diego com log: iniciada e concluída em 7 segundos sem ele ver a
  janela). Causa: com o celular desbloqueado e o app aberto, o
  Android mostra só a notificação suspensa em vez de abrir a janela
  pelo full-screen intent, e o botão "Entreguei — confirmar" da
  notificação confirmava direto. Agora a janela de chegada abre
  direto na tela em 3 segundos (looping + botões), o botão da
  notificação da simulação abre a janela ("Abrir a simulação") e
  qualquer falha ao abrir fica no log. Mesmo ajuste na simulação
  com localizador. Service worker v88, versionCode 62.

## 1.13 — 25/12/2026

- Botão **“Cheguei, cliente não atende”** na fila e na janela de
  chegada, para iFood, WhatsApp e comanda escrita à mão: um toque
  abre o WhatsApp do restaurante com nome do cliente (capturado da
  comanda e guardado internamente, fora da tela principal), endereço
  com número, bairro, cidade, localizador se houver e o relato de
  que o boy ligou, buzinou várias vezes, tocou a campainha e chamou
  no interfone. A entrega fica pendente: aguardar ou seguir para a
  próxima sem travar a rota, podendo voltar nela depois.
- Entrega **sem localizador** também dispara a chamada de chegada
  (som/vibração + janela): **“Entreguei — confirmar”** fecha, baixa e
  vai para a próxima; **“Não consegui falar com o cliente”** manda a
  mensagem pronta ao restaurante.
- Simulação sem localizador (manual/WhatsApp) para testar a chamada,
  confirmar entregue e o cliente que não atende, sem entrega real.
  Service worker v87, versionCode 61.

## 1.12 — 25/12/2026

- Botão intermediário dourado **“Enviar para o restaurante verificar
  com o cliente”** na simulação, na fila e na tela de chegada: abre o
  WhatsApp com mensagem pronta pedindo para a loja verificar/conseguir
  o código com quem fez o pedido e a tela **fica aguardando**, sem
  baixar a entrega. Quando o restaurante conseguir, o boy digita os
  4 dígitos e confirma normal.
- Se mesmo assim não conseguir, o botão vermelho **“Cliente não sabe
  o código”** (de baixo) fecha tudo, baixa como sem código, avisa o
  restaurante e segue para a próxima entrega.
  Service worker v86, versionCode 60.

## 1.11 — 25/12/2026

- Botão grande **“Seguir para a próxima entrega”** na fila, na entrega
  sem código do turno e na simulação: se nem o restaurante conseguir
  o código, envia outra mensagem pronta pelo WhatsApp ao dono
  avisando que não conseguiu e está indo para a próxima, baixa/marca
  sem travar e prossegue o acompanhamento da próxima com localizador.
  Service worker v85, versionCode 59.

## 1.10 — 25/12/2026

- Botão grande **vermelho, texto branco**: **“Cliente não sabe o
  código”** na fila, na tela de chegada (por cima da tela bloqueada) e
  na simulação. Um toque só, nada para digitar na chuva/capinha.
- Baixa a entrega como **sem código do cliente** — entregue, mas
  **não confirmada no iFood** — corta o looping, mira na próxima
  entrega com localizador e não trava a rota.
- Abre o **WhatsApp do restaurante** com mensagem pronta (endereço e
  localizador, sem código de 4 dígitos). Número opcional em
  **Turno → Minhas regras**; sem número, abre para escolher o contato.
  Na simulação, a mensagem vai marcada como **TESTE**.
- Orientação na tela: pedir para conferir no app de quem pediu e, se
  não der, avisar a loja para falar com o cliente pelo 0800 da comanda
  usando o localizador. Service worker v84, versionCode 58.

## 1.9 — 25/12/2026

- Localizador capturado de qualquer frame da leitura ao vivo/foto: o OCR
  lia "Localizador: 7562 8691" num frame parcial, mas o código era
  descartado e o endereço fechava pelo CEP sem ele. Agora cada frame vota
  no localizador, frame parcial guarda o que leu, e comanda do iFood sem
  o código segura uns 2s procurando antes de fechar.
- Parser aceita os dois lugares da comanda real ("Localizador: 7562 8691"
  4+4 com espaço e "ID: 75628691" junto, ao lado do 0800), tolera erro de
  OCR perto do rótulo (S/5, O/0, B/8, l/1, rótulo torto) e não confunde
  com 0800, CEP, telefone, data/hora, valores nem código de 4 dígitos.
- Foto de comanda do iFood com endereço fechado mas sem localizador chama
  o reforço de IA, que também traz o localizador. Service worker v83,
  versionCode 57.

## 1.8 — 25/12/2026

- CEP válido manda no endereço: tendo CEP (escaneado, lido pela IA ou
  digitado), rua, bairro e cidade são preenchidos/corrigidos pelo
  ViaCEP automaticamente, sem apagar número da casa nem localizador,
  com selo avisando e km recalculado. Leitura suja de outro frame não
  sobrescreve o endereço corrigido pelo CEP, e falha na consulta de CEP
  não fica em cache (tenta de novo). Service worker v82, versionCode 56.

## 1.7 — 25/12/2026

- Campo de CEP da comanda na tela de conferir, editável e não
  obrigatório. Service worker v81, versionCode 55.

## 1.6 — 25/12/2026

- Botão **Apagar esta entrega** em cada entrega da lista "Confirmadas
  hoje" (aba Turno), com confirmação em dois toques (Sim, apagar /
  Cancelar). Apaga do sistema (banco) e o total do turno recalcula
  na hora; se o banco recusar, a entrega volta à lista.
- Virada do dia: "Confirmadas hoje" mostra só as confirmadas daquele
  dia; com o app aberto atravessando a meia-noite, a lista do dia
  anterior some sozinha e o total recomeça. Service worker v80,
  versionCode 54.

## 1.5 — 25/12/2026

- Fila mista: o acompanhamento de chegada passa direto pelas entregas
  sem localizador (WhatsApp/manual) e dispara a chamada na entrega do
  iFood, onde ela estiver na rota. Service worker v78, versionCode 53.

## 1.4 — 25/12/2026

- Botões da tela de escanear refeitos no visual executivo e em ordem
  lógica 1-2-3 (Salvar e escanear a próxima / Salvar e ver a fila /
  Iniciar rota agora), cada um com frase curta explicando o que faz.
  Verde dos demais botões aprofundado (verde escuro), sem cor berrante.
- Tutorial guiado igual ao do AgendaFio: abre na primeira entrada do
  boy depois de logar, 8 passos curtos (boas-vindas, automação,
  escanear, salvar, fila/rota, chegada/confirmação, turno, simulação)
  destacando a tela de verdade atrás; continua até fechar/concluir,
  marca como visto por conta no aparelho e não volta. Rever em
  Mais → Tutorial do app. Service worker v77, versionCode 52.

## 1.3 — 25/12/2026

- Novo visual executivo no app inteiro: grafite profundo, amarelo-ouro
  só na ação, cabeçalho escuro com fio dourado, cartões limpos e
  números em destaque. Service worker v76, versionCode 51.

## 1.2 — 25/12/2026

- Localizador digitado na mão (comanda apagada, câmera não leu) entra na
  fila e dispara a chamada de chegada igual ao lido pela câmera, mesmo
  salvando antes do cálculo automático: o app busca as coordenadas do
  endereço sozinho para o acompanhamento funcionar. Service worker v75,
  versionCode 50.

## 1.1 — 25/12/2026

- Transição leve entre abas (a 1.0 ficou seca): a tela nova desliza 14px
  até o lugar, sem opacidade e sem a tela antiga por baixo, e o ícone
  ativo da barra inferior reage. Barra firme, sem misturar telas.
  Service worker v74, versionCode 49.

## 1.0 — 25/12/2026 (renumerada a pedido do Diego; segue 1.1, 1.2…)

- Troca de aba instantânea, sem animação: fim das telas misturadas/sobrepostas e da barra inferior piscando na transição. Barra com fundo sólido (sem blur).

## 2.17 — 25/12/2026
- **Transição entre abas suave nos dois sentidos**: removida a opacidade
  da animação (forçava repintura pesada e parecia sobrepor telas) e a
  renderização da fila/turno passou a acontecer antes de animar.

## 2.16 — 25/12/2026
- **Arrastar para trocar de aba** (Diego pediu alternar entre Escanear,
  Fila, Turno e Mais arrastando para a esquerda/direita, além de tocar
  nos ícones): gesto horizontal rápido troca para a aba vizinha, com
  entrada leve da tela nova. Não briga com rolagem vertical, campos,
  teclado, câmera, sugestões de rua, log nem gesto de voltar das
  bordas; se começar num botão e virar troca de aba, o clique do botão
  é cancelado. Barra inferior continua funcionando igual. Service
  worker v70, versionCode 45.

## 2.15 — 25/12/2026
- **Voz mais natural e animada** (Diego achou a voz anterior muito
  robótica): nova voz sintética em português brasileiro, entonação de
  chamada, falando "Confirma aí, boy! Confirma aí, boy!" em looping —
  som próprio, sem copiar áudio/timbre/marca do iFood. Silêncios
  aparados e volume normalizado para o looping. Inclui o corte do
  looping ao tocar em confirmar, da 2.14. Service worker v69,
  versionCode 44.

## 2.14 — 25/12/2026
- **Looping corta ao tocar em confirmar** (Diego: "a hora que eu clicar
  no botão de confirmar é para cortar o looping do áudio"): tocar em
  "Confirmar agora" na tela de chegada ou na ação da notificação para
  som, vibração e notificação na hora, antes de abrir o confirmador —
  não continua tocando enquanto digita os 4 dígitos. Vale também na
  simulação. Service worker v68, versionCode 43.

## 2.13 — 25/12/2026
- **Som de chamada próprio "Confirma aí, boy!"** (Diego queria o estilo
  de chamada repetindo o nome, para o boy já saber que é para confirmar
  os 4 dígitos): voz sintética em português (Piper, voz pt-BR) falando
  "Confirma aí, boy! Confirma aí, boy!" em looping na notificação de
  chegada — som próprio, sem usar áudio/marca do iFood. O
  Se o arquivo da voz falhar, cai no toque de alarme do celular. Service worker v67, versionCode 42.

## 2.12 — 25/12/2026
- **Notificação de chegada em LOOPING, igual ao AgendaFio** (Diego pediu
  copiar o mecanismo e o mesmo som): ao chegar a ~80 m do cliente,
  notificação fixa toca `mensagempush.mp3` sem parar + vibração em
  looping, com tela de chegada por cima da tela bloqueada
  (full-screen intent, texto completo visível). Tocar abre a
  confirmação (iFood com localizador preenchido); o looping continua
  enquanto digita os 4 dígitos e **para na hora ao confirmar e baixar
  da fila** (também para ao remover, ao baixar na mão ou no botão
  "Parar o som"; trava de segurança de 30 min). Na simulação é o mesmo
  alerta em looping, com destino nas telas falsas, e para ao concluir.
  Canal novo `chegada_loop_v2` (som é do MediaPlayer, não do canal),
  permissões de tela cheia/wake lock e serviço de chegada vivo até
  confirmar. Service worker v66, versionCode 41.

## 2.11 — 25/12/2026
- **Simulação corrigida** (log do Diego: após iniciar a simulação,
  `[js] Script error.` repetido a cada ~1 s e a entrega de teste não
  baixava). Causa: a chamada injetada pelo Android para avisar a página
  da confirmação tinha erro de sintaxe (vírgula dentro do ternário sem
  parênteses) — cada tentativa falhava e repetia até 13 vezes. O mesmo
  erro existia no aviso da confirmação real (baixa automática da fila).
  Correção: chamada válida com try/catch, uma vez só; log de erro de
  script sem repetir o mesmo erro e com arquivo/linha. Blindagem extra:
  a automação de acessibilidade ignora as telas do próprio app e da
  simulação, para a tela falsa ("Entrega confirmada!") nunca baixar
  entrega real da fila. Service worker v65, versionCode 40.

## 2.10 — 25/12/2026
- **Modo de simulação da confirmação** (Diego só consegue testar o ciclo
  inteiro na entrega real de sábado, porque não sabe os 4 dígitos do
  cliente; pediu uma simulação). Na aba **Mais → Testar confirmação
  (simulação)**: gera entrega de teste com localizador e código de
  4 dígitos, dispara em ~3 s a notificação de chegada (vibração + toque,
  título com SIMULAÇÃO) e o toque abre telas falsas do confirmador com
  faixa amarela "SIMULAÇÃO — não é o iFood de verdade": toca em
  "Cheguei no local" sozinho, localizador já preenchido, o boy digita o
  código de teste mostrado e confirma; a tela de sucesso fecha sozinha,
  volta ao app e baixa só a entrega de teste. Nunca usa o confirmador
  real com números inventados nem mexe na fila de verdade. Plano B:
  botão para abrir a simulação direto se a notificação não chegar.

## 2.9 — 25/12/2026
- **Fluxo todo automático até baixar da fila** (Diego: o boy só digita o
  código de 4 dígitos e confirma; depois o app percebe a conclusão,
  baixa a entrega da fila sozinho, fecha o confirmador e volta ao
  ConfirmAí, sem ficar em aberto/loop). A acessibilidade acompanha a
  tela do iFood: só reconhece sucesso (ex.: "entrega confirmada")
  depois de ter visto a tela do código do cliente — nunca lê, guarda
  nem preenche os 4 dígitos. Ao concluir: para o acompanhamento,
  fecha o confirmador (botão fechar/concluir/entendi se houver), volta
  ao app e a página baixa a entrega da fila e já acompanha a próxima
  com localizador; comanda sem localizador passa direto (confirma no
  próprio app) e o fluxo segue para a próxima com localizador.

## 2.8 — 25/12/2026
- **Notificação de chegada com vibração e toque** (Diego confirmou no
  POCO que a automação preenche o localizador sozinha e pediu, pensando
  lá na frente: ao chegar, notificação avisando para confirmar; tocar
  nela faz tudo igual ao botão verde da fila). Ao entrar no raio de
  ~80 m do destino, o acompanhamento dispara notificação de alta
  prioridade (canal "Chegou no cliente", som + vibração forte,
  heads-up) "🏍️ Chegou! Toque para confirmar" com o endereço, em vez
  de tentar abrir o iFood sozinho em segundo plano. O toque abre uma
  ponte invisível (ConfirmActivity) que guarda/copia o localizador e
  abre o confirmador oficial — a acessibilidade toca em "Cheguei no
  local" e preenche os 8 dígitos. Uma vez só por entrega acompanhada;
  confirmar ou remover da fila para o acompanhamento (bridge
  stopDestination). Registro no log da automação.

## 2.7 — 25/12/2026
- **Ativação da automação bem mais fácil** (Diego: "tem que fazer muita
  coisa, não sei se o boy vai querer fazer tudo isso"). Um passo por
  vez, botão gigante, progresso claro ("Passo 1 de 2" / "Só falta ligar
  a chave") e ganho em uma frase: uma vez só, depois preenche o
  localizador sozinho na porta do cliente. O app agora **detecta se as
  configurações restritas já foram liberadas** (mesmo sinal que o
  Android usa para deixar a chave cinza) e **pula o passo 1**; ao
  voltar de cada tela confere de novo e avança sozinho — se voltou sem
  liberar, avisa e fica no passo 1, com "Já liberei" de reserva.
  Removida a tela intermediária do app ao ligar a automação: o botão
  abre direto a tela do serviço ou a lista geral já avisando o caminho
  (um toque a menos). O aviso da fila abre direto o próximo passo, sem
  passar pelo cartão de boas-vindas. Tela nativa no mesmo padrão (só o
  próximo passo, botão gigante). Quem pular continua usando o app
  colando o localizador na mão. Limite que continua sendo do Android:
  app fora da Play Store precisa liberar as configurações restritas e
  ligar a chave de acessibilidade manualmente — nenhum app consegue
  fazer isso pelo boy. Service worker v61, versionCode 36.

## 2.6 — 25/12/2026
- **Passo a passo da automação na ordem certa** (pedido do Diego pensando
  lá na frente: primeiro liberar as configurações, depois ligar a
  automação). Na primeira abertura, o cartão de boas-vindas vira dois
  passos: **1)** liberar as “configurações restritas” — botão abre direto
  as informações do app, com a instrução exata (⋮ → “Permitir
  configurações restritas”); sem isso a chave de acessibilidade fica
  cinza (trava do Android para app fora da Play Store) e o boy travava
  no meio. **2)** ligar a automação, com o caminho exato no POCO/Xiaomi
  (aba “Geral” → “Apps baixados” → ConfirmAí) e aviso para não ativar o
  “Menu de acessibilidade”. O app confere ao voltar de cada passo e
  avança sozinho; quem já fez tudo não vê nada; “depois” continua sem
  travar o uso. O aviso da fila leva ao mesmo passo a passo, e a tela
  nativa “Automação iFood” foi reordenada na mesma ordem. Ponte nova
  `openAppInfoSettings()`. Service worker v60, versionCode 35.

## 2.5 — 25/12/2026
- **Botão da automação leva ao caminho certo** (teste real do Diego no
  POCO: caiu na lista geral de Acessibilidade e quase ativou o “Menu de
  acessibilidade” do Android). O botão agora tenta abrir direto a tela
  do serviço “ConfirmAí, Boy! — preencher localizador”; como essa tela é
  protegida pelo Android e costuma ser recusada para apps comuns
  (Xiaomi/HyperOS incluso), a alternativa mostra a instrução exata no
  app — aba “Geral”, rolar até o fim, “Apps baixados” (ou “Apps
  instalados”/“Serviços instalados”), ConfirmAí e ligar a chave — com
  aviso para NÃO ativar o “Menu de acessibilidade”, lembrete na tela ao
  abrir a lista geral e botão para liberar “configurações restritas”
  se a chave estiver bloqueada.

## 2.4 — 25/12/2026
- **Automação pedida logo na primeira abertura** (pedido do Diego: não
  esperar o boy entrar na fila para pedir a liberação). Cartão de
  boas-vindas no topo, antes mesmo do login, com botão direto para as
  Configurações de Acessibilidade e opção “depois” (só volta a pedir no
  dia seguinte; uso do app não trava). Ao voltar das configurações, o
  app confere de novo e o cartão some se a automação foi ligada. O aviso
  vermelho na fila continua como reserva.

## 2.3 — 25/12/2026
- **Automação do iFood corrigida** (capturas do Diego: o confirmador abria
  e ficava parado em “Cheguei no local”, sem preencher nada). Causas: o app
  nunca avisava se a automação de acessibilidade estava desligada, e o
  serviço só tentava uma vez por evento — se a página ainda estivesse
  carregando ou o clique não pegasse, nada tentava de novo. Agora: a fila
  mostra aviso vermelho com botão de um toque para ligar a automação quando
  ela está desligada; com ela ligada, o serviço faz rondas curtas, toca em
  “Cheguei no local” (clique e, se preciso, toque direto no botão) e
  preenche os 8 dígitos conferindo o resultado, com registro das ações na
  tela “Automação iFood”. O código de 4 dígitos do cliente continua nunca
  sendo preenchido.

## 2.2 — 25/12/2026
- **Removido o botão “Calcular km de novo” da fila**: o km já calcula
  tudo automaticamente ao escanear, ao abrir a fila e ao corrigir o
  endereço. Se a geocodificação falhar, o app tenta de novo sozinho
  algumas vezes e libera nova tentativa na próxima abertura da fila.

## 2.1 — 25/12/2026
- **Fila mais limpa**: removidos do cartão da entrega o nome do cliente,
  o tipo/complemento (ex.: “Casa”) e a observação, com seus ícones.
  Ficam só parada, localizador, endereço, km e botões. Os dados lidos
  continuam guardados internamente.

## 2.0 — 25/12/2026
- **Km limpo quando o endereço não é achado no mapa**: antes, se a
  geocodificação falhasse, um km de leitura anterior podia continuar na
  tela parecendo válido para a entrega nova. Agora o erro limpa o km e a
  prévia, avisa para conferir rua/número/cidade e libera a trava do km
  automático — ao corrigir o endereço, recalcula sozinho. Salvar sem km
  continua liberado. De quebra, a IA de reforço ficou mais rápida: foto
  enviada menor (1024px, JPEG 0,75) e limite de resposta do modelo
  menor (180 tokens, a resposta é só um JSON pequeno).
- **Seletor de lente 0.6 | 1x | 2 na câmera**: pílula escura igual ao
  app de câmera nativo do POCO, lente ativa em amarelo, sempre visível
  acima dos botões. A primeira versão escondia o seletor quando a
  detecção não enxergava a ultrawide — no POCO X7 ela não é anunciada ao
  Camera2, então não aparecia nada. Agora a 0,6x tenta também as lentes
  auxiliares escondidas do aparelho e o zoom forçado, conferindo o
  resultado; se não abrir, avisa e cai na principal, com o seletor
  mostrando a lente real. O 2x é zoom na principal. Padrão é 1x para
  todo mundo, a escolha fica lembrada no aparelho e a leitura ao vivo
  funciona nas três opções.
- **Ícone com escrita bem maior**: "confirma aí boy" refeito em fonte
  condensada em 2 linhas, ocupando quase todo o círculo amarelo sem
  cortar — dá para ler na tela inicial.
- **Conta nova com regras vazias**: quem criar conta agora encontra a
  aba Turno/regras em branco para preencher as suas (antes vinha com
  os dados do Diego). Contas existentes não são alteradas. Sem origem
  configurada, o km usa a localização atual ou avisa para preencher.
- **Barra inferior sempre de volta**: corrigido o sumiço dos botões
  Escanear/Fila/Turno/Mais — ao fechar o teclado pelo botão voltar, o
  campo continuava focado e a barra ficava escondida. Agora quem manda
  é a altura da tela: voltou à altura cheia, a barra volta.
- **IA de reforço para comanda difícil**: a leitura continua local e
  grátis primeiro; só quando ela não fecha rua+número (comanda escrita
  à mão, apagada ou amassada) a foto reduzida vai para a IA de visão
  (Cloudflare Workers AI) ler e preencher o endereço. A foto não fica
  guardada no servidor e dá para cancelar e digitar na mão.
- **Km bem mais rápido**: endereço repetido mostra o km na hora
  (cache no aparelho); destino, pizzaria e localização são buscados
  em paralelo e os dois kms vêm numa chamada de rota só; estimativa
  aproximada aparece na hora e é trocada pelo valor da rota. A base
  local de ruas passa a guardar coordenadas quando disponíveis.
- **Km só com rua**: sem rua preenchida, o aplicativo não inventa
  distância pelo centro do bairro — pede para digitar a rua. O resultado
  mostra a origem do cálculo ("km da origem").
- **Versão 2.0, tudo junto**, a pedido do Diego: em vez de criar uma
  versão nova a cada ajuste, esta publicação reúne tudo que entrou desde
  a 1.0. A partir daqui, ajustes pequenos entram sem trocar o número da
  versão; só sobe quando o Diego pedir.
- **Câmera ultrawide automática**: o aplicativo abre direto na lente
  aberta (0.6x), que foca a comanda de perto — sem seletor de lente na
  tela.
- **Leitura ao vivo**: é só apontar a câmera para a comanda; quando ele
  reconhece o endereço, vibra, fecha a câmera e preenche tudo sozinho,
  sem tirar foto. Mostra na tela o que está lendo e registra no log o
  motivo quando não consegue ler.
- **Comanda sem código do iFood**: lê comandas de WhatsApp, escritas à
  mão e de outros sistemas, sem exigir localizador — salva na fila,
  calcula km e entra na rota do mesmo jeito.
- **Busca de CEP**: usa o CEP da comanda para completar rua, bairro e
  cidade; o motoboy só confere o número da casa.
- **Sugestões de rua instantâneas**: começou a digitar o nome da rua,
  aparecem sugestões de Maringá e Sarandi na frente, para só tocar e
  completar; depois pula para o campo do número. A base local de ruas se
  atualiza sozinha uma vez por dia.
- **Tela limpa e sessão firme**: sem campos de complemento/observação,
  e atualizar o aplicativo não desloga mais.
- **Km automático, sem botões e sem nome**: ao digitar endereço e
  número (ou selecionar a sugestão de rua), a distância é calculada
  sozinha e aparece no quadrado do km, com o adicional quando houver —
  sem botão de calcular. O campo "Nome do cliente" saiu da tela; só
  endereço e mapa.
- **Campo acima do teclado**: ao tocar para digitar o endereço (ou
  número, bairro, localizador), a tela sobe sozinha e o campo fica
  visível acima do teclado, com espaço para as sugestões de rua; a
  barra inferior de ícones some enquanto o teclado está aberto, em vez
  de subir junto e cobrir o campo.
- **Ícone centralizado**: o texto "confirma aí boy" fica inteiro dentro
  do círculo amarelo, sem cortar o "C" e o "A" nas bordas — no ícone do
  Android e nos ícones da versão web.
- E o que já tinha: fila da saída com melhor rota no Google Maps, km e
  adicional de distância, conta do turno, acompanhamento de chegada que
  abre a confirmação do iFood com o localizador preenchido, conta
  sincronizada por motoboy e atualização automática ao abrir.

## 1.14 — 25/12/2026
- Base de ruas atualizada sozinha, uma vez por dia, a pedido do Diego:
  se surgir rua nova em Maringá ou Sarandi, ela entra nas sugestões sem
  precisar atualizar o aplicativo. Uma rotina diária confere o mapa
  (OpenStreetMap, a mesma fonte das sugestões — o Google Maps não
  permite baixar a base de ruas dele) e só publica base nova se houver
  rua nova ou alterada; o aplicativo, ao abrir, verifica uma vez por
  dia e baixa a base nova em segundo plano, sem travar a digitação.
- A busca online continua como complemento para rua que ainda não
  estiver na base.

## 1.13 — 25/12/2026
- Sugestões de rua na frente: a lista agora flutua sobre a tela, colada
  embaixo do campo da rua, sem empurrar número e bairro para baixo. É só
  tocar na rua para completar automático e pular para o número.
- Busca instantânea: base local com mais de 6 mil ruas de Maringá e
  Sarandi (OpenStreetMap) guardada no aparelho. A sugestão aparece a cada
  letra, a partir de 2 letras, sem esperar a internet e ignorando acentos
  e o "rua/avenida" do começo. A busca online virou só complemento quando
  a base local não acha nada.

## 1.12 — 24/12/2026
- Tela mais limpa, a pedido do Diego: removidos os campos "Complemento
  (apto, bloco, referência)" e "Observação do cliente" da tela de
  conferir/digitar. Ele só usa endereço e mapa; se precisar de
  complemento ou observação, já está na comanda.
- Nada se perde: complemento/observação lidos da comanda continuam
  guardados junto da entrega (sem campo na tela) e entregas já salvas
  seguem válidas na fila, na rota e no cálculo de km.

## 1.11 — 24/12/2026
- Sugestão de rua ao digitar: para comanda escrita à mão que a leitura não
  reconhece, ao começar a digitar o nome da rua aparecem sugestões de ruas
  de Maringá e Sarandi (OpenStreetMap/Nominatim, grátis e sem chave,
  limitado à região). É só tocar na rua certa: preenche rua, bairro e
  cidade e já pula para o campo do número. Só o trecho digitado sai do
  aparelho nessa busca, com cache local; sem internet, digita normalmente.
- Campo de número da casa separado do endereço. A leitura da comanda e a
  busca de CEP já preenchem rua e número separados; ao salvar, calcular km
  e montar a rota no Google Maps, o aplicativo junta tudo de novo
  ("Rua X, 123 - Bairro, Cidade"), então nada muda na rota. Entregas já
  salvas continuam valendo.
- Sessão não cai ao atualizar: falha de internet ao renovar/carregar a
  sessão não desloga mais (só desloga se o servidor recusar a sessão de
  verdade), com novas tentativas automáticas e renovação periódica
  enquanto o aplicativo está aberto.

## 1.10 — 24/12/2026
- Busca de CEP: quase toda comanda impressa tem CEP, e agora o aplicativo
  usa o CEP lido para completar rua, bairro e cidade pela busca gratuita
  ViaCEP (base dos Correios, sem chave). Mesmo se a leitura da rua falhar,
  CEP + número da casa fecham o endereço — o motoboy só confere o número.
  Vale na foto e na leitura ao vivo (CEP reconhecido + número já fecha).
- Detecta CEP com rótulo, com hífen, sem hífen perto da cidade e quebrado
  em linhas ("87035-" / "602"). Localizador do iFood e telefone não são
  confundidos com CEP. Número e complemento são sempre os da comanda; se a
  rua lida divergir muito da rua do CEP, vale a do CEP.
- Na tela aparece o selo "📮 rua/bairro pelo CEP — confira o número da
  casa" quando algo veio da busca. Só o CEP sai do aparelho nessa consulta
  (nada de nome, endereço ou código do cliente), com cache no aparelho;
  sem internet ou CEP não encontrado, segue com o que foi lido, sem travar.

## 1.9 — 24/12/2026
- Reconhece rua em mais formatos de comanda: o log do teste real mostrou o
  OCR lendo bastante texto, mas o reconhecedor não fechava rua e número.
  Agora aceita endereço sem prefixo ("Pioneiro Genir Galli, 294"), prefixo
  com erro de leitura (Ruo, Ruaa, Rva, R. colado, Avda, Avenido), número
  depois de nº/num, número em linha separada antes ou depois do bairro e
  rua com nome de data ("Rua 7 de Setembro, 294"). Telefone, CEP, itens,
  preços e localizador não são confundidos com número da casa.
- Lente ultrawide garantida ao escanear: numa câmera lógica multi-lente, a
  física ultrawide podia ser descartada e abria a principal — que no POCO
  X7 do Diego está ruim/deslocada pela vibração da moto. Agora a ultrawide
  física (focal curta) é sempre a primeira escolha, a tela mostra de forma
  discreta "lente aberta" e o log de erros registra qual lente abriu
  (id, distância focal, zoom) a cada abertura da câmera.
- Log de depuração: quando lê texto mas não fecha o endereço, o log local
  do aparelho guarda as linhas candidatas lidas, para diagnosticar o
  formato real da comanda. Nada disso sobe para servidor.
- Leitura ao vivo mais rápida: recorte da região da moldura guia e frames
  menores (1280px), sem ampliar imagem.

## 1.8 — 24/12/2026
- Leitura ao vivo mais rápida e com retorno na tela: ao apontar a câmera
  para a comanda, agora aparece moldura guia e status sobre a imagem
  ("Procurando endereço…", "Li: Rua X, 123 — confirmando…", "Não consegui
  ler ainda — aproxime a comanda e segure firme"). Se em 15 segundos não
  fechar o endereço, sugere tirar a foto, sem travar.
- Correção da conversão dos frames da câmera: os planos de imagem eram
  montados sem respeitar o espaçamento interno (stride) do aparelho, o que
  podia corromper o frame e impedir a leitura. Frames maiores (1600px),
  foco contínuo e descarte de frame novo enquanto o OCR processa o
  anterior (sem fila acumulada).
- Aceite mais esperto: não exige mais duas leituras idênticas perfeitas —
  o mesmo rua+número visto 2 vezes, ou 1 leitura forte, já preenche;
  nome/bairro/complemento são mesclados do melhor de cada frame.
- Log visível das tentativas: cada frame que não lê entra no log de erros
  com o motivo simples e o tempo do OCR (sem dados de cliente), para
  diagnosticar onde trava.

## 1.7 — 24/12/2026
- Corrige o pedido de atualização repetido: depois de atualizar para a 1.6,
  o app pedia a mesma atualização de novo, em loop. A causa era uma
  constante de versão dessincronizada no código. Agora o aplicativo lê a
  própria versão instalada de verdade (PackageManager) para decidir se há
  atualização — nunca mais pede a mesma versão duas vezes.

## 1.6 — 24/12/2026
- Leitura de comanda sem código do iFood: comandas de WhatsApp e outros
  sistemas, sem localizador, agora preenchem nome, endereço com número,
  bairro, cidade e complemento sozinhos — mesmo com o endereço quebrado em
  várias linhas e CEP no fim. Telefone do cliente não é confundido com
  localizador. Sem código, a entrega salva na fila, calcula o km e entra
  na rota do Google Maps normalmente, confirmando no próprio app.
- Leitura ao vivo: só apontar a câmera para a comanda que o app lê sozinho
  (frames reduzidos do preview, OCR no aparelho a cada ~1,2s) e, ao
  reconhecer o endereço completo de forma estável, vibra, fecha a câmera e
  preenche os campos — sem precisar tirar foto. O botão de tirar foto
  continua como alternativa.

## 1.5 — 24/12/2026
- Removidas as opções de web dentro do aplicativo nativo, a pedido do
  Diego: agora que é aplicativo, não precisa delas. Saíram da tela do app:
  cartão "Instalar no celular" e ajuda de instalação, botão "Escolher foto
  0.6x da galeria", foto da galeria, "Tirar foto com a câmera do celular" e
  a câmera do navegador com seus avisos de lente. Dentro do aplicativo,
  escanear é só pela câmera nativa; a alternativa é digitar na mão.
- Quem abre pelo navegador continua com tudo como antes (instalar, galeria
  e câmera do navegador), para os boys que usam pelo link.

## 1.4 — 24/12/2026
- Câmera nativa com lente ultrawide automática: ao escanear, o app abre a
  câmera dele mesmo (Camera2) e escolhe sozinho a lente mais aberta do
  aparelho (ultrawide 0.6x quando existe, incluindo câmera física de
  conjunto multi-lente e zoom abaixo de 1x). A WebView/navegador só
  enxergava a câmera principal — no POCO X7 do Diego ela está sem foco.
- Sem seletor de lente na tela: só abrir a câmera e tirar a foto, com
  flash e cancelar. A foto continua só no aparelho e segue para a leitura
  (OCR) do mesmo jeito. Se a câmera nativa falhar, volta para a foto da
  galeria com aviso em português.

## 1.3 — 24/12/2026
- Bateria sem restrições em um toque: o Android não deixa ativar sozinho na
  instalação, então na primeira abertura o app oferece liberar pelo diálogo
  oficial do sistema (uma vez só, sem travar o uso). Botão permanente e
  status na tela de automação. Evita o Android fechar o acompanhamento de
  chegada no meio da rota.

## 1.2 — 24/12/2026
- Acompanhamento de chegada: ao tocar em Maps, "Iniciar rota agora" ou
  "Abrir a melhor rota", o app acompanha a localização durante o caminho
  (notificação discreta, com botão Parar). Ao chegar a uns 80 metros do
  cliente, vibra, abre a página oficial do iFood e preenche o localizador
  sozinho — o motoboy só pede o código de 4 dígitos ao cliente.
- Precisa da localização permitida e da automação (acessibilidade) ativada.
  O código do cliente nunca é preenchido nem guardado.

## 1.1 — 24/12/2026
- Ícone do aplicativo bem maior na tela inicial: círculo amarelo ocupando
  quase todo o ícone (adaptive icon com fundo amarelo cheio), escrita preta
  "confirma aí boy" grande e legível.
- Cartão "Instalar no celular" removido dentro do app nativo (já publicado
  na versão web que o app carrega).

## 1.0 — 24/12/2026
- Primeira versão nativa Android (APK fora da Play Store).
- App completo dentro do aplicativo: escanear comandas (iFood, WhatsApp,
  escritas à mão), fila da saída, km automático, rota no Google Maps e
  conta do turno.
- Automação do localizador: ao abrir a página oficial do iFood, toca em
  "Cheguei no local" e preenche os 8 dígitos sozinho (acessibilidade,
  ativada manualmente uma vez). O código de 4 dígitos do cliente nunca é
  preenchido nem guardado.
- Update automático ao abrir, vindo da Cloudflare do Diego
  (version.json + APK), sem repositório público.
- Código-fonte guardado no repositório privado diegovansavis/confirmaiboy.

## 1.3 (versionCode 51) — 25/12/2026
- Novo visual executivo: grafite profundo com amarelo-ouro só na ação,
  cabeçalho escuro com fio dourado, cartões limpos, rótulos em caixa alta,
  números em destaque. Skill de layout criada (layout_apps_diego).
