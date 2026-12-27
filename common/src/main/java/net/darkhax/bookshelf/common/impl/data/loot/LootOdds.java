package net.darkhax.bookshelf.common.impl.data.loot;

import net.darkhax.bookshelf.common.api.loot.LootPoolEntryDescriptions;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorCompositeEntryBase;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorCompositeLootItemCondition;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorExpandableContainerBase;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorLootPool;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorLootPoolEntryContainer;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorLootPoolSingletonContainer;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorNestedLootTable;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorSequenceFunction;
import net.darkhax.bookshelf.common.mixin.access.loot.AccessorSetItemCountFunction;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.AlternativesEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Calculates how likely the entries of a loot pool are to generate at least once each time the loot table is used. The
 * results assume that the player has no luck or enchantments, and that conditions are met. Conditions that are a random
 * chance are included in the result when they do not affect the odds of other entries.
 */
public final class LootOdds {

    /**
     * @param rolls      The number of times the pool is rolled, or null if it can not be known in advance.
     * @param conditions The conditions of the pool that are not included in the odds.
     * @param entries    The entries in the pool. The most likely entries are first.
     */
    public record Pool(@Nullable Range rolls, List<LootItemCondition> conditions, List<Entry> entries) {
    }

    /**
     * @param chance     The chance of the entry being generated at least once. This will be NaN when it is not known.
     * @param items      The items that will be generated.
     * @param table      The ID of the loot table that is used, if the entry is a reference to another table.
     * @param count      The size of the item stack, or null if it can not be known in advance.
     * @param conditions The conditions that are required for this entry.
     */
    public record Entry(double chance, List<ItemStack> items, @Nullable Identifier table, @Nullable Range count, List<LootItemCondition> conditions) {
    }

    public record Range(int min, int max) {

        public boolean isOne() {
            return this.min == 1 && this.max == 1;
        }

        @Override
        public String toString() {
            return this.min == this.max ? Integer.toString(this.min) : this.min + "-" + this.max;
        }
    }

    private final MinecraftServer server;
    private final ContextIntProvider rolls;
    private final double poolChance;
    private final List<Entry> entries = new ArrayList<>();

    private LootOdds(MinecraftServer server, ContextIntProvider rolls, double poolChance) {
        this.server = server;
        this.rolls = rolls;
        this.poolChance = poolChance;
    }

    public static Pool of(MinecraftServer server, LootPool pool) {
        final AccessorLootPool access = (AccessorLootPool) pool;
        final List<LootItemCondition> conditions = new ArrayList<>();
        double poolChance = 1d;
        for (LootItemCondition condition : conditions(access.bookshelf$condition())) {
            poolChance *= randomChance(condition);
            if (!isFixedChance(condition)) {
                conditions.add(condition);
            }
        }
        final LootOdds odds = new LootOdds(server, access.bookshelf$rolls().value(), poolChance);
        odds.addAll(access.bookshelf$entries(), 0, List.of());
        odds.entries.sort(Comparator.comparingDouble(Entry::chance).reversed());
        return new Pool(range(access.bookshelf$rolls().value()), conditions, odds.entries);
    }

    /**
     * Adds entries that are all available at the same time.
     *
     * @param siblings    The entries to add.
     * @param otherWeight The weight of everything else that competes with these entries.
     * @param inherited   Conditions that apply to all the entries.
     */
    private void addAll(List<LootPoolEntryContainer> siblings, int otherWeight, List<LootItemCondition> inherited) {
        final int total = siblings.stream().mapToInt(this::weight).sum();
        for (LootPoolEntryContainer entry : siblings) {
            this.add(entry, otherWeight + total - this.weight(entry), inherited);
        }
    }

    private void add(LootPoolEntryContainer entry, int otherWeight, List<LootItemCondition> inherited) {
        final List<LootItemCondition> conditions = new ArrayList<>(inherited);
        conditions.addAll(conditions(((AccessorLootPoolEntryContainer) entry).bookshelf$condition()));
        if (entry instanceof AlternativesEntry && entry instanceof AccessorCompositeEntryBase composite) {
            // Only the first child that meets its conditions is used, so they never compete with each other. A child
            // also depends on the conditions of those before it not being met.
            final List<LootItemCondition> previous = new ArrayList<>(conditions);
            for (LootPoolEntryContainer child : composite.bookshelf$children()) {
                this.add(child, otherWeight, List.copyOf(previous));
                previous.addAll(conditions(((AccessorLootPoolEntryContainer) child).bookshelf$condition()));
            }
        }
        else if (entry instanceof AccessorCompositeEntryBase composite) {
            this.addAll(composite.bookshelf$children(), otherWeight, conditions);
        }
        else {
            this.addSingle(entry, otherWeight, conditions);
        }
    }

