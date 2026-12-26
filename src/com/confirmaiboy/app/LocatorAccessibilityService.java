package com.confirmaiboy.app;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Automação do confirmador oficial do iFood.
 *
 * Com o serviço ativado nas Configurações de Acessibilidade e um
 * localizador pendente guardado pelo app, ele:
 *   1. toca em "Cheguei no local" (clique de acessibilidade e, se a
 *      página não responder, toque de verdade nas coordenadas do botão);
 *   2. preenche os 8 dígitos (8 caixinhas ou campo único), conferindo
 *      o resultado e tentando de novo se a tela ainda estiver carregando;
 *   3. limpa o localizador pendente para não repetir.
 *
 * A verificação roda por eventos E por uma ronda curta (a cada 800 ms
 * enquanto o localizador acabou de ser guardado ou a tela do iFood
 * está aberta): antes era só por evento, e se o evento chegasse com a
 * página ainda carregando — ou o clique não pegasse — nada tentava de
 * novo e o motoboy ficava parado na tela "Cheguei no local".
 *
 * NUNCA preenche nem lê o código de 4 dígitos do cliente — esse o motoboy
 * digita. Depois que ele confirma, o serviço reconhece a tela de sucesso
 * do iFood, baixa a entrega da fila (via página), fecha o confirmador e
 * volta ao ConfirmAí já acompanhando a próxima entrega com localizador.
 */
