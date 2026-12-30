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
        new Module("AutoSprint", "Movement") {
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

    @Override
    public void onInitializeClient() {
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
                ctx.drawString(mc.font, m.hud(), 4, y += 11, 0xFFFFFFFF);
            }
        });
    }
}
