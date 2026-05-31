package com.itamokie.aiagent.entity;

import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

import java.util.List;
import java.util.Random;

public class AIAgentBrain {
	private final AIAgentEntity agent;
	private final Random random = new Random();
	private int decisionCooldown = 0;
	private BehaviorState currentBehavior = BehaviorState.IDLE;
	private BlockPos targetBlock;
	private PlayerEntity targetPlayer;

	public enum BehaviorState {
		IDLE,
		MINING,
		BUILDING,
		FOLLOWING,
		GATHERING,
		INTERACTING
	}

	public AIAgentBrain(AIAgentEntity agent) {
		this.agent = agent;
	}

	public void tick() {
		decisionCooldown--;

		if (decisionCooldown <= 0) {
			makeBehaviorDecision();
			decisionCooldown = random.nextInt(40) + 20;
		}

		executeBehavior();
	}

	private void makeBehaviorDecision() {
		int choice = random.nextInt(5);

		switch (choice) {
			case 0:
				currentBehavior = BehaviorState.MINING;
				findNearestMineableBlock();
				break;
			case 1:
				currentBehavior = BehaviorState.BUILDING;
				setRandomBuildTarget();
				break;
			case 2:
				currentBehavior = BehaviorState.GATHERING;
				findNearestResourceBlock();
				break;
			case 3:
				currentBehavior = BehaviorState.INTERACTING;
				break;
			default:
				currentBehavior = BehaviorState.IDLE;
		}
	}

	private void executeBehavior() {
		switch (currentBehavior) {
			case MINING:
				if (targetBlock != null) {
					double distance = agent.getPos().squaredDistanceTo(targetBlock.toCenterPos());
					if (distance < 25) {
						agent.breakBlock(targetBlock);
					} else {
						moveTowards(targetBlock.toCenterPos());
					}
				}
				break;

			case BUILDING:
				if (targetBlock != null) {
					double distance = agent.getPos().squaredDistanceTo(targetBlock.toCenterPos());
					if (distance < 25) {
						agent.placeBlock(targetBlock, Blocks.OAK_WOOD);
					} else {
						moveTowards(targetBlock.toCenterPos());
					}
				}
				break;

			case GATHERING:
				if (targetBlock != null) {
					double distance = agent.getPos().squaredDistanceTo(targetBlock.toCenterPos());
					if (distance < 25) {
						agent.breakBlock(targetBlock);
					} else {
						moveTowards(targetBlock.toCenterPos());
					}
				}
				break;

			case INTERACTING:
				// Interaction is handled by InteractionManager
				break;

			default:
				break;
		}
	}

	private void findNearestMineableBlock() {
		BlockPos agentPos = agent.getBlockPos();
		double nearest = Double.MAX_VALUE;
		BlockPos nearestBlock = null;

		for (int x = agentPos.getX() - 16; x <= agentPos.getX() + 16; x++) {
			for (int y = agentPos.getY() - 8; y <= agentPos.getY() + 8; y++) {
				for (int z = agentPos.getZ() - 16; z <= agentPos.getZ() + 16; z++) {
					BlockPos pos = new BlockPos(x, y, z);
					var state = agent.getWorld().getBlockState(pos);

					if (!state.isAir() && state.getHardness(agent.getWorld(), pos) > 0) {
						double dist = agentPos.getSquaredDistance(pos);
						if (dist < nearest) {
							nearest = dist;
							nearestBlock = pos;
						}
					}
				}
			}
		}

		targetBlock = nearestBlock;
	}

	private void findNearestResourceBlock() {
		BlockPos agentPos = agent.getBlockPos();
		double nearest = Double.MAX_VALUE;
		BlockPos nearestBlock = null;

		for (int x = agentPos.getX() - 16; x <= agentPos.getX() + 16; x++) {
			for (int y = agentPos.getY() - 8; y <= agentPos.getY() + 8; y++) {
				for (int z = agentPos.getZ() - 16; z <= agentPos.getZ() + 16; z++) {
					BlockPos pos = new BlockPos(x, y, z);
					var state = agent.getWorld().getBlockState(pos);

					// Target specific resource blocks
					if (state.getBlock() == Blocks.OAK_LOG || state.getBlock() == Blocks.STONE ||
						state.getBlock() == Blocks.IRON_ORE) {
						double dist = agentPos.getSquaredDistance(pos);
						if (dist < nearest) {
							nearest = dist;
							nearestBlock = pos;
						}
					}
				}
			}
		}

		targetBlock = nearestBlock;
	}

	private void setRandomBuildTarget() {
		BlockPos agentPos = agent.getBlockPos();
		int rx = random.nextInt(16) - 8;
		int rz = random.nextInt(16) - 8;
		targetBlock = agentPos.add(rx, 0, rz);
	}

	private void moveTowards(Vec3d target) {
		Vec3d direction = target.subtract(agent.getPos()).normalize();
		agent.setVelocity(direction.multiply(0.1));
	}

	public BehaviorState getCurrentBehavior() {
		return currentBehavior;
	}

	public void setBehavior(BehaviorState behavior) {
		this.currentBehavior = behavior;
	}
}