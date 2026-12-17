package es.tonicah.vitalis;

import net.minecraft.client.particle.PlayerCloudParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class ColdParticles {
    private static final DeferredRegister<ParticleType<?>> TYPES = DeferredRegister.create(Registries.PARTICLE_TYPE, "vitalis");
    static final java.util.function.Supplier<SimpleParticleType> SNEEZE = TYPES.register("small_sneeze", () -> new SimpleParticleType(false));

    static void register(IEventBus bus) {
        TYPES.register(bus);
    }

    @EventBusSubscriber(modid = "vitalis", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Client {
        @SubscribeEvent
        static void providers(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(SNEEZE.get(), sprites -> {
                var vanilla = new PlayerCloudParticle.SneezeProvider(sprites);
                return (type, level, x, y, z, vx, vy, vz) -> vanilla.createParticle(type, level, x, y, z, vx, vy, vz).scale(Condition.Signal.SNEEZE.sneezeScale(true));
            });
        }
    }
}
