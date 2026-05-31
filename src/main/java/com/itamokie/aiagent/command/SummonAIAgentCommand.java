package com.itamokie.aiagent.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import com.itamokie.aiagent.entity.AIAgentEntity;
import com.itamokie.aiagent.entity.AIAgentEntityType;

import static com.mojang.brigadier.Command.SINGLE_SUCCESS;

public class SummonAIAgentCommand {

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(
			CommandManager.literal("summonai")
			.then(CommandManager.argument("name", StringArgumentType.greedyString())
			.executes(context -> execute(context.getSource(), StringArgumentType.getString(context, "name"))))
			.executes(context -> execute(context.getSource(), null))
		);

		// Add variant for spawning multiple agents
		dispatcher.register(
			CommandManager.literal("summonnai")
			.then(CommandManager.argument("count", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 10))
			.executes(context -> executeMultiple(context.getSource(), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "count"))))
		);
	}

	private static int execute(ServerCommandSource source, String playerName) {
		if (source.getEntity() == null) {
			source.sendError(Text.literal("Only players can summon AI Agents!"));
			return 0;
		}

		ServerWorld world = source.getWorld();
		var player = source.getPlayer();

		if (player == null) {
			source.sendError(Text.literal("Could not identify player!"));
			return 0;
		}

		// Create the AI Agent entity
		AIAgentEntity aiAgent = new AIAgentEntity(AIAgentEntityType.AI_AGENT, world);

		// Set position near the player
		aiAgent.setPosition(player.getX() + 2, player.getY(), player.getZ());

		// Set the owner
		aiAgent.setOwner(player);

		// Set custom name if provided
		if (playerName != null && !playerName.isEmpty()) {
			aiAgent.setCustomName(Text.literal(playerName));
			aiAgent.getSkinManager().applySkinFromPlayer(playerName);
		} else {
			aiAgent.setCustomName(Text.literal("AI Agent"));
		}

		// Spawn the entity
		world.spawnEntity(aiAgent);

		source.sendFeedback(
			() -> Text.literal("AI Agent summoned! Owner: " + player.getName().getString()),
			false
		);

		return SINGLE_SUCCESS;
	}

	private static int executeMultiple(ServerCommandSource source, int count) {
		if (source.getEntity() == null) {
			source.sendError(Text.literal("Only players can summon AI Agents!"));
			return 0;
		}

		ServerWorld world = source.getWorld();
		var player = source.getPlayer();

		if (player == null) {
			source.sendError(Text.literal("Could not identify player!"));
			return 0;
		}

		for (int i = 0; i < count; i++) {
			AIAgentEntity aiAgent = new AIAgentEntity(AIAgentEntityType.AI_AGENT, world);
			
			// Spread agents in a circle around the player
			double angle = (2 * Math.PI * i) / count;
			double radius = 3.0;
			double x = player.getX() + radius * Math.cos(angle);
			double z = player.getZ() + radius * Math.sin(angle);
			
			aiAgent.setPosition(x, player.getY(), z);
			aiAgent.setOwner(player);
			aiAgent.setCustomName(Text.literal("AI Agent #" + (i + 1)));
			
			world.spawnEntity(aiAgent);
		}

		source.sendFeedback(
			() -> Text.literal("Summoned " + count + " AI Agents!"),
			false
		);

		return SINGLE_SUCCESS;
	}
}