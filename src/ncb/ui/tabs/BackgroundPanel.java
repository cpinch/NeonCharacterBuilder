package ncb.ui.tabs;

import java.awt.GridBagConstraints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JTextPane;

import ncb.data.loadables.Background;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;
import ncb.ui.UIPanel;
import ncb.ui.subpanels.BackgroundAbilitiesPanel;
import ncb.ui.subpanels.BackgroundEquipmentPanel;
import ncb.ui.subpanels.BackgroundFeatPanel;
import ncb.ui.subpanels.BackgroundHomeworldPanel;
import ncb.ui.subpanels.BackgroundLangsPanel;
import ncb.ui.subpanels.BackgroundSkillsPanel;
import ncb.ui.subpanels.BackgroundToolsPanel;
import ncb.ui.subpanels.BackgroundVehiclesPanel;

public class BackgroundPanel extends UIPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Background> backgroundSel;

	private final JTextPane desc;
	private final BackgroundSkillsPanel skills;
	private final BackgroundToolsPanel tools;
	private final BackgroundVehiclesPanel vehicles;
	private final BackgroundLangsPanel langs;
	private final BackgroundAbilitiesPanel abilities;
	private final BackgroundHomeworldPanel homeworld;
	private final BackgroundFeatPanel feat;
	private final BackgroundEquipmentPanel equip;

	public BackgroundPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;

		GridBagConstraints c = UILib.getStandardGBC();
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);

		c.gridwidth = 2;
		List<Background> allBg = Background.getAllBackgrounds();
		backgroundSel = UILib.getComboBox(allBg.toArray(new Background[0]), this);
		UILib.addLabeledComponent(this, "Background: ", backgroundSel, c);
		c.gridy++;

		c.weighty = 1;
		desc = UILib.addTextDisplay(this, "", c);
		c.gridy++;
		c.weighty = 0;

		skills = new BackgroundSkillsPanel(sheet);
		add(skills, c);
		c.gridy++;

		c.gridwidth = 1;
		tools = new BackgroundToolsPanel(sheet);
		add(tools, c);
		c.gridx++;
		vehicles = new BackgroundVehiclesPanel(sheet);
		add(vehicles, c);
		c.gridx = 0;
		c.gridy++;
		c.gridwidth = 2;

		langs = new BackgroundLangsPanel(sheet);
		add(langs, c);
		c.gridy++;

		abilities = new BackgroundAbilitiesPanel(sheet);
		add(abilities, c);
		c.gridy++;

		equip = new BackgroundEquipmentPanel(sheet);
		add(equip, c);
		c.gridy++;

		c.gridwidth = 1;
		c.weighty = 1;
		c.weightx = 0.3;
		homeworld = new BackgroundHomeworldPanel(sheet);
		add(homeworld, c);
		c.gridx++;
		c.weightx = 1;
		feat = new BackgroundFeatPanel(sheet);
		add(feat, c);

		backgroundSel.setSelectedIndex(0);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource().equals(backgroundSel))
		{
			Background selectedBackground = (Background) backgroundSel.getSelectedItem();
			sheet.setBackground(selectedBackground);
			desc.setText(selectedBackground.getDesc());
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		if (prop.equals(PropertyListener.BACKGROUND))
		{
			backgroundSel.setSelectedItem(sheet.getBackground());
		}
	}
}
