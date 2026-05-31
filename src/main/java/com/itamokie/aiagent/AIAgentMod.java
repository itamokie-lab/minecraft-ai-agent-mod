package com.itamokie.aiagent;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.itamokie.aiagent.command.SummonAIAgentCommand;
import com.itamokie.aiagent.entity.AIAgentEntityType;

public class AIAgentMod implements ModInitializer {
	public static final String MOD_ID = "ai-agent-mod";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing AI Agent Mod");
		
		// Register entity type
		AIAgentEntityType.register();
		
		// Register commands
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			SummonAIAgentCommand.register(dispatcher);
		});
	}
}