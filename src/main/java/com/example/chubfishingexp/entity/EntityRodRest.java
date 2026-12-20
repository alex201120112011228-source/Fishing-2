package com.example.chubfishingexp.entity;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityRodRest extends Entity {
    private ItemStack storedRod = ItemStack.EMPTY;

    public EntityRodRest(World world) {
        super(world);
        setSize(0.8F, 1.8F);
    }

    @Override
    protected void entityInit() {
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox() {
        return getEntityBoundingBox();
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        if (compound.hasKey("StoredRod", 10)) {
            storedRod = new ItemStack(compound.getCompoundTag("StoredRod"));
        }
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        if (!storedRod.isEmpty()) {
            compound.setTag("StoredRod", storedRod.writeToNBT(new NBTTagCompound()));
        }
    }

    public void setStoredRod(ItemStack stack) {
        storedRod = stack == null ? ItemStack.EMPTY : stack.copy();
    }

    public ItemStack getStoredRod() {
        return storedRod;
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (!world.isRemote && !storedRod.isEmpty()) {
            if (!player.inventory.addItemStackToInventory(storedRod.copy())) {
                entityDropItem(storedRod.copy(), 0.0F);
            }
            storedRod = ItemStack.EMPTY;
            setDead();
            return true;
        }
        return false;
    }
}
