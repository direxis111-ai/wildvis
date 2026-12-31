package wild.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.util.math.Vec3d;

public final class Emotes {
    public static final String[] NAMES = {"Take the L", "Floss"};
    public static int active = -1;
    private static long start;
    private static Vec3d origin;
    private static Perspective previous;

    public static void play(int emote) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (active < 0) previous = mc.options.getPerspective();
        active = emote;
        start = System.currentTimeMillis();
        origin = mc.player.getPos();
        mc.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
    }

    public static void tick(MinecraftClient mc) {
        if (active < 0) return;
        if (mc.player == null || mc.player.getPos().squaredDistanceTo(origin) > 0.04 || mc.options.attackKey.isPressed()
                || System.currentTimeMillis() - start > 10000) {
            active = -1;
            mc.options.setPerspective(previous);
        }
    }

    public static void pose(BipedEntityModel<?> m) {
        float time = (System.currentTimeMillis() - start) / 1000f;
        if (active == 0) { // Take the L: litera L na czole i kopnięcia na boki
            float beat = (float) Math.sin(time * 11);
            m.rightArm.pitch = -2.35f; m.rightArm.yaw = -0.5f; m.rightArm.roll = -0.15f;
            m.leftArm.pitch = 0.2f; m.leftArm.roll = -0.6f - Math.abs(beat) * 0.3f;
            m.rightLeg.roll = Math.max(0, beat) * 0.9f;
            m.leftLeg.roll = Math.min(0, beat) * 0.9f;
            m.head.roll = beat * 0.15f;
        } else { // Floss: proste ręce na boki, raz przed, raz za ciałem, biodra w przeciwną stronę
            float swing = (float) Math.sin(time * 9);
            float front = Math.sin(time * 4.5f) >= 0 ? -0.55f : 0.55f;
            m.rightArm.pitch = front; m.leftArm.pitch = -front;
            m.rightArm.roll = swing * 0.9f; m.leftArm.roll = swing * 0.9f;
            m.body.roll = swing * 0.12f;
            m.rightLeg.roll = -swing * 0.14f; m.leftLeg.roll = -swing * 0.14f;
        }
    }
}
