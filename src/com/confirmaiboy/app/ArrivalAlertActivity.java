package com.confirmaiboy.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.view.View;
import android.widget.TextView;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * Tela de chegada por cima da tela bloqueada (2.12), igual ao AgendaFio:
 * full-screen intent como uma ligação — acorda a tela, mostra o endereço
 * e a voz fica em LOOPING com vibração. Tocar em "Confirmar agora"
 * corta o looping na hora (2.14) e abre o fluxo de confirmação (iFood
 * já com localizador, ou as telas da simulação), sem tocar enquanto o
 * boy digita os 4 dígitos. "Parar o som" é o escape, sem confirmar.
 */
public class ArrivalAlertActivity extends Activity {
    public static final String EXTRA_LOCATOR = "locator";
    public static final String EXTRA_ADDRESS = "address";
    public static final String EXTRA_SIMULATION = "simulation";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_CUSTOMER_NAME = "customer_name";
    public static final String EXTRA_NEIGHBORHOOD = "neighborhood";
    public static final String EXTRA_CITY = "city";
    public static final String EXTRA_DELIVERY_ID = "delivery_id";
    public static final String EXTRA_RESTAURANT_PHONE = "restaurant_phone";
    /** Toque do boy na notificação ("Abrir a simulação" ou no corpo
     *  dela): corta o looping na hora e deixa esta janela na tela.
     *  A abertura automática (full-screen intent na tela bloqueada ou
     *  janela direta da simulação) NÃO traz esta marca, então o
     *  looping continua tocando até ele tocar em algum botão. */
    public static final String EXTRA_SILENCE_ON_OPEN = "silence_on_open";
    /** Retorno automático depois de enviar a mensagem no WhatsApp
     *  (1.17): não refaz a tela, só mostra o retorno e continua
     *  aguardando nesta mesma janela. */
    public static final String EXTRA_WHATSAPP_RETURNED = "whatsapp_returned";
    public static final String EXTRA_WHATSAPP_VERIFY = "whatsapp_verify";
    /** Simulação de rota (1.26): esta janela voltou sozinha por cima
     *  do Google Maps, como se tivesse chegado na parada de teste. */
    public static final String EXTRA_SIMULATION_ROUTE = "simulation_route";
    public static final String EXTRA_ROUTE_STEP = "route_step";