    private void addSingle(LootPoolEntryContainer entry, int otherWeight, List<LootItemCondition> allConditions) {
        double entryChance = 1d;
        final List<LootItemCondition> conditions = new ArrayList<>(allConditions);
        if (otherWeight == 0) {
            // Inherited conditions can be from another entry, so only the conditions of the entry itself are included.
            for (LootItemCondition condition : conditions(((AccessorLootPoolEntryContainer) entry).bookshelf$condition())) {
                entryChance *= randomChance(condition);
                if (isFixedChance(condition)) {
                    conditions.remove(condition);
                }
            }
        }
        final Range count = entry instanceof AccessorLootPoolSingletonContainer ? count(functions(((AccessorLootPoolEntryContainer) entry).bookshelf$modifier())) : null;
        final int weight = entry instanceof AccessorLootPoolSingletonContainer single ? single.bookshelf$weight() : 0;
        final boolean expand = entry instanceof AccessorExpandableContainerBase expandable && expandable.bookshelf$expand();
        if (entry instanceof AccessorNestedLootTable nested) {
            // When expanded, every table is its own entry with the same weight. Otherwise, all of them are used at once.
            final double chance = this.chance(weight, otherWeight + (expand ? weight * Math.max(0, nested.bookshelf$value().size() - 1) : 0), entryChance);
            for (Holder<LootTable> table : nested.bookshelf$value()) {
                final List<ItemStack> items = new ArrayList<>();
                if (table.unwrapKey().isEmpty()) {
                    LootPoolEntryDescriptions.getPotentialItems(this.server, table.value(), items::add);
                }
                this.entries.add(new Entry(chance, items, table.unwrapKey().map(key -> key.identifier()).orElse(null), count, conditions));
            }
            return;
        }
        final List<ItemStack> items = new ArrayList<>();
        LootPoolEntryDescriptions.getPotentialItems(this.server, entry, items::add);
        if (expand) {
            // Every item in the tag is its own entry with the same weight.
            final double chance = this.chance(weight, otherWeight + weight * Math.max(0, items.size() - 1), entryChance);
            items.forEach(item -> this.entries.add(new Entry(chance, List.of(item), null, count, conditions)));
            return;
        }
        this.entries.add(new Entry(this.chance(weight, otherWeight, entryChance), items, null, count, conditions));
    }

    /**
     * Gets the total weight that an entry adds to the pool when all conditions are met.
     */
    private int weight(LootPoolEntryContainer entry) {
        if (entry instanceof AccessorCompositeEntryBase composite) {
            final List<LootPoolEntryContainer> children = composite.bookshelf$children();
            return entry instanceof AlternativesEntry ? (children.isEmpty() ? 0 : this.weight(children.getFirst())) : children.stream().mapToInt(this::weight).sum();
        }
        if (entry instanceof AccessorExpandableContainerBase expandable && expandable.bookshelf$expand()) {
            int size = 0;
            if (entry instanceof AccessorNestedLootTable nested) {
                size = nested.bookshelf$value().size();
            }
            else {
                final List<ItemStack> items = new ArrayList<>();
                LootPoolEntryDescriptions.getPotentialItems(this.server, entry, items::add);
                size = items.size();
            }
            return ((AccessorLootPoolSingletonContainer) entry).bookshelf$weight() * size;
        }
        return entry instanceof AccessorLootPoolSingletonContainer single ? single.bookshelf$weight() : 0;
    }

    private double chance(int weight, int otherWeight, double entryChance) {
        return weight <= 0 ? 0d : this.poolChance * chanceFromRolls(this.rolls, entryChance * weight / (weight + otherWeight));
    }

