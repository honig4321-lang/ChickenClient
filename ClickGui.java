package chicken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ClickGui extends Screen {
    private static final String[] CATEGORIES = {"Utility", "Render", "HUD", "Style"};
    private static final int W = 100, H = 18, GAP = 10, TOP = 40;

    public ClickGui() { super(Component.literal("ChickenClient")); }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
        int x = 20;
        for (String cat : CATEGORIES) {
            ctx.fill(x, TOP, x + W, TOP + H, 0xFF15151B);
            ctx.fill(x, TOP + H - 2, x + W, TOP + H, 0xFFFFC83D);
            ctx.drawCenteredString(font, cat, x + W / 2, TOP + 4, 0xFFFFFFFF);
            int y = TOP + H;
            for (Module m : ChickenClient.MODULES) {
                if (!m.category.equals(cat)) continue;
                boolean hover = mx >= x && mx < x + W && my >= y && my < y + H;
                ctx.fill(x, y, x + W, y + H, hover ? 0xF02A2A33 : 0xF01E1E25);
                if (m.enabled) ctx.fill(x, y, x + 2, y + H, 0xFFFFC83D);
                ctx.drawString(font, m.name, x + 8, y + 5, m.enabled ? 0xFFFFC83D : 0xFFAAAAAA);
                y += H;
            }
            x += W + GAP;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        int x = 20;
        for (String cat : CATEGORIES) {
            int y = TOP + H;
            for (Module m : ChickenClient.MODULES) {
                if (!m.category.equals(cat)) continue;
                if (button == 0 && mx >= x && mx < x + W && my >= y && my < y + H) { m.toggle(); return true; }
                if (button == 1 && m.name.equals("InventoryHUD") && mx >= x && mx < x + W && my >= y && my < y + H) {
                    minecraft.setScreen(new HudEdit()); return true;
                }
                if (button == 1 && m instanceof BlockEsp && mx >= x && mx < x + W && my >= y && my < y + H) {
                    minecraft.setScreen(new BlockSelect()); return true;
                }
                y += H;
            }
            x += W + GAP;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_APOSTROPHE) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
