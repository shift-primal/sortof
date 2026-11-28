package com.sortof.plugin;

import com.sortof.core.BankState;
import com.sortof.core.Step;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

/** Highlights the item to drag (cyan) and where to drop it (green), with an arrow and the step text. */
class GuideOverlay extends Overlay
{
	private static final Color SOURCE = new Color(0, 220, 255);
	private static final Color TARGET = new Color(60, 255, 60);
	private static final Color TEXT_BG = new Color(0, 0, 0, 180);

	private final Client client;
	private final SortSession session;

	@Inject
	GuideOverlay(Client client, SortSession session)
	{
		this.client = client;
		this.session = session;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		Step step = session.step;
		BankState state = session.state;
		Widget items = client.getWidget(InterfaceID.Bankmain.ITEMS);
		if (step == null || state == null || items == null || items.isHidden())
		{
			return null;
		}

		Rectangle src = step.itemId > 0 ? itemBounds(items, state.containerIndex(step.itemId)) : null;
		Rectangle dst = null;
		switch (step.type)
		{
			case INSERT:
				dst = itemBounds(items, state.containerIndex(step.tab, step.index));
				break;
			case SWAP:
				dst = itemBounds(items, state.containerIndex(step.otherItemId));
				break;
			case MOVE_TO_TAB:
				dst = tabBounds(step.tab);
				break;
			case MOVE_TO_MAIN:
				dst = tabBounds(0);
				break;
			case NEW_TAB:
				dst = tabBounds(state.tabCount() + 1);
				break;
			default:
				break;
		}

		g.setStroke(new BasicStroke(2));
		if (src != null)
		{
			box(g, src, SOURCE);
		}
		if (dst != null)
		{
			box(g, dst, TARGET);
		}
		if (src != null && dst != null)
		{
			g.setColor(TARGET);
			g.drawLine((int) src.getCenterX(), (int) src.getCenterY(), (int) dst.getCenterX(), (int) dst.getCenterY());
		}

		Rectangle bankArea = items.getBounds();
		String text = "Sortof " + session.progressPercent() + "%: " + session.describe();
		FontMetrics fm = g.getFontMetrics();
		int w = Math.min(bankArea.width, fm.stringWidth(text) + 10);
		int x = bankArea.x;
		int y = bankArea.y - fm.getHeight() - 6;
		g.setColor(TEXT_BG);
		g.fillRect(x, y, w, fm.getHeight() + 4);
		g.setColor(Color.WHITE);
		g.setClip(x, y, w, fm.getHeight() + 4);
		g.drawString(text, x + 5, y + fm.getAscent() + 2);
		g.setClip(null);
		return null;
	}

	private static void box(Graphics2D g, Rectangle r, Color c)
	{
		g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 60));
		g.fill(r);
		g.setColor(c);
		g.draw(r);
	}

	/** Bank item widgets are indexed by container slot; hidden when in another tab or scrolled away. */
	private static Rectangle itemBounds(Widget items, int containerIndex)
	{
		if (containerIndex < 0)
		{
			return null;
		}
		Widget child = items.getChild(containerIndex);
		if (child == null || child.isHidden())
		{
			return null;
		}
		Rectangle r = child.getBounds();
		Rectangle view = items.getBounds();
		return view.intersects(r) ? r : null;
	}

	/**
	 * Tab buttons, left to right: main tab, tab 1..n, then the new-tab slot. Found by position among
	 * the visible children with a "View" action, which avoids hard-coding child indices.
	 * TODO verify against the live client and replace with fixed indices if they're stable.
	 */
	private Rectangle tabBounds(int tab)
	{
		Widget tabs = client.getWidget(InterfaceID.Bankmain.TABS);
		if (tabs == null || tabs.isHidden())
		{
			return null;
		}
		List<Widget> buttons = new ArrayList<>();
		Widget[] children = tabs.getDynamicChildren();
		if (children == null)
		{
			return null;
		}
		for (Widget w : children)
		{
			if (w == null || w.isHidden() || w.getActions() == null)
			{
				continue;
			}
			for (String a : w.getActions())
			{
				if (a != null && (a.startsWith("View") || a.startsWith("New")))
				{
					buttons.add(w);
					break;
				}
			}
		}
		buttons.sort(Comparator.comparingInt(w -> w.getCanvasLocation() == null ? 0 : w.getCanvasLocation().getX()));
		if (tab < buttons.size())
		{
			return buttons.get(tab).getBounds();
		}
		// New-tab slot: one tab-width right of the last tab button.
		if (!buttons.isEmpty() && tab == buttons.size())
		{
			Rectangle last = buttons.get(buttons.size() - 1).getBounds();
			Point p = new Point(last.x + last.width + 2, last.y);
			return new Rectangle(p.x, p.y, last.width, last.height);
		}
		return null;
	}
}
