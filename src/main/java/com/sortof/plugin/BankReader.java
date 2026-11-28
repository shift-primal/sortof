package com.sortof.plugin;

import com.sortof.core.BankState;
import com.sortof.core.EquipSlot;
import com.sortof.core.ItemInfo;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemComposition;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.ItemEquipmentStats;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.ItemStats;

/** Reads the bank into core types. Must run on the client thread. */
@Singleton
class BankReader
{
	private static final int[] TAB_VARBITS = {
		VarbitID.BANK_TAB_1, VarbitID.BANK_TAB_2, VarbitID.BANK_TAB_3, VarbitID.BANK_TAB_4, VarbitID.BANK_TAB_5,
		VarbitID.BANK_TAB_6, VarbitID.BANK_TAB_7, VarbitID.BANK_TAB_8, VarbitID.BANK_TAB_9,
	};

	@Inject
	private Client client;

	@Inject
	private ItemManager itemManager;

	static final class Snapshot
	{
		final BankState state;
		final List<ItemInfo> items;

		Snapshot(BankState state, List<ItemInfo> items)
		{
			this.state = state;
			this.items = items;
		}
	}

	/** True for varbits that change the bank layout (tab sizes, insert/swap mode). */
	static boolean isBankVarbit(int varbitId)
	{
		if (varbitId == VarbitID.BANK_INSERTMODE)
		{
			return true;
		}
		for (int v : TAB_VARBITS)
		{
			if (v == varbitId)
			{
				return true;
			}
		}
		return false;
	}

	/** Null when the bank hasn't been opened this session. */
	Snapshot read()
	{
		ItemContainer bank = client.getItemContainer(InventoryID.BANK);
		if (bank == null)
		{
			return null;
		}
		List<Integer> ids = new ArrayList<>();
		List<ItemInfo> infos = new ArrayList<>();
		Set<Integer> placeholders = new HashSet<>();
		for (Item item : bank.getItems())
		{
			if (item.getId() <= 0)
			{
				continue;
			}
			ids.add(item.getId());
			ItemInfo info = info(item);
			infos.add(info);
			if (info.placeholder)
			{
				placeholders.add(item.getId());
			}
		}
		int[] counts = new int[10];
		for (int t = 0; t < 9; t++)
		{
			counts[t + 1] = client.getVarbitValue(TAB_VARBITS[t]);
		}
		boolean insert = client.getVarbitValue(VarbitID.BANK_INSERTMODE) == 1;
		return new Snapshot(new BankState(ids, counts, placeholders, insert), infos);
	}

	private ItemInfo info(Item item)
	{
		ItemComposition comp = itemManager.getItemComposition(item.getId());
		boolean placeholder = comp.getPlaceholderTemplateId() != -1;
		int realId = placeholder ? comp.getPlaceholderId() : item.getId();
		ItemComposition real = placeholder ? itemManager.getItemComposition(realId) : comp;

		EquipSlot slot = null;
		ItemInfo.Bonuses bonuses = null;
		ItemStats stats = itemManager.getItemStats(realId);
		if (stats != null && stats.isEquipable() && stats.getEquipment() != null)
		{
			ItemEquipmentStats e = stats.getEquipment();
			slot = EquipSlot.fromRuneLiteIndex(e.getSlot());
			bonuses = new ItemInfo.Bonuses(e.getAstab(), e.getAslash(), e.getAcrush(), e.getAmagic(), e.getArange(),
				e.getDstab(), e.getDslash(), e.getDcrush(), e.getDmagic(), e.getDrange(),
				e.getStr(), e.getRstr(), Math.round(e.getMdmg()), e.getPrayer());
		}
		return new ItemInfo(item.getId(), real.getName(), item.getQuantity(), placeholder, real.isTradeable(),
			itemManager.getItemPrice(realId), slot, bonuses);
	}
}
