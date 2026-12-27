package ncb.io;

import static java.util.Map.entry;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.swing.JOptionPane;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBufferedFile;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDDocumentCatalog;
import org.apache.pdfbox.pdmodel.interactive.form.PDAcroForm;
import org.apache.pdfbox.pdmodel.interactive.form.PDField;
import org.apache.pdfbox.pdmodel.interactive.form.PDTextField;

import ncb.data.LeveledText;
import ncb.data.enums.Ability;
import ncb.data.enums.ArmorTraining;
import ncb.data.enums.Skill;
import ncb.data.loadables.CharacterClass;
import ncb.data.loadables.Spell;
import ncb.main.BaseCharacterWindow;
import ncb.main.CharacterSheet;
import ncb.ui.Toast;

public class PdfExporter
{
	private static File TEMPLATE = new File("./resources/Neon-Odyssey-Character-Sheet.pdf");

	private static final String NAME_F = "Character Name", CLASS_F = "Class", SPECIES_F = "Species",
			SUBCLASS_F = "Subclass", FEATURES_F = "Features and Traits", HOMEWORLD_F = "Homeworld", LEVEL_F = "Level",
			AC_F = "Armor", INITIATIVE_F = "Initiative", SPEED_F = "Speed", SIZE_F = "Size", HPCUR_F = "Speed 1",
			HPMAX_F = "HP Max", HDMAX_F = "HD Max", NOTES_F = "Galactic Notes", RESISTANCES_F = "Resistances",
			ENABLE_BTN_VALUE = "Yes";
	private static final Map<Ability, String> ABL_SCORE_FS = Map.of(Ability.Str, "Score STR", Ability.Dex,
			"Score STR 1", Ability.Con, "Score STR 2", Ability.Int, "Score STR 3", Ability.Wis, "Score STR 4",
			Ability.Cha, "Score STR 5");
	private static final Map<Ability, String> ABL_MOD_FS = Map.of(Ability.Str, "Mod STR", Ability.Dex, "Mod STR 1",
			Ability.Con, "Mod STR 2", Ability.Int, "Mod STR 3", Ability.Wis, "Mod STR 4", Ability.Cha, "Mod STR 5");
	private static final Map<Ability, String> ABL_SAVE_FS = Map.of(Ability.Str, "Save STR", Ability.Dex, "Save STR 1",
			Ability.Con, "Save STR 2", Ability.Int, "Save STR 3", Ability.Wis, "Save STR 4", Ability.Cha, "Save STR 5");
	private static final Map<Ability, String> ABL_PROF_FS = Map.of(Ability.Str, "Ability Save", Ability.Dex,
			"Ability Save 1", Ability.Con, "Ability Save 2", Ability.Int, "Ability Save 3", Ability.Wis,
			"Ability Save 4", Ability.Cha, "Ability Save 5");
	private static final String PROF_F = "Score STR 6", PASSPERC_F = "Score STR 7";
	private static final Map<Skill, String> SKILLS_FS = Map.ofEntries(entry(Skill.Acrobatics, "Skill 1"),
			entry(Skill.Animal_Handling, "Skill"), entry(Skill.Arcana, "Skill 3"), entry(Skill.Athletics, "Skill 2"),
			entry(Skill.Computers, "Skill 5"), entry(Skill.Deception, "Skill 4"), entry(Skill.History, "Skill 9"),
			entry(Skill.Insight, "Skill 6"), entry(Skill.Intimidation, "Skill 10"),
			entry(Skill.Investigation, "Skill 7"), entry(Skill.Medicine, "Skill 11"), entry(Skill.Nature, "Skill 8"),
			entry(Skill.Perception, "Skill 15"), entry(Skill.Performance, "Skill 12"),
			entry(Skill.Persuasion, "Skill 16"), entry(Skill.Religion, "Skill 13"),
			entry(Skill.Sleight_of_Hand, "Skill 17"), entry(Skill.Stealth, "Skill 14"),
			entry(Skill.Survival, "Skill 19"), entry(Skill.Technology, "Skill 18"));
	private static final Map<Skill, String> SKILL_PROFS_FS = Map.ofEntries(entry(Skill.Acrobatics, "Skills"),
			entry(Skill.Animal_Handling, "Skills 1"), entry(Skill.Arcana, "Skills 2"),
			entry(Skill.Athletics, "Skills 3"), entry(Skill.Computers, "Skills 4"), entry(Skill.Deception, "Skills 5"),
			entry(Skill.History, "Skills 6"), entry(Skill.Insight, "Skills 7"), entry(Skill.Intimidation, "Skills 8"),
			entry(Skill.Investigation, "Skills 9"), entry(Skill.Medicine, "Skills 10"),
			entry(Skill.Nature, "Skills 11"), entry(Skill.Perception, "Skills 12"),
			entry(Skill.Performance, "Skills 13"), entry(Skill.Persuasion, "Skills 14"),
			entry(Skill.Religion, "Skills 15"), entry(Skill.Sleight_of_Hand, "Skills 16"),
			entry(Skill.Stealth, "Skills 17"), entry(Skill.Survival, "Skills 18"),
			entry(Skill.Technology, "Skills 19"));
	private static final String LANGUAGES_F = "Languages", FEATS_F = "Feats and Professions", EQUIPMENT_F = "Equipment",
			WPROFS_F = "Weapon Proficiencies", TPROFS_F = "Tool Proficiencies", VPROFS_F = "Vehicle Proficiencies",
			APLIGHT_F = "Armor Proficiency 1", APMEDIUM_F = "Armor Proficiency 2", APHEAVY_F = "Armor Proficiency 3",
			APSHIELD_F = "Armor Proficiency 4", SHEETNOTES_F = "Notes";
	private static final String SPELLATK_F = "Spell Attack Bonus", SPELLSAVE_F = "Spell Save DC",
			SPELLMOD_F = "Spellcasting Modifier", SPELLABILITY_INT_F = "Spellcasting Ability 1",
			SPELLABILITY_WIS_F = "Spellcasting Ability 2", SPELLABILITY_CHA_F = "Spellcasting Ability 3",
			SLOTS_PRE_F = "Total ";
	private static final String SPELLNAME_PRE_F = "Spell Name ", SPELLLEVEL_PRE_F = "Spell Level ",
			SPELLCAST_PRE_F = "Spell Casting Time ", SPELLRANGE_PRE_F = "Spell Range ",
			SPELLFEATURES_PRE_F = "Spell Features ", SPELLSCHOOL_PRE_F = "Spell School ",
			SPELLNOTES_PRE_F = "Spell Notes ";
	// The spell rows aren't in index order on the sheet
	private static final List<Integer> SPELLROW_INDEXES = List.of(1, 2, 3, 4, 5, 7, 6, 8, 9, 13, 11, 15, 10, 14, 12, 16,
			17, 21, 19, 23, 18, 22, 20, 24, 25, 29, 27, 31, 26, 30, 28, 32);
	private static final int spellListStart = 1, spellListEnd = 32;

