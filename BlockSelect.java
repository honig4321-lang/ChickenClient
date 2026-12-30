package chicken;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import java.util.*;

public class BlockSelect extends Screen {
    private static final String[] PRESETS = {"diamond_ore", "deepslate_diamond_ore", "ancient_debris",
        "emerald_ore", "gold_ore", "iron_ore", "chest", "spawner"};
    private EditBox input;

    public BlockSelect() { super(Component.literal("Bloecke")); }

    @Override
    protected void init() {
        input = new EditBox(font, width / 2 - 100, 30, 200, 18, Component.literal("Block"));
        addRenderableWidget(input);
    }

    private List<String> entries() {
        Set<String> list = new LinkedHashSet<>(Arrays.asList(PRESETS));
        for (Block b : BlockEsp.SELECTED) list.add(BuiltInRegistries.BLOCK.getKey(b).getPath());
        return new ArrayList<>(list);
    }

    private static Optional<Block> block(String name) {
        Identifier id = Identifier.tryParse(name.trim().toLowerCase(Locale.ROOT));
        return id == null ? Optional.empty() : BuiltInRegistries.BLOCK.getOptional(id);
    }

    private static void toggle(String name) {
        block(name).ifPresent(b -> { if (!BlockEsp.SELECTED.remove(b)) BlockEsp.SELECTED.add(b); Config.save(); });
    }

    @Override
    public void render(GuiGraphics ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredString(font, "Block-ID eingeben + Enter, oder anklicken", width / 2, 16, 0xFFFFFFFF);
        List<String> list = entries();
        for (int i = 0; i <= list.size(); i++) {
            int x = width / 2 - 155 + (i % 2) * 160, y = 56 + (i / 2) * 16;
            boolean tracer = i == list.size();
            boolean on = tracer ? BlockEsp.tracers : block(list.get(i)).map(BlockEsp.SELECTED::contains).orElse(false);
            ctx.fill(x, y, x + 150, y + 14, 0xF01E1E25);
            ctx.drawString(font, tracer ? "Tracers: " + (on ? "AN" : "AUS") : list.get(i), x + 4, y + 3,
                on ? 0xFFFFC83D : 0xFFAAAAAA);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        List<String> list = entries();
        for (int i = 0; i <= list.size(); i++) {
            int x = width / 2 - 155 + (i % 2) * 160, y = 56 + (i / 2) * 16;
            if (event.x() >= x && event.x() < x + 150 && event.y() >= y && event.y() < y + 14) {
                if (i == list.size()) BlockEsp.tracers = !BlockEsp.tracers; else toggle(list.get(i));
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == 257) { toggle(input.getValue()); input.setValue(""); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
