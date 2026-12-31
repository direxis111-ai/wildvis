package wild.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class WildVisuals implements ClientModInitializer {
    public static Config config = new Config();
    public static KeyBinding zoom;
    private static KeyBinding menu, inspect, emote;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        menu = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        zoom = key("zoom", GLFW.GLFW_KEY_C);
        inspect = key("inspect", GLFW.GLFW_KEY_V);
        emote = key("emote", GLFW.GLFW_KEY_B);

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient) return ActionResult.PASS;
            hitParticles(entity);
            if (Dummy.is(entity)) { Dummy.hit(player); return ActionResult.FAIL; }
            KillEffects.hit(entity);
            return ActionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            while (inspect.wasPressed()) Knife.inspect();
            while (emote.wasPressed()) if (mc.player != null) mc.setScreen(new EmoteScreen());
            KillEffects.tick(mc);
            Dummy.tick(mc);
            Emotes.tick(mc);
        });
        WorldRenderEvents.AFTER_ENTITIES.register(KillEffects::render);
        HudRenderCallback.EVENT.register((ctx, counter) -> Hud.render(ctx));
    }

    private static void hitParticles(net.minecraft.entity.Entity e) {
        SimpleParticleType[] types = {null, ParticleTypes.HEART, ParticleTypes.FLAME, ParticleTypes.CRIT, ParticleTypes.ELECTRIC_SPARK,
                ParticleTypes.TOTEM_OF_UNDYING, ParticleTypes.NOTE, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SNOWFLAKE};
        var world = MinecraftClient.getInstance().world;
        if (config.particle == 0 || world == null) return;
        for (int i = 0; i < config.amount; i++)
            world.addParticle(types[config.particle], e.getParticleX(0.8), e.getRandomBodyY(), e.getParticleZ(0.8),
                    (Math.random() - 0.5) * 0.3, Math.random() * 0.2, (Math.random() - 0.5) * 0.3);
    }

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.wildvisuals." + name,
                InputUtil.Type.KEYSYM, code, "Wild Visuals"));
    }

    public static Text styleName(Text original) {
        if (config.nickColor == 0 && config.nickFont == 0) return original;
        MutableText t = Text.literal(original.getString());
        return t.styled(s -> {
            if (config.nickColor != 0) s = s.withColor(config.nickRgb());
            return s.withFont(Identifier.ofVanilla(Config.FONTS[config.nickFont]));
        });
    }
}
