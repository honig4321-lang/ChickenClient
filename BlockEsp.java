package chicken;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import java.util.*;

public class BlockEsp extends Module {
    private static final int RANGE = 32, MAX = 150;
    public static final Set<Block> SELECTED = new HashSet<>(List.of(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE));
    public static boolean tracers = true;
    private final List<BlockPos> found = new ArrayList<>();
    private int timer;

    public BlockEsp() { super("BlockESP", "Render"); }

    @Override public void onEnable() { timer = 0; }
    @Override public void onDisable() { found.clear(); }
    @Override public String hud() {
        return mc.hasSingleplayerServer() ? "BlockESP: " + found.size() : "BlockESP: nur Einzelspieler";
    }

    @Override
    public void onTick() {
        if (!mc.hasSingleplayerServer()) { found.clear(); return; }
        if (timer-- <= 0) { scan(); timer = 20; }
        try (var ignored = mc.collectPerTickGizmos()) {
            Vec3 start = mc.player.getEyePosition().add(mc.player.getViewVector(1.0f));
            for (BlockPos pos : found) {
                Gizmos.cuboid(pos, GizmoStyle.stroke(0xFFFFC83D)).setAlwaysOnTop();
                if (tracers) Gizmos.line(start, Vec3.atCenterOf(pos), 0xFFFFC83D).setAlwaysOnTop();
            }
        }
    }

    private void scan() {
        found.clear();
        if (SELECTED.isEmpty()) return;
        BlockPos center = mc.player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -RANGE, -RANGE), center.offset(RANGE, RANGE, RANGE))) {
            if (SELECTED.contains(mc.level.getBlockState(pos).getBlock())) found.add(pos.immutable());
        }
        found.sort(Comparator.comparingDouble(p -> p.distSqr(center)));
        if (found.size() > MAX) found.subList(MAX, found.size()).clear();
    }
}
