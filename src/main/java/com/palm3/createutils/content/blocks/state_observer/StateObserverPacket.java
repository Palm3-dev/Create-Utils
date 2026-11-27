package com.palm3.createutils.content.blocks.state_observer;

import com.palm3.createutils.register.CUPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;

public class StateObserverPacket extends BlockEntityConfigurationPacket<StateObserverBlockEntity> {
    public static final StreamCodec<ByteBuf, StateObserverPacket> STREAM_CODEC = StreamCodec.of(
            (buf, packet) -> {
                BlockPos.STREAM_CODEC.encode(buf, packet.pos);
                ByteBufCodecs.STRING_UTF8.encode(buf, packet.targetProperty);
                ByteBufCodecs.STRING_UTF8.encode(buf, packet.targetValue);
                ByteBufCodecs.STRING_UTF8.encode(buf, packet.detectActionMode);
                ByteBufCodecs.BOOL.encode(buf, packet.matchBlockFilter);
            },
            buf -> new StateObserverPacket(
                    BlockPos.STREAM_CODEC.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.STRING_UTF8.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf)
            )
    );

    private final String targetProperty;
    private final String targetValue;
    private final String detectActionMode;
    private final boolean matchBlockFilter;

    public StateObserverPacket(BlockPos pos, String targetProperty, String targetValue, String detectActionMode, boolean matchBlockFilter) {
        super(pos);
        this.targetProperty = targetProperty;
        this.targetValue = targetValue;
        this.detectActionMode = detectActionMode;
        this.matchBlockFilter = matchBlockFilter;
    }

    @Override
    protected void applySettings(ServerPlayer player, StateObserverBlockEntity sobe) {
        sobe.targetProp = targetProperty;
        sobe.targetPValue = targetValue;
        sobe.detectActionMode = detectActionMode;
        sobe.matchBlockFilter = matchBlockFilter;
        sobe.setChanged();
    }

    @Override
    public PacketTypeProvider getTypeProvider() {
        return CUPackets.STATE_OBSERVER_PACKET;
    }
}
