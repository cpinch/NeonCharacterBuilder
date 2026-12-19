package ncb.ui.subpanels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.loadables.Background;
import ncb.data.loadables.Feat;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundFeatPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<String> featNames;
	private final JLabel label;
	private final SelectablePanel desc;

	public BackgroundFeatPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.HOMEWORLD, this);
		PropertyListener.listenForChanges(PropertyListener.SELECTED, this);

		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setLayout(new GridBagLayout());
		setOpaque(false);
		GridBagConstraints c = UILib.getStandardGBC();

		label = UILib.addLabel(this, "Feat: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");
		c.gridx++;
		featNames = UILib.getComboBox(new String[0], this);
		add(featNames, c);
		c.gridx = 0;
		c.gridy++;
		c.gridwidth = 2;

		c.weighty = 1;
		desc = new SelectablePanel(sheet);
		UILib.addScrollPaneFor(this, desc, c);

		updateProperty(PropertyListener.BACKGROUND);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(featNames))
			{
				Feat f = Feat.getByName((String) featNames.getSelectedItem());
				if (f != null)
				{
					bg.setFeat(f);
					desc.setSelected(f);
				}
			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (bg.getSpecificFeatNames().isEmpty())
			{
				Feat bgFeat = bg.getFeat();
				featNames.removeActionListener(this);
				List<String> validFeatNames = Feat.getAllValidFeatsOfType(sheet, "Origin").stream()
						.map(f -> f.getName()).toList();
				ComboBoxModel<String> model = new DefaultComboBoxModel<String>(validFeatNames.toArray(new String[0]));
				featNames.setModel(model);
				featNames.addActionListener(this);
				if (bgFeat != null && validFeatNames.contains(bgFeat.getName()))
				{
					featNames.setSelectedItem(bgFeat.getName());
				}
				else if (featNames.getItemCount() > 0)
				{
					featNames.setSelectedIndex(0);
				}
			}
			else
			{
				Feat bgFeat = bg.getFeat();
				featNames.removeActionListener(this);
				List<String> validFeatNames = bg.getSpecificFeatNames();
				ComboBoxModel<String> model = new DefaultComboBoxModel<String>(validFeatNames.toArray(new String[0]));
				featNames.setModel(model);
				featNames.addActionListener(this);
				if (bgFeat != null && validFeatNames.contains(bgFeat.getName()))
				{
					featNames.setSelectedItem(bgFeat.getName());
				}
				else if (featNames.getItemCount() > 0)
				{
					featNames.setSelectedIndex(0);
				}
			}
		}
	}
}
