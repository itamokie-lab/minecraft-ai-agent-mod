package com.itamokie.aiagent.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

import com.itamokie.aiagent.AIAgentMod;

public class AIAgentEntityType {
	public static final EntityType<AIAgentEntity> AI_AGENT = EntityType.Builder
		.create(AIAgentEntity::new, SpawnGroup.CREATURE)
		.maxTrackingRange(10)
		.trackingTickInterval(3)
		.dimensions(0.6f, 1.8f)
		.eyeHeight(1.62f)
		.build();

	public static void register() {
		Registry.register(
			Registries.ENTITY_TYPE,
			new Identifier(AIAgentMod.MOD_ID, "ai_agent"),
			AI_AGENT
		);
	}
}