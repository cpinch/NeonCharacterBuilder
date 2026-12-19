package ncb.ui.subpanels;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.loadables.Background;
import ncb.data.loadables.Tool;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundToolsPanel extends JPanel implements ListensForChanges, ActionListener
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Tool> tool;
	private final JLabel label;

	public BackgroundToolsPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;

		setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 10));
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setOpaque(false);
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.TOOLPROFS, this);

		label = UILib.addLabel(this, "Tool Proficiencies: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");

		tool = UILib.getComboBox(new Tool[0], this);
		add(tool);

		updateProperty(PropertyListener.BACKGROUND);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(tool))
			{
				bg.setToolProfsSelected(List.of((Tool) tool.getSelectedItem()));
			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			List<Tool> options = new ArrayList<>();
			for (String opt : bg.getToolOptions())
			{
				options.addAll(Tool.getToolsForOption(opt));
			}
			if (options.size() == 0) // Tools granted instead
			{
				options = bg.getToolProfs();
			}
			tool.removeActionListener(this);
			DefaultComboBoxModel<Tool> model = new DefaultComboBoxModel<>(options.toArray(new Tool[0]));
			tool.setModel(model);

			List<Tool> selectedTools = new ArrayList<>(bg.getToolProfsSelected());
			if (selectedTools.isEmpty())
			{
				tool.setSelectedIndex(0);
			}
			else
			{
				tool.setSelectedItem(selectedTools.get(0));
			}
			tool.addActionListener(this);
		}
	}
}
