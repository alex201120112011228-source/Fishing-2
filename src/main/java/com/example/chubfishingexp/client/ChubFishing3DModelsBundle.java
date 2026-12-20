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
            TACKLE_ITEMS.put(item, TackleType.LINE);
        } else if (id.startsWith("bait_")) {
            TACKLE_ITEMS.put(item, TackleType.BAIT);
        } else if (id.startsWith("gb_") || id.startsWith("groundbait")) {
            TACKLE_ITEMS.put(item, TackleType.GROUNDBAIT);
        } else if (id.startsWith("float_") || id.startsWith("feather_float")) {
            TACKLE_ITEMS.put(item, TackleType.FLOAT);
        } else if (id.startsWith("sonar_") || id.equals("sonar_scanner")) {
            TACKLE_ITEMS.put(item, TackleType.SONAR);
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
        LINE,
        BAIT,
        GROUNDBAIT,
        FLOAT,
        SONAR,
        ACCESSORY
    }

    public static final class UnifiedFishingItemRenderer extends TileEntityItemStackRenderer {
        private final AnimatedFish3DModel fishModel = new AnimatedFish3DModel();
        private final AnimatedRod3DModel rodModel = new AnimatedRod3DModel();
        private final AnimatedReel3DModel reelModel = new AnimatedReel3DModel();
        private final AnimatedLine3DModel lineModel = new AnimatedLine3DModel();
        private final AnimatedBait3DModel baitModel = new AnimatedBait3DModel();
        private final AnimatedGroundbait3DModel groundbaitModel = new AnimatedGroundbait3DModel();
        private final AnimatedFloat3DModel floatModel = new AnimatedFloat3DModel();
        private final AnimatedSonar3DModel sonarModel = new AnimatedSonar3DModel();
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
                            "pike".equals(fishId.substring(5)), fishId);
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
                        rodModel.renderAnimated(0.0625F, bend, sway, time,
                                item.getRegistryName().getResourcePath());
                    } else if (tackle == TackleType.REEL) {
                        GlStateManager.scale(1.15F, 1.15F, 1.15F);
                        reelModel.renderAnimated(0.0625F, time * 0.45F,
                                item.getRegistryName().getResourcePath().endsWith("fuego"));
                    } else if (tackle == TackleType.LINE) {
                        GlStateManager.scale(1.08F, 1.08F, 1.08F);
                        lineModel.renderAnimated(0.0625F, time * 0.32F);
                    } else if (tackle == TackleType.BAIT) {
                        GlStateManager.scale(0.72F, 0.72F, 0.72F);
                        baitModel.renderAnimated(0.0625F, time);
                    } else if (tackle == TackleType.GROUNDBAIT) {
                        GlStateManager.scale(0.88F, 0.88F, 0.88F);
                        groundbaitModel.renderAnimated(0.0625F, time);
                    } else if (tackle == TackleType.FLOAT) {
                        GlStateManager.scale(0.82F, 0.82F, 0.82F);
                        floatModel.renderAnimated(0.0625F, time);
                    } else if (tackle == TackleType.SONAR) {
                        GlStateManager.scale(0.92F, 0.92F, 0.92F);
                        sonarModel.renderAnimated(0.0625F, time);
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
                                   boolean tallDorsal, boolean longSnout, String fishId) {
            dorsal.rotateAngleX = tallDorsal ? -0.12F : 0.0F;
            body.rotateAngleY = MathHelper.sin(phase) * 0.12F * amplitude;
            rear.rotateAngleY = MathHelper.sin(phase - 0.9F) * 0.3F * amplitude;
            tail.rotateAngleY = MathHelper.sin(phase - 1.8F) * 0.5F * amplitude;
            float finFlap = MathHelper.cos(phase * 1.3F) * 0.3F * amplitude;
            leftFin.rotateAngleZ = -0.3F + finFlap;
            rightFin.rotateAngleZ = 0.3F - finFlap;
            GlStateManager.pushMatrix();
            if (fishId.contains("eel")) {
                GlStateManager.scale(0.55F, 0.70F, 1.45F);
            } else if (fishId.contains("catfish") || fishId.contains("sturgeon")) {
                GlStateManager.scale(1.25F, 1.15F, 1.15F);
            } else if (fishId.contains("pike") || fishId.contains("barracuda")
                    || fishId.contains("swordfish") || fishId.contains("marlin")) {
                GlStateManager.scale(0.82F, 0.82F, 1.45F);
            } else if (fishId.contains("whale")) {
                GlStateManager.scale(1.8F, 1.55F, 1.55F);
            } else if (fishId.contains("dace") || fishId.contains("bleak")
                    || fishId.contains("minnow")) {
                GlStateManager.scale(0.65F, 0.65F, 0.95F);
            }
            body.render(scale);
            GlStateManager.popMatrix();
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

        public void renderAnimated(float scale, float bend, float sway, float time, String rodId) {
            float lengthFactor = rodId.contains("feeder") ? 1.25F
                    : rodId.contains("bolognese") ? 1.18F
                    : rodId.contains("workhorse") || rodId.contains("catana") ? 1.10F
                    : rodId.contains("mikado") || rodId.contains("float") ? 0.92F : 1.0F;
            middle.rotateAngleX = (bend * 0.32F + sway) * lengthFactor;
            tip.rotateAngleX = bend * (rodId.contains("feeder") ? 1.05F : 0.78F)
                    + MathHelper.sin(time * 0.8F) * bend * 0.08F;
            GlStateManager.pushMatrix();
            GlStateManager.scale(lengthFactor, lengthFactor, lengthFactor);
            handle.render(scale);
            reelSeat.render(scale);
            middle.render(scale);
            GlStateManager.popMatrix();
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

    public static final class AnimatedLine3DModel extends ModelBase {
        private final ModelRenderer spool;
        private final ModelRenderer sideA;
        private final ModelRenderer sideB;

        public AnimatedLine3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            spool = new ModelRenderer(this, 0, 0);
            spool.addBox(-4.0F, -4.0F, -1.5F, 8, 8, 3);
            sideA = new ModelRenderer(this, 16, 0);
            sideA.addBox(-5.0F, -3.5F, -2.0F, 1, 7, 4);
            sideB = new ModelRenderer(this, 16, 0);
            sideB.addBox(4.0F, -3.5F, -2.0F, 1, 7, 4);
            spool.addChild(sideA);
            spool.addChild(sideB);
        }

        public void renderAnimated(float scale, float phase) {
            spool.rotateAngleZ = phase;
            spool.render(scale);
        }
    }

    public static final class AnimatedBait3DModel extends ModelBase {
        private final ModelRenderer ball;
        private final ModelRenderer hook;

        public AnimatedBait3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            ball = new ModelRenderer(this, 0, 0);
            ball.addBox(-2.5F, -2.5F, -2.5F, 5, 5, 5);
            hook = new ModelRenderer(this, 16, 0);
            hook.addBox(-0.5F, 2.0F, -0.5F, 1, 5, 1);
            hook.rotateAngleZ = 0.45F;
            ball.addChild(hook);
        }

        public void renderAnimated(float scale, float time) {
            ball.rotateAngleY = MathHelper.sin(time * 0.08F) * 0.12F;
            ball.render(scale);
        }
    }

    public static final class AnimatedGroundbait3DModel extends ModelBase {
        private final ModelRenderer bucket;
        private final ModelRenderer rim;

        public AnimatedGroundbait3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            bucket = new ModelRenderer(this, 0, 0);
            bucket.addBox(-3.5F, -3.0F, -3.5F, 7, 6, 7);
            rim = new ModelRenderer(this, 0, 16);
            rim.addBox(-4.0F, -4.0F, -4.0F, 8, 1, 8);
            bucket.addChild(rim);
        }

        public void renderAnimated(float scale, float time) {
            bucket.rotateAngleY = time * 0.035F;
            bucket.render(scale);
        }
    }

    public static final class AnimatedFloat3DModel extends ModelBase {
        private final ModelRenderer body;
        private final ModelRenderer antenna;

        public AnimatedFloat3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            body = new ModelRenderer(this, 0, 0);
            body.addBox(-2.0F, -4.0F, -2.0F, 4, 8, 4);
            antenna = new ModelRenderer(this, 12, 0);
            antenna.addBox(-0.5F, -10.0F, -0.5F, 1, 6, 1);
            body.addChild(antenna);
        }

        public void renderAnimated(float scale, float time) {
            body.rotateAngleZ = MathHelper.sin(time * 0.12F) * 0.08F;
            body.render(scale);
        }
    }

    public static final class AnimatedSonar3DModel extends ModelBase {
        private final ModelRenderer unit;
        private final ModelRenderer screen;
        private final ModelRenderer handle;

        public AnimatedSonar3DModel() {
            textureWidth = 32;
            textureHeight = 32;
            unit = new ModelRenderer(this, 0, 0);
            unit.addBox(-4.0F, -3.0F, -2.0F, 8, 6, 4);
            screen = new ModelRenderer(this, 0, 16);
            screen.addBox(-3.0F, -2.0F, -2.5F, 6, 4, 1);
            handle = new ModelRenderer(this, 16, 16);
            handle.addBox(-1.0F, 3.0F, -1.0F, 2, 5, 2);
            unit.addChild(screen);
            unit.addChild(handle);
        }

        public void renderAnimated(float scale, float time) {
            unit.rotateAngleY = MathHelper.sin(time * 0.06F) * 0.10F;
            unit.render(scale);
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