	private static boolean editing = false;
	private static int loadedLevel = 0;

	public static boolean exportCharacterSheet(CharacterSheet c)
	{
		if (c.getName().isBlank())
		{
			System.err.println("Cannot export character with a blank name.");
			return false;
		}

		File folder = BaseCharacterWindow.loadedFolder != null ? BaseCharacterWindow.loadedFolder : new File(".");
		File pdfFile = new File(folder, c.getName() + ".pdf");
		if (pdfFile.exists())
		{
			editing = true;
			loadedLevel = c.getLoadedLevel();
		}

		try (PDDocument pdf = Loader.loadPDF(new RandomAccessReadBufferedFile(editing ? pdfFile : TEMPLATE)))
		{
			PDDocumentCatalog docCatalog = pdf.getDocumentCatalog();
			PDAcroForm acroForm = docCatalog.getAcroForm();

			if (acroForm != null)
			{
				fillAbilityScores(acroForm, c);

				fillBasicCharInfo(acroForm, c);

				fillSkills(acroForm, c);

				fillFeatures(acroForm, c);

				fillProfsAndEquipment(acroForm, c);

				fillFeats(acroForm, c);

				fillCurrencyAndLanguages(acroForm, c);

				fillSpellcastingDetails(acroForm, c);

				fillSpells(acroForm, c);

				fillNotes(acroForm, c);
			}

			// Can't save to the same file we're editing
			pdf.save(c.getName() + (editing ? "-new" : "") + ".pdf");
			pdf.close();
			new Toast("Successfully Exported Character Sheet", Toast.SLOT_2);
		}
		catch (IOException e)
		{
			JOptionPane.showMessageDialog(null, "Failed to export pdf. Most likely it is open in another application.",
					"Export PDF Error", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	private static void fillBasicCharInfo(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		fillField(acroForm, NAME_F, c.getName());
		List<String> classNames = c.getAllCharClasses().stream().map(cls -> cls.getName()).toList();
		fillField(acroForm, CLASS_F, String.join("/", classNames));
		List<String> subclassNames = new ArrayList<>();
		for (CharacterClass cls : c.getAllCharClasses())
		{
			if (cls.getSubclass() != null)
			{
				subclassNames.add(cls.getSubclass().getName());
			}
		}
		if (!subclassNames.isEmpty())
		{
			fillField(acroForm, SUBCLASS_F, String.join("/", subclassNames));
		}
		fillField(acroForm, SPECIES_F, c.getSpecies().getName());
		if (c.getBackground() != null && c.getBackground().getHomeworld() != null)
		{
			fillField(acroForm, HOMEWORLD_F, c.getBackground().getHomeworld().getName());
		}
		fillField(acroForm, LEVEL_F, c.getLevel());

		if (!editing)
		{ // Don't override AC on edit because armor
			fillField(acroForm, AC_F, c.getAC());
		}
		fillField(acroForm, SIZE_F, c.getSpecies().getSize());
		fillField(acroForm, SPEED_F, c.getSpeed());
		fillField(acroForm, INITIATIVE_F, c.getInitiative());

		if (!editing)
		{ // Don't override current HP, it's probably safe, but just in case
			fillField(acroForm, HPCUR_F, c.getMaxHP());
		}
		fillField(acroForm, HPMAX_F, c.getMaxHP());
		fillField(acroForm, HDMAX_F, c.getHitDice());

		List<String> resStrs = c.getAllResistances();
		if (editing)
		{
			appendNonDupes(acroForm, RESISTANCES_F, resStrs, ", ");
		}
		else
		{
			fillField(acroForm, RESISTANCES_F, String.join(", ", resStrs));
		}
	}

	private static void fillAbilityScores(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		for (Ability a : Ability.realValues())
		{
			fillField(acroForm, ABL_SCORE_FS.get(a), c.getTotalAbilityScore(a));
			fillField(acroForm, ABL_MOD_FS.get(a), c.getTotalAbilityMod(a));
			checkField(acroForm, ABL_PROF_FS.get(a), c.saveProficient(a));
			fillField(acroForm, ABL_SAVE_FS.get(a), c.getTotalAbilitySave(a));
		}

		fillField(acroForm, PROF_F, c.getProficiency());
		fillField(acroForm, PASSPERC_F, 10 + c.getSkillTotal(Skill.Perception));
	}

	private static void fillSkills(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		for (Skill s : Skill.realValues())
		{
			checkField(acroForm, SKILL_PROFS_FS.get(s), c.skillProficient(s));
			fillField(acroForm, SKILLS_FS.get(s), c.getSkillTotal(s));
		}
	}

	private static void fillFeatures(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		List<LeveledText> featureStrings = c.getFeatureStrings();
		if (editing)
		{
			appendNotPresentOrNew(acroForm, FEATURES_F, featureStrings, System.lineSeparator());
		}
		else
		{
			fillField(acroForm, FEATURES_F,
					String.join(System.lineSeparator(), featureStrings.stream().map(fs -> fs.getText()).toList()));
		}
	}

	private static void fillProfsAndEquipment(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		if (editing)
		{
			List<LeveledText> wepStrs = c.getAllWeaponProfTexts();
			List<LeveledText> toolStrs = c.getAllToolProfTexts();
			List<LeveledText> vehStrs = c.getAllVehicleProfsSelectedTexts();
			appendNew(acroForm, WPROFS_F, wepStrs, ", ");
			appendNew(acroForm, TPROFS_F, toolStrs, ", ");
			appendNew(acroForm, VPROFS_F, vehStrs, ", ");
		}
		else
		{
			List<String> wepStrs = c.getAllWeaponProfs().stream().map(w -> w.getText()).toList();
			List<String> toolStrs = c.getAllToolProfs().stream().map(t -> t.getName()).toList();
			List<String> vehStrs = c.getAllVehicleProfsSelected().stream().map(v -> v.getName()).toList();
			fillField(acroForm, WPROFS_F, String.join(", ", wepStrs));
			fillField(acroForm, TPROFS_F, String.join(", ", toolStrs));
			fillField(acroForm, VPROFS_F, String.join(", ", vehStrs));
		}

		List<ArmorTraining> armorProfs = c.getAllArmorProfs();
		if (armorProfs.contains(ArmorTraining.Light))
		{
			checkField(acroForm, APLIGHT_F, true);
		}
		if (armorProfs.contains(ArmorTraining.Medium))
		{
			checkField(acroForm, APMEDIUM_F, true);
		}
		if (armorProfs.contains(ArmorTraining.Heavy))
		{
			checkField(acroForm, APHEAVY_F, true);
		}
		if (armorProfs.contains(ArmorTraining.Shields))
		{
			checkField(acroForm, APSHIELD_F, true);
		}

		if (!editing)
		{
			fillField(acroForm, EQUIPMENT_F, c.getEquipmentItems());
		}
	}

	private static void fillFeats(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		List<LeveledText> featStrs = c.getFeatStrings();

		if (editing)
		{
			appendNotPresentOrNew(acroForm, FEATS_F, featStrs, System.lineSeparator());
		}
		else
		{
			fillField(acroForm, FEATS_F,
					String.join(System.lineSeparator(), featStrs.stream().map(ft -> ft.getText()).toList()));
		}
	}

	private static void fillCurrencyAndLanguages(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		if (!editing)
		{
			fillField(acroForm, NOTES_F, c.getAllNotes());
		}

		List<String> langStrs = c.getAllLanguages().stream().map(l -> l.toString()).toList();
		if (editing)
		{
			appendNonDupes(acroForm, LANGUAGES_F, langStrs, System.lineSeparator());
		}
		else
		{
			fillField(acroForm, LANGUAGES_F, String.join(System.lineSeparator(), langStrs));
		}
	}

	private static void fillSpellcastingDetails(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		if (c.isSpellcaster())
		{
			Ability spellcastingAbility = c.getSpellcastingAbility();
			int sam = c.getTotalAbilityMod(spellcastingAbility);

			switch (spellcastingAbility)
			{
				case Int:
					checkField(acroForm, SPELLABILITY_INT_F, true);
				break;
				case Wis:
					checkField(acroForm, SPELLABILITY_WIS_F, true);
				break;
				case Cha:
					checkField(acroForm, SPELLABILITY_CHA_F, true);
				break;
				default:
					System.err.println("Got unknown spellcasting ability " + spellcastingAbility);
			}

			fillField(acroForm, SPELLMOD_F, sam);
			fillField(acroForm, SPELLATK_F, sam + c.getProficiency());
			fillField(acroForm, SPELLSAVE_F, 8 + sam + c.getProficiency());

			// No such thing as 0th level spell slots
			for (int i = 1; i <= 9; i++)
			{
				int slotCount = c.getSpellSlots(i);

				if (slotCount > 0)
				{
					fillField(acroForm, SLOTS_PRE_F + i, slotCount);
				}
			}
		}
	}

	private static void fillSpells(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		List<Spell> spells = c.getAllSpells();
		spells.sort(Comparator.comparingInt(Spell::getLevel));
		for (int i = 0; i <= (spellListEnd - spellListStart); i++)
		{
			if (i >= spells.size())
			{
				break;
			}

			Spell s = spells.get(i);
			fillField(acroForm, SPELLLEVEL_PRE_F + SPELLROW_INDEXES.get(i),
					(s.getLevel() == 0 ? "C" : "" + s.getLevel()));
			fillField(acroForm, SPELLNAME_PRE_F + SPELLROW_INDEXES.get(i), s.getName());
			fillField(acroForm, SPELLCAST_PRE_F + SPELLROW_INDEXES.get(i), s.getCastTime());
			fillField(acroForm, SPELLRANGE_PRE_F + SPELLROW_INDEXES.get(i), s.getRange());
			fillField(acroForm, SPELLFEATURES_PRE_F + SPELLROW_INDEXES.get(i), getSpellFeatures(s));
			fillField(acroForm, SPELLSCHOOL_PRE_F + SPELLROW_INDEXES.get(i), s.getSchool());
			fillField(acroForm, SPELLNOTES_PRE_F + SPELLROW_INDEXES.get(i), s.getNotes());
		}
	}

	private static String getSpellFeatures(Spell s)
	{
		List<String> features = new ArrayList<>();

		if (s.isConcentration())
		{
			features.add("(C)");
		}
		if (s.isRitual())
		{
			features.add("(R)");
		}
		features.add(s.getComponents());

		return String.join(" ", features);
	}

	private static void fillNotes(PDAcroForm acroForm, CharacterSheet c) throws IOException
	{
		List<LeveledText> notes = c.getSheetNotes();

		if (!notes.isEmpty())
		{
			// For some reason the notes field in the sheet uses a non-standard font so we
			// have to override it
			PDField field = acroForm.getField(SHEETNOTES_F);
			if (field instanceof PDTextField)
			{
				if (editing)
				{
					// If editing, only append notes gained since the loaded level
					appendField(acroForm, SHEETNOTES_F, String.join(", ",
							notes.stream().filter(n -> n.getLvl() > loadedLevel).map(n -> n.getText()).toList()));
				}
				else
				{
					((PDTextField) field).setDefaultAppearance("/Helv 12 Tf 0 g");
					fillField(acroForm, SHEETNOTES_F, String.join(", ", notes.stream().map(n -> n.getText()).toList()));
				}
			}
		}
	}

	private static void fillField(PDAcroForm form, String fieldName, int value) throws IOException
	{
		fillField(form, fieldName, "" + value);
	}

	private static void fillField(PDAcroForm form, String fieldName, String value) throws IOException
	{
		if (value != null && !value.isBlank())
		{
			form.getField(fieldName).setValue(value);
		}
	}

	private static void appendNonDupes(PDAcroForm form, String fieldName, List<String> values, String joiner)
			throws IOException
	{
		if (values != null && !values.isEmpty())
		{
			try
			{
				PDField field = form.getField(fieldName);
				String cur = field.getValueAsString();
				if (cur == null)
				{
					cur = "";
				}
				List<String> vals = new ArrayList<>();
				vals.addAll(Arrays.asList(cur.split(joiner)).stream().map(s -> s.trim()).toList());
				values.forEach(v ->
				{
					if (!v.isBlank() && !vals.contains(v))
					{
						vals.add(v);
					}
				});
				field.setValue(String.join(joiner, vals));
			}
			catch (Exception e)
			{
				System.err.println("Got an error while appending: ");
				e.printStackTrace();
			}
		}
	}

	private static void appendNotPresentOrNew(PDAcroForm form, String fieldName, List<LeveledText> values,
			String joiner) throws IOException
	{
		if (values != null && !values.isEmpty())
		{
			try
			{
				PDField field = form.getField(fieldName);
				String cur = field.getValueAsString();
				if (cur == null)
				{
					cur = "";
				}
				List<String> vals = new ArrayList<>();
				vals.addAll(Arrays.asList(cur.split(joiner)).stream().map(s -> s.trim()).toList());
				values.forEach(v ->
				{
					if (!vals.stream().anyMatch(val -> val.contains(v.getName())) || v.getLvl() > loadedLevel)
					{
						vals.add(v.getText());
					}
				});
				field.setValue(String.join(joiner, vals));
			}
			catch (Exception e)
			{
				System.err.println("Got an error while appending: ");
				e.printStackTrace();
			}
		}
	}

	private static void appendNew(PDAcroForm form, String fieldName, List<LeveledText> values, String joiner)
			throws IOException
	{
		if (values != null && !values.isEmpty())
		{
			try
			{
				PDField field = form.getField(fieldName);
				String cur = field.getValueAsString();
				if (cur == null)
				{
					cur = "";
				}
				List<String> vals = new ArrayList<>();
				vals.addAll(Arrays.asList(cur.split(joiner)).stream().map(s -> s.trim()).toList());
				values.forEach(v ->
				{
					if (v.getLvl() > loadedLevel)
					{
						vals.add(v.getText());
					}
				});
				field.setValue(String.join(joiner, vals));
			}
			catch (Exception e)
			{
				System.err.println("Got an error while appending: ");
				e.printStackTrace();
			}
		}
	}

	private static void appendField(PDAcroForm form, String fieldName, String value) throws IOException
	{
		if (value != null && !value.isBlank())
		{
			try
			{
				PDField field = form.getField(fieldName);
				String cur = field.getValueAsString();
				if (cur == null)
				{
					cur = "";
				}
				field.setValue(cur + value);
			}
			catch (Exception e)
			{
				System.err.println("Got an error while appending: ");
				e.printStackTrace();
			}
		}
	}

	private static void checkField(PDAcroForm form, String fieldName, boolean value) throws IOException
	{
		if (value)
		{
			form.getField(fieldName).setValue(ENABLE_BTN_VALUE);
		}
	}
}