    /**
     * Gets the individual conditions that must all be met.
     */
    private static List<LootItemCondition> conditions(Optional<Holder<LootItemCondition>> holder) {
        final List<LootItemCondition> conditions = new ArrayList<>();
        holder.ifPresent(condition -> flatten(condition.value(), conditions));
        return conditions;
    }

    private static void flatten(LootItemCondition condition, List<LootItemCondition> conditions) {
        if (condition instanceof AllOfCondition && condition instanceof AccessorCompositeLootItemCondition composite) {
            composite.bookshelf$terms().forEach(term -> flatten(term.value(), conditions));
        }
        else {
            conditions.add(condition);
        }
    }

    /**
     * Gets the individual functions that are applied, in order.
     */
    private static List<LootItemFunction> functions(Optional<Holder<LootItemFunction>> holder) {
        final List<LootItemFunction> functions = new ArrayList<>();
        holder.ifPresent(function -> flatten(function.value(), functions));
        return functions;
    }

    private static void flatten(LootItemFunction function, List<LootItemFunction> functions) {
        if (function instanceof AccessorSequenceFunction sequence) {
            sequence.bookshelf$functions().forEach(child -> flatten(child.value(), functions));
        }
        else {
            functions.add(function);
        }
    }

    /**
     * Gets the chance of a condition being met, or 1 if the condition is not random.
     */
    private static double randomChance(LootItemCondition condition) {
        double chance = 1d;
        if (condition instanceof LootItemRandomChanceCondition random && random.chance().value() instanceof ConstantValue constant) {
            chance = constant.value();
        }
        else if (condition instanceof LootItemRandomChanceWithEnchantedBonusCondition random) {
            chance = random.unenchantedChance();
        }
        else if (condition instanceof BonusLevelTableCondition bonus && !bonus.values().isEmpty()) {
            chance = bonus.values().getFirst();
        }
        return Math.clamp(chance, 0d, 1d);
    }

    /**
     * Checks if a condition is a random chance that nothing else can change, in which case the odds already say it all.
     */
    private static boolean isFixedChance(LootItemCondition condition) {
        return condition instanceof LootItemRandomChanceCondition random && random.chance().value() instanceof ConstantValue;
    }

    /**
     * Calculates the chance of something happening at least once.
     *
     * @param rolls  The number of attempts.
     * @param chance The chance of it happening in a single attempt.
     * @return The chance of it happening at least once, or NaN if the number of attempts can not be known.
     */
    private static double chanceFromRolls(ContextIntProvider rolls, double chance) {
        if (rolls instanceof BinomialDistributionGenerator binomial && binomial.p().value() instanceof ConstantValue p) {
            final Range n = range(binomial.n().value());
            return n == null || n.min() != n.max() ? Double.NaN : 1d - Math.pow(1d - Math.clamp(p.value(), 0d, 1d) * chance, Math.max(0, n.min()));
        }
        final Range range = range(rolls);
        if (range == null) {
            return Double.NaN;
        }
        double none = 0d;
        for (int i = range.min(); i <= range.max(); i++) {
            none += Math.pow(1d - chance, Math.max(0, i));
        }
        return 1d - none / (range.max() - range.min() + 1);
    }

    @Nullable
    private static Range count(List<LootItemFunction> functions) {
        Range count = new Range(1, 1);
        for (LootItemFunction function : functions) {
            if (function instanceof AccessorSetItemCountFunction setCount) {
                final Range value = range(setCount.bookshelf$count().value());
                if (value == null) {
                    return null;
                }
                count = setCount.bookshelf$add() ? new Range(count.min() + value.min(), count.max() + value.max()) : value;
            }
        }
        return count;
    }

    @Nullable
    private static Range range(ContextIntProvider provider) {
        if (provider instanceof net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue constant) {
            return new Range(constant.value(), constant.value());
        }
        if (provider instanceof UniformGenerator uniform) {
            final Range min = range(uniform.min().value());
            final Range max = range(uniform.max().value());
            // The game uses the minimum when the range is inverted.
            return min == null || max == null || min.min() != min.max() || max.min() != max.max() ? null : new Range(min.min(), Math.max(min.min(), max.max()));
        }
        if (provider instanceof BinomialDistributionGenerator binomial) {
            final Range n = range(binomial.n().value());
            return n == null ? null : new Range(0, Math.max(0, n.max()));
        }
        return null;
    }
}
