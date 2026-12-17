package pl.waterreminder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;

public class WaterReminder implements ClientModInitializer {
    private static final Map<BlockPos, Long> waterTimers = new HashMap<>();
    private static final long WAIT_TICKS = 20L * 20L;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            long tick = client.world.getTime();

            BlockPos playerPos = client.player.getBlockPos();
            int radius = 8;

            for (BlockPos pos : BlockPos.iterate(
                    playerPos.add(-radius, -4, -radius),
                    playerPos.add(radius, 4, radius))) {

                BlockPos key = pos.toImmutable();

                if (client.world.getBlockState(key).isOf(Blocks.WATER)) {
                    waterTimers.putIfAbsent(key, tick);
                } else {
                    waterTimers.remove(key);
                }
            }

            var iterator = waterTimers.entrySet().iterator();

            while (iterator.hasNext()) {
                var entry = iterator.next();

                if (tick - entry.getValue() >= WAIT_TICKS) {
                    client.player.sendMessage(
                        Text.literal("§cNIE ZABRA£EŒ, ZJEBIE, WODY!"),
                        false
                    );
                    iterator.remove();
                }
            }
        });
    }
}
