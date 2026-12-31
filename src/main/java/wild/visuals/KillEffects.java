package wild.visuals;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.sound.SoundEvent;
import java.util.*;

public final class KillEffects {
    private record Fx(int type, Vec3d pos, int victim, long start) {}
    private static final List<Fx> ACTIVE = new ArrayList<>();
    private static final Map<LivingEntity, Long> HIT = new HashMap<>();
    public static final Set<Integer> HIDDEN = new HashSet<>();
    private static final long LENGTH = 110;
    private static long ticks;

    public static void hit(Entity e) {
        if (e instanceof LivingEntity l && l.isAlive()) HIT.put(l, ticks);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.world == null) { HIT.clear(); ACTIVE.clear(); HIDDEN.clear(); return; }
        ticks++;
        var it = HIT.entrySet().iterator();
        while (it.hasNext()) {
            var en = it.next();
            LivingEntity l = en.getKey();
            if (l.isDead()) { start(mc, l); it.remove(); }
            else if (ticks - en.getValue() > 100 || l.isRemoved()) it.remove();
        }
        for (Fx f : ACTIVE) particles(f, ticks - f.start);
        ACTIVE.removeIf(f -> {
            boolean done = ticks - f.start > LENGTH;
            if (done) HIDDEN.remove(f.victim);
            return done;
        });
    }

    public static void start(MinecraftClient mc, LivingEntity l) {
        int type = WildVisuals.config.killEffect;
        if (type == 0) return;
        Vec3d p = l.getPos();
        if (type == 3) {
            for (int i = 0; i < 3; i++) {
                LightningEntity bolt = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
                bolt.refreshPositionAfterTeleport(p.add((i - 1) * 0.6, 0, 0));
                bolt.setCosmetic(true);
                bolt.setId(-1000 - (int) ((ticks * 3 + i) % 3000));
                mc.world.addEntity(bolt);
            }
            burst(ParticleTypes.ELECTRIC_SPARK, p.add(0, 1, 0), 60, 0.6);
            return;
        }
        HIDDEN.add(l.getId());
        ACTIVE.add(new Fx(type, p, l.getId(), ticks));
        sound(p, switch (type) {
            case 2 -> SoundEvents.BLOCK_BELL_USE;
            case 5 -> SoundEvents.BLOCK_PORTAL_TRIGGER;
            case 6 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
            case 7 -> SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH;
            default -> SoundEvents.BLOCK_BEACON_ACTIVATE;
        });
    }

    private static void sound(Vec3d p, SoundEvent s) {
        MinecraftClient.getInstance().world.playSound(p.x, p.y, p.z, s, SoundCategory.PLAYERS, 1f, 1f, false);
    }

    private static void burst(ParticleEffect type, Vec3d p, int n, double speed) {
        var world = MinecraftClient.getInstance().world;
        for (int i = 0; i < n; i++)
            world.addParticle(type, p.x, p.y, p.z, (Math.random() - 0.5) * speed, (Math.random() - 0.3) * speed, (Math.random() - 0.5) * speed);
    }

    // cząsteczki i dźwięki w rytmie ticków
    private static void particles(Fx f, long age) {
        var world = MinecraftClient.getInstance().world;
        Vec3d p = f.pos;
        double a = age * 0.6;
        switch (f.type) {
            case 1 -> { if (age > 28 && age < 80) burst(ParticleTypes.END_ROD, p.add(0, 0.2, 0), 3, 0.2); }
            case 2 -> {
                if (age > 45 && age % 3 == 0) burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.add(0, 0.1, 0), 2, 0.08);
                if (age % 25 == 0) sound(p, SoundEvents.BLOCK_BELL_USE);
            }
            case 4 -> {
                for (int i = 0; i < 4; i++) {
                    double b = a + i * Math.PI / 2;
                    world.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.x + Math.cos(b), p.y + age * 0.05, p.z + Math.sin(b), 0, 0.02, 0);
                }
                world.addParticle(ParticleTypes.SOUL, p.x, p.y + 1, p.z, 0, 0.1, 0);
            }
            case 5 -> {
                if (age < 85) for (int i = 0; i < 6; i++) {
                    double b = a + i, r = 3 * Math.random() + 0.5;
                    world.addParticle(ParticleTypes.PORTAL, p.x, p.y + 1.6, p.z, Math.cos(b) * r, Math.random() - 0.5, Math.sin(b) * r);
                }
                if (age == 90) { burst(ParticleTypes.END_ROD, p.add(0, 1.6, 0), 80, 0.8); sound(p, SoundEvents.ENTITY_ENDERMAN_TELEPORT); }
            }
            case 6 -> { if (age % 4 == 0) burst(ParticleTypes.END_ROD, p.add(0, 1 + age * 0.04, 0), 3, 0.15); }
            case 7 -> {
                double y = rocketY(age / (float) LENGTH);
                if (age > 20 && age < 85) burst(ParticleTypes.FLAME, p.add(0, y - 0.2, 0), 8, 0.15);
                if (age == 85) {
                    burst(ParticleTypes.FIREWORK, p.add(0, y + 1, 0), 120, 0.9);
                    sound(p, SoundEvents.ENTITY_FIREWORK_ROCKET_LARGE_BLAST);
                }
            }
            case 8 -> {
                if (age == 30) {
                    burst(ParticleTypes.CLOUD, p.add(0, 0.2, 0), 50, 0.5);
                    burst(ParticleTypes.CRIT, p.add(0, 0.5, 0), 40, 1.2);
                    sound(p, SoundEvents.BLOCK_ANVIL_LAND);
                }
            }
            default -> {}
        }
    }

    public static void render(WorldRenderContext ctx) {
        if (ACTIVE.isEmpty() || ctx.consumers() == null) return;
        MatrixStack ms = ctx.matrixStack();
        Vec3d cam = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        VertexConsumer v = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        for (Fx f : ACTIVE) {
            float t = Math.min(1f, (ticks - f.start + delta) / LENGTH);
            ms.push();
            ms.translate(f.pos.x - cam.x, f.pos.y - cam.y, f.pos.z - cam.z);
            switch (f.type) {
                case 1 -> ufo(ms, v, t);
                case 2 -> funeral(ms, v, t);
                case 5 -> hole(ms, v, t);
                case 6 -> angel(ms, v, t);
                case 7 -> rocket(ms, v, t);
                case 8 -> anvil(ms, v, t);
                default -> {}
            }
            ms.pop();
        }
    }

    private static void figure(MatrixStack ms, VertexConsumer v, float y, int color) {
        Draw.box(ms, v, -0.13f, y + 0.37f, 0, 0.22f, 0.74f, 0.22f, color);
        Draw.box(ms, v, 0.13f, y + 0.37f, 0, 0.22f, 0.74f, 0.22f, color);
        Draw.box(ms, v, 0, y + 1.11f, 0, 0.5f, 0.74f, 0.25f, color);
        Draw.box(ms, v, 0, y + 1.73f, 0, 0.48f, 0.48f, 0.48f, color);
    }

    private static void disc(MatrixStack ms, VertexConsumer v, float y, float size, float h, int color) {
        ms.push();
        for (int i = 0; i < 6; i++) {
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(15));
            Draw.box(ms, v, 0, y + i * 0.001f, 0, size, h, size, color);
        }
        ms.pop();
    }

    private static void ufo(MatrixStack ms, VertexConsumer v, float t) {
        float in = Math.min(1f, t / 0.25f), out = Math.max(0f, (t - 0.75f) / 0.25f);
        float lift = Math.clamp((t - 0.25f) / 0.5f, 0f, 1f);
        float y = 5f + (1 - in) * (1 - in) * 20f + out * out * out * 45f;
        if (t < 0.75f) {
            ms.push();
            ms.translate(0, lift * (y - 1.5f), 0);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(lift * 900));
            float k = 1 - lift * 0.7f;
            ms.scale(k, k, k);
            figure(ms, v, 0, 0xDD7CFFB0);
            ms.pop();
        }
        if (t > 0.22f && t < 0.76f) {
            for (int i = 0; i < 10; i++)
                disc(ms, v, y - 0.4f - (i + 0.5f) * (y - 0.4f) / 10f, 0.9f + i * 0.13f, 0.04f, 0x5566FFCC);
            disc(ms, v, 0.03f, 2.6f, 0.04f, 0x8066FFCC);
        }
        ms.push();
        ms.translate(0, y, 0);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 900));
        disc(ms, v, -0.3f, 1.7f, 0.25f, 0xFF3A4054);
        disc(ms, v, 0, 3.6f, 0.22f, 0xFFAAB3C8);
        disc(ms, v, 0.2f, 2.4f, 0.2f, 0xFF6E778F);
        disc(ms, v, 0.55f, 1.3f, 0.5f, 0x9955DDFF);
        disc(ms, v, 0.9f, 0.8f, 0.2f, 0x9999EEFF);
        for (int i = 0; i < 12; i++) {
            Draw.box(ms, v, 1.9f, 0, 0, 0.2f, 0.2f, 0.2f, (i + (int) (t * 60)) % 2 == 0 ? 0xFFFFEE55 : 0xFFFF4488);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30));
        }
        ms.pop();
    }

    // trumniarze niosą trumnę, tańczą i opuszczają ją do grobu
    private static void funeral(MatrixStack ms, VertexConsumer v, float t) {
        float sink = Math.max(0f, (t - 0.55f) / 0.45f) * 2.2f;
        float bob = t < 0.55f ? Math.abs((float) Math.sin(t * 50)) * 0.25f : 0;
        float sway = t < 0.55f ? (float) Math.sin(t * 25) * 0.3f : 0;
        if (t > 0.45f) disc(ms, v, 0.02f, 2f, 0.03f, 0xE0050505);
        ms.push();
        ms.translate(sway, 0, 0);
        for (int sx = -1; sx <= 1; sx += 2)
            for (int sz = -1; sz <= 1; sz += 2) {
                ms.push();
                ms.translate(sx * (0.75f + sink * 0.4f), 0, sz * 0.65f);
                ms.scale(0.75f, 0.75f, 0.75f);
                figure(ms, v, bob, 0xFF15151A);
                Draw.box(ms, v, 0, bob + 2.1f, 0, 0.4f, 0.3f, 0.4f, 0xFF050505);
                ms.pop();
            }
        ms.translate(0, 1.35f + bob - (t > 0.45f ? Math.min(1f, (t - 0.45f) * 10) * 0.9f : 0) - sink, 0);
        if (t < 0.93f) {
            Draw.box(ms, v, 0, 0, 0, 0.8f, 0.45f, 2.1f, 0xFF5A3418);
            Draw.box(ms, v, 0, 0.28f, 0, 0.92f, 0.12f, 2.22f, 0xFF7A4A24);
            Draw.box(ms, v, 0, 0.36f, 0, 0.12f, 0.05f, 1.1f, 0xFFE8C45A);
            Draw.box(ms, v, 0, 0.36f, -0.25f, 0.5f, 0.05f, 0.12f, 0xFFE8C45A);
        }
        ms.pop();
        if (t > 0.75f) {
            float up = Math.min(1f, (t - 0.75f) * 8);
            Draw.box(ms, v, 0, up * 0.55f, -1.3f, 0.8f, up * 1.1f, 0.18f, 0xFF777C86);
            Draw.box(ms, v, 0, up * 0.75f, -1.2f, 0.45f, 0.1f, 0.03f, 0xFF33363D);
            Draw.box(ms, v, 0, up * 0.7f, -1.2f, 0.1f, 0.45f, 0.03f, 0xFF33363D);
        }
    }

    private static void hole(MatrixStack ms, VertexConsumer v, float t) {
        float size = Math.min(1f, t * 4) * Math.clamp((0.85f - t) * 8, 0f, 1f);
        float pull = Math.clamp((t - 0.25f) / 0.55f, 0f, 1f);
        if (pull < 1) {
            ms.push();
            ms.translate(0, pull * 1.6f, 0);
            ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(pull * pull * 1400));
            ms.scale(1 - pull, 1 + pull * 1.5f, 1 - pull);
            figure(ms, v, -pull, 0xDDB58CFF);
            ms.pop();
        }
        ms.push();
        ms.translate(0, 1.6f, 0);
        ms.scale(size, size, size);
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18));
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(t * 1500));
        disc(ms, v, 0, 2.6f, 0.04f, 0x88FF8A30);
        disc(ms, v, 0.03f, 1.8f, 0.05f, 0xBB9B4DFF);
        for (int i = 0; i < 3; i++) {
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(60));
            disc(ms, v, 0, 0.75f, 0.75f, 0xEE050008);
        }
        ms.pop();
    }

    private static void angel(MatrixStack ms, VertexConsumer v, float t) {
        float y = t * t * 12;
        float flap = (float) Math.sin(t * 45) * 30;
        figure(ms, v, y, 0xBBFFFFFF);
        disc(ms, v, y + 2.25f, 0.6f, 0.07f, 0xFFFFD84D);
        for (int side = -1; side <= 1; side += 2) {
            ms.push();
            ms.translate(0, y + 1.3f, 0.2f);
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(side * flap));
            for (int i = 0; i < 6; i++)
                Draw.box(ms, v, side * (0.35f + i * 0.24f), 0.1f * i - i * i * 0.012f, 0, 0.22f, 0.9f - i * 0.11f, 0.06f, 0xEEF4F8FF);
            ms.pop();
        }
    }

    private static float rocketY(float t) {
        float k = Math.max(0f, t - 0.2f);
        return k * k * 45f;
    }

    private static void rocket(MatrixStack ms, VertexConsumer v, float t) {
        if (t > 0.77f) return;
        ms.push();
        ms.translate(t < 0.2f ? Math.sin(t * 600) * 0.04 : 0, rocketY(t), 0);
        figure(ms, v, 0, 0xCCFFB070);
        Draw.box(ms, v, 0, 1.1f, 0.45f, 0.45f, 1.6f, 0.45f, 0xFFD83A3A);
        Draw.box(ms, v, 0, 2.05f, 0.45f, 0.3f, 0.3f, 0.3f, 0xFFEEEEEE);
        Draw.box(ms, v, 0, 2.3f, 0.45f, 0.14f, 0.22f, 0.14f, 0xFFEEEEEE);
        Draw.box(ms, v, 0, 0.45f, 0.45f, 0.9f, 0.4f, 0.1f, 0xFF333844);
        ms.pop();
    }

    private static void anvil(MatrixStack ms, VertexConsumer v, float t) {
        float fall = Math.min(1f, t / 0.27f);
        float y = (1 - fall * fall) * 10f + (t < 0.27f ? 1.95f : 0);
        if (t < 0.27f) figure(ms, v, 0, 0xCCFF7070);
        else {
            disc(ms, v, 0.03f, 1.8f, 0.04f, 0xAA8B0F1A);
            disc(ms, v, 0.07f, 1.1f, 0.05f, 0xCCB01522);
        }
        Draw.box(ms, v, 0, y + 0.15f, 0, 1.1f, 0.3f, 0.8f, 0xFF3A3A40);
        Draw.box(ms, v, 0, y + 0.5f, 0, 0.55f, 0.4f, 0.4f, 0xFF45454C);
        Draw.box(ms, v, 0, y + 0.95f, 0, 1.6f, 0.5f, 0.75f, 0xFF52525A);
    }
}
