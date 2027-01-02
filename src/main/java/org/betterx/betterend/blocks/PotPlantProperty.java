package org.betterx.betterend.blocks;

import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public final class PotPlantProperty extends Property<PotPlantProperty.Slot> {
    private final List<Slot> slots;

    PotPlantProperty(int maximum) {
        super("plant_id", Slot.class);
        slots = IntStream.rangeClosed(0, maximum).mapToObj(Slot::new).toList();
    }

    public Slot slot(int id) {
        return slots.get(id);
    }

    @Override
    public List<Slot> getPossibleValues() {
        return slots;
    }

    @Override
    public String getName(Slot value) {
        return Integer.toString(value.id());
    }

    @Override
    public Optional<Slot> getValue(String name) {
        try {
            int id = Integer.parseInt(name);
            return id >= 0 && id < slots.size() ? Optional.of(slot(id)) : Optional.empty();
        } catch (NumberFormatException ignored) {
            return Optional.empty();
        }
    }

    @Override
    public int getInternalIndex(Slot value) {
        return value.id();
    }

    public record Slot(int id) implements Comparable<Slot> {
        @Override
        public int compareTo(Slot other) {
            return Integer.compare(id, other.id);
        }

        @Override
        public int hashCode() {
            // Block-state keys hash by summing their entries. Leave room for soil and light IDs.
            return id << 6;
        }
    }
}
