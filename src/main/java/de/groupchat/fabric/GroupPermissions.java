package de.groupchat.fabric;

import me.lucko.fabric.api.permissions.v0.Options;
import me.lucko.fabric.api.permissions.v0.Permissions;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionLevel;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;

public final class GroupPermissions {
    public static final String OWNERSHIP_META = "groupchat.max-owned-groups";
    private GroupPermissions() {}

    public static String node(String action) {
        return "groupchat." + (action.startsWith("admin.") ? action : "command." + action);
    }
    public static boolean allowed(CommandSourceStack source, String action) {
        boolean fallback = !action.startsWith("admin.")
                || source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_OWNER);
        return Permissions.check(source, node(action), fallback);
    }
    public static boolean anyAdmin(CommandSourceStack source) {
        return allowed(source, "admin.list") || allowed(source, "admin.info")
                || allowed(source, "admin.delete") || allowed(source, "admin.transfer");
    }
    /**
     * Since Minecraft 26.4 command trees are evaluated against parse and suggestion contexts instead of
     * CommandSourceStack, so node requirements must be Fabric permission predicates.
     */
    public static Predicate<CommandSourceStack> requirement(Predicate<PermissionContext> check) {
        return PermissionPredicates.custom(check, true);
    }
    public static boolean isPlayer(PermissionContext context) {
        CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
        if (source != null) return source.isPlayer();
        return context.get(PermissionContext.ENTITY) instanceof ServerPlayer;
    }
    public static boolean allowed(PermissionContext context, String action) {
        CommandSourceStack source = source(context);
        if (source != null) return allowed(source, action);
        return !action.startsWith("admin.") || context.permissionLevel().isEqualOrHigherThan(PermissionLevel.OWNERS);
    }
    public static boolean anyAdmin(PermissionContext context) {
        CommandSourceStack source = source(context);
        if (source != null) return anyAdmin(source);
        return context.permissionLevel().isEqualOrHigherThan(PermissionLevel.OWNERS);
    }
    /** Resolves the permission context of a 26.4 parse or suggestion context, if Fabric attached one. */
    public static PermissionContext context(Object owner) {
        return owner instanceof PermissionContextOwner permissionOwner ? permissionOwner.getPermissionContext() : null;
    }
    // Reuse the CommandSourceStack checks so LuckPerms evaluates the same subject and contexts as before 26.4.
    private static CommandSourceStack source(PermissionContext context) {
        CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
        if (source != null) return source;
        return context.get(PermissionContext.ENTITY) instanceof ServerPlayer player ? player.createCommandSourceStack() : null;
    }
    public static CompletableFuture<Integer> ownershipLimit(MinecraftServer server, UUID player, int fallback) {
        var online = server.getPlayerList().getPlayer(player);
        if (online != null) return CompletableFuture.completedFuture(parseLimit(Options.get(online, OWNERSHIP_META).orElse(null), fallback));
        return Options.get(player, OWNERSHIP_META).thenApply(value -> parseLimit(value.orElse(null), fallback));
    }
    private static int parseLimit(String value, int fallback) {
        if (value == null) return fallback;
        try {
            int limit = Integer.parseInt(value.strip());
            if (limit >= 0 && limit <= 100_000) return limit;
        } catch (NumberFormatException ignored) { }
        GroupChatMod.LOGGER.warn("Invalid {} value '{}'; using the configured limit {}.", OWNERSHIP_META, value, fallback);
        return fallback;
    }
}
