package wild.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class EmoteScreen extends Screen {
    public EmoteScreen() { super(Text.literal("Emotki")); }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { c.fill(0, 0, width, height, 0x50000000); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        for (int i = 0; i < Emotes.NAMES.length; i++) {
            int x = width / 2 - 124 + i * 128, y = height / 2 - 30;
            Ui.round(c, x, y, 120, 60, Ui.in(mx, my, x, y, 120, 60) ? Ui.accent() : 0xE014141C);
            c.drawCenteredTextWithShadow(textRenderer, Emotes.NAMES[i], x + 60, y + 26, 0xFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < Emotes.NAMES.length; i++)
            if (Ui.in(mx, my, width / 2 - 124 + i * 128, height / 2 - 30, 120, 60)) {
                Emotes.play(i);
                close();
                return true;
            }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }
}
