package chicken;

import net.minecraft.client.gui.GuiGraphics;

public class InventoryHud {
    public static int x = 10, y = 150;
    public static float scale = 1f, alpha = 0.6f;
    public static final int W = 166, H = 58;

    public static void draw(GuiGraphics ctx) {
        var mc = Module.mc;
        var pose = ctx.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        int bg = (int) (alpha * 255) << 24;
        ctx.fill(0, 0, W, H, bg);
        for (int i = 0; i < 27; i++) {
            var stack = mc.player.getInventory().getItem(9 + i);
            int sx = 3 + (i % 9) * 18, sy = 3 + (i / 9) * 18;
            ctx.fill(sx, sy, sx + 16, sy + 16, bg);
            if (!stack.isEmpty()) {
                ctx.renderItem(stack, sx, sy);
                ctx.renderItemDecorations(mc.font, stack, sx, sy);
            }
        }
        pose.popMatrix();
    }
}
