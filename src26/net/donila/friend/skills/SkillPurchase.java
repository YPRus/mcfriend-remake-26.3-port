package net.donila.friend.skills;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Server-side purchase rules. The active profile is selected from the connection. */
final class SkillPurchase {
    private static final Map<String, List<String>> BRANCHES = Map.of(
            "garden", List.of("wooden_hoe", "stone_hoe", "iron_hoe", "diamond_hoe", "netherite_hoe"),
            "herd", List.of("wheat_seeds", "wheat", "carrot", "golden_carrot", "enchanted_golden_apple"),
            "friend", List.of("heart_1", "heart_2", "heart_3", "heart_4", "heart_5"),
            "build", List.of("oak_log", "bricks", "iron_pickaxe", "chest", "diamond_block"));

    private record Node(int stage, String previous) {}

    private static final Map<String, Node> FIGHT = fightNodes();
    private static final Map<String, Node> MINE = mineNodes();

    private SkillPurchase() {}

    static boolean take(String branch, String id) {
        return switch (branch) {
            case "borya" -> BoryaProgress.известен(id) && BoryaProgress.взять(id);
            case "fight" -> OpenSkills.бой() && available(branch, id, FIGHT, FightProgress.НУЖНО)
                    && FightProgress.взять(id);
            case "mine" -> !MineProgress.КИРКА.equals(id) && available(branch, id, MINE, MineProgress.НУЖНО)
                    && MineProgress.взять(id);
            default -> takeLinear(branch, id);
        };
    }

    private static boolean takeLinear(String branch, String id) {
        List<String> nodes = BRANCHES.getOrDefault(branch, List.of());
        int index = nodes.indexOf(id);
        if (index < 0) {
            return false;
        }
        boolean unlockedLater = nodes.subList(index + 1, nodes.size()).stream().anyMatch(next -> OpenSkills.открыт(branch, next));
        String prerequisite = index == 0 || unlockedLater ? null : nodes.get(index - 1);
        return BranchPoints.взять(branch, id, prerequisite);
    }

    private static boolean available(String branch, String id, Map<String, Node> nodes, int[] walls) {
        Node node = nodes.get(id);
        if (node == null || (node.previous() != null && !OpenSkills.открыт(branch, node.previous()))) {
            return false;
        }
        for (int wall = 1; wall < node.stage(); wall++) {
            int stage = wall;
            long count = nodes.entrySet().stream().filter(entry -> entry.getValue().stage() <= stage
                    && OpenSkills.открыт(branch, entry.getKey())).count();
            if (count < walls[wall - 1]) {
                return false;
            }
        }
        return true;
    }

    private static Map<String, Node> fightNodes() {
        Map<String, Node> nodes = new HashMap<>(Map.ofEntries(
                Map.entry("лук", new Node(2, null)), Map.entry("скелеты", new Node(3, null)),
                Map.entry("крипер", new Node(4, null)), Map.entry("арбалет", new Node(5, "лук")),
                Map.entry("меткость", new Node(5, "лук")), Map.entry("размах", new Node(2, "м1")),
                Map.entry("щит", new Node(3, null)), Map.entry("прыжок", new Node(4, null)),
                Map.entry("булава", new Node(5, "м5"))));
        addToolTiers(nodes, "м", 5);
        addToolTiers(nodes, "б", 4);
        return Map.copyOf(nodes);
    }

    private static Map<String, Node> mineNodes() {
        Map<String, Node> nodes = new HashMap<>(Map.of(
                "сам", new Node(3, "к3"), "находки", new Node(4, "сам"),
                "удача1", new Node(3, null), "удача2", new Node(4, "удача1"),
                "удача3", new Node(5, "удача2"), "удача4", new Node(5, "удача3")));
        addToolTiers(nodes, "к", 5);
        return Map.copyOf(nodes);
    }

    private static void addToolTiers(Map<String, Node> nodes, String prefix, int last) {
        for (int tier = 1; tier <= last; tier++) {
            nodes.put(prefix + tier, new Node(tier, tier == 1 ? null : prefix + (tier - 1)));
        }
    }
}
