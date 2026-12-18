package ru.sonsofpervouralsk.block;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.particles.ParticleTypes;

public class CoalPileBlock extends Block {
	public CoalPileBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		// горящие угли: искры и дым
		if (random.nextInt(4) == 0) {
			level.addParticle(ParticleTypes.FLAME,
					pos.getX() + 0.2 + random.nextDouble() * 0.6,
					pos.getY() + 0.15,
					pos.getZ() + 0.2 + random.nextDouble() * 0.6,
					0.0, 0.02, 0.0);
		}
		if (random.nextInt(6) == 0) {
			level.addParticle(ParticleTypes.SMOKE,
					pos.getX() + 0.2 + random.nextDouble() * 0.6,
					pos.getY() + 0.25,
					pos.getZ() + 0.2 + random.nextDouble() * 0.6,
					0.0, 0.03, 0.0);
		}
	}
}
