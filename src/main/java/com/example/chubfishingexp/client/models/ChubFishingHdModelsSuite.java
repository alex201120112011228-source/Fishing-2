package com.example.chubfishingexp.client.models;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ChubFishingHdModelsSuite {
    private ChubFishingHdModelsSuite() {
    }

    public static final class ModelIzhPlaneta2SidecarHd extends ModelBase {
        private final ModelRenderer root;
        private final ModelRenderer frontFork;
        private final ModelRenderer frontWheelPivot;
        private final ModelRenderer rearWheelPivot;
        private final ModelRenderer sidecarWheelPivot;
        private final ModelRenderer sidecarRodBundle;

        public ModelIzhPlaneta2SidecarHd() {
            textureWidth = 64;
            textureHeight = 64;
            root = new ModelRenderer(this, 0, 0);
            root.setRotationPoint(0.0F, 18.0F, 0.0F);

            ModelRenderer frame = new ModelRenderer(this, 0, 0);
            frame.addBox(-2.0F, -2.0F, -10.0F, 4, 3, 20);
            root.addChild(frame);

            ModelRenderer engine = new ModelRenderer(this, 0, 24);
            engine.addBox(-3.5F, -4.5F, -4.0F, 7, 5, 8);
            root.addChild(engine);

            ModelRenderer cylinderFins = new ModelRenderer(this, 30, 24);
            cylinderFins.addBox(-2.5F, -7.5F, -2.5F, 5, 3, 5, 0.2F);
            root.addChild(cylinderFins);

            ModelRenderer fuelTank = new ModelRenderer(this, 0, 38);
            fuelTank.addBox(-4.0F, -11.5F, -6.5F, 8, 5, 11);
            fuelTank.rotateAngleX = 0.06F;
            root.addChild(fuelTank);

            ModelRenderer seat = new ModelRenderer(this, 32, 38);
            seat.addBox(-3.5F, -11.0F, 4.5F, 7, 4, 9, 0.1F);
            root.addChild(seat);

            ModelRenderer rearFender = new ModelRenderer(this, 0, 54);
            rearFender.addBox(-3.5F, -8.5F, 9.0F, 7, 2, 8);
            rearFender.rotateAngleX = 0.35F;
            root.addChild(rearFender);

            frontFork = new ModelRenderer(this, 48, 0);
            frontFork.setRotationPoint(0.0F, -8.5F, -8.5F);
            frontFork.rotateAngleX = -0.32F;
            frontFork.addBox(-3.0F, -2.0F, -1.5F, 6, 12, 3);
            root.addChild(frontFork);

            ModelRenderer frontFender = new ModelRenderer(this, 34, 52);
            frontFender.addBox(-3.2F, 5.5F, -5.0F, 6, 2, 7);
            frontFork.addChild(frontFender);

            ModelRenderer headlight = new ModelRenderer(this, 48, 16);
            headlight.addBox(-2.5F, -5.0F, -5.5F, 5, 5, 4);
            frontFork.addChild(headlight);

            ModelRenderer handlebars = new ModelRenderer(this, 24, 18);
            handlebars.addBox(-11.0F, -3.5F, -1.0F, 22, 2, 2);
            frontFork.addChild(handlebars);

            ModelRenderer exhaust = new ModelRenderer(this, 28, 0);
            exhaust.setRotationPoint(-4.5F, -2.5F, 1.0F);
            exhaust.rotateAngleX = -0.08F;
            exhaust.addBox(-1.2F, -1.2F, 0.0F, 2, 2, 16, 0.25F);
            root.addChild(exhaust);

            frontWheelPivot = wheel(0.0F, 1.5F, -12.5F);
            rearWheelPivot = wheel(0.0F, 1.5F, 11.5F);
            root.addChild(frontWheelPivot);
            root.addChild(rearWheelPivot);

            ModelRenderer sidecar = new ModelRenderer(this, 0, 0);
            sidecar.setRotationPoint(13.5F, -1.0F, 0.0F);
            root.addChild(sidecar);

            ModelRenderer tub = new ModelRenderer(this, 0, 0);
            tub.addBox(-5.5F, -6.5F, -6.0F, 11, 7, 15);
            sidecar.addChild(tub);

            ModelRenderer nose = new ModelRenderer(this, 26, 26);
            nose.addBox(-4.5F, -5.5F, -12.0F, 9, 6, 6, -0.2F);
            sidecar.addChild(nose);

            ModelRenderer sidecarSeat = new ModelRenderer(this, 36, 36);
            sidecarSeat.addBox(-4.5F, -5.0F, 1.0F, 9, 3, 6);
            sidecar.addChild(sidecarSeat);

            ModelRenderer rack = new ModelRenderer(this, 36, 48);
            rack.addBox(-4.0F, -8.5F, 8.5F, 8, 2, 5, -0.2F);
            sidecar.addChild(rack);

            sidecarWheelPivot = wheel(0.0F, 2.5F, 1.0F);
            sidecar.addChild(sidecarWheelPivot);

            sidecarRodBundle = new ModelRenderer(this, 0, 20);
            sidecarRodBundle.setRotationPoint(-1.5F, -7.5F, -2.0F);
            sidecarRodBundle.rotateAngleX = -0.38F;
            sidecarRodBundle.addBox(-2.5F, -1.0F, -14.0F, 5, 1, 22, -0.2F);
            sidecar.addChild(sidecarRodBundle);
        }

        private ModelRenderer wheel(float x, float y, float z) {
            ModelRenderer pivot = new ModelRenderer(this, 44, 44);
            pivot.setRotationPoint(x, y, z);
            ModelRenderer tire = new ModelRenderer(this, 42, 42);
            tire.addBox(-1.4F, -5.5F, -5.5F, 3, 11, 11, 0.15F);
            pivot.addChild(tire);
            return pivot;
        }

        public void renderAnimated(Entity entity, float wheelAngleRad, float steerRad,
                                   float engineVibration, boolean hasRodsInSidecar, float scale) {
            frontWheelPivot.rotateAngleX = wheelAngleRad;
            rearWheelPivot.rotateAngleX = wheelAngleRad;
            sidecarWheelPivot.rotateAngleX = wheelAngleRad;
            frontFork.rotateAngleY = steerRad;
            sidecarRodBundle.showModel = hasRodsInSidecar;
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, engineVibration, 0.0F);
            root.render(scale);
            GlStateManager.popMatrix();
        }
    }

    public static final class ModelFeederRodRigHd extends ModelBase {
        private final ModelRenderer buttGrip;
        private final ModelRenderer spoolRotor;
        private final ModelRenderer midBlank;
        private final ModelRenderer quiverTip;
        private final ModelRenderer floatBobber;

        public ModelFeederRodRigHd() {
            textureWidth = 32;
            textureHeight = 32;
            buttGrip = new ModelRenderer(this, 0, 0);
            buttGrip.addBox(-1.0F, 0.0F, -1.0F, 2, 10, 2);
            buttGrip.setRotationPoint(0.0F, 8.0F, 0.0F);

            ModelRenderer reelSeat = new ModelRenderer(this, 10, 0);
            reelSeat.addBox(-1.2F, -3.0F, -1.2F, 2, 3, 2, 0.1F);
            buttGrip.addChild(reelSeat);
            spoolRotor = new ModelRenderer(this, 20, 0);
            spoolRotor.setRotationPoint(0.0F, -1.5F, -2.4F);
            spoolRotor.addBox(-1.8F, -1.8F, -1.5F, 4, 4, 3);
            reelSeat.addChild(spoolRotor);

            ModelRenderer sonarClip = new ModelRenderer(this, 18, 12);
            sonarClip.setRotationPoint(0.0F, -5.0F, -1.5F);
            sonarClip.addBox(-1.5F, -1.2F, -1.6F, 3, 2, 2);
            reelSeat.addChild(sonarClip);

            midBlank = new ModelRenderer(this, 0, 14);
            midBlank.setRotationPoint(0.0F, -3.0F, 0.0F);
            midBlank.addBox(-0.7F, -14.0F, -0.7F, 1, 14, 1, 0.15F);
            reelSeat.addChild(midBlank);
            quiverTip = new ModelRenderer(this, 8, 14);
            quiverTip.setRotationPoint(0.0F, -14.0F, 0.0F);
            quiverTip.addBox(-0.45F, -10.0F, -0.45F, 1, 10, 1);
            midBlank.addChild(quiverTip);

            floatBobber = new ModelRenderer(this, 20, 20);
            floatBobber.setRotationPoint(0.0F, -8.0F, -4.5F);
            floatBobber.addBox(-1.0F, -2.5F, -1.0F, 2, 5, 2);
            midBlank.addChild(floatBobber);
        }

        public void renderRig(float ageInTicks, float biteBend, float fightLoad,
                              float reelSpin, boolean showFloat, float scale) {
            spoolRotor.rotateAngleZ = reelSpin;
            midBlank.rotateAngleX = fightLoad * 0.35F;
            quiverTip.rotateAngleX = biteBend
                    + MathHelper.sin(ageInTicks * 0.85F) * (biteBend > 0.1F ? 0.18F : 0.02F);
            floatBobber.showModel = showFloat;
            floatBobber.rotationPointY = -8.0F
                    + MathHelper.sin(ageInTicks * 0.35F) * (showFloat ? 2.2F : 0.4F);
            GlStateManager.pushMatrix();
            GlStateManager.scale(1.0F, 1.05F, 1.0F);
            buttGrip.render(scale);
            GlStateManager.popMatrix();
        }
    }

    public static final class ModelShoreGearHd extends ModelBase {
        private final ModelRenderer chairSeat;
        private final ModelRenderer platformDeck;
        private final ModelRenderer netPole;
        private final ModelRenderer netBag;

        public ModelShoreGearHd() {
            textureWidth = 64;
            textureHeight = 64;
            chairSeat = new ModelRenderer(this, 0, 0);
            chairSeat.addBox(-6.0F, -2.0F, -6.0F, 12, 2, 12);
            chairSeat.setRotationPoint(0.0F, 14.0F, 0.0F);
            ModelRenderer chairBack = new ModelRenderer(this, 0, 16);
            chairBack.addBox(-6.0F, -11.0F, 4.0F, 12, 10, 2);
            chairBack.rotateAngleX = -0.15F;
            chairSeat.addChild(chairBack);
            ModelRenderer legA = new ModelRenderer(this, 36, 0);
            legA.addBox(-5.5F, 0.0F, -5.5F, 2, 10, 2);
            legA.rotateAngleZ = -0.12F;
            chairSeat.addChild(legA);
            ModelRenderer legB = new ModelRenderer(this, 36, 0);
            legB.addBox(3.5F, 0.0F, 3.5F, 2, 10, 2);
            legB.rotateAngleZ = 0.12F;
            chairSeat.addChild(legB);

            platformDeck = new ModelRenderer(this, 0, 30);
            platformDeck.addBox(-9.0F, -2.0F, -7.0F, 18, 3, 14);
            platformDeck.setRotationPoint(0.0F, 15.0F, 0.0F);
            ModelRenderer platformBox = new ModelRenderer(this, 0, 48);
            platformBox.addBox(-7.0F, -7.0F, -5.0F, 14, 5, 9);
            platformDeck.addChild(platformBox);
            ModelRenderer platformTray = new ModelRenderer(this, 40, 30);
            platformTray.addBox(9.0F, -4.0F, -4.0F, 7, 1, 8);
            platformDeck.addChild(platformTray);

            netPole = new ModelRenderer(this, 48, 0);
            netPole.addBox(-0.8F, -0.8F, -18.0F, 2, 2, 18);
            netPole.setRotationPoint(0.0F, 14.0F, 0.0F);
            ModelRenderer netRim = new ModelRenderer(this, 32, 48);
            netRim.addBox(-5.0F, -2.0F, -26.0F, 10, 3, 9);
            netPole.addChild(netRim);
            netBag = new ModelRenderer(this, 0, 30);
            netBag.addBox(-4.5F, 1.0F, -25.0F, 9, 12, 8, -0.4F);
            netPole.addChild(netBag);
        }

        public void renderChair(float scale) {
            chairSeat.render(scale);
        }

        public void renderPlatform(float scale) {
            platformDeck.render(scale);
        }

        public void renderLandingNet(float swingAngle, float scale) {
            netPole.rotateAngleX = swingAngle;
            netPole.render(scale);
        }

        public void renderKeepnet(float currentWave, float scale) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, currentWave * 0.08F, 0.0F);
            netPole.render(scale * 1.45F);
            GlStateManager.popMatrix();
        }
    }

    public static final class ModelSegmentedFishHd extends ModelBase {
        private final ModelRenderer head;
        private final ModelRenderer midBody;
        private final ModelRenderer tailBase;
        private final ModelRenderer tailFin;
        private final ModelRenderer pectoralRight;
        private final ModelRenderer pectoralLeft;

        public ModelSegmentedFishHd() {
            textureWidth = 64;
            textureHeight = 32;
            head = new ModelRenderer(this, 0, 0);
            head.addBox(-2.5F, -2.5F, -6.0F, 5, 5, 6);
            head.setRotationPoint(0.0F, 18.0F, -2.0F);
            midBody = new ModelRenderer(this, 22, 0);
            midBody.addBox(-2.2F, -2.8F, 0.0F, 4, 6, 7);
            head.addChild(midBody);
            ModelRenderer dorsalFin = new ModelRenderer(this, 44, 0);
            dorsalFin.addBox(-0.4F, -6.5F, 1.5F, 1, 4, 4);
            midBody.addChild(dorsalFin);
            pectoralRight = new ModelRenderer(this, 36, 16);
            pectoralRight.addBox(-3.5F, 0.0F, -1.0F, 4, 1, 3);
            pectoralRight.setRotationPoint(-2.0F, 1.5F, 1.0F);
            midBody.addChild(pectoralRight);
            pectoralLeft = new ModelRenderer(this, 36, 16);
            pectoralLeft.mirror = true;
            pectoralLeft.addBox(-0.5F, 0.0F, -1.0F, 4, 1, 3);
            pectoralLeft.setRotationPoint(2.0F, 1.5F, 1.0F);
            midBody.addChild(pectoralLeft);
            tailBase = new ModelRenderer(this, 0, 14);
            tailBase.setRotationPoint(0.0F, 0.0F, 7.0F);
            tailBase.addBox(-1.4F, -2.0F, 0.0F, 3, 4, 5);
            midBody.addChild(tailBase);
            tailFin = new ModelRenderer(this, 18, 16);
            tailFin.setRotationPoint(0.0F, 0.0F, 5.0F);
            tailFin.addBox(-0.4F, -4.5F, 0.0F, 1, 9, 5);
            tailBase.addChild(tailFin);
        }

        public void renderSwim(float ageInTicks, float struggleIntensity,
                               float weightScale, float scale) {
            float frequency = 0.35F + struggleIntensity * 0.55F;
            float amplitude = 0.20F + struggleIntensity * 0.45F;
            midBody.rotateAngleY = MathHelper.sin(ageInTicks * frequency) * amplitude * 0.5F;
            tailBase.rotateAngleY = MathHelper.sin(ageInTicks * frequency - 0.8F) * amplitude;
            tailFin.rotateAngleY = MathHelper.sin(ageInTicks * frequency - 1.5F) * amplitude * 1.25F;
            pectoralRight.rotateAngleZ = -0.35F
                    + MathHelper.cos(ageInTicks * frequency) * 0.3F;
            pectoralLeft.rotateAngleZ = 0.35F
                    - MathHelper.cos(ageInTicks * frequency) * 0.3F;
            float size = MathHelper.clamp(weightScale, 0.65F, 1.85F);
            GlStateManager.pushMatrix();
            GlStateManager.scale(size, size, size);
            head.render(scale);
            GlStateManager.popMatrix();
        }
    }
}
