package xyz.xaprosmp.adaptivesleepy;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.permission.v1.PermissionContextOwner;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.Permission.HasCommandLevel;
import net.minecraft.server.permissions.PermissionLevel;

/** Vanilla permission levels 0..4 (0 = everyone, 2 = gamemasters, 4 = owners) for the config's permission options. */
public final class Perms {
    private static final Permission[] HAS_LEVEL = buildLevels();

    private static Permission[] buildLevels() {
        Permission[] levels = new Permission[5];
        for (int i = 0; i < levels.length; i++) {
            levels[i] = new HasCommandLevel(PermissionLevel.byId(i));
        }
        return levels;
    }

    private Perms() {
    }

    public static boolean has(CommandSourceStack source, int level) {
        return level <= 0 || source.permissions().hasPermission(HAS_LEVEL[Math.min(level, 4)]);
    }

    /**
     * Command node requirement: passes when the source has at least one of the given levels.
     * Since 26.4 a plain lambda is rejected by {@code requires}; this wraps the check in Fabric's
     * permission predicate. The levels are read on every check, so config changes apply at once.
     */
    public static <T extends PermissionContextOwner> Predicate<T> requireAny(IntSupplier... levels) {
        return PermissionPredicates.custom(context -> {
            for (IntSupplier level : levels) {
                int value = level.getAsInt();
                if (value <= 0 || context.permissionLevel().isEqualOrHigherThan(PermissionLevel.byId(Math.min(value, 4)))) {
                    return true;
                }
            }

            return false;
        }, false);
    }

    /** Command node requirement that ignores the source, for config switches such as the veto toggle. */
    public static <T extends PermissionContextOwner> Predicate<T> requireThat(BooleanSupplier condition) {
        return PermissionPredicates.custom(context -> condition.getAsBoolean(), false);
    }
}
