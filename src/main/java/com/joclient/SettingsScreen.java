package com.joclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class SettingsScreen extends Screen {
    private static final int PW = 260, ROW = 24, TOP = 34;
    private static final String[] LABELS = {"HUD enabled", "FPS counter", "CPS counter", "Coordinates", "Keystrokes", "Animated menus"};
    private static final int N = LABELS.length;

    private final Screen parent;
    private boolean dragHud, dragSlider;
    private int px, py, ph;

    public SettingsScreen(Screen parent) {
        super(Text.literal("JOClient Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ph = TOP + (N + 2) * ROW + 28;
        px = (width - PW) / 2;
        py = (height - ph) / 2;
    }

    private boolean get(int i) {
        JOConfig c = JOConfig.get();
        return switch (i) {
            case 0 -> c.enabled;
            case 1 -> c.showFps;
            case 2 -> c.showCps;
            case 3 -> c.showCoords;
            case 4 -> c.showKeys;
            default -> c.animated;
        };
    }

    private void toggle(int i) {
        JOConfig c = JOConfig.get();
        switch (i) {
            case 0 -> c.enabled = !c.enabled;
            case 1 -> c.showFps = !c.showFps;
            case 2 -> c.showCps = !c.showCps;
            case 3 -> c.showCoords = !c.showCoords;
            case 4 -> c.showKeys = !c.showKeys;
            default -> c.animated = !c.animated;
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        JOTheme.drawBackground(ctx, width, height);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx, mx, my, delta);
        JOConfig c = JOConfig.get();
        int accent = Draw.argb(c.accent);

        Draw.rrect(ctx, px, py, PW, ph, 0xEE14141C);
        ctx.fill(px + 2, py, px + PW - 2, py + 2, accent);
        ctx.drawText(textRenderer, "JO", px + 16, py + 14, accent, true);
        ctx.drawText(textRenderer, "Client", px + 16 + textRenderer.getWidth("JO"), py + 14, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Settings", px + 16 + textRenderer.getWidth("JOClient "), py + 14, 0xFF8A8A99, true);

        for (int i = 0; i < N; i++) {
            int ry = py + TOP + i * ROW;
            boolean hover = mx >= px + 8 && mx < px + PW - 8 && my >= ry && my < ry + ROW - 2;
            if (hover) Draw.rrect(ctx, px + 8, ry, PW - 16, ROW - 2, 0x30FFFFFF);
            ctx.drawText(textRenderer, LABELS[i], px + 16, ry + 8, 0xFFFFFFFF, false);
            boolean on = get(i);
            int tx = px + PW - 16 - 26, ty = ry + 5;
            Draw.rrect(ctx, tx, ty, 26, 12, on ? accent : 0xFF3A3A48);
            Draw.rrect(ctx, on ? tx + 15 : tx + 1, ty + 1, 10, 10, 0xFFFFFFFF);
        }

        int sy = py + TOP + N * ROW;
        String sv = String.format("%.2fx", c.scale);
        ctx.drawText(textRenderer, "HUD scale", px + 16, sy + 3, 0xFFFFFFFF, false);
        ctx.drawText(textRenderer, sv, px + PW - 16 - textRenderer.getWidth(sv), sy + 3, 0xFF8A8A99, false);
        int trackX = px + 16, trackW = PW - 32, trackY = sy + 15;
        Draw.rrect(ctx, trackX, trackY, trackW, 4, 0xFF3A3A48);
        float t = (c.scale - 0.5f) / 1.5f;
        Draw.rrect(ctx, trackX, trackY, Math.max(4, (int) (trackW * t)), 4, accent);
        Draw.rrect(ctx, trackX + (int) (trackW * t) - 4, trackY - 3, 8, 10, 0xFFFFFFFF);

        int cy = sy + ROW + 6;
        ctx.drawText(textRenderer, "Accent color", px + 16, cy + 4, 0xFFFFFFFF, false);
        for (int i = 0; i < JOConfig.PRESETS.length; i++) {
            int sx = swatchX(i);
            Draw.rrect(ctx, sx, cy, 14, 14, Draw.argb(JOConfig.PRESETS[i]));
            if (JOConfig.PRESETS[i] == c.accent) ctx.fill(sx, cy + 16, sx + 14, cy + 17, 0xFFFFFFFF);
        }

        String hint = client.world != null ? "Drag the HUD to move it  -  Esc to close" : "Esc to go back";
        ctx.drawText(textRenderer, hint, px + (PW - textRenderer.getWidth(hint)) / 2, py + ph - 14, 0xFF6A6A7A, false);
    }

    private int swatchX(int i) {
        return px + PW - 16 - (JOConfig.PRESETS.length - i) * 18 + 4;
    }

    private void setScaleFromMouse(double mx) {
        float t = (float) ((mx - (px + 16)) / (PW - 32));
        t = Math.max(0f, Math.min(1f, t));
        JOConfig.get().scale = Math.round((0.5f + t * 1.5f) * 20f) / 20f;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        JOConfig c = JOConfig.get();
        boolean inPanel = mx >= px && mx < px + PW && my >= py && my < py + ph;
        if (inPanel) {
            for (int i = 0; i < N; i++) {
                int ry = py + TOP + i * ROW;
                if (my >= ry && my < ry + ROW - 2) { toggle(i); return true; }
            }
            int sy = py + TOP + N * ROW;
            if (my >= sy + 8 && my < sy + 24) { dragSlider = true; setScaleFromMouse(mx); return true; }
            int cy = sy + ROW + 6;
            if (my >= cy && my < cy + 14) {
                for (int i = 0; i < JOConfig.PRESETS.length; i++) {
                    if (mx >= swatchX(i) && mx < swatchX(i) + 14) c.accent = JOConfig.PRESETS[i];
                }
            }
            return true;
        }
        if (client.world != null && mx >= c.x && mx < c.x + HudRenderer.lastW && my >= c.y && my < c.y + HudRenderer.lastH) {
            dragHud = true;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        JOConfig c = JOConfig.get();
        if (dragSlider) { setScaleFromMouse(mx); return true; }
        if (dragHud) {
            c.x = (int) Math.max(0, Math.min(width - 10, c.x + dx));
            c.y = (int) Math.max(0, Math.min(height - 10, c.y + dy));
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragHud = dragSlider = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        JOConfig.get().save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
