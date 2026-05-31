# Minecraft AI Agent Mod

A Minecraft Fabric mod for version 1.21.1 that adds intelligent AI Agent entities with self-learning capabilities, skin changing, player/agent interaction, and full player-like functionality.

## Features

### Core Features
- **AI Agent Entity**: Summon intelligent AI agents that behave like players
- **Player-like Model**: Uses the same entity model as the player character
- **Skin Matching**: Can match and change skins based on player usernames
- **Block Interaction**: Break and place blocks like a player
- **Tool Usage**: Equip and use tools
- **Self-Learning**: AI learns from actions and adapts behavior over time
- **Player Interaction**: Agents can interact with players (look at them, copy behavior, share items)
- **Agent-to-Agent Interaction**: Multiple AI agents can coordinate and share knowledge

### AI Behaviors
- **Mining**: Searches for and breaks mineable blocks
- **Building**: Places blocks to construct structures
- **Gathering**: Collects specific resource blocks (wood, stone, iron)
- **Interacting**: Engages with nearby players and other AI agents
- **Idle**: Wanders around and looks at nearby entities

### Interaction System
- **Player Interaction**:
  - Look at and face players
  - Copy player behavior and equipped items
  - Share items from inventory
  - Track player proximity

- **Agent-to-Agent Interaction**:
  - Recognize and remember other agents
  - Coordinate actions and behaviors
  - Share learned knowledge and action frequency data
  - Acknowledge each other through animations
  - Build collective intelligence

### Learning System
- Tracks action frequency
- Maintains action history (up to 1000 actions)
- Learns from both successful and failed interactions
- Adapts behavior based on learned patterns
- Shares knowledge between agents for collective learning
- Persists learning data when the AI agent is saved

## Installation

1. Download Fabric Loader for Minecraft 1.21.1
2. Install Fabric API mod
3. Place the mod JAR in your `mods` folder
4. Launch Minecraft with the Fabric profile

## Usage

### Summoning a Single AI Agent

```
/summonai
```
Summons a single AI Agent with default skin near the player.

### Summoning with Custom Skin

```
/summonai <username>
```
Summons an AI Agent with the specified player's skin.

Example:
```
/summonai Notch
```

### Summoning Multiple AI Agents

```
/summonnai <count>
```
Summons multiple AI agents (1-10) that spawn in a circle around you.

Example:
```
/summonnai 3
```
Summons 3 AI agents that will interact with each other and you.

## How It Works

### AI Brain System
The AI Agent has a sophisticated brain that makes behavioral decisions every 20-40 ticks:
- Analyzes nearby environment
- Makes autonomous decisions (mining, building, gathering, interacting)
- Moves towards targets
- Executes actions with cooldowns to prevent spam

### Interaction Manager
Handles all interactions with players and other AI agents:
- **Detection Range**: Agents detect entities within 16 blocks
- **Interaction Range**: 3 blocks for actual interaction
- **Cooldown**: 5 seconds between interactions with the same entity
- **Behaviors**:
  - Very close (< 2 blocks): Share resources
  - Close (< 5 blocks): Copy behavior
  - Far (< 16 blocks): Move closer and look
  - Other agents: Coordinate and exchange knowledge

### Learning Module
Tracks all actions performed and:
- Records action type and target
- Maintains frequency statistics
- Identifies patterns in successful actions
- Adjusts behavior based on learned preferences
- Shares learning data with other agents

### Skin Manager
- Applies player skins by username
- Uses Mojang's skin servers for authentic skins
- Persists skin preference in NBT data

## Building from Source

### Prerequisites
- Java 21 or later
- Gradle

### Build Commands

```bash
# Build the mod
./gradlew build

# The JAR will be in: build/libs/ai-agent-mod-1.0.0.jar
```

## Project Structure

```
src/main/java/com/itamokie/aiagent/
├── AIAgentMod.java                    # Main mod entry point
├── command/
│   └── SummonAIAgentCommand.java      # Command registration (single & multiple)
├── entity/
│   ├── AIAgentEntity.java             # Main entity class
│   ├── AIAgentBrain.java              # AI behavior logic
│   └── AIAgentEntityType.java         # Entity type registration
├── interaction/
│   └── InteractionManager.java        # Player and agent interaction handling
├── learning/
│   └── LearningModule.java            # Self-learning system
└── skin/
    └── SkinManager.java               # Skin handling
```

## Configuration

### AI Brain Parameters
- Decision cooldown: 20-60 ticks
- Action cooldown: 10 ticks
- Detection range: 32 blocks

### Interaction Manager Parameters
- Interaction cooldown: 5 seconds
- Interaction range: 3 blocks
- Detection range: 16-64 blocks
- Max known agents per agent: unlimited

### Learning Module
- Max memory: 1000 actions
- Learning update: Every 20 ticks

## Interaction Examples

### Player Interaction
When an AI Agent encounters a player:
1. Agent detects player within 16 blocks
2. Agent moves closer
3. Agent looks at player (if < 5 blocks)
4. Agent copies player behavior/items (if < 5 blocks)
5. Agent shares inventory items (if < 2 blocks)
6. Interaction is recorded in learning module

### Agent-to-Agent Coordination
When multiple AI Agents meet:
1. First agent discovers second agent
2. Agents move closer to each other
3. Agents perform acknowledgement animations
4. Knowledge exchange occurs (action frequencies)
5. Agents may adjust their behavior based on learned data
6. Both agents remember each other

## Future Enhancements

- [ ] Task assignment system (command queue)
- [ ] Advanced pathfinding (avoid obstacles)
- [ ] Combat capabilities
- [ ] Configurable behavior settings
- [ ] NBT-based AI personality traits
- [ ] Agent teams/squads
- [ ] More complex interaction protocols
- [ ] Sound communication between agents

## Troubleshooting

### AI Agent doesn't appear
- Make sure you have Fabric API installed
- Check server logs for errors
- Verify you're running 1.21.1

### Agents not interacting
- Ensure they are within 16 blocks of each other or a player
- Check that the interaction cooldown has elapsed (5 seconds)
- Verify agents are not in the air (interaction happens on ground)

### Skin not changing
- Ensure the username exists
- Skins are fetched from Mojang's servers (requires internet)
- Wait a moment for the skin to load

### Entity despawns
- Entities despawn if you get too far away
- Keep agents within loaded chunks
- Agents will unload if more than 64 blocks away

## License

MIT License - Feel free to use this mod and modify it as needed!

## Author

Created by itamokie-lab
