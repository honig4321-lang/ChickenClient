package chicken;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;
import java.util.List;

public class ChickenClient implements ClientModInitializer {
    public static final List<Module> MODULES = List.of(
        new Module("AutoSprint", "Utility") {
            public void onTick() {
                if (mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) mc.player.setSprinting(true);
            }
        },
        new Module("Fullbright", "Render") {
            public void onTick() {
                mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
            }
            public void onDisable() {
                if (mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
            }
        },
        new Module("Zoom", "Render") {
            private int oldFov;
            public void onEnable() { oldFov = mc.options.fov().get(); mc.options.fov().set(30); }
            public void onDisable() { mc.options.fov().set(oldFov); }
        },
        new BlockEsp(),
        new SellMacro(),
        new Module("ChickenArmor", "Style") {
            public void onEnable() { pack("chicken", true); }
            public void onDisable() { pack("chicken", false); }
        },
        new Module("Butterfly", "Style") {
            public void onEnable() { pack("knife", true); }
            public void onDisable() { pack("knife", false); }
        },
        new Module("Keystrokes", "HUD") {},
        new Module("ArmorHUD", "HUD") {},
        new Module("InventoryHUD", "HUD") {},
        new Module("Ping", "HUD") {
            public String hud() {
                var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
                return "Ping: " + (info == null ? "?" : info.getLatency() + " ms");
            }
        },
        new Module("Speed", "HUD") {
            public String hud() {
                double dx = mc.player.getX() - mc.player.xOld, dz = mc.player.getZ() - mc.player.zOld;
                return String.format("Speed: %.1f Bloecke/s", Math.sqrt(dx * dx + dz * dz) * 20);
            }
        },
        new Module("Uhr", "HUD") {
            public String hud() {
                return java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            }
        },
        new Module("Coords", "HUD") {
            public String hud() {
                return String.format("XYZ: %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            }
        },
        new Module("Direction", "HUD") {
            public String hud() { return "Direction: " + mc.player.getDirection().getName(); }
        },
        new Module("FPS", "HUD") {
            public String hud() { return "FPS: " + mc.getFps(); }
        },
        new Module("WorldTime", "HUD") {
            public String hud() { return "World Time: " + mc.level.getDayTime() % 24000L; }
        }
    );

    private static void key(net.minecraft.client.gui.GuiGraphics ctx, int x, int y, int w, String label, KeyMapping k) {
        ctx.fill(x, y, x + w, y + 20, k.isDown() ? 0xD0FFC83D : 0x90000000);
        ctx.drawCenteredString(Module.mc.font, label, x + w / 2, y + 6, 0xFFFFFFFF);
    }

    private static void pack(String name, boolean on) {
        var mc = Module.mc;
        var repo = mc.getResourcePackRepository();
        if (on) repo.addPack("chickenclient:" + name); else repo.removePack("chickenclient:" + name);
        mc.options.updateResourcePacks(repo);
    }

    @Override
    public void onInitializeClient() {
        net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(
            Identifier.fromNamespaceAndPath("chickenclient", "knife"),
            net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("chickenclient").orElseThrow(),
            net.minecraft.network.chat.Component.literal("Butterfly Stick"),
            net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL);
        net.fabricmc.fabric.api.resource.ResourceManagerHelper.registerBuiltinResourcePack(
            Identifier.fromNamespaceAndPath("chickenclient", "chicken"),
            net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("chickenclient").orElseThrow(),
            net.minecraft.network.chat.Component.literal("Chicken Ruestung"),
            net.fabricmc.fabric.api.resource.ResourcePackActivationType.NORMAL);
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("chickenclient", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("ChickenClient Menu", GLFW.GLFW_KEY_APOSTROPHE, category));

        String[] names = {"Coords", "Direction", "FPS", "WorldTime"};
        KeyMapping[] keys = new KeyMapping[names.length];
        for (int i = 0; i < names.length; i++) keys[i] = KeyBindingHelper.registerKeyBinding(
            new KeyMapping("Toggle " + names[i], GLFW.GLFW_KEY_F6 + i, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick()) mc.setScreen(new ClickGui());
            if (mc.player == null) return;
            Config.load();
            for (int i = 0; i < keys.length; i++) {
                while (keys[i].consumeClick()) {
                    for (Module m : MODULES) if (m.name.equals(names[i])) m.toggle();
                }
            }
            for (Module m : MODULES) if (m.enabled) m.onTick();
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("chickenclient", "hud"), (ctx, tick) -> {
            var mc = Module.mc;
            if (mc.player == null) return;
            int y = 4;
            ctx.drawString(mc.font, "ChickenClient", 4, y, 0xFFFFC83D);
            for (Module m : MODULES) {
                if (!m.enabled) continue;
                if (m.name.equals("InventoryHUD")) {
                    if (!(mc.screen instanceof HudEdit)) InventoryHud.draw(ctx);
                    continue;
                }
                if (m.name.equals("ArmorHUD")) {
                    int ax = ctx.guiWidth() - 20, ay = ctx.guiHeight() - 90;
                    for (var slot : new net.minecraft.world.entity.EquipmentSlot[] {
                            net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST,
                            net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET}) {
                        var stack = mc.player.getItemBySlot(slot);
                        if (!stack.isEmpty()) {
                            ctx.renderItem(stack, ax, ay);
                            ctx.renderItemDecorations(mc.font, stack, ax, ay);
                        }
                        ay += 18;
                    }
                    continue;
                }
                if (m.name.equals("Keystrokes")) {
                    var o = mc.options;
                    int x = ctx.guiWidth() - 70;
                    key(ctx, x + 22, 4, 20, "W", o.keyUp);
                    key(ctx, x, 26, 20, "A", o.keyLeft);
                    key(ctx, x + 22, 26, 20, "S", o.keyDown);
                    key(ctx, x + 44, 26, 20, "D", o.keyRight);
                    key(ctx, x, 48, 31, "LMB", o.keyAttack);
                    key(ctx, x + 33, 48, 31, "RMB", o.keyUse);
                    key(ctx, x, 70, 64, "SPACE", o.keyJump);
                    continue;
                }
                ctx.drawString(mc.font, m.hud(), 4, y += 11, 0xFFFFFFFF);
            }
        });
    }
}
