package net.darkhax.bookshelf.internal.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Calculates how likely the entries of a loot pool are to generate at least once each time the loot table is used. The
 * results assume that the player has no luck or enchantments, and that conditions are met. Conditions that are a random
 * chance are included in the result when they do not affect the odds of other entries.
 * <p>
 * This reads the JSON form of the loot table, because the game does not give access to the contents of the table itself.
 */
public final class LootOdds {

    public static final class Pool {

        /**
         * The number of times the pool is rolled, or null if it can not be known in advance.
         */
        public final Range rolls;

        /**
         * The IDs of the conditions of the pool that are not included in the odds.
         */
        public final List<String> conditions;

        /**
         * The entries in the pool. The most likely entries are first.
         */
        public final List<Entry> entries;

        private Pool(Range rolls, List<String> conditions, List<Entry> entries) {
            this.rolls = rolls;
            this.conditions = conditions;
            this.entries = entries;
        }
    }

    public static final class Entry {

        /**
         * The chance of the entry being generated at least once. This will be NaN when it is not known.
         */
        public final double chance;

        /**
         * The type of the entry, such as minecraft:item.
         */
        public final String type;

        /**
         * The name of the item, tag, or loot table. This is empty if the entry has no name.
         */
        public final String name;

        /**
         * The size of the item stack, or null if it can not be known in advance.
         */
        public final Range count;

        /**
         * The IDs of the conditions that are required for this entry.
         */
        public final List<String> conditions;

        private Entry(double chance, String type, String name, Range count, List<String> conditions) {
            this.chance = chance;
            this.type = type;
            this.name = name;
            this.count = count;
            this.conditions = conditions;
        }
    }

    public static final class Range {

        public final int min;
        public final int max;

        private Range(int min, int max) {
            this.min = min;
            this.max = max;
        }

        public boolean isOne() {
            return this.min == 1 && this.max == 1;
        }

        @Override
        public String toString() {
            return this.min == this.max ? Integer.toString(this.min) : this.min + "-" + this.max;
        }
    }

    /**
     * Gets the number of items in a tag. This is needed for entries that can expand to every item in a tag.
     */
    public interface TagSize {
        int get(String tag);
    }

    private final TagSize tags;
    private final JsonElement rolls;
    private final double poolChance;
    private final List<Entry> entries = new ArrayList<>();

    private LootOdds(TagSize tags, JsonElement rolls, double poolChance) {
        this.tags = tags;
        this.rolls = rolls;
        this.poolChance = poolChance;
    }

    /**
     * Gets the odds of every pool in a loot table.
     */
    public static List<Pool> of(JsonElement table, TagSize tags) {
        final List<Pool> pools = new ArrayList<>();
        if (table.isJsonObject()) {
            for (JsonObject pool : objects(table.getAsJsonObject(), "pools")) {
                double poolChance = 1d;
                final List<String> conditions = new ArrayList<>();
                for (JsonObject condition : objects(pool, "conditions")) {
                    poolChance *= randomChance(condition);
                    if (!isFixedChance(condition)) {
                        conditions.add(id(condition, "condition"));
                    }
                }
                final LootOdds odds = new LootOdds(tags, pool.get("rolls"), poolChance);
                odds.addAll(objects(pool, "entries"), 0, Collections.emptyList());
                odds.entries.sort(Comparator.comparingDouble((Entry entry) -> entry.chance).reversed());
                pools.add(new Pool(range(pool.get("rolls")), conditions, odds.entries));
            }
        }
        return pools;
    }

    /**
     * Adds entries that are all available at the same time.
     *
     * @param siblings    The entries to add.
     * @param otherWeight The weight of everything else that competes with these entries.
     * @param inherited   Conditions that apply to all the entries.
     */
    private void addAll(List<JsonObject> siblings, int otherWeight, List<String> inherited) {
        final int total = siblings.stream().mapToInt(this::weight).sum();
        for (JsonObject entry : siblings) {
            this.add(entry, otherWeight + total - this.weight(entry), inherited);
        }
    }

    private void add(JsonObject entry, int otherWeight, List<String> inherited) {
        final List<String> conditions = new ArrayList<>(inherited);
        if (!entry.has("children")) {
            this.addSingle(entry, otherWeight, conditions);
            return;
        }
        conditions.addAll(conditionIds(entry));
        if (id(entry, "type").equals("minecraft:alternatives")) {
            // Only the first child that meets its conditions is used, so they never compete with each other. A child
            // also depends on the conditions of those before it not being met.
            for (JsonObject child : objects(entry, "children")) {
                this.add(child, otherWeight, conditions);
                conditions.addAll(conditionIds(child));
            }
        }
        else {
            this.addAll(objects(entry, "children"), otherWeight, conditions);
        }
    }

    private void addSingle(JsonObject entry, int otherWeight, List<String> conditions) {
        double entryChance = 1d;
        for (JsonObject condition : objects(entry, "conditions")) {
            if (otherWeight == 0) {
                entryChance *= randomChance(condition);
            }
            if (otherWeight != 0 || !isFixedChance(condition)) {
                conditions.add(id(condition, "condition"));
            }
        }
        final int weight = this.weight(entry);
        final int size = this.expandedSize(entry);
        final double chance = weight <= 0 ? 0d : this.poolChance * chanceFromRolls(this.rolls, entryChance * weight / size / (weight + otherWeight));
        final JsonElement name = entry.get("name");
        this.entries.add(new Entry(chance, id(entry, "type"), name != null && name.isJsonPrimitive() ? name.getAsString() : "", count(entry), conditions));
    }

