package com.cakecut;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 摆在木板上的瓷瓶：记着瓶里插的是什么花 */
public class FlowerVaseBlockEntity extends BlockEntity {
    private ItemStack flower = ItemStack.EMPTY;

    public FlowerVaseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PLACED_VASE_BE.get(), pos, state);
    }

    public ItemStack getFlower() {
        return flower;
    }

    public void setFlower(ItemStack stack) {
        this.flower = stack;
        setChanged();
    }

    public ItemStack takeFlower() {
        ItemStack out = flower;
        flower = ItemStack.EMPTY;
        setChanged();
        return out;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!flower.isEmpty()) {
            Tag saved = flower.save(registries);
            if (saved instanceof CompoundTag ct) {
                tag.put("Flower", ct);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Flower", Tag.TAG_COMPOUND)) {
            flower = ItemStack.parseOptional(registries, tag.getCompound("Flower"));
        } else {
            flower = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
