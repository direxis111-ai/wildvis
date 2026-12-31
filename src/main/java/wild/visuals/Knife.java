package wild.visuals;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public final class Knife {
    private static long inspectStart;
    private static int swings;
    private static float lastSwing;

    public static void inspect() { inspectStart = System.currentTimeMillis(); }

    public static void render(MatrixStack ms, VertexConsumerProvider consumers, float swing, float equip) {
        VertexConsumer v = consumers.getBuffer(RenderLayer.getDebugQuads());
        if (swing > 0 && lastSwing == 0) swings++;
        lastSwing = swing;
        float s = MathHelper.sin(MathHelper.sqrt(swing) * (float) Math.PI);
        int side = swings % 2 == 0 ? 1 : -1; // naprzemienne cięcia
        float inspect = (System.currentTimeMillis() - inspectStart) / 1800f;

        ms.push();
        ms.translate(0.46f - s * 0.35f, -0.42f - equip * 0.6f + s * 0.08f * side, -0.75f - s * 0.15f);
        ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-20 + s * 45));
        ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15 + s * 65 * side));
        ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-s * 40));
        if (inspect < 1f) {
            float ease = inspect * inspect * (3 - 2 * inspect);
            ms.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(ease * 1080)); // kręcenie na palcu
            ms.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(inspect * (float) Math.PI) * 70));
        }
        // ręka i rękojeść
        Draw.box(ms, v, 0.07f, -0.2f, 0.08f, 0.13f, 0.22f, 0.4f, 0xFFC68E6E);
        Draw.box(ms, v, 0, -0.1f, 0, 0.05f, 0.22f, 0.07f, 0xFF23252B);
        // pierścień
        Draw.box(ms, v, 0, -0.29f, 0, 0.03f, 0.025f, 0.11f, 0xFF8A93A6);
        Draw.box(ms, v, 0, -0.22f, 0, 0.03f, 0.025f, 0.11f, 0xFF8A93A6);
        Draw.box(ms, v, 0, -0.255f, -0.047f, 0.03f, 0.07f, 0.025f, 0xFF8A93A6);
        Draw.box(ms, v, 0, -0.255f, 0.047f, 0.03f, 0.07f, 0.025f, 0xFF8A93A6);
        // zakrzywione ostrze z segmentów
        int color = Config.BLADE[WildVisuals.config.knife];
        ms.translate(0, 0.01f, 0);
        for (int i = 0; i < 9; i++) {
            ms.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10));
            float w = 0.11f - i * 0.011f;
            Draw.box(ms, v, 0, 0.025f, 0, 0.022f, 0.056f, w, color);
            Draw.box(ms, v, 0, 0.025f, -w / 2, 0.012f, 0.056f, 0.012f, 0xFFE8F4FF);
            ms.translate(0, 0.05f, 0);
        }
        ms.pop();
    }
}
