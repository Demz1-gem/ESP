package local.chestesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.chunk.LevelChunk;
import org.lwjgl.glfw.GLFW;

public class ChestEsp implements ClientModInitializer {
    private static final int RADIUS = 8; // chunks
    private boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.chestesp.toggle", GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.consumeClick()) enabled = !enabled;
            if (enabled && isPrivateSingleplayer(mc)) draw(mc);
        });
    }

    private static boolean isPrivateSingleplayer(Minecraft mc) {
        return mc.level != null && mc.player != null
                && mc.hasSingleplayerServer()
                && !mc.getSingleplayerServer().isPublished(); // off when opened to LAN
    }

    private static void draw(Minecraft mc) {
        int cx = mc.player.chunkPosition().x;
        int cz = mc.player.chunkPosition().z;
        try (var ignored = mc.collectPerTickGizmos()) {
            for (int x = cx - RADIUS; x <= cx + RADIUS; x++) {
                for (int z = cz - RADIUS; z <= cz + RADIUS; z++) {
                    if (!mc.level.hasChunk(x, z)) continue;
                    LevelChunk chunk = mc.level.getChunk(x, z);
                    chunk.getBlockEntities().forEach((pos, be) -> {
                        int color = colorFor(be);
                        if (color != 0) {
                            Gizmos.cuboid(pos, GizmoStyle.stroke(color)).setAlwaysOnTop();
                        }
                    });
                }
            }
        }
    }

    private static int colorFor(BlockEntity be) {
        if (be instanceof SpawnerBlockEntity || be instanceof TrialSpawnerBlockEntity) return 0xFFFF3030; // red
        if (be instanceof EnderChestBlockEntity) return 0xFFB040FF; // purple
        if (be instanceof ShulkerBoxBlockEntity) return 0xFFFF70C0; // pink
        if (be instanceof ChestBlockEntity) return 0xFFFFB000; // orange
        if (be instanceof BarrelBlockEntity) return 0xFF40D0FF; // blue
        return 0;
    }
}
