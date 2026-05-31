package com.itamokie.aiagent.interaction;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

import com.itamokie.aiagent.entity.AIAgentEntity;

import java.util.*;

public class InteractionManager {
	private final AIAgentEntity agent;
	private final Map<String, Long> lastInteractionTime = new HashMap<>();
	private final List<AIAgentEntity> knownAgents = new ArrayList<>();
	private int interactionCooldown = 0;
	private static final long INTERACTION_COOLDOWN_MS = 5000; // 5 seconds
	private static final double INTERACTION_RANGE = 3.0; // 3 blocks

	public InteractionManager(AIAgentEntity agent) {
		this.agent = agent;
	}

	public void tick() {
		interactionCooldown--;

		// Update known agents list
		updateKnownAgents();
	}

	public void interact(Entity entity) {
		if (entity == null || entity == agent) {
			return;
		}

		if (interactionCooldown > 0) {
			return;
		}

		// Check distance
		double distance = agent.distanceTo(entity);
		if (distance > INTERACTION_RANGE) {
			moveTowardsEntity(entity);
			return;
		}

		String entityKey = entity.getUuidAsString();
		long currentTime = System.currentTimeMillis();
		long lastInteraction = lastInteractionTime.getOrDefault(entityKey, 0L);

		// Check if enough time has passed since last interaction
		if (currentTime - lastInteraction < INTERACTION_COOLDOWN_MS) {
			return;
		}

		if (entity instanceof PlayerEntity) {
			interactWithPlayer((PlayerEntity) entity);
		} else if (entity instanceof AIAgentEntity) {
			interactWithAIAgent((AIAgentEntity) entity);
		}

		lastInteractionTime.put(entityKey, currentTime);
		interactionCooldown = 10;
	}

	private void interactWithPlayer(PlayerEntity player) {
		if (player == null) {
			return;
		}

		// Look at the player
		agent.lookAt(net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES, player.getEyePos());

		// Perform different actions based on player proximity
		double distance = agent.distanceTo(player);

		if (distance < 2.0) {
			// Very close: might hand over items or perform actions
			shareResources(player);
		} else if (distance < 5.0) {
			// Close: copy player behavior
			copyPlayerBehavior(player);
		} else {
			// Further away: look and move closer
			moveTowardsEntity(player);
		}

		agent.getLearningModule().recordAction("interact_player", player.getName().getString());
	}

	private void interactWithAIAgent(AIAgentEntity otherAgent) {
		if (otherAgent == null) {
			return;
		}

		// Look at the other agent
		agent.lookAt(net.minecraft.command.argument.EntityAnchorArgumentType.EntityAnchor.EYES, otherAgent.getEyePos());

		double distance = agent.distanceTo(otherAgent);

		if (distance < 2.0) {
			// Exchange information / coordinate
			coordinateWithAgent(otherAgent);
		} else if (distance < 8.0) {
			// Move closer to interact
			moveTowardsEntity(otherAgent);
		}

		if (!knownAgents.contains(otherAgent)) {
			knownAgents.add(otherAgent);
		}

		agent.getLearningModule().recordAction("interact_agent", otherAgent.getUuidAsString());
	}

	private void shareResources(PlayerEntity player) {
		// AI Agent can share items with player
		var inventory = agent.getInventory();
		var playerInventory = player.getInventory();

		// Simple sharing: copy one item to player if they don't have it
		for (int i = 0; i < Math.min(5, inventory.size()); i++) {
			var stack = inventory.getStack(i);
			if (!stack.isEmpty()) {
				// Attempt to add to player's inventory
				var copy = stack.copy();
				copy.setCount(1);
				if (playerInventory.insertStack(copy)) {
					agent.getLearningModule().recordAction("shared_item", stack.getItem().getName());
					break;
				}
			}
		}
	}

	private void copyPlayerBehavior(PlayerEntity player) {
		// Learn from player's current actions
		if (player.isSwingHand(net.minecraft.util.Hand.MAIN_HAND)) {
			agent.swingHand(net.minecraft.util.Hand.MAIN_HAND);
		}

		// Match player's equipment
		if (!player.getMainHandStack().isEmpty()) {
			var tool = player.getMainHandStack();
			if (agent.getMainHandStack().isEmpty()) {
				agent.equipTool(tool.copy());
			}
		}
	}

	private void coordinateWithAgent(AIAgentEntity otherAgent) {
		// Agents coordinate their actions
		var myBehavior = agent.getBrain().getCurrentBehavior();
		var theirBehavior = otherAgent.getBrain().getCurrentBehavior();

		// If both are doing different things, acknowledge each other
		if (myBehavior != theirBehavior) {
			// Swing arms to acknowledge
			agent.swingHand(net.minecraft.util.Hand.MAIN_HAND);
		}

		// Share learning data
		var myLearning = agent.getLearningModule().getActionFrequency();
		var theirLearning = otherAgent.getLearningModule().getActionFrequency();

		// Merge learning data for more efficient collective intelligence
		for (var entry : theirLearning.entrySet()) {
			var key = entry.getKey();
			var count = entry.getValue();
			if (!myLearning.containsKey(key) || myLearning.get(key) < count) {
				// Record knowledge from other agent
				agent.getLearningModule().recordAction("learned_from_agent", key);
			}
		}
	}

	private void moveTowardsEntity(Entity entity) {
		Vec3d targetPos = entity.getPos();
		Vec3d agentPos = agent.getPos();
		Vec3d direction = targetPos.subtract(agentPos).normalize();

		// Move towards the entity
		agent.setVelocity(direction.multiply(0.08));
	}

	private void updateKnownAgents() {
		// Remove agents that are too far away or no longer exist
		knownAgents.removeIf(knownAgent ->
			knownAgent.isRemoved() || agent.distanceTo(knownAgent) > 64.0
		);

		// Periodically scan for new agents
		if (agent.age % 20 == 0) {
			var nearbyAgents = agent.getWorld().getEntitiesByClass(
				AIAgentEntity.class,
				agent.getBoundingBox().expand(32.0),
				(entity) -> entity != agent
			);

			for (var nearbyAgent : nearbyAgents) {
				if (!knownAgents.contains(nearbyAgent)) {
					knownAgents.add(nearbyAgent);
					agent.getLearningModule().recordAction("discovered_agent", nearbyAgent.getOwnerName());
				}
			}
		}
	}

	public List<AIAgentEntity> getKnownAgents() {
		return new ArrayList<>(knownAgents);
	}

	public int getKnownAgentCount() {
		return knownAgents.size();
	}

	public NbtCompound serializeToNBT() {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt("InteractionCooldown", interactionCooldown);
		return nbt;
	}

	public void deserializeFromNBT(NbtCompound nbt) {
		this.interactionCooldown = nbt.getInt("InteractionCooldown");
	}
}