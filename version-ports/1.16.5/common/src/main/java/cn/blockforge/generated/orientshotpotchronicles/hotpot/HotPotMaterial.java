// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.Locale;

import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.SoundType;

/**
 * 火锅锅体材质。铜锅与铁锅共用同一套交互逻辑（同一方块实体 / 屏幕），
 * 区别只在合成材料与外观贴图（贴图由各自的 blockstates/models 决定）。
 */
public enum HotPotMaterial {
    /** 重庆九宫格铜锅：硬度同原版铜块。 */
    /** 扎实耐用的铁锅：硬度同原版铁块。 */
    IRON("iron_nine_grid_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE),
    // 鸳鸯锅（2026-10-23 用户要，新增）：锅身同九宫格锅，隔板换成 S 形 / O 形，两边各一种汤（PotLayout）
    IRON_S("iron_taiji_yuanyang_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE),
    IRON_O("iron_round_yuanyang_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE),
    // 中间一道直隔板的鸳鸯锅、田字四宫格锅（用户发照片要的，新增）
    IRON_SPLIT("iron_split_yuanyang_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE),
    IRON_FOUR("iron_four_grid_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE),
    // 方心鸳鸯锅（2026-10-25 用户：照 O 形锅，中间换成正方形；新增）
    IRON_SQUARE("iron_square_yuanyang_hotpot", MaterialColor.METAL, SoundType.METAL, 5.0F, NoteBlockInstrument.IRON_XYLOPHONE);

    private final String idPath;
    private final MaterialColor mapColor;
    private final SoundType sounds;
    private final float hardness;
    private final NoteBlockInstrument instrument;

    HotPotMaterial(String idPath, MaterialColor mapColor, SoundType sounds, float hardness, NoteBlockInstrument instrument) {
        this.instrument = instrument;
        this.idPath = idPath;
        this.mapColor = mapColor;
        this.sounds = sounds;
        this.hardness = hardness;
    }

    /** 方块 / 物品的注册路径名。 */
    public String idPath() {
        return idPath;
    }

    /** 模型里侧壁贴图的名称后缀（block/hot_pot_&lt;copper/iron&gt;_side）：鸳鸯锅和同金属的九宫格锅共用贴图。 */
    public String textureKey() {
        return metal().name().toLowerCase(Locale.ROOT);
    }

    /** 锅的金属：COPPER 或 IRON（鸳鸯锅归到同金属的九宫格锅）。 */
    public HotPotMaterial metal() {
        switch (this) {
            
            case IRON: case IRON_S: case IRON_O: case IRON_SPLIT: case IRON_FOUR: case IRON_SQUARE : return  IRON;
        default: throw new IllegalStateException("Unhandled value");
}
    }

    /** 锅里怎么分格。 */
    public PotLayout layout() {
        switch (this) {
            case IRON : return  PotLayout.NINE_GRID;
            case IRON_S : return  PotLayout.YUANYANG_S;
            case IRON_O : return  PotLayout.YUANYANG_O;
            case IRON_SPLIT : return  PotLayout.SPLIT;
            case IRON_FOUR : return  PotLayout.FOUR_GRID;
            case IRON_SQUARE : return  PotLayout.YUANYANG_SQUARE;
        default: throw new IllegalStateException("Unhandled value");
}
    }

    /** 模型名里的锅名：copper / iron / copper_yuanyang_s ……（stove_&lt;它&gt;_hot_pot_shell 等，和 gen_yuanyang.py 一致）。 */
    public String modelKey() {
        switch (layout()) {
            case NINE_GRID : return  textureKey();
            case YUANYANG_S : return  textureKey() + "_yuanyang_s";
            case YUANYANG_O : return  textureKey() + "_yuanyang_o";
            case SPLIT : return  textureKey() + "_yuanyang_split";
            case FOUR_GRID : return  textureKey() + "_four_grid";
            case YUANYANG_SQUARE : return  textureKey() + "_yuanyang_square";
        default: throw new IllegalStateException("Unhandled value");
}
    }

    public NoteBlockInstrument instrument() {
        return instrument;
    }

    public MaterialColor mapColor() {
        return mapColor;
    }

    public SoundType sounds() {
        return sounds;
    }

    public float hardness() {
        return hardness;
    }
}
