package com.itamokie.aiagent.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

import com.itamokie.aiagent.learning.LearningModule;
import com.itamokie.aiagent.skin.SkinManager;
import com.itamokie.aiagent.interaction.InteractionManager;

public class AIAgentEntity extends PlayerEntity {
	private LearningModule learningModule;
	private SkinManager skinManager;
	private AIAgentBrain brain;
	private InteractionManager interactionManager;
	private String ownerName;
	private int actionCooldown = 0;

	public AIAgentEntity(EntityType<? extends PlayerEntity> entityType, World world) {
		super((ServerWorld) world, null, null, null);
		this.learningModule = new LearningModule(this);
		this.skinManager = new SkinManager(this);
		this.brain = new AIAgentBrain(this);
		this.interactionManager = new InteractionManager(this);
		initializeAI();
	}

	private void initializeAI() {
		// Remove default goals
		this.goalSelector.clearGoals();
		this.targetSelector.clearGoals();

		// Add custom AI goals
		this.goalSelector.add(1, new TrackTargetGoal(this));
		this.goalSelector.add(2, new FleeEntityGoal<>(this, PlayerEntity.class, 8.0f, 0.8, 0.8));
		this.goalSelector.add(3, new WanderAroundGoal(this, 0.8));
		this.goalSelector.add(4, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
		this.goalSelector.add(5, new LookAroundGoal(this));
	}

	@Override
	public void tick() {
		super.tick();

		if (this.getWorld().isClient) {
			return;
		}

		actionCooldown--;

		// Execute AI behavior
		if (this.brain != null) {
			this.brain.tick();
		}

		// Process learned knowledge
		if (this.learningModule != null) {
			this.learningModule.tick();
		}

		// Handle interactions with players and other agents
		if (this.interactionManager != null) {
			this.interactionManager.tick();
		}
	}

	public void setOwner(PlayerEntity owner) {
		this.ownerName = owner.getName().getString();
		if (this.skinManager != null) {
			this.skinManager.applySkinFromPlayer(owner.getName().getString());
		}
	}

	public void breakBlock(net.minecraft.util.math.BlockPos pos) {
		if (actionCooldown <= 0 && this.getWorld() instanceof ServerWorld) {
			ServerWorld serverWorld = (ServerWorld) this.getWorld();
			if (serverWorld.getBlockState(pos).getHardness(serverWorld, pos) >= 0) {
				serverWorld.breakBlock(pos, true, this);
				this.learningModule.recordAction("break_block", pos);
				actionCooldown = 10;
			}
		}
	}

	public void placeBlock(net.minecraft.util.math.BlockPos pos, net.minecraft.block.Block block) {
		if (actionCooldown <= 0 && this.getWorld() instanceof ServerWorld) {
			ServerWorld serverWorld = (ServerWorld) this.getWorld();
			serverWorld.setBlockState(pos, block.getDefaultState());
			this.learningModule.recordAction("place_block", pos);
			actionCooldown = 10;
		}
	}

	public void equipTool(ItemStack tool) {
		this.setStackInHand(Hand.MAIN_HAND, tool);
		this.learningModule.recordAction("equip_tool", tool);
	}

	public void interactWithEntity(net.minecraft.entity.Entity entity) {
		if (this.interactionManager != null) {
			this.interactionManager.interact(entity);
		}
	}

	public LearningModule getLearningModule() {
		return this.learningModule;
	}

	public SkinManager getSkinManager() {
		return this.skinManager;
	}

	public AIAgentBrain getBrain() {
		return this.brain;
	}

	public InteractionManager getInteractionManager() {
		return this.interactionManager;
	}

	public String getOwnerName() {
		return this.ownerName;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putString("OwnerName", this.ownerName != null ? this.ownerName : "");
		if (this.learningModule != null) {
			nbt.put("LearningData", this.learningModule.serializeToNBT());
		}
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.ownerName = nbt.getString("OwnerName");
		if (this.learningModule != null && nbt.contains("LearningData")) {
			this.learningModule.deserializeFromNBT(nbt.getCompound("LearningData"));
		}
	}

	// Custom AI goal for tracking nearby entities
	private static class TrackTargetGoal extends Goal {
		private final AIAgentEntity agent;
		private int updateCounter = 0;

		public TrackTargetGoal(AIAgentEntity agent) {
			this.agent = agent;
		}

		@Override
		public boolean canStart() {
			return true;
		}

		@Override
		public void tick() {
			updateCounter++;
			if (updateCounter % 20 == 0) {
				updateCounter = 0;
				// Interact with nearby entities every 20 ticks
				var nearbyEntities = agent.getWorld().getEntitiesByClass(
					net.minecraft.entity.Entity.class,
					agent.getBoundingBox().expand(16.0),
					(entity) -> {
						return (entity instanceof PlayerEntity || entity instanceof AIAgentEntity) && entity != agent;
					}
				);

				for (var entity : nearbyEntities) {
					agent.interactWithEntity(entity);
				}
			}
		}
	}
}