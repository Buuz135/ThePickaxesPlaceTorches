package com.buuz135.thepickaxesplacetorches.interaction;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.math.vector.Vector3i;
import com.hypixel.hytale.protocol.*;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockFace;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.BlockPlaceUtils;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;
import java.util.Map;

public class TorchInteraction extends SimpleBlockInteraction {

    public static final BuilderCodec<TorchInteraction> CODEC = BuilderCodec.builder(
            TorchInteraction.class, TorchInteraction::new
    ).build();

    private static final Map<String, String> TORCH_ID_MAP = Map.of(
            "Furniture_Crude_Torch", "Wood_Torch_Wall",
            "BrighterTorch", "BrighterTorch_Wall",
            "BrightestTorch", "BrightestTorch_Wall"
    );

    @Override
    protected void interactWithBlock(
        @NonNullDecl World world,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl InteractionType interactionType,
        @NonNullDecl InteractionContext interactionContext,
        @NullableDecl ItemStack itemStack,
        @NonNullDecl Vector3i vector3i,
        @NonNullDecl CooldownHandler cooldownHandler
    ) {
        var ref = interactionContext.getEntity();
        var player = ref.getStore().getComponent(ref, Player.getComponentType());
        var utility = player.getInventory().getUtilityItem();
        var utilityInventory = player.getInventory().getUtility();
        InteractionSyncData clientState = interactionContext.getClientState();
        BlockPosition blockPosition = clientState.blockPosition;
        if (
            utility != null
            && TORCH_ID_MAP.containsKey(utility.getItem().getId())
            && blockPosition != null
        ) {
            var itemName = utility.getItem().getId();
            Store<ChunkStore> chunkStore = world.getChunkStore().getStore();
            long chunkIndex = ChunkUtil.indexChunkFromBlock(vector3i.x, vector3i.z);
            Ref<ChunkStore> chunkReference = ((ChunkStore) chunkStore.getExternalData()).getChunkReference(chunkIndex);
            var pos = new Vector3i(vector3i.x, vector3i.y, vector3i.z);
            BlockFace face = BlockFace.fromProtocolFace(interactionContext.getClientState().blockFace);
            pos = pos.add(face.getDirection());
            BlockRotation blockRotation = getRotation(face);

            if (face == BlockFace.DOWN) return;
            if (face != BlockFace.UP) {
                itemName = TORCH_ID_MAP.get(itemName);
            }
            BlockPlaceUtils.placeBlock(
                ref,
                utility,
                itemName,
                utilityInventory,
                face.getDirection(),
                pos, blockRotation,
                player.getInventory(),
                player.getInventory().getActiveUtilitySlot(),
                true,
                chunkReference,
                world.getChunkStore().getStore(),
                commandBuffer
            );
        }
    }

    @Override
    protected void simulateInteractWithBlock(
        @NonNullDecl InteractionType interactionType,
        @NonNullDecl InteractionContext interactionContext,
        @NullableDecl ItemStack itemStack,
        @NonNullDecl World world,
        @NonNullDecl Vector3i vector3i
    ) {}

    private BlockRotation getRotation(BlockFace face) {
        if (face == BlockFace.EAST) {
            return new BlockRotation(Rotation.Ninety, Rotation.None, Rotation.None);
        }
        if (face == BlockFace.WEST) {
            return new BlockRotation(Rotation.TwoSeventy, Rotation.None, Rotation.None);
        }
        if (face == BlockFace.NORTH) {
            return new BlockRotation(Rotation.OneEighty, Rotation.None, Rotation.None);
        }
        return new BlockRotation(Rotation.None, Rotation.None, Rotation.None);
    }
}
