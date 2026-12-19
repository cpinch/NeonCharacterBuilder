package ncb.ui.DataEditor.Editors;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.swing.JLabel;

import ncb.data.StartingEquipment;
import ncb.data.enums.Skill;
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

		linkedProperties.add(UILib.addLabeledLinkedTextField(this, "Feat Options: ", c, () -> getFeatOpts(),
				(s) -> updateFeatOpts(s)));
		c.gridy++;

		linkedProperties.add(UILib.addLabeledLinkedTextField(this, "Skill Options: ", c, () -> getSkillOpts(),
				(s) -> updateSkillOpts(s)));
		c.gridy++;

		linkedProperties.add(
				UILib.addLabeledLinkedTextField(this, "Tool Options: ", c, () -> getTools(), (s) -> updateTools(s)));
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
		List<Skill> options = back.getSkillSelectionOptions();
		if (options.isEmpty())
		{
			options.addAll(back.getSkillsGranted());
		}
		return String.join(", ", options.stream().map(s -> s.toString()).toList());
	}

	private void updateSkillOpts(String s)
	{
		List<Skill> skills = parseSkills(s.split(","));
		if (skills.size() == 2)
		{
			back.setSkillSelectionOptions(Collections.emptyList());
			back.setSkillsGranted(skills);
		}
		else
		{
			back.setSkillSelectionOptions(skills);
			back.setSkillsGranted(Collections.emptyList());
		}
	}

	private String getTools()
	{
		if (back.getToolOptions().isEmpty())
		{
			return String.join(", ", back.getToolProfs().stream().map(t -> t.getName()).toList());
		}
		else
		{
			return String.join(", ", back.getToolOptions());
		}
	}

	private void updateTools(String s)
	{
		String trimS = s.trim();
		if (trimS.equals("Any") || (trimS.startsWith("(") && trimS.endsWith(")")) || trimS.contains(","))
		{
			back.setToolOptions(parseToolOptions(s.split(",")));
			back.setToolProfs(Collections.emptyList());
		}
		else
		{
			back.setToolProfs(parseTools(s.split(",")));
			back.setToolOptions(Collections.emptyList());
		}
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
