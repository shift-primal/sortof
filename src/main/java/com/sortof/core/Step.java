package com.sortof.core;

/** One thing for the player to do. The overlay highlights {@link #itemId} and the target. */
public final class Step
{
	public enum Type
	{
		/** Bank settings > "Release all placeholders". */
		RELEASE_PLACEHOLDERS,
		/** Drag the item onto the "new tab" (+) button. */
		NEW_TAB,
		/** Drag the item onto tab {@link #tab}'s button. */
		MOVE_TO_TAB,
		/** Drag the item onto the main (infinity) tab button. */
		MOVE_TO_MAIN,
		/** Insert mode: drag the item onto slot {@link #index} of tab {@link #tab}. */
		INSERT,
		/** Swap mode: drag the item onto {@link #otherItemId}. */
		SWAP,
		DONE
	}

	public final Type type;
	public final int itemId;
	public final int tab;
	public final int index;
	public final int otherItemId;

	private Step(Type type, int itemId, int tab, int index, int otherItemId)
	{
		this.type = type;
		this.itemId = itemId;
		this.tab = tab;
		this.index = index;
		this.otherItemId = otherItemId;
	}

	public static Step releasePlaceholders()
	{
		return new Step(Type.RELEASE_PLACEHOLDERS, -1, -1, -1, -1);
	}

	public static Step newTab(int itemId, int tab)
	{
		return new Step(Type.NEW_TAB, itemId, tab, -1, -1);
	}

	public static Step moveToTab(int itemId, int tab)
	{
		return new Step(Type.MOVE_TO_TAB, itemId, tab, -1, -1);
	}

	public static Step moveToMain(int itemId)
	{
		return new Step(Type.MOVE_TO_MAIN, itemId, 0, -1, -1);
	}

	public static Step insert(int itemId, int tab, int index)
	{
		return new Step(Type.INSERT, itemId, tab, index, -1);
	}

	public static Step swap(int itemId, int tab, int otherItemId)
	{
		return new Step(Type.SWAP, itemId, tab, -1, otherItemId);
	}

	public static Step done()
	{
		return new Step(Type.DONE, -1, -1, -1, -1);
	}

	@Override
	public String toString()
	{
		return type + "(item=" + itemId + ", tab=" + tab + ", index=" + index + ", other=" + otherItemId + ")";
	}
}
