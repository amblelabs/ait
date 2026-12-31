package dev.amble.ait.core.engine.block.generic;

import java.util.Optional;

import dev.amble.ait.compat.ledger.LedgerCompat;
import dev.amble.ait.core.AITBlockEntityTypes;
import dev.amble.ait.core.AITSounds;
import dev.amble.ait.core.engine.DurableSubSystem;
import dev.amble.ait.core.engine.StructureHolder;
import dev.amble.ait.core.engine.SubSystem;
import dev.amble.ait.core.engine.block.multi.MultiBlockStructure;
import dev.amble.ait.core.engine.block.multi.StructureSystemBlockEntity;
import dev.amble.ait.core.engine.item.SubSystemItem;
import dev.amble.ait.core.util.StackUtil;
import dev.amble.ait.core.world.TardisServerWorld;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * a mutable version of the structure system block entity
 * it can have its id changed
 * usually set by the SubSystemItem
 * @see SubSystemItem
 * @author duzo
 */
public class GenericStructureSystemBlockEntity extends StructureSystemBlockEntity {
    private ItemStack idSource;

    protected GenericStructureSystemBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, null);
    }
    public GenericStructureSystemBlockEntity(BlockPos pos, BlockState state) {
        this(AITBlockEntityTypes.GENERIC_SUBSYSTEM_BLOCK_TYPE, pos, state);
    }

    public ActionResult useOn(BlockState state, World world, boolean sneaking, PlayerEntity player, ItemStack hand) {
        if (!TardisServerWorld.isTardisDimension(world)) return ActionResult.CONSUME;
        if (hand.isEmpty()) {
            if (this.system() != null && this.idSource != null) {
                if (this.system() instanceof DurableSubSystem durable && (durable.isBroken() || durable.durability() < DurableSubSystem.MAX_DURABILITY)) {
                    player.sendMessage(Text.translatable("tardis.message.engine.system_is_weakened"), true);
                    return ActionResult.SUCCESS;
                }

                ItemStack removed = this.idSource.copyAndEmpty();
                LedgerCompat.logItemRemove(world, player, this.pos, removed);
                StackUtil.spawn(world, pos, removed);

                if (this.tardis().isPresent() && this.id() != null) {
                    system().setEnabled(false);
                }
                world.playSound(null, this.getPos(), AITSounds.WAYPOINT_ACTIVATE, SoundCategory.BLOCKS, 1.0f, 0.1f);
                this.markDirty();
                this.id = null;
                return ActionResult.SUCCESS;
            }
        }

        if (world.isClient())
            return ActionResult.SUCCESS;

        if (hand.getItem() instanceof SubSystemItem link) {
            if (this.system() != null && this.idSource != null) {
                if (tardis() != null) {
                    system().setEnabled(false);
                }
                ItemStack removed = this.idSource.copyAndEmpty();
                LedgerCompat.logItemRemove(world, player, this.pos, removed);
                StackUtil.spawn(world, pos, removed);
            }
            this.setId(link.id());
            this.idSource = hand.copy();
            this.idSource.setCount(1);
            hand.decrement(1);
            LedgerCompat.logItemInsert(world, player, this.pos, this.idSource);
            world.playSound(null, this.getPos(), AITSounds.WAYPOINT_ACTIVATE, SoundCategory.BLOCKS, 1.0f, 1.0f);
            return ActionResult.SUCCESS;
        }

        return ActionResult.PASS;
    }

    private void setId(SubSystem.IdLike id) {
        this.id = id;
        this.onChangeId();
    }

    protected StructureHolder getHolder() {
        if (!(this.system() instanceof StructureHolder holder)) return null;

        return holder;
    }

    protected void onChangeId() {
        this.processStructure();
        this.markDirty();
        this.sync();
    }

    public boolean hasSystem() {
        return this.id() != null;
    }

    @Override
    protected MultiBlockStructure getStructure() {
        StructureHolder holder = this.getHolder();
        if (holder == null) return null;

        return holder.getStructure();
    }

    @Override
    public boolean isStructureComplete(World world, BlockPos pos) {
        if (this.getStructure() == null) return false;

        return super.isStructureComplete(world, pos);
    }

    @Override
    protected boolean shouldRefresh(ServerWorld world, BlockPos pos) {
        if (this.getStructure() == null) return false;

        return super.shouldRefresh(world, pos);
    }

    @Override
    public void onLoseFluid() {
        if (this.system() == null) return;

        super.onLoseFluid();
    }

    @Override
    public void onBroken(World world, BlockPos pos) {
        super.onBroken(world, pos);

        if (world.isClient() || this.idSource == null || this.idSource.isEmpty()) return;
        ItemStack stack = this.idSource.copyAndEmpty();

        if (this.isLinked() && this.tardis().get().interiorChanging().addRestorationStack(stack)) return;

        StackUtil.spawn(world, pos, stack);
    }

    @Override
    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);

        if (this.idSource != null && !this.idSource.isEmpty()) {
            nbt.put("SourceStack", this.idSource.encode(registryLookup));
        }
    }

    @Override
    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);

        if (nbt.contains("SourceStack")) {
            this.idSource = ItemStack.fromNbtOrEmpty(registryLookup, nbt.getCompound("SourceStack"));
        }
    }

    /**
     * @return the source stack that was used to set the id
     */
    public Optional<ItemStack> getSourceStack() {
        return Optional.ofNullable(this.idSource);
    }
}
