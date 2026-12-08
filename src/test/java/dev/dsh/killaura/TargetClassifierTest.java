package dev.dsh.killaura;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class TargetClassifierTest {
    @Test
    void classifiesAlwaysHostileMobs() {
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:zombie", true, false, true));
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:creeper", true, false, true));
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:piglin_brute", true, false, true));
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:ender_dragon", true, false, true));
    }

    @Test
    void classifiesConditionalMobsAsNeutral() {
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:enderman", true, true, true));
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:zombified_piglin", true, true, true));
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:wolf", false, true, true));
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:iron_golem", false, true, true));

        // 1.21.1: piglin is Enemy but conditional; the rest are conditional without Enemy.
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:piglin", true, false, true));
        for (String id : List.of(
                "minecraft:llama",
                "minecraft:trader_llama",
                "minecraft:panda",
                "minecraft:goat",
                "minecraft:pufferfish")) {
            assertEquals(TargetClassifier.Kind.NEUTRAL,
                    TargetClassifier.classify(id, false, false, true), id);
        }
    }

    @Test
    void classifiesFriendlyMobsByDropTable() {
        assertEquals(TargetClassifier.Kind.FRIENDLY_DROPS,
                TargetClassifier.classify("minecraft:cow", false, false, true));
        assertEquals(TargetClassifier.Kind.FRIENDLY_DROPS,
                TargetClassifier.classify("minecraft:snow_golem", false, false, true));
        assertEquals(TargetClassifier.Kind.FRIENDLY_DROPS,
                TargetClassifier.classify("minecraft:parrot", false, false, true));
    }

    @Test
    void friendlyNoDropIdsMatch121LootTables() {
        for (String id : List.of(
                "minecraft:allay",
                "minecraft:armadillo",
                "minecraft:axolotl",
                "minecraft:bat",
                "minecraft:camel",
                "minecraft:fox",
                "minecraft:frog",
                "minecraft:ocelot",
                "minecraft:sniffer",
                "minecraft:tadpole",
                "minecraft:villager",
                "minecraft:wandering_trader")) {
            assertEquals(TargetClassifier.Kind.FRIENDLY_NO_DROPS,
                    TargetClassifier.classify(id, false, false, true), id);
        }
    }

    @Test
    void spiderDependsOnLightLevel() {
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:spider", true, false, true));
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:spider", true, false, false));
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("minecraft:cave_spider", true, false, true));
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("minecraft:cave_spider", true, false, false));
    }

    @Test
    void fallsBackForUnknownMobs() {
        assertEquals(TargetClassifier.Kind.HOSTILE,
                TargetClassifier.classify("example:hostile", true, false, true));
        assertEquals(TargetClassifier.Kind.NEUTRAL,
                TargetClassifier.classify("example:neutral", false, true, true));
        assertEquals(TargetClassifier.Kind.FRIENDLY_DROPS,
                TargetClassifier.classify("example:friendly", false, false, true));
    }
}
