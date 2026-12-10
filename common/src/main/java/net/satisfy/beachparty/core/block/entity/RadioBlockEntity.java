package net.satisfy.beachparty.core.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.satisfy.beachparty.core.network.RadioNetworking;
import net.satisfy.beachparty.core.registry.SoundEventRegistry;

import java.util.List;
import java.util.function.Supplier;

public class RadioBlockEntity extends BlockEntity {
    private static final List<SoundEvent> TRACKS = SoundEventRegistry.RADIO_SOUNDS.stream().map(Supplier::get).toList();

    private int currentIndex = -1;
    private int ticks;
    private long tickCount;
    private long startTick;
    private int currentTrackLengthTicks = 20 * 48;
    public boolean isPlaying;
    private boolean syncedWithClient = false;

    public RadioBlockEntity(BlockPos pos, BlockState state) {
        super(net.satisfy.beachparty.core.registry.EntityTypeRegistry.RADIO_BLOCK_ENTITY.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, RadioBlockEntity entity) {
        if (!entity.isPlaying || !(level instanceof ServerLevel server)) return;

        if (!entity.syncedWithClient) {
            RadioNetworking.sendToTracking(server, pos, true, entity.currentIndex);
            entity.syncedWithClient = true;
        }

        entity.ticks++;
        entity.tickCount++;

        if (server.getGameTime() >= entity.startTick + entity.currentTrackLengthTicks) {
            entity.next(server);
            return;
        }

        if (level.getRandom().nextFloat() < 0.05f) {
            double baseX = pos.getX() + 0.5;
            double baseY = pos.getY() + 1.0;
            double baseZ = pos.getZ() + 0.5;

            double offsetX = (level.getRandom().nextDouble() - 0.5) * 0.6;
            double offsetZ = (level.getRandom().nextDouble() - 0.5) * 0.6;
            float color = level.getRandom().nextFloat();

            server.sendParticles(ParticleTypes.NOTE, baseX + offsetX, baseY, baseZ + offsetZ, 0, color, 0.0, 0.0, 1.0);
        }
    }

    public boolean toggleOrNext() {
        if (!isPlaying) {
            start();
        } else {
            next(level);
        }
        return true;
    }

    public void start() {
        currentIndex = level != null ? level.getRandom().nextInt(TRACKS.size()) : 0;
        play(level);
    }

    public void next(Level level) {
        if (TRACKS.size() <= 1) {
            currentIndex = 0;
        } else {
            int offset = 1 + level.getRandom().nextInt(TRACKS.size() - 1);
            currentIndex = (currentIndex + offset) % TRACKS.size();
        }
        play(level);
    }

    public void stop() {
        if (!(level instanceof ServerLevel server)) return;
        RadioNetworking.sendToTracking(server, worldPosition, false, -1);
        server.gameEvent(GameEvent.JUKEBOX_STOP_PLAY, worldPosition, Context.of(getBlockState()));
        isPlaying = false;
        ticks = 0;
        tickCount = 0;
        syncedWithClient = false;
        setChanged();
    }

    private void play(Level level) {
        if (!(level instanceof ServerLevel server)) return;
        if (currentIndex < 0 || currentIndex >= TRACKS.size()) return;

        currentTrackLengthTicks = getTrackDurationTicks();
        isPlaying = true;
        ticks = 0;
        startTick = server.getGameTime();
        syncedWithClient = true;

        RadioNetworking.sendToTracking(server, worldPosition, true, currentIndex);
        server.gameEvent(GameEvent.JUKEBOX_PLAY, worldPosition, Context.of(getBlockState()));
        setChanged();
    }

    private int getTrackDurationTicks() {
        return switch (currentIndex) {
            case 0 -> 20 * 48;  // Beachparty (0:48)
            case 1 -> 20 * 134; // Caribbean Beach (2:14)
            case 2 -> 20 * 120; // Pridelands (2:00)
            case 3 -> 20 * 120; // Vocalista (2:00)
            case 4 -> 20 * 102; // Wild Veins (1:42)
            case 5 -> 20 * 217; // Over the Rainbow (3:37)
            default -> 20 * 240; // 4-minute fallback buffer for custom tracks
        };
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.currentIndex = tag.getInt("CurrentIndex");
        this.ticks = tag.getInt("Ticks");
        this.tickCount = tag.getLong("TickCount");
        this.startTick = tag.getLong("StartTick");
        this.isPlaying = tag.getBoolean("IsPlaying");
        this.syncedWithClient = false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("CurrentIndex", currentIndex);
        tag.putInt("Ticks", ticks);
        tag.putLong("TickCount", tickCount);
        tag.putLong("StartTick", startTick);
        tag.putBoolean("IsPlaying", isPlaying);
    }
}
