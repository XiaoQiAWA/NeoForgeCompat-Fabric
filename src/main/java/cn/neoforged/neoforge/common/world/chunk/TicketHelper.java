package cn.neoforged.neoforge.common.world.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.TicketStorage;

import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * NeoForge 兼容层：票证清理辅助。
 *
 * <p>NeoForge 原版补丁为 TicketStorage 增加了强制票证查询接口，
 * 原版 26.4 没有；兼容层保留 API 形状，清理操作在 Fabric 上退化为无操作。</p>
 */
public class TicketHelper {
  private final Map<BlockPos, TicketSet> blockTickets;
  private final Map<UUID, TicketSet> entityTickets;
  private final TicketStorage saveData;
  private final Identifier controllerId;

  TicketHelper(TicketStorage saveData, Identifier controllerId, Map<BlockPos, TicketSet> blockTickets, Map<UUID, TicketSet> entityTickets) {
    this.saveData = saveData;
    this.controllerId = controllerId;
    this.blockTickets = blockTickets;
    this.entityTickets = entityTickets;
  }

  /**
   * {@return all "BLOCK" tickets this controller had registered and which block positions are forcing which chunks}
   */
  public Map<BlockPos, TicketSet> getBlockTickets() {
    return blockTickets;
  }

  /**
   * {@return all "ENTITY" tickets this controller had registered and which entity (UUID) is forcing which chunks}
   */
  public Map<UUID, TicketSet> getEntityTickets() {
    return entityTickets;
  }

  /**
   * Removes all tickets that a given block was responsible for; both normal and ones forcing natural spawning.
   *
   * @param owner Block that was responsible.
   */
  public void removeAllTickets(BlockPos owner) {
    // Fabric：原版强制票证由原版自行管理，无需额外清理
  }

  /**
   * Removes all tickets that a given entity (UUID) was responsible for; both normal and ones forcing natural spawning.
   *
   * @param owner Entity (UUID) that was responsible.
   */
  public void removeAllTickets(UUID owner) {
    // Fabric：原版强制票证由原版自行管理，无需额外清理
  }

  /**
   * Removes the ticket for the given chunk that a given block was responsible for.
   *
   * @param owner                block that was responsible
   * @param chunk                chunk to remove ticket of
   * @param forceNaturalSpawning whether the ticket to remove represents a ticket that is forcing natural spawning
   */
  public void removeTicket(BlockPos owner, long chunk, boolean forceNaturalSpawning) {
    // Fabric：原版强制票证由原版自行管理，无需额外清理
  }

  /**
   * Removes the ticket for the given chunk that a given entity (UUID) was responsible for.
   *
   * @param owner                entity (UUID) that was responsible
   * @param chunk                chunk to remove ticket of
   * @param forceNaturalSpawning whether the ticket to remove represents a ticket that is forcing natural spawning
   */
  public void removeTicket(UUID owner, long chunk, boolean forceNaturalSpawning) {
    // Fabric：原版强制票证由原版自行管理，无需额外清理
  }
}
