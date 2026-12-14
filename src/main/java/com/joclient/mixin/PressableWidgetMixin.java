package com.joclient.mixin;

import com.joclient.Draw;
import com.joclient.JOConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restyles every vanilla button (and cycling button) in JOClient colors. */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void jo$button(DrawContext ctx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        ClickableWidget w = (ClickableWidget) (Object) this;
        int x = w.getX(), y = w.getY(), bw = w.getWidth(), bh = w.getHeight();
        boolean hover = w.isHovered();
        boolean active = w.active;
        int accent = Draw.argb(JOConfig.get().accent);

        int bg = !active ? 0x90202028 : hover ? 0xE02A2A3C : 0xC0181822;
        Draw.rrect(ctx, x, y, bw, bh, bg);
        if (hover && active) ctx.fill(x + 3, y + bh - 2, x + bw - 3, y + bh - 1, accent);

        int tc = !active ? 0xFF777788 : hover ? 0xFFFFFFFF : 0xFFDDDDE8;
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, w.getMessage(), x + bw / 2, y + (bh - 8) / 2, tc);
        ci.cancel();
    }
}
