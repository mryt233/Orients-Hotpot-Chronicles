// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.ClothApronItem;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;

import java.util.function.Function;

/**
 * 布围裙穿在身上的模型（r146g，2026-11-09 用户定）：从胸口一直垂到膝盖上面，贴身、不鼓。
 *
 * <p>原版胸甲层只能画到腰，而且外扩 1 像素、看着像套了件厚衣服。这里自己建一个人形模型：
 * <ul>
 *   <li>躯干：和原版躯干同样大小的方块，只外扩 {@link #BODY_GROW}（比护腿层的 0.5 多一点，
 *       穿着护腿也不会被盖住），贴图 UV 沿用原版胸甲层（u16..40，v16..32）。</li>
 *   <li>裙片：腰下面挂一整片 8×{@value #SKIRT_H}×1 的布，挡在两条腿前面，贴图放在没用到的头部区域（起点 0,0）。
 *       转轴和腿一样在胯部；哪条腿往前迈，裙片就跟着那条腿往前摆，坐下时平铺在大腿上（见 {@link #poseSkirt}）。</li>
 *   <li>头、手臂、腿都是空的，什么都不画。</li>
 * </ul>
 * 贴图就是围裙护甲材质那一层（{@code textures/models/armor/<款式>_layer_1.png}），由 {@code tools/gen_apron_styles.py} 生成。
 * Fabric 走 {@code ArmorRenderer}，Forge 走 {@code IClientItemExtensions#getHumanoidArmorModel}，两边都用这一个类。
 *
 * <p>mryt233 改（1.20.1 适配）：1.20.1 的 {@code Model#renderToBuffer} 是
 * {@code (PoseStack, VertexConsumer, int, int, float r, float g, float b, float a)}，颜色是四个 float 分开传；
 * 贴图路径直接从 {@link ClothApronItem#style()} 拼，不走 1.21.1 的 {@code ArmorMaterial.Layer}。
 *
 * <p>作者：mryt233
 */
public final class ApronModel extends HumanoidModel<LivingEntity> {
    /** 躯干外扩（像素）：护腿层是 0.5，胸甲层是 1.0；取 0.6 = 贴身又不会被护腿盖住。 */
    public static final float BODY_GROW = 0.6F;
    /** 裙片高（像素）：从腰垂到膝盖上面。和 gen_apron_styles.py 的 SKIRT_H 一致。 */
    public static final int SKIRT_H = 5;
    /** 裙片厚度方向收进去多少（1 像素厚的方块两面各收 0.3，剩 0.4 像素厚，像一层布）。 */
    private static final float SKIRT_THIN = -0.3F;

    private static ApronModel instance;

    private final ModelPart chest;
    private final ModelPart skirt;

    private ApronModel() {
        super(0.0F, 0.0F, 64, 32);
        chest = new ModelPart(this, 16, 16);
        chest.addBox(-4F, 0F, -2F, 8F, 12F, 4F, BODY_GROW);
        skirt = new ModelPart(this, 0, 0);
        skirt.addBox(-4F, 0F, -(2F + BODY_GROW) - .7F, 8F, SKIRT_H, 1F, BODY_GROW, 0F, SKIRT_THIN);
        skirt.y = 12F;
    }

    public static ApronModel get() {
        if (instance == null) instance = new ApronModel();
        return instance;
    }

    @Override protected Iterable<ModelPart> headParts() { return java.util.Collections.emptyList(); }
    @Override protected Iterable<ModelPart> bodyParts() { return ImmutableList.of(chest, skirt); }

    /**
     * 裙片跟着腿：转轴放在胯部（和腿的转轴同一处，蹲下时也跟着腿挪），往前摆的角度取两条腿里往前迈得多的那条；
     * 腿往后时裙片保持竖直，不往后翻。骑乘 / 坐下时腿抬平，裙片也平铺在大腿上。
     * mryt233 改（1.20.1 适配）：{@code HumanoidModel#copyPropertiesTo} 只拷七个原版部件，
     * 裙片要每帧按腿重新算，所以放在这里、渲染前调用。
     */
    private void poseSkirt() {
        skirt.visible = body.visible;
        skirt.x = 0.0F;
        skirt.y = rightLeg.y;
        skirt.z = rightLeg.z;
        skirt.xRot = Math.min(0.0F, Math.min(rightLeg.xRot, leftLeg.xRot));
        skirt.yRot = 0.0F;
        skirt.zRot = 0.0F;
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay,
                               float red, float green, float blue, float alpha) {
        chest.copyFrom(body);
        chest.visible = body.visible;
        poseSkirt();
        super.renderToBuffer(pose, buffer, light, overlay, red, green, blue, alpha);
    }

    /**
     * Fabric 用：从玩家（或盔甲架等）本身的模型拷姿势过来，只留躯干（裙片跟着躯干显示）。
     * Forge 那边由加载器自己拷（{@code ForgeHooksClient.copyModelProperties}），不走这里。
     */
    public static ApronModel posedFrom(HumanoidModel<LivingEntity> parent) {
        ApronModel model = get();
        parent.copyPropertiesTo(model);
        model.setAllVisible(false);
        model.body.visible = true;
        return model;
    }

    /** 这件围裙的贴图：护甲材质第一层（不走护腿层）。不是围裙时返回 null。 */
    public static ResourceLocation texture(ItemStack stack) {
        final Object[] orient$subject1 = new Object[1];
if (!((orient$subject1[0] = stack.getItem()) instanceof ClothApronItem)) {
            return null;
        }
        return new ResourceLocation(HotPot.MOD_ID,
            "textures/models/armor/" + ((ClothApronItem) orient$subject1[0]).style().id() + "_layer_1.png");
    }
}
