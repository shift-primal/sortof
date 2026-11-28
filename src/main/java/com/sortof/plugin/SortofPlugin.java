package com.sortof.plugin;

import com.google.gson.Gson;
import com.google.inject.Provides;
import com.sortof.core.LayoutConfig;
import com.sortof.core.LayoutEngine;
import com.sortof.core.MovePlanner;
import com.sortof.core.Presets;
import com.sortof.core.Step;
import com.sortof.core.TargetLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.ItemManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Sortof",
	description = "Sorts the bank you already have into a clean layout, with step-by-step drag guidance",
	tags = {"bank", "sort", "organize", "layout", "tabs"}
)
public class SortofPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private SortofConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private GuideOverlay overlay;

	@Inject
	private SortSession session;

	@Inject
	private BankReader reader;

	@Inject
	private Gson gson;

	@Inject
	private ItemManager itemManager;

	private SortofPanel panel;
	private NavigationButton navButton;
	private boolean running;
	private Set<Integer> layoutIds = new HashSet<>();

	@Provides
	SortofConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(SortofConfig.class);
	}

	@Override
	protected void startUp()
	{
		panel = new SortofPanel(itemManager,
			() -> clientThread.invoke(this::previewOnly),
			() -> clientThread.invoke(this::startSort),
			() -> clientThread.invoke(this::stopSort));
		navButton = NavigationButton.builder()
			.tooltip("Sortof")
			.icon(icon())
			.priority(7)
			.panel(panel)
			.build();
		clientToolbar.addNavigation(navButton);
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		clientToolbar.removeNavigation(navButton);
		running = false;
		session.step = null;
	}

	private LayoutConfig layoutConfig()
	{
		SortofConfig.Preset p = config.preset();
		if (p == SortofConfig.Preset.CUSTOM)
		{
			String json = config.customLayout();
			if (json != null && !json.isEmpty())
			{
				try
				{
					return gson.fromJson(json, LayoutConfig.class);
				}
				catch (RuntimeException e)
				{
					log.warn("Invalid custom layout, using default", e);
				}
			}
			p = SortofConfig.Preset.CLASSIC;
		}
		return Presets.load(gson, p.id);
	}

	private void startSort()
	{
		BankReader.Snapshot snap = reader.read();
		if (snap == null)
		{
			ui("Open your bank first.", 0, false, null);
			return;
		}
		running = true;
		rebuildTarget(snap);
		session.initialEstimate = Math.max(1, planner().estimateRemaining(snap.state, session.target));
		update(snap);
	}

	/** Compute and show the target layout without starting the guide. */
	private void previewOnly()
	{
		BankReader.Snapshot snap = reader.read();
		if (snap == null)
		{
			ui("Open your bank first.", 0, running, null);
			return;
		}
		rebuildTarget(snap);
		int steps = planner().estimateRemaining(snap.state, session.target);
		ui("Preview: about " + steps + " drags to reach this layout. Press Sort to start.", 0, running, session.target);
	}

	private void stopSort()
	{
		running = false;
		session.step = null;
		ui("Stopped. Press Sort to resume; progress picks up from the bank as it is.", 0, false, session.target);
	}

	private MovePlanner planner()
	{
		return new MovePlanner(config.keepPlaceholders());
	}

	private void rebuildTarget(BankReader.Snapshot snap)
	{
		LayoutEngine.Options o = new LayoutEngine.Options();
		o.keepPlaceholders = config.keepPlaceholders();
		o.reserveSlots = config.reserveSlots();
		TargetLayout target = new LayoutEngine(o).build(layoutConfig(), snap.items);
		session.rememberNames(snap.items);
		session.target = target;
		layoutIds = new HashSet<>(snap.state.ids);
	}

	private void update(BankReader.Snapshot snap)
	{
		if (!running)
		{
			return;
		}
		// New or removed stacks (deposits, withdrawals): re-plan around them.
		if (!new HashSet<>(snap.state.ids).equals(layoutIds))
		{
			rebuildTarget(snap);
		}
		MovePlanner planner = planner();
		session.state = snap.state;
		session.step = planner.next(snap.state, session.target);
		session.remaining = session.step.type == Step.Type.DONE ? 0 : planner.estimateRemaining(snap.state, session.target);
		boolean done = session.step.type == Step.Type.DONE;
		ui(session.describe(), session.progressPercent(), !done, session.target);
		if (done)
		{
			running = false;
		}
	}

	private TargetLayout shownPreview;

	private void ui(String text, int pct, boolean isRunning, TargetLayout preview)
	{
		// Only rebuild the icon grid when the layout itself changed, not on every drag.
		boolean refresh = preview != shownPreview;
		shownPreview = preview;
		SwingUtilities.invokeLater(() ->
		{
			panel.setStatus(text, pct, isRunning);
			if (refresh)
			{
				panel.setPreview(preview);
			}
		});
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged e)
	{
		if (e.getContainerId() == InventoryID.BANK && running)
		{
			BankReader.Snapshot snap = reader.read();
			if (snap != null)
			{
				update(snap);
			}
		}
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged e)
	{
		// Tab sizes and insert/swap mode are varbits; re-plan when they move.
		if (running && BankReader.isBankVarbit(e.getVarbitId()))
		{
			BankReader.Snapshot snap = reader.read();
			if (snap != null)
			{
				update(snap);
			}
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged e)
	{
		if (SortofConfig.GROUP.equals(e.getGroup()) && running)
		{
			clientThread.invoke(this::startSort);
		}
	}

	private static BufferedImage icon()
	{
		BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		Color[] c = {new Color(0, 200, 255), new Color(60, 220, 60), new Color(255, 200, 0)};
		for (int row = 0; row < 3; row++)
		{
			g.setColor(c[row]);
			g.fillRect(1, 2 + row * 5, 4 + row * 5, 3);
		}
		g.dispose();
		return img;
	}
}
