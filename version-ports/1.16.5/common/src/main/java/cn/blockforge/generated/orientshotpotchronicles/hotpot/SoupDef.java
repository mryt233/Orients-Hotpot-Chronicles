package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 一种汤底的全部「定义」：它是谁、倒进去的是什么、喝下去有什么效果、界面和气泡长什么色；
 * 以及由这些定义算出来的玩法（mryt233 改：1.20.1 适配直接使用 MobEffect）。
 * 作者：mryt233 */
public final class SoupDef {
        private final net.minecraft.resources.ResourceLocation id;
        private final java.lang.String langKey;
        private final java.lang.String bowlId;
        private final float defaultSpeedMul;
        private final java.util.function.Supplier<net.minecraft.world.item.Item> sourceItem;
        private final net.minecraft.world.item.Item remainderItem;
        private final java.util.function.Supplier<net.minecraft.world.item.Item> additive;
        private final int defaultBowlHunger;
        private final float defaultBowlSaturation;
        private final net.minecraft.world.effect.MobEffect mainEffect;
        private final int defaultDuration;
        private final net.minecraft.world.effect.MobEffect secondEffect;
        private final int defaultSecondDuration;
        private final net.minecraft.world.effect.MobEffect fireEffect;
        private final int defaultFireDuration;
        private final net.minecraft.world.effect.MobEffect hungerEffect;
        private final int defaultHungerDuration;
        private final boolean clearsNausea;
        private final boolean spicy;
        private final int screenBase;
        private final int screenHi;
        private final int screenLo;
        private final int[] screenBits;
        private final int bubbleBody;
        private final int bubbleHi;
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public java.lang.String langKey() { return langKey; }
        public java.lang.String bowlId() { return bowlId; }
        public float defaultSpeedMul() { return defaultSpeedMul; }
        public java.util.function.Supplier<net.minecraft.world.item.Item> sourceItem() { return sourceItem; }
        public net.minecraft.world.item.Item remainderItem() { return remainderItem; }
        public java.util.function.Supplier<net.minecraft.world.item.Item> additive() { return additive; }
        public int defaultBowlHunger() { return defaultBowlHunger; }
        public float defaultBowlSaturation() { return defaultBowlSaturation; }
        public net.minecraft.world.effect.MobEffect mainEffect() { return mainEffect; }
        public int defaultDuration() { return defaultDuration; }
        public net.minecraft.world.effect.MobEffect secondEffect() { return secondEffect; }
        public int defaultSecondDuration() { return defaultSecondDuration; }
        public net.minecraft.world.effect.MobEffect fireEffect() { return fireEffect; }
        public int defaultFireDuration() { return defaultFireDuration; }
        public net.minecraft.world.effect.MobEffect hungerEffect() { return hungerEffect; }
        public int defaultHungerDuration() { return defaultHungerDuration; }
        public boolean clearsNausea() { return clearsNausea; }
        public boolean spicy() { return spicy; }
        public int screenBase() { return screenBase; }
        public int screenHi() { return screenHi; }
        public int screenLo() { return screenLo; }
        public int bubbleBody() { return bubbleBody; }
        public int bubbleHi() { return bubbleHi; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SoupDef value = (SoupDef) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(langKey, value.langKey) && java.util.Objects.equals(bowlId, value.bowlId) && java.util.Objects.equals(defaultSpeedMul, value.defaultSpeedMul) && java.util.Objects.equals(sourceItem, value.sourceItem) && java.util.Objects.equals(remainderItem, value.remainderItem) && java.util.Objects.equals(additive, value.additive) && java.util.Objects.equals(defaultBowlHunger, value.defaultBowlHunger) && java.util.Objects.equals(defaultBowlSaturation, value.defaultBowlSaturation) && java.util.Objects.equals(mainEffect, value.mainEffect) && java.util.Objects.equals(defaultDuration, value.defaultDuration) && java.util.Objects.equals(secondEffect, value.secondEffect) && java.util.Objects.equals(defaultSecondDuration, value.defaultSecondDuration) && java.util.Objects.equals(fireEffect, value.fireEffect) && java.util.Objects.equals(defaultFireDuration, value.defaultFireDuration) && java.util.Objects.equals(hungerEffect, value.hungerEffect) && java.util.Objects.equals(defaultHungerDuration, value.defaultHungerDuration) && java.util.Objects.equals(clearsNausea, value.clearsNausea) && java.util.Objects.equals(spicy, value.spicy) && java.util.Objects.equals(screenBase, value.screenBase) && java.util.Objects.equals(screenHi, value.screenHi) && java.util.Objects.equals(screenLo, value.screenLo) && java.util.Objects.equals(screenBits, value.screenBits) && java.util.Objects.equals(bubbleBody, value.bubbleBody) && java.util.Objects.equals(bubbleHi, value.bubbleHi);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(langKey);
            hash = 31 * hash + java.util.Objects.hashCode(bowlId);
            hash = 31 * hash + java.util.Objects.hashCode(defaultSpeedMul);
            hash = 31 * hash + java.util.Objects.hashCode(sourceItem);
            hash = 31 * hash + java.util.Objects.hashCode(remainderItem);
            hash = 31 * hash + java.util.Objects.hashCode(additive);
            hash = 31 * hash + java.util.Objects.hashCode(defaultBowlHunger);
            hash = 31 * hash + java.util.Objects.hashCode(defaultBowlSaturation);
            hash = 31 * hash + java.util.Objects.hashCode(mainEffect);
            hash = 31 * hash + java.util.Objects.hashCode(defaultDuration);
            hash = 31 * hash + java.util.Objects.hashCode(secondEffect);
            hash = 31 * hash + java.util.Objects.hashCode(defaultSecondDuration);
            hash = 31 * hash + java.util.Objects.hashCode(fireEffect);
            hash = 31 * hash + java.util.Objects.hashCode(defaultFireDuration);
            hash = 31 * hash + java.util.Objects.hashCode(hungerEffect);
            hash = 31 * hash + java.util.Objects.hashCode(defaultHungerDuration);
            hash = 31 * hash + java.util.Objects.hashCode(clearsNausea);
            hash = 31 * hash + java.util.Objects.hashCode(spicy);
            hash = 31 * hash + java.util.Objects.hashCode(screenBase);
            hash = 31 * hash + java.util.Objects.hashCode(screenHi);
            hash = 31 * hash + java.util.Objects.hashCode(screenLo);
            hash = 31 * hash + java.util.Objects.hashCode(screenBits);
            hash = 31 * hash + java.util.Objects.hashCode(bubbleBody);
            hash = 31 * hash + java.util.Objects.hashCode(bubbleHi);
            return hash;
        }
        @Override public String toString() { return "SoupDef[" + "id=" + id + ", langKey=" + langKey + ", bowlId=" + bowlId + ", defaultSpeedMul=" + defaultSpeedMul + ", sourceItem=" + sourceItem + ", remainderItem=" + remainderItem + ", additive=" + additive + ", defaultBowlHunger=" + defaultBowlHunger + ", defaultBowlSaturation=" + defaultBowlSaturation + ", mainEffect=" + mainEffect + ", defaultDuration=" + defaultDuration + ", secondEffect=" + secondEffect + ", defaultSecondDuration=" + defaultSecondDuration + ", fireEffect=" + fireEffect + ", defaultFireDuration=" + defaultFireDuration + ", hungerEffect=" + hungerEffect + ", defaultHungerDuration=" + defaultHungerDuration + ", clearsNausea=" + clearsNausea + ", spicy=" + spicy + ", screenBase=" + screenBase + ", screenHi=" + screenHi + ", screenLo=" + screenLo + ", screenBits=" + screenBits + ", bubbleBody=" + bubbleBody + ", bubbleHi=" + bubbleHi + "]"; }


