package com.itamokie.aiagent.skin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import com.mojang.authlib.GameProfile;

import com.itamokie.aiagent.entity.AIAgentEntity;

import java.util.UUID;

public class SkinManager {
	private final AIAgentEntity agent;
	private String currentPlayerName;
	private GameProfile appliedProfile;

	public SkinManager(AIAgentEntity agent) {
		this.agent = agent;
	}

	public void applySkinFromPlayer(String playerName) {
		this.currentPlayerName = playerName;

		// Create a game profile with the player's name
		// The actual skin will be fetched from Mojang's servers when the entity is rendered
		try {
			// Create a new UUID based on the player name for consistent identification
			UUID uuid = UUID.nameUUIDFromBytes(("OfflinePlayer:" + playerName).getBytes());
			this.appliedProfile = new GameProfile(uuid, playerName);
		} catch (Exception e) {
			// Fallback to default
			this.appliedProfile = new GameProfile(UUID.randomUUID(), playerName);
		}
	}

	public String getCurrentPlayerName() {
		return currentPlayerName;
	}

	public GameProfile getAppliedProfile() {
		return appliedProfile;
	}

	public NbtCompound serializeToNBT() {
		NbtCompound nbt = new NbtCompound();
		if (currentPlayerName != null) {
			nbt.putString("PlayerName", currentPlayerName);
		}
		return nbt;
	}

	public void deserializeFromNBT(NbtCompound nbt) {
		if (nbt.contains("PlayerName")) {
			String playerName = nbt.getString("PlayerName");
			if (!playerName.isEmpty()) {
				applySkinFromPlayer(playerName);
			}
		}
	}
}