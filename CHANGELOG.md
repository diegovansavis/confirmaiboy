# Histórico de versões — ConfirmAí, Boy!

## 1.34 — 26/12/2026
- Tutorial melhorado: cada botão LIGAR leva direto ao lugar certo de ativar,
  sem telas intermediárias. Notificações, câmera e localização pelo popup
  direto; bateria pelo diálogo direto; Preencher localizador primeiro abre as
  informações do app com instrução curta para Permitir configurações
  restritas nos três pontinhos, depois direto na página de Acessibilidade.
  Quando a acessibilidade é ligada, o serviço reabre o tutorial sozinho com
  o item ✅ verdinho e o próximo destacado. Nos itens em que o Android não
  deixa voltar sozinho, ao retornar o tutorial reconhece na hora e avança.

## 1.33 — 26/12/2026
- Tutorial de primeira abertura com 5 itens (notificações, câmera, localização,
  automação de acessibilidade, bateria sem restrição), um item por vez com ✅
  verde e avanço automático ao voltar das configurações. Visual executivo:
  botões em formato pílula, caixinhas arredondadas, cada item num cartãozinho
  arredondado, conteúdo centralizado. Testado no WSA.

As alterações são descritas aqui e no GitHub. Até a 1.14, cada ajuste
ganhava uma versão nova; a partir da 2.0 (25/12/2026), a pedido do
Diego, ajustes pequenos entram sem trocar o número da versão — só sobe
quando ele pedir.

## 2.0 — 25/12/2026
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
