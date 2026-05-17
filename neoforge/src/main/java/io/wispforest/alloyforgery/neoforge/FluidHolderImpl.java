package io.wispforest.alloyforgery.neoforge;

import io.wispforest.alloyforgery.utils.FluidStorage;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class FluidHolderImpl implements IFluidHandler, FluidStorage {
    private static final int CAPACITY = FluidType.BUCKET_VOLUME + 1;
    private static final long DROPLETS_PER_MB = 81L;

    private final Runnable onChange;
    private int amount;

    public FluidHolderImpl(Runnable onChange) {
        this.onChange = onChange;
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return this.amount <= 0 ? FluidStack.EMPTY : new FluidStack(Fluids.LAVA, this.amount);
    }

    @Override
    public int getTankCapacity(int tank) {
        return CAPACITY;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return stack.is(Fluids.LAVA);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!isFluidValid(0, resource)) return 0;

        var inserted = Math.min(resource.getAmount(), CAPACITY - this.amount);
        if (inserted > 0 && action.execute()) {
            this.amount += inserted;
            this.onChange.run();
        }

        return inserted;
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return FluidStack.EMPTY;
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        this.amount = nbt.getInt("Amount");
    }

    @Override
    public void writeNbt(NbtCompound nbt) {
        nbt.putInt("Amount", this.amount);
    }

    @Override
    public float fullnessAmount() {
        return this.amount / (float) FluidType.BUCKET_VOLUME;
    }

    @Override
    public long getFluidAmountInDroplets() {
        return this.amount * DROPLETS_PER_MB;
    }

    @Override
    public long setFluidAmountInDroplets(long amount) {
        var mb = (int) Math.min(CAPACITY, amount / DROPLETS_PER_MB);
        var spilled = amount - (mb * DROPLETS_PER_MB);

        this.amount = mb;
        this.onChange.run();

        return Math.max(0, spilled);
    }
}
