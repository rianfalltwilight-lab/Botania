/*
 * This class is distributed as part of the Botania Mod.
 * Get the Source Code in github:
 * https://github.com/Vazkii/Botania
 *
 * Botania is Open Source and distributed under the
 * Botania License: http://botaniamod.net/license.php
 */
package vazkii.botania.common.block.mana;

import it.unimi.dsi.fastutil.objects.Object2IntMap;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

import org.jetbrains.annotations.Nullable;

import vazkii.botania.api.state.BotaniaStateProperties;
import vazkii.botania.common.block.BotaniaBlock;
import vazkii.botania.common.block.block_entity.BotaniaBlockEntities;
import vazkii.botania.common.block.block_entity.ManaEnchanterBlockEntity;
import vazkii.botania.common.item.WandOfTheForestItem;
import vazkii.botania.xplat.OverpoweredConfig;

public class ManaEnchanterBlock extends BotaniaBlock implements EntityBlock {

	public ManaEnchanterBlock(Properties builder) {
		super(builder);
		registerDefaultState(defaultBlockState().setValue(BotaniaStateProperties.ENCHANTER_DIRECTION, Direction.Axis.X));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BotaniaStateProperties.ENCHANTER_DIRECTION);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ManaEnchanterBlockEntity(pos, state);
	}

	@Nullable
	@Override
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, BotaniaBlockEntities.MANA_ENCHANTER, ManaEnchanterBlockEntity::commonTick);
	}

	@Override
	protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
		if (!(world.getBlockEntity(pos) instanceof ManaEnchanterBlockEntity enchanter)
				|| !stack.isEmpty() && stack.getItem() instanceof WandOfTheForestItem) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		boolean stackEnchantable = !stack.isEmpty()
				&& !stack.is(Items.BOOK)
				&& stack.isEnchantable()
				&& stack.getCount() == 1;
		// Overpowered: books can be enchanted, one taken from a stack at a time
		boolean book = OverpoweredConfig.get().enchantBooks() && stack.is(Items.BOOK);

		if (enchanter.itemToEnchant.isEmpty()) {
			if (book) {
				enchanter.itemToEnchant = stack.copyWithCount(1);
				stack.consume(1, player);
				enchanter.sync();
			} else if (stackEnchantable) {
				enchanter.itemToEnchant = stack.copy();
				player.setItemInHand(hand, ItemStack.EMPTY);
				enchanter.sync();
			} else {
				return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
			}
		} else if (enchanter.stage == ManaEnchanterBlockEntity.State.IDLE) {
			player.getInventory().placeItemBackInInventory(enchanter.itemToEnchant.copy());
			enchanter.itemToEnchant = ItemStack.EMPTY;
			enchanter.sync();
		}

		return ItemInteractionResult.sidedSuccess(world.isClientSide());
	}

	/**
	 * Overpowered: drops the enchantments of the item in the enchanter as separate enchanted books. An enchanted book
	 * keeps its first enchantment; any other item loses all of them.
	 */
	private static void splitEnchantments(Level world, BlockPos pos, ManaEnchanterBlockEntity enchanter) {
		ItemStack item = enchanter.itemToEnchant;
		ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(item);
		if (enchantments.isEmpty()) {
			return;
		}
		boolean isBook = item.is(Items.ENCHANTED_BOOK);
		boolean first = true;
		for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
			EnchantmentInstance instance = new EnchantmentInstance(entry.getKey(), entry.getIntValue());
			if (first && isBook) {
				ItemEnchantments.Mutable kept = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
				kept.set(instance.enchantment, instance.level);
				item.set(DataComponents.STORED_ENCHANTMENTS, kept.toImmutable());
			} else {
				Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(),
						EnchantedBookItem.createForEnchantment(instance));
			}
			first = false;
		}
		if (!isBook) {
			item.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
		}
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
		if (!state.is(newState.getBlock())) {

			if (world.getBlockEntity(pos) instanceof ManaEnchanterBlockEntity enchanter
					&& !enchanter.itemToEnchant.isEmpty()) {
				if (OverpoweredConfig.get().doFinalEnchantmentSplit()) {
					splitEnchantments(world, pos, enchanter);
				}
				Containers.dropItemStack(world, pos.getX(), pos.getY(), pos.getZ(), enchanter.itemToEnchant);
			}

			super.onRemove(state, world, pos, newState, isMoving);
		}
	}
}
