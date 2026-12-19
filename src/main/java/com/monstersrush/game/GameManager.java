package com.monstersrush.game;

import com.monstersrush.block.CrystalBlockEntity;
import com.monstersrush.entity.CrystalCreeperEntity;
import com.monstersrush.entity.CrystalSpiderEntity;
import com.monstersrush.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-authoritative game state and wave driver.
 *
 * <p>Lifecycle: created on {@code SERVER_STARTED}, cleared on {@code SERVER_STOPPING},
 * and advanced every server tick by {@code END_SERVER_TICK}.</p>
 *
 * <p>Phases: IDLE -> PREPARING -> WAVE_ACTIVE <-> INTERMISSION ... -> ENDED.</p>
 */
public final class GameManager {
	private static GameManager instance;

	private final MinecraftServer server;

	private GamePhase phase = GamePhase.IDLE;
	private int currentWave = 0;
	private BlockPos crystalPos;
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

	/**
	 * Starts a match defending the given Crystal. Refuses if a match is
	 * already running (prevents duplicate matches).
	 */
	public boolean startGame(BlockPos pos) {
		if (phase != GamePhase.IDLE && phase != GamePhase.ENDED) {
			return false;
		}
		this.crystalPos = pos;
		this.currentWave = 0;
		this.phase = GamePhase.PREPARING;
		this.ticksInPhase = 0;
		this.startTick = server.getTickCount();
		this.warnedNextWave = false;
		this.aliveMonsters.clear();
		broadcast("§aPreparação iniciada! Primeira onda em " + (GameConfig.PREPARATION_TICKS / 20) + " segundos.");
		return true;
	}

	public void tick() {
		if (phase == GamePhase.IDLE || phase == GamePhase.ENDED) {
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

		List<AttackDirection> directions = activeDirections(wave);
		int count = Math.min(GameConfig.BASE_MONSTERS + wave * GameConfig.MONSTERS_PER_WAVE, GameConfig.MAX_MONSTERS_PER_WAVE);

		broadcast("§cOnda " + wave + "! " + count + " monstros vindo de: " + describeDirections(directions) + ".");

		ServerLevel world = server.overworld();
		for (int i = 0; i < count; i++) {
			spawnMonster(world, directions.get(i % directions.size()), i);
		}
	}

	private void spawnMonster(ServerLevel world, AttackDirection direction, int index) {
		boolean creeper = index % GameConfig.CREEPER_EVERY == 0;
		Mob monster;
		if (creeper) {
			CrystalCreeperEntity c = new CrystalCreeperEntity(ModEntities.CRYSTAL_CREEPER, world);
			c.setCrystalTarget(crystalPos);
			monster = c;
		} else {
			CrystalSpiderEntity s = new CrystalSpiderEntity(ModEntities.CRYSTAL_SPIDER, world);
			s.setCrystalTarget(crystalPos);
			monster = s;
		}

		BlockPos spawn = findSpawnPos(direction, index);
		monster.setPos(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
		monster.setPersistenceRequired();
		world.addFreshEntity(monster);
		aliveMonsters.add(monster);
	}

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

		// Jitter along the side so monsters are not stacked on one block.
		int jx = (index * 7) % (radius / 2) - (radius / 4);
		int jz = (index * 11) % (radius / 2) - (radius / 4);

		ServerLevel world = server.overworld();
		BlockPos search = crystalPos.offset(dx + jx, 0, dz + jz).atY(crystalPos.getY());

		// Find the first solid surface at or below the Crystal height.
		for (int dy = 0; dy < GameConfig.SPAWN_Y_SEARCH; dy++) {
			BlockPos below = search.below(dy);
			BlockState state = world.getBlockState(below);
			if (state.canOcclude()) {
				return below.above();
			}
		}
		return search;
	}

	private List<AttackDirection> activeDirections(int wave) {
		List<AttackDirection> result = new ArrayList<>();
		AttackDirection[] all = AttackDirection.values();
		for (int i = 0; i < all.length; i++) {
			if (wave >= GameConfig.DIRECTION_UNLOCK_WAVES[i]) {
				result.add(all[i]);
			}
		}
		return result;
	}

	private String describeDirections(List<AttackDirection> directions) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < directions.size(); i++) {
			if (i > 0) {
				sb.append(i == directions.size() - 1 ? " e " : ", ");
			}
			sb.append(directions.get(i).name());
		}
		return sb.toString();
	}

	/** Applies damage to the Crystal (server-authoritative). */
	public void damageCrystal(BlockPos pos, float amount) {
		if (crystalPos == null || !crystalPos.equals(pos)) {
			return;
		}
		if (phase != GamePhase.WAVE_ACTIVE && phase != GamePhase.INTERMISSION) {
			return;
		}
		ServerLevel world = server.overworld();
		if (world.getBlockEntity(crystalPos) instanceof CrystalBlockEntity crystal) {
			float scaled = amount * (1.0f + GameConfig.DAMAGE_ESCALATION_STEP * (currentWave - 1));
			crystal.damage(scaled);
			if (crystal.getHealth() <= 0) {
				endGame();
			} else {
				broadcast("§eCristal danificado! HP: " + Math.round(crystal.getHealth()) + "/" + GameConfig.CRYSTAL_MAX_HEALTH, true);
			}
		}
	}

	private void endGame() {
		phase = GamePhase.ENDED;
		long survivedTicks = server.getTickCount() - startTick;
		long seconds = survivedTicks / 20;
		broadcast("§cPartida encerrada! O cristal foi destruído.");
		broadcast("§cOnda alcançada: " + currentWave + " — Tempo sobrevivido: " + formatTime(seconds));
		for (LivingEntity monster : aliveMonsters) {
			monster.discard();
		}
		aliveMonsters.clear();
	}

	private String formatTime(long seconds) {
		return String.format("%02d:%02d", seconds / 60, seconds % 60);
	}

	private void broadcast(String message) {
		broadcast(message, false);
	}

	private void broadcast(String message, boolean overlay) {
		server.getPlayerList().broadcastSystemMessage(Component.literal(message), overlay);
	}
}
