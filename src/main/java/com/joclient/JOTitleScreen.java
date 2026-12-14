package com.joclient;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class JOTitleScreen extends Screen {
    private boolean bgDone;

    public JOTitleScreen() {
        super(Text.literal("JOClient"));
    }

    @Override
    protected void init() {
        int bw = 200, bh = 22, step = 26;
        int x = width / 2 - bw / 2;
        int y = height / 2 - 14;

        addDrawableChild(ButtonWidget.builder(Text.literal("Singleplayer"), b -> client.setScreen(new SelectWorldScreen(this)))
                .dimensions(x, y, bw, bh).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Multiplayer"), b -> client.setScreen(new MultiplayerScreen(this)))
                .dimensions(x, y + step, bw, bh).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Options"), b -> client.setScreen(new OptionsScreen(this, client.options)))
                .dimensions(x, y + step * 2, 98, bh).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("JOClient Settings"), b -> client.setScreen(new SettingsScreen(this)))
                .dimensions(x + 102, y + step * 2, 98, bh).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Quit Game"), b -> client.scheduleStop())
                .dimensions(x, y + step * 3 + 4, bw, bh).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        if (bgDone) return;
        JOTheme.drawBackground(ctx, width, height);
        bgDone = true;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        bgDone = false;
        renderBackground(ctx, mx, my, delta);

        TextRenderer tr = textRenderer;
        int accent = Draw.argb(JOConfig.get().accent);

        // Big logo
        float s = 4f;
        int full = tr.getWidth("JOClient");
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f - 80, 0);
        ctx.getMatrices().scale(s, s, 1f);
        ctx.drawText(tr, "JO", -full / 2, 0, accent, true);
        ctx.drawText(tr, "Client", -full / 2 + tr.getWidth("JO"), 0, 0xFFFFFFFF, true);
        ctx.getMatrices().pop();

        String sub = "Fast. Clean. Yours.";
        ctx.drawText(tr, sub, (width - tr.getWidth(sub)) / 2, height / 2 - 38, 0xFF8A8A99, false);

        super.render(ctx, mx, my, delta);

        String ver = FabricLoader.getInstance().getModContainer("joclient")
                .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");
        ctx.drawText(tr, "JOClient v" + ver + "  |  Minecraft 1.21.4", 6, height - 12, 0xFF6A6A7A, false);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