    private ScrollView scrollView;
    private View buttonsAnchor;
    private TextView addressView;
    private TextView simBadge;
    private TextView details;
    private Button confirmButton;
    private Button noAnswerButton;
    private Button verifyButton;
    private Button noCodeButton;
    private Button silenceButton;
    private boolean simulation;
    private boolean simulationRoute;
    private int routeStep;
    private boolean leftForWhatsApp;
    private boolean whatsReturnShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        showOverLockScreen();
        buildUi();
        bind(getIntent());
        handleSilenceOnOpen(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null
                && intent.getBooleanExtra(EXTRA_WHATSAPP_RETURNED, false)
                && intent.getStringExtra(EXTRA_ADDRESS) == null) {
            // Voltou sozinho do WhatsApp: fica na tela de aguardando.
            // No fluxo de verificar o código, NÃO abre a tela do
            // código sozinho — o boy só vai digitar quando o
            // restaurante responder e ele tocar no botão verde.
            showWhatsAppReturned(true,
                    intent.getBooleanExtra(EXTRA_WHATSAPP_VERIFY, false));
            return;
        }
        setIntent(intent);
        bind(intent);
        handleSilenceOnOpen(intent);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (Prefs.getWhatsAppReturn(this) != null) leftForWhatsApp = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Voltou na mão (botão voltar) com a automação desligada ou
        // sem detecção: retorno claro na tela, sem fingir que o app
        // confirmou o envio por dentro do WhatsApp.
        String whatsTarget = Prefs.getWhatsAppReturn(this);
        if (leftForWhatsApp && whatsTarget != null
                && whatsTarget.startsWith("arrival")) {
            Prefs.clearWhatsAppReturn(this);
            showWhatsAppReturned(false,
                    "arrival-verify".equals(whatsTarget));
        }
        leftForWhatsApp = false;
    }

    private void showWhatsAppReturned(boolean automatic, boolean verify) {
        if (details == null) return;
        if (verify) {
            // Aguardando o restaurante responder: aviso curto e
            // botão verde claro para ir digitar o código só quando
            // a resposta chegar. O vermelho continua logo abaixo
            // para o caso de não conseguir.
            whatsReturnShown = true;
            Prefs.addAutoLog(this, automatic
                    ? "voltou sozinho do WhatsApp; aguardando o "
                            + "restaurante responder o código"
                    : "voltou do WhatsApp; aguardando o restaurante "
                            + "responder o código");
            showWaitingForRestaurant(automatic
                    ? "✅ Mensagem enviada no WhatsApp.\n"
                            + "⏳ Aguardando o restaurante responder."
                    : "📲 Voltou do WhatsApp — confira se a mensagem "
                            + "foi enviada.\n"
                            + "⏳ Aguardando o restaurante responder.");
            return;
        }
        if (whatsReturnShown) return;
        whatsReturnShown = true;
        Prefs.addAutoLog(this, automatic
                ? "voltou sozinho do WhatsApp para a tela de chegada"
                : "voltou do WhatsApp para a tela de chegada");
        String current = details.getText() != null
                ? details.getText().toString() : "";
        details.setText(automatic
                ? "✅ Mensagem enviada no WhatsApp — é só aguardar "
                        + "aqui.\n\n" + current
                : "📲 Voltou do WhatsApp — confira se a mensagem "
                        + "foi enviada; é só aguardar aqui.\n\n" + current);
    }

    /** Estado de aguardando o restaurante verificar o código
     *  (1.23): a tela NÃO cai direto na digitação do código. O
     *  botão verde vira o passo seguinte, para quando a resposta
     *  chegar; o dourado reenvia se precisar; o vermelho fecha
     *  tudo se não conseguir. */
    private void showWaitingForRestaurant(String message) {
        if (details != null) details.setText(message);
        if (confirmButton != null) {
            confirmButton.setText(
                    "🔢 Restaurante respondeu — digitar o código");
            confirmButton.setTextSize(19);
        }
        if (verifyButton != null) {
            verifyButton.setText("📲 Enviar de novo para o restaurante");
            verifyButton.setVisibility(View.VISIBLE);
        }
        scrollToButtons();
    }

    /** Toque na notificação com a janela já aberta atrás dela (foi o
     *  que o Diego viu na 1.14: tocou em "Abrir a simulação", nada
     *  aconteceu e o áudio ficou em loop até ele tocar em "Parar o
     *  som"). Agora esse toque corta som, vibração e a própria
     *  notificação na hora, e a janela fica na tela com os botões
     *  respondendo normal. */
    private void handleSilenceOnOpen(Intent in) {
        if (in == null || !in.getBooleanExtra(EXTRA_SILENCE_ON_OPEN, false))
            return;
        in.removeExtra(EXTRA_SILENCE_ON_OPEN);
        ArrivalService.silenceAlert(this);
        Prefs.addAutoLog(this,
                "notificação de chegada tocada; looping cortado, janela na tela");
        if (details != null) {
            String current = details.getText() != null
                    ? details.getText().toString() : "";
            if (!current.startsWith("🔇"))
                details.setText("🔇 Som cortado.\n\n" + current);
        }
    }

    private void showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                    | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    /** Visual executivo do app (1.21): grafite profundo, fio dourado,
     *  cartão limpo com endereço em destaque, uma frase curta e
     *  botões grandes em ordem. A tela já abre rolada para os
     *  botões — nada de textão para ler na porta do cliente. */
    private void buildUi() {
        scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundColor(0xFF0A0A0C);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(20), dp(20), dp(24));
        root.setBackgroundColor(0xFF0A0A0C);

        // Cabeçalho: cartão grafite com fio dourado no topo.
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(dp(20), dp(18), dp(20), dp(20));
        GradientDrawable card = new GradientDrawable();
        card.setColor(0xFF131316);
        card.setCornerRadius(dp(22));
        card.setStroke(dp(1), 0x26FFFFFF);
        header.setBackground(card);

        View thread = new View(this);
        thread.setBackgroundColor(0xFFFFC400);
        LinearLayout.LayoutParams threadLp = new LinearLayout.LayoutParams(
                dp(44), dp(3));
        threadLp.bottomMargin = dp(14);
        header.addView(thread, threadLp);

        TextView eyebrow = new TextView(this);
        eyebrow.setText("CHEGADA");
        eyebrow.setTextColor(0xFFFFC400);
        eyebrow.setTextSize(12);
        eyebrow.setTypeface(Typeface.DEFAULT_BOLD);
        eyebrow.setLetterSpacing(0.22f);
        header.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("Chegou!");
        title.setTextColor(0xFFF7F6F2);
        title.setTextSize(36);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title);

        simBadge = new TextView(this);
        simBadge.setText("🧪 SIMULAÇÃO — entrega de teste");
        simBadge.setTextColor(0xFFFFC400);
        simBadge.setTextSize(14);
        simBadge.setTypeface(Typeface.DEFAULT_BOLD);
        simBadge.setPadding(0, dp(8), 0, 0);
        simBadge.setVisibility(View.GONE);
        header.addView(simBadge);

        addressView = new TextView(this);
        addressView.setTextColor(0xFFF7F6F2);
        addressView.setTextSize(21);
        addressView.setTypeface(Typeface.DEFAULT_BOLD);
        addressView.setPadding(0, dp(12), 0, 0);
        header.addView(addressView);

        details = new TextView(this);
        details.setTextColor(0xFFB9B8B0);
        details.setTextSize(16);
        details.setPadding(0, dp(10), 0, 0);
        header.addView(details);

        root.addView(header, matchWrap(0));

        buttonsAnchor = new View(this);
        root.addView(buttonsAnchor, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(4)));

        confirmButton = bigButton("✅ Confirmar agora", 0xFF1D9E63, Color.WHITE);
        confirmButton.setOnClickListener(v -> openConfirmFlow());
        root.addView(confirmButton, matchWrap(dp(16)));

        // Cliente não atende: um toque abre o WhatsApp do restaurante
        // com tudo da comanda e o relato das tentativas. A tela fica
        // aguardando; a entrega não baixa.
        noAnswerButton = outlineButton(
                "📞 Cheguei, cliente não atende", 0xFFF28C13);
        noAnswerButton.setOnClickListener(v -> openNoAnswerFlow());
        root.addView(noAnswerButton, matchWrap(dp(10)));

        // Passo intermediário (1.12): restaurante verifica com quem
        // pediu e a tela fica aguardando, sem baixar a entrega.
        verifyButton = bigButton(
                "📲 Enviar para o restaurante verificar com o cliente",
                0xFFFFC400, Color.BLACK);
        verifyButton.setTextSize(18);
        verifyButton.setOnClickListener(v -> openVerifyFlow());
        root.addView(verifyButton, matchWrap(dp(10)));

        // Um toque e segue: nada para digitar na chuva/capinha.
        noCodeButton = bigButton("⚠️ Cliente não sabe o código", 0xFFE0382F, Color.WHITE);
        noCodeButton.setTextSize(19);
        noCodeButton.setOnClickListener(v -> openNoCodeFlow());
        root.addView(noCodeButton, matchWrap(dp(10)));

        silenceButton = outlineButton("🔇 Parar o som", 0xFF8B8A82);
        silenceButton.setTextSize(16);
        silenceButton.setMinHeight(dp(54));
        silenceButton.setOnClickListener(v -> {
            if (simulationRoute) {
                // Escape da simulação de rota: cancela o teste e
                // avisa a página, sem tocar na fila real.
                ArrivalService.cancelSimulationRoute(this);
                try {
                    Intent main = new Intent(this, MainActivity.class);
                    main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                    main.putExtra(
                            MainActivity.EXTRA_SIMULATION_ROUTE_CANCELLED, true);
                    startActivity(main);
                } catch (Exception ignored) {}
            } else {
                ArrivalService.stop(this);
            }
            finish();
        });
        root.addView(silenceButton, matchWrap(dp(10)));

        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        setContentView(scrollView);
        scrollToButtons();
    }

    /** Já abre nos botões (pedido do Diego, 1.21): sem rolar na mão
     *  com o celular no suporte. Se tudo couber na tela, não rola. */
    private void scrollToButtons() {
        if (scrollView == null || buttonsAnchor == null) return;
        scrollView.post(() -> {
            int y = buttonsAnchor.getTop();
            if (y > 0) scrollView.scrollTo(0, y);
        });
    }

    private Button bigButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(21);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(dp(18));
        b.setBackground(d);
        b.setMinHeight(dp(72));
        return b;
    }

    /** Botão secundário executivo: grafite com borda colorida fina,
     *  sem cor berrante pintando a tela. */
    private Button outlineButton(String text, int accent) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(0xFFF7F6F2);
        b.setTextSize(19);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xFF19191E);
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), accent);
        b.setBackground(d);
        b.setMinHeight(dp(68));
        return b;
    }

    private LinearLayout.LayoutParams matchWrap(int topMargin) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = topMargin;
        return lp;
    }

    private boolean hasLocator(Intent in) {
        String locator = in != null ? in.getStringExtra(EXTRA_LOCATOR) : null;
        return locator != null && locator.replaceAll("\\D", "").length() == 8;
    }

    private void bind(Intent in) {
        simulation = in != null && in.getBooleanExtra(EXTRA_SIMULATION, false);
        simulationRoute = in != null
                && in.getBooleanExtra(EXTRA_SIMULATION_ROUTE, false);
        routeStep = in != null
                ? Math.max(0, Math.min(1, in.getIntExtra(EXTRA_ROUTE_STEP, 0)))
                : 0;
        whatsReturnShown = false;
        boolean locator = hasLocator(in);
        if (confirmButton != null) {
            confirmButton.setText(simulationRoute
                    ? "✅ Confirmar entrega " + (routeStep + 1) + " de teste"
                    : locator
                    ? "✅ Confirmar agora" : "✅ Entreguei — confirmar");
            confirmButton.setTextSize(simulationRoute ? 20 : 21);
        }
        if (silenceButton != null) {
            silenceButton.setText(simulationRoute
                    ? "Cancelar simulação" : "🔇 Parar o som");
        }
        if (noAnswerButton != null) {
            noAnswerButton.setVisibility(simulationRoute
                    ? View.GONE : View.VISIBLE);
            noAnswerButton.setText(locator
                    ? "📞 Cheguei, cliente não atende"
                    : "📞 Não consegui falar com o cliente");
        }
        if (verifyButton != null) {
            verifyButton.setText(
                    "📲 Enviar para o restaurante verificar com o cliente");
            verifyButton.setVisibility(locator && !simulationRoute
                    ? android.view.View.VISIBLE : android.view.View.GONE);
        }
        if (noCodeButton != null) {
            noCodeButton.setVisibility(locator && !simulationRoute
                    ? android.view.View.VISIBLE : android.view.View.GONE);
        }
        String address = in != null ? in.getStringExtra(EXTRA_ADDRESS) : null;
        if (simBadge != null) {
            simBadge.setText(simulationRoute
                    ? "🧪 SIMULAÇÃO DE ROTA — entrega " + (routeStep + 1)
                            + " de 2"
                    : "🧪 SIMULAÇÃO — entrega de teste");
            simBadge.setVisibility(simulation ? View.VISIBLE : View.GONE);
        }
        if (addressView != null)
            addressView.setText(address != null && !address.trim().isEmpty()
                    ? address.trim() : "Endereço da entrega");
        details.setText(simulationRoute
                ? (routeStep == 0
                        ? "Você “chegou” na primeira parada de teste. "
                                + "Confirme aqui: o Google Maps reabre "
                                + "sozinho para a segunda parada."
                        : "Você “chegou” na última parada de teste. "
                                + "Confirme aqui: a rota encerra sem "
                                + "reabrir o Google Maps.")
                : locator
                ? "Localizador já preenchido — só digitar os 4 dígitos "
                        + "do cliente. Ao tocar em qualquer botão, o "
                        + "som corta na hora."
                : "Entregou? Confirme e siga para a próxima. Ao tocar "
                        + "em qualquer botão, o som corta na hora.");
        scrollToButtons();
    }

    /** Mesmo fluxo do botão verde da fila (ou telas falsas na simulação).
     *  O looping corta NA HORA ao tocar (2.14), antes de abrir o fluxo. */
    private void openConfirmFlow() {
        ArrivalService.silenceAlert(this);
        Intent in = getIntent();
        try {
            if (simulationRoute) {
                Intent main = new Intent(this, MainActivity.class);
                main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                main.putExtra(MainActivity.EXTRA_SIMULATION_ROUTE_STEP,
                        routeStep);
                startActivity(main);
            } else if (simulation && hasLocator(in)) {
                Intent sim = new Intent(this, SimulationActivity.class);
                sim.putExtra(SimulationActivity.EXTRA_LOCATOR,
                        in.getStringExtra(EXTRA_LOCATOR));
                sim.putExtra(SimulationActivity.EXTRA_CODE,
                        in.getStringExtra(EXTRA_CODE));
                startActivity(sim);
            } else if (simulation) {
                Intent main = new Intent(this, MainActivity.class);
                main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                main.putExtra(
                        MainActivity.EXTRA_SIMULATION_NO_LOCATOR_CONFIRMED, true);
                startActivity(main);
            } else if (!hasLocator(in)) {
                Intent main = new Intent(this, MainActivity.class);
                main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                main.putExtra(MainActivity.EXTRA_CONFIRM_DELIVERY_ID,
                        in.getStringExtra(EXTRA_DELIVERY_ID));
                startActivity(main);
            } else {
                Intent confirm = new Intent(this, ConfirmActivity.class);
                confirm.putExtra(ConfirmActivity.EXTRA_LOCATOR,
                        in.getStringExtra(EXTRA_LOCATOR));
                startActivity(confirm);
            }
        } catch (Exception ignored) {
        }
        finish();
    }

    private String extra(Intent in, String key) {
        String v = in != null ? in.getStringExtra(key) : null;
        return v != null ? v.trim() : "";
    }

    private String cleanAddress(Intent in) {
        String address = extra(in, EXTRA_ADDRESS);
        String neighborhood = extra(in, EXTRA_NEIGHBORHOOD);
        if (!neighborhood.isEmpty() && address.endsWith(" — " + neighborhood)) {
            address = address.substring(
                    0, address.length() - neighborhood.length() - 3).trim();
        }
        return address;
    }

    private void openWhatsApp(String msg) {
        openWhatsApp(msg, "arrival");
    }

    private void openWhatsApp(String msg, String target) {
        // Esta tela fica aguardando: ao tocar em enviar no WhatsApp,
        // a automação traz o app de volta sozinho (1.17) para esta
        // mesma janela — inclusive no fluxo de verificar o código,
        // que continua aguardando a resposta do restaurante (1.23).
        Prefs.setWhatsAppReturn(this, target);
        whatsReturnShown = false;
        try {
            String phone = extra(getIntent(), EXTRA_RESTAURANT_PHONE)
                    .replaceAll("\\D", "");
            if (phone.length() == 10 || phone.length() == 11) phone = "55" + phone;
            String text = URLEncoder.encode(msg, "UTF-8");
            String url = phone.length() >= 12
                    ? "https://wa.me/" + phone + "?text=" + text
                    : "https://api.whatsapp.com/send?text=" + text;
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (UnsupportedEncodingException | RuntimeException ignored) {
        }
    }

    private String deliveryDetails(Intent in) {
        StringBuilder sb = new StringBuilder();
        String name = extra(in, EXTRA_CUSTOMER_NAME);
        String address = cleanAddress(in);
        String neighborhood = extra(in, EXTRA_NEIGHBORHOOD);
        String city = extra(in, EXTRA_CITY);
        String locator = extra(in, EXTRA_LOCATOR);
        if (!name.isEmpty()) sb.append("Cliente: ").append(name).append("\n");
        if (!address.isEmpty()) sb.append("Endereço: ").append(address).append("\n");
        if (!neighborhood.isEmpty()) sb.append("Bairro: ").append(neighborhood).append("\n");
        if (!city.isEmpty()) sb.append("Cidade: ").append(city).append("\n");
        if (hasLocator(in)) sb.append("Localizador: ").append(locator).append("\n");
        return sb.toString();
    }

    /** Cliente não atende: corta o looping, abre o WhatsApp do
     *  restaurante com tudo da comanda e o relato das tentativas, e
     *  FICA nesta tela aguardando — não baixa a entrega nem trava a
     *  rota. Vale com e sem localizador. */
    private void openNoAnswerFlow() {
        ArrivalService.silenceAlert(this);
        Intent in = getIntent();
        String msg = (simulation
                ? "🧪 TESTE da simulação — não é entrega real.\n" : "")
                + "Olá! Sou o motoboy e já cheguei no cliente, mas ele "
                + "não atende nem saiu para receber o pedido.\n"
                + "Já liguei para ele, buzinei várias vezes, toquei a "
                + "campainha e chamei no interfone, mas ninguém atendeu.\n"
                + deliveryDetails(in)
                + (hasLocator(in)
                        ? "Vocês conseguem tentar falar com o cliente pelo "
                                + "chat do iFood para ele sair para receber? "
                                + "Estou aguardando aqui. Obrigado!"
                        : "Vocês conseguem tentar falar com o cliente pelo "
                                + "contato que tiverem para ele sair para "
                                + "receber? Estou aguardando aqui. Obrigado!");
        details.setText("⏳ Aguardando o restaurante falar com o "
                + "cliente. Se ele sair, confirme normal no botão "
                + "verde.");
        openWhatsApp(msg);
        // Sem finish(): a tela de chegada continua aguardando.
    }

    /** Botão dourado: corta o looping, abre o WhatsApp com a
     *  mensagem pronta e FICA nesta tela aguardando — não baixa a
     *  entrega nem cai direto na tela do código. Quando o
     *  restaurante responder, o botão verde leva para digitar. */
    private void openVerifyFlow() {
        ArrivalService.silenceAlert(this);
        Intent in = getIntent();
        String msg = (simulation
                ? "🧪 TESTE da simulação — não é entrega real.\n" : "")
                + "Olá! Sou o motoboy e estou no cliente, mas ele não sabe "
                + "o código de confirmação do iFood. Vocês conseguem "
                + "verificar com quem fez o pedido e me passar o código? "
                + "Estou aguardando aqui para confirmar a entrega.\n"
                + deliveryDetails(in)
                + "Assim que conseguirem o código, me mandem aqui que eu "
                + "confirmo na hora. Obrigado!";
        showWaitingForRestaurant(
                "⏳ Aguardando o restaurante responder.");
        openWhatsApp(msg, "arrival-verify");
        // Sem finish(): a tela de chegada continua aguardando.
    }

    /** Cliente não sabe o código: corta o looping, volta ao app e a
     *  página baixa a entrega como sem código, mirando na próxima.
     *  Na simulação baixa só a entrega de teste. */
    private void openNoCodeFlow() {
        ArrivalService.silenceAlert(this);
        try {
            Intent main = new Intent(this, MainActivity.class);
            main.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            main.putExtra(simulation
                            ? MainActivity.EXTRA_SIMULATION_NO_CODE
                            : MainActivity.EXTRA_NO_CODE_LOCATOR,
                    getIntent().getStringExtra(EXTRA_LOCATOR));
            startActivity(main);
        } catch (Exception ignored) {
        }
        finish();
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
