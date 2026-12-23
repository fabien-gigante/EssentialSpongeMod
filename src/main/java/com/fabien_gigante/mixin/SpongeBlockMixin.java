package com.fabien_gigante.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SpongeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(SpongeBlock.class)
public abstract class SpongeBlockMixin {
	private static boolean canBeWet(Level world, Biome.Precipitation precipitation) {
		return precipitation == Precipitation.RAIN && world.getRandom().nextFloat() < 0.05F;
	}

	public void handlePrecipitation(BlockState state, Level world, BlockPos pos, Biome.Precipitation precipitation) {
		if (canBeWet(world, precipitation)) {
			world.setBlockAndUpdate(pos, Blocks.WET_SPONGE.defaultBlockState());
			world.gameEvent((Entity) null, GameEvent.BLOCK_CHANGE, pos);
		}
	}
}
