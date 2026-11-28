package com.reelsedition.content.machine;

import com.hbm.api.energymk2.EnergyHandler;
import com.hbm.api.fluidmk2.FluidFlushOutputs;
import com.hbm.api.fluidmk2.FluidTankHandler;
import com.hbm.api.fluidmk2.FlushFaces;
import com.hbm.api.fluidmk2.FlushLanes;
import com.hbm.blockentity.MachineBlockEntity;
import com.hbm.explosion.MiniNukeExplosion;
import com.hbm.inventory.fluid.NTMFluids;
import com.hbm.inventory.fluid.tank.FluidTankNTM;
import com.hbm.packet.SyncUnitSchema;
import io.netty.buffer.ByteBuf;
import net.minecraft.server.level.ServerLevel;
import com.reelsedition.ReelsBlocks;
import com.reelsedition.ReelsItems;
import com.reelsedition.platform.ReelsNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class FentReactorBlockEntity extends MachineBlockEntity
        implements EnergyHandler, SyncUnitSchema, FluidTankHandler {

    public static final long MAX_POWER = 50_000_000L;
    public static final int MAX_BURN_TIME = 200;
    public static final long MIN_FUEL_HE = 500_000_000L;
    public static final long MAX_FUEL_HE = 5_000_000_000L;
    public static final int SLOT_FUEL = 0;

    public static final int COOLANT_TANK = 24_000;
    public static final int COOLANT_PER_TICK = 100;
    public static final int HOT_COOLANT_PER_TICK = 30;

    public long power;
    public int burnTime;
    public long fuelEnergy;

    public final FluidTankNTM coolant = new FluidTankNTM(NTMFluids.COOLANT, COOLANT_TANK);
    public final FluidTankNTM hotCoolant = new FluidTankNTM(NTMFluids.COOLANT_HOT, COOLANT_TANK);
    private final FluidTankNTM[] receiving = {coolant};
    private final FluidTankNTM[] sending = {hotCoolant};
    private final FluidFlushOutputs flush = new FluidFlushOutputs();

    public long hePerSecond;

    public long avgHePerSecond;
    public int lastSyncedBurn;

    public int syncedFuel;
    private int lastSyncedFuel;
    private int syncCooldown;
    private boolean lastBurning;

    public FentReactorBlockEntity(BlockPos pos, BlockState state) {
        super(ReelsBlocks.FENT_REACTOR_BE.get(), pos, state, 1);
        coolant.bindOwner(this);
        hotCoolant.bindOwner(this);
    }

    @Override
    public void tickServer() {

        if (level == null || level.isClientSide()) return;

        boolean changed = false;
        boolean hasFent = hasFentInside();

        if (hasFent && coolant.getFill() <= 0) {
            meltdown();
            return;
        }
        if (hasFent) {
            int taken = Math.min(COOLANT_PER_TICK, coolant.getFill());
            coolant.setFill(coolant.getFill() - taken);
            int yield = taken * HOT_COOLANT_PER_TICK / COOLANT_PER_TICK;
            int room = hotCoolant.getMaxFill() - hotCoolant.getFill();
            hotCoolant.setFill(hotCoolant.getFill() + Math.min(yield, room));
            flush.provide((ServerLevel) level, this);
            changed = true;
        }

        if (burnTime <= 0) {
            ItemStack fuel = inventory.get(SLOT_FUEL);
            if (fuel.is(ReelsItems.FENT_POWDER.get())) {
                fuel.shrink(1);
                burnTime = MAX_BURN_TIME;
                fuelEnergy =
                        MIN_FUEL_HE
                                + (long) (level.getRandom().nextDouble() * (MAX_FUEL_HE - MIN_FUEL_HE));
                avgHePerSecond = (fuelEnergy / MAX_BURN_TIME) * 20;
                changed = true;
            }
        }
        if (burnTime > 0 && fuelEnergy > 0) {
            long perTick = fuelEnergy / burnTime;
            if (burnTime == 1) perTick = fuelEnergy;
            long room = MAX_POWER - power;
            long actual = Math.min(perTick, room);
            fuelEnergy -= perTick;
            power += actual;
            burnTime--;
            changed = true;
        }
        hePerSecond = burnTime > 0 ? avgHePerSecond : 0;
        syncedFuel = inventory.get(SLOT_FUEL).getCount();
        if (burnTime != lastSyncedBurn || syncedFuel != lastSyncedFuel) {
            lastSyncedBurn = burnTime;
            lastSyncedFuel = syncedFuel;
            syncCooldown = 0;
        }

        boolean burning = burnTime > 0;
        if (burning != lastBurning) {
            lastBurning = burning;
            if (level instanceof ServerLevel server)
                ReelsNetwork.sendReactorSound(
                        server,
                        server.getChunk(worldPosition).getPos(),
                        new ReactorSoundPayload(worldPosition, burning));
        }
        if (--syncCooldown <= 0) {
            syncCooldown = 10;
            syncUnitsChanged(3, 1 | (1L << 4) | (1L << 5));
            networkPackNT(15);
        }
        if (changed) setChanged();
    }

    private boolean hasFentInside() {
        if (burnTime > 0 || fuelEnergy > 0) return true;
        ItemStack fuel = inventory.get(SLOT_FUEL);
        return !fuel.isEmpty() && fuel.is(ReelsItems.FENT_POWDER.get());
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && level.isClientSide()) {
            com.reelsedition.client.ReelsClientRuntime.stopReactorSound(worldPosition);
        }
    }

    @Override
    public long syncUnitMask() {
        return 1L | (1L << 4) | (1L << 5);
    }

    @Override
    public void writeSyncUnit(int unit, ByteBuf output) {
        switch (unit) {
            case 4 -> coolant.packetSerialize(output);
            case 5 -> hotCoolant.packetSerialize(output);
            default -> {
                output.writeLong(hePerSecond);
                output.writeInt(burnTime);
                output.writeInt(inventory.get(SLOT_FUEL).getCount());
            }
        }
    }

    @Override
    public void readSyncUnit(int unit, ByteBuf input) {
        if (unit == 4) {
            coolant.packetDeserialize(input);
            return;
        }
        if (unit == 5) {
            hotCoolant.packetDeserialize(input);
            return;
        }
        long rate = input.readLong();
        int burn = input.readInt();
        int fuel = input.readInt();
        if (level != null && level.isClientSide()) {
            hePerSecond = rate;
            burnTime = burn;
            syncedFuel = fuel;
        }
    }

    @Override
    public FluidTankNTM[] getReceivingTanks() {
        return receiving;
    }

    @Override
    public FluidTankNTM[] getSendingTanks() {
        return sending;
    }

    @Override
    public void declareFlush(FlushLanes out) {
        out.add(hotCoolant, FlushFaces.activePlane());
    }

    @Override
    public int tankCount() {
        return 2;
    }

    @Override
    public FluidTankNTM tank(int index) {
        if (index < 0 || index > 1) throw new IndexOutOfBoundsException(index);
        return index == 0 ? coolant : hotCoolant;
    }

    private void meltdown() {
        MiniNukeExplosion.MEDIUM.detonate(
                level,
                getBlockPos().getX() + 0.5,
                getBlockPos().getY() + 0.5,
                getBlockPos().getZ() + 0.5);
    }

    @Override
    public long getPower() {
        return power;
    }

    @Override
    public void setPower(long stored) {
        this.power = Math.max(0, Math.min(MAX_POWER, stored));
    }

    @Override
    public long getMaxPower() {
        return MAX_POWER;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.is(ReelsItems.FENT_POWDER.get());
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return new int[] {SLOT_FUEL};
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return false;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.reelsedition.fent_reactor");
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        power = input.getLongOr("power", power);
        burnTime = input.getIntOr("burn", burnTime);
        fuelEnergy = input.getLongOr("fuel", fuelEnergy);
        input.child("coolant").ifPresent(coolant::deserialize);
        input.child("hot_coolant").ifPresent(hotCoolant::deserialize);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putLong("power", power);
        output.putInt("burn", burnTime);
        output.putLong("fuel", fuelEnergy);
        coolant.serialize(output.child("coolant"));
        hotCoolant.serialize(output.child("hot_coolant"));
    }
}
