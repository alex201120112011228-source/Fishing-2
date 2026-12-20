package com.example.chubfishingexp;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.renderer.GlStateManager;

public class RenderChub extends RenderLiving<EntityChub> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            ChubFishingExpansionMod.MOD_ID, "textures/entity/chub.png");

    public RenderChub(RenderManager manager) {
        super(manager, new ModelChub(), 0.2F);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityChub entity) {
        return TEXTURE;
    }

    @Override
    public void doRender(EntityChub entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y + 0.25F, (float) z);
        GlStateManager.rotate(90.0F - entityYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(entity.isInWater() ? 0.0F : 180.0F, 0.0F, 0.0F, 1.0F);
        super.doRender(entity, 0.0D, 0.0D, 0.0D, 0.0F, partialTicks);
        GlStateManager.popMatrix();
    }
}
