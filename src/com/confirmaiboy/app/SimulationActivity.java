package com.confirmaiboy.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

/**
 * SIMULAÇÃO do confirmador (2.10): telas falsas imitando o fluxo
 * "Cheguei no local → localizador → código de 4 dígitos → sucesso",
 * para o motoboy ver o ciclo automático inteiro sem tocar no iFood
 * de verdade nem em entrega real. Localizador e código são de teste,
 * gerados na hora; nada aqui confirma entrega nenhuma.
 */
public class SimulationActivity extends Activity {
    public static final String EXTRA_LOCATOR = "sim_locator";
    public static final String EXTRA_CODE = "sim_code";
    public static final String EXTRA_WHATSAPP_RETURNED = "whatsapp_returned";
    public static final String EXTRA_WHATSAPP_VERIFY = "whatsapp_verify";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private LinearLayout root;
    private String locator = "";
    private String code = "";
    private boolean finished = false;
    private TextView statusView;
    private boolean leftForWhatsApp;
    private boolean waitingForRestaurant;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Confirmar tocado: corta o looping na hora (2.14).
        ArrivalService.silenceAlert(this);
        if (getIntent() != null) {
            String l = getIntent().getStringExtra(EXTRA_LOCATOR);
            String c = getIntent().getStringExtra(EXTRA_CODE);
            if (l != null) locator = l.replaceAll("\\D", "");
            if (c != null) code = c.replaceAll("\\D", "");
        }
        if (locator.length() != 8) locator = "12345678";
        if (code.length() != 4) code = "1234";

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(0xFF0A0A0C);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0A0A0C);
        root.setPadding(dp(20), dp(20), dp(20), dp(24));
        scroll.addView(root);
        setContentView(scroll);
        showArrived();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null
                && intent.getBooleanExtra(EXTRA_WHATSAPP_RETURNED, false)) {
            showWhatsAppReturned(true, waitingForRestaurant
                    || intent.getBooleanExtra(EXTRA_WHATSAPP_VERIFY, false));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (Prefs.getWhatsAppReturn(this) != null) leftForWhatsApp = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        String whatsTarget = Prefs.getWhatsAppReturn(this);
        if (leftForWhatsApp && whatsTarget != null
                && whatsTarget.startsWith("simulation")) {
            Prefs.clearWhatsAppReturn(this);
            showWhatsAppReturned(false, waitingForRestaurant
                    || "simulation-verify".equals(whatsTarget));
        }
        leftForWhatsApp = false;
    }

    private void showWhatsAppReturned(boolean automatic, boolean verify) {
        Prefs.addAutoLog(this, verify
                ? (automatic
                        ? "voltou sozinho do WhatsApp; simulação "
                                + "aguardando o restaurante responder"
                        : "voltou do WhatsApp; simulação aguardando "
                                + "o restaurante responder")
                : (automatic
                        ? "voltou sozinho do WhatsApp para a simulação"
                        : "voltou do WhatsApp para a simulação"));
        if (verify && !waitingForRestaurant) showWaitingForRestaurant();
        if (statusView != null) {
            statusView.setTextColor(0xFF7BD88F);
            statusView.setText(verify
                    ? (automatic
                            ? "✅ Mensagem enviada no WhatsApp.\n"
                                    + "⏳ Aguardando o restaurante responder."
                            : "📲 Voltou do WhatsApp — confira se a "
                                    + "mensagem foi enviada.\n"
                                    + "⏳ Aguardando o restaurante responder.")
                    : (automatic
                            ? "✅ Mensagem enviada — aguardando aqui. "
                                    + "Digite o código quando responder."
                            : "📲 Voltou do WhatsApp — confira o envio "
                                    + "e aguarde aqui."));
        }
    }

    /** Tela de aguardando o restaurante verificar o código
     *  (1.23), separada da tela do código: voltando do WhatsApp o
     *  boy continua aqui, sem cair direto na digitação. Quando a
     *  resposta chegar, o botão verde leva para digitar; se não
     *  conseguir, o vermelho fecha tudo. */
    private void showWaitingForRestaurant() {
        if (finished) return;
        handler.removeCallbacksAndMessages(null);
        waitingForRestaurant = true;
        root.removeAllViews();
        banner();
        title("⏳ Aguardando o restaurante", 32);
        body("A mensagem foi para o restaurante verificar com quem "
                + "pediu. É só aguardar aqui.");
        statusView = body("⏳ Aguardando o restaurante responder.");
        statusView.setTextColor(0xFF7BD88F);
        Button typeCode = bigButton(
                "🔢 Restaurante respondeu — digitar o código",
                0xFF1D9E63, Color.WHITE);
        typeCode.setTextSize(19);
        typeCode.setOnClickListener(v -> {
            waitingForRestaurant = false;
            showCode();
        });
        Button resend = bigButton(
                "📲 Enviar de novo para o restaurante",
                0xFFFFC400, Color.BLACK);
        resend.setTextSize(18);
        resend.setOnClickListener(v -> askRestaurantVerify());
        Button noCode = bigButton("⚠️ Cliente não sabe o código",
                0xFFE0382F, Color.WHITE);
        noCode.setOnClickListener(v -> showNoCode());
        exitButton();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /** Visual executivo do app (1.22), igual à tela de chegada:
     *  grafite profundo, fio dourado, cartão limpo, uma frase curta
     *  e botões grandes em ordem. Selo claro de simulação em toda
     *  tela: nunca é o iFood de verdade. */
    private void banner() {
        View thread = new View(this);
        thread.setBackgroundColor(0xFFFFC400);
        LinearLayout.LayoutParams threadLp = new LinearLayout.LayoutParams(
                dp(44), dp(3));
        threadLp.bottomMargin = dp(14);
        root.addView(thread, threadLp);

        TextView b = new TextView(this);
        b.setText("🧪 SIMULAÇÃO — NÃO É O IFOOD DE VERDADE");
        b.setTextColor(0xFFFFC400);
        b.setTextSize(12);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setLetterSpacing(0.14f);
        b.setPadding(0, 0, 0, dp(10));
        root.addView(b);
    }

    private TextView title(String text, float size) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFF7F6F2);
        t.setTextSize(size);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(4), 0, dp(4));
        root.addView(t);
        return t;
    }

    private TextView body(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextColor(0xFFB9B8B0);
        t.setTextSize(16);
        t.setPadding(0, dp(6), 0, dp(14));
        root.addView(t);
        return t;
    }

    /** Cartão grafite com borda fina, para código/localizador. */
    private GradientDrawable cardBg(int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xFF131316);
        d.setCornerRadius(dp(22));
        d.setStroke(dp(1), stroke);
        return d;
    }

    private Button bigButton(String text, int bg, int fg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setTextSize(20);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(dp(18));
        b.setBackground(d);
        b.setMinHeight(dp(72));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(10), 0, 0);
        b.setLayoutParams(lp);
        root.addView(b);
        return b;
    }

    /** Botão secundário executivo: grafite com borda colorida fina. */
    private Button outlineButton(String text, int accent) {
        Button b = bigButton(text, 0xFF19191E, 0xFFF7F6F2);
        GradientDrawable d = new GradientDrawable();
        d.setColor(0xFF19191E);
        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), accent);
        b.setBackground(d);
        b.setMinHeight(dp(68));
        return b;
    }

    private void exitButton() {
        Button exit = outlineButton("Sair da simulação", 0xFF8B8A82);
        exit.setTextSize(16);
        exit.setMinHeight(dp(54));
        exit.setOnClickListener(v -> {
            finished = true;
            handler.removeCallbacksAndMessages(null);
            ArrivalService.stop(this); // sair para o looping
            finish();
        });
    }

    /** Tela 1: igual à inicial do confirmador; toca sozinha. */
    private void showArrived() {
        root.removeAllViews();
        banner();
        title("Você chegou no local de entrega?", 32);
        body("Olha só: o app toca no botão sozinho…");
        Button arrived = bigButton("✅ Cheguei no local", 0xFF1D9E63, Color.WHITE);
        arrived.setOnClickListener(v -> showLocator());
        exitButton();
        handler.postDelayed(() -> {
            if (!finished) showLocator();
        }, 1400);
    }

    /** Tela 2: localizador já preenchido sozinho; continua sozinha. */
    private void showLocator() {
        if (finished) return;
        handler.removeCallbacksAndMessages(null);
        root.removeAllViews();
        banner();
        title("Código localizador", 32);
        body("Preenchido sozinho pelo ConfirmAí, Boy! "
                + "Você não digitou nada aqui.");
        TextView field = title(locator, 40);
        field.setGravity(Gravity.CENTER);
        field.setLetterSpacing(0.18f);
        field.setBackground(cardBg(0xFF1D9E63));
        field.setPadding(dp(12), dp(20), dp(12), dp(20));
        Button next = bigButton("Continuar", 0xFF1D9E63, Color.WHITE);
        next.setOnClickListener(v -> showCode());
        exitButton();
        handler.postDelayed(() -> {
            if (!finished) showCode();
        }, 1600);
    }

    /** Tela 3: a única parte do boy — digitar os 4 dígitos de teste. */
    private void showCode() {
        if (finished) return;
        waitingForRestaurant = false;
        handler.removeCallbacksAndMessages(null);
        root.removeAllViews();
        banner();
        title("Código do cliente", 32);
        body("Agora é com você, igual na entrega real.");
        TextView testCode = title("Código de teste:  " + code, 26);
        testCode.setTextColor(0xFFFFC400);
        testCode.setGravity(Gravity.CENTER);
        testCode.setLetterSpacing(0.08f);
        testCode.setBackground(cardBg(0x26FFFFFF));
        testCode.setPadding(dp(12), dp(16), dp(12), dp(16));
        LinearLayout.LayoutParams codeLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        codeLp.setMargins(0, dp(2), 0, dp(14));
        testCode.setLayoutParams(codeLp);
        EditText input = new EditText(this);
        input.setHint("4 dígitos");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        input.setTextSize(40);
        input.setTypeface(Typeface.DEFAULT_BOLD);
        input.setLetterSpacing(0.3f);
        input.setGravity(Gravity.CENTER);
        input.setTextColor(0xFFF7F6F2);
        input.setHintTextColor(0xFF8B8A82);
        input.setBackground(cardBg(0xFFFFC400));
        input.setPadding(dp(12), dp(18), dp(12), dp(18));
        root.addView(input);
        TextView error = body("");
        statusView = error;
        Button confirm = bigButton("✅ Confirmar entrega", 0xFF1D9E63, Color.WHITE);
        Runnable check = () -> {
            String typed = input.getText().toString().replaceAll("\\D", "");
            if (typed.equals(code)) {
                showSuccess();
            } else {
                error.setTextColor(0xFFFF8A80);
                error.setText("Código de teste errado. É o " + code + " 😉");
                input.setText("");
            }
        };
        confirm.setOnClickListener(v -> check.run());
        input.setOnEditorActionListener((v, actionId, event) -> {
            check.run();
            return true;
        });
        Button noAnswer = outlineButton(
                "📞 Cheguei, cliente não atende", 0xFFF28C13);
        noAnswer.setTextSize(19);
        noAnswer.setOnClickListener(v -> askCustomerNoAnswer(error));
        // Passo intermediário (1.12): pede para o restaurante verificar
        // com quem pediu e FICA AGUARDANDO nesta tela, sem baixar o
        // teste. Só se não conseguir é que o botão vermelho fecha tudo.
        Button verify = bigButton(
                "📲 Enviar para o restaurante verificar com o cliente",
                0xFFFFC400, Color.BLACK);
        verify.setTextSize(18);
        verify.setOnClickListener(v -> askRestaurantVerify());
        Button noCode = bigButton("⚠️ Cliente não sabe o código", 0xFFE0382F, Color.WHITE);
        noCode.setOnClickListener(v -> showNoCode());
        exitButton();
        input.requestFocus();
    }

    /** Cliente não atende na simulação: abre o WhatsApp com a mensagem
     *  pronta marcada como TESTE e continua aguardando aqui, sem
     *  baixar a entrega de teste. */
    private void askCustomerNoAnswer(TextView status) {
        String msg = "🧪 TESTE da simulação — não é entrega real.\n"
                + "Olá! Sou o motoboy e já cheguei no cliente, mas ele "
                + "não atende nem saiu para receber o pedido.\n"
                + "Já liguei para ele, buzinei várias vezes, toquei a "
                + "campainha e chamei no interfone, mas ninguém atendeu.\n"
                + "Cliente: Cliente da Simulação\n"
                + "Endereço: Rua da Simulação, 123 - Maringá, PR\n"
                + "Bairro: Centro\n"
                + "Cidade: Maringá, PR\n"
                + "Localizador: " + locator + "\n"
                + "Vocês conseguem tentar falar com o cliente pelo chat "
                + "do iFood para ele sair para receber? Estou aguardando "
                + "aqui. Obrigado!";
        status.setTextColor(0xFF7BD88F);
        status.setText("⏳ Aguardando o restaurante falar com o cliente. "
                + "Se ele sair, confirme normal.");
        Prefs.setWhatsAppReturn(this, "simulation-noanswer");
        try {
            String url = "https://api.whatsapp.com/send?text="
                    + URLEncoder.encode(msg, "UTF-8");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (UnsupportedEncodingException | RuntimeException e) {
            Toast.makeText(this, "Não consegui abrir o WhatsApp.",
                    Toast.LENGTH_LONG).show();
        }
    }

    /** Botão dourado: abre o WhatsApp com a mensagem pronta (marcada
     *  como TESTE) e vai para a tela de aguardando — não baixa a
     *  entrega de teste nem volta direto para digitar o código.
     *  Quando o restaurante responder, o botão verde da tela de
     *  aguardando leva para a digitação. */
    private void askRestaurantVerify() {
        String msg = "🧪 TESTE da simulação — não é entrega real.\n"
                + "Olá! Sou o motoboy e estou no cliente, mas ele não sabe "
                + "o código de confirmação do iFood. Vocês conseguem "
                + "verificar com quem fez o pedido e me passar o código? "
                + "Estou aguardando aqui para confirmar a entrega.\n"
                + "Endereço: Rua da Simulação, 123\n"
                + "Localizador: " + locator + "\n"
                + "Assim que conseguirem o código, me mandem aqui que eu "
                + "confirmo na hora. Obrigado!";
        showWaitingForRestaurant();
        Prefs.setWhatsAppReturn(this, "simulation-verify");
        try {
            String url = "https://api.whatsapp.com/send?text="
                    + URLEncoder.encode(msg, "UTF-8");
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (UnsupportedEncodingException | RuntimeException e) {
            Toast.makeText(this, "Não consegui abrir o WhatsApp.",
                    Toast.LENGTH_LONG).show();
        }
    }

    /** Sem código na simulação: baixa só o teste e volta ao app,
     *  que abre o WhatsApp com aviso marcado como TESTE. */
    private void showNoCode() {
        if (finished) return;
        finished = true;
        ArrivalService.stop(this);
        handler.removeCallbacksAndMessages(null);
        root.removeAllViews();
        banner();
        title("⚠️ Sem código do cliente", 30);
        body("A entrega de teste baixou sem confirmar no iFood. "
                + "Voltando ao app…");
        handler.postDelayed(() -> {
            Intent back = new Intent(this, MainActivity.class);
            back.putExtra(MainActivity.EXTRA_SIMULATION_NO_CODE, locator);
            back.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(back);
            finish();
        }, 1400);
    }

    /** Tela 4: sucesso; fecha sozinha e baixa a entrega de teste. */
    private void showSuccess() {
        if (finished) return;
        finished = true;
        ArrivalService.stop(this); // segurança: looping já cortou ao confirmar
        handler.removeCallbacksAndMessages(null);
        root.removeAllViews();
        banner();
        title("✅ Entrega confirmada!", 30);
        body("Viu? Você só digitou os 4 dígitos. "
                + "Voltando ao ConfirmAí…");
        handler.postDelayed(() -> {
            Toast.makeText(this,
                    "🧪 Simulação concluída! Entrega de teste baixada.",
                    Toast.LENGTH_LONG).show();
            Intent back = new Intent(this, MainActivity.class);
            back.putExtra(MainActivity.EXTRA_SIMULATION_CONFIRMED, locator);
            back.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(back);
            finish();
        }, 1800);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