    public SoupDef (net.minecraft.resources.ResourceLocation id, java.lang.String langKey, java.lang.String bowlId, float defaultSpeedMul, java.util.function.Supplier<net.minecraft.world.item.Item> sourceItem, net.minecraft.world.item.Item remainderItem, java.util.function.Supplier<net.minecraft.world.item.Item> additive, int defaultBowlHunger, float defaultBowlSaturation, net.minecraft.world.effect.MobEffect mainEffect, int defaultDuration, net.minecraft.world.effect.MobEffect secondEffect, int defaultSecondDuration, net.minecraft.world.effect.MobEffect fireEffect, int defaultFireDuration, net.minecraft.world.effect.MobEffect hungerEffect, int defaultHungerDuration, boolean clearsNausea, boolean spicy, int screenBase, int screenHi, int screenLo, int[] screenBits, int bubbleBody, int bubbleHi) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(langKey, "langKey");
        Objects.requireNonNull(bowlId, "bowlId");
        Objects.requireNonNull(sourceItem, "sourceItem");
        Objects.requireNonNull(remainderItem, "remainderItem");
        Objects.requireNonNull(screenBits, "screenBits");
        screenBits = screenBits.clone();
    
            this.id = id;
            this.langKey = langKey;
            this.bowlId = bowlId;
            this.defaultSpeedMul = defaultSpeedMul;
            this.sourceItem = sourceItem;
            this.remainderItem = remainderItem;
            this.additive = additive;
            this.defaultBowlHunger = defaultBowlHunger;
            this.defaultBowlSaturation = defaultBowlSaturation;
            this.mainEffect = mainEffect;
            this.defaultDuration = defaultDuration;
            this.secondEffect = secondEffect;
            this.defaultSecondDuration = defaultSecondDuration;
            this.fireEffect = fireEffect;
            this.defaultFireDuration = defaultFireDuration;
            this.hungerEffect = hungerEffect;
            this.defaultHungerDuration = defaultHungerDuration;
            this.clearsNausea = clearsNausea;
            this.spicy = spicy;
            this.screenBase = screenBase;
            this.screenHi = screenHi;
            this.screenLo = screenLo;
            this.screenBits = screenBits;
            this.bubbleBody = bubbleBody;
            this.bubbleHi = bubbleHi;
        }

    /** 食材小点颜色（返回拷贝）。 */
    public int[] screenBits() {
        return screenBits.clone();
    }

    public String key() {
        return HotPot.MOD_ID.equals(id.getNamespace()) ? id.getPath() : id.toString();
    }

    public String nameKey() {
        return (langKey.startsWith("text.") || (langKey.contains(".") && !langKey.startsWith("soup.")))
            ? langKey : "text." + HotPot.MOD_ID + "." + langKey;
    }

    public SoupVisual visual() {
        for (SoupVisual candidate : SoupVisual.values()) {
            if (candidate != SoupVisual.NONE && candidate != SoupVisual.OTHER
                && candidate.getSerializedName().equals(key())) {
                return candidate;
            }
        }
        return SoupVisual.OTHER;
    }

    public Item source() {
        return sourceItem.get();
    }

    public Item remainder() {
        return remainderItem;
    }

    public boolean matchesSource(ItemStack stack) {
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, sourceItem.get()) || (additive != null && cn.blockforge.orient.framework.compat.LegacyGame.is(stack, additive.get()));
    }

    public boolean isAdditive(ItemStack stack) {
        return additive != null && !cn.blockforge.orient.framework.compat.LegacyGame.is(stack, sourceItem.get());
    }

    public float speedMul() {
        return Soups.isBuiltin(id) ? Config.overriddenSoupSpeed(key(), defaultSpeedMul) : defaultSpeedMul;
    }

    public int bowlHunger() {
        return Soups.isBuiltin(id) ? Config.overriddenSoupBowlInt(key(), "hunger", defaultBowlHunger) : defaultBowlHunger;
    }

    public float bowlSaturation() {
        return Soups.isBuiltin(id)
            ? Config.overriddenSoupBowlFloat(key(), "saturation", defaultBowlSaturation) : defaultBowlSaturation;
    }

    public List<MobEffectInstance> dishBonusEffects() {
        return dishBonusEffects(0);
    }

    public List<MobEffectInstance> dishBonusEffects(int spicyLevel) {
        if (spicy) {
            return spicyBonusEffects(spicyLevel);
        }
        List<MobEffectInstance> list = new ArrayList<>();
        boolean builtin = Soups.isBuiltin(id);
        String name = key();
        int amplifier = builtin ? Config.overriddenSoupBowlInt(name, "amplifier", 0) : 0;
        addEffect(list, mainEffect,
            builtin ? Config.overriddenSoupBowlInt(name, "duration", defaultDuration) : defaultDuration, amplifier);
        addEffect(list, secondEffect,
            builtin ? Config.overriddenSoupBowlInt(name, "second_duration", defaultSecondDuration) : defaultSecondDuration,
            builtin ? Config.overriddenSoupBowlInt(name, "second_amplifier", 0) : 0);
        return list;
    }

    List<MobEffectInstance> spicyBonusEffects(int spicyLevel) {
        List<MobEffectInstance> list = new ArrayList<>();
        boolean builtin = Soups.isBuiltin(id);
        String name = key();
        int ticks = builtin ? Config.overriddenSoupBowlInt(name, "duration", defaultDuration) : defaultDuration;
        int amplifier = builtin ? Config.overriddenSoupBowlInt(name, "amplifier", 0) : 0;
        int secondTicks = builtin
            ? Config.overriddenSoupBowlInt(name, "second_duration", defaultSecondDuration) : defaultSecondDuration;
        int secondAmp = builtin ? Config.overriddenSoupBowlInt(name, "second_amplifier", 0) : 0;
        int level = Math.max(0, Math.min(HotPotBlockEntity.SPICY_MAX, spicyLevel));
        if (ticks > 0) {
            ticks += level * Config.spicyLevelDurationStep();
            amplifier += level >= Config.spicyLevelAmplifierFrom() ? 1 : 0;
        }
        addEffect(list, mainEffect, ticks, amplifier);
        int speedAdd = level == 1 ? Config.spicySecondBonusL1()
            : (level == 2 ? Config.spicySecondBonusL2()
            : (level >= HotPotBlockEntity.SPICY_MAX ? Config.spicySecondBonusL3() : 0));
        addEffect(list, secondEffect, secondTicks > 0 ? secondTicks + speedAdd : 0, secondAmp);
        if (level >= Config.spicyFireFromLevel()) {
            int fireTicks = builtin
                ? Config.overriddenSoupBowlInt(name, "fire_duration", defaultFireDuration) : defaultFireDuration;
            addEffect(list, fireEffect,
                level >= HotPotBlockEntity.SPICY_MAX ? fireTicks * Config.spicyFireTopMultiplier() : fireTicks,
                builtin ? Config.overriddenSoupBowlInt(name, "fire_amplifier", 0) : 0);
            if (Config.penaltiesEnabled()) {
                int hungerTicks = builtin
                    ? Config.overriddenSoupBowlInt(name, "hunger_duration", defaultHungerDuration) : defaultHungerDuration;
                // 配成 0 表示「红汤不加饥饿」：这时不再按辣度往上加，玩家的配置说了算
                if (hungerTicks > 0 && level >= HotPotBlockEntity.SPICY_MAX) {
                    hungerTicks += Config.spicyHungerTopBonus();
                }
                addEffect(list, hungerEffect, hungerTicks,
                    builtin ? Config.overriddenSoupBowlInt(name, "hunger_amplifier", 0) : 0);
            }
        }
        return list;
    }

    private static void addEffect(List<MobEffectInstance> list, MobEffect effect, int ticks, int amplifier) {
        if (effect == null || ticks <= 0) {
            return;
        }
        list.add(new MobEffectInstance(effect, ticks, amplifier, false, true));
    }

    public static Builder builder(ResourceLocation id) {
        return new Builder(id);
    }

    public Builder toBuilder() {
        return new Builder(this);
    }

    public static final class Builder {
        private final ResourceLocation id;
        private String langKey;
        private String bowlId;
        private float defaultSpeedMul = 1.0F;
        private Supplier<Item> sourceItem;
        private Item remainderItem = Items.AIR;
        private Supplier<Item> additive;
        private int defaultBowlHunger = SoupBase.DEFAULT_BOWL_HUNGER;
        private float defaultBowlSaturation = 0.6F;
        private MobEffect mainEffect;
        private int defaultDuration;
        private MobEffect secondEffect;
        private int defaultSecondDuration;
        private MobEffect fireEffect;
        private int defaultFireDuration;
        private MobEffect hungerEffect;
        private int defaultHungerDuration;
        private boolean clearsNausea;
        private boolean spicy;
        private int screenBase = 0xFFD9C7A3;
        private int screenHi = 0xFFF1E5C9;
        private int screenLo = 0xFFB8A37D;
        private int[] screenBits = {0xFF8C7A5B, 0xFFE6D6B8};
        private int bubbleBody = 0xFFF3EAD6;
        private int bubbleHi = 0xFFFFFFFF;

        private Builder(ResourceLocation id) {
            this.id = Objects.requireNonNull(id, "id");
            this.langKey = "text." + id.getNamespace() + ".soup." + id.getPath();
            this.bowlId = id.getPath() + "_bowl";
        }

        private Builder(SoupDef base) {
            this.id = base.id;
            this.langKey = base.langKey;
            this.bowlId = base.bowlId;
            this.defaultSpeedMul = base.defaultSpeedMul;
            this.sourceItem = base.sourceItem;
            this.remainderItem = base.remainderItem;
            this.additive = base.additive;
            this.defaultBowlHunger = base.defaultBowlHunger;
            this.defaultBowlSaturation = base.defaultBowlSaturation;
            this.mainEffect = base.mainEffect;
            this.defaultDuration = base.defaultDuration;
            this.secondEffect = base.secondEffect;
            this.defaultSecondDuration = base.defaultSecondDuration;
            this.fireEffect = base.fireEffect;
            this.defaultFireDuration = base.defaultFireDuration;
            this.hungerEffect = base.hungerEffect;
            this.defaultHungerDuration = base.defaultHungerDuration;
            this.clearsNausea = base.clearsNausea;
            this.spicy = base.spicy;
            this.screenBase = base.screenBase;
            this.screenHi = base.screenHi;
            this.screenLo = base.screenLo;
            this.screenBits = base.screenBits.clone();
            this.bubbleBody = base.bubbleBody;
            this.bubbleHi = base.bubbleHi;
        }

        public Builder langKey(String langKey) { this.langKey = Objects.requireNonNull(langKey, "langKey"); return this; }
        public Builder bowlId(String bowlId) { this.bowlId = Objects.requireNonNull(bowlId, "bowlId"); return this; }
        public Builder speed(float speedMul) { this.defaultSpeedMul = speedMul; return this; }
        public Builder source(Supplier<Item> sourceItem) { return source(sourceItem, Items.AIR); }
        public Builder source(Supplier<Item> sourceItem, Item remainderItem) {
            this.sourceItem = Objects.requireNonNull(sourceItem, "sourceItem");
            this.remainderItem = Objects.requireNonNull(remainderItem, "remainderItem");
            return this;
        }
        public Builder additive(Supplier<Item> additive) { this.additive = Objects.requireNonNull(additive, "additive"); return this; }
        public Builder bowlFood(int hunger, float saturation) {
            this.defaultBowlHunger = hunger;
            this.defaultBowlSaturation = saturation;
            return this;
        }
        public Builder mainEffect(MobEffect effect, int durationTicks) {
            this.mainEffect = effect; this.defaultDuration = durationTicks; return this;
        }
        public Builder secondEffect(MobEffect effect, int durationTicks) {
            this.secondEffect = effect; this.defaultSecondDuration = durationTicks; return this;
        }
        public Builder fireEffect(MobEffect effect, int durationTicks) {
            this.fireEffect = effect; this.defaultFireDuration = durationTicks; return this;
        }
        public Builder hungerEffect(MobEffect effect, int durationTicks) {
            this.hungerEffect = effect; this.defaultHungerDuration = durationTicks; return this;
        }
        public Builder clearsNausea(boolean clearsNausea) { this.clearsNausea = clearsNausea; return this; }
        public Builder spicy(boolean spicy) { this.spicy = spicy; return this; }
        public Builder screenColors(int base, int hi, int lo, int... bits) {
            this.screenBase = base; this.screenHi = hi; this.screenLo = lo;
            if (bits != null && bits.length > 0) this.screenBits = bits.clone();
            return this;
        }
        public Builder bubbleColors(int body, int hi) {
            this.bubbleBody = body; this.bubbleHi = hi; return this;
        }

        public SoupDef build() {
            if (sourceItem == null && additive == null) {
                throw new IllegalStateException("汤底 " + id + " 必须设置倒入原料 source 或锅底料 additive");
            }
            Supplier<Item> resolvedSource = sourceItem != null ? sourceItem : () -> Items.AIR;
            return new SoupDef(id, langKey, bowlId, defaultSpeedMul, resolvedSource, remainderItem, additive,
                defaultBowlHunger, defaultBowlSaturation, mainEffect, defaultDuration, secondEffect, defaultSecondDuration,
                fireEffect, defaultFireDuration, hungerEffect, defaultHungerDuration, clearsNausea, spicy,
                screenBase, screenHi, screenLo, screenBits, bubbleBody, bubbleHi);
        }
    }
}