    /**
     * Gets the total weight that an entry adds to the pool when all conditions are met.
     */
    private int weight(JsonObject entry) {
        if (entry.has("children")) {
            final List<JsonObject> children = objects(entry, "children");
            return id(entry, "type").equals("minecraft:alternatives") ? (children.isEmpty() ? 0 : this.weight(children.get(0))) : children.stream().mapToInt(this::weight).sum();
        }
        final int weight = entry.has("weight") ? entry.get("weight").getAsInt() : 1;
        return weight * this.expandedSize(entry);
    }

    /**
     * Gets the number of entries that a single entry will be turned into.
     */
    private int expandedSize(JsonObject entry) {
        final boolean expanded = id(entry, "type").equals("minecraft:tag") && entry.has("expand") && entry.get("expand").getAsBoolean();
        return expanded ? Math.max(1, this.tags.get(entry.get("name").getAsString())) : 1;
    }

    private static List<String> conditionIds(JsonObject entry) {
        final List<String> conditions = new ArrayList<>();
        objects(entry, "conditions").forEach(condition -> conditions.add(id(condition, "condition")));
        return conditions;
    }

    /**
     * Gets the chance of a condition being met, or 1 if the condition is not random.
     */
    private static double randomChance(JsonObject condition) {
        final String id = id(condition, "condition");
        JsonElement chance = null;
        if (id.equals("minecraft:random_chance") || id.equals("minecraft:random_chance_with_looting")) {
            chance = condition.get("chance");
        }
        else if (id.equals("minecraft:table_bonus") && condition.has("chances") && condition.getAsJsonArray("chances").size() > 0) {
            chance = condition.getAsJsonArray("chances").get(0);
        }
        return isNumber(chance) ? Math.max(0d, Math.min(1d, chance.getAsDouble())) : 1d;
    }

    /**
     * Checks if a condition is a random chance that nothing else can change, in which case the odds already say it all.
     */
    private static boolean isFixedChance(JsonObject condition) {
        return id(condition, "condition").equals("minecraft:random_chance") && isNumber(condition.get("chance"));
    }

    /**
     * Calculates the chance of something happening at least once.
     *
     * @param rolls  The number of attempts.
     * @param chance The chance of it happening in a single attempt.
     * @return The chance of it happening at least once, or NaN if the number of attempts can not be known.
     */
    private static double chanceFromRolls(JsonElement rolls, double chance) {
        if (isBinomial(rolls)) {
            final Range n = range(rolls.getAsJsonObject().get("n"));
            final JsonElement p = rolls.getAsJsonObject().get("p");
            return n == null || n.min != n.max || !isNumber(p) ? Double.NaN : 1d - Math.pow(1d - Math.max(0d, Math.min(1d, p.getAsDouble())) * chance, Math.max(0, n.min));
        }
        final Range range = range(rolls);
        if (range == null) {
            return Double.NaN;
        }
        double none = 0d;
        for (int i = range.min; i <= range.max; i++) {
            none += Math.pow(1d - chance, Math.max(0, i));
        }
        return 1d - none / (range.max - range.min + 1);
    }

    private static Range count(JsonObject entry) {
        Range count = new Range(1, 1);
        for (JsonObject function : objects(entry, "functions")) {
            if (id(function, "function").equals("minecraft:set_count")) {
                final Range value = range(function.get("count"));
                if (value == null) {
                    return null;
                }
                final boolean add = function.has("add") && function.get("add").getAsBoolean();
                count = add ? new Range(count.min + value.min, count.max + value.max) : value;
            }
        }
        return count;
    }

    private static Range range(JsonElement provider) {
        if (isNumber(provider)) {
            final int value = Math.round(provider.getAsFloat());
            return new Range(value, value);
        }
        if (provider == null || !provider.isJsonObject()) {
            return null;
        }
        final JsonObject json = provider.getAsJsonObject();
        if (isBinomial(json)) {
            final Range n = range(json.get("n"));
            return n == null ? null : new Range(0, Math.max(0, n.max));
        }
        if (json.has("value") && id(json, "type").equals("minecraft:constant")) {
            return range(json.get("value"));
        }
        if (json.has("min") && json.has("max") && (!json.has("type") || id(json, "type").equals("minecraft:uniform"))) {
            final Range min = range(json.get("min"));
            final Range max = range(json.get("max"));
            // The game uses the minimum when the range is inverted.
            return min == null || max == null || min.min != min.max || max.min != max.max ? null : new Range(min.min, Math.max(min.min, max.max));
        }
        return null;
    }

    private static boolean isBinomial(JsonElement provider) {
        return provider != null && provider.isJsonObject() && id(provider.getAsJsonObject(), "type").equals("minecraft:binomial");
    }

    private static boolean isNumber(JsonElement element) {
        return element != null && element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber();
    }

    private static String id(JsonObject object, String key) {
        final JsonElement id = object.get(key);
        return id == null || !id.isJsonPrimitive() ? "" : id.getAsString().indexOf(':') < 0 ? "minecraft:" + id.getAsString() : id.getAsString();
    }

    private static List<JsonObject> objects(JsonObject parent, String key) {
        final List<JsonObject> objects = new ArrayList<>();
        final JsonElement value = parent.get(key);
        if (value instanceof JsonArray) {
            for (JsonElement element : value.getAsJsonArray()) {
                if (element.isJsonObject()) {
                    objects.add(element.getAsJsonObject());
                }
            }
        }
        return objects;
    }
}
