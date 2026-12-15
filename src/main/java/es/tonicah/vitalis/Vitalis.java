package es.tonicah.vitalis;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.BlockGetter;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod("vitalis")
public class Vitalis {
    public Vitalis(IEventBus bus) {
        var blocks = DeferredRegister.createBlocks("vitalis");
        var items = DeferredRegister.createItems("vitalis");
        var microscope = blocks.register("microscope", () -> new Microscope());
        items.registerSimpleBlockItem("microscope", microscope);
        blocks.register(bus);
        items.register(bus);
    }

    static final class Microscope extends Block {
        Microscope() {
            super(BlockBehaviour.Properties.of().strength(2).noOcclusion());
        }

        @Override
        protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return Block.box(2, 0, 2, 14, 16, 14);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                  Player player, BlockHitResult hit) {
            if (level.isClientSide()) ScopeScreen.open();
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
    }
}
