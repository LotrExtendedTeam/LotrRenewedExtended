package com.github.maximuslotro.lotrrextended.common.entity.ai.goal;

import java.util.EnumSet;

import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedUnitFormation;
import com.github.maximuslotro.lotrrextended.common.hiredunits.ExtendedUnitOrders;

import lotr.common.entity.npc.ExtendedINPCEntity;
import lotr.common.entity.npc.NPCEntity;
import lotr.common.entity.npc.data.ExtendedNpcHiredUnitInfoHolder;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;

public class ExtendedHiredFormationGoal extends Goal {
	private final NPCEntity entity;
	private final double speedModifier;
	private PlayerEntity owner;
	private int recalcTicks;

	public ExtendedHiredFormationGoal(NPCEntity entity, double speedModifier) {
		this.entity = entity;
		this.speedModifier = speedModifier;
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	@Override
	public boolean canUse() {
		if (!((ExtendedINPCEntity) this.entity).getUnitInfo().isNpcActiveDuty()) {
			return false;
		}
		ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) this.entity).getUnitInfo();
		if (unitInfo.getOrders() != ExtendedUnitOrders.FORMATION) {
			return false;
		}
		PlayerEntity owner = unitInfo.getUnitOwner();
		if (owner == null || !owner.isAlive() || owner.isSpectator()) {
			return false;
		}
		this.owner = owner;
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		ExtendedNpcHiredUnitInfoHolder unitInfo = ((ExtendedINPCEntity) this.entity).getUnitInfo();
		if (!unitInfo.isNpcActiveDuty() || unitInfo.getOrders() != ExtendedUnitOrders.FORMATION) {
			return false;
		}
		if (this.owner == null || !this.owner.isAlive() || this.owner.isSpectator()) {
			return false;
		}
		return true;
	}

	@Override
	public void start() {
		this.recalcTicks = 0;
	}

	@Override
	public void stop() {
		this.owner = null;
		this.entity.getNavigation().stop();
	}

	@Override
	public void tick() {
		if (this.owner == null) {
			return;
		}
		this.entity.getLookControl().setLookAt(this.owner, 10.0F, this.entity.getMaxHeadXRot());
		if (--this.recalcTicks <= 0) {
			this.recalcTicks = 10;
			BlockPos target = calculateTargetPosition();
			if (!this.entity.isLeashed() && !this.entity.isPassenger()) {
				this.entity.getNavigation().moveTo(
					target.getX() + 0.5D,
					target.getY(),
					target.getZ() + 0.5D,
					this.speedModifier
				);
			}
		}
	}

	// Formation Positioning Logic
	// Changes horn slot each time used, causing formation change
	// To add new formations add new cases to the switch statement in calculateTargetPosition() make offsets as needed
	// Slowing down units entirely has not been implemented, should be for testudo/square and upcoming shield wall
	// squadron assignment has not been implemented and should be asap
	// will work for siege engine entities when added

	public BlockPos calculateTargetPosition() {
		if (this.owner == null) {
			return this.entity.blockPosition();
		}

		int slot = Math.max(0, getFormationSlot());
		int size = ((ExtendedINPCEntity) this.entity).getUnitInfo().getFormationSize();
		if (size <= 0) {
			size = slot + 1;
		}

		double rightOffset = 0.0D;
		double forwardOffset = 0.0D;
		switch (getFormation()) {
		case NONE:
			break;
		case LINE:
			double[] lineOffset = calculateLineOffset(slot, size);
			rightOffset = lineOffset[0];
			forwardOffset = lineOffset[1];
			break;
		case SQUARE:
		case TESTUDO:
			double[] squareOffset = calculateSquareOffset(slot, size);
			rightOffset = squareOffset[0];
			forwardOffset = squareOffset[1];
			break;
		case COLUMN:
			double[] columnOffset = calculateColumnOffset(slot, size);
			rightOffset = columnOffset[0];
			forwardOffset = columnOffset[1];
			break;
		case WEDGE:
			int remaining = slot;
			int row = 0;
			while (remaining >= row + 1) {
				remaining -= row + 1;
				row++;
			}
			int width = row + 1;
			rightOffset = (remaining - (width - 1) * 0.5D) * 2.5D;
			forwardOffset = -row * 2.5D;
			break;
		case CIRCLE:
			double angle = size <= 1 ? 0.0D : Math.PI * 2.0D * slot / size;
			rightOffset = Math.cos(angle) * 3.5D;
			forwardOffset = -Math.sin(angle) * 3.5D;
			break;
		}

		Vector3d target = transformFormationOffset(rightOffset, forwardOffset);
		return findWalkablePosition(new BlockPos(target.x, this.owner.getY(), target.z));
	}

	// Formation Positioning Helper Methods
	// Used to keep columns and lines from getting too long and to keep squares centered on the owner
	// Also used to keep wedges centered on the owner and to keep circles evenly spaced around the owner
	// use modulus to reduce risks of columns and lines not sorting properly, not strictly necessary

	// --- offsets ---

	private double[] calculateSquareOffset(int slot, int size) {
		int side = Math.max(1, (int) Math.ceil(Math.sqrt(size)));
		int row = slot / side;
		int column = slot % side;

		int occupiedColumns = Math.min(side, size - row * side);
		int[] squarePosition = getCenteredGridPosition(row, column, occupiedColumns, side);
		return new double[] {
			squarePosition[0] * 2.5D,
			squarePosition[1] * 2.5D
		};
	}

	private double[] calculateLineOffset(int slot, int size) {
		int rowCount = Math.max(1, (int) Math.floor(Math.sqrt(size)));
		int[] rowPosition = getBalancedRowPosition(slot, size, rowCount);
		int row = rowPosition[0];
		int column = rowPosition[1];
		int unitsInRow = rowPosition[2];

		double rightOffset = (column - (unitsInRow - 1) * 0.5D) * 2.5D;
		double forwardOffset = -row * 2.5D;
		return new double[] { rightOffset, forwardOffset };
	}

	private double[] calculateColumnOffset(int slot, int size) {
		int columnCount = Math.max(1, (int) Math.floor(Math.sqrt(size)));
		int[] columnPosition = getBalancedColumnPosition(slot, size, columnCount);
		int column = columnPosition[0];
		int row = columnPosition[1];
		int unitsInColumn = columnPosition[2];

		double rightOffset = (column - (columnCount - 1) * 0.5D) * 2.5D;
		double forwardOffset = -row * 2.5D;
		return new double[] { rightOffset, forwardOffset };
	}

	// --- balanced positions ---

	private int[] getBalancedRowPosition(int slot, int size, int rowCount) {
		int baseUnits = size / rowCount;
		int extraUnits = size % rowCount;
		int remaining = slot;

		for (int row = 0; row < rowCount; row++) {
			int unitsInRow = baseUnits + (row < extraUnits ? 1 : 0);
			if (remaining < unitsInRow) {
				return new int[] { row, remaining, unitsInRow };
			}
			remaining -= unitsInRow;
		}
		return new int[] { rowCount - 1, 0, 1 };
	}

	private int[] getBalancedColumnPosition(int slot, int size, int columnCount) {
		int baseUnits = size / columnCount;
		int extraUnits = size % columnCount;

		for (int column = 0; column < columnCount; column++) {
			int unitsInColumn = baseUnits + (column < extraUnits ? 1 : 0);
			if (slot < unitsInColumn) {
				return new int[] { column, slot, unitsInColumn };
			}
			slot -= unitsInColumn;
		}
		return new int[] { columnCount - 1, 0, 1 };
	}

	private int[] getCenteredGridPosition(int row, int column, int occupiedColumns, int gridSize) {
		int centeredColumn = column - (occupiedColumns - 1) / 2;
		int forwardRow = row - (gridSize - 1) / 2;
		return new int[] { centeredColumn, forwardRow };
	}

	private BlockPos findWalkablePosition(BlockPos desired) {
		for (int y = desired.getY(); y >= Math.max(desired.getY() - 2, 0); y--) {
			BlockPos position = new BlockPos(desired.getX(), y, desired.getZ());
			if (isWalkable(position)) {
				return position;
			}
		}
		for (int y = desired.getY() + 1; y <= desired.getY() + 3; y++) {
			BlockPos position = new BlockPos(desired.getX(), y, desired.getZ());
			if (isWalkable(position)) {
				return position;
			}
		}
		return desired;
	}

	private boolean isWalkable(BlockPos position) {
		return this.entity.level.getBlockState(position.below()).getMaterial().isSolid()
			&& this.entity.level.getBlockState(position).getCollisionShape(this.entity.level, position).isEmpty()
			&& this.entity.level.getBlockState(position.above()).getCollisionShape(this.entity.level, position.above()).isEmpty();
	}

	public int getFormationSlot() {
		return ((ExtendedINPCEntity) this.entity).getUnitInfo().getFormationSlot();
	}

	public ExtendedUnitFormation getFormation() {
		return ((ExtendedINPCEntity) this.entity).getUnitInfo().getFormation();
	}

	protected Vector3d transformFormationOffset(double rightOffset, double forwardOffset) {
		double yawRadians = Math.toRadians(this.owner.yRot);
		double forwardX = -Math.sin(yawRadians);
		double forwardZ = Math.cos(yawRadians);
		double rightX = Math.cos(yawRadians);
		double rightZ = Math.sin(yawRadians);
		return new Vector3d(
			this.owner.getX() + rightX * rightOffset + forwardX * forwardOffset,
			this.owner.getY(),
			this.owner.getZ() + rightZ * rightOffset + forwardZ * forwardOffset
		);
	}
}
