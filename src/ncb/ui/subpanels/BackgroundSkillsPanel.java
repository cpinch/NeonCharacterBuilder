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

import ncb.data.enums.Skill;
import ncb.data.loadables.Background;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundSkillsPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Skill> skill1, skill2, skill3;
	private final JLabel label;

	public BackgroundSkillsPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;

		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
		setOpaque(false);
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.SKILLPROFS, this);

		label = UILib.addLabel(this, "Skill Proficiencies: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");

		skill1 = UILib.getComboBox(Skill.realValues(), this);
		add(skill1);
		skill2 = UILib.getComboBox(Skill.realValues(), this);
		add(skill2);
		// All backgrounds select one of Computers or Technology
		skill3 = UILib.getComboBox(new Skill[]
		{ Skill.Computers, Skill.Technology }, this);
		add(skill3);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(skill1) || e.getSource().equals(skill2) || e.getSource().equals(skill3))
			{
				bg.setSkillsSelected(List.of((Skill) skill1.getSelectedItem(), (Skill) skill2.getSelectedItem(),
						(Skill) skill3.getSelectedItem()));

			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			Skill[] options = bg.getSkillSelectionOptions().contains(Skill.Any) ? Skill.realValues()
					: bg.getSkillSelectionOptions().toArray(new Skill[0]);
			if (options.length == 0) // Skills granted instead
			{
				options = bg.getSkillsGranted().toArray(new Skill[0]);
			}
			skill1.removeActionListener(this);
			DefaultComboBoxModel<Skill> model1 = new DefaultComboBoxModel<>(options);
			skill1.setModel(model1);
			skill2.removeActionListener(this);
			DefaultComboBoxModel<Skill> model2 = new DefaultComboBoxModel<>(options);
			skill2.setModel(model2);

			List<Skill> selectedSkills = new ArrayList<>(bg.getSkillsSelected());
			if (selectedSkills.isEmpty())
			{
				skill1.setSelectedIndex(0);
				skill2.setSelectedIndex(1);
				skill3.setSelectedIndex(0);
			}
			else
			{
				skill1.setSelectedItem(selectedSkills.get(0));
				skill2.setSelectedItem(selectedSkills.get(1));
				skill3.setSelectedItem(selectedSkills.get(2));
			}
			skill1.addActionListener(this);
			skill2.addActionListener(this);
		}
	}
}
