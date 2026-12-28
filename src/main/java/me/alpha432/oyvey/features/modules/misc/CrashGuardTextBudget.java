package me.alpha432.oyvey.features.modules.misc;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.IdentityHashMap;
import java.util.Map;

/** Iterative bounded traversal; avoids recursive text-component stack exhaustion. */
final class CrashGuardTextBudget {
    private record Node(Object value, int depth) {}
    private CrashGuardTextBudget() {}

    static boolean isSafe(Object root, int maxNodes, int maxDepth, int maxCharacters) {
        if (root == null) return true;
        ArrayDeque<Node> queue = new ArrayDeque<>();
        Map<Object, Boolean> seen = new IdentityHashMap<>();
        queue.add(new Node(root, 1));
        int nodes = 0, chars = 0;
        while (!queue.isEmpty()) {
            Node node = queue.removeFirst();
            Object value = node.value();
            if (value == null || seen.put(value, Boolean.TRUE) != null) continue;
            if (++nodes > maxNodes || node.depth() > maxDepth) return false;
            if (value instanceof CharSequence text) {
                chars += text.length();
                if (chars > maxCharacters) return false;
                continue;
            }
            Class<?> type = value.getClass();
            if (!type.getName().startsWith("net.minecraft.network.chat.")) continue;
            int siblings = 0;
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.getType().isPrimitive()) continue;
                try {
                    if (!field.trySetAccessible()) continue;
                    Object child = field.get(value);
                    if (child instanceof CharSequence || (child != null
                            && child.getClass().getName().startsWith("net.minecraft.network.chat."))) {
                        if (++siblings > 256) return false;
                        queue.addLast(new Node(child, node.depth() + 1));
                    } else if (child instanceof Iterable<?> iterable) {
                        for (Object item : iterable) {
                            if (++siblings > 256) return false;
                            if (item != null) queue.addLast(new Node(item, node.depth() + 1));
                        }
                    }
                } catch (IllegalAccessException | RuntimeException ignored) {
                    // Inaccessible implementation details are skipped, not treated as hostile.
                }
            }
        }
        return true;
    }
}
