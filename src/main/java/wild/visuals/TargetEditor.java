package wild.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class TargetEditor extends Screen {
    private double grabX, grabY;
    private boolean dragging;

    public TargetEditor() { super(Text.literal("Target HUD")); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { c.fill(0, 0, width, height, 0x60000000); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        Config cfg = WildVisuals.config;
        TargetHud.draw(c, client.player);
        String[] labels = {"Głowa: " + (cfg.targetHead ? "Wł." : "Wył."), "Zbroja: " + (cfg.targetArmor ? "Wł." : "Wył."),
                "Kolor: " + Config.ACCENTS[cfg.targetColor], "Reset"};
        for (int i = 0; i < 4; i++) {
            int x = width / 2 - 206 + i * 104;
            Ui.round(c, x, 30, 100, 20, Ui.in(mx, my, x, 30, 100, 20) ? 0xFF262636 : 0xF00F0F16);
            c.drawCenteredTextWithShadow(textRenderer, labels[i], x + 50, 36, 0xFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Przeciągnij HUD myszką, kółkiem zmień rozmiar, ESC zapisuje", width / 2, 12, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Config cfg = WildVisuals.config;
        for (int i = 0; i < 4; i++)
            if (Ui.in(mx, my, width / 2 - 206 + i * 104, 30, 100, 20)) {
                if (i == 0) cfg.targetHead = !cfg.targetHead;
                else if (i == 1) cfg.targetArmor = !cfg.targetArmor;
                else if (i == 2) cfg.targetColor = (cfg.targetColor + 1) % Config.ACCENT.length;
                else { cfg.targetX = 0.54f; cfg.targetY = 0.56f; cfg.targetScale = 1f; }
                return true;
            }
        grabX = mx - cfg.targetX * width;
        grabY = my - cfg.targetY * height;
        dragging = grabX >= 0 && grabY >= 0 && grabX < TargetHud.W * cfg.targetScale && grabY < TargetHud.H * cfg.targetScale;
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) {
            WildVisuals.config.targetX = (float) Math.clamp((mx - grabX) / width, 0, 0.95);
            WildVisuals.config.targetY = (float) Math.clamp((my - grabY) / height, 0, 0.95);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        WildVisuals.config.targetScale = Math.clamp(WildVisuals.config.targetScale + (float) vertical * 0.1f, 0.6f, 2f);
        return true;
    }

    @Override
    public void removed() { WildVisuals.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
