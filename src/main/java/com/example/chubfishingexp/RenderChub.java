package com.example.chubfishingexp;

import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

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
}
