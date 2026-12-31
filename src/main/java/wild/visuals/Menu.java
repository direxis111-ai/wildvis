package wild.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.function.*;

public class Menu extends Screen {
    private record Row(String name, Supplier<String> value, BooleanSupplier on, IntConsumer click) {}
    private static final String[] TABS = {"Walka", "Ogólne", "Wygląd", "Szafka", "Kill efekty"};
    private static int tab;
    private int scroll;

    public Menu() { super(Text.literal("Wild Visuals")); }

    private Row toggle(String name, BooleanSupplier get, Consumer<Boolean> set) {
        return new Row(name, () -> get.getAsBoolean() ? "Wł." : "Wył.", get, d -> set.accept(!get.getAsBoolean()));
    }

    private Row cycle(String name, String[] values, IntSupplier get, IntConsumer set) {
        return new Row(name, () -> values[Math.floorMod(get.getAsInt(), values.length)], () -> false,
                d -> set.accept(Math.floorMod(get.getAsInt() + d, values.length)));
    }

    private Row action(String name, String value, Runnable run) {
        return new Row(name, () -> value, () -> false, d -> run.run());
    }

    private List<Row> rows() {
        Config c = WildVisuals.config;
        List<Row> r = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                r.add(toggle("Target HUD", () -> c.target, b -> c.target = b));
                r.add(action("Edytor Target HUD", "Otwórz", () -> client.setScreen(new TargetEditor())));
                r.add(cycle("Cząsteczki po ciosie", Config.PARTICLES, () -> c.particle, i -> c.particle = i));
                r.add(cycle("Ilość cząsteczek", new String[]{"4", "8", "16", "32"},
                        () -> Integer.numberOfTrailingZeros(c.amount) - 2, i -> c.amount = 4 << i));
                r.add(action("Manekin", Dummy.exists() ? "Usuń" : "Postaw", () -> Dummy.toggle(client)));
                r.add(toggle("Manekin do zabicia", () -> c.mortal, b -> c.mortal = b));
            }
            case 1 -> {
                r.add(toggle("FPS", () -> c.fps, b -> c.fps = b));
                r.add(toggle("Ping", () -> c.ping, b -> c.ping = b));
                r.add(toggle("Koordynaty", () -> c.xyz, b -> c.xyz = b));
                r.add(toggle("CPS", () -> c.cps, b -> c.cps = b));
                r.add(toggle("Klawisze", () -> c.keys, b -> c.keys = b));
                r.add(toggle("Kierunek", () -> c.dir, b -> c.dir = b));
                r.add(toggle("Zegar", () -> c.clock, b -> c.clock = b));
                r.add(toggle("Zoom (C)", () -> c.zoom, b -> c.zoom = b));
            }
            case 2 -> {
                r.add(cycle("Niebo", Config.SKIES, () -> c.sky, i -> c.sky = i));
                r.add(cycle("Pora dnia", Config.TIMES, () -> c.time, i -> c.time = i));
                r.add(cycle("Kolor interfejsu", Config.ACCENTS, () -> c.targetColor, i -> c.targetColor = i));
            }
            case 3 -> {
                r.add(cycle("Talon", Config.KNIVES, () -> c.knife, i -> c.knife = i));
                r.add(cycle("Peleryna", Config.CAPES, () -> c.cape, i -> c.cape = i));
                r.add(cycle("Kolor nicku", Config.COLORS, () -> c.nickColor, i -> c.nickColor = i));
                r.add(cycle("Czcionka nicku", Config.FONTS, () -> c.nickFont, i -> c.nickFont = i));
            }
            default -> {
                for (int i = 0; i < Config.EFFECTS.length; i++) {
                    int n = i;
                    r.add(new Row(Config.EFFECTS[i], () -> c.killEffect == n ? "Wybrany" : "", () -> c.killEffect == n, d -> c.killEffect = n));
                }
                r.add(action("Przetestuj na manekinie", Dummy.exists() ? "Usuń" : "Postaw", () -> Dummy.toggle(client)));
            }
        }
        return r;
    }

    private int left() { return width / 2 - 190; }
    private int top() { return height / 2 - 110; }

    @Override
    public void renderBackground(DrawContext c, int mx, int my, float delta) { c.fill(0, 0, width, height, 0x80000000); }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        int x = left(), y = top();
        Ui.round(c, x, y, 380, 220, 0xF20F0F16);
        c.drawTextWithShadow(textRenderer, "WILD VISUALS", x + 14, y + 12, Ui.accent());
        for (int i = 0; i < TABS.length; i++) {
            int ty = y + 34 + i * 24;
            if (i == tab) Ui.round(c, x + 8, ty, 90, 20, Ui.accent());
            else if (Ui.in(mx, my, x + 8, ty, 90, 20)) Ui.round(c, x + 8, ty, 90, 20, 0x30FFFFFF);
            c.drawTextWithShadow(textRenderer, TABS[i], x + 16, ty + 6, 0xFFFFFF);
        }
        c.enableScissor(x + 106, y + 8, x + 372, y + 212);
        List<Row> rows = rows();
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int ry = y + 10 + i * 26 - scroll;
            boolean hover = Ui.in(mx, my, x + 108, ry, 262, 22);
            Ui.round(c, x + 108, ry, 262, 22, hover ? 0xFF262636 : 0xFF191924);
            if (r.on.getAsBoolean()) c.fill(x + 108, ry + 3, x + 111, ry + 19, Ui.accent());
            c.drawTextWithShadow(textRenderer, r.name, x + 118, ry + 7, 0xFFFFFF);
            String v = r.value.get();
            c.drawTextWithShadow(textRenderer, v, x + 360 - textRenderer.getWidth(v), ry + 7, r.on.getAsBoolean() ? Ui.accent() : 0xA0A0B4);
        }
        c.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = left(), y = top();
        for (int i = 0; i < TABS.length; i++)
            if (Ui.in(mx, my, x + 8, y + 34 + i * 24, 90, 20)) { tab = i; scroll = 0; return true; }
        if (Ui.in(mx, my, x + 108, y + 8, 262, 204)) {
            List<Row> rows = rows();
            for (int i = 0; i < rows.size(); i++)
                if (Ui.in(mx, my, x + 108, y + 10 + i * 26 - scroll, 262, 22)) {
                    rows.get(i).click.accept(button == 1 ? -1 : 1);
                    return true;
                }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scroll = Math.clamp(scroll - (int) (vertical * 18), 0, Math.max(0, rows().size() * 26 - 200));
        return true;
    }

    @Override
    public void removed() { WildVisuals.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
