package com.williamriegler.ceie.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.williamriegler.ceie.ThunderBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;

/** Small branching bolts rendered entirely inside the glass, refreshed every three ticks. */
public final class ThunderBlockRenderer implements BlockEntityRenderer<ThunderBlockEntity> {
    public ThunderBlockRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(ThunderBlockEntity block, float partialTick, PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        if (block.getLevel() == null) return;
        long frame = block.getLevel().getGameTime() / 3;
        RandomSource random = RandomSource.create(frame * 3129871L ^ block.getBlockPos().asLong());
        VertexConsumer vertices = buffers.getBuffer(RenderType.lightning());
        Matrix4f matrix = poses.last().pose();
        for (int bolt = 0; bolt < 3; bolt++) {
            float x = 0.25f + random.nextFloat() * 0.5f;
            float z = 0.25f + random.nextFloat() * 0.5f;
            for (int segment = 0; segment < 6; segment++) {
                float nextX = Math.clamp(x + (random.nextFloat() - 0.5f) * 0.32f, 0.12f, 0.88f);
                float nextZ = Math.clamp(z + (random.nextFloat() - 0.5f) * 0.32f, 0.12f, 0.88f);
                float y = 0.88f - segment * 0.125f;
                ribbon(vertices, matrix, x, y, z, nextX, y - 0.125f, nextZ, 0.025f, 0.35f);
                ribbon(vertices, matrix, x, y, z, nextX, y - 0.125f, nextZ, 0.006f, 0.95f);
                if (segment == 2 || segment == 4) {
                    ribbon(vertices, matrix, nextX, y - 0.125f, nextZ,
                            Math.clamp(nextX + (random.nextFloat() - 0.5f) * 0.5f, 0.1f, 0.9f),
                            y - 0.23f, Math.clamp(nextZ + (random.nextFloat() - 0.5f) * 0.5f, 0.1f, 0.9f), 0.009f, 0.65f);
                }
                x = nextX;
                z = nextZ;
            }
        }
    }

    private static void ribbon(VertexConsumer v, Matrix4f m, float x, float y, float z, float ex, float ey, float ez, float width, float alpha) {
        // Crossed, double-sided ribbons keep each bolt visible from every side.
        for (int axis = 0; axis < 2; axis++) {
            float dx = axis == 0 ? width : 0;
            float dz = axis == 1 ? width : 0;
            vertex(v, m, x - dx, y, z - dz, alpha);
            vertex(v, m, ex - dx, ey, ez - dz, alpha);
            vertex(v, m, ex + dx, ey, ez + dz, alpha);
            vertex(v, m, x + dx, y, z + dz, alpha);
            vertex(v, m, x + dx, y, z + dz, alpha);
            vertex(v, m, ex + dx, ey, ez + dz, alpha);
            vertex(v, m, ex - dx, ey, ez - dz, alpha);
            vertex(v, m, x - dx, y, z - dz, alpha);
        }
    }

    private static void vertex(VertexConsumer v, Matrix4f m, float x, float y, float z, float alpha) {
        v.addVertex(m, x, y, z).setColor(0.7f, 0.87f, 1f, alpha);
    }
}
