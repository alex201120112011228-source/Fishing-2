package com.example.chubfishingexp.entity;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityFishingSeat extends Entity {
    public EntityFishingSeat(World world) {
        super(world);
        setSize(0.35F, 0.35F);
        noClip = true;
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!world.isRemote && getPassengers().isEmpty()) {
            setDead();
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return null;
    }
}
