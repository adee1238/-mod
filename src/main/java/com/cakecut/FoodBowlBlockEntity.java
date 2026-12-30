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

/** 摆在木板上的瓷碗装食物：记着碗里装的是哪种食物 */
public class FoodBowlBlockEntity extends BlockEntity {
    private ItemStack content = ItemStack.EMPTY;

    public FoodBowlBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.PLACED_BOWL_FOOD_BE.get(), pos, state);
    }

    public ItemStack getContent() {
        return content;
    }

    public void setContent(ItemStack stack) {
        this.content = stack;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!content.isEmpty()) {
            Tag saved = content.save(registries);
            if (saved instanceof CompoundTag ct) {
                tag.put("Content", ct);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Content", Tag.TAG_COMPOUND)) {
            content = ItemStack.parseOptional(registries, tag.getCompound("Content"));
        } else {
            content = ItemStack.EMPTY;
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
