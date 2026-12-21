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
        if (!(player instanceof ServerPlayer) || ((ServerPlayer) player).connection == null
            || ((ServerPlayer) player).server.getPlayerList().getPlayer(((ServerPlayer) player).getUUID()) != ((ServerPlayer) player) || ((ServerPlayer) player).isCreative() || ((ServerPlayer) player).isSpectator()) return;
        float damage = (float) Config.real("scald.damage", 1.0);
        apply(((ServerPlayer) player).getUUID(), ((ServerPlayer) player).server.overworld().getGameTime(), Config.integer("scald.cooldown_ticks", 20),
            damage, !Config.isSimpleMode() && Config.penaltiesEnabled(), ClothApronItem.wornBy(((ServerPlayer) player)), () -> {
                float before = ((ServerPlayer) player).getHealth();
                return ((ServerPlayer) player).hurt(net.minecraft.world.damagesource.DamageSource.HOT_FLOOR, damage) && ((ServerPlayer) player).getHealth() < before;
            }, () -> HotPotCriterion.fire(((ServerPlayer) player), "hot_hands"));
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
