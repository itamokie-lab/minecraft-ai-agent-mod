package com.itamokie.aiagent.learning;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;

import com.itamokie.aiagent.entity.AIAgentEntity;

import java.util.*;

public class LearningModule {
	private final AIAgentEntity agent;
	private final Map<String, Integer> actionFrequency = new HashMap<>();
	private final List<ActionMemory> actionHistory = new ArrayList<>();
	private final Map<String, Integer> blockInteractionCount = new HashMap<>();
	private int ticksSinceLastAction = 0;
	private static final int MAX_MEMORY = 1000;

	public static class ActionMemory {
		public String actionType;
		public Object target;
		public long timestamp;
		public boolean successful;

		public ActionMemory(String actionType, Object target, boolean successful) {
			this.actionType = actionType;
			this.target = target;
			this.timestamp = System.currentTimeMillis();
			this.successful = successful;
		}
	}

	public LearningModule(AIAgentEntity agent) {
		this.agent = agent;
	}

	public void recordAction(String actionType, Object target) {
		ActionMemory memory = new ActionMemory(actionType, target, true);
		actionHistory.add(memory);

		// Keep memory size limited
		if (actionHistory.size() > MAX_MEMORY) {
			actionHistory.remove(0);
		}

		// Track frequency
		actionFrequency.put(actionType, actionFrequency.getOrDefault(actionType, 0) + 1);

		// Track block interactions
		if (target instanceof BlockPos) {
			String blockKey = ((BlockPos) target).toShortString();
			blockInteractionCount.put(blockKey, blockInteractionCount.getOrDefault(blockKey, 0) + 1);
		}

		ticksS inceLastAction = 0;
	}

	public void tick() {
		ticksS inceLastAction++;

		// Process learning every 20 ticks
		if (ticksSinceLastAction % 20 == 0) {
			updateStrategy();
		}
	}

	private void updateStrategy() {
		if (actionFrequency.isEmpty()) {
			return;
		}

		// Find most common actions
		String mostCommonAction = actionFrequency.entrySet().stream()
			.max(Map.Entry.comparingByValue())
			.map(Map.Entry::getKey)
			.orElse(null);

		// Adjust AI behavior based on learned patterns
		if (mostCommonAction != null && agent.getBrain() != null) {
			if (mostCommonAction.equals("break_block")) {
				agent.getBrain().setBehavior(com.itamokie.aiagent.entity.AIAgentBrain.BehaviorState.MINING);
			} else if (mostCommonAction.equals("place_block")) {
				agent.getBrain().setBehavior(com.itamokie.aiagent.entity.AIAgentBrain.BehaviorState.BUILDING);
			} else if (mostCommonAction.equals("interact_player") || mostCommonAction.equals("interact_agent")) {
				agent.getBrain().setBehavior(com.itamokie.aiagent.entity.AIAgentBrain.BehaviorState.INTERACTING);
			}
		}
	}

	public Map<String, Integer> getActionFrequency() {
		return new HashMap<>(actionFrequency);
	}

	public List<ActionMemory> getActionHistory() {
		return new ArrayList<>(actionHistory);
	}

	public NbtCompound serializeToNBT() {
		NbtCompound nbt = new NbtCompound();
		NbtCompound frequencyNbt = new NbtCompound();

		// Serialize action frequency
		for (Map.Entry<String, Integer> entry : actionFrequency.entrySet()) {
			frequencyNbt.putInt(entry.getKey(), entry.getValue());
		}

		nbt.put("ActionFrequency", frequencyNbt);
		nbt.putInt("TicksSinceLastAction", ticksSinceLastAction);

		return nbt;
	}

	public void deserializeFromNBT(NbtCompound nbt) {
		NbtCompound frequencyNbt = nbt.getCompound("ActionFrequency");

		for (String key : frequencyNbt.getKeys()) {
			actionFrequency.put(key, frequencyNbt.getInt(key));
		}

		ticksS inceLastAction = nbt.getInt("TicksSinceLastAction");
	}
}