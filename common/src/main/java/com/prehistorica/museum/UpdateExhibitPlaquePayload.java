package com.prehistorica.museum;

import com.prehistorica.Prehistorica;
import com.prehistorica.advancement.PrehistoricaAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * C2S payload sent when a player saves custom text lines inside {@code ExhibitPlaqueScreen}.
 */
public record UpdateExhibitPlaquePayload(BlockPos pos, String line0, String line1, String line2, String line3)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<UpdateExhibitPlaquePayload> TYPE =
            new CustomPacketPayload.Type<>(Prehistorica.id("update_exhibit_plaque"));

    private static final int MAX_WIRE_LEN = 48;

    public static final StreamCodec<FriendlyByteBuf, UpdateExhibitPlaquePayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeBlockPos(payload.pos());
                buf.writeUtf(ExhibitPlaqueBlockEntity.sanitizeLine(payload.line0()), MAX_WIRE_LEN);
                buf.writeUtf(ExhibitPlaqueBlockEntity.sanitizeLine(payload.line1()), MAX_WIRE_LEN);
                buf.writeUtf(ExhibitPlaqueBlockEntity.sanitizeLine(payload.line2()), MAX_WIRE_LEN);
                buf.writeUtf(ExhibitPlaqueBlockEntity.sanitizeLine(payload.line3()), MAX_WIRE_LEN);
            },
            buf -> new UpdateExhibitPlaquePayload(
                    buf.readBlockPos(),
                    buf.readUtf(MAX_WIRE_LEN),
                    buf.readUtf(MAX_WIRE_LEN),
                    buf.readUtf(MAX_WIRE_LEN),
                    buf.readUtf(MAX_WIRE_LEN)
            )
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handleOnServer(UpdateExhibitPlaquePayload payload, ServerPlayer player) {
        if (player == null || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = payload.pos();
        if (!level.isLoaded(pos) || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0) {
            return;
        }
        if (!(level.getBlockEntity(pos) instanceof ExhibitPlaqueBlockEntity be)) {
            return;
        }
        be.setLines(payload.line0(), payload.line1(), payload.line2(), payload.line3());
        level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 0.5f, 1.15f);
        if (be.hasCustomText()) {
            PrehistoricaAdvancements.grant(player, "museum_curator", "built_exhibit");
        }
    }
}
