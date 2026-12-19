package com.example.chubfishingexp.client;

import com.example.chubfishingexp.ChubFishingExpansionMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.model.ModelLoader;

import java.util.HashMap;
import java.util.Map;

public final class ChubFishing3DModelsBundle {
    private static final Map<Item, String> FISH_ITEMS = new HashMap<>();
    private static final Map<Item, TackleType> TACKLE_ITEMS = new HashMap<>();
    private static final UnifiedFishingItemRenderer RENDERER = new UnifiedFishingItemRenderer();

    private ChubFishing3DModelsBundle() {
    }

    public static void register(Item item, String id) {
        if (id.startsWith("fish_")) {
            FISH_ITEMS.put(item, id);
        } else if (id.endsWith("_rod") || id.startsWith("rod_") || id.startsWith("feeder_")) {
            TACKLE_ITEMS.put(item, TackleType.ROD);
        } else if (id.startsWith("reel_")) {
            TACKLE_ITEMS.put(item, TackleType.REEL);
        } else if (id.startsWith("line_")) {
            TACKLE_ITEMS.put(item, TackleType.REEL);
        } else {
            TACKLE_ITEMS.put(item, TackleType.ACCESSORY);
        }
        if (FISH_ITEMS.containsKey(item) || TACKLE_ITEMS.containsKey(item)) {
            item.setTileEntityItemStackRenderer(RENDERER);
        }
        ModelLoader.setCustomModelResourceLocation(item, 0,
                new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }

    private enum TackleType {
        ROD,
        REEL,
        ACCESSORY
    }

    public static final class UnifiedFishingItemRenderer extends TileEntityItemStackRenderer {
        private final AnimatedFish3DModel fishModel = new AnimatedFish3DModel();
        private final AnimatedRod3DModel rodModel = new AnimatedRod3DModel();
        private final AnimatedReel3DModel reelModel = new AnimatedReel3DModel();
        private final AnimatedAccessory3DModel accessoryModel = new AnimatedAccessory3DModel();

        @Override
        public void renderByItem(ItemStack stack, float partialTicks) {
            Item item = stack.getItem();
            Minecraft minecraft = Minecraft.getMinecraft();
            EntityPlayer player = minecraft.player;
            float time = (player == null ? 0.0F : player.ticksExisted) + partialTicks;

            GlStateManager.pushMatrix();
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            try {
                String fishId = FISH_ITEMS.get(item);
                if (fishId != null) {
                    minecraft.getTextureManager().bindTexture(texture("fish_" + fishId.substring(5) + "_32"));
                    GlStateManager.translate(0.5F, 0.5F, 0.5F);
                    GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                    GlStateManager.scale(0.82F, 0.82F, 0.82F);
                    float flop = player != null && player.isHandActive()
                            && player.getActiveItemStack().getItem() == item ? 1.0F : 0.25F;
                    float phase = time * 0.28F;
                    fishModel.renderAnimated(0.0625F, phase, flop,
                            "grayling".equals(fishId.substring(5)),
                            "pike".equals(fishId.substring(5)));
                } else {
                    TackleType tackle = TACKLE_ITEMS.get(item);
                    if (tackle == null) {
                        return;
                    }
                    String textureName = item.getRegistryName().getResourcePath();
                    minecraft.getTextureManager().bindTexture(texture(textureName + "_32"));
                    GlStateManager.translate(0.5F, 0.5F, 0.5F);
                    GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
                    if (tackle == TackleType.ROD) {
                        float bend = 0.0F;
                        if (player != null && player.isHandActive()
                                && player.getActiveItemStack().getItem() == item) {
                            bend = MathHelper.clamp(
                                    (stack.getMaxItemUseDuration() - player.getItemInUseCount()) / 18.0F,
                                    0.0F, 1.0F);
                        }
                        float sway = MathHelper.sin(time * 0.07F) * 0.03F;
                        rodModel.renderAnimated(0.0625F, bend, sway, time);
                    } else if (tackle == TackleType.REEL) {
                        GlStateManager.scale(1.15F, 1.15F, 1.15F);
                        reelModel.renderAnimated(0.0625F, time * 0.45F,
                                item.getRegistryName().getResourcePath().endsWith("fuego"));
                    } else {
                        GlStateManager.scale(0.9F, 0.9F, 0.9F);
                        accessoryModel.renderAnimated(0.0625F, time);
                    }
                }
            } finally {
                GlStateManager.disableBlend();
                GlStateManager.disableRescaleNormal();
                GlStateManager.popMatrix();
            }
        }
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(ChubFishingExpansionMod.MOD_ID,
                "textures/items/" + name + ".png");
    }

    public static final class AnimatedFish3DModel extends ModelBase {
        private final ModelRenderer body;
        private final ModelRenderer rear;
        private final ModelRenderer tail;
        private final ModelRenderer dorsal;
        private final ModelRenderer leftFin;
        private final ModelRenderer rightFin;

        public AnimatedFish3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            body = new ModelRenderer(this, 0, 0);
            body.addBox(-2.0F, -2.0F, -5.0F, 4, 4, 8);
            rear = new ModelRenderer(this, 0, 13);
            rear.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 4);
            rear.setRotationPoint(0.0F, 0.0F, 2.0F);
            tail = new ModelRenderer(this, 16, 13);
            tail.addBox(-0.5F, -3.0F, 0.0F, 1, 6, 4);
            tail.setRotationPoint(0.0F, 0.0F, 4.0F);
            dorsal = new ModelRenderer(this, 18, 0);
            dorsal.addBox(-0.5F, -3.0F, -1.0F, 1, 3, 5);
            dorsal.setRotationPoint(0.0F, -1.5F, 0.0F);
            leftFin = new ModelRenderer(this, 20, 8);
            leftFin.addBox(0.0F, 0.0F, -1.0F, 3, 1, 3);
            leftFin.setRotationPoint(1.8F, 0.5F, -1.0F);
            rightFin = new ModelRenderer(this, 20, 8);
            rightFin.mirror = true;
            rightFin.addBox(-3.0F, 0.0F, -1.0F, 3, 1, 3);
            rightFin.setRotationPoint(-1.8F, 0.5F, -1.0F);
            body.addChild(rear);
            rear.addChild(tail);
            body.addChild(dorsal);
            body.addChild(leftFin);
            body.addChild(rightFin);
        }

