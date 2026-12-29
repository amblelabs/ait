package dev.amble.ait.networking.payloads;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import dev.amble.ait.AITMod;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class BOTIDataS2CPacket implements CustomPayload {
    public static final CustomPayload.Id<BOTIDataS2CPacket> ID = new CustomPayload.Id<>(AITMod.id("send_boti_data"));
    public static final PacketCodec<PacketByteBuf, BOTIDataS2CPacket> CODEC =
            PacketCodec.of(BOTIDataS2CPacket::write, BOTIDataS2CPacket::new);

    private final BlockPos botiPos;
    public final NbtCompound chunkData;

    public BOTIDataS2CPacket(BlockPos botiPos, WorldChunk chunk, BlockPos targetPos) {
        this.botiPos = botiPos;
        this.chunkData = new NbtCompound();
        NbtCompound blockStates = new NbtCompound();
        NbtCompound blockEntities = new NbtCompound();
        World world = chunk.getWorld();
        int targetY = targetPos.getY();
        int baseY = targetY & ~15;
        ChunkSection section = chunk.getSection(chunk.getSectionIndex(targetY));
        ChunkPos chunkPos = chunk.getPos();

        try {
            List<BlockState> paletteList = new ArrayList<>();
            Map<BlockState, Integer> stateToIndex = new HashMap<>();
            paletteList.add(Blocks.AIR.getDefaultState()); // Index 0 = air
            stateToIndex.put(Blocks.AIR.getDefaultState(), 0);
            BlockState[][][] sectionStates = new BlockState[16][16][16];

            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        BlockState state = section.getBlockState(x, y, z);
                        sectionStates[x][y][z] = state;
                        if (state != null && !state.isAir() && !stateToIndex.containsKey(state)) {
                            stateToIndex.put(state, paletteList.size());
                            paletteList.add(state);
                        }
                    }
                }
            }

            NbtList palette = new NbtList();
            for (BlockState state : paletteList) {
                palette.add(BlockState.CODEC.encodeStart(NbtOps.INSTANCE, state)
                        .result().orElseThrow(() -> new IllegalStateException("Failed to encode state " + state)));
            }

            int bitsPerEntry = Math.max(1, (int) Math.ceil(Math.log(palette.size()) / Math.log(2)));
            int entriesPerLong = 64 / bitsPerEntry;
            long[] data = new long[(int) Math.ceil(4096.0 / entriesPerLong)];

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        int index = y * 256 + z * 16 + x;
                        int offset = (index % entriesPerLong) * bitsPerEntry;
                        int paletteIndex = stateToIndex.getOrDefault(sectionStates[x][y][z], 0);
                        data[index / entriesPerLong] |= ((long) paletteIndex & ((1L << bitsPerEntry) - 1)) << offset;
                    }
                }
            }

            for (int y = 0; y < 16; y++) {
                for (int x = 0; x < 16; x++) {
                    for (int z = 0; z < 16; z++) {
                        BlockPos worldPos = new BlockPos(chunkPos.getStartX() + x, baseY + y, chunkPos.getStartZ() + z);
                        BlockEntity be = chunk.getBlockEntity(worldPos);
                        if (be != null) {
                            blockEntities.put(x + "_" + y + "_" + z,
                                    be.createNbtWithIdentifyingData(world.getRegistryManager()));
                        }
                    }
                }
            }

            blockStates.put("palette", palette);
            blockStates.putLongArray("data", data);
            blockStates.putInt("bitsPerEntry", bitsPerEntry);
            this.chunkData.put("block_states", blockStates);

            if (!blockEntities.isEmpty()) {
                this.chunkData.put("block_entities", blockEntities);
            }
        } catch (Exception e) {
            AITMod.LOGGER.error("Failed to build BOTI data, using stone fallback", e);

            NbtList palette = new NbtList();
            palette.add(BlockState.CODEC.encodeStart(NbtOps.INSTANCE, Blocks.STONE.getDefaultState())
                    .result().orElseThrow(() -> new IllegalStateException("Failed to encode stone state")));

            long[] fullData = new long[256];
            Arrays.fill(fullData, 0);

            blockStates.put("palette", palette);
            blockStates.putLongArray("data", fullData);
            blockStates.putInt("bitsPerEntry", 4);
            this.chunkData.put("block_states", blockStates);
        }
    }

    public BOTIDataS2CPacket(BlockPos botiPos, NbtCompound chunkData) {
        this.botiPos = botiPos;
        this.chunkData = chunkData;
    }

    public BOTIDataS2CPacket(PacketByteBuf buf) {
        this.botiPos = buf.readBlockPos();
        this.chunkData = buf.readNbt();
    }

    public void write(PacketByteBuf buf) {
        buf.writeBlockPos(this.botiPos);
        buf.writeNbt(this.chunkData);
    }

    @Override
    public CustomPayload.Id<BOTIDataS2CPacket> getId() {
        return ID;
    }

//    public boolean handle(ClientPlayerEntity source, PacketSender response) {
//        World world = MinecraftClient.getInstance().world;
//
//        if (world == null) return false;
//
//        if (world.getBlockEntity(this.botiPos) instanceof ExteriorBlockEntity exterior) {
//            if (!exterior.isLinked()) return false;
//            Tardis tardis = exterior.tardis().get();
//            // tardis.stats().updateChunkModel(exterior, this.chunkData);
//        }
//        return true;
//    }
}