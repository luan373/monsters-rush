package com.monstersrush.game;

import com.monstersrush.MonstersRush;
import com.monstersrush.block.CrystalBlockEntity;
import com.monstersrush.block.StartButtonBlock;
import com.monstersrush.entity.CrystalCreeperEntity;
import com.monstersrush.entity.CrystalSkeletonEntity;
import com.monstersrush.entity.CrystalSpiderEntity;
import com.monstersrush.entity.CrystalVexEntity;
import com.monstersrush.entity.CrystalZombieEntity;
import com.monstersrush.entity.MonsterHealthBar;
import com.monstersrush.game.logic.MonsterType;
import com.monstersrush.game.logic.TimeFormat;
import com.monstersrush.game.logic.WaveLogic;
import com.monstersrush.registry.ModBlocks;
import com.monstersrush.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Server-authoritative game state and wave driver.
 *
 * <p>Lifecycle: created on {@code SERVER_STARTED}, cleared on {@code SERVER_STOPPING},
 * and advanced every server tick by {@code END_SERVER_TICK}.</p>
 *
 * <p>Phases: IDLE -> PREPARING -> WAVE_ACTIVE <-> INTERMISSION ... -> ENDED.</p>
 *
 * <p>The match keeps both the dimension and the position of the Crystal, so
 * spawning, block-entity lookup and damage always happen in the arena dimension
 * (not necessarily the overworld).</p>
 */
public final class GameManager {
	private static GameManager instance;

	private final MinecraftServer server;

	private GamePhase phase = GamePhase.IDLE;
	private int currentWave = 0;
	private ServerLevel world;
	private BlockPos crystalPos;
	private BlockPos buttonPos;
	private int ticksInPhase = 0;
	private long startTick = 0;
	private boolean warnedNextWave = false;
	private final List<LivingEntity> aliveMonsters = new ArrayList<>();

	private GameManager(MinecraftServer server) {
		this.server = server;
	}

	public static GameManager getInstance() {
		return instance;
	}

	public static void onServerStarted(MinecraftServer server) {
		instance = new GameManager(server);
	}

	public static void onServerStopping(MinecraftServer server) {
		instance = null;
	}

	/** True while a match is actively running (preparation through the final wave). */
	public boolean isMatchActive() {
		return phase == GamePhase.PREPARING || phase == GamePhase.WAVE_ACTIVE || phase == GamePhase.INTERMISSION;
	}

	public GamePhase getPhase() {
		return phase;
	}

	public int getCurrentWave() {
		return currentWave;
	}

	public BlockPos getCrystalPos() {
		return crystalPos;
	}

	/**
	 * Starts a match defending the given Crystal in the given dimension.
	 * Validates the Crystal and restores its health to maximum. Refuses when a
	 * match is already running or the Crystal is invalid (missing block entity,
	 * wrong block, or no longer present).
	 */
	public boolean startGame(ServerLevel world, BlockPos crystalPos, BlockPos buttonPos) {
		if (phase != GamePhase.IDLE && phase != GamePhase.ENDED) {
			return false;
		}
		if (world == null || crystalPos == null) {
			return false;
		}
		if (world.getBlockState(crystalPos).getBlock() != ModBlocks.CRYSTAL) {
			return false;
		}
		if (!(world.getBlockEntity(crystalPos) instanceof CrystalBlockEntity crystal)) {
			return false;
		}
		crystal.resetHealth();
		this.world = world;
		this.crystalPos = crystalPos;
		this.buttonPos = buttonPos;
		this.currentWave = 0;
		this.phase = GamePhase.PREPARING;
		this.ticksInPhase = 0;
		this.startTick = server.getTickCount();
		this.warnedNextWave = false;
		this.aliveMonsters.clear();
		setButtonActive(world, buttonPos, true);
		broadcast("§aPreparação iniciada! Primeira onda em " + (GameConfig.PREPARATION_TICKS / 20) + " segundos.");
		return true;
	}

	private void setButtonActive(ServerLevel level, BlockPos pos, boolean active) {
		if (level == null || pos == null) {
			return;
		}
		BlockState state = level.getBlockState(pos);
		if (state.getBlock() == ModBlocks.START_BUTTON) {
			level.setBlock(pos, state.setValue(StartButtonBlock.ACTIVE, active), Block.UPDATE_ALL);
		}
	}

	public void tick() {
		if (phase == GamePhase.IDLE || phase == GamePhase.ENDED) {
			return;
		}

		// A removed/invalid Crystal must end the match cleanly rather than leave
		// an inconsistent match running.
		if (!isCrystalValid()) {
			endGame("§cA partida foi encerrada: o Cristal foi removido ou ficou inválido.");
			return;
		}

		aliveMonsters.removeIf(LivingEntity::isRemoved);
		ticksInPhase++;

		switch (phase) {
			case PREPARING -> {
				if (!warnedNextWave && ticksInPhase >= GameConfig.PREPARATION_TICKS - GameConfig.WAVE_WARNING_TICKS) {
					warnedNextWave = true;
					broadcast("§eOnda 1 se aproximando!");
				}
				if (ticksInPhase >= GameConfig.PREPARATION_TICKS) {
					startWave(1);
				}
			}
			case WAVE_ACTIVE -> {
				if (aliveMonsters.isEmpty()) {
					phase = GamePhase.INTERMISSION;
					ticksInPhase = 0;
					broadcast("§aOnda " + currentWave + " eliminada! Próxima onda em " + (GameConfig.INTERMISSION_TICKS / 20) + " segundos.");
				}
			}
			case INTERMISSION -> {
				if (!warnedNextWave && ticksInPhase >= GameConfig.INTERMISSION_TICKS - GameConfig.WAVE_WARNING_TICKS) {
					warnedNextWave = true;
					broadcast("§eOnda " + (currentWave + 1) + " se aproximando!");
				}
				if (ticksInPhase >= GameConfig.INTERMISSION_TICKS) {
					startWave(currentWave + 1);
				}
			}
		}
	}

	private void startWave(int wave) {
		this.currentWave = wave;
		this.phase = GamePhase.WAVE_ACTIVE;
		this.ticksInPhase = 0;
		this.warnedNextWave = false;

		List<AttackDirection> directions = WaveLogic.activeDirections(wave);
		List<MonsterType> composition = WaveLogic.waveComposition(wave);

		broadcast("§cOnda " + wave + "! " + composition.size() + " monstros vindo de: " + WaveLogic.describeDirections(directions) + ".");
		broadcast("§7Composição: " + describeComposition(composition) + ".");
		broadcast("§bVida do Cristal: " + crystalHealthText(), true);

		for (int i = 0; i < composition.size(); i++) {
			spawnMonster(composition.get(i), directions.get(i % directions.size()), i);
		}
	}

	private String describeComposition(List<MonsterType> composition) {
		Map<MonsterType, Integer> counts = new EnumMap<>(MonsterType.class);
		for (MonsterType type : composition) {
			counts.merge(type, 1, Integer::sum);
		}
		List<String> parts = new ArrayList<>();
		for (Map.Entry<MonsterType, Integer> entry : counts.entrySet()) {
			parts.add(entry.getValue() + "x " + monsterLabel(entry.getKey()));
		}
		return String.join(", ", parts);
	}

	private static String monsterLabel(MonsterType type) {
		return switch (type) {
			case SPIDER -> "Aranha de Cristal";
			case CREEPER -> "Creeper de Cristal";
			case ZOMBIE -> "Zumbi de Cristal";
			case SKELETON -> "Esqueleto de Cristal";
			case VEX -> "Vex de Cristal";
		};
	}

	private void spawnMonster(MonsterType type, AttackDirection direction, int index) {
		BlockPos spawn = findSpawnPos(direction, index);
		if (spawn == null) {
			MonstersRush.LOGGER.warn("No valid spawn position for wave monster (type={}, direction={}, index={}); skipping.", type, direction, index);
			return;
		}

		Mob monster = switch (type) {
			case SPIDER -> {
				CrystalSpiderEntity entity = new CrystalSpiderEntity(ModEntities.CRYSTAL_SPIDER, world);
				entity.setCrystalTarget(crystalPos);
				yield entity;
			}
			case CREEPER -> {
				CrystalCreeperEntity entity = new CrystalCreeperEntity(ModEntities.CRYSTAL_CREEPER, world);
				entity.setCrystalTarget(crystalPos);
				yield entity;
			}
			case ZOMBIE -> {
				CrystalZombieEntity entity = new CrystalZombieEntity(ModEntities.CRYSTAL_ZOMBIE, world);
				entity.setCrystalTarget(crystalPos);
				yield entity;
			}
			case SKELETON -> {
				CrystalSkeletonEntity entity = new CrystalSkeletonEntity(ModEntities.CRYSTAL_SKELETON, world);
				entity.setCrystalTarget(crystalPos);
				yield entity;
			}
			case VEX -> {
				CrystalVexEntity entity = new CrystalVexEntity(ModEntities.CRYSTAL_VEX, world);
				entity.setCrystalTarget(crystalPos);
				yield entity;
			}
		};

		monster.setPos(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
		monster.setPersistenceRequired();
		MonsterHealthBar.update(monster);
		world.addFreshEntity(monster);
		aliveMonsters.add(monster);
	}

	/**
	 * Finds a valid, loaded spawn position for the given direction. Returns null
	 * when no safe position is found within a limited number of attempts, so the
	 * wave is never blocked waiting on a position that cannot be produced.
	 */
	private BlockPos findSpawnPos(AttackDirection direction, int index) {
		int radius = GameConfig.SPAWN_RADIUS;
		int dx = 0;
		int dz = 0;
		switch (direction) {
			case NORTH -> dz = -radius;
			case SOUTH -> dz = radius;
			case EAST -> dx = radius;
			case WEST -> dx = -radius;
		}

		for (int attempt = 0; attempt < GameConfig.SPAWN_ATTEMPTS; attempt++) {
			int jx = ((index * 7 + attempt * 13) % (radius + 1)) - radius / 2;
			int jz = ((index * 11 + attempt * 17) % (radius + 1)) - radius / 2;
			BlockPos base = crystalPos.offset(dx + jx, 0, dz + jz);
			BlockPos spawn = findSurface(base);
			if (spawn != null) {
				return spawn;
			}
		}
		return null;
	}

	/**
	 * Finds the first open two-block air column above a solid, loaded block at or
	 * below the given position. Returns null when no suitable surface is found.
	 */
	private BlockPos findSurface(BlockPos from) {
		for (int dy = 0; dy < GameConfig.SPAWN_Y_SEARCH; dy++) {
			BlockPos below = from.below(dy);
			BlockPos feet = below.above();
			if (!world.isLoaded(feet)) {
				continue;
			}
			BlockState floor = world.getBlockState(below);
			BlockState feetState = world.getBlockState(feet);
			BlockState headState = world.getBlockState(feet.above());
			if (floor.canOcclude() && !feetState.canOcclude() && !headState.canOcclude()) {
				return feet;
			}
		}
		return null;
	}

	private boolean isCrystalValid() {
		return world != null && crystalPos != null && world.getBlockState(crystalPos).getBlock() == ModBlocks.CRYSTAL;
	}

	private String crystalHealthText() {
		if (world != null && crystalPos != null && world.getBlockEntity(crystalPos) instanceof CrystalBlockEntity crystal) {
			return Math.round(crystal.getHealth()) + "/" + GameConfig.CRYSTAL_MAX_HEALTH;
		}
		return "?/" + GameConfig.CRYSTAL_MAX_HEALTH;
	}

	/**
	 * Applies damage to the Crystal (server-authoritative, in the arena dimension).
	 * Guards the position, the phase and the dimension so stray monsters can never
	 * hit the wrong Crystal or a match that already ended.
	 */
	public void damageCrystal(BlockPos pos, float amount) {
		if (world == null || crystalPos == null || !crystalPos.equals(pos)) {
			return;
		}
		if (phase != GamePhase.WAVE_ACTIVE && phase != GamePhase.INTERMISSION) {
			return;
		}
		if (world.getBlockEntity(crystalPos) instanceof CrystalBlockEntity crystal) {
			float scaled = amount * WaveLogic.damageScale(currentWave);
			crystal.damage(scaled);
			if (crystal.getHealth() <= 0) {
				endGame("§cPartida encerrada! O cristal foi destruído.");
			} else {
				broadcast("§eCristal danificado! HP: " + Math.round(crystal.getHealth()) + "/" + GameConfig.CRYSTAL_MAX_HEALTH, true);
			}
		}
	}

	/** Ends the match once, discarding only the monsters that belong to it. */
	private void endGame(String message) {
		if (phase == GamePhase.ENDED) {
			return;
		}
		phase = GamePhase.ENDED;
		long survivedTicks = server.getTickCount() - startTick;
		long seconds = survivedTicks / 20;
		broadcast(message);
		broadcast("§cOnda alcançada: " + currentWave + " — Tempo sobrevivido: " + TimeFormat.format(seconds));
		for (LivingEntity monster : aliveMonsters) {
			monster.discard();
		}
		aliveMonsters.clear();
		setButtonActive(world, buttonPos, false);
		buttonPos = null;
		world = null;
		crystalPos = null;
	}

	private void broadcast(String message) {
		broadcast(message, false);
	}

	private void broadcast(String message, boolean overlay) {
		server.getPlayerList().broadcastSystemMessage(Component.literal(message), overlay);
	}
}
