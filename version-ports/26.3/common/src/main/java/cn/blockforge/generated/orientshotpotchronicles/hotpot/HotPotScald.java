// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

final class HotPotScald {
    private static final Map<UUID, Long> lastBurn = new HashMap<>();
    private HotPotScald() {}

    static void afterDelivery(Player player) {
        if (!(player instanceof ServerPlayer sp) || sp.connection == null
            || sp.level().getServer().getPlayerList().getPlayer(sp.getUUID()) != sp || sp.isCreative() || sp.isSpectator()) return;
        float damage = (float) Config.real("scald.damage", 1.0);
        apply(sp.getUUID(), sp.level().getServer().overworld().getGameTime(), Config.integer("scald.cooldown_ticks", 20),
            damage, !Config.isSimpleMode() && Config.penaltiesEnabled(), ClothApronItem.wornBy(sp), () -> {
                float before = sp.getHealth();
                return sp.hurtServer(sp.level(), sp.damageSources().hotFloor(), damage) && sp.getHealth() < before;
            }, () -> HotPotCriterion.fire(sp, "hot_hands"));
    }

    static void apply(UUID player, long tick, int cooldown, float damage, boolean enabled, boolean apron,
                      BooleanSupplier loseHealth, Runnable advancement) {
        Long last = lastBurn.get(player);
        if (!enabled || apron || damage <= 0 || (last != null && tick - last < cooldown)) return;
        if (loseHealth.getAsBoolean()) {
            lastBurn.put(player, tick);
            advancement.run();
        }
    }

    static void leave(UUID player) { lastBurn.remove(player); }
    static void clear() { lastBurn.clear(); }
}
