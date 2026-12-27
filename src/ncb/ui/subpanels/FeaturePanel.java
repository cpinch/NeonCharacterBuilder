package ncb.ui.subpanels;

import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.AbilityIncrease;
import ncb.data.Feature;
import ncb.data.SpellChoice;
import ncb.data.enums.Ability;
import ncb.data.enums.DamageType;
import ncb.data.enums.Skill;
import ncb.data.enums.VehicleSelectionType;
import ncb.data.loadables.Feat;
import ncb.data.loadables.Language;
import ncb.data.loadables.Selectable;
import ncb.data.loadables.Spell;
import ncb.data.loadables.Tool;
import ncb.data.loadables.VehicleClass;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.CollapsablePanel;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class FeaturePanel extends CollapsablePanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private static final String skillExpertAC = "Skill Expert", langAC = "Language", skillAC = "Skill Selection";

	private final CharacterSheet sheet;
	private final Feature feature;

	private final List<JComboBox<Skill>> skillOptions = new ArrayList<>();
	private JComboBox<DamageType> resistanceOptions;
	private final List<JComboBox<Skill>> skillExpertOptions = new ArrayList<>();
	private final List<JComboBox<Language>> langOptions = new ArrayList<>();
	private JComboBox<SelectableNameAndType> selectableOptions;
	private SelectablePanel selectablePanel;
	private JComboBox<Spell> specificSpellOptions;
	private JLabel resLabel;
	private JComboBox<Skill> skillWAbilityOptions;
	private JComboBox<AbilityIncrease> ablIncOptions;
	private JComboBox<VehicleClass> vehicleOptions;
	private JComboBox<Tool> toolOptions;

	public FeaturePanel(CharacterSheet sheet, Feature feature, boolean startCollapsed)
	{
		super(startCollapsed);

		this.sheet = sheet;
		this.feature = feature;

		bodyPanel.setLayout(new GridBagLayout());
		setAlignmentX(Component.LEFT_ALIGNMENT);
		GridBagConstraints c = UILib.getStandardGBC();

		UILib.addLabel(headerPanel, feature.getName(), c).putClientProperty(FlatClientProperties.STYLE, "font: bold");
		c.gridy++;

		// Basic
		if (!feature.getText().isBlank())
		{
			c.weighty = 1;
			// We don't want a scrollpanel for this
			bodyPanel.add(UILib.getTextDisplay(feature.getText()), c);
			c.gridy++;
			c.weighty = 0;
		}
		if (feature.getSpeedMod() > 0)
		{
			UILib.addLabel(bodyPanel, "Speed + " + feature.getSpeedMod(), c);
			c.gridy++;
		}
		if (feature.getExtraHPLvl1() > 0)
		{
			UILib.addLabel(bodyPanel, "Extra HP " + feature.getExtraHPLvl1(), c);
			c.gridy++;
		}
		if (feature.getExtraHPPerLevel() > 0) // TODO - combine this and extra hp level 1? For display/setting at least?
		{
			UILib.addLabel(bodyPanel, "Extra HP per Level " + feature.getExtraHPPerLevel(), c);
			c.gridy++;
		}
		if (feature.givesHalfProfAll())
		{
			UILib.addLabel(bodyPanel, "Gives Half Proficiency to all non-proficient skills.", c);
			c.gridy++;
		}
		if (feature.givesProfToInit())
		{
			UILib.addLabel(bodyPanel, "Gives Proficincy Bonus to Initiative.", c);
			c.gridy++;
		}

		// List
		if (!feature.getSaveProfs().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html>Grants Save Proficiencies: <i>"
							+ String.join(", ", feature.getSaveProfs().stream().map(a -> a.toString()).toList())
							+ "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getWeaponProfs().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html>Grants Weapon Proficiencies: <i>"
							+ String.join(", ", feature.getWeaponProfs().stream().map(f -> f.getText()).toList())
							+ "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getToolProfs().isEmpty())
		{
			UILib.addLabel(bodyPanel, "<html>Grants Tool Proficiencies: <i>"
					+ String.join(", ", feature.getToolProfs().stream().map(t -> t.getName()).toList()) + "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getArmorProfs().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html>Grants Armor Trainings: <i>"
							+ String.join(", ", feature.getArmorProfs().stream().map(a -> a.toString()).toList())
							+ "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getSkillsGranted().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html>Grants Skills: <i>"
							+ String.join(", ", feature.getSkillsGranted().stream().map(s -> s.toString()).toList())
							+ "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getSkillExpsGranted().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html>Grants Skill Expertise (if proficient): <i>"
							+ String.join(", ", feature.getSkillExpsGranted().stream().map(s -> s.toString()).toList())
							+ "</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getSpellsGranted().isEmpty())
		{
			UILib.addLabel(bodyPanel, "<html>Grants Spells: "
					+ String.join(", ",
							feature.getSpellsGranted().stream()
									.map(s -> "<b>" + s.getName() + "</b>"
											+ (s.getNotes().isBlank() ? "" : " <i>(" + s.getNotes() + ")<i>"))
									.toList())
					+ "</html>", c);
			c.gridy++;
		}
		if (!feature.getLanguagesGranted().isEmpty())
		{
			UILib.addLabel(bodyPanel, "Languages: "
					+ String.join(", ", feature.getLanguagesGranted().stream().map(la -> la.toString()).toList()), c);
			c.gridy++;
		}
		if (!feature.getSpellChoices().isEmpty())
		{
			List<String> levelCount = new ArrayList<>();
			for (Map.Entry<Integer, List<SpellChoice>> lvlChoices : feature.getSpellChoices().entrySet())
			{
				levelCount.add(lvlChoices.getValue().size() + " " + lvlChoices.getValue().get(0).getSpellList()
						+ (lvlChoices.getKey() == 0 ? " cantrip" + (lvlChoices.getValue().size() > 1 ? "s" : "")
								: " level " + lvlChoices.getKey()));
			}
			UILib.addLabel(bodyPanel, "Grants extra known spells: " + String.join(", ", levelCount), c);
			c.gridy++;
		}
		if (!feature.getAbilitiesAddToSkills().isEmpty())
		{
			List<String> adds = new ArrayList<>();
			for (Map.Entry<Skill, Ability> abilitiesToSkills : feature.getAbilitiesAddToSkills().entrySet())
			{
				adds.add("Adds " + abilitiesToSkills.getValue() + " to " + abilitiesToSkills.getKey());
			}
			UILib.addLabel(bodyPanel, String.join(", ", adds), c);
			c.gridy++;
		}
		if (!feature.getInitAbilities().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html><i>May use "
							+ String.join(", ", feature.getInitAbilities().stream().map(a -> a.toString()).toList())
							+ " for initiative.</i></html>",
					c);
			c.gridy++;
		}
		if (!feature.getSkillProfOrExpertise().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html><i>Gives proficiency in "
							+ String.join(", ",
									feature.getSkillProfOrExpertise().stream().map(s -> s.toString()).toList())
							+ " or expertise if you already have proficiency.</html>",
					c);
			c.gridy++;
		}
		if (!feature.getIncreasedAbilities().isEmpty())
		{
			UILib.addLabel(bodyPanel,
					"<html><i>Increases "
							+ String.join(", ",
									feature.getIncreasedAbilities().stream().map(s -> s.toString()).toList())
							+ ".</html>",
					c);
			c.gridy++;
		}
		// Resistances are a bit complicated because of homeworld-based resistances
		List<String> resStr = new ArrayList<>();
		resStr.addAll(feature.getResistancesGranted().stream().map(r -> r.toString()).toList());
		if (!feature.getResistancesByHomeworld().isEmpty() && sheet.getBackground() != null
				&& sheet.getBackground().getHomeworld() != null)
		{
			String r = CharacterSheet.getResistanceForHomeworld(sheet.getBackground().getHomeworld(),
					feature.getResistancesByHomeworld());
			if (!r.isBlank())
			{
				resStr.add(r);
			}
		}
		if (!resStr.isEmpty())
		{
			PropertyListener.listenForChanges(PropertyListener.HOMEWORLD, this);
			resLabel = UILib.addLabel(bodyPanel,
					"<html>Grants Resistance: <i>" + String.join(", ", resStr) + "</i></html>", c);
			c.gridy++;
		}
		// abilitiesToAC always has accompanying text, so we don't show it

		// Single Selections
		if (!feature.getResistanceOptions().isEmpty())
		{
			PropertyListener.listenForChanges(PropertyListener.RESISTANCES, this);
			resistanceOptions = UILib.getComboBox(feature.getResistanceOptions().toArray(new DamageType[0]), this);
			UILib.addLabeledComponent(bodyPanel, "Resistance: ", resistanceOptions, c);
			c.gridy++;
			if (feature.getResistancesSelected().isEmpty() || feature.getResistancesSelected().get(0) == null)
			{
				resistanceOptions.setSelectedIndex(0);
			}
			else
			{
				resistanceOptions.setSelectedItem(feature.getResistancesSelected().get(0));
			}
		}

		if (!feature.getFeatTraitName().isBlank() || !feature.getSelectableName().isBlank()
				|| !feature.getSpecificFeatNames().isEmpty() || feature.isAbilityScoreIncrease())
		{
			PropertyListener.listenForChanges(PropertyListener.SELECTED, this);
			selectablePanel = new SelectablePanel(sheet);
			selectableOptions = UILib.getComboBox(new SelectableNameAndType[0], this);
			String label = "Select Feat: ";
			if (!feature.getSelectableName().isBlank())
			{
				label = feature.getSelectableName() + ": ";
			}
			else if (!feature.getFeatTraitName().isBlank())
			{
				label = feature.getFeatTraitName() + ": ";
			}
			else if (feature.isAbilityScoreIncrease())
			{
				label = "Select Ability Score Increase Feat: ";
			}
			updateSelectables();
			UILib.addLabeledComponent(bodyPanel, label, selectableOptions, c);
			c.gridy++;
			c.weighty = 1;
			bodyPanel.add(selectablePanel, c);
			c.gridy++;
		}
		if (!feature.getSpecificSpellChoices().isEmpty())
		{
			// TODO - Do we need to listen for spell changes for loading?
			specificSpellOptions = UILib.getComboBox(feature.getSpecificSpellChoices().toArray(new Spell[0]), this);
			UILib.addLabeledComponent(bodyPanel, "Select Spell:", specificSpellOptions, c);
			c.gridy++;
			if (feature.getLanguagesSelected().isEmpty())
			{
				specificSpellOptions.setSelectedIndex(0);
			}
			else
			{
				specificSpellOptions.setSelectedItem(feature.getSpecificSpellChoices().get(0));
			}
		}
		if (!feature.getSkillsWAblSkills().isEmpty())
		{
			// TODO - Do we need to listen for skills with abilities changes for loading?
			List<Skill> skillOpts = feature.getSkillsWAblSkills();
			Ability abl = feature.getSkillsWAblAbility();
			if (skillOpts.contains(Skill.Any))
			{
				skillOpts.clear();
				skillOpts.addAll(Arrays.asList(Skill.realValues()));
			}
			skillWAbilityOptions = UILib.getComboBox(skillOpts.toArray(new Skill[0]), this);
			UILib.addLabeledComponent(bodyPanel, "Skill Prof + Add " + abl.toString() + " mod: ", skillWAbilityOptions,
					c);
			c.gridy++;
			if (feature.getSkillWAbilitySelected() == null)
			{
				skillWAbilityOptions.setSelectedIndex(0);
			}
			else
			{
				skillWAbilityOptions.setSelectedItem(feature.getSkillWAbilitySelected());
			}
		}
		if (!feature.getAbilityIncreaseOptions().isEmpty())
		{
			PropertyListener.listenForChanges(PropertyListener.ABILITYSCOREINC, this);
			ablIncOptions = UILib.getComboBox(feature.getAbilityIncreaseOptions().toArray(new AbilityIncrease[0]),
					this);
			UILib.addLabeledComponent(bodyPanel, "Increase Ability: ", ablIncOptions, c);
			c.gridy++;
			if (feature.getAbilityIncreasesSelected().isEmpty())
			{
				ablIncOptions.setSelectedIndex(0);
			}
			else
			{
				ablIncOptions.setSelectedItem(feature.getAbilityIncreasesSelected().get(0));
			}
		}
		if (!feature.getToolOptions().isEmpty())
		{
			PropertyListener.listenForChanges(PropertyListener.TOOLPROFS, this);
			List<Tool> validTools = new ArrayList<>();
			for (String opt : feature.getToolOptions())
			{
				validTools.addAll(Tool.getToolsForOption(opt));
			}
			toolOptions = UILib.getComboBox(validTools.toArray(new Tool[0]), this);
			UILib.addLabeledComponent(bodyPanel, "Tool Profs: ", toolOptions, c);
			c.gridy++;
			if (feature.getToolProfsSelected().isEmpty() || feature.getToolProfsSelected().get(0) == null)
			{
				toolOptions.setSelectedIndex(0);
			}
			else
			{
				toolOptions.setSelectedItem(feature.getToolProfsSelected().get(0));
			}
		}
		if (feature.getVehicleSelectionType() != VehicleSelectionType.NONE)
		{
			// TODO - Do we need to listen for vehicle changes for loading?
			vehicleOptions = UILib.getComboBox(
					feature.getVehicleSelectionType().getValidVehicleClasses().toArray(new VehicleClass[0]), this);
			UILib.addLabeledComponent(bodyPanel, "Vehicle Prof: ", vehicleOptions, c);
			c.gridy++;
			if (feature.getVehicleProfsSelected().isEmpty() || feature.getVehicleProfsSelected().get(0) == null)
			{
				vehicleOptions.setSelectedIndex(0);
			}
			else
			{
				vehicleOptions.setSelectedItem(feature.getVehicleProfsSelected().get(0));
			}
		}

		// Multi-selections
		if (feature.getSkillSelectionCount() > 0)
		{
			PropertyListener.listenForChanges(PropertyListener.SKILLPROFS, this);
			JPanel skillSPanel = new JPanel();
			skillSPanel.setOpaque(false);
			for (int i = 0; i < feature.getSkillSelectionCount(); i++)
			{
				JComboBox<Skill> skillS = UILib.getComboBox(new Skill[0], this);
				skillSPanel.add(skillS);
				skillS.setActionCommand(skillAC);
				skillOptions.add(skillS);
			}
			updateSkillSelectionLists();
			UILib.addLabeledComponent(bodyPanel, "Skill Proficiency:", skillSPanel, c);
			c.gridy++;
		}
		if (feature.getSkillExpertCount() > 0)
		{
			PropertyListener.listenForChanges(PropertyListener.SKILLPROFS, this);
			PropertyListener.listenForChanges(PropertyListener.SKILLEXPS, this);
			JPanel skillEPanel = new JPanel();
			skillEPanel.setOpaque(false);
			for (int i = 0; i < feature.getSkillExpertCount(); i++)
			{
				JComboBox<Skill> skillE = UILib.getComboBox(new Skill[0], this);
				skillEPanel.add(skillE);
				skillE.setActionCommand(skillExpertAC);
				skillExpertOptions.add(skillE);
			}
			updateSkillExpertiseLists();
			UILib.addLabeledComponent(bodyPanel, "Select Expertise:", skillEPanel, c);
			c.gridy++;
		}
		if (feature.getLanguageSelectionCount() > 0)
		{
			// TODO - Do we need to listen for language changes for loading?
			PropertyListener.listenForChanges(PropertyListener.LANGUAGES, this);
			JPanel langsPanel = new JPanel();
			langsPanel.setOpaque(false);
			for (int i = 0; i < feature.getLanguageSelectionCount(); i++)
			{
				JComboBox<Language> lang = UILib.getComboBox(new Language[0], this);
				langsPanel.add(lang);
				lang.setActionCommand(langAC);
				langOptions.add(lang);
			}
			updateLangLists();
			UILib.addLabeledComponent(bodyPanel, "Select Language:", langsPanel, c);
			c.gridy++;
		}
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (e.getActionCommand().equals(skillAC))
		{
			List<Skill> skillsSelected = new ArrayList<>();
			for (JComboBox<Skill> skillS : skillOptions)
			{
				if (skillS.getSelectedItem() == null)
				{
					return; // Invalid state, bail
				}
				skillsSelected.add((Skill) skillS.getSelectedItem());
			}
			feature.setSkillsSelected(skillsSelected);
		}
		else if (e.getActionCommand().equals(skillExpertAC))
		{
			List<Skill> expertsSelected = new ArrayList<>();
			for (JComboBox<Skill> skillE : skillExpertOptions)
			{
				if (skillE.getSelectedItem() == null)
				{
					return; // Invalid state, bail
				}
				expertsSelected.add((Skill) skillE.getSelectedItem());
			}
			feature.setSkillExpertsSelected(expertsSelected);
		}
		else if (e.getActionCommand().equals(langAC))
		{
			List<Language> langsSelected = new ArrayList<>();
			for (JComboBox<Language> lang : langOptions)
			{
				if (lang.getSelectedItem() == null)
				{
					return; // Invalid state, bail
				}
				langsSelected.add((Language) lang.getSelectedItem());
			}
			feature.setLanguagesSelected(langsSelected);
		}
		else if (e.getSource().equals(resistanceOptions))
		{
			feature.setResistancesSelected(List.of((DamageType) resistanceOptions.getSelectedItem()));
		}
		else if (e.getSource().equals(vehicleOptions))
		{
			VehicleClass vc = (VehicleClass) vehicleOptions.getSelectedItem();
			vehicleOptions.setToolTipText(vc.getDesc());
			feature.setVehicleProfsSelected(List.of(vc));
		}
		else if (e.getSource().equals(toolOptions))
		{
			feature.setToolProfsSelected(List.of((Tool) toolOptions.getSelectedItem()));
		}
		else if (e.getSource().equals(selectableOptions))
		{
			SelectableNameAndType sel = (SelectableNameAndType) selectableOptions.getSelectedItem();
			if (sel != null)
			{
				Selectable selP;
				if (sel.type == SelectableNameAndType.FEAT)
				{
					selP = Feat.getByName(sel.name);
					feature.setFeat((Feat) selP);
				}
				else
				{
					selP = Selectable.getSelectableByTypeAndName(sel.type, sel.name);
					feature.setSelected(selP);
				}
				selectablePanel.setSelected(selP);
				selectablePanel.revalidate();
			}
		}
		else if (e.getSource().equals(specificSpellOptions))
		{
			feature.setChosenSpell((Spell) specificSpellOptions.getSelectedItem());
		}
		else if (e.getSource().equals(skillWAbilityOptions))
		{
			Skill skil = (Skill) skillWAbilityOptions.getSelectedItem();
			if (skil != null)
			{
				feature.setSkillWAbilitySelected(skil);
			}
		}
		else if (e.getSource().equals(ablIncOptions))
		{
			feature.setAbilityIncreasesSelected(List.of((AbilityIncrease) ablIncOptions.getSelectedItem()));
		}
	}

	private void updateSelectables()
	{
		List<SelectableNameAndType> selOpts = new ArrayList<>();
		if (!feature.getSelectableName().isBlank())
		{
			selOpts.addAll(Selectable.getAllValidSelectablesOfType(sheet, feature.getSelectableName()).stream()
					.map(s -> new SelectableNameAndType(s.getName(), s.getType())).toList());
		}
		if (!feature.getFeatTraitName().isBlank())
		{
			selOpts.addAll(feature.featIgnoresPrereqs()
					? Feat.getAllFeatsOfType(sheet, feature.getFeatTraitName()).stream()
							.map(f -> new SelectableNameAndType(f.getName(), SelectableNameAndType.FEAT)).toList()
					: Feat.getAllValidFeatsOfType(sheet, feature.getFeatTraitName()).stream()
							.map(f -> new SelectableNameAndType(f.getName(), SelectableNameAndType.FEAT)).toList());
		}
		if (!feature.getSpecificFeatNames().isEmpty())
		{
			selOpts.addAll(feature.getSpecificFeats().stream()
					.map(f -> new SelectableNameAndType(f.getName(), SelectableNameAndType.FEAT)).toList());
		}
		if (feature.isAbilityScoreIncrease())
		{
			selOpts.addAll(Feat.getAllValidFeatsOfType(sheet, "General").stream()
					.map(f -> new SelectableNameAndType(f.getName(), SelectableNameAndType.FEAT)).toList());
			selOpts.addAll(Feat.getAllValidOriginFeatsWithAblInc(sheet).stream()
					.map(f -> new SelectableNameAndType(f.getName(), SelectableNameAndType.FEAT)).toList());
		}
		selectableOptions.removeActionListener(this);
		ComboBoxModel<SelectableNameAndType> model = new DefaultComboBoxModel<>(
				selOpts.toArray(new SelectableNameAndType[0]));
		selectableOptions.setModel(model);
		selectableOptions.addActionListener(this);
		if (feature.getSelected() != null && selOpts.stream().anyMatch(
				f -> feature.getSelected().getName().equals(f.name) && feature.getSelected().getType().equals(f.type)))
		{
			for (SelectableNameAndType snt : selOpts)
			{
				if (snt.name.equals(feature.getSelected().getName()) && snt.type == feature.getSelected().getType())
				{
					selectableOptions.setSelectedItem(snt);
					break;
				}
			}
		}
		else if (feature.getFeat() != null
				&& selOpts.stream().anyMatch(f -> feature.getFeat().getName().equals(f.name)))
		{
			for (SelectableNameAndType snt : selOpts)
			{
				if (snt.name.equals(feature.getFeat().getName()) && snt.type == SelectableNameAndType.FEAT)
				{
					selectableOptions.setSelectedItem(snt);
					break;
				}
			}
		}
		else if (selectableOptions.getItemCount() > 0)
		{
			selectableOptions.setSelectedIndex(0);
		}
	}

	private void updateSkillSelectionLists()
	{
		List<Skill> skillOpts = feature.getSkillSelectionOptions();
		if (skillOpts.contains(Skill.Any))
		{
			skillOpts.clear();
			skillOpts.addAll(Arrays.asList(Skill.realValues()));
		}
		for (int i = 0; i < skillOptions.size(); i++)
		{
			JComboBox<Skill> skillS = skillOptions.get(i);
			skillS.removeActionListener(this); // Don't want to "hear" this bit
			skillS.removeAllItems();
			skillOpts.forEach(s -> skillS.addItem(s));
			skillS.addActionListener(this);
			if (feature.getSkillsSelected().size() <= i)
			{
				skillS.setSelectedIndex(0);
			}
			else
			{
				skillS.setSelectedItem(feature.getSkillsSelected().get(i));
			}
		}
	}

	private void updateSkillExpertiseLists()
	{
		List<Skill> seo = feature.getSkillExpertOptions();
		List<Skill> validSkills = new ArrayList<>();
		for (Skill s : sheet.getAllSkillProfs())
		{
			if (seo.contains(s) || seo.contains(Skill.Any))
			{
				validSkills.add(s);
			}
		}
		for (int i = 0; i < skillExpertOptions.size(); i++)
		{
			JComboBox<Skill> skillE = skillExpertOptions.get(i);
			skillE.removeActionListener(this); // Don't want to "hear" this bit
			skillE.removeAllItems();
			validSkills.forEach(s -> skillE.addItem(s));
			skillE.addActionListener(this);
			if (feature.getSkillExpertsSelected().size() <= i)
			{
				skillE.setSelectedIndex(0);
			}
			else
			{
				skillE.setSelectedItem(feature.getSkillExpertsSelected().get(i));
			}
		}
	}

	private void updateHomeworldResists()
	{
		if (resLabel != null)
		{
			List<String> resStr = new ArrayList<>();
			resStr.addAll(feature.getResistancesGranted().stream().map(r -> r.toString()).toList());
			if (!feature.getResistancesByHomeworld().isEmpty() && sheet.getBackground() != null)
			{
				String r = CharacterSheet.getResistanceForHomeworld(sheet.getBackground().getHomeworld(),
						feature.getResistancesByHomeworld());
				if (!r.isBlank())
				{
					resStr.add(r);
				}
			}
			if (resStr.isEmpty())
			{
				resLabel.setVisible(false);
			}
			else
			{
				resLabel.setVisible(true);
				resLabel.setText("<html>Grants Resistance: <i>" + String.join(", ", resStr) + "</i></html>");
			}
		}
	}

	private void updateLangLists()
	{
		List<Language> langOpts = feature.getLanguageSelectionOptions();
		if (langOpts.stream().anyMatch(l -> l.getName().equals("Any")))
		{
			langOpts.clear();
			langOpts.addAll(Language.getAllLanguages());
		}
		for (int i = 0; i < langOptions.size(); i++)
		{
			JComboBox<Language> lang = langOptions.get(i);
			lang.removeActionListener(this); // Don't want to "hear" this bit
			lang.removeAllItems();
			langOpts.forEach(s -> lang.addItem(s));
			lang.addActionListener(this);
			if (feature.getLanguagesSelected().size() <= i)
			{
				lang.setSelectedIndex(0);
			}
			else
			{
				lang.setSelectedItem(feature.getLanguagesSelected().get(i));
			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		switch (prop)
		{
			case PropertyListener.HOMEWORLD:
				updateHomeworldResists();
			break;
			case PropertyListener.SKILLPROFS:
				updateSkillSelectionLists();
				// Deliberate "fall-through"
			case PropertyListener.SKILLEXPS:
				updateSkillExpertiseLists();
			break;
			case PropertyListener.SELECTED:
				updateSelectables();
			break;
			case PropertyListener.LANGUAGES:
				updateLangLists();
			break;
			case PropertyListener.ABILITYSCOREINC:
				ablIncOptions.removeActionListener(this);
				ablIncOptions.setSelectedItem(feature.getAbilityIncreasesSelected().get(0));
				ablIncOptions.addActionListener(this);
			break;
			case PropertyListener.TOOLPROFS:
				toolOptions.removeActionListener(this);
				toolOptions.setSelectedItem(feature.getToolProfsSelected().get(0));
				toolOptions.addActionListener(this);
			break;
			case PropertyListener.RESISTANCES:
				resistanceOptions.removeActionListener(this);
				resistanceOptions.setSelectedItem(feature.getResistancesSelected().get(0));
				resistanceOptions.addActionListener(this);
			break;
		}
	}

	private class SelectableNameAndType
	{
		static final String FEAT = "Feat";

		String name;
		String type;

		public SelectableNameAndType(String name, String type)
		{
			this.name = name;
			this.type = type;
		}

		@Override
		public String toString()
		{
			return name;
		}

		@Override
		public boolean equals(Object o)
		{
			if (this == o)
				return true;

			if (o == null || getClass() != o.getClass())
				return false;

			return type == ((SelectableNameAndType) o).type && name == ((SelectableNameAndType) o).name;
		}
	}
}