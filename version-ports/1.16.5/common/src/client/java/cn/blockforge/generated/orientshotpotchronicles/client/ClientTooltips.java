// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.Locale;
import net.minecraft.client.resources.language.I18n;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.*;
import cn.blockforge.orient.framework.compat.ItemData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/**
 * 两加载器共用提示内容，顺序与原 Fabric 客户端一致。作者：mryt233
 * <p>mryt233 改（2026-11-05，清单 #105）：{@code appendDipped} 抽成公共方法，
 * 筷子夹着的菜和盘子里的菜也能显示「蘸了哪些料、各什么效果」。
 * <p>mryt233 改（2026-11-05，清单 #117/#124）：{@code appendCookedSoup} 显示「在哪种汤里涮的」，
 * 并把汤底效果逐条列成一栏缩进小字（等级罗马数字 + m:ss 时长）。
 * <p>mryt233 改（0.2.2-alpha，1.20.1 适配）：物品数据走 ItemData（NBT）；
 * 1.20.1 的 {@code MobEffectInstance#getEffect()} 直接返回 {@code MobEffect}，判负面直接
 * {@code getCategory()}；效果名用 {@code getDescriptionId()}，与 1.21.1 一致。
 */
public final class ClientTooltips {
    private ClientTooltips() {
    }

    public static void append(ItemStack stack, List<Component> lines) {
        SharedClientSetup.appendPotTooltip(stack, lines);
        appendDipped(stack, lines);
        appendCookedSoup(stack, lines);   // mryt233 改（2026-11-05）：菜是在哪种汤底里煮的（r136a）
        appendTableMaterials(stack, lines);
        appendFlavor(stack, lines);
        SharedClientSetup.appendPlateTooltip(stack, lines);
    }

    /** 0.3.1 Phase 4：展示桌子与备菜架当前使用的定制材质方块名（未知模组 ID 原样灰度显示）。 */
    public static void appendTableMaterials(ItemStack stack, List<Component> lines) {
        TableMaterialData data = HotPotContent.TABLE_MATERIALS == null
            ? null : ItemData.get(stack, HotPotContent.TABLE_MATERIALS);
        if (data == null || !data.hasAny()) {
            return;
        }
        final Object[] orient$subject1 = new Object[1];
boolean isRack = (orient$subject1[0] = stack.getItem()) instanceof net.minecraft.world.item.BlockItem
            && ((net.minecraft.world.item.BlockItem) orient$subject1[0]).getBlock() instanceof PrepRackBlock;
        if (!data.top().isEmpty()) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent(
                HotPotBlockEntity.key(isRack ? "tooltip.rack_material" : "tooltip.table_top"),
                materialName(data.top())).withStyle(ChatFormatting.GRAY));
        }
        if (!isRack && !data.base().isEmpty()) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent(
                HotPotBlockEntity.key("tooltip.table_base"),
                materialName(data.base())).withStyle(ChatFormatting.GRAY));
        }
    }

    private static Component materialName(String id) {
        net.minecraft.world.level.block.Block block = TableMaterials.resolveBlock(id);
        return block != null
            ? block.getName()
            : new net.minecraft.network.chat.TextComponent(id).withStyle(ChatFormatting.DARK_GRAY);
    }

    /**
     * 这道菜是在哪种汤底里煮出来的、红汤是几档辣；
     * 红汤碗再单独列一行辣度。别的汤底用金色、红汤用红色，一眼看得出「这道菜有味道」。
     * 汤底名字下面再逐条列出吃下 / 喝下实际得到的状态效果和时长（「  力量 II (0:09)」这种缩进小字），
     * 汤碗（{@link SoupBowlItem}）喝下去的效果同样列出来（清单 #124）。
     */
    public static void appendCookedSoup(ItemStack food, List<Component> lines) {
        String soupKey = ItemData.get(food, HotPotContent.COOKED_IN_SOUP);
        SoupDef soup = Soups.get(soupKey);   // mryt233 改（2026-11-11，4B-2）：问登记表
        // 红汤碗和红汤里夹出来的菜都带 SPICY_LEVEL 组件，先取出来备用
        Integer storedSpicy = ItemData.get(food, HotPotContent.SPICY_LEVEL);
        int spicy = Math.max(0, Math.min(3, storedSpicy == null ? 0 : storedSpicy));
        if (soup != null) {
            // 红汤后面接「· 特辣」（状态栏那边是「红汤锅底（特辣）」）
            Component soupName = new net.minecraft.network.chat.TranslatableComponent(soup.nameKey());
            // mryt233 改（2026-11-10，r147）：红汤判断改成 isSpicy() 属性
            if (soup.spicy()) {
                soupName = new net.minecraft.network.chat.TextComponent("").append(soupName).append(new net.minecraft.network.chat.TextComponent(" · "))
                    .append(HotPotBlockEntity.spicyLevelText(spicy));
            }
            lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.cooked_in_soup"), soupName)
                .withStyle(soup.spicy() ? ChatFormatting.RED : ChatFormatting.GOLD));
            appendSoupEffects(soup, spicy, food, lines);
            if (FilefishPairing.active(food)) { // mryt233 改：仅标记熟耗儿鱼显示趣味小字。
                lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.red_broth_filefish"))
                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
            }
        } else if (soupKey != null && !soupKey.isEmpty()) {
            lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.cooked_in_soup"),
                new net.minecraft.network.chat.TranslatableComponent("text.orients_hotpot_chronicles.soup.unknown").append(" (" + soupKey + ")"))
                .withStyle(ChatFormatting.GRAY));
        }
        final Object[] orient$subject2 = new Object[1];
