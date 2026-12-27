package cn.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import cn.neoforged.bus.api.ICancellableEvent;

/** NeoForge 兼容层：动物驯服事件。 */
public class AnimalTameEvent extends LivingEvent implements ICancellableEvent {
  private final Animal animal;
  private final Player tamer;

  public AnimalTameEvent(Animal animal, Player tamer) {
    super(animal);
    this.animal = animal;
    this.tamer = tamer;
  }

  public Animal getAnimal() {
    return animal;
  }

  public Player getTamer() {
    return tamer;
  }
}
