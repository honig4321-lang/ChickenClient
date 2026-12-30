package chicken;

import net.minecraft.client.Minecraft;

public abstract class Module {
    protected static final Minecraft mc = Minecraft.getInstance();
    public final String name, category;
    public boolean enabled;

    protected Module(String name, String category) { this.name = name; this.category = category; }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
        Config.save();
    }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick() {}
    public String hud() { return name; }
}
