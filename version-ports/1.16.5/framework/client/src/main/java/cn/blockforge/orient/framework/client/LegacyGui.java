// 作者：mryt233
package cn.blockforge.orient.framework.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

/** 用 1.16.5 的矩阵绘制接口保留配置、菜单和指南的共有坐标。 */
public final class LegacyGui {
    private final PoseStack pose;
    private final Minecraft client;
    private final Deque<int[]> clips = new ArrayDeque<>();

    public LegacyGui(PoseStack pose) {
        this.pose = pose;
        this.client = Minecraft.getInstance();
    }
    public PoseStack pose() { return pose; }
    public void fill(int x, int y, int right, int bottom, int color) { GuiComponent.fill(pose, x, y, right, bottom, color); }
    public void renderOutline(int x, int y, int width, int height, int color) {
        fill(x,y,x+width,y+1,color);
        fill(x,y+height-1,x+width,y+height,color);
        fill(x,y+1,x+1,y+height-1,color);
        fill(x+width-1,y+1,x+width,y+height-1,color);
    }
    public int drawString(Font font, String value, int x, int y, int color) { return drawString(font,value,x,y,color,true); }
    public int drawString(Font font, Component value, int x, int y, int color) { return drawString(font,value,x,y,color,true); }
    public int drawString(Font font, FormattedCharSequence value, int x, int y, int color) { return drawString(font,value,x,y,color,true); }
    public int drawString(Font font, String value, int x, int y, int color, boolean shadow) {
        return shadow ? font.drawShadow(pose,value,x,y,color) : font.draw(pose,value,x,y,color);
    }
    public int drawString(Font font, Component value, int x, int y, int color, boolean shadow) {
        return shadow ? font.drawShadow(pose,value,x,y,color) : font.draw(pose,value,x,y,color);
    }
    public int drawString(Font font, FormattedCharSequence value, int x, int y, int color, boolean shadow) {
        return shadow ? font.drawShadow(pose,value,x,y,color) : font.draw(pose,value,x,y,color);
    }
    public void drawCenteredString(Font font, String value, int x, int y, int color) { GuiComponent.drawCenteredString(pose,font,value,x,y,color); }
    public void drawCenteredString(Font font, Component value, int x, int y, int color) { GuiComponent.drawCenteredString(pose,font,value,x,y,color); }
    public void drawCenteredString(Font font, FormattedCharSequence value, int x, int y, int color) {
        drawString(font,value,x-font.width(value)/2,y,color);
    }
    private void bind(ResourceLocation texture) { client.getTextureManager().bind(texture); RenderSystem.color4f(1,1,1,1); }
    public void blit(ResourceLocation texture,int x,int y,int u,int v,int width,int height) { blit(texture,x,y,u,v,width,height,256,256); }
    public void blit(ResourceLocation texture,int x,int y,float u,float v,int width,int height,int texW,int texH) {
        bind(texture); GuiComponent.blit(pose,x,y,u,v,width,height,texW,texH);
    }
    public void blit(ResourceLocation texture,int x,int y,int width,int height,float u,float v,int subW,int subH,int texW,int texH) {
        bind(texture); GuiComponent.blit(pose,x,y,width,height,u,v,subW,subH,texW,texH);
    }
    public void renderItem(ItemStack item,int x,int y) { client.getItemRenderer().renderAndDecorateItem(item,x,y); }
    public void renderItemDecorations(Font font,ItemStack item,int x,int y) { client.getItemRenderer().renderGuiItemDecorations(font,item,x,y); }
    public void renderItemDecorations(Font font,ItemStack item,int x,int y,String label) { client.getItemRenderer().renderGuiItemDecorations(font,item,x,y,label); }
    public void renderTooltip(Font font, Component tip, int x, int y) {
        Screen screen=client.screen; if (screen!=null) screen.renderTooltip(pose, tip, x, y);
    }
    public void renderTooltip(Font font, List<? extends FormattedCharSequence> tip, int x, int y) {
        Screen screen=client.screen; if (screen!=null) screen.renderTooltip(pose, tip, x, y);
    }
    public void renderTooltip(Font font, ItemStack stack, int x, int y) {
        renderComponentTooltip(font, stack.getTooltipLines(client.player, net.minecraft.world.item.TooltipFlag.Default.NORMAL), x, y);
    }
    public void renderComponentTooltip(Font font, List<? extends Component> tip, int x, int y) {
        renderTooltip(font, tip.stream().map(Component::getVisualOrderText).collect(Collectors.toList()), x, y);
    }
    public void enableScissor(int x,int y,int right,int bottom) {
        if (!clips.isEmpty()) {
            int[] clip=clips.peek(); x=Math.max(x,clip[0]); y=Math.max(y,clip[1]); right=Math.min(right,clip[2]); bottom=Math.min(bottom,clip[3]);
        }
        int[] clip=new int[]{x,y,right,bottom}; clips.push(clip); applyClip(clip);
    }
    public void disableScissor() {
        clips.pop(); if (clips.isEmpty()) RenderSystem.disableScissor(); else applyClip(clips.peek());
    }
    private void applyClip(int[] clip) {
        double scale=client.getWindow().getGuiScale();
        RenderSystem.enableScissor((int)(clip[0]*scale),client.getWindow().getHeight()-(int)(clip[3]*scale),
                (int)(Math.max(0,clip[2]-clip[0])*scale),(int)(Math.max(0,clip[3]-clip[1])*scale));
    }
}
