package wild.visuals;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import java.util.UUID;

// manekin istnieje tylko po stronie klienta, serwer o nim nie wie
public final class Dummy {
    private static OtherClientPlayerEntity entity;
    private static Vec3d pos;
    private static int invulnerable, respawn, idle;

    public static boolean exists() { return pos != null; }
    public static boolean is(Entity e) { return e != null && e == entity; }

    public static void toggle(MinecraftClient mc) {
        if (exists()) { remove(mc); return; }
        Vec3d look = Vec3d.fromPolar(0, mc.player.getYaw());
        pos = mc.player.getPos().add(look.multiply(3));
        spawn(mc);
    }

    private static void spawn(MinecraftClient mc) {
        entity = new OtherClientPlayerEntity(mc.world, new GameProfile(UUID.randomUUID(), "Manekin"));
        entity.setId(-4242);
        entity.refreshPositionAndAngles(pos.x, pos.y, pos.z, mc.player.getYaw() + 180, 0);
        entity.setHeadYaw(mc.player.getYaw() + 180);
        entity.setBodyYaw(mc.player.getYaw() + 180);
        entity.setHealth(20);
        mc.world.addEntity(entity);
    }

    private static void remove(MinecraftClient mc) {
        if (entity != null && mc.world != null) mc.world.removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
        entity = null;
        pos = null;
        respawn = 0;
    }

    public static void hit(PlayerEntity player) {
        if (invulnerable > 0 || entity == null) return;
        float cooldown = player.getAttackCooldownProgress(0.5f);
        float damage = (float) player.getAttributeValue(EntityAttributes.ATTACK_DAMAGE) * (0.2f + cooldown * cooldown * 0.8f);
        if (cooldown > 0.9f && player.fallDistance > 0 && !player.isOnGround()) damage *= 1.5f;
        float hp = entity.getHealth() - damage;
        invulnerable = 10;
        idle = 0;
        entity.animateDamage(player.getYaw());
        MinecraftClient mc = MinecraftClient.getInstance();
        mc.world.playSound(pos.x, pos.y, pos.z, SoundEvents.ENTITY_PLAYER_HURT, SoundCategory.PLAYERS, 1f, 1f, false);
        if (hp <= 0 && WildVisuals.config.mortal) {
            KillEffects.start(mc, entity);
            mc.world.removeEntity(entity.getId(), Entity.RemovalReason.DISCARDED);
            entity = null;
            respawn = 130;
        } else entity.setHealth(Math.max(1f, hp));
    }

    public static void tick(MinecraftClient mc) {
        if (!exists()) return;
        if (mc.world == null || mc.player == null || (entity != null && entity.getWorld() != mc.world)) {
            entity = null; pos = null; respawn = 0; return;
        }
        if (invulnerable > 0) invulnerable--;
        if (entity == null) {
            if (--respawn <= 0) spawn(mc);
            return;
        }
        entity.setVelocity(Vec3d.ZERO);
        entity.setPosition(pos);
        if (++idle > 100) entity.setHealth(20);
    }
}