public class LocatorAccessibilityService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean checkScheduled = false;
    private String currentLocator = null;
    private long lastIfoodSeenAt = 0;
    private long lastArriveClickAt = 0;
    private int arriveAttempts = 0;
    private int fillAttempts = 0;
    private String lastLog = "";
    // Verificação do envio no WhatsApp (1.19/1.20): o toque na
    // setinha sozinho NÃO basta para voltar — na 1.18 a janela
    // voltou e a mensagem continuou no campo. Só volta depois de
    // conferir que o campo de mensagem esvaziou e o botão de
    // enviar sumiu (virou microfone). Na 1.19 a dica "Mensagem"
    // do campo vazio podia vir como texto (sem isShowingHintText),
    // então o campo era lido como "com texto" para sempre: a
    // mensagem ia, o app não voltava e ainda avisava errado.
    // Na 1.20 a dica conta como campo vazio, um sinal sozinho
    // persistente (campo vazio OU botão ausente, 3 rondas) também
    // confirma, e a transição texto→vazio é vigiada mesmo se o
    // clique na setinha não for detectado. Sem certeza, não volta
    // sozinho: o boy envia e volta na mão, sem perder nada.
    private boolean whatsVerifying = false;
    private String whatsVerifyTarget = null;
    private long whatsSendClickedAt = 0;
    private int whatsEmptyChecks = 0;
    private int whatsSingleChecks = 0;
    private String whatsSeenTarget = null;
    private boolean whatsSawText = false;
    private boolean whatsWatchScheduled = false;

    private final Runnable checkRunnable = new Runnable() {
        @Override public void run() {
            checkScheduled = false;
            check();
        }
    };

    @Override
    protected void onServiceConnected() {
        log("serviço de automação ligado");
        scheduleCheck(500);
        // Ligou a chave vindo do tutorial: volta sozinho para ele,
        // já com o item verdinho e o próximo destacado.
        if (TutorialActivity.consumeAwaitingAutomation(this)) {
            try {
                Intent i = new Intent(this, TutorialActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(i);
            } catch (Exception ignored) {}
        }
    }

    /** Apps que disparam evento de acessibilidade sem parar e nunca
     *  são alvo da automação (1.33, bateria): o Maps redesenha a tela
     *  a navegação inteira e cada evento acordava este serviço. O
     *  confirmador do iFood abre no navegador e o retorno é no
     *  WhatsApp — nenhum dos dois está nesta lista. */
    private boolean isIgnoredPackage(CharSequence pkg) {
        if (pkg == null) return false;
        String p = pkg.toString();
        return p.equals(getPackageName())
                || p.equals("com.google.android.apps.maps")
                || p.equals("com.waze")
                || p.equals("com.android.systemui");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (isIgnoredPackage(event.getPackageName())) return;
        // Retorno do WhatsApp: só enquanto uma tela do app ficou
        // aguardando a mensagem pronta (janela de 3 min) e só no
        // WhatsApp. O toque na setinha de enviar apenas começa a
        // conferência (1.19): o app só volta sozinho depois que o
        // campo de mensagem esvaziar de verdade. Nenhum texto da
        // conversa é guardado ou registrado — só se o campo está
        // vazio ou não. Enquanto estiver no WhatsApp aguardando,
        // a ronda do iFood também não roda aqui.
        String whatsTarget = Prefs.getWhatsAppReturn(this);
        if (whatsTarget != null && !whatsVerifying) scheduleWhatsWatch();
        if (whatsTarget != null
                && isWhatsAppPackage(event.getPackageName())) {
            if (!whatsTarget.equals(whatsSeenTarget)) {
                whatsSeenTarget = whatsTarget;
                whatsSawText = false;
            }
            if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED
                    && isWhatsAppSendButton(event)
                    && !whatsVerifying) {
                whatsSawText = true;
                startWhatsVerify(whatsTarget);
            } else if (!whatsVerifying) {
                // Vigia a transição campo com texto → campo vazio +
                // microfone, mesmo se o clique na setinha escapar
                // da detecção (id/descrição diferentes).
                scheduleWhatsWatch();
            }
            return;
        }
        if (whatsTarget == null) {
            whatsSeenTarget = null;
            whatsSawText = false;
        }
        if (Prefs.getPendingLocator(this) == null
                && Prefs.getAwaitingLocator(this) == null) return;
        scheduleCheck(250);
    }

    private boolean isWhatsAppPackage(CharSequence pkg) {
        if (pkg == null) return false;
        String p = pkg.toString();
        return p.equals("com.whatsapp") || p.equals("com.whatsapp.w4b");
    }

    /** Botão de enviar do WhatsApp: pelo id da view ou pela
     *  descrição ("Enviar"/"Send"). Não lê texto da conversa. */
    private boolean isWhatsAppSendButton(AccessibilityEvent event) {
        // 1.29: o toque pode cair no ícone filho do botão (sem id
        // nem descrição próprios). Sobe pelos pais e também olha a
        // descrição do próprio evento antes de desistir.
        CharSequence evDesc = event.getContentDescription();
        if (evDesc != null && isSendDescription(evDesc.toString()))
            return true;
        AccessibilityNodeInfo src = event.getSource();
        try {
            AccessibilityNodeInfo n = src;
            for (int depth = 0; n != null && depth < 6; depth++) {
                String id = n.getViewIdResourceName();
                if (id != null && (id.endsWith("/send")
                        || id.endsWith("/send_button"))) return true;
                CharSequence desc = n.getContentDescription();
                if (desc != null && isSendDescription(desc.toString()))
                    return true;
                AccessibilityNodeInfo parent = n.getParent();
                if (n != src) n.recycle();
                n = parent;
            }
            if (n != null && n != src) n.recycle();
        } catch (Exception ignored) {
        } finally {
            if (src != null) src.recycle();
        }
        return false;
    }

    private boolean isSendDescription(String desc) {
        String d = desc.trim().toLowerCase();
        return d.equals("enviar") || d.equals("send")
                || d.startsWith("enviar ") || d.startsWith("send ");
    }

    private void startWhatsVerify(String target) {
        whatsVerifying = true;
        whatsVerifyTarget = target;
        whatsSendClickedAt = System.currentTimeMillis();
        whatsEmptyChecks = 0;
        whatsSingleChecks = 0;
        log("toque em enviar no WhatsApp; conferindo se a "
                + "mensagem saiu do campo antes de voltar");
        handler.postDelayed(this::verifyWhatsAppSent, 400);
    }

    private void scheduleWhatsWatch() {
        if (whatsWatchScheduled) return;
        whatsWatchScheduled = true;
        handler.postDelayed(() -> {
            whatsWatchScheduled = false;
            watchWhatsComposer();
        }, 900);
    }

    /** Sem clique detectado: se o campo estava com a mensagem
     *  pronta e esvaziou (botão de enviar sumiu, microfone de
     *  volta), a mensagem foi enviada — começa a mesma
     *  conferência do clique para voltar ao app. */
    private void watchWhatsComposer() {
        String target = Prefs.getWhatsAppReturn(this);
        if (target == null || whatsVerifying) return;
        if (!target.equals(whatsSeenTarget)) {
            whatsSeenTarget = target;
            whatsSawText = false;
        }
        if (isWhatsAppInFront()) {
            int composer = whatsComposerState();
            boolean sendVisible = whatsSendButtonVisible();
            if (composer == 0 && sendVisible) {
                whatsSawText = true;
            } else if (whatsSawText && composer == 1 && !sendVisible) {
                log("campo do WhatsApp esvaziou sem clique detectado; "
                        + "conferindo antes de voltar");
                startWhatsVerify(target);
                return;
            }
        }
        // 1.29: ronda contínua enquanto a tela aguarda (janela de
        // 3 min do alvo). Antes a vigia só rodava quando chegava
        // evento de acessibilidade; se o evento do envio escapasse
        // ou a leitura inicial viesse incerta (teclado aberto), a
        // transição texto→vazio nunca era vista e o app não
        // voltava sozinho — foi o que o Diego viu às 15:03 na
        // simulação com localizador, voltando na mão.
        scheduleWhatsWatch();
    }

    /**
     * Confere se a mensagem realmente saiu do campo do WhatsApp.
     *
     * Critério principal, em duas rondas seguidas (~350 ms entre
     * elas) e pelo menos 900 ms depois do toque: campo de
     * mensagem vazio E botão de enviar ausente (no WhatsApp ele
     * vira microfone quando não há texto). Um sinal sozinho
     * persistente também confirma em 3 rondas (campo vazio com o
     * microfone reusando o id do enviar, ou botão ausente com a
     * dica do campo lida como texto — o erro da 1.19). Se o texto
     * continuar no campo COM o botão de enviar visível, ou não
     * der para ter certeza em 8 s, NÃO volta sozinho — a mensagem
     * fica onde está, o boy toca em enviar de novo ou volta na
     * mão. O aviso "ainda está no campo" só aparece nesse caso
     * certo, nunca com o campo vazio/microfone de volta. O alvo
     * continua guardado, então um novo toque recomeça a
     * conferência.
     */
    private void verifyWhatsAppSent() {
        if (!whatsVerifying) return;
        String target = whatsVerifyTarget;
        long elapsed = System.currentTimeMillis() - whatsSendClickedAt;
        // Alvo cancelado/expirado ou trocado: não volta por cima.
        if (target == null || !target.equals(Prefs.getWhatsAppReturn(this))) {
            whatsVerifying = false;
            whatsVerifyTarget = null;
            return;
        }
        int composer = whatsComposerState(); // 1 vazio, 0 com texto, -1 incerto
        boolean sendVisible = whatsSendButtonVisible();
        boolean bothSignals = composer == 1 && !sendVisible;
        boolean singleSignal = composer == 1 || !sendVisible;
        if (bothSignals) {
            whatsEmptyChecks++;
            whatsSingleChecks++;
        } else if (singleSignal && composer != -1) {
            whatsEmptyChecks = 0;
            whatsSingleChecks++;
        } else {
            whatsEmptyChecks = 0;
            whatsSingleChecks = 0;
        }
        if ((whatsEmptyChecks >= 2 && elapsed >= 900)
                || (whatsSingleChecks >= 3 && elapsed >= 1400)) {
            whatsVerifying = false;
            whatsVerifyTarget = null;
            whatsSawText = false;
            Prefs.clearWhatsAppReturn(this);
            log("mensagem enviada no WhatsApp (campo="
                    + (composer == 1 ? "vazio" : "dica")
                    + ", botão enviar="
                    + (sendVisible ? "visível" : "ausente")
                    + "); voltando para a tela aguardando");
            returnFromWhatsApp(target);
            return;
        }
        if (elapsed < 8000) {
            handler.postDelayed(this::verifyWhatsAppSent, 350);
            return;
        }
        whatsVerifying = false;
        whatsVerifyTarget = null;
        scheduleWhatsWatch();
        if (composer == 0 && sendVisible) {
            // Certeza de que NÃO enviou: texto no campo e setinha
            // visível. Só aqui o aviso faz sentido.
            log("mensagem ainda no campo do WhatsApp; não voltei "
                    + "sozinho para não perder o envio");
            Toast.makeText(this, "⚠️ A mensagem ainda está no campo "
                    + "do WhatsApp. Toque em enviar de novo.",
                    Toast.LENGTH_LONG).show();
        } else if (isWhatsAppInFront() && singleSignal) {
            // Campo vazio ou microfone de volta: enviou, mesmo que
            // as rondas tenham falhado no meio. Volta sem aviso
            // falso.
            whatsSawText = false;
            Prefs.clearWhatsAppReturn(this);
            log("mensagem enviada no WhatsApp (conferência final: "
                    + "campo=" + composer + ", botão enviar="
                    + (sendVisible ? "visível" : "ausente")
                    + "); voltando para a tela aguardando");
            returnFromWhatsApp(target);
        } else {
            log("não consegui confirmar o envio no WhatsApp; "
                    + "não voltei sozinho");
            if (isWhatsAppInFront()) {
                Toast.makeText(this, "⚠️ Não consegui confirmar o "
                        + "envio. Confira a mensagem e volte ao app.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private boolean isWhatsAppInFront() {
        AccessibilityNodeInfo root = whatsAppRoot();
        if (root == null) return false;
        root.recycle();
        return true;
    }

    /** Raiz da janela do WhatsApp (1.29). getRootInActiveWindow()
     *  devolve a janela ATIVA, que com o teclado aberto é o
     *  teclado — não o WhatsApp. Aí o campo era lido como
     *  "incerto" para sempre, a vigia nunca marcava que viu a
     *  mensagem pronta e a conferência do envio nunca confirmava:
     *  a mensagem ia e o app não voltava sozinho. Agora procura a
     *  janela do WhatsApp entre as janelas interativas (a flag
     *  flagRetrieveInteractiveWindows já estava ligada), com a
     *  janela ativa como reserva. Quem chama recicla a raiz. */
    private AccessibilityNodeInfo whatsAppRoot() {
        try {
            List<AccessibilityWindowInfo> windows = getWindows();
            if (windows != null) {
                AccessibilityNodeInfo found = null;
                for (AccessibilityWindowInfo w : windows) {
                    if (w == null) continue;
                    AccessibilityNodeInfo root = w.getRoot();
                    if (found == null && root != null
                            && isWhatsAppPackage(root.getPackageName())) {
                        found = root;
                    } else if (root != null) {
                        root.recycle();
                    }
                    w.recycle();
                }
                if (found != null) return found;
            }
        } catch (Exception ignored) {
        }
        AccessibilityNodeInfo active = getRootInActiveWindow();
        if (active != null && isWhatsAppPackage(active.getPackageName()))
            return active;
        if (active != null) active.recycle();
        return null;
    }

    /**
     * Estado do campo de mensagem do WhatsApp (id .../entry):
     * 1 = vazio, 0 = com texto, -1 = não achei/não é o WhatsApp
     * (incerto). Vazio inclui a dica do campo ("Mensagem"): o
     * WhatsApp pode entregar a dica como texto sem marcar
     * isShowingHintText — era o erro da 1.19, campo vazio lido
     * como "com texto" e o app nunca voltando. Só o
     * vazio/não-vazio importa; o conteúdo nunca é guardado,
     * registrado ou enviado para lugar nenhum.
     */
    private int whatsComposerState() {
        AccessibilityNodeInfo root = whatsAppRoot();
        if (root == null) return -1;
        try {
            int[] state = {-1};
            int[] bestBottom = {-1};
            findWhatsComposer(root, state, bestBottom, 0);
            return state[0];
        } finally {
            root.recycle();
        }
    }

    private void findWhatsComposer(AccessibilityNodeInfo node,
                                   int[] state, int[] bestBottom,
                                   int depth) {
        if (node == null || depth > 40) return;
        String id = node.getViewIdResourceName();
        if (id != null && id.endsWith("/entry") && node.isEditable()
                && node.isVisibleToUser()) {
            Rect bounds = new Rect();
            node.getBoundsInScreen(bounds);
            // O campo de mensagem é o de baixo da tela; se houver
            // outro /entry (busca etc.), vale o mais embaixo.
            if (bounds.bottom >= bestBottom[0]) {
                bestBottom[0] = bounds.bottom;
                state[0] = isComposerEmpty(node) ? 1 : 0;
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                findWhatsComposer(child, state, bestBottom, depth + 1);
                child.recycle();
            }
        }
    }

    private boolean isComposerEmpty(AccessibilityNodeInfo node) {
        if (node.isShowingHintText()) return true;
        CharSequence text = node.getText();
        if (text == null || text.toString().trim().isEmpty()) return true;
        String t = text.toString().trim();
        CharSequence hint = node.getHintText();
        if (hint != null && t.equals(hint.toString().trim())) return true;
        // Dicas conhecidas do campo, quando vêm como texto puro.
        // Se o boy digitar só isso, o botão de enviar continua
        // visível e o critério completo não confirma envio.
        String lower = t.toLowerCase();
        return lower.equals("mensagem") || lower.equals("message")
                || lower.equals("escreva uma mensagem")
                || lower.equals("digite uma mensagem");
    }

    /** Botão de enviar ainda visível? Depois de enviar, ele some
     *  e volta o microfone. O microfone pode reusar o id do
     *  enviar: descrição de voz/áudio/microfone NÃO é enviar.
     *  Incerto (sem janela/WhatsApp) conta como visível, para
     *  nunca confirmar envio sem certeza. */
    private boolean whatsSendButtonVisible() {
        AccessibilityNodeInfo root = whatsAppRoot();
        if (root == null) return true;
        try {
            boolean[] visible = {false};
            findWhatsSendButton(root, visible, 0);
            return visible[0];
        } finally {
            root.recycle();
        }
    }

    private void findWhatsSendButton(AccessibilityNodeInfo node,
                                     boolean[] visible, int depth) {
        if (node == null || depth > 40 || visible[0]) return;
        if (node.isVisibleToUser()) {
            String id = node.getViewIdResourceName();
            boolean sendId = id != null && (id.endsWith("/send")
                    || id.endsWith("/send_button"));
            CharSequence desc = node.getContentDescription();
            String d = desc == null ? ""
                    : desc.toString().trim().toLowerCase();
            boolean voiceDesc = d.contains("voz") || d.contains("áudio")
                    || d.contains("audio") || d.contains("voice")
                    || d.contains("microfone") || d.contains("gravar");
            boolean sendDesc = d.equals("enviar") || d.equals("send")
                    || d.startsWith("enviar ") || d.startsWith("send ");
            if (!voiceDesc && (sendId || sendDesc)) {
                visible[0] = true;
                return;
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                findWhatsSendButton(child, visible, depth + 1);
                child.recycle();
            }
            if (visible[0]) return;
        }
    }

    /** Traz de volta a tela que ficou aguardando o WhatsApp. */
    private void returnFromWhatsApp(String target) {
        try {
            Intent i;
            if (target != null && target.startsWith("arrival")) {
                i = new Intent(this, ArrivalAlertActivity.class);
                i.putExtra(ArrivalAlertActivity.EXTRA_WHATSAPP_RETURNED, true);
                // Verificando código ou não atende: volta para a
                // janela de chegada aguardando (1.23). A tela do
                // código só abre quando o boy tocar no botão verde,
                // depois que o restaurante responder.
                i.putExtra(ArrivalAlertActivity.EXTRA_WHATSAPP_VERIFY,
                        "arrival-verify".equals(target));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            } else if (target != null && target.startsWith("simulation")) {
                i = new Intent(this, SimulationActivity.class);
                i.putExtra(SimulationActivity.EXTRA_WHATSAPP_RETURNED, true);
                i.putExtra(SimulationActivity.EXTRA_WHATSAPP_VERIFY,
                        "simulation-verify".equals(target));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            } else {
                i = new Intent(this, MainActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            }
            startActivity(i);
        } catch (Exception e) {
            log("não consegui voltar sozinho do WhatsApp; voltar na mão");
        }
    }

    @Override
    public void onInterrupt() {}

    private void scheduleCheck(long delayMs) {
        if (checkScheduled) return;
        checkScheduled = true;
        handler.postDelayed(checkRunnable, delayMs);
    }

    private void check() {
        String locator = Prefs.getPendingLocator(this);
        String awaiting = Prefs.getAwaitingLocator(this);
        if (locator == null && awaiting == null) {
            currentLocator = null;
            return;
        }
        long now = System.currentTimeMillis();
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            scheduleCheck(800);
            return;
        }
        try {
            // Nunca agir nas telas do próprio app — em especial a
            // SIMULAÇÃO, que imita os textos do confirmador ("Cheguei
            // no local", "Entrega confirmada!") e não pode baixar
            // entrega real da fila nem receber clique/preenchimento.
            CharSequence pkg = root.getPackageName();
            if (pkg != null && pkg.toString().equals(getPackageName())) return;
            String allText = collectText(root).toLowerCase();
            if (allText.contains("simulação — não é o ifood")
                    || allText.contains("simulacao — nao e o ifood")) return;
            boolean ifoodPage = allText.contains("entrega própria")
                    || allText.contains("entrega propria")
                    || allText.contains("cheguei no local")
                    || allText.contains("localizador do pedido")
                    || allText.contains("código localizador")
                    || allText.contains("codigo localizador")
                    || allText.contains("você chegou no local")
                    || isSuccessText(allText);
            if (!ifoodPage) {
                long age = Prefs.pendingLocatorAgeMs(this);
                if (locator != null && age >= 0 && age < 3L * 60 * 1000) scheduleCheck(800);
                return;
            }
            lastIfoodSeenAt = now;

            // 0) Confirmação concluída: só reconhece sucesso DEPOIS de ter
            //    visto a tela do código do cliente (nunca lê os 4 dígitos).
            if (awaiting != null && Prefs.awaitingSawCodeScreen(this)
                    && isSuccessText(allText)) {
                onConfirmed(root, awaiting);
                return;
            }

            if (locator == null) {
                // Localizador já preenchido: só vigia a tela do código do
                // cliente e a conclusão, sem tocar em nada.
                List<AccessibilityNodeInfo> fields = new ArrayList<>();
                collectEditable(root, fields);
                if (fields.size() == 4) Prefs.markAwaitingSawCodeScreen(this);
                for (AccessibilityNodeInfo f : fields) f.recycle();
                scheduleCheck(1000);
                return;
            }

            if (!locator.equals(currentLocator)) {
                currentLocator = locator;
                arriveAttempts = 0;
                fillAttempts = 0;
                lastArriveClickAt = 0;
            }
            long age = Prefs.pendingLocatorAgeMs(this);
            boolean fresh = age >= 0 && age < 3L * 60 * 1000;
            boolean ifoodRecently = now - lastIfoodSeenAt < 90_000;
            if (!fresh && !ifoodRecently) return; // eventos futuros reativam

            // 1) Botão "Cheguei no local" ainda na tela: toca nele.
            AccessibilityNodeInfo arrive = findByText(root, "cheguei no local");
            if (arrive != null) {
                if (now - lastArriveClickAt >= 1500 && arriveAttempts < 6) {
                    arriveAttempts++;
                    lastArriveClickAt = now;
                    boolean clicked = false;
                    if (arriveAttempts == 1) {
                        clicked = clickNode(arrive);
                        log("viu a tela do iFood; clique em Cheguei no local: "
                                + (clicked ? "aceito" : "recusado"));
                    }
                    if (!clicked) {
                        clicked = tapNode(arrive);
                        log("toque direto no botão Cheguei no local (tentativa "
                                + arriveAttempts + "): " + (clicked ? "enviado" : "falhou"));
                    }
                }
                scheduleCheck(800);
                return;
            }

            // 2) Campos editáveis (ordenados como aparecem na tela).
            List<AccessibilityNodeInfo> fields = new ArrayList<>();
            collectEditable(root, fields);
            sortByScreenPosition(fields);
            if (fields.size() == 4) {
                // Tela do código de 4 dígitos do cliente: nunca mexe.
                // Marca que viu a tela para reconhecer a conclusão depois.
                Prefs.markAwaitingSawCodeScreen(this);
                log("tela do código do cliente — aguardando o boy confirmar");
                Prefs.clearPendingLocator(this);
                currentLocator = null;
                scheduleCheck(1000);
                return;
            }
            if (fields.isEmpty() || (fields.size() > 1 && fields.size() < 8)) {
                if (fillAttempts < 12) scheduleCheck(800);
                return;
            }
            if (fillAttempts >= 12) {
                log("não conseguiu preencher após várias tentativas (campos="
                        + fields.size() + ")");
                return;
            }
            fillAttempts++;

            boolean allSet = true;
            if (fields.size() >= 8) {
                for (int i = 0; i < 8; i++) {
                    String digit = String.valueOf(locator.charAt(i));
                    CharSequence cur = fields.get(i).getText();
                    if (cur != null && digit.equals(cur.toString().trim())) continue;
                    if (!setText(fields.get(i), digit)) allSet = false;
                }
            } else { // campo único
                CharSequence cur = fields.get(0).getText();
                if (cur == null || !locator.equals(cur.toString().replaceAll("\\D", ""))) {
                    if (!setText(fields.get(0), locator)) {
                        // Plano B: colar (o localizador já vai na área
                        // de transferência quando o botão verde é tocado).
                        copyToClipboard(locator);
                        fields.get(0).performAction(AccessibilityNodeInfo.ACTION_FOCUS);
                        allSet = fields.get(0).performAction(
                                AccessibilityNodeInfo.ACTION_PASTE);
                    }
                }
            }
            for (AccessibilityNodeInfo f : fields) f.recycle();

            if (allSet) {
                log("localizador preenchido automaticamente");
                Prefs.clearPendingLocator(this);
                currentLocator = null;
                Toast.makeText(this, "✅ Localizador preenchido — só falta o código do cliente",
                        Toast.LENGTH_LONG).show();
                scheduleCheck(1000); // segue vigiando a conclusão
            } else {
                log("preenchimento parcial (tentativa " + fillAttempts + "), tentando de novo");
                scheduleCheck(900);
            }
        } finally {
            root.recycle();
        }
    }

    /** Frases de conclusão do confirmador (texto já em minúsculas). */
    private boolean isSuccessText(String allText) {
        return allText.contains("entrega confirmada")
                || allText.contains("pedido confirmado")
                || allText.contains("confirmação concluída")
                || allText.contains("confirmacao concluida")
                || allText.contains("confirmação realizada")
                || allText.contains("confirmacao realizada")
                || allText.contains("entrega finalizada")
                || allText.contains("pedido entregue")
                || allText.contains("confirmado com sucesso")
                || allText.contains("confirmação feita")
                || allText.contains("código confirmado")
                || allText.contains("codigo confirmado");
    }

    /** Boy confirmou: baixa da fila, fecha o confirmador e volta ao app. */
    private void onConfirmed(AccessibilityNodeInfo root, String locator) {
        Prefs.clearAwaiting(this);
        Prefs.clearPendingLocator(this);
        currentLocator = null;
        ArrivalService.stop(this);
        log("confirmação concluída no iFood; baixando da fila e voltando ao app");
        Toast.makeText(this, "✅ Entrega confirmada — baixada da fila",
                Toast.LENGTH_LONG).show();
        // Fecha a tela do confirmador se houver botão óbvio; senão, só
        // traz o ConfirmAí para a frente (nada fica em aberto/loop).
        boolean closed = false;
        for (String label : new String[]{"fechar", "concluir", "entendi"}) {
            AccessibilityNodeInfo btn = findByText(root, label);
            if (btn != null && clickNode(btn)) { closed = true; break; }
        }
        final String confirmedLocator = locator;
        handler.postDelayed(() -> {
            Intent i = new Intent(this, MainActivity.class);
            i.putExtra(MainActivity.EXTRA_CONFIRMED_LOCATOR, confirmedLocator);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            try { startActivity(i); } catch (Exception ignored) {}
        }, closed ? 600 : 150);
    }

    private void log(String msg) {
        if (msg.equals(lastLog)) return;
        lastLog = msg;
        Prefs.addAutoLog(this, msg);
    }

    private void copyToClipboard(String text) {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("localizador", text));
        } catch (Exception ignored) {
        }
    }

    private String collectText(AccessibilityNodeInfo node) {
        StringBuilder sb = new StringBuilder();
        collectText(node, sb, 0);
        return sb.toString();
    }

    private void collectText(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 40) return;
        CharSequence t = node.getText();
        if (t != null) sb.append(t).append('\n');
        CharSequence d = node.getContentDescription();
        if (d != null) sb.append(d).append('\n');
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                collectText(child, sb, depth + 1);
                child.recycle();
            }
        }
    }

    private AccessibilityNodeInfo findByText(AccessibilityNodeInfo node, String needleLower) {
        if (node == null) return null;
        CharSequence t = node.getText();
        if (t != null && t.toString().toLowerCase().contains(needleLower)) return node;
        CharSequence d = node.getContentDescription();
        if (d != null && d.toString().toLowerCase().contains(needleLower)) return node;
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                AccessibilityNodeInfo found = findByText(child, needleLower);
                if (found != null) return found;
                child.recycle();
            }
        }
        return null;
    }

    private boolean clickNode(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo n = node;
        while (n != null) {
            if (n.isClickable() && n.isEnabled()) {
                return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            n = n.getParent();
        }
        return false;
    }

    /** Toque de verdade no centro do botão (quando o clique não pega). */
    private boolean tapNode(AccessibilityNodeInfo node) {
        Rect bounds = new Rect();
        AccessibilityNodeInfo n = node;
        // Sobe até um ancestral com tamanho de botão, se o texto for pequeno.
        while (n != null) {
            n.getBoundsInScreen(bounds);
            if (bounds.width() > 200 && bounds.height() > 60) break;
            AccessibilityNodeInfo parent = n.getParent();
            if (parent == null) break;
            n = parent;
        }
        if (bounds.isEmpty()) return false;
        Path path = new Path();
        path.moveTo(bounds.centerX(), bounds.centerY());
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 70))
                .build();
        return dispatchGesture(gesture, null, null);
    }

    private void collectEditable(AccessibilityNodeInfo node, List<AccessibilityNodeInfo> out) {
        if (node == null) return;
        if (node.isEditable() && node.isVisibleToUser()) {
            out.add(AccessibilityNodeInfo.obtain(node));
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                collectEditable(child, out);
                child.recycle();
            }
        }
    }

    private void sortByScreenPosition(List<AccessibilityNodeInfo> fields) {
        Collections.sort(fields, new Comparator<AccessibilityNodeInfo>() {
            @Override public int compare(AccessibilityNodeInfo a, AccessibilityNodeInfo b) {
                Rect ra = new Rect(); a.getBoundsInScreen(ra);
                Rect rb = new Rect(); b.getBoundsInScreen(rb);
                if (Math.abs(ra.top - rb.top) > 20) return ra.top - rb.top;
                return ra.left - rb.left;
            }
        });
    }

    private boolean setText(AccessibilityNodeInfo node, String text) {
        node.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }
}
