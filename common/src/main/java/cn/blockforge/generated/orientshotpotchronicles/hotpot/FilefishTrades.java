// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.loader.RuntimeEvents;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;

/** 同一份原版交易规格供两加载器的渔夫交易事件使用。 */
public final class FilefishTrades {
    public static final int EXPERT_LEVEL = 4;
    public static final int MASTER_LEVEL = 5;
    public static final VillagerTrades.ItemListing EXPERT = listing(3, 1, 8, 15);
    public static final VillagerTrades.ItemListing MASTER = listing(5, 2, 12, 30);

    private FilefishTrades() { }

    // mryt233 改：稳定声明键不改职业、等级、原报价或存档里的交易。
    public static void register(RuntimeEvents events) {
        events.addVillagerTrade(HotPot.id("filefish_fisherman_expert"), VillagerProfession.FISHERMAN, EXPERT_LEVEL, EXPERT);
        events.addVillagerTrade(HotPot.id("filefish_fisherman_master"), VillagerProfession.FISHERMAN, MASTER_LEVEL, MASTER);
    }

    private static VillagerTrades.ItemListing listing(int payment, int fish, int limit, int xp) {
        return (villager, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, payment),
            new ItemStack(HotPotContent.FILEFISH, fish), limit, xp, 0.05F);
    }
}
