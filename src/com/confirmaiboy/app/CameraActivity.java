package com.confirmaiboy.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.ImageFormat;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.graphics.YuvImage;
import android.util.Base64;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.TotalCaptureResult;
import android.hardware.camera2.params.OutputConfiguration;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.media.Image;
import android.media.ImageReader;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Range;
import android.util.Size;
import android.view.Gravity;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Câmera nativa para fotografar a comanda.
 *
 * A WebView do Android só expõe a câmera principal (no POCO X7 do Diego ela
 * está sem foco). Aqui, via Camera2, enumeramos TODAS as câmeras traseiras —
 * incluindo as físicas de uma câmera lógica multi-lente — e escolhemos
 * incluindo as físicas de uma câmera lógica multi-lente. Se o aparelho tem
 * principal (1x) e ultrawide (0.6x) acessíveis, mostra um seletor discreto
 * 0,6x / 1x igual ao app de câmera nativo; o padrão é a principal (1x) e a
 * escolha fica lembrada no aparelho (no POCO do Diego, cuja principal está
 * sem foco, ele deixa em 0,6x). Sem as duas lentes, sem seletor. Se a lente
 * escolhida falhar, cai para a outra. A foto fica só no aparelho e volta
 * para a página do app.
 */
public class CameraActivity extends Activity implements TextureView.SurfaceTextureListener {
    public static final String EXTRA_PHOTO_PATH = "photo_path";
    public static final String EXTRA_ERROR = "error";
    public static final String EXTRA_CANCELLED = "cancelled";

    /** Um jeito de abrir a câmera, em ordem de preferência. */
    private static class Plan {
        String openId;       // câmera para abrir (lógica ou física avulsa)
        String physicalId;   // física dentro da lógica (null se não for o caso)
        float zoom;          // zoom ratio pedido (0 = não mexer)
        float focal;         // distância focal da lente (mm)
        boolean ultrawide;   // lente aberta (0.6x) — a boa no POCO do Diego
        boolean small;       // streams menores (alguns aparelhos só aceitam assim na física)
        boolean verifyWide;  // conferir no resultado se entregou ultrawide de verdade
        boolean speculative; // id auxiliar não listado (Xiaomi esconde as aux)
        String fallbackCharsId; // características p/ tamanhos se o id não responder
        boolean flash;
        String label;
    }

    private TextureView preview;
    private TextView snapBtn;
    private TextView flashBtn;
    private View snapRing;
    private TextView hint;
    private TextView status;
    private HandlerThread thread;
    private Handler handler;
    private CameraDevice camera;
    private CameraCaptureSession session;
    private ImageReader reader;
    private CaptureRequest.Builder previewBuilder;
    private List<Plan> plans = new ArrayList<>();
    private List<Plan> widePlans = new ArrayList<>();
    private List<Plan> mainPlans = new ArrayList<>();
    private List<Plan> zoom2Plans = new ArrayList<>();
    private boolean hasBothLenses = false;
    private int lensMode = 1;    // pedido: 0=0,6x, 1=1x, 2=2x
    private int actualMode = 1;  // lente que abriu de verdade
    private TextView lensWideBtn;
    private TextView lensMainBtn;
    private TextView lensZoomBtn;
    private int planIndex = -1;
    private Plan plan;
    private Size previewSize;
    private Size jpegSize;
    private int sensorOrientation = 90;
    private android.graphics.Rect activeArray;
    private boolean torchOn = false;
    private boolean capturing = false;
    private boolean finished = false;
    // Leitura ao vivo: frames reduzidos do preview vão para a página (OCR
    // local) a cada ~1,2s; ao reconhecer endereço estável, ela manda fechar.
    public static CameraActivity instance;
    private ImageReader liveReader;
    private long lastLiveMs = 0;
    private int loggedPlanIndex = -1;
    private int verifiedPlanIndex = -1;
    private long verifyStartMs = 0;
    private String diagLog = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        try {
            buildPlans();
        } catch (Exception e) {
            fail("Não consegui listar as câmeras deste aparelho.");
            return;
        }
        if (plans.isEmpty()) {
            fail("Este aparelho não mostrou nenhuma câmera traseira.");
            return;
        }
        buildUi();
        thread = new HandlerThread("camera");
        thread.start();
        handler = new Handler(thread.getLooper());
        if (MainActivity.instance != null && !diagLog.isEmpty())
            MainActivity.instance.logToPage("camera-diagnostico", diagLog);
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable pill(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private GradientDrawable circle(int color, int strokeColor, float strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        if (strokeDp > 0) d.setStroke(dp(strokeDp), strokeColor);
        return d;
    }

    /** Botão redondo discreto (cancelar / flash), estilo app de câmera. */
    private TextView roundButton(String icon, String label) {
        TextView b = new TextView(this);
        b.setText(icon);
        b.setTextColor(Color.WHITE);
        b.setTextSize(24);
        b.setGravity(Gravity.CENTER);
        b.setContentDescription(label);
        b.setBackground(circle(0x59000000, 0x66FFFFFF, 1.2f));
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(58)));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        preview = new TextureView(this);
        preview.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        preview.setSurfaceTextureListener(this);
        root.addView(preview);

