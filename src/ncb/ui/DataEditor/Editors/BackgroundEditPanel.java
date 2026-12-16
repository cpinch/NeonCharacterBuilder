package ncb.ui.DataEditor.Editors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.JLabel;

import ncb.data.StartingEquipment;
import ncb.data.interfaces.Customizable;
import ncb.data.loadables.Background;
import ncb.ui.UILib;
import ncb.ui.DataEditor.EditPanel;

public class BackgroundEditPanel extends EditPanel
{
	private static final long serialVersionUID = -4113129376172120186L;

	private Background back;

	@Override
	protected String getItemName()
	{
		return back.getName();
	}

	@Override
	protected void setItemName(String s)
	{
		back.setName(s);
	}

	public BackgroundEditPanel()
	{
		super();

		c.weighty = 1;
		add(new JLabel(
				"<html><b>All Backgrounds additionally allow the selection of Computers or Technology, 2 Vehicle Proficiencies, Common + 2 other languages, and a choice of ability score increases. These do not need to be added in the data editor.</b></html>"),
				c);
		c.gridy++;

		linkedProperties.add(
				UILib.addLabeledLinkedTextArea(this, 4, "Desc: ", c, () -> back.getDesc(), (s) -> back.setDesc(s)));
		c.gridy++;
		c.weighty = 0;

		linkedProperties.add(UILib.addLabeledLinkedTextField(this, "Feat (or Options): ", c, () -> getFeatOpts(),
				(s) -> updateFeatOpts(s)));
		c.gridy++;

		linkedProperties.add(UILib.addLabeledLinkedTextField(this, "Skill Options: ", c, () -> getSkillOpts(),
				(s) -> updateSkillOpts(s)));
		c.gridy++;

		linkedProperties
				.add(UILib.addLabeledLinkedTextField(this, "Tool Profs: ", c, () -> getTools(), (s) -> updateTools(s)));
		c.gridy++;

		c.weighty = 1;
		linkedProperties.add(UILib.addLabeledLinkedTextArea(this, 2, "Equipment: ", c, () -> getEquipment(),
				(s) -> updateEquipment(s)));
		c.gridy++;

		setVisible(false);
	}

	@Override
	public void setSelected(Customizable sel)
	{
		back = (Background) sel;

		linkedProperties.forEach(p -> p.updateValue());

		setVisible(true);
	}

	private String getFeatOpts()
	{
		return String.join(", ", back.getSpecificFeatNames());
	}

	private void updateFeatOpts(String s)
	{
		back.setSpecificFeats(parseFeats(s.split(",")));
	}

	private String getSkillOpts()
	{
		return String.join(", ", back.getSkillSelectionOptions().stream().map(s -> s.toString()).toList());
	}

	private void updateSkillOpts(String s)
	{
		back.setSkillSelectionOptions(parseSkills(s.split(",")));
	}

	private String getTools()
	{
		return String.join(", ", back.getToolProfs());
	}

	private void updateTools(String s)
	{
		back.setToolProfs(Arrays.asList(s.split(",")).stream().map(s2 -> s2.trim()).toList());
	}

	private String getEquipment()
	{
		List<String> equipStrings = new ArrayList<>();
		for (StartingEquipment ce : back.getEquipmentOptions())
		{
			if (ce.getItems().isBlank())
			{
				equipStrings.add("Notes: " + ce.getNotes());
			}
			else
			{
				equipStrings.add(ce.getItems() + " / Notes: " + ce.getNotes());
			}
		}
		return String.join(" | ", equipStrings);
	}

	private void updateEquipment(String s)
	{
		String[] equipmentOptions = s.split("\\|");
		List<StartingEquipment> equips = new ArrayList<>();
		List<String> invalid = new ArrayList<>();
		for (String eo : equipmentOptions)
		{
			if (eo.isBlank())
			{
				continue;
			}
			try
			{
				if (!eo.contains("Notes"))
				{
					invalid.add(eo);
					continue;
				}
				String items = "";
				int notes = 0;
				if (eo.contains("/"))
				{
					String[] split = eo.split("/");
					if (split.length != 2)
					{
						invalid.add(eo);
						continue;
					}
					items = split[0].trim();
					String notesString = split[1];
					if (!notesString.contains("Notes"))
					{
						invalid.add(eo);
						continue;
					}
					notes = Integer.parseInt(notesString.replace("Notes:", "").trim());
				}
				else
				{
					notes = Integer.parseInt(eo.replace("Notes:", "").trim());
				}
				StartingEquipment ce = new StartingEquipment();
				ce.setItems(items);
				ce.setNotes(notes);
				equips.add(ce);
			}
			catch (Exception e)
			{
				e.printStackTrace();
				invalid.add(eo);
			}
		}
		back.setEquipmentOptions(equips);
		showErrorMessage(invalid, "equipment options");
	}
}
