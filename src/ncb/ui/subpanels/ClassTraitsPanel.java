package ncb.ui.subpanels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.ui.FlatBorder;

import ncb.data.enums.ArmorTraining;
import ncb.data.loadables.Tool;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.HasAssociatedClass;
import ncb.ui.ListensForChanges;
import ncb.ui.NoHorizontalScrollPanel;
import ncb.ui.UILib;

public class ClassTraitsPanel extends JPanel implements ListensForChanges, HasAssociatedClass, ActionListener
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;
	private final int classIndex;

	private final JLabel desc;
	private final PrimaryAbilityPanel primaryAbilityPanel;
	private final JLabel HD;
	private final JLabel saves;
	private final ClassSkillSelector skills;
	private final JPanel weaponsPanel = new NoHorizontalScrollPanel();
	private final JLabel weapons;
	private final JPanel toolsPanel = new NoHorizontalScrollPanel();
	private final JLabel toolsGranted;
	private final JComboBox<Tool> toolSelected;
	private final JPanel armorPanel = new NoHorizontalScrollPanel();
	private final JLabel armor;
	private final EquipmentSelectionPanel equipmentSelectionPanel;

	public ClassTraitsPanel(CharacterSheet sheet, int multiclassIndex)
	{
		this.sheet = sheet;
		this.classIndex = multiclassIndex;

		setBorder(new FlatBorder());
		setLayout(new GridBagLayout());
		setOpaque(false);
		GridBagConstraints c = UILib.getStandardGBC();
		c.insets = new Insets(5, 5, 5, 5);
		PropertyListener.listenForChanges(PropertyListener.CLASS, this);
		PropertyListener.listenForChanges(PropertyListener.TOOLPROFS, this);

		desc = UILib.addLabel(this, "", c);
		c.gridy++;

		primaryAbilityPanel = new PrimaryAbilityPanel(sheet, classIndex);
		add(primaryAbilityPanel, c);
		c.gridy++;

		HD = UILib.getLabel("");
		UILib.addLabeledComponent(this, "Hit Point Die: ", HD, c);
		c.gridy++;

		saves = UILib.getLabel("");
		UILib.addLabeledComponent(this, "Save Proficiencies: ", saves, c);
		c.gridy++;

		skills = new ClassSkillSelector(sheet, classIndex);
		add(skills, c);
		c.gridy++;

		weaponsPanel.setLayout(new GridLayout(1, 1));
		weapons = UILib.getLabel("");
		UILib.addLabeledComponent(weaponsPanel, "Weapon Proficiencies: ", weapons);
		add(weaponsPanel, c);
		c.gridy++;

		toolsPanel.setLayout(new GridLayout(1, 1));
		JPanel toolListPanel = new JPanel(new GridBagLayout());
		GridBagConstraints c2 = UILib.getStandardGBC();
		toolsGranted = UILib.addLabel(toolListPanel, "", c2);
		c2.gridx++;
		toolSelected = UILib.addComboBox(toolListPanel, new Tool[0], this, c2);
		UILib.addLabeledComponent(toolsPanel, "Tool Proficiencies: ", toolListPanel);
		add(toolsPanel, c);
		c.gridy++;

		armorPanel.setLayout(new GridLayout(1, 1));
		armor = UILib.getLabel("");
		UILib.addLabeledComponent(armorPanel, "Armor Training: ", armor);
		add(armorPanel, c);
		c.gridy++;

		c.weighty = 1;
		equipmentSelectionPanel = new EquipmentSelectionPanel(sheet, classIndex);
		add(equipmentSelectionPanel, c);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource().equals(toolSelected))
		{
			getAssociatedClass().setToolProfsSelected(List.of((Tool) toolSelected.getSelectedItem()));
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		if (prop.equals(PropertyListener.CLASS))
		{
			if (getAssociatedClass() != null)
			{
				desc.setText("<html><i>" + getAssociatedClass().getDesc() + "</i></html>");
				HD.setText("D" + getAssociatedClass().getHd());
				saves.setText(
						String.join(" and ", getAssociatedClass().getSaveProfs().stream().map(a -> a.name()).toList()));
				List<String> weaponProfs = getAssociatedClass().getMulticlassFeature().getWeaponProfs().stream()
						.map(w -> w.getText()).toList();
				if (weaponProfs.isEmpty())
				{
					weaponsPanel.setVisible(false);
				}
				else
				{
					weaponsPanel.setVisible(true);
					weapons.setText(String.join(" and ", weaponProfs));
				}
				updateToolProfs();
				List<ArmorTraining> armorProfs = getAssociatedClass().getArmorProfs();
				if (armorProfs.isEmpty())
				{
					armorPanel.setVisible(false);
				}
				else
				{
					armorPanel.setVisible(true);
					armor.setText(String.join(" and ", armorProfs.stream().map(ap -> ap.name()).toList()));
				}
			}
		}
		else
		{
			if (getAssociatedClass() != null)
			{
				updateToolProfs();
			}
		}
	}

	private void updateToolProfs()
	{
		List<String> grantedToolProfs = getAssociatedClass().getToolProfs().stream().map(t -> t.getName()).toList();
		List<String> selectableToolOptions = getAssociatedClass().getToolOptions();
		if (grantedToolProfs.isEmpty() && selectableToolOptions.isEmpty())
		{
			toolsPanel.setVisible(false);
		}
		else
		{
			toolsPanel.setVisible(true);

			if (grantedToolProfs.isEmpty())
			{
				toolsGranted.setVisible(false);
			}
			else
			{
				toolsGranted.setVisible(true);
				toolsGranted.setText(String.join(" and ", grantedToolProfs));
			}

			if (selectableToolOptions.isEmpty())
			{
				toolSelected.setVisible(false);
			}
			else
			{
				toolSelected.setVisible(true);
				List<Tool> validTools = new ArrayList<>();
				for (String opt : selectableToolOptions)
				{
					validTools.addAll(Tool.getToolsForOption(opt));
				}
				toolSelected.removeActionListener(this);
				ComboBoxModel<Tool> model = new DefaultComboBoxModel<>(validTools.toArray(new Tool[0]));
				toolSelected.setModel(model);
				toolSelected.addActionListener(this);
				List<Tool> selectedTool = getAssociatedClass().getToolProfsSelected();
				if (selectedTool.isEmpty() || selectedTool.get(0) == null || !validTools.contains(selectedTool.get(0)))
				{
					toolSelected.setSelectedIndex(0);
				}
				else
				{
					toolSelected.setSelectedItem(selectedTool.get(0));
				}
			}
		}
	}

	@Override
	public int getClassIndex()
	{
		return classIndex;
	}

	@Override
	public CharacterSheet getSheet()
	{
		return sheet;
	}
}