        public void renderAnimated(float scale, float phase, float amplitude,
                                   boolean tallDorsal, boolean longSnout) {
            dorsal.rotateAngleX = tallDorsal ? -0.12F : 0.0F;
            body.rotateAngleY = MathHelper.sin(phase) * 0.12F * amplitude;
            rear.rotateAngleY = MathHelper.sin(phase - 0.9F) * 0.3F * amplitude;
            tail.rotateAngleY = MathHelper.sin(phase - 1.8F) * 0.5F * amplitude;
            float finFlap = MathHelper.cos(phase * 1.3F) * 0.3F * amplitude;
            leftFin.rotateAngleZ = -0.3F + finFlap;
            rightFin.rotateAngleZ = 0.3F - finFlap;
            body.render(scale);
        }
    }

    public static final class AnimatedRod3DModel extends ModelBase {
        private final ModelRenderer handle;
        private final ModelRenderer reelSeat;
        private final ModelRenderer middle;
        private final ModelRenderer tip;

        public AnimatedRod3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            handle = new ModelRenderer(this, 0, 0);
            handle.addBox(-1.2F, 0.0F, -1.2F, 2, 10, 2);
            handle.setRotationPoint(0.0F, 8.0F, 0.0F);
            reelSeat = new ModelRenderer(this, 10, 0);
            reelSeat.addBox(-1.6F, -1.5F, -2.5F, 3, 3, 3);
            reelSeat.setRotationPoint(0.0F, 6.0F, -1.0F);
            middle = new ModelRenderer(this, 0, 14);
            middle.addBox(-0.7F, -14.0F, -0.7F, 1, 14, 1);
            middle.setRotationPoint(0.0F, 8.0F, 0.0F);
            tip = new ModelRenderer(this, 6, 14);
            tip.addBox(-0.4F, -14.0F, -0.4F, 1, 14, 1);
            tip.setRotationPoint(0.0F, -14.0F, 0.0F);
            middle.addChild(tip);
        }

        public void renderAnimated(float scale, float bend, float sway, float time) {
            middle.rotateAngleX = bend * 0.32F + sway;
            tip.rotateAngleX = bend * 0.78F + MathHelper.sin(time * 0.8F) * bend * 0.08F;
            handle.render(scale);
            reelSeat.render(scale);
            middle.render(scale);
        }
    }

    public static final class AnimatedReel3DModel extends ModelBase {
        private final ModelRenderer body;
        private final ModelRenderer foot;
        private final ModelRenderer spool;
        private final ModelRenderer rotor;
        private final ModelRenderer handle;

        public AnimatedReel3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            body = new ModelRenderer(this, 0, 0);
            body.addBox(-2.0F, -2.5F, -2.0F, 4, 5, 4);
            foot = new ModelRenderer(this, 0, 12);
            foot.addBox(-1.0F, 2.0F, -4.0F, 2, 1, 6);
            spool = new ModelRenderer(this, 16, 0);
            spool.addBox(-2.4F, -5.5F, -2.4F, 5, 3, 5);
            rotor = new ModelRenderer(this, 16, 10);
            rotor.addBox(-3.0F, -3.5F, -0.8F, 6, 1, 2);
            handle = new ModelRenderer(this, 16, 15);
            handle.addBox(2.0F, -1.0F, -0.5F, 4, 1, 1);
            body.addChild(foot);
            body.addChild(spool);
            body.addChild(rotor);
            body.addChild(handle);
        }

        public void renderAnimated(float scale, float rotorAngle, boolean fuegoAccent) {
            rotor.rotateAngleY = rotorAngle;
            handle.rotateAngleZ = rotorAngle * 0.5F;
            spool.rotateAngleZ = fuegoAccent ? 0.06F : 0.0F;
            body.render(scale);
        }
    }

    public static final class AnimatedAccessory3DModel extends ModelBase {
        private final ModelRenderer body;
        private final ModelRenderer accent;
        private final ModelRenderer base;

        public AnimatedAccessory3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            body = new ModelRenderer(this, 0, 0);
            body.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 4);
            accent = new ModelRenderer(this, 0, 12);
            accent.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 1);
            base = new ModelRenderer(this, 12, 12);
            base.addBox(-2.0F, 2.5F, -2.5F, 4, 1, 5);
            body.addChild(accent);
            body.addChild(base);
        }

        public void renderAnimated(float scale, float time) {
            body.rotateAngleY = MathHelper.sin(time * 0.06F) * 0.04F;
            body.render(scale);
        }
    }
}
