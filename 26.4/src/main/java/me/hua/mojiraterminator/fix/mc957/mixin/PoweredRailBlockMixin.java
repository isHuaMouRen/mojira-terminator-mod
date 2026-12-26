package me.hua.mojiraterminator.fix.mc957.mixin;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PoweredRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/*
	MC-957
	===
	Powered rails do not update when additional power sources are added or removed
	===
	The bug
		Powered rails do not update when additional power sources are added or removed.

	How to reproduce
		Build the setup as shown in the attachment below (
			setup.png
			setup.png
			11 Feb 2025, 03:08 AM
		)

		Place a redstone block on top of the diamond block

		Take note of how many powered rails are activated

		Place a redstone block on top of the emerald block

		Once again, take note of how many powered rails are activated

		Take note as to whether or not powered rails update when additional power sources are added or removed
			→ Cross Mark Powered rails do not update when additional power sources are added or removed

	Expected behavior
		Powered rails would update when additional power sources are added or removed.

	Code analysis
		Code analysis by @unknown can be found in this comment.
*/
@Mixin(PoweredRailBlock.class)
public abstract class PoweredRailBlockMixin {
	@Inject(method = "updateState", at = @At("HEAD"), cancellable = true)
	private void mojira$updatePoweredRailNetwork(
		BlockState state,
		Level level,
		BlockPos pos,
		Block neighborBlock,
		CallbackInfo callbackInfo
	) {
		if (level.isClientSide()) {
			return;
		}

		this.mojira$updatePoweredRailNetwork(level, pos);
		callbackInfo.cancel();
	}

	private void mojira$updatePoweredRailNetwork(Level level, BlockPos origin) {
		Set<BlockPos> network = this.mojira$getConnectedNetwork(level, origin);
		Queue<BlockPos> positions = new ArrayDeque<>();
		Queue<Integer> distances = new ArrayDeque<>();
		Set<BlockPos> powered = new HashSet<>();

		for (BlockPos pos : network) {
			if (level.hasNeighborSignal(pos)) {
				positions.add(pos);
				distances.add(0);
				powered.add(pos);
			}
		}

		while (!positions.isEmpty()) {
			BlockPos pos = positions.remove();
			int distance = distances.remove();
			if (distance >= 8) {
				continue;
			}

			BlockState state = level.getBlockState(pos);
			for (BlockPos neighbor : this.mojira$getConnectedPositions(pos, state)) {
				if (!network.contains(neighbor) || powered.contains(neighbor)) {
					continue;
				}
				powered.add(neighbor);
				positions.add(neighbor);
				distances.add(distance + 1);
			}
		}

		for (BlockPos pos : network) {
			BlockState currentState = level.getBlockState(pos);
			boolean shouldBePowered = powered.contains(pos);
			boolean wasPowered = currentState.getValue(PoweredRailBlock.POWERED);
			if (shouldBePowered == wasPowered) {
				continue;
			}

			BlockState updatedState = currentState.setValue(PoweredRailBlock.POWERED, shouldBePowered);
			level.setBlockAndUpdate(pos, updatedState);
			level.updateNeighborsAt(pos.below(), (Block) (Object) this);
			if (currentState.getValue(PoweredRailBlock.SHAPE).isSlope()) {
				level.updateNeighborsAt(pos.above(), (Block) (Object) this);
			}
		}
	}

	private Set<BlockPos> mojira$getConnectedNetwork(Level level, BlockPos origin) {
		Queue<BlockPos> positions = new ArrayDeque<>();
		Set<BlockPos> visited = new HashSet<>();

		positions.add(origin);
		visited.add(origin);

		while (!positions.isEmpty()) {
			BlockPos pos = positions.remove();
			BlockState state = level.getBlockState(pos);
			if (!state.is((Block) (Object) this)) {
				continue;
			}

			for (BlockPos neighbor : this.mojira$getConnectedPositions(pos, state)) {
				if (visited.contains(neighbor)) {
					continue;
				}
				BlockState neighborState = level.getBlockState(neighbor);
				if (neighborState.is((Block) (Object) this)
					&& this.mojira$isSymmetricallyConnected(pos, state, neighbor, neighborState)) {
					visited.add(neighbor);
					positions.add(neighbor);
				}
			}
		}

		return visited;
	}

	private List<BlockPos> mojira$getConnectedPositions(BlockPos pos, BlockState state) {
		RailShape shape = state.getValue(PoweredRailBlock.SHAPE);
		List<BlockPos> positions = new ArrayList<>(2);

		switch (shape) {
			case EAST_WEST -> {
				positions.add(pos.west());
				positions.add(pos.east());
			}
			case NORTH_SOUTH -> {
				positions.add(pos.north());
				positions.add(pos.south());
			}
			case ASCENDING_EAST -> {
				positions.add(pos.west());
				positions.add(pos.east().above());
			}
			case ASCENDING_WEST -> {
				positions.add(pos.east());
				positions.add(pos.west().above());
			}
			case ASCENDING_NORTH -> {
				positions.add(pos.south());
				positions.add(pos.north().above());
			}
			case ASCENDING_SOUTH -> {
				positions.add(pos.north());
				positions.add(pos.south().above());
			}
			default -> {
			}
		}

		return positions;
	}

	private boolean mojira$isSymmetricallyConnected(
		BlockPos sourcePos,
		BlockState sourceState,
		BlockPos neighborPos,
		BlockState neighborState
	) {
		return this.mojira$getConnectedPositions(sourcePos, sourceState).contains(neighborPos)
			&& this.mojira$getConnectedPositions(neighborPos, neighborState).contains(sourcePos);
	}
}
