package com.buuz135.thepickaxesplacetorches.interaction;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.protocol.BlockRotation;
import com.hypixel.hytale.protocol.InteractionSyncData;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.protocol.Rotation;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockFace;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.interaction.BlockPlaceUtils;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;
import org.checkerframework.checker.nullness.compatqual.NullableDecl;
import org.joml.Vector3i;

public class TorchInteraction extends SimpleBlockInteraction {
    public static final BuilderCodec<TorchInteraction> CODEC = BuilderCodec.builder(TorchInteraction.class, TorchInteraction::new).build();

    public TorchInteraction() {
    }

    @Override
    protected void interactWithBlock(
        @NonNullDecl World world,
        @NonNullDecl CommandBuffer<EntityStore> commandBuffer,
        @NonNullDecl InteractionType interactionType,
        @NonNullDecl InteractionContext interactionContext,
        @NullableDecl ItemStack itemStack,
        @NonNullDecl Vector3i targetBlock,
        @NonNullDecl CooldownHandler cooldownHandler
    ) {
        Ref<EntityStore> ref = interactionContext.getEntity();
        if (ref == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null) return;
        ItemStack utility = player.getInventory().getUtilityItem();
        if (utility == null || utility.isEmpty() || utility.getItemId() == null) return;
        ItemContainer utilityInventory = player.getInventory().getUtility();
        if (utilityInventory == null) return;
        InteractionSyncData clientState = interactionContext.getClientState();
        if (clientState == null) return;

        String itemName = utility.getItemId();
        if (!itemName.toLowerCase().contains("torch")) return;

        ChunkStore chunkStore = world.getChunkStore();
        if (chunkStore == null) return;
        Store<ChunkStore> chunkStoreStore = chunkStore.getStore();
        if (chunkStoreStore == null) return;

        BlockFace face = clientState.blockFace != null ? BlockFace.fromProtocolFace(clientState.blockFace) : BlockFace.UP;
        if (face == null || face == BlockFace.DOWN) return;

        Vector3i offset = new Vector3i(face.getDirection());
        Vector3i placedPos = new Vector3i(targetBlock).add(offset);
        
        long chunkIndex = ChunkUtil.indexChunkFromBlock(placedPos.x(), placedPos.z());
        Ref<ChunkStore> chunkRef = chunkStore.getChunkReference(chunkIndex);
        if (chunkRef == null || !chunkRef.isValid()) return;

        String blockToPlace = utility.getBlockKey();
        if (blockToPlace == null) {
            blockToPlace = itemName;
        }

        BlockType baseBlockType = BlockType.getAssetMap().getAsset(blockToPlace);
        if (baseBlockType != null && baseBlockType.getPlacementSettings() != null) {
            if (face != BlockFace.UP && baseBlockType.getPlacementSettings().getWallPlacementOverrideBlockId() != null) {
                blockToPlace = baseBlockType.getPlacementSettings().getWallPlacementOverrideBlockId();
            }
        }

        BlockRotation blockRotation = getRotation(face);
        byte activeSlot = player.getInventory().getActiveUtilitySlot();

        BlockPlaceUtils.placeBlock(
            ref,
            utility,
            blockToPlace,
            utilityInventory,
            targetBlock,
            placedPos,
            blockRotation,
            activeSlot,
            true,
            chunkRef,
            chunkStoreStore,
            commandBuffer,
            false,
            false,
            false
        );
    }

    @Override
    protected void simulateInteractWithBlock(
        @NonNullDecl InteractionType interactionType,
        @NonNullDecl InteractionContext interactionContext,
        @NullableDecl ItemStack itemStack,
        @NonNullDecl World world,
        @NonNullDecl Vector3i vector3i
    ) {
    }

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
