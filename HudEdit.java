package chicken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEdit extends Screen {
    private boolean dragging;
    private double offX, offY;

    public HudEdit() { super(Component.literal("InventoryHUD")); }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        InventoryHud.draw(ctx);
        ctx.drawCenteredString(font, "Ziehen = verschieben, Mausrad = Groesse, Rechts-/Linksklick unten = Sichtbarkeit",
            width / 2, 8, 0xFFFFFFFF);
        ctx.fill(width / 2 - 70, 22, width / 2 + 70, 40, 0xF01E1E25);
        ctx.drawCenteredString(font, "Sichtbarkeit: " + Math.round(InventoryHud.alpha * 100) + "%",
            width / 2, 27, 0xFFFFC83D);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x(), my = event.y();
        if (mx >= width / 2 - 70 && mx < width / 2 + 70 && my >= 22 && my < 40) {
            float step = event.button() == 0 ? 0.1f : -0.1f;
            InventoryHud.alpha = Math.max(0f, Math.min(1f, InventoryHud.alpha + step));
            return true;
        }
        dragging = mx >= InventoryHud.x && mx < InventoryHud.x + InventoryHud.W * InventoryHud.scale
            && my >= InventoryHud.y && my < InventoryHud.y + InventoryHud.H * InventoryHud.scale;
        offX = mx - InventoryHud.x;
        offY = my - InventoryHud.y;
        return dragging;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return false;
        InventoryHud.x = (int) Math.max(0, Math.min(width - 20, event.x() - offX));
        InventoryHud.y = (int) Math.max(0, Math.min(height - 20, event.y() - offY));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        InventoryHud.scale = Math.max(0.5f, Math.min(2.5f, InventoryHud.scale + (float) Math.signum(sy) * 0.1f));
        return true;
    }

    @Override
    public void onClose() { Config.save(); super.onClose(); }

    @Override
    public boolean isPauseScreen() { return false; }
}
