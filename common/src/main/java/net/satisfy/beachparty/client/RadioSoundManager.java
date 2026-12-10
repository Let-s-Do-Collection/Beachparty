package net.satisfy.beachparty.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;
import net.satisfy.beachparty.core.registry.SoundEventRegistry;

import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class RadioSoundManager {
    private static final Map<BlockPos, SoundInstance> ACTIVE_SOUNDS = new HashMap<>();

    public static void play(BlockPos pos, int trackIndex) {
        stop(pos);

        if (trackIndex < 0 || trackIndex >= SoundEventRegistry.RADIO_SOUNDS.size()) return;
        SoundEvent sound = SoundEventRegistry.RADIO_SOUNDS.get(trackIndex).get();

        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        SoundInstance instance = SimpleSoundInstance.forRecord(sound, Vec3.atCenterOf(pos));
        ACTIVE_SOUNDS.put(pos.immutable(), instance);
        soundManager.play(instance);
    }

    public static void stop(BlockPos pos) {
        SoundInstance existing = ACTIVE_SOUNDS.remove(pos);
        if (existing != null) {
            Minecraft.getInstance().getSoundManager().stop(existing);
        }
    }
}
