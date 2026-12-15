package es.tonicah.vitalis;

import java.util.WeakHashMap;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

// Send a single cue. Each client interpolates its own poses from the receiving tick.
record GesturePayload(int entityId, int action) implements CustomPacketPayload {
    static final Type<GesturePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("vitalis", "gesture"));
    record Motion(Gesture gesture, int start) {}
    private static final WeakHashMap<Player, Motion> ACTIVE = new WeakHashMap<>();

    @Override public Type<GesturePayload> type() { return TYPE; }

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, StreamCodec.composite(
                ByteBufCodecs.VAR_INT, GesturePayload::entityId,
                ByteBufCodecs.VAR_INT, GesturePayload::action, GesturePayload::new),
                (packet, context) -> {
                    var entity = context.player().level().getEntity(packet.entityId());
                    if (!(entity instanceof Player player)) return;
                    Gesture[] actions = Gesture.values();
                    if (packet.action <= 0 || packet.action >= actions.length) ACTIVE.remove(player);
                    else ACTIVE.put(player, new Motion(actions[packet.action], player.tickCount));
                });
    }

    static void send(ServerPlayer player, Gesture gesture) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new GesturePayload(player.getId(), gesture.ordinal()));
    }

    static Motion motion(Player player) {
        Motion motion = ACTIVE.get(player);
        if (motion != null && player.tickCount - motion.start() >= motion.gesture().ticks) {
            ACTIVE.remove(player);
            return null;
        }
        return motion;
    }
}
