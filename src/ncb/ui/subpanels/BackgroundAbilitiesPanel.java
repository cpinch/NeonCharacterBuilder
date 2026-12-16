package ncb.ui.subpanels;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.enums.Ability;
import ncb.data.loadables.Background;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundAbilitiesPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Ability> ability1, ability2, ability3;
	private final JLabel label;

	public BackgroundAbilitiesPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;
		setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setOpaque(false);
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.BGABILITYOPTIONS, this);

		label = UILib.addLabel(this, "Ability Options: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");

		ability1 = UILib.getComboBox(Ability.realValues(), this);
		add(ability1);
		ability2 = UILib.getComboBox(Ability.realValues(), this);
		add(ability2);
		ability3 = UILib.getComboBox(Ability.realValues(), this);
		add(ability3);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(ability1) || e.getSource().equals(ability2) || e.getSource().equals(ability3))
			{
				bg.setAbilityOptions(List.of((Ability) ability1.getSelectedItem(), (Ability) ability2.getSelectedItem(),
						(Ability) ability3.getSelectedItem()));

			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			List<Ability> selectedOptions = new ArrayList<>(bg.getAbilityOptions());
			if (selectedOptions.isEmpty())
			{
				ability2.setSelectedIndex(1);
				ability3.setSelectedIndex(2);
			}
			else
			{
				ability1.setSelectedItem(selectedOptions.get(0));
				ability2.setSelectedItem(selectedOptions.get(1));
				ability3.setSelectedItem(selectedOptions.get(2));
			}
		}
	}
}
