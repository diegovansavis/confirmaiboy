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
import android.widget.Button;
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
 * automaticamente a de menor distância focal (a ultrawide 0.6x, quando o
 * aparelho tem). Sem seletor de lente na tela: só abrir e tirar a foto.
 * Se a ultrawide falhar, tenta a câmera lógica com zoom 0.6x e depois a
 * principal. A foto fica só no aparelho e volta para a página do app.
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
        boolean flash;
        String label;
    }

    private TextureView preview;
    private Button snapBtn;
    private Button flashBtn;
    private TextView hint;
    private TextView status;
    private HandlerThread thread;
    private Handler handler;
    private CameraDevice camera;
    private CameraCaptureSession session;
    private ImageReader reader;
    private CaptureRequest.Builder previewBuilder;
    private List<Plan> plans = new ArrayList<>();
    private int planIndex = -1;
    private Plan plan;
    private Size previewSize;
    private Size jpegSize;
    private int sensorOrientation = 90;
    private boolean torchOn = false;
    private boolean capturing = false;
    private boolean finished = false;
    // Leitura ao vivo: frames reduzidos do preview vão para a página (OCR
    // local) a cada ~1,2s; ao reconhecer endereço estável, ela manda fechar.
    public static CameraActivity instance;
    private ImageReader liveReader;
    private long lastLiveMs = 0;
    private int loggedPlanIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        buildUi();
        thread = new HandlerThread("camera");
        thread.start();
        handler = new Handler(thread.getLooper());
        try {
            plans = buildPlans();
        } catch (Exception e) {
            fail("Não consegui listar as câmeras deste aparelho.");
            return;
        }
        if (plans.isEmpty()) {
            fail("Este aparelho não mostrou nenhuma câmera traseira.");
        }
    }

    private void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);

        preview = new TextureView(this);
        preview.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        preview.setSurfaceTextureListener(this);
        root.addView(preview);

        hint = new TextView(this);
        hint.setText("Aponte para a comanda — leio sozinho 📷 (ou toque em Tirar foto)");
        hint.setTextColor(Color.WHITE);
        hint.setTextSize(16);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(24, 36, 24, 16);
        FrameLayout.LayoutParams hintLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hintLp.gravity = Gravity.TOP;
        root.addView(hint, hintLp);

        // Moldura guia para enquadrar a comanda.
        View frame = new View(this);
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.TRANSPARENT);
        gd.setStroke(6, 0xFFFFD400);
        gd.setCornerRadius(36f);
        frame.setBackground(gd);
        FrameLayout.LayoutParams frameLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        frameLp.setMargins(48, 240, 48, 300);
        root.addView(frame, frameLp);

        // Status da leitura ao vivo, vindo da página (OCR).
        status = new TextView(this);
        status.setText("Procurando endereço… enquadre a comanda na moldura");
        status.setTextColor(Color.BLACK);
        status.setTextSize(17);
        status.setGravity(Gravity.CENTER);
        status.setPadding(28, 20, 28, 20);
        GradientDrawable sd = new GradientDrawable();
        sd.setColor(0xE6FFD400);
        sd.setCornerRadius(28f);
        status.setBackground(sd);
        FrameLayout.LayoutParams statusLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.gravity = Gravity.BOTTOM;
        statusLp.setMargins(32, 0, 32, 190);
        root.addView(status, statusLp);

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER);
        bar.setPadding(16, 16, 16, 40);
        FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        barLp.gravity = Gravity.BOTTOM;
        root.addView(bar, barLp);

        Button cancelBtn = makeButton("✕ Cancelar", Color.WHITE, 0xFF333333);
        cancelBtn.setOnClickListener(v -> cancel());
        bar.addView(cancelBtn);

        snapBtn = makeButton("📸 Tirar foto", Color.BLACK, 0xFFFFD400);
        snapBtn.setTextSize(20);
        LinearLayout.LayoutParams snapLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        snapLp.setMargins(16, 0, 16, 0);
        snapBtn.setLayoutParams(snapLp);
        snapBtn.setOnClickListener(v -> capture());
        bar.addView(snapBtn);

        flashBtn = makeButton("🔦 Flash", Color.WHITE, 0xFF333333);
        flashBtn.setOnClickListener(v -> toggleTorch());
        bar.addView(flashBtn);

        setContentView(root);
    }

    private Button makeButton(String text, int fg, int bg) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(fg);
        b.setBackgroundColor(bg);
        b.setTextSize(16);
        b.setPadding(28, 28, 28, 28);
        b.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return b;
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
     * Planos em ordem: ultrawide física (menor focal) → câmera lógica com
     * zoom 0.6x → demais traseiras da menor para a maior focal (a principal
     * costuma vir antes da tele). Assim, sem ultrawide, cai na principal.
     */
    private List<Plan> buildPlans() throws CameraAccessException {
        CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        List<Plan> physical = new ArrayList<>();
        List<Plan> logicalZoom = new ArrayList<>();
        List<Plan> plain = new ArrayList<>();

        for (String id : cm.getCameraIdList()) {
            CameraCharacteristics c = cm.getCameraCharacteristics(id);
            Integer facing = c.get(CameraCharacteristics.LENS_FACING);
            if (facing == null || facing != CameraMetadata.LENS_FACING_BACK) continue;

            // Físicas dentro de uma câmera lógica multi-lente.
            if (Build.VERSION.SDK_INT >= 28) {
                for (String pid : c.getPhysicalCameraIds()) {
                    try {
                        CameraCharacteristics pc = cm.getCameraCharacteristics(pid);
                        Integer pf = pc.get(CameraCharacteristics.LENS_FACING);
                        if (pf != null && pf != CameraMetadata.LENS_FACING_BACK) continue;
                        Plan p = new Plan();
                        p.openId = id;
                        p.physicalId = pid;
                        p.focal = minFocal(pc);
                        p.flash = hasFlash(pc) || hasFlash(c);
                        p.label = "fisica " + pid + " focal " + p.focal;
                        physical.add(p);
                    } catch (Exception ignored) {
                    }
                }
            }

            // Câmera lógica que aceita zoom abaixo de 1x (alcança a ultrawide).
            if (Build.VERSION.SDK_INT >= 30) {
                Range<Float> zr = c.get(CameraCharacteristics.CONTROL_ZOOM_RATIO_RANGE);
                if (zr != null && zr.getLower() <= 0.75f) {
                    Plan p = new Plan();
                    p.openId = id;
                    p.zoom = Math.max(zr.getLower(), 0.6f);
                    p.focal = minFocal(c) * p.zoom;
                    p.flash = hasFlash(c);
                    p.label = "logica " + id + " zoom " + p.zoom;
                    logicalZoom.add(p);
                }
            }

            Plan p = new Plan();
            p.openId = id;
            p.focal = mainFocal(c);
            p.ultrawide = p.focal <= 3.2f;
            p.flash = hasFlash(c);
            p.label = "camera " + id + " focal " + p.focal;
            plain.add(p);
        }

        Comparator<Plan> byFocal = Comparator.comparingDouble(p -> p.focal);
        Collections.sort(physical, byFocal);
        Collections.sort(logicalZoom, byFocal);
        Collections.sort(plain, byFocal);

        List<Plan> out = new ArrayList<>();
        /* Ultrawide física sempre na frente: focal curta (<=3,2mm) é lente
           aberta de verdade. Antes ela era descartada quando a focal mínima
           da câmera lógica já era a da ultrawide, e abria a principal — que
           no POCO X7 do Diego está ruim/deslocada pela vibração da moto. */
        for (Plan p : physical) {
            if (p.focal <= 3.2f) { p.ultrawide = true; out.add(p); }
        }
        for (Plan p : logicalZoom) p.ultrawide = true;
        out.addAll(logicalZoom);
        // Física bem mais aberta que a principal também vem antes dela.
        float mainRef = plain.isEmpty() ? Float.MAX_VALUE : plain.get(0).focal;
        for (Plan p : physical) {
            if (!out.contains(p) && p.focal < mainRef * 0.85f) {
                p.ultrawide = true; out.add(p);
            }
        }
        out.addAll(plain);
        for (Plan p : physical) if (!out.contains(p)) out.add(p);
        // Sem duplicar a mesma abertura.
        List<Plan> dedup = new ArrayList<>();
        for (Plan p : out) {
            boolean seen = false;
            for (Plan q : dedup) {
                if (q.openId.equals(p.openId)
                        && String.valueOf(q.physicalId).equals(String.valueOf(p.physicalId))
                        && q.zoom == p.zoom) { seen = true; break; }
            }
            if (!seen) dedup.add(p);
        }
        return dedup;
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
            CameraCharacteristics c = cm.getCameraCharacteristics(
                    p.physicalId != null ? p.physicalId : p.openId);
            StreamConfigurationMap map = c.get(
                    CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
            Integer so = c.get(CameraCharacteristics.SENSOR_ORIENTATION);
            sensorOrientation = so == null ? 90 : so;
            previewSize = chooseSize(map.getOutputSizes(SurfaceTexture.class), 1920, 1440);
            jpegSize = chooseSize(map.getOutputSizes(ImageFormat.JPEG), 2560, 2560);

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

            Size liveSize = chooseSize(map.getOutputSizes(ImageFormat.YUV_420_888), 1280, 960);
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

            cm.openCamera(p.openId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(CameraDevice device) {
                    camera = device;
                    createSession();
                }

                @Override
                public void onDisconnected(CameraDevice device) {
                    device.close();
                    if (camera == device) camera = null;
                    runOnUiThread(CameraActivity.this::tryNextPlan);
                }

                @Override
                public void onError(CameraDevice device, int error) {
                    device.close();
                    if (camera == device) camera = null;
                    runOnUiThread(CameraActivity.this::tryNextPlan);
                }
            }, handler);
        } catch (SecurityException e) {
            fail("Permissão de câmera negada. Libere a câmera nas configurações do app.");
        } catch (Exception e) {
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

            CameraCaptureSession.StateCallback cb = new CameraCaptureSession.StateCallback() {
                @Override
                public void onConfigured(CameraCaptureSession s) {
                    session = s;
                    startPreview(previewSurface);
                }

                @Override
                public void onConfigureFailed(CameraCaptureSession s) {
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
        }
    }

    private void startPreview(Surface previewSurface) {
        try {
            previewBuilder = camera.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            previewBuilder.addTarget(previewSurface);
            previewBuilder.addTarget(liveReader.getSurface());
            applyCommon(previewBuilder);
            session.setRepeatingRequest(previewBuilder.build(), null, handler);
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
                    MainActivity.instance.logToPage("camera-nativa", msg);
                final boolean wide = plan.ultrawide;
                runOnUiThread(() -> {
                    if (hint != null) hint.setText(wide
                            ? "Aponte para a comanda — leio sozinho 📷 · lente aberta"
                            : "Aponte para a comanda — leio sozinho 📷 (ou toque em Tirar foto)");
                });
            }
        } catch (Exception e) {
            tryNextPlan();
        }
    }

    private void toggleTorch() {
        torchOn = !torchOn;
        flashBtn.setText(torchOn ? "🔦 Flash ligado" : "🔦 Flash");
        if (session == null || previewBuilder == null) return;
        try {
            applyCommon(previewBuilder);
            session.setRepeatingRequest(previewBuilder.build(), null, handler);
        } catch (Exception ignored) {
        }
    }

    private void capture() {
        if (capturing || camera == null || session == null) {
            Toast.makeText(this, "Câmera ainda não está pronta.", Toast.LENGTH_SHORT).show();
            return;
        }
        capturing = true;
        snapBtn.setEnabled(false);
        snapBtn.setText("⏳ Fotografando…");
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
                        snapBtn.setText("📸 Tirar foto");
                        Toast.makeText(CameraActivity.this,
                                "A foto falhou, tenta de novo.", Toast.LENGTH_SHORT).show();
                    });
                }
            }, handler);
        } catch (Exception e) {
            capturing = false;
            snapBtn.setEnabled(true);
            snapBtn.setText("📸 Tirar foto");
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
            if (msg != null && msg.contains("Tirar foto") && snapBtn != null) {
                snapBtn.setText("📸 Tirar foto agora");
                snapBtn.setTextSize(22);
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
