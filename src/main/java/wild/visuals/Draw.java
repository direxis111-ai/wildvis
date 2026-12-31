package wild.visuals;

import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

public final class Draw {
    public static void box(MatrixStack ms, VertexConsumer v, float x, float y, float z, float w, float h, float d, int argb) {
        Matrix4f m = ms.peek().getPositionMatrix();
        float a = x - w / 2, b = x + w / 2, c = y - h / 2, e = y + h / 2, f = z - d / 2, g = z + d / 2;
        quad(m, v, argb, 1.0f, a,e,f, a,e,g, b,e,g, b,e,f);
        quad(m, v, argb, 0.5f, a,c,f, b,c,f, b,c,g, a,c,g);
        quad(m, v, argb, 0.8f, a,c,g, b,c,g, b,e,g, a,e,g);
        quad(m, v, argb, 0.8f, b,c,f, a,c,f, a,e,f, b,e,f);
        quad(m, v, argb, 0.65f, a,c,f, a,c,g, a,e,g, a,e,f);
        quad(m, v, argb, 0.65f, b,c,g, b,c,f, b,e,f, b,e,g);
    }

    private static void quad(Matrix4f m, VertexConsumer v, int argb, float s, float... p) {
        int r = (int) (((argb >> 16) & 255) * s), g = (int) (((argb >> 8) & 255) * s), b = (int) ((argb & 255) * s);
        for (int i = 0; i < 12; i += 3) v.vertex(m, p[i], p[i + 1], p[i + 2]).color(r, g, b, argb >>> 24);
    }
}
