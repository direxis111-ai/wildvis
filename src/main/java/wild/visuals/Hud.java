package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import java.util.ArrayDeque;

public final class Hud {
    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasDown;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        Config c = WildVisuals.config;
        long now = System.currentTimeMillis();
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasDown) CLICKS.add(now);
        wasDown = down;
        while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

        var entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int y = 6;
        if (c.fps) y = line(ctx, mc, y, mc.getCurrentFps() + " FPS");
        if (c.ping) y = line(ctx, mc, y, (entry == null ? 0 : entry.getLatency()) + " ms");
        if (c.xyz) y = line(ctx, mc, y, String.format("XYZ %.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        if (c.cps) y = line(ctx, mc, y, CLICKS.size() + " CPS");
        if (c.dir) y = line(ctx, mc, y, "Kierunek: " + mc.player.getHorizontalFacing().asString());
        if (c.clock) y = line(ctx, mc, y, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
        if (c.keys) {
            var o = mc.options;
            key(ctx, mc, o.forwardKey, "W", 28, y, 20);
            key(ctx, mc, o.leftKey, "A", 6, y + 22, 20);
            key(ctx, mc, o.backKey, "S", 28, y + 22, 20);
            key(ctx, mc, o.rightKey, "D", 50, y + 22, 20);
            key(ctx, mc, o.jumpKey, "___", 6, y + 44, 64);
        }
        if (c.target && !(mc.currentScreen instanceof TargetEditor)) TargetHud.render(ctx);
    }

    private static int line(DrawContext ctx, MinecraftClient mc, int y, String s) {
        panel(ctx, mc, 6, y, s);
        return y + 16;
    }

    private static void panel(DrawContext ctx, MinecraftClient mc, int x, int y, String s) {
        ctx.fill(x, y, x + mc.textRenderer.getWidth(s) + 8, y + 14, 0xA0101018);
        ctx.drawTextWithShadow(mc.textRenderer, s, x + 4, y + 3, 0xFFFFFF);
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String s, int x, int y, int w) {
        ctx.fill(x, y, x + w, y + 20, k.isPressed() ? 0xC03DBBFF : 0xA0101018);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, s, x + w / 2, y + 6, 0xFFFFFF);
    }
}
