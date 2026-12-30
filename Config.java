package chicken;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("chickenclient.txt");
    private static boolean loaded;

    public static void load() {
        if (loaded) return;
        try {
            if (Files.exists(FILE)) {
                List<String> lines = Files.readAllLines(FILE);
                if (lines.contains("saved")) BlockEsp.SELECTED.clear();
                for (String line : lines) {
                    if (line.startsWith("inv=")) {
                        String[] v = line.substring(4).split(",");
                        InventoryHud.x = Integer.parseInt(v[0]);
                        InventoryHud.y = Integer.parseInt(v[1]);
                        InventoryHud.scale = Float.parseFloat(v[2]);
                        InventoryHud.alpha = Float.parseFloat(v[3]);
                    }
                    if (line.startsWith("block=")) {
                        Identifier id = Identifier.tryParse(line.substring(6));
                        if (id != null) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(BlockEsp.SELECTED::add);
                    }
                    for (Module m : ChickenClient.MODULES)
                        if (!m.enabled && line.equals("module=" + m.name)) m.toggle();
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
        loaded = true;
    }

    public static void save() {
        if (!loaded) return;
        List<String> lines = new ArrayList<>(List.of("saved"));
        for (Module m : ChickenClient.MODULES)
            if (m.enabled && !m.name.equals("Zoom") && !m.name.equals("SellMacro")) lines.add("module=" + m.name);
        BlockEsp.SELECTED.forEach(b -> lines.add("block=" + BuiltInRegistries.BLOCK.getKey(b)));
        lines.add("inv=" + InventoryHud.x + "," + InventoryHud.y + "," + InventoryHud.scale + "," + InventoryHud.alpha);
        try { Files.write(FILE, lines); } catch (IOException e) { e.printStackTrace(); }
    }
}