if ((orient$subject2[0] = food.getItem()) instanceof SoupBowlItem) {
            SoupDef bowlDef = ((SoupBowlItem) orient$subject2[0]).soupDef(food);
            if (bowlDef != null) {
                if (bowlDef.spicy()) {
                    lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.spicy_level"),
                        HotPotBlockEntity.spicyLevelText(spicy))
                        .withStyle(ChatFormatting.RED));
                }
                // mryt233 改（2026-11-06，r139）：汤碗喝下去的效果和锅里涮出来的菜一样，也逐条列出来
                appendSoupEffects(bowlDef, spicy, food, lines);
            } else {
                String rawId = ((SoupBowlItem) orient$subject2[0]).rawSoupId(food);
                if (rawId != null && !rawId.isEmpty()) {
                    lines.add(new net.minecraft.network.chat.TranslatableComponent("text.orients_hotpot_chronicles.soup.unknown")
                        .append(" (" + rawId + ")").withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    /**
     * 把汤底（含红汤辣度）附带的 {@link MobEffectInstance} 逐条写进提示，
     * 一行一个缩进两格的效果：「  力量 II (0:09)」；增益蓝色、负面（例如红汤的饥饿）红色，
     * 和原版状态效果提示的颜色一致。蘸了蜂蜜或醋的菜吃下去不会真的加负面效果，这里也不列，
     * 免得提示和实际吃下去的效果对不上（结算在 LivingEntityEatMixin）。
     */
    private static void appendSoupEffects(SoupDef soup, int spicy, ItemStack food, List<Component> lines) {
        List<MobEffectInstance> effects = soup.dishBonusEffects(spicy);
        if (effects.isEmpty()) {
            return;
        }
        // 蘸过解辣的东西（蜂蜜 / 醋）：红汤的饥饿不再叠上去，提示里也别写
        List<String> dipped = ItemData.get(food, HotPotContent.DIPPED);   // mryt233 改（4E-1）
        boolean calmSpicy = dipped != null
                && (SauceIds.containsDef(dipped, Seasoning.HONEY) || SauceIds.containsDef(dipped, Seasoning.VINEGAR));
        for (MobEffectInstance effect : effects) {
            // mryt233 改（1.20.1 适配）：1.20.1 的 getEffect() 直接返回 MobEffect
            if (calmSpicy && effect.getEffect() == MobEffects.HUNGER) {
                continue;
            }
            boolean harmful = effect.getEffect().getCategory() == MobEffectCategory.HARMFUL;
            lines.add(new net.minecraft.network.chat.TextComponent("  ").append(effectLine(effect))
                .withStyle(harmful ? ChatFormatting.RED : ChatFormatting.BLUE));
        }
    }

    /** 一条效果：「力量 II (0:09)」——等级 0 不写罗马数字，时长按 m:ss 写。 */
    private static Component effectLine(MobEffectInstance effect) {
        Component text = new net.minecraft.network.chat.TranslatableComponent(effect.getDescriptionId());
        int amplifier = effect.getAmplifier();
        if (amplifier > 0) {
            text = text.copy().append(new net.minecraft.network.chat.TextComponent(" " + roman(amplifier + 1)));
        }
        return text.copy().append(new net.minecraft.network.chat.TextComponent(" (" + clock(effect.getDuration()) + ")"));
    }

    /** 1 → I、2 → II …… 10 → X；超过 10 档（配置理论上能调到 9 级 = X）直接写数字，不出怪字符。 */
    private static String roman(int level) {
        String[] table = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return level >= 1 && level < table.length ? table[level] : Integer.toString(level);
    }

    /**
     * tick 换算成 m:ss：20 tick = 1 秒，不到 1 秒的向上取整成 0:01（不显示 0:00 让人以为没效果）；
     * 原版的无限时长（-1）写成 ∞。
     */
    private static String clock(int ticks) {
        if (ticks < 0) {
            return "∞";
        }
        int seconds = (ticks + 19) / 20;
        return (seconds / 60) + ":" + String.format(Locale.ROOT, "%02d", seconds % 60);
    }

    /**
     * 这样菜蘸过什么、各有什么效果（清单 #105：筷子和盘子里的菜也复用）。
     * 一行「蘸了：味精、辣油」+ 每种调料一行灰字效果；没蘸过的什么都不加。
     */
    public static void appendDipped(ItemStack food, List<Component> lines) {
        List<String> dipped = ItemData.get(food, HotPotContent.DIPPED);
        if (dipped == null || dipped.isEmpty()) {
            return;
        }
        lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.dipped"),
            DippingSauceItem.names(dipped)).withStyle(ChatFormatting.GOLD));
        Seasoning.appendEffects(dipped, lines);
    }

    /** 物品趣味小字。 */
    private static void appendFlavor(ItemStack stack, List<Component> lines) {
        net.minecraft.resources.ResourceLocation id = Registry.ITEM.getKey(stack.getItem());
        if (HotPot.MOD_ID.equals(id.getNamespace())) {
            String key = "tooltip." + HotPot.MOD_ID + ".flavor." + id.getPath();
            if (I18n.exists(key)) {
                lines.add(new net.minecraft.network.chat.TranslatableComponent(key).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            }
        }
    }
}