        // Véu escuro suave no topo e embaixo para os textos lerem bem.
        View topShade = new View(this);
        GradientDrawable topGrad = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xB3000000, 0x00000000});
        topShade.setBackground(topGrad);
        FrameLayout.LayoutParams topLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(150));
        topLp.gravity = Gravity.TOP;
        root.addView(topShade, topLp);

        View bottomShade = new View(this);
        GradientDrawable botGrad = new GradientDrawable(
                GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0xCC000000, 0x00000000});
        bottomShade.setBackground(botGrad);
        FrameLayout.LayoutParams botLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(240));
        botLp.gravity = Gravity.BOTTOM;
        root.addView(bottomShade, botLp);

        hint = new TextView(this);
        hint.setText("Aponte para a comanda — leio sozinho 📷");
        hint.setTextColor(Color.WHITE);
        hint.setTextSize(16.5f);
        hint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(dp(20), dp(14), dp(20), dp(14));
        hint.setBackground(pill(0x59000000, 999));
        FrameLayout.LayoutParams hintLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        hintLp.setMargins(dp(16), dp(20), dp(16), 0);
        root.addView(hint, hintLp);

        // Moldura guia refinada, com cantos arredondados.
        View frame = new View(this);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.TRANSPARENT);
        gd.setStroke(dp(2.5f), 0xFFFFC400);
        gd.setCornerRadius(dp(28));
        frame.setBackground(gd);
        FrameLayout.LayoutParams frameLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        frameLp.setMargins(dp(20), dp(96), dp(20), hasBothLenses ? dp(228) : dp(196));
        root.addView(frame, frameLp);

        // Status da leitura ao vivo: pílula elegante acima dos botões.
        status = new TextView(this);
        status.setText("Procurando endereço… enquadre a comanda na moldura");
        status.setTextColor(Color.BLACK);
        status.setTextSize(15.5f);
        status.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(20), dp(12), dp(20), dp(12));
        status.setBackground(pill(0xF2FFC400, 999));
        status.setElevation(dp(8));
        FrameLayout.LayoutParams statusLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        statusLp.setMargins(dp(18), 0, dp(18), hasBothLenses ? dp(176) : dp(132));
        root.addView(status, statusLp);

        // Seletor de lente igual ao app nativo do POCO: pílula escura
        // "0.6 | 1x | 2" logo acima dos botões, lente ativa em amarelo.
        // Aparece sempre que há câmera traseira: em aparelho como o POCO X7
        // a ultrawide não é anunciada ao Camera2 (sem física listada e zoom
        // começando em 1x), então esconder o seletor pela detecção deixava o
        // Diego sem como trocar. Se a 0,6x não abrir, cai na principal e o
        // seletor mostra a lente real.
        if (hasBothLenses) {
            LinearLayout lensBar = new LinearLayout(this);
            lensBar.setOrientation(LinearLayout.HORIZONTAL);
            lensBar.setGravity(Gravity.CENTER);
            lensBar.setPadding(dp(6), dp(5), dp(6), dp(5));
            GradientDrawable lensBg = pill(0xCC1A1A1A, 999);
            lensBg.setStroke(dp(1), 0x66FFFFFF);
            lensBar.setBackground(lensBg);
            lensBar.setElevation(dp(14));
            FrameLayout.LayoutParams lensLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lensLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            lensLp.setMargins(0, 0, 0, dp(124));
            lensWideBtn = lensButton("0.6", "Lente aberta 0,6x");
            lensWideBtn.setOnClickListener(v -> switchLens(0));
            lensMainBtn = lensButton("1x", "Lente principal 1x");
            lensMainBtn.setOnClickListener(v -> switchLens(1));
            lensZoomBtn = lensButton("2", "Zoom 2x");
            lensZoomBtn.setOnClickListener(v -> switchLens(2));
            lensBar.addView(lensWideBtn);
            lensBar.addView(lensMainBtn);
            lensBar.addView(lensZoomBtn);
            root.addView(lensBar, lensLp);
            refreshLensButtons(lensMode);
        }

        // Barra inferior: cancelar (redondo) · tirar foto (círculo grande) · flash (redondo).
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(dp(28), 0, dp(28), dp(30));
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM;
        root.addView(bar, barLp);

        LinearLayout left = new LinearLayout(this);
        left.setGravity(Gravity.CENTER);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView cancelBtn = roundButton("✕", "Cancelar");
        cancelBtn.setOnClickListener(v -> cancel());
        left.addView(cancelBtn);
        bar.addView(left);

        // Botão de tirar foto: anel branco + miolo amarelo, como câmera de verdade.
        FrameLayout snapWrap = new FrameLayout(this);
        snapWrap.setLayoutParams(new LinearLayout.LayoutParams(dp(88), dp(88)));
        snapRing = new View(this);
        snapRing.setBackground(circle(Color.TRANSPARENT, Color.WHITE, 4f));
        snapWrap.addView(snapRing, new FrameLayout.LayoutParams(dp(88), dp(88)));
        snapBtn = new TextView(this);
        snapBtn.setText("📸");
        snapBtn.setTextSize(30);
        snapBtn.setGravity(Gravity.CENTER);
        snapBtn.setContentDescription("Tirar foto");
        snapBtn.setBackground(circle(0xFFFFC400, 0, 0));
        snapBtn.setElevation(dp(10));
        snapBtn.setClickable(true);
        snapBtn.setFocusable(true);
        FrameLayout.LayoutParams snapLp = new FrameLayout.LayoutParams(dp(70), dp(70));
        snapLp.gravity = Gravity.CENTER;
        snapWrap.addView(snapBtn, snapLp);
        snapBtn.setOnClickListener(v -> capture());
        bar.addView(snapWrap);

        LinearLayout right = new LinearLayout(this);
        right.setGravity(Gravity.CENTER);
        right.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        flashBtn = roundButton("⚡", "Flash");
        flashBtn.setOnClickListener(v -> toggleTorch());
        right.addView(flashBtn);
        bar.addView(right);

        setContentView(root);
    }

    private TextView lensButton(String text, String label) {
        TextView b = new TextView(this);
        b.setText(text);
        b.setTextSize(15);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setContentDescription(label);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(42)));
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private void refreshLensButtons(int mode) {
        TextView[] btns = {lensWideBtn, lensMainBtn, lensZoomBtn};
        for (int i = 0; i < btns.length; i++) {
            if (btns[i] == null) continue;
            boolean active = i == mode;
            btns[i].setBackground(active ? pill(0xFFFFC400, 999) : null);
            btns[i].setTextColor(active ? Color.BLACK : Color.WHITE);
        }
    }

    /** Troca 0,6x / 1x / 2x sem sair da tela; a escolha fica lembrada. */
    private void switchLens(int mode) {
        if (finished || capturing) return;
        if (mode == lensMode && mode == actualMode && camera != null) return;
        lensMode = mode;
        Prefs.setLensMode(this, mode);
        refreshLensButtons(mode);
        if (status != null) status.setText(mode == 0
                ? "Lente aberta 0,6x — procurando endereço…"
                : mode == 2 ? "Zoom 2x — procurando endereço…"
                : "Lente principal 1x — procurando endereço…");
        plans = orderedPlans();
        planIndex = -1;
        loggedPlanIndex = -1;
        verifiedPlanIndex = -1;
        lastLiveMs = 0;
        tryNextPlan();
    }

    private List<Plan> orderedPlans() {
        List<Plan> out = new ArrayList<>();
        if (lensMode == 0) { out.addAll(widePlans); out.addAll(mainPlans); }
        else if (lensMode == 2) { out.addAll(zoom2Plans); out.addAll(mainPlans); out.addAll(widePlans); }
        else { out.addAll(mainPlans); out.addAll(widePlans); }
        return out;
    }

    // ---------- escolha da lente ----------

    private float minFocal(CameraCharacteristics c) {
        float[] f = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
        if (f == null || f.length == 0) return Float.MAX_VALUE;
        float min = f[0];
        for (float v : f) min = Math.min(min, v);
        return min;
    }

    /** Focal da lente principal: numa lógica multi-lente, a mais perto de 5mm. */
    private float mainFocal(CameraCharacteristics c) {
        float[] f = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
        if (f == null || f.length == 0) return Float.MAX_VALUE;
        if (f.length == 1) return f[0];
        float best = f[0];
        for (float v : f) if (Math.abs(v - 5f) < Math.abs(best - 5f)) best = v;
        return best;
    }

    private boolean hasFlash(CameraCharacteristics c) {
        Boolean f = c.get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
        return f != null && f;
    }

    /**
     * Monta os planos da lente aberta (0,6x) e da principal (1x) e ordena
     * pela escolha lembrada (padrão: principal). A outra lente fica como
     * reserva se a escolhida falhar.
     */
    private List<Plan> buildPlans() throws CameraAccessException {
        CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        List<Plan> physical = new ArrayList<>();
        List<Plan> logicalZoom = new ArrayList<>();
        List<Plan> plain = new ArrayList<>();
        java.util.Set<String> knownIds = new java.util.HashSet<>();
        StringBuilder diag = new StringBuilder("cameras traseiras:");
        boolean wideEvidence = false;

        for (String id : cm.getCameraIdList()) {
            knownIds.add(id);
            CameraCharacteristics c = cm.getCameraCharacteristics(id);
            Integer facing = c.get(CameraCharacteristics.LENS_FACING);
            if (facing == null || facing != CameraMetadata.LENS_FACING_BACK) continue;
            float[] focals = c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
            diag.append(" id=").append(id).append(" focais=")
                    .append(Arrays.toString(focals));
            // Numa lógica multi-lente a lista de focais pode trazer a da
            // ultrawide mesmo sem física listada — isso já é evidência.
            if (focals != null && focals.length > 1
                    && minFocal(c) <= 3.4f && mainFocal(c) > 3.4f) wideEvidence = true;
            int[] caps = c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);
            if (caps != null) {
                for (int cap : caps) {
                    if (cap == CameraMetadata
                            .REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA)
                        wideEvidence = true;
                }
            }
            if (Build.VERSION.SDK_INT >= 30) {
                Range<Float> zr0 = c.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE);
                if (zr0 != null) diag.append(" zoom=").append(zr0.getLower())
                        .append("-").append(zr0.getUpper());
            }

            // Físicas dentro de uma câmera lógica multi-lente. Mesmo se as
            // características da física falharem, o plano entra: abrir pelo
            // OutputConfiguration pode funcionar sem elas.
            if (Build.VERSION.SDK_INT >= 28) {
                for (String pid : c.getPhysicalCameraIds()) {
                    knownIds.add(pid);
                    wideEvidence = true;
                    Plan p = new Plan();
                    p.openId = id;
                    p.physicalId = pid;
                    p.focal = 2.0f; // desconhecida até provar o contrário
                    p.flash = hasFlash(c);
                    p.label = "fisica " + pid + " da logica " + id;
                    try {
                        CameraCharacteristics pc = cm.getCameraCharacteristics(pid);
                        Integer pf = pc.get(CameraCharacteristics.LENS_FACING);
                        if (pf != null && pf != CameraMetadata.LENS_FACING_BACK) continue;
                        p.focal = minFocal(pc);
                        p.flash = hasFlash(pc) || hasFlash(c);
                        p.label += " focal " + p.focal;
                    } catch (Exception e) {
                        p.label += " (sem caracteristicas)";
                        p.fallbackCharsId = id;
                    }
                    physical.add(p);
                    diag.append(" fisica=").append(pid).append(":").append(p.focal);
                }
            }

            // Câmera lógica que aceita zoom abaixo de 1x (alcança a ultrawide).
            if (Build.VERSION.SDK_INT >= 30) {
                Range<Float> zr = c.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE);
                if (zr != null && zr.getLower() < 0.95f) {
                    wideEvidence = true;
                    Plan p = new Plan();
                    p.openId = id;
                    p.zoom = Math.max(zr.getLower(), 0.6f);
                    p.focal = mainFocal(c) * p.zoom;
                    p.flash = hasFlash(c);
                    p.label = "logica " + id + " zoom " + p.zoom;
                    logicalZoom.add(p);
                }
            }

            Plan p = new Plan();
            p.openId = id;
            p.focal = mainFocal(c);
            p.ultrawide = p.focal <= 3.2f;
            if (p.ultrawide) wideEvidence = true;
            p.flash = hasFlash(c);
            p.label = "camera " + id + " focal " + p.focal;
            plain.add(p);
        }

        Comparator<Plan> byFocal = Comparator.comparingDouble(p -> p.focal);
        Collections.sort(physical, byFocal);
        Collections.sort(logicalZoom, byFocal);
        Collections.sort(plain, byFocal);

        /* Lente aberta (0,6x) de todos os jeitos, em ordem:
           1) física dentro da lógica (streams normais e menores) e física
              aberta direto pelo id dela;
           2) lógica com zoom <1x anunciado;
           3) câmera avulsa de focal curta;
           4) ids auxiliares não listados (2..6): Xiaomi/POCO esconde a
              ultrawide do getCameraIdList, mas abrir o id aux direto costuma
              funcionar; tamanhos vêm da principal e o resultado é conferido
              (focal curta), então macro/frontal não passa como ultrawide;
           5) zoom 0,6 forçado na lógica mesmo com faixa anunciada a partir
              de 1x — se o aparelho ignorar, a conferência derruba o plano.
           O seletor aparece sempre que há traseira: no POCO X7 do Diego
           nenhuma evidência acima aparece (log de 25/12: só id=0 focal
           4,9mm, zoom 1-10x) e esconder a pílula pela detecção foi o bug.
           Padrão 1x, escolha lembrada; falha da 0,6x cai na principal com
           aviso honesto no log e no seletor. */
        float mainRef = Float.MAX_VALUE;
        for (Plan p : plain) if (p.focal > 3.2f) mainRef = Math.min(mainRef, p.focal);

        List<Plan> wide = new ArrayList<>();
        for (Plan p : physical) {
            if (p.focal <= 3.2f || p.focal < mainRef * 0.85f) {
                p.ultrawide = true; p.verifyWide = true; wide.add(p);
                Plan small = copyPlan(p);
                small.small = true; small.label = p.label + " streams menores";
                wide.add(small);
                Plan direct = copyPlan(p);
                direct.openId = p.physicalId; direct.physicalId = null;
                direct.label = "fisica " + p.physicalId + " aberta direto focal " + p.focal;
                wide.add(direct);
            }
        }
        for (Plan p : logicalZoom) { p.ultrawide = true; p.verifyWide = true; }
        wide.addAll(logicalZoom);
        for (Plan p : plain) {
            if (p.ultrawide) { // câmera avulsa ultrawide
                p.verifyWide = true;
                wide.add(p);
            }
        }

        // Principal: a focal mais perto de ~5mm primeiro; depois as demais
        // traseiras (tele etc.) e físicas não-ultrawide como reserva.
        List<Plan> main = new ArrayList<>();
        List<Plan> mainCandidates = new ArrayList<>();
        for (Plan p : plain) if (!p.ultrawide) mainCandidates.add(p);
        Collections.sort(mainCandidates,
                Comparator.comparingDouble(p -> Math.abs(p.focal - 5f)));
        main.addAll(mainCandidates);
        for (Plan p : physical) if (!wide.contains(p)) main.add(p);

        if (!mainCandidates.isEmpty()) {
            Plan main0 = mainCandidates.get(0);
            // Ids auxiliares escondidos (ordem típica Xiaomi: 2=ultrawide).
            for (int aux = 2; aux <= 6; aux++) {
                String auxId = String.valueOf(aux);
                if (knownIds.contains(auxId)) continue;
                Plan a = new Plan();
                a.openId = auxId;
                a.focal = 2.0f;
                a.ultrawide = true;
                a.verifyWide = true;
                a.speculative = true;
                a.small = true;
                a.flash = main0.flash;
                a.fallbackCharsId = main0.openId;
                a.label = "auxiliar escondida id=" + auxId;
                wide.add(a);
            }
            // Zoom 0,6 forçado na lógica principal.
            if (Build.VERSION.SDK_INT >= 30 && logicalZoom.isEmpty()) {
                Plan z = copyPlan(main0);
                z.zoom = 0.6f; z.focal = main0.focal * 0.6f;
                z.ultrawide = true; z.verifyWide = true;
                z.label = "logica " + main0.openId + " zoom forcado 0.6";
                wide.add(z);
            }
        }

        // 2x: zoom na principal (digital/in-sensor, igual ao nativo).
        List<Plan> zoom2 = new ArrayList<>();
        if (!mainCandidates.isEmpty()) {
            Plan z2 = copyPlan(mainCandidates.get(0));
            z2.zoom = 2.0f;
            z2.focal = mainCandidates.get(0).focal * 2f;
            z2.ultrawide = false;
            z2.verifyWide = false;
            z2.label = "principal " + z2.openId + " zoom 2";
            zoom2.add(z2);
        }

        widePlans = dedupPlans(wide);
        mainPlans = dedupPlans(main);
        zoom2Plans = dedupPlans(zoom2);
        hasBothLenses = !mainCandidates.isEmpty() && !widePlans.isEmpty();
        lensMode = hasBothLenses ? Prefs.getLensMode(this)
                : (!widePlans.isEmpty() && mainPlans.isEmpty() ? 0 : 1);
        actualMode = lensMode;
        plans = orderedPlans();
        diagLog = diag.toString()
                + " evidencia0,6=" + (wideEvidence ? "sim" : "nao")
                + " seletor=" + (hasBothLenses ? "0.6/1x/2" : "nao")
                + " modo=" + (lensMode == 0 ? "0,6x" : lensMode == 2 ? "2x" : "1x");
        return plans;
    }

    private List<Plan> dedupPlans(List<Plan> in) {
        List<Plan> out = new ArrayList<>();
        for (Plan p : in) {
            boolean seen = false;
            for (Plan q : out) {
                if (q.openId.equals(p.openId)
                        && String.valueOf(q.physicalId).equals(String.valueOf(p.physicalId))
                        && q.zoom == p.zoom && q.small == p.small) { seen = true; break; }
            }
            if (!seen) out.add(p);
        }
        return out;
    }

    private Plan copyPlan(Plan p) {
        Plan q = new Plan();
        q.openId = p.openId; q.physicalId = p.physicalId; q.zoom = p.zoom;
        q.focal = p.focal; q.ultrawide = p.ultrawide; q.small = p.small;
        q.verifyWide = p.verifyWide; q.speculative = p.speculative;
        q.fallbackCharsId = p.fallbackCharsId; q.flash = p.flash; q.label = p.label;
        return q;
    }

    private void logPlanFail(String reason) {
        if (plan == null || finished) return;
        if (MainActivity.instance != null)
            MainActivity.instance.logToPage("camera-nativa",
                    "plano " + plan.label + " falhou (" + reason + "), tentando a proxima lente");
    }

    // ---------- ciclo da câmera ----------

    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        tryNextPlan();
    }

    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        configureTransform(width, height);
    }

    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        closeCamera();
        return true;
    }

    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
    }

    private void tryNextPlan() {
        if (finished) return;
        closeCamera();
        planIndex++;
        if (planIndex >= plans.size()) {
            fail("Não consegui abrir a câmera deste aparelho.");
            return;
        }
        plan = plans.get(planIndex);
        openPlan(plan);
    }

    private void openPlan(Plan p) {
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            CameraCharacteristics c;
            try {
                c = cm.getCameraCharacteristics(
                        p.physicalId != null ? p.physicalId : p.openId);
                // Auxiliar escondida que respondeu: se for frontal ou macro
                // (JPEG pequeno), não serve como ultrawide.
                if (p.speculative) {
                    Integer f = c.get(CameraCharacteristics.LENS_FACING);
                    if (f != null && f != CameraMetadata.LENS_FACING_BACK)
                        throw new IllegalStateException("auxiliar nao e traseira");
                    StreamConfigurationMap m0 = c.get(
                            CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                    long bestJpeg = 0;
                    if (m0 != null && m0.getOutputSizes(ImageFormat.JPEG) != null) {
                        for (Size sz : m0.getOutputSizes(ImageFormat.JPEG))
                            bestJpeg = Math.max(bestJpeg,
                                    (long) sz.getWidth() * sz.getHeight());
                    }
                    if (bestJpeg > 0 && bestJpeg < 5000000L)
                        throw new IllegalStateException("auxiliar macro/pequena");
                    float af = minFocal(c);
                    if (af != Float.MAX_VALUE) p.focal = af;
                }
            } catch (Exception e) {
                if (p.fallbackCharsId == null) throw e;
                // Id aux não listado pode não responder características, mas
                // abrir direto funciona: tamanhos/orientação vêm da principal.
                c = cm.getCameraCharacteristics(p.fallbackCharsId);
            }
            StreamConfigurationMap map = c.get(
                    CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            Integer so = c.get(CameraCharacteristics.SENSOR_ORIENTATION);
            sensorOrientation = so == null ? 90 : so;
            activeArray = c.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE);
            previewSize = chooseSize(map.getOutputSizes(SurfaceTexture.class),
                    p.small ? 1280 : 1920, p.small ? 960 : 1440);
            jpegSize = chooseSize(map.getOutputSizes(ImageFormat.JPEG),
                    p.small ? 1920 : 2560, p.small ? 1920 : 2560);

            reader = ImageReader.newInstance(jpegSize.getWidth(), jpegSize.getHeight(),
                    ImageFormat.JPEG, 2);
            reader.setOnImageAvailableListener(r -> {
                Image image = null;
                try {
                    image = r.acquireLatestImage();
                    if (image != null) savePhoto(image);
                } catch (Exception e) {
                    fail("Não consegui guardar a foto.");
                } finally {
                    if (image != null) image.close();
                }
            }, handler);

            Size liveSize = chooseSize(map.getOutputSizes(ImageFormat.YUV_420_888),
                    p.small ? 1024 : 1280, p.small ? 768 : 960);
            liveReader = ImageReader.newInstance(liveSize.getWidth(), liveSize.getHeight(),
                    ImageFormat.YUV_420_888, 2);
            liveReader.setOnImageAvailableListener(r -> {
                Image image = null;
                try {
                    image = r.acquireLatestImage();
                    if (image != null) maybeSendLiveFrame(image);
                } catch (Exception ignored) {
                } finally {
                    if (image != null) image.close();
                }
            }, handler);

            flashBtn.setVisibility(p.flash ? View.VISIBLE : View.GONE);
            configureTransform(preview.getWidth(), preview.getHeight());

            final Plan mine = p;
            cm.openCamera(p.openId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(CameraDevice device) {
                    if (finished || plan != mine) { device.close(); return; }
                    camera = device;
                    createSession();
                }

                @Override
                public void onDisconnected(CameraDevice device) {
                    device.close();
                    if (camera == device) camera = null;
                    if (finished || plan != mine) return; // troca de lente
                    logPlanFail("desconectou");
                    runOnUiThread(CameraActivity.this::tryNextPlan);
                }

                @Override
                public void onError(CameraDevice device, int error) {
                    device.close();
                    if (camera == device) camera = null;
                    if (finished || plan != mine) return; // troca de lente
                    logPlanFail("erro " + error + " ao abrir");
                    runOnUiThread(CameraActivity.this::tryNextPlan);
                }
            }, handler);
        } catch (SecurityException e) {
            fail("Permissão de câmera negada. Libere a câmera nas configurações do app.");
        } catch (Exception e) {
            logPlanFail("excecao ao abrir: " + e.getClass().getSimpleName());
            tryNextPlan();
        }
    }

    private Size chooseSize(Size[] sizes, int maxW, int maxH) {
        Size best = null;
        for (Size s : sizes) {
            if (s.getWidth() > maxW || s.getHeight() > maxH) continue;
            if (best == null
                    || (long) s.getWidth() * s.getHeight()
                    > (long) best.getWidth() * best.getHeight()) best = s;
        }
        if (best != null) return best;
        Size smallest = sizes[0];
        for (Size s : sizes) {
            if ((long) s.getWidth() * s.getHeight()
                    < (long) smallest.getWidth() * smallest.getHeight()) smallest = s;
        }
        return smallest;
    }

    private void createSession() {
        try {
            SurfaceTexture st = preview.getSurfaceTexture();
            st.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
            Surface previewSurface = new Surface(st);
            List<Surface> surfaces = Arrays.asList(previewSurface, reader.getSurface(), liveReader.getSurface());

            final Plan mine = plan;
            CameraCaptureSession.StateCallback cb = new CameraCaptureSession.StateCallback() {
                @Override
                public void onConfigured(CameraCaptureSession s) {
                    if (finished || plan != mine) { s.close(); return; }
                    session = s;
                    startPreview(previewSurface);
                }

                @Override
                public void onConfigureFailed(CameraCaptureSession s) {
                    if (finished || plan != mine) return; // troca de lente
                    logPlanFail("sessao nao configurou");
                    runOnUiThread(CameraActivity.this::tryNextPlan);
                }
            };

            if (plan.physicalId != null && Build.VERSION.SDK_INT >= 28) {
                List<OutputConfiguration> outs = new ArrayList<>();
                for (Surface surf : surfaces) {
                    OutputConfiguration oc = new OutputConfiguration(surf);
                    oc.setPhysicalCameraId(plan.physicalId);
                    outs.add(oc);
                }
                camera.createCaptureSessionByOutputConfigurations(outs, cb, handler);
            } else {
                camera.createCaptureSession(surfaces, cb, handler);
            }
        } catch (Exception e) {
            logPlanFail("excecao na sessao: " + e.getClass().getSimpleName());
            tryNextPlan();
        }
    }

    private void applyCommon(CaptureRequest.Builder b) {
        b.set(CaptureRequest.CONTROL_AF_MODE,
                CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
        b.set(CaptureRequest.CONTROL_AE_MODE, CaptureRequest.CONTROL_AE_MODE_ON);
        b.set(CaptureRequest.FLASH_MODE, torchOn
                ? CaptureRequest.FLASH_MODE_TORCH : CaptureRequest.FLASH_MODE_OFF);
        if (plan.zoom > 0 && Build.VERSION.SDK_INT >= 30) {
            b.set(CaptureRequest.CONTROL_ZOOM_RATIO, plan.zoom);
        } else if (plan.zoom > 1 && activeArray != null) {
            int w = (int) (activeArray.width() / plan.zoom);
            int h = (int) (activeArray.height() / plan.zoom);
            int x = activeArray.left + (activeArray.width() - w) / 2;
            int y = activeArray.top + (activeArray.height() - h) / 2;
            b.set(CaptureRequest.SCALER_CROP_REGION,
                    new android.graphics.Rect(x, y, x + w, y + h));
        }
    }

    private void startPreview(Surface previewSurface) {
        try {
            previewBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            previewBuilder.addTarget(previewSurface);
            previewBuilder.addTarget(liveReader.getSurface());
            applyCommon(previewBuilder);
            session.setRepeatingRequest(previewBuilder.build(), previewCallback, handler);
            verifyStartMs = System.currentTimeMillis();
            actualMode = plan.ultrawide ? 0 : (plan.zoom >= 1.9f ? 2 : 1);
            if (loggedPlanIndex != planIndex) {
                loggedPlanIndex = planIndex;
                String focal = String.format(java.util.Locale.US, "%.1f", plan.focal)
                        .replace('.', ',');
                String msg = "lente aberta: id="
                        + (plan.physicalId != null ? plan.physicalId : plan.openId)
                        + " focal=" + focal + "mm"
                        + (plan.zoom > 0 ? " zoom=" + plan.zoom : "")
                        + (plan.ultrawide ? " (ultrawide)" : " (principal)");
                if (MainActivity.instance != null)
                    MainActivity.instance.logToPage("camera-nativa",
                            msg + " plano=" + plan.label);
                final int openedMode = actualMode;
                final boolean fellBack = openedMode != lensMode;
                runOnUiThread(() -> {
                    if (hint != null) hint.setText(openedMode == 0
                            ? "Aponte para a comanda — leio sozinho 📷 · lente aberta 0,6x"
                            : openedMode == 2
                            ? "Aponte para a comanda — leio sozinho 📷 · zoom 2x"
                            : "Aponte para a comanda — leio sozinho 📷 · lente principal 1x");
                    // Se a lente escolhida falhou e caiu na outra, o seletor
                    // mostra a lente que abriu de verdade (sem trocar a
                    // escolha lembrada) e avisa sem esconder.
                    if (hasBothLenses) refreshLensButtons(openedMode);
                    if (fellBack && lensMode == 0) {
                        Toast.makeText(CameraActivity.this,
                                "0,6x não liberada neste aparelho — usando a principal 1x",
                                Toast.LENGTH_LONG).show();
                        if (MainActivity.instance != null)
                            MainActivity.instance.logToPage("camera-nativa",
                                    "0,6x nao abriu neste aparelho; caiu na principal 1x");
                    }
                });
            }
        } catch (Exception e) {
            tryNextPlan();
        }
    }

    private void toggleTorch() {
        torchOn = !torchOn;
        flashBtn.setTextColor(torchOn ? 0xFFFFC400 : Color.WHITE);
        flashBtn.setBackground(circle(torchOn ? 0xCCFFC400 : 0x59000000, 0x66FFFFFF, 1.2f));
        if (torchOn) flashBtn.setTextColor(Color.BLACK);
        if (session == null || previewBuilder == null) return;
        try {
            applyCommon(previewBuilder);
            session.setRepeatingRequest(previewBuilder.build(), previewCallback, handler);
        } catch (Exception ignored) {
        }
    }

    /* Confere, no primeiro resultado, se o plano ultrawide entregou lente
       aberta de verdade. Aparelho que ignora zoom 0.6 ou entrega a física
       errada cai para o próximo plano em vez de ficar na principal ruim. */
    private final CameraCaptureSession.CaptureCallback previewCallback =
            new CameraCaptureSession.CaptureCallback() {
        @Override
        public void onCaptureCompleted(CameraCaptureSession s, CaptureRequest r,
                                       TotalCaptureResult result) {
            if (finished || plan == null || !plan.verifyWide) return;
            if (verifiedPlanIndex == planIndex) return;
            final int idx = planIndex;
            String mismatch = null;
            boolean confirmedWide = false;
            try {
                Float z = null;
                if (Build.VERSION.SDK_INT >= 30)
                    z = result.get(TotalCaptureResult.CONTROL_ZOOM_RATIO);
                Float focal = null;
                if (plan.physicalId != null && Build.VERSION.SDK_INT >= 28) {
                    java.util.Map<String, android.hardware.camera2.CaptureResult> phys =
                            result.getPhysicalCameraResults();
                    if (phys != null && phys.get(plan.physicalId) != null)
                        focal = phys.get(plan.physicalId)
                                .get(TotalCaptureResult.LENS_FOCAL_LENGTH);
                }
                if (focal == null)
                    focal = result.get(TotalCaptureResult.LENS_FOCAL_LENGTH);
                if ((z != null && z <= 0.8f) || (focal != null && focal <= 3.6f))
                    confirmedWide = true;
                else if (plan.zoom > 0 && z != null && z > plan.zoom + 0.08f)
                    mismatch = "zoom pedido " + plan.zoom + " mas resultado " + z;
                else if (focal != null && focal > 3.6f)
                    mismatch = "focal do resultado " + focal + "mm (principal)";
            } catch (Exception ignored) {
            }
            if (confirmedWide) { verifiedPlanIndex = planIndex; return; }
            // Troca de lente leva alguns frames: só derruba o plano se depois
            // de 1,5s ele continuar entregando a principal.
            if (System.currentTimeMillis() - verifyStartMs < 1500) return;
            verifiedPlanIndex = planIndex;
            if (mismatch != null) {
                logPlanFail("nao entregou ultrawide: " + mismatch);
                runOnUiThread(() -> { if (!finished && planIndex == idx) tryNextPlan(); });
            }
        }
    };

    private void capture() {
        if (capturing || camera == null || session == null) {
            Toast.makeText(this, "Câmera ainda não está pronta.", Toast.LENGTH_SHORT).show();
            return;
        }
        capturing = true;
        snapBtn.setEnabled(false);
        snapBtn.setText("⏳");
        try {
            CaptureRequest.Builder b =
                    camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE);
            b.addTarget(reader.getSurface());
            applyCommon(b);
            int rotation = getWindowManager().getDefaultDisplay().getRotation();
            int[] degrees = {0, 90, 180, 270};
            int jpegOrientation = (sensorOrientation - degrees[rotation] + 360) % 360;
            b.set(CaptureRequest.JPEG_ORIENTATION, jpegOrientation);
            b.set(CaptureRequest.JPEG_QUALITY, (byte) 92);
            session.capture(b.build(), new CameraCaptureSession.CaptureCallback() {
                @Override
                public void onCaptureFailed(CameraCaptureSession s, CaptureRequest r,
                                            android.hardware.camera2.CaptureFailure f) {
                    runOnUiThread(() -> {
                        capturing = false;
                        snapBtn.setEnabled(true);
                        snapBtn.setText("📸");
                        Toast.makeText(CameraActivity.this,
                                "A foto falhou, tenta de novo.", Toast.LENGTH_SHORT).show();
                    });
                }
            }, handler);
        } catch (Exception e) {
            capturing = false;
            snapBtn.setEnabled(true);
            snapBtn.setText("📸");
        }
    }

    /** Gira/reduz a foto e devolve o caminho para a tela principal. */
    private void savePhoto(Image image) throws Exception {
        ByteBuffer buf = image.getPlanes()[0].getBuffer();
        byte[] bytes = new byte[buf.remaining()];
        buf.get(bytes);

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= 1600
                || bounds.outHeight / (sample * 2) >= 1600) sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length, opts);
        if (bmp == null) throw new IllegalStateException("foto ilegível");

        int rotation = getWindowManager().getDefaultDisplay().getRotation();
        int[] degrees = {0, 90, 180, 270};
        int turn = (sensorOrientation - degrees[rotation] + 360) % 360;
        if (turn != 0) {
            Matrix m = new Matrix();
            m.postRotate(turn);
            Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
            if (rotated != bmp) bmp.recycle();
            bmp = rotated;
        }
        int maxDim = 2000;
        if (Math.max(bmp.getWidth(), bmp.getHeight()) > maxDim) {
            float scale = (float) maxDim / Math.max(bmp.getWidth(), bmp.getHeight());
            Bitmap scaled = Bitmap.createScaledBitmap(bmp,
                    Math.round(bmp.getWidth() * scale),
                    Math.round(bmp.getHeight() * scale), true);
            if (scaled != bmp) bmp.recycle();
            bmp = scaled;
        }

        File dir = new File(getCacheDir(), "photos");
        if (!dir.exists()) dir.mkdirs();
        File out = new File(dir, "comanda-nativa.jpg");
        FileOutputStream fos = new FileOutputStream(out);
        bmp.compress(Bitmap.CompressFormat.JPEG, 88, fos);
        fos.close();
        bmp.recycle();

        runOnUiThread(() -> {
            if (finished) return;
            finished = true;
            Intent data = new Intent();
            data.putExtra(EXTRA_PHOTO_PATH, out.getAbsolutePath());
            setResult(RESULT_OK, data);
            finish();
        });
    }


    /** Status da leitura ao vivo mostrado sobre o preview. */
    public void setLiveStatus(String msg) {
        runOnUiThread(() -> {
            if (status != null && msg != null) status.setText(msg);
            if (msg != null && msg.contains("Tirar foto") && snapRing != null) {
                // Leitura ao vivo não fechou: anel amarelo chama o toque na foto.
                snapRing.setBackground(circle(Color.TRANSPARENT, 0xFFFFC400, 5f));
            }
        });
    }

    /** Fecha a câmera porque a leitura ao vivo já reconheceu o endereço. */
    public void finishLive() {
        runOnUiThread(() -> {
            if (finished) return;
            finished = true;
            Intent data = new Intent();
            data.putExtra(EXTRA_CANCELLED, true);
            setResult(RESULT_CANCELED, data);
            finish();
        });
    }

    /** YUV_420_888 -> NV21 respeitando rowStride e pixelStride de cada plano. */
    private byte[] yuv420ToNv21(Image image) {
        int w = image.getWidth(), h = image.getHeight();
        byte[] nv21 = new byte[w * h * 3 / 2];
        Image.Plane[] planes = image.getPlanes();
        // Plano Y
        ByteBuffer yBuf = planes[0].getBuffer();
        int yRow = planes[0].getRowStride(), yPix = planes[0].getPixelStride();
        int pos = 0;
        for (int row = 0; row < h; row++) {
            if (yPix == 1) {
                yBuf.position(row * yRow);
                yBuf.get(nv21, pos, w);
                pos += w;
            } else {
                for (int col = 0; col < w; col++) nv21[pos++] = yBuf.get(row * yRow + col * yPix);
            }
        }
        // Planos U/V intercalados como VU (NV21)
        ByteBuffer uBuf = planes[1].getBuffer();
        ByteBuffer vBuf = planes[2].getBuffer();
        int uRow = planes[1].getRowStride(), uPix = planes[1].getPixelStride();
        int vRow = planes[2].getRowStride(), vPix = planes[2].getPixelStride();
        for (int row = 0; row < h / 2; row++) {
            for (int col = 0; col < w / 2; col++) {
                nv21[pos++] = vBuf.get(row * vRow + col * vPix);
                nv21[pos++] = uBuf.get(row * uRow + col * uPix);
            }
        }
        return nv21;
    }

    private void maybeSendLiveFrame(Image image) {
        long now = System.currentTimeMillis();
        if (finished || capturing || now - lastLiveMs < 800) return;
        lastLiveMs = now;
        try {
            int w = image.getWidth(), h = image.getHeight();
            byte[] nv21 = yuv420ToNv21(image);
            YuvImage yuv = new YuvImage(nv21, ImageFormat.NV21, w, h, null);
            ByteArrayOutputStream jpeg = new ByteArrayOutputStream();
            yuv.compressToJpeg(new android.graphics.Rect(0, 0, w, h), 70, jpeg);
            Bitmap bmp = BitmapFactory.decodeByteArray(jpeg.toByteArray(), 0, jpeg.size());
            if (bmp == null) return;
            int rotation = getWindowManager().getDefaultDisplay().getRotation();
            int[] degrees = {0, 90, 180, 270};
            int turn = (sensorOrientation - degrees[rotation] + 360) % 360;
            if (turn != 0) {
                Matrix m = new Matrix();
                m.postRotate(turn);
                Bitmap rotated = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                if (rotated != bmp) bmp.recycle();
                bmp = rotated;
            }
            int maxDim = 1280; // frame menor = OCR ao vivo mais rápido
            if (Math.max(bmp.getWidth(), bmp.getHeight()) > maxDim) {
                float scale = (float) maxDim / Math.max(bmp.getWidth(), bmp.getHeight());
                Bitmap scaled = Bitmap.createScaledBitmap(bmp,
                        Math.round(bmp.getWidth() * scale),
                        Math.round(bmp.getHeight() * scale), true);
                if (scaled != bmp) bmp.recycle();
                bmp = scaled;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 80, out);
            bmp.recycle();
            String b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            if (MainActivity.instance != null) MainActivity.instance.deliverLiveFrame(b64);
        } catch (Exception ignored) {
        }
    }

    private void configureTransform(int viewWidth, int viewHeight) {
        if (preview == null || previewSize == null || viewWidth == 0 || viewHeight == 0) return;
        int rotation = getWindowManager().getDefaultDisplay().getRotation();
        Matrix matrix = new Matrix();
        RectF viewRect = new RectF(0, 0, viewWidth, viewHeight);
        float cx = viewRect.centerX();
        float cy = viewRect.centerY();
        if (Surface.ROTATION_90 == rotation || Surface.ROTATION_270 == rotation) {
            RectF bufferRect = new RectF(0, 0, previewSize.getHeight(), previewSize.getWidth());
            bufferRect.offset(cx - bufferRect.centerX(), cy - bufferRect.centerY());
            matrix.setRectToRect(viewRect, bufferRect, Matrix.ScaleToFit.FILL);
            float scale = Math.max((float) viewHeight / previewSize.getHeight(),
                    (float) viewWidth / previewSize.getWidth());
            matrix.postScale(scale, scale, cx, cy);
            matrix.postRotate(90 * (rotation - 2), cx, cy);
        } else if (Surface.ROTATION_180 == rotation) {
            matrix.postRotate(180, cx, cy);
        }
        preview.setTransform(matrix);
    }

    private void closeCamera() {
        try {
            if (session != null) { session.close(); session = null; }
        } catch (Exception ignored) {
        }
        try {
            if (camera != null) { camera.close(); camera = null; }
        } catch (Exception ignored) {
        }
        try {
            if (reader != null) { reader.close(); reader = null; }
            if (liveReader != null) { liveReader.close(); liveReader = null; }
        } catch (Exception ignored) {
        }
        previewBuilder = null;
    }

    private void cancel() {
        if (finished) return;
        finished = true;
        Intent data = new Intent();
        data.putExtra(EXTRA_CANCELLED, true);
        setResult(RESULT_CANCELED, data);
        finish();
    }

    private void fail(String message) {
        runOnUiThread(() -> {
            if (finished) return;
            finished = true;
            Intent data = new Intent();
            data.putExtra(EXTRA_ERROR, message);
            setResult(RESULT_CANCELED, data);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!finished && camera == null && preview != null && preview.isAvailable()
                && !plans.isEmpty()) {
            planIndex = -1;
            tryNextPlan();
        }
    }

    @Override
    protected void onPause() {
        closeCamera();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (instance == this) instance = null;
        closeCamera();
        if (thread != null) thread.quitSafely();
        super.onDestroy();
    }
}
