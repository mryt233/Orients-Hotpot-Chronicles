// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** 把共有菜单的按钮布局、提示文字接到 1.16.5 的控件。 */
final class LegacyWidgets {
    private LegacyWidgets() {}
    static Builder builder(Component label, Button.OnPress press) { return new Builder(label, press); }

    static final class Builder {
        final Component label;
        final Button.OnPress press;
        int x,y,w,h;
        Component tooltip;
        Builder(Component label, Button.OnPress press) { this.label=label; this.press=press; }
        Builder bounds(int x,int y,int w,int h) { this.x=x;this.y=y;this.w=w;this.h=h;return this; }
        Builder tooltip(Component value) { tooltip=value;return this; }
        Button build() {
            if (tooltip==null) return new Button(x,y,w,h,label,press);
            return new Button(x,y,w,h,label,press,(button,pose,mx,my) -> {
                net.minecraft.client.gui.screens.Screen screen=Minecraft.getInstance().screen;
                if(screen!=null)screen.renderTooltip(pose,tooltip,mx,my);
            });
        }
    }
}
