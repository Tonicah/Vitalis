package es.tonicah.vitalis;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

record ClothingPayload(String profiles) implements CustomPacketPayload {
    static final Type<ClothingPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("vitalis", "clothing"));
    static Clothing received;

    @Override public Type<ClothingPayload> type() {
        return TYPE;
    }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2").playToClient(TYPE, StreamCodec.composite(
                ByteBufCodecs.stringUtf8(1048576), ClothingPayload::profiles, ClothingPayload::new),
                (packet, context) -> received = Clothing.decode(packet.profiles));
    }

    static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && NaturalDiseaseEvents.clothing != null) {
            PacketDistributor.sendToPlayer(player, new ClothingPayload(NaturalDiseaseEvents.clothing.encode()));
        }
    }
}
