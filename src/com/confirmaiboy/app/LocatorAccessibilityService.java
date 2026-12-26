package com.confirmaiboy.app;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Automação do confirmador oficial do iFood.
 *
 * Quando o usuário ativa este serviço nas Configurações de Acessibilidade,
 * ele observa a tela: se aparecer a página de confirmação de entrega
 * ("ENTREGA PRÓPRIA" / "Cheguei no local" / "localizador") e houver um
 * localizador pendente guardado pelo app, ele:
 *   1. toca em "Cheguei no local" se o botão estiver na tela;
 *   2. preenche os 8 dígitos (8 caixinhas separadas ou um campo único);
 *   3. limpa o localizador pendente para não repetir.
 *
 * NUNCA preenche o código de 4 dígitos do cliente — esse o motoboy digita.
 */
public class LocatorAccessibilityService extends AccessibilityService {
    private long lastActionAt = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;
        String locator = Prefs.getPendingLocator(this);
        if (locator == null) return;

        long now = System.currentTimeMillis();
        if (now - lastActionAt < 800) return; // evita rajada de eventos

        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;
        try {
            String allText = collectText(root).toLowerCase();
            boolean ifoodPage = allText.contains("entrega própria")
                    || allText.contains("entrega propria")
                    || allText.contains("cheguei no local")
                    || allText.contains("localizador do pedido")
                    || allText.contains("código localizador")
                    || allText.contains("codigo localizador");
            if (!ifoodPage) return;

            // 1) Botão "Cheguei no local"
            AccessibilityNodeInfo arrive = findByText(root, "cheguei no local");
            if (arrive != null) {
                if (clickNode(arrive)) {
                    lastActionAt = now;
                    // A próxima tela (campos) dispara novo evento e preenche.
                    return;
                }
            }

            // 2) Campos editáveis
            List<AccessibilityNodeInfo> fields = new ArrayList<>();
            collectEditable(root, fields);
            if (fields.isEmpty()) return;

            boolean done = false;
            if (fields.size() >= 8) {
                // 8 caixinhas: um dígito em cada, na ordem da tela.
                done = true;
                for (int i = 0; i < 8; i++) {
                    if (!setText(fields.get(i), String.valueOf(locator.charAt(i)))) {
                        done = false;
                    }
                }
            } else if (fields.size() == 1) {
                done = setText(fields.get(0), locator);
            } else {
                // 2-7 campos: provavelmente outra tela; não mexe.
                return;
            }

            if (done) {
                lastActionAt = now;
                Prefs.clearPendingLocator(this);
            }
        } finally {
            root.recycle();
        }
    }

    @Override
    public void onInterrupt() {}

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        try {
            Intent i = new Intent(this, TutorialActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        } catch (Exception ignored) {}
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
            if (n.isClickable()) {
                return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            }
            n = n.getParent();
        }
        return false;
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

    private boolean setText(AccessibilityNodeInfo node, String text) {
        node.performAction(AccessibilityNodeInfo.ACTION_FOCUS);
        Bundle args = new Bundle();
        args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text);
        return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
    }
}
