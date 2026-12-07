/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 *
 * The mana pylon pump is ported from Botania Overpowered by YukkuriC
 * (https://github.com/YukkuriC/BotaniaOverpowered), MIT License, see ALTERNATE_LICENSES.txt.
 */
package vazkii.botania.common.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.block.Bound;
import vazkii.botania.api.block.WandBindable;
import vazkii.botania.api.mana.ManaReceiver;
import vazkii.botania.client.fx.WispParticleData;
import vazkii.botania.common.block.GaiaPylonBlock;
import vazkii.botania.common.block.NaturaPylonBlock;
import vazkii.botania.common.helper.MathHelper;
import vazkii.botania.xplat.OverpoweredConfig;

import java.util.Objects;

public class PylonBlockEntity extends BlockEntity implements WandBindable, Bound {
	private static final String TAG_PUMP_TARGET = "pumpTarget";
	/** How often the pump looks again for the receiver below it. */
	private static final int SOURCE_REFRESH_INTERVAL = 20;

	public boolean activated;
	@Nullable
	public BlockPos centerPos;

	/**
	 * Overpowered (mana pylon pump): a pylon standing on a mana receiver, directly or on top of other pylons, and
	 * bound with the wand to another receiver moves mana from the one below to the bound one.
	 */
	@Nullable
	private BlockPos pumpTarget;
	@Nullable
	private BlockPos cachedSourcePos;
	private int pumpTicks;

	public PylonBlockEntity(BlockPos pos, BlockState state) {
		super(BotaniaBlockEntities.MANA_PYLON, pos, state);
	}

	// Wand binding

	@Override
	public boolean canSelect(Player player, ItemStack wand, Direction side) {
		return OverpoweredConfig.get().enablesManaPylonPump();
	}

	@Override
	public boolean bindTo(Player player, ItemStack wand, BlockPos pos, Direction side) {
		if (!OverpoweredConfig.get().enablesManaPylonPump()) {
			return false;
		}
		BlockPos newTarget = isValidPumpTarget(pos) && !getBlockPos().below().equals(pos) ? pos.immutable() : null;
		if (!Objects.equals(newTarget, pumpTarget)) {
			pumpTarget = newTarget;
			setChanged();
			if (level != null && !level.isClientSide()) {
				level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		return true;
	}

	@Nullable
	@Override
	public BlockPos getBinding() {
		return OverpoweredConfig.get().enablesManaPylonPump() ? pumpTarget : null;
	}

	private boolean isValidPumpTarget(BlockPos pos) {
		if (level == null || !level.isLoaded(pos)) {
			return false;
		}
		long maxDist = OverpoweredConfig.get().pylonPumpMaxRange();
		return MathHelper.distSqr(getBlockPos(), pos) <= maxDist * maxDist && findReceiver(pos) != null;
	}

	@Nullable
	private ManaReceiver findReceiver(@Nullable BlockPos pos) {
		if (pos == null || level == null || !level.isLoaded(pos)) {
			return null;
		}
		return ManaReceiver.LOOKUP.find(level, pos, null);
	}

	/** The receiver below this pylon, also through a tower of pylons; looked up again every second. */
	@Nullable
	private ManaReceiver findSource() {
		if (cachedSourcePos == null || pumpTicks % SOURCE_REFRESH_INTERVAL == 0) {
			cachedSourcePos = null;
			BlockPos.MutableBlockPos ptr = getBlockPos().below().mutable();
			while (level.isInWorldBounds(ptr)) {
				if (level.getBlockEntity(ptr) instanceof PylonBlockEntity) {
					ptr.move(Direction.DOWN);
					continue;
				}
				ManaReceiver receiver = findReceiver(ptr);
				if (receiver != null) {
					cachedSourcePos = ptr.immutable();
				}
				return receiver;
			}
			return null;
		}
		return findReceiver(cachedSourcePos);
	}

	public static void pumpTick(Level level, BlockPos pos, BlockState state, PylonBlockEntity self) {
		self.pumpTicks++;
		OverpoweredConfig.Access config = OverpoweredConfig.get();
		if (self.pumpTarget == null || !config.enablesManaPylonPump()) {
			return;
		}
		ManaReceiver target = self.findReceiver(self.pumpTarget);
		if (target == null || target.isFull()) {
			return;
		}
		ManaReceiver source = self.findSource();
		if (source == null || source == target) {
			return;
		}

		int extracted = Math.min(config.pylonPumpSpeed(), source.getCurrentMana());
		int reached = (int) Math.round(extracted * (1 - config.pylonPumpLossRatio()));
		if (reached <= 0) {
			return;
		}

		if (!level.isClientSide()) {
			int before = target.getCurrentMana();
			target.receiveMana(reached);
			int received = target.getCurrentMana() - before;
			if (received != reached) {
				// the target took less: take proportionally less from the source
				extracted = (int) Math.ceil((double) extracted * received / reached);
			}
			if (extracted > 0) {
				source.receiveMana(-extracted);
			}
		} else if (config.enablesPylonPumpFx()) {
			self.spawnPumpParticles(config.pylonPumpFxStrength());
		}
	}

	private void spawnPumpParticles(int strength) {
		float r = 0.5F, g = 0.8F, b = 1F;
		Block block = getBlockState().getBlock();
		if (block instanceof NaturaPylonBlock) {
			r = 0.2F;
			g = 0.9F;
			b = 0.2F;
		} else if (block instanceof GaiaPylonBlock) {
			r = 1F;
			g = 0.5F;
			b = 1F;
		}
		Vec3 start = getBlockPos().getCenter();
		Vec3 end = pumpTarget.getCenter();
		Vec3 dir = end.subtract(start).normalize().scale(0.5);
		start = start.add(dir);
		end = end.subtract(dir);
		for (int i = 0; i < strength; i++) {
			WispParticleData data = WispParticleData.wispNoClip((float) Math.random() / 3F, r, g, b, 0.5F);
			double mid = Math.random();
			double speed = Math.random() * 0.2;
			level.addParticle(data, Mth.lerp(mid, start.x, end.x), Mth.lerp(mid, start.y, end.y),
					Mth.lerp(mid, start.z, end.z), speed * dir.x, speed * dir.y, speed * dir.z);
		}
	}

	// Persistence and client sync of the pump target

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		if (pumpTarget != null) {
			tag.put(TAG_PUMP_TARGET, NbtUtils.writeBlockPos(pumpTarget));
		}
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		pumpTarget = NbtUtils.readBlockPos(tag, TAG_PUMP_TARGET).orElse(null);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		saveAdditional(tag, registries);
		return tag;
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
