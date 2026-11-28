package com.sortof.plugin;

import com.sortof.core.TargetLayout;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

/** Side panel: Sort / Stop, progress, current instruction and a text preview of the target tabs. */
class SortofPanel extends PluginPanel
{
	private final JButton sort = new JButton("Sort");
	private final JButton stop = new JButton("Stop");
	private final JProgressBar progress = new JProgressBar(0, 100);
	private final JLabel status = new JLabel();
	private final JTextArea preview = new JTextArea();

	SortofPanel(Runnable onSort, Runnable onStop)
	{
		setLayout(new BorderLayout(0, 8));
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

		JPanel top = new JPanel(new GridLayout(0, 1, 0, 6));
		JPanel buttons = new JPanel(new GridLayout(1, 2, 6, 0));
		buttons.add(sort);
		buttons.add(stop);
		top.add(buttons);
		progress.setStringPainted(true);
		top.add(progress);
		top.add(status);
		add(top, BorderLayout.NORTH);

		preview.setEditable(false);
		preview.setLineWrap(true);
		preview.setWrapStyleWord(true);
		preview.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		preview.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		add(preview, BorderLayout.CENTER);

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

	/** Call on the Swing thread. */
	void setPreview(TargetLayout layout)
	{
		if (layout == null)
		{
			preview.setText("");
			return;
		}
		StringBuilder sb = new StringBuilder("Preview\n\n");
		for (int t = 0; t < layout.tabs.size(); t++)
		{
			TargetLayout.Tab tab = layout.tabs.get(t);
			sb.append(t == 0 ? "∞ " : t + ". ").append(tab.name).append(" (").append(tab.items.size()).append(")\n");
			int shown = 0;
			for (int i = 0; i < tab.items.size() && shown < 6; i++, shown++)
			{
				sb.append("   ").append(tab.items.get(i).name).append('\n');
			}
			if (tab.items.size() > shown)
			{
				sb.append("   …\n");
			}
			for (String r : tab.reserved)
			{
				sb.append("   (reserved) ").append(r).append('\n');
			}
		}
		preview.setText(sb.toString());
		preview.setCaretPosition(0);
	}

	private static String escape(String s)
	{
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
