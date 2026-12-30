package chicken;

import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import java.util.Locale;

public class SellMacro extends Module {
    private Item item;
    private int delay, waiting, tries, menuId = -1;

    public SellMacro() { super("SellMacro", "Utility"); }

    private boolean onHugo() {
        var server = mc.getCurrentServer();
        if (server == null) return false;
        String host = server.ip.toLowerCase(Locale.ROOT).split(":")[0];
        return host.equals("hugosmp.net") || host.endsWith(".hugosmp.net");
    }

    @Override
    public void onEnable() {
        var hand = mc.player == null ? null : mc.player.getMainHandItem();
        item = hand == null || hand.isEmpty() ? null : hand.getItem();
        delay = waiting = tries = 0;
        menuId = -1;
    }

    private void stop(String reason) {
        mc.player.displayClientMessage(Component.literal("SellMacro aus: " + reason), false);
        toggle();
    }

    private boolean hasItem() {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 36; i++) if (inv.getItem(i).is(item)) return true;
        return false;
    }

    @Override
    public void onTick() {
        if (mc.screen instanceof ClickGui) return;
        if (!onHugo()) { stop("nur auf HugoSMP"); return; }
        if (item == null) { stop("halte beim Einschalten das Item in der Hand"); return; }
        if (delay > 0) { delay--; return; }
        var menu = mc.player.containerMenu;

        if (menu instanceof ChestMenu chest && (waiting > 0 || chest.containerId == menuId)) {
            if (waiting > 0) { menuId = chest.containerId; waiting = tries = 0; delay = 5; return; }
            int top = chest.getContainer().getContainerSize();
            boolean free = false;
            for (int i = 0; i < top; i++) if (!chest.getSlot(i).hasItem()) free = true;
            if (free) {
                for (int i = top; i < chest.slots.size(); i++) {
                    Slot slot = chest.getSlot(i);
                    if (slot.getItem().is(item)) {
                        mc.gameMode.handleInventoryMouseClick(chest.containerId, slot.index, 0, ClickType.QUICK_MOVE, mc.player);
                        delay = 3;
                        return;
                    }
                }
            }
            mc.player.closeContainer();
            menuId = -1;
            delay = 20;
            return;
        }

        if (waiting > 0) { waiting--; return; }
        if (mc.screen != null) return;
        if (!hasItem()) { stop("nichts mehr zu verkaufen"); return; }
        if (tries++ >= 3) { stop("Sell-Menue ging nicht auf"); return; }
        mc.player.connection.sendCommand("sell");
        waiting = 40;
    }
}
