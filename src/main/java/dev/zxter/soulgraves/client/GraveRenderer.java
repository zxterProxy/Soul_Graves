package dev.zxter.soulgraves.client;
import dev.zxter.soulgraves.GraveEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;

public final class GraveRenderer extends EntityRenderer<GraveEntity> {
    // Four corners in model pixels followed by the UV rectangle from grave_bta.bbmodel.
    private static final int[][] FACES = {
        {-6, 0, -3, -6, 3, -3, 6, 3, -3, 6, 0, -3, 20, 0, 32, 3}, // cube_0 north
        {6, 0, 3, 6, 3, 3, -6, 3, 3, -6, 0, 3, 32, 0, 20, 3}, // cube_0 south
        {-6, 0, 3, -6, 3, 3, -6, 3, -3, -6, 0, -3, 20, 21, 26, 24}, // cube_0 west
        {6, 0, -3, 6, 3, -3, 6, 3, 3, 6, 0, 3, 14, 21, 20, 24}, // cube_0 east
        {-6, 3, -3, -6, 3, 3, 6, 3, 3, 6, 3, -3, 0, 11, 12, 17}, // cube_0 up
        {-6, 0, 3, -6, 0, -3, 6, 0, -3, 6, 0, 3, 12, 11, 24, 17}, // cube_0 down
        {-5, 3, -2, -5, 14, -2, 5, 14, -2, 5, 3, -2, 0, 0, 10, 11}, // cube_1 north
        {5, 3, 2, 5, 14, 2, -5, 14, 2, -5, 3, 2, 10, 0, 20, 11}, // cube_1 south
        {-5, 3, 2, -5, 14, 2, -5, 14, -2, -5, 3, -2, 4, 17, 0, 28}, // cube_1 west
        {5, 3, -2, 5, 14, -2, 5, 14, 2, 5, 3, 2, 0, 17, 4, 28}, // cube_1 east
        {-5, 14, -2, -5, 14, 2, 5, 14, 2, 5, 14, -2, 8, 17, 18, 21}, // cube_1 up
        {-5, 3, 2, -5, 3, -2, 5, 3, -2, 5, 3, 2, 18, 17, 28, 21}, // cube_1 down
        {-3, 14, -2, -3, 16, -2, 3, 16, -2, 3, 14, -2, 24, 10, 30, 12}, // cube_2 north
        {3, 14, 2, 3, 16, 2, -3, 16, 2, -3, 14, 2, 24, 12, 30, 14}, // cube_2 south
        {-3, 14, 2, -3, 16, 2, -3, 16, -2, -3, 14, -2, 24, 14, 28, 16}, // cube_2 west
        {3, 14, -2, 3, 16, -2, 3, 16, 2, 3, 14, 2, 14, 24, 18, 26}, // cube_2 east
        {-3, 16, -2, -3, 16, 2, 3, 16, 2, 3, 16, -2, 20, 6, 26, 10}, // cube_2 up
        {-3, 14, 2, -3, 14, -2, 3, 14, -2, 3, 14, 2, 8, 21, 14, 25}, // cube_2 down
    };
    public void render(TessellatorGeneral t, GraveEntity grave, double x, double y, double z, float yaw, float dt) {
        bindTexture("/assets/soulgraves/textures/grave.png");
        t.startDrawingQuads();
        for (int[] face : FACES) {
            for (int i = 0; i < 4; i++) {
                double u = face[i < 2 ? 14 : 12] / 32.0;
                double v = face[i == 0 || i == 3 ? 15 : 13] / 32.0;
                t.addVertexWithUV(x + face[i*3] / 16.0, y + face[i*3+1] / 16.0,
                        z + face[i*3+2] / 16.0, u, v);
            }
        }
        t.draw();
    }
}
