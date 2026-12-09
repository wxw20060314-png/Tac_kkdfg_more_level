package com.kkdfg.Tacz_morelevel.entity.companion;

import com.kkdfg.Tacz_morelevel.api.TaczPlayerLikeMob;
import com.kkdfg.Tacz_morelevel.entity.companion.ai.CompanionCombatMainhandArrangeGoal;
import com.kkdfg.Tacz_morelevel.entity.companion.ai.CompanionIdleMainhandArrangeGoal;
import com.kkdfg.Tacz_morelevel.entity.companion.ai.CompanionSitWhenOrderedGoal;
import com.kkdfg.Tacz_morelevel.entity.companion.inventory.CompanionInventory;
import com.kkdfg.Tacz_morelevel.entity.companion.inventory.CompanionInventoryItemHandler;
import com.kkdfg.Tacz_morelevel.entity.companion.menu.CompanionInventoryMenu;
import com.kkdfg.Tacz_morelevel.integration.tacz.TaczGunMobHelper;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.network.NetworkHooks;

/**
 * ???? {@link AbstractFriendEntity} ?????????????????Shift ????
 */
public abstract class AbstractFriendlyCompanionEntity extends AbstractFriendEntity
        implements MenuProvider, TaczPlayerLikeMob {

    private static final EntityDataAccessor<Boolean> DATA_ORDERED_TO_SIT =
            SynchedEntityData.defineId(AbstractFriendlyCompanionEntity.class, EntityDataSerializers.BOOLEAN);

    private final CompanionInventory companionInventory = new CompanionInventory(this);

    /** 方向为 null 时交给 TaCZ 扫整包。构造期能力查询时字段尚未初始化。 */
    @Nullable
    private LazyOptional<IItemHandler> backpackReload =
            LazyOptional.of(() -> new CompanionInventoryItemHandler(this.companionInventory));

    protected AbstractFriendlyCompanionEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    /** 渲染贴图与普通 NPC 共用接口；具体护航转调各自皮肤。 */
    @Override
    public abstract ResourceLocation getSoldierSkinTextureLocation();

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_ORDERED_TO_SIT, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new CompanionSitWhenOrderedGoal(this));
        this.registerCompanionWeaponArrangeGoals();
    }

    /** 子类若整表重写 {@link #registerGoals()}，请调用本方法。 */
    protected void registerCompanionWeaponArrangeGoals() {
        this.goalSelector.addGoal(1, new CompanionCombatMainhandArrangeGoal(this));
        this.goalSelector.addGoal(1, new CompanionIdleMainhandArrangeGoal(this));
    }

    public CompanionInventory getCompanionInventory() {
        return this.companionInventory;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (this.isAlive()
                && side == null
                && cap == ForgeCapabilities.ITEM_HANDLER
                && this.backpackReload != null) {
            return this.backpackReload.cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        if (this.backpackReload != null) {
            this.backpackReload.invalidate();
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        this.backpackReload = LazyOptional.of(() -> new CompanionInventoryItemHandler(this.companionInventory));
    }

    /** TaCZ 不在切枪/拉栓/换弹。 */
    public boolean canOperateWeaponSwap() {
        if (this.level().isClientSide()) {
            return false;
        }
        IGunOperator op = IGunOperator.fromLivingEntity(this);
        return op.getSynDrawCoolDown() == 0L
                && !op.getSynIsBolting()
                && !op.getSynReloadState().getStateType().isReloading();
    }

    public void swapMainAndOffhand() {
        if (this.level().isClientSide()) {
            return;
        }
        ItemStack main = this.getMainHandItem().copy();
        ItemStack off = this.getOffhandItem().copy();
        this.setItemSlot(EquipmentSlot.MAINHAND, off);
        this.setItemSlot(EquipmentSlot.OFFHAND, main);
    }

    public void swapHandWithCompanionInventorySlot(EquipmentSlot hand, int index) {
        CompanionInventory inv = this.companionInventory;
        if (this.level().isClientSide() || index < 0 || index >= inv.getContainerSize()) {
            return;
        }
        ItemStack bag = inv.getItem(index);
        ItemStack held = this.getItemBySlot(hand);
        inv.setItem(index, held.isEmpty() ? ItemStack.EMPTY : held.copy());
        this.setItemSlot(hand, bag);
    }

    /** 仅空格放入（copy）；不叠堆合并。满则 false。 */
    public boolean tryPutIntoCompanionInventoryEmptySlot(ItemStack stack) {
        if (this.level().isClientSide() || stack == null || stack.isEmpty()) {
            return false;
        }
        CompanionInventory inv = this.companionInventory;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).isEmpty()) {
                inv.setItem(i, stack.copy());
                return true;
            }
        }
        return false;
    }

    public void afterCombatMainhandArrange(boolean hadMainGunBefore) {
        if (IGun.mainHandHoldGun(this)) {
            IGunOperator op = IGunOperator.fromLivingEntity(this);
            op.initialData();
            op.draw(this::getMainHandItem);
            TaczGunMobHelper.tickInfiniteMobAmmo(this);
            this.setAggressive(true);
            this.reassessWeaponGoal();
        } else if (hadMainGunBefore) {
            this.reassessWeaponGoal();
        }
    }

    public void afterIdleMainhandArrange() {
        if (this.level().isClientSide()) {
            return;
        }
        IGunOperator op = IGunOperator.fromLivingEntity(this);
        op.aim(false);
        op.cancelReload();
        this.setAggressive(false);
        this.reassessWeaponGoal();
    }

    @Override
    public AbstractContainerMenu createMenu(
            int containerId, net.minecraft.world.entity.player.Inventory playerInventory, Player player) {
        return new CompanionInventoryMenu(containerId, playerInventory, this);
    }

    public void openCompanionInventory(ServerPlayer player) {
        NetworkHooks.openScreen(player, this, buf -> buf.writeVarInt(this.getId()));
    }

    @Override
    public boolean isOrderedToSit() {
        return this.entityData.get(DATA_ORDERED_TO_SIT);
    }

    @Override
    public void setOrderedToSit(boolean orderedToSit) {
        if (this.level().isClientSide()) {
            return;
        }
        this.entityData.set(DATA_ORDERED_TO_SIT, orderedToSit);
        if (orderedToSit) {
            this.setPose(Pose.STANDING);
            this.getNavigation().stop();
            this.setTarget(null);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.level().isClientSide) {
            boolean flag = this.isOwnedBy(player) || this.isTame() || this.isTameItem(stack) && !this.isTame();
            return flag ? InteractionResult.CONSUME : InteractionResult.PASS;
        }
        if (this.isTame()) {
            if (this.isOwnedBy(player)) {
                if (stack.isEmpty()) {
                    if (player.isShiftKeyDown()) {
                        this.setOrderedToSit(!this.isOrderedToSit());
                        this.jumping = false;
                        this.navigation.stop();
                        this.setTarget(null);
                        return InteractionResult.SUCCESS;
                    }
                    if (player instanceof ServerPlayer serverPlayer) {
                        this.openCompanionInventory(serverPlayer);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return super.mobInteract(player, hand);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Sitting", this.isOrderedToSit());
        compound.put("CompanionInventory", this.companionInventory.save());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (!this.level().isClientSide()) {
            this.setOrderedToSit(compound.getBoolean("Sitting"));
        }
        if (compound.contains("CompanionInventory", 10)) {
            this.companionInventory.load(compound.getCompound("CompanionInventory"));
        }
    }
}
