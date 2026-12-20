package com.example.chubfishingexp.block;

import com.example.chubfishingexp.entity.EntityRodRest;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

public class BlockRodRest extends Block {
    private static final AxisAlignedBB SHAPE =
            new AxisAlignedBB(0.35D, 0.0D, 0.35D, 0.65D, 1.55D, 0.65D);

    public BlockRodRest() {
        super(Material.IRON);
        setHardness(1.5F);
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Nullable
    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state,
                                    EntityPlayer player, EnumHand hand, EnumFacing facing,
                                    float hitX, float hitY, float hitZ) {
        if (!world.isRemote && player.getHeldItem(hand).getItem() instanceof ItemFishingRod) {
            EntityRodRest rest = new EntityRodRest(world);
            rest.setPosition(pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D);
            rest.setStoredRod(player.getHeldItem(hand));
            world.spawnEntity(rest);
            player.getHeldItem(hand).shrink(1);
        }
        return true;
    }
}
