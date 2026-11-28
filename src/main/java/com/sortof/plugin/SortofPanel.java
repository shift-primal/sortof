package com.sortof.plugin;

import com.sortof.core.TargetLayout;
import com.sortof.core.ItemInfo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import net.runelite.client.game.ItemManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/** Side panel: Preview / Sort / Stop, progress, current instruction and an icon preview of the target tabs. */
class SortofPanel extends PluginPanel
{
	private static final int ICON_COLS = 6;

	private final ItemManager itemManager;
	private final JButton previewButton = new JButton("Preview");
	private final JButton sort = new JButton("Sort");
	private final JButton stop = new JButton("Stop");
	private final JProgressBar progress = new JProgressBar(0, 100);
	private final JLabel status = new JLabel();
	private final JPanel preview = new JPanel();

	SortofPanel(ItemManager itemManager, Runnable onPreview, Runnable onSort, Runnable onStop)
	{
		this.itemManager = itemManager;
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel top = new JPanel(new GridLayout(0, 1, 0, 6));
		JPanel buttons = new JPanel(new GridLayout(1, 3, 6, 0));
		buttons.add(previewButton);
		buttons.add(sort);
		buttons.add(stop);
		top.add(buttons);
		progress.setStringPainted(true);
		top.add(progress);
		top.add(status);
		add(top, BorderLayout.NORTH);

		preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
		add(preview, BorderLayout.CENTER);

		previewButton.addActionListener(e -> onPreview.run());
		sort.addActionListener(e -> onSort.run());
		stop.addActionListener(e -> onStop.run());
		stop.setEnabled(false);
		setStatus("Open your bank, then press Sort.", 0, false);
	}

	/** Call on the Swing thread. */
	void setStatus(String text, int percent, boolean running)
	{
		status.setText("<html>" + escape(text) + "</html>");
		progress.setValue(percent);
		sort.setText(running ? "Re-sort" : "Sort");
		stop.setEnabled(running);
	}

	/**
	 * Call on the Swing thread. Shows each target tab as an icon grid in its final order. The panel is
	 * narrower than the bank, so it wraps at 6 columns; the order (left-to-right, top-to-bottom) is
	 * the bank's 8-wide order. Reserved items are listed as faded names.
	 */
	void setPreview(TargetLayout layout)
	{
		preview.removeAll();
		if (layout != null)
		{
			for (int t = 0; t < layout.tabs.size(); t++)
			{
				TargetLayout.Tab tab = layout.tabs.get(t);
				JLabel header = new JLabel((t == 0 ? "∞ " : t + ". ") + tab.name + " (" + tab.items.size() + ")");
				header.setFont(FontManager.getRunescapeBoldFont());
				header.setBorder(BorderFactory.createEmptyBorder(8, 0, 4, 0));
				header.setAlignmentX(LEFT_ALIGNMENT);
				preview.add(header);

				JPanel grid = new JPanel(new GridLayout(0, ICON_COLS, 2, 2));
				grid.setBackground(ColorScheme.DARKER_GRAY_COLOR);
				grid.setAlignmentX(LEFT_ALIGNMENT);
				for (ItemInfo item : tab.items)
				{
					JLabel icon = new JLabel();
					icon.setHorizontalAlignment(SwingConstants.CENTER);
					icon.setPreferredSize(new Dimension(36, 32));
					icon.setToolTipText(item.name + (item.quantity > 1 ? " x" + item.quantity : ""));
					itemManager.getImage(item.id, Math.max(1, item.quantity), item.quantity > 1).addTo(icon);
					grid.add(icon);
				}
				int rows = (tab.items.size() + ICON_COLS - 1) / ICON_COLS;
				grid.setMaximumSize(new Dimension(PANEL_WIDTH, Math.max(1, rows) * 34));
				preview.add(grid);

				for (String r : tab.reserved)
				{
					JLabel ghost = new JLabel("reserved: " + r);
					ghost.setForeground(Color.GRAY);
					ghost.setAlignmentX(LEFT_ALIGNMENT);
					preview.add(ghost);
				}
			}
		}
		preview.revalidate();
		preview.repaint();
	}

	private static String escape(String s)
	{
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
