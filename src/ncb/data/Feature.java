package ncb.data;

import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;

import ncb.data.enums.Ability;
import ncb.data.enums.ArmorTraining;
import ncb.data.enums.DamageType;
import ncb.data.enums.Skill;
import ncb.data.enums.VehicleSelectionType;
import ncb.data.interfaces.AlertsChanges;
import ncb.data.interfaces.Customizable;
import ncb.data.interfaces.GetAll;
import ncb.data.interfaces.HasConfig;
import ncb.data.interfaces.HasState;
import ncb.data.loadables.Feat;
import ncb.data.loadables.Language;
import ncb.data.loadables.Selectable;
import ncb.data.loadables.Spell;
import ncb.data.loadables.SpellList;
import ncb.data.loadables.Tool;
import ncb.data.loadables.VehicleClass;
import ncb.main.PropertyListener;

// When adding new options make sure you add them to all relevant locations:
//- One of Config or State variables
//- Getter/Setter in same location
//- One of Config or State loader
//- Duplication constructor at bottom of file
public class Feature implements AlertsChanges, HasState, HasConfig, GetAll, Cloneable
{
	private PropertyChangeSupport pcs = new PropertyChangeSupport(this);
	private Customizable parent;

	@Override
	public PropertyChangeSupport getPCS()
	{
		return pcs;
	}

	@Override
	public Customizable getParent()
	{
		if (isCopy)
		{
			return original.parent;
		}
		else
		{
			return parent;
		}
	}

	@Override
	public void setParent(Customizable p)
	{
		if (isCopy)
		{
			original.setParent(p);
		}
		else
		{
			this.parent = p;
		}
	}

	public int getTopLevel()
	{
		Customizable parent = getParent();
		if (parent == null)
		{
			return getLevel();
		}
		else
		{
			if (parent instanceof Feature)
			{
				return ((Feature) parent).getTopLevel();
			}
		}
		return 1;
	}

	public Feature()
	{
		super();
		addPropertyChangeListener(PropertyListener.getListener());
	}

	public Feature(String name)
	{
		this();
		this.name = name;
	}

	@Override
	public List<? extends GetAll> getChildren()
	{
		List<Feature> children = new ArrayList<>();
		if (selected != null)
		{
			children.add(getSelected());
		}
		if (feat != null)
		{
			children.add(getFeat());
		}
		return children;
	}

	public List<String> getFeatureNamesAtLevel(int lvl)
	{
		List<String> names = new ArrayList<>();
		if (this.getHighestFeature(lvl).getLevel() == lvl)
		{
			names.add(getName());
		}
		if (selected != null)
		{
			names.addAll(selected.getFeatureNamesAtLevel(lvl));
		}
		if (feat != null)
		{
			names.addAll(feat.getFeatureNamesAtLevel(lvl));
		}

		return names;
	}

	@Override
	public String toString()
	{
		return name;
	}

	// Configuration
	private int id = -1;
	private String name = "";
	private int level = 1;
	private String text = "";
	private String sheetNotes = "";
	private int speed = 0;
	private int lvl1Hp = 0;
	private int allLvlHp = 0;
	private boolean halfProfAll = false;
	private boolean initProf = false;
	private final List<Ability> saveProfs = new ArrayList<>();
	private final List<WeaponProf> weaponProfs = new ArrayList<>();
	private final List<Tool> tools = new ArrayList<>();
	private final List<String> toolOptions = new ArrayList<>();
	private VehicleSelectionType vehSelType = VehicleSelectionType.NONE;
	private final List<ArmorTraining> armorTrains = new ArrayList<>();
	private final List<Skill> skillProfs = new ArrayList<>();
	private final List<Skill> skillExps = new ArrayList<>();
	private final List<Spell> freeSpells = new ArrayList<>();
	private final List<Language> freeLangs = new ArrayList<>();
	private final List<DamageType> freeRes = new ArrayList<>();
	private final List<Ability> ACAbilities = new ArrayList<>();
	private final List<DamageType> optResistances = new ArrayList<>();
	private int optResistancesCount = 0;
	private final List<Skill> skillOptions = new ArrayList<>();
	private int skillCount = 0;
	private final List<Skill> optSkillExps = new ArrayList<>();
	private int optSkillExpsCount = 0;
	private final List<String> langOptionNames = new ArrayList<>();
	private int langSelectCount = 0;
	private final List<Spell> optSpellChoices = new ArrayList<>();
	private String optSelectableType = "";
	private String featTrait = "";
	private final List<String> featNames = new ArrayList<>();
	private boolean isAbilityScoreIncrease = false;
	private boolean optFeatIgnoreReqs = false;
	private final Map<String, DamageType> resistanceByHomeworldTrait = new HashMap<>();
	private final Map<Skill, Ability> skillsAddExtraAbility = new HashMap<>();
	private final Map<Integer, List<SpellChoice>> spellChoices = new HashMap<>(); // TODO Split this config and state
	private final List<Feature> upgrades = new ArrayList<>();
	private final List<Ability> initAbilities = new ArrayList<>();
	private final List<Skill> skillsOptsToAddExtraAbl = new ArrayList<>();
	private Ability extraAblForSkillOpt = null;
	private final List<Skill> profOrExp = new ArrayList<>();
	private final List<AbilityIncrease> increasesAbilities = new ArrayList<>();
	private final List<AbilityIncrease> abilityIncreaseOptions = new ArrayList<>();
	private final List<SpellList> addExtraSpellLists = new ArrayList<>();

	@Override
	public int getId()
	{
		return id;
	}

	public void setId(int id)
	{
		updateConfig(this.id, id, (v) ->
		{
			this.id = v;
		});
	}

	public String getName()
	{
		return name;
	}

	public void setName(String name)
	{
		updateConfig(this.name, name, (v) ->
		{
			this.name = v;
		});
	}

	public int getLevel()
	{
		return level;
	}

	public void setLevel(int level)
	{
		updateConfig(this.level, level, (v) ->
		{
			this.level = v;
		});
	}

	public String getText()
	{
		return text;
	}

	public void setText(String text)
	{
		updateConfig(this.text, text, (v) ->
		{
			this.text = v;
		});
	}

	public String getSheetNotesText()
	{
		return sheetNotes;
	}

	public LeveledText getSheetNotes()
	{
		if (sheetNotes.isBlank())
		{
			return null;
		}
		else
		{
			return new LeveledText(level, getName(), sheetNotes);
		}
	}

	public void setSheetNotes(String notes)
	{
		updateConfig(this.sheetNotes, notes, (v) ->
		{
			this.sheetNotes = v;
		});
	}

	public int getSpeedMod()
	{
		return speed;
	}

	public void setSpeedMod(int speed)
	{
		updateConfig(this.speed, speed, (v) ->
		{
			this.speed = v;
		});
	}

	public int getExtraHPLvl1()
	{
		return lvl1Hp;
	}

	public void setExtraHPLvl1(int hp)
	{
		updateConfig(lvl1Hp, hp, (v) ->
		{
			this.lvl1Hp = v;
		});
	}

	public int getExtraHPPerLevel()
	{
		return allLvlHp;
	}

	public void setExtraHPPerLevel(int hp)
	{
		updateConfig(allLvlHp, hp, (v) ->
		{
			this.allLvlHp = v;
		});
	}

	public boolean givesHalfProfAll()
	{
		return halfProfAll;
	}

	public void setHalfProfAll(boolean b)
	{
		updateConfig(halfProfAll, b, (v) ->
		{
			this.halfProfAll = v;
		});
	}

	public boolean givesProfToInit()
	{
		return initProf;
	}

	public void setProfToInit(boolean b)
	{
		updateConfig(initProf, b, (v) ->
		{
			this.initProf = v;
		});
	}

	public List<Ability> getSaveProfs()
	{
		return new ArrayList<>(saveProfs);
	}

	public void setSaveProfs(List<Ability> saves)
	{
		updateConfig(saveProfs, saves, (v) ->
		{
			this.saveProfs.clear();
			this.saveProfs.addAll(v);
		});
	}

	public List<WeaponProf> getWeaponProfs()
	{
		return new ArrayList<>(weaponProfs);
	}

	public List<LeveledText> getWeaponProfTexts()
	{
		return getWeaponProfs().stream().map(w -> new LeveledText(level, name, w.getText())).toList();
	}

	public void setWeaponProfs(List<WeaponProf> weapons)
	{
		updateConfig(weaponProfs, weapons, (v) ->
		{
			this.weaponProfs.clear();
			this.weaponProfs.addAll(v);
		});
	}

	public List<Tool> getToolProfs()
	{
		return new ArrayList<>(tools);
	}

	public List<LeveledText> getToolProfTexts()
	{
		return getToolProfs().stream().map(t -> new LeveledText(level, name, t.getName())).toList();
	}

	public void setToolProfs(List<Tool> tools)
	{
		updateConfig(this.tools, tools, (v) ->
		{
			this.tools.clear();
			this.tools.addAll(v);
		});
	}

	public List<String> getToolOptions()
	{
		return new ArrayList<>(toolOptions);
	}

	public void setToolOptions(List<String> toolOptions)
	{
		updateConfig(this.toolOptions, toolOptions, (v) ->
		{
			this.toolOptions.clear();
			this.toolOptions.addAll(v);
		});
	}

	public VehicleSelectionType getVehicleSelectionType()
	{
		return vehSelType;
	}

	public void setVehicleSelectionType(VehicleSelectionType s)
	{
		this.updateConfig(vehSelType, s, (v) ->
		{
			this.vehSelType = v;
		});
	}

	public List<ArmorTraining> getArmorProfs()
	{
		return new ArrayList<>(armorTrains);
	}

	public void setArmorProfs(List<ArmorTraining> armor)
	{
		updateConfig(armorTrains, armor, (v) ->
		{
			this.armorTrains.clear();
			this.armorTrains.addAll(v);
		});
	}

	public List<Skill> getSkillsGranted()
	{
		return new ArrayList<>(skillProfs);
	}

	public void setSkillsGranted(List<Skill> skills)
	{
		updateConfig(skillProfs, skills, (v) ->
		{
			this.skillProfs.clear();
			this.skillProfs.addAll(v);
		});
	}

	public List<Skill> getSkillExpsGranted()
	{
		return new ArrayList<>(skillExps);
	}

	public void setSkillExpsGranted(List<Skill> skills)
	{
		updateConfig(skillExps, skills, (v) ->
		{
			this.skillExps.clear();
			this.skillExps.addAll(v);
		});
	}

	public List<Spell> getSpellsGranted()
	{
		return new ArrayList<>(freeSpells);
	}

	public void setSpellsGranted(List<Spell> spells)
	{
		updateConfig(freeSpells, spells, (v) ->
		{
			this.freeSpells.clear();
			this.freeSpells.addAll(v);
		});
	}

	public List<Language> getLanguagesGranted()
	{
		return new ArrayList<>(freeLangs);
	}

	public void setLanguagesGranted(List<Language> langs)
	{
		updateConfig(freeLangs, langs, (v) ->
		{
			this.freeLangs.clear();
			this.freeLangs.addAll(v);
		});
	}

	public List<DamageType> getResistancesGranted()
	{
		return new ArrayList<>(freeRes);
	}

	public void setResistancesGranted(List<DamageType> res)
	{
		updateConfig(freeRes, res, (v) ->
		{
			this.freeRes.clear();
			this.freeRes.addAll(v);
		});
	}

	public List<Ability> getAbilitiesToAC()
	{
		return new ArrayList<>(ACAbilities);
	}

	public void setAbilitiesToAC(List<Ability> abilities)
	{
		updateConfig(ACAbilities, abilities, (v) ->
		{
			this.ACAbilities.clear();
			this.ACAbilities.addAll(v);
		});
	}

	public List<DamageType> getResistanceOptions()
	{
		return new ArrayList<>(optResistances);
	}

	public void setResistanceOptions(List<DamageType> res)
	{
		updateConfig(optResistances, res, (v) ->
		{
			this.optResistances.clear();
			this.optResistances.addAll(v);
		});
	}

	public int getResistanceOptionsCount()
	{
		return optResistancesCount;
	}

	public void setResistanceOptionsCount(int count)
	{
		updateConfig(optResistancesCount, count, (v) ->
		{
			this.optResistancesCount = v;
		});
	}

	public List<Skill> getSkillSelectionOptions()
	{
		return new ArrayList<>(skillOptions);
	}

	public void setSkillSelectionOptions(List<Skill> skills)
	{
		updateConfig(skillOptions, skills, (v) ->
		{
			this.skillOptions.clear();
			this.skillOptions.addAll(v);
		});
	}

	public int getSkillSelectionCount()
	{
		return skillCount;
	}

	public void setSkillSelectionCount(int count)
	{
		updateConfig(skillCount, count, (v) ->
		{
			this.skillCount = v;
		});
	}

	public List<Skill> getSkillExpertOptions()
	{
		return new ArrayList<>(optSkillExps);
	}

	public void setSkillExpertOptions(List<Skill> skills)
	{
		updateConfig(optSkillExps, skills, (v) ->
		{
			this.optSkillExps.clear();
			this.optSkillExps.addAll(v);
		});
	}

	public int getSkillExpertCount()
	{
		return optSkillExpsCount;
	}

	public void setSkillExpertCount(int count)
	{
		updateConfig(optSkillExpsCount, count, (v) ->
		{
			this.optSkillExpsCount = v;
		});
	}

	public List<Language> getLanguageSelectionOptions()
	{
		return this.langOptionNames.contains("Any") ? Language.getAllLanguages()
				: langOptionNames.stream().map(n -> Language.getByName(n)).toList();
	}

	public void setLanguageSelectionOptions(List<String> langs)
	{
		updateConfig(langOptionNames, langs, (v) ->
		{
			this.langOptionNames.clear();
			this.langOptionNames.addAll(v);
		});
	}

	public int getLanguageSelectionCount()
	{
		return langSelectCount;
	}

	public void setLanguageSelectionCount(int count)
	{
		updateConfig(langSelectCount, count, (v) ->
		{
			this.langSelectCount = v;
		});
	}

	public List<Spell> getSpecificSpellChoices()
	{
		return new ArrayList<>(optSpellChoices);
	}

	public void setSpecificSpellChoices(List<Spell> spells)
	{
		updateConfig(optSpellChoices, spells, (v) ->
		{
			this.optSpellChoices.clear();
			this.optSpellChoices.addAll(v);
		});
	}

	public String getSelectableName()
	{
		return optSelectableType;
	}

	public void setSelectableName(String name)
	{
		updateConfig(optSelectableType, name, (v) ->
		{
			this.optSelectableType = v;
		});
	}

	public String getFeatTraitName()
	{
		return featTrait;
	}

	public void setFeatTraitName(String name)
	{
		updateConfig(featTrait, name, (v) ->
		{
			this.featTrait = v;
		});
	}

	public boolean featIgnoresPrereqs()
	{
		return optFeatIgnoreReqs;
	}

	public void setFeatIgnoresPrereqs(boolean b)
	{
		updateConfig(optFeatIgnoreReqs, b, (v) ->
		{
			this.optFeatIgnoreReqs = v;
		});
	}

	public List<String> getSpecificFeatNames()
	{
		return featNames;
	}

	public List<Feat> getSpecificFeats()
	{
		return featNames.stream().map(fn -> Feat.getByName(fn)).collect(Collectors.toList());
	}

	public void setSpecificFeats(List<Feat> feats)
	{
		updateConfig(featNames, feats.stream().map(f -> f.getName()).collect(Collectors.toList()), (v) ->
		{
			this.featNames.clear();
			this.featNames.addAll(v);
		});
	}

	public boolean isAbilityScoreIncrease()
	{
		return isAbilityScoreIncrease;
	}

	public void setIsAbilityScoreIncrease(boolean b)
	{
		updateConfig(isAbilityScoreIncrease, b, (v) ->
		{
			this.isAbilityScoreIncrease = v;
		});
	}

	public Map<String, DamageType> getResistancesByHomeworld()
	{
		return new HashMap<>(resistanceByHomeworldTrait);
	}

	public void setResistancesByHomeworld(Map<String, DamageType> resByHome)
	{
		updateMapConfig(resistanceByHomeworldTrait, resByHome, (v) ->
		{
			resistanceByHomeworldTrait.clear();
			resistanceByHomeworldTrait.putAll(v);
		});
	}

	public Map<Skill, Ability> getAbilitiesAddToSkills()
	{
		return new HashMap<>(skillsAddExtraAbility);
	}

	public void setAbilitiesAddToSkills(Map<Skill, Ability> sToA)
	{
		updateMapConfig(skillsAddExtraAbility, sToA, (v) ->
		{
			skillsAddExtraAbility.clear();
			skillsAddExtraAbility.putAll(v);
		});
	}

	public Map<Integer, List<SpellChoice>> getSpellChoices()
	{
		return new HashMap<>(spellChoices);
	}

	public void setSpellChoices(Map<Integer, List<SpellChoice>> spellChoices)
	{
		updateMapConfig(this.spellChoices, spellChoices, (v) ->
		{
			spellChoices.clear();
			spellChoices.putAll(v);
		});
	}

	public List<Spell> getSpellsChosen()
	{
		List<Spell> chosen = new ArrayList<>();
		spellChoices.values().forEach(scs -> scs.forEach(sc -> chosen.add(sc.getSpell())));
		return chosen;
	}

	public List<Feature> getUpgrades()
	{
		return new ArrayList<>(upgrades);
	}

	public void addUpgrade()
	{
		upgrades.add(new Feature(upgrades.isEmpty() ? this : upgrades.get(upgrades.size() - 1)));
		setCustom(true);
	}

	public void removeUpgrade()
	{
		if (!upgrades.isEmpty())
		{
			upgrades.remove(upgrades.size() - 1);
			setCustom(true);
		}
	}

	public boolean hasUpgradeAt(int lvl)
	{
		return upgrades.stream().anyMatch(f -> f.getLevel() == lvl);
	}

	public Feature getHighestFeature(int lvl)
	{
		Feature max = this;
		for (Feature f : upgrades)
		{
			if (f.getLevel() <= lvl && f.getLevel() > max.getLevel())
			{
				max = f;
			}
		}
		return max;
	}

	public List<Ability> getInitAbilities()
	{
		return new ArrayList<>(initAbilities);
	}

	public void setInitAbilities(List<Ability> abls)
	{
		updateConfig(this.initAbilities, abls, (v) ->
		{
			initAbilities.clear();
			initAbilities.addAll(v);
		});
	}

	public List<Skill> getSkillsWAblSkills()
	{
		return new ArrayList<>(skillsOptsToAddExtraAbl);
	}

	public Ability getSkillsWAblAbility()
	{
		return extraAblForSkillOpt;
	}

	public void setSkillsWAbl(List<Skill> skills, Ability abl)
	{
		if (!skillsOptsToAddExtraAbl.equals(skills) || ((extraAblForSkillOpt == null)
				|| (extraAblForSkillOpt != abl && extraAblForSkillOpt.name().equals(abl.name()))))
		{
			skillsOptsToAddExtraAbl.clear();
			skillsOptsToAddExtraAbl.addAll(skills);
			extraAblForSkillOpt = abl;
			setCustom(true);
		}
	}

	public List<Skill> getSkillProfOrExpertise()
	{
		return new ArrayList<>(profOrExp);
	}

	public void setSkillProfOrExpertise(List<Skill> skills)
	{
		updateConfig(this.profOrExp, skills, (v) ->
		{
			profOrExp.clear();
			profOrExp.addAll(v);
		});
	}

	public List<AbilityIncrease> getIncreasedAbilities()
	{
		return new ArrayList<>(increasesAbilities);
	}

	public void setIncreasedAbilities(List<AbilityIncrease> abl)
	{
		updateConfig(increasesAbilities, abl, (v) ->
		{
			increasesAbilities.clear();
			increasesAbilities.addAll(v);
		});
	}

	public void setIncreasedAbilityMaxes(int max)
	{
		if (!increasesAbilities.isEmpty() && increasesAbilities.get(0).getMax() != max)
		{
			for (AbilityIncrease ai : increasesAbilities)
			{
				ai.setMax(max);
			}
			setCustom(true);
		}
	}

	public List<AbilityIncrease> getAbilityIncreaseOptions()
	{
		return new ArrayList<>(abilityIncreaseOptions);
	}

	public void setAbilityIncreaseOptions(List<AbilityIncrease> abl)
	{
		updateConfig(abilityIncreaseOptions, abl, (v) ->
		{
			abilityIncreaseOptions.clear();
			abilityIncreaseOptions.addAll(v);
		});
	}

	public List<SpellList> getExtraSpellLists()
	{
		return new ArrayList<>(addExtraSpellLists);
	}

	public void setExtraSpellLists(List<SpellList> lists)
	{
		updateConfig(addExtraSpellLists, lists, (v) ->
		{
			addExtraSpellLists.clear();
			addExtraSpellLists.addAll(v);
		});
	}

	@Override
	public JSONObject saveConfig()
	{
		JSONObject json = new JSONObject();

		json = putInt(json, "id", id);
		json = putStr(json, "name", name);
		json = putInt(json, "level", level);
		json = putStr(json, "text", text);
		json = putInt(json, "speedMod", speed);
		json = putStr(json, "sheetNotes", sheetNotes);
		json = putInt(json, "extraHPPerLevel", allLvlHp);
		json = putInt(json, "extraHPLvl1", lvl1Hp);
		json = putBool(json, "halfProfAll", halfProfAll);
		json = putBool(json, "profInit", initProf);
		json = putList(json, "saves", saveProfs);
		json = putObjList(json, "weapons", weaponProfs.stream().map(w -> w.getConfig()).toList());
		json = putList(json, "tools", tools.stream().map(t -> t.getName()).toList());
		json = putList(json, "toolOpts", toolOptions);
		if (vehSelType != VehicleSelectionType.NONE)
		{
			json = putStr(json, "vehSelType", vehSelType.name());
		}
		json = putList(json, "armor", armorTrains);
		json = putList(json, "skills", skillProfs);
		json = putList(json, "skillExps", skillExps);
		json = putObjList(json, "grantsSpells", freeSpells.stream().map(s -> Spell.saveToJSONObject(s)).toList());
		json = putList(json, "langs", freeLangs);
		json = putList(json, "res", freeRes.stream().map(r -> r.toString()).toList());
		json = putList(json, "acAbilities", ACAbilities);
		json = putList(json, "resOptions", optResistances);
		json = putList(json, "skillOptions", skillOptions);
		json = putInt(json, "skillCount", skillCount);
		json = putList(json, "skillExpertOptions", optSkillExps);
		json = putInt(json, "skillExpertCount", optSkillExpsCount);
		json = putList(json, "langOptions", langOptionNames);
		json = putInt(json, "langSelectCount", langSelectCount);
		json = putStr(json, "selectable", optSelectableType);
		json = putStr(json, "featTrait", featTrait);
		json = putBool(json, "featIgnores", optFeatIgnoreReqs);
		json = putObjList(json, "specificSpells",
				optSpellChoices.stream().map(s -> Spell.saveToJSONObject(s)).toList());
		json = putMap(json, "resHome", resistanceByHomeworldTrait.entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().toString())), "trait", "res");
		// Custom object shape
		if (!spellChoices.isEmpty())
		{
			JSONArray scArr = new JSONArray();
			for (Map.Entry<Integer, List<SpellChoice>> sce : spellChoices.entrySet())
			{
				JSONObject sc = new JSONObject();
				sc.put("level", sce.getKey());
				sc.put("count", sce.getValue().size());
				sc.put("spellList", sce.getValue().get(0).getSpellList().getName());
				scArr.put(sc);
			}
			json.put("spellChoices", scArr);
		}
		json = putMap(json, "addAbilitiesToSkills",
				skillsAddExtraAbility.entrySet().stream()
						.collect(Collectors.toMap(e -> e.getKey().toString(), e -> e.getValue().toString())),
				"skill", "ability");
		json = putObjList(json, "upgrades", upgrades.stream().map(u -> u.saveConfig()).toList());
		json = putList(json, "initAbilities", initAbilities.stream().map(a -> a.toString()).toList());
		json = putList(json, "skillsWExtraAbl", skillsOptsToAddExtraAbl.stream().map(s -> s.toString()).toList());
		json = putStr(json, "extraAblForSkillChoices",
				extraAblForSkillOpt == null ? "" : extraAblForSkillOpt.toString());
		json = putList(json, "profOrExp", profOrExp.stream().map(s -> s.toString()).toList());
		json = putObjList(json, "increasesAbilities", increasesAbilities.stream().map(ia -> ia.saveConfig()).toList());
		json = putObjList(json, "abilityIncreaseOptions",
				abilityIncreaseOptions.stream().map(ia -> ia.saveConfig()).toList());
		json = putList(json, "extraSpellLists", addExtraSpellLists.stream().map(sl -> sl.getName()).toList());
		json = putList(json, "specificFeatNames", featNames);
		json = putBool(json, "ablInc", isAbilityScoreIncrease);

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		id = data.optInt("id", -1);
		name = data.getString("name");
		level = data.optInt("level", 1); // Level defaults to 1 instead of the typical 0
		text = data.optString("text", "");
		speed = data.optInt("speedMod", 0);
		sheetNotes = data.optString("sheetNotes", "");
		allLvlHp = data.optInt("extraHPPerLevel", 0);
		lvl1Hp = data.optInt("extraHPLvl1", 0);
		halfProfAll = data.optBoolean("halfProfAll", false);
		initProf = data.optBoolean("profInit", false);
		saveProfs.clear();
		saveProfs.addAll(getList(data, "saves").stream().map(s -> Ability.valueOf(s)).toList());
		weaponProfs.clear();
		try
		{
			weaponProfs.addAll(getObjList(data, "weapons").stream().map(weps -> new WeaponProf(weps)).toList());
		}
		catch (Exception e)
		{
		} // Old weapon profs, discard
		tools.clear();
		tools.addAll(getList(data, "tools").stream().map(s -> Tool.getByName(s)).toList());
		toolOptions.clear();
		toolOptions.addAll(getList(data, "toolOpts"));
		vehSelType = VehicleSelectionType.valueOf(data.optString("vehSelType", VehicleSelectionType.NONE.name()));
		armorTrains.clear();
		armorTrains.addAll(getList(data, "armor").stream().map(s -> ArmorTraining.valueOf(s)).toList());
		skillProfs.clear();
		skillProfs.addAll(getList(data, "skills").stream().map(s -> Skill.skillByName(s)).toList());
		skillExps.clear();
		skillExps.addAll(getList(data, "skillExps").stream().map(s -> Skill.skillByName(s)).toList());
		freeSpells.clear();
		freeSpells.addAll(getObjList(data, "grantsSpells").stream().map(o -> Spell.getFromJSONObject(o)).toList());
		freeLangs.clear();
		freeLangs.addAll(getList(data, "langs").stream().map(l -> Language.getByName(l)).toList());
		freeRes.clear();
		freeRes.addAll(getList(data, "res").stream().map(r -> DamageType.typeFromStr(r)).toList());
		ACAbilities.clear();
		ACAbilities.addAll(getList(data, "acAbilities").stream().map(s -> Ability.valueOf(s)).toList());
		optResistances.clear();
		optResistances.addAll(getList(data, "resOptions").stream().map(r -> DamageType.typeFromStr(r)).toList());
		skillOptions.clear();
		skillOptions.addAll(getList(data, "skillOptions").stream().map(s -> Skill.skillByName(s)).toList());
		skillCount = data.optInt("skillCount", 0);
		optSkillExps.clear();
		optSkillExps.addAll(getList(data, "skillExpertOptions").stream().map(s -> Skill.skillByName(s)).toList());
		optSkillExpsCount = data.optInt("skillExpertCount", 0);
		langOptionNames.clear();
		langOptionNames.addAll(getList(data, "langOptions"));
		langSelectCount = data.optInt("langSelectCount", 0);
		optSelectableType = data.optString("selectable");
		featTrait = data.optString("featTrait");
		optFeatIgnoreReqs = data.optBoolean("featIgnores", false);
		optSpellChoices.clear();
		optSpellChoices
				.addAll(getObjList(data, "specificSpells").stream().map(o -> Spell.getFromJSONObject(o)).toList());
		resistanceByHomeworldTrait.clear();
		resistanceByHomeworldTrait.putAll(getMap(data, "resHome", "trait", "res").entrySet().stream()
				.collect(Collectors.toMap(Map.Entry::getKey, e -> DamageType.typeFromStr(e.getValue()))));
		JSONArray scArr = data.optJSONArray("spellChoices");
		if (scArr != null)
		{
			for (int i = 0; i < scArr.length(); i++)
			{
				JSONObject sc = scArr.getJSONObject(i);
				int level = sc.getInt("level");
				int count = sc.getInt("count");
				String spellListName = sc.getString("spellList");
				List<SpellChoice> spCh = new ArrayList<>();
				for (int v = 0; v < count; v++)
				{
					spCh.add(new SpellChoice(SpellList.getForClass(spellListName), level));
				}
				spellChoices.put(level, spCh);
			}
		}
		skillsAddExtraAbility.clear();
		skillsAddExtraAbility.putAll(getMap(data, "addAbilitiesToSkills", "skill", "ability").entrySet().stream()
				.collect(Collectors.toMap(e -> Skill.skillByName(e.getKey()), e -> Ability.valueOf(e.getValue()))));
		upgrades.clear();
		getObjList(data, "upgrades").forEach(o ->
		{
			Feature up = new Feature();
			up.loadConfig(o);
			up.isCopy = true;
			up.original = this;
			upgrades.add(up);
		});
		initAbilities.clear();
		initAbilities.addAll(getList(data, "initAbilities").stream().map(s -> Ability.valueOf(s)).toList());
		skillsOptsToAddExtraAbl.clear();
		skillsOptsToAddExtraAbl
				.addAll(getList(data, "skillsWExtraAbl").stream().map(s -> Skill.skillByName(s)).toList());
		String extraAblForSkillOptName = data.optString("extraAblForSkillChoices", "");
		if (!extraAblForSkillOptName.isBlank())
		{
			extraAblForSkillOpt = Ability.valueOf(extraAblForSkillOptName);
		}
		profOrExp.clear();
		profOrExp.addAll(getList(data, "profOrExp").stream().map(s -> Skill.skillByName(s)).toList());
		increasesAbilities.clear();
		increasesAbilities
				.addAll(getObjList(data, "increasesAbilities").stream().map(ia -> new AbilityIncrease(ia)).toList());
		abilityIncreaseOptions.clear();
		abilityIncreaseOptions.addAll(
				getObjList(data, "abilityIncreaseOptions").stream().map(ia -> new AbilityIncrease(ia)).toList());
		addExtraSpellLists.clear();
		addExtraSpellLists
				.addAll(getList(data, "extraSpellLists").stream().map(sln -> SpellList.getForClass(sln)).toList());
		featNames.clear();
		featNames.addAll(getList(data, "specificFeatNames"));
		isAbilityScoreIncrease = data.optBoolean("ablInc", false);
	}

	// Used for upgrades, as we want to keep the same state
	private boolean isCopy = false;
	private Feature original = null;

	public boolean isCopy()
	{
		return isCopy;
	}

	// State
	private final List<DamageType> resistancesSelected = new ArrayList<>();
	private final List<Skill> skillsSelected = new ArrayList<>();
	private final List<Skill> skillExpertsSelected = new ArrayList<>();
	private final List<Language> languagesSelected = new ArrayList<>();
	private final List<Tool> toolsSelected = new ArrayList<>();
	private final List<VehicleClass> vehicleProfsSelected = new ArrayList<>();
	private Selectable selected;
	private Feat feat;
	private Skill skillWAblSelected = null;
	private Spell specificSpellChosen;
	private final List<AbilityIncrease> abilityIncreasesSelected = new ArrayList<>();

	public List<DamageType> getResistancesSelected()
	{
		if (isCopy)
		{
			return original.getResistancesSelected();
		}
		else
		{
			return new ArrayList<>(resistancesSelected);
		}
	}

	public void setResistancesSelected(List<DamageType> res)
	{
		if (isCopy)
		{
			original.setResistancesSelected(res);
		}
		else
		{
			updateWithAlert(resistancesSelected, res, (v) ->
			{
				resistancesSelected.clear();
				resistancesSelected.addAll(v);
			}, PropertyListener.RESISTANCES);
		}
	}

	public List<Skill> getSkillsSelected()
	{
		if (isCopy)
		{
			return original.getSkillsSelected();
		}
		else
		{
			return new ArrayList<>(skillsSelected);
		}
	}

	public void setSkillsSelected(List<Skill> skills)
	{
		if (isCopy)
		{
			original.setSkillsSelected(skills);
		}
		else
		{
			updateWithAlert(skillsSelected, skills, (v) ->
			{
				skillsSelected.clear();
				skillsSelected.addAll(v);
			}, PropertyListener.SKILLPROFS);
		}
	}

	public List<Skill> getSkillExpertsSelected()
	{
		if (isCopy)
		{
			return original.getSkillExpertsSelected();
		}
		else
		{
			return new ArrayList<>(skillExpertsSelected);
		}
	}

	public void setSkillExpertsSelected(List<Skill> skills)
	{
		if (isCopy)
		{
			original.setSkillExpertsSelected(skills);
		}
		else
		{
			updateWithAlert(skillExpertsSelected, skills, (v) ->
			{
				skillExpertsSelected.clear();
				skillExpertsSelected.addAll(v);
			}, PropertyListener.SKILLEXPS);
		}
	}

	public List<Language> getLanguagesSelected()
	{
		if (isCopy)
		{
			return original.getLanguagesSelected();
		}
		else
		{
			return new ArrayList<>(languagesSelected);
		}
	}

	public void setLanguagesSelected(List<Language> langs)
	{
		if (isCopy)
		{
			original.setLanguagesSelected(langs);
		}
		else
		{
			updateWithAlert(languagesSelected, langs, (v) ->
			{
				languagesSelected.clear();
				languagesSelected.addAll(v);
			}, PropertyListener.LANGUAGES);
		}
	}

	public List<Tool> getToolProfsSelected()
	{
		if (isCopy)
		{
			return original.getToolProfsSelected();
		}
		else
		{
			return new ArrayList<>(toolsSelected);
		}
	}

	public List<LeveledText> getToolProfsSelectedTexts()
	{
		return getToolProfsSelected().stream().map(t -> new LeveledText(level, name, t.getName())).toList();
	}

	public void setToolProfsSelected(List<Tool> tools)
	{
		if (isCopy)
		{
			original.setToolProfsSelected(tools);
		}
		else
		{
			updateWithAlert(toolsSelected, tools, (v) ->
			{
				toolsSelected.clear();
				toolsSelected.addAll(v);
			}, PropertyListener.TOOLPROFS);
		}
	}

	public List<VehicleClass> getVehicleProfsSelected()
	{
		if (isCopy)
		{
			return original.getVehicleProfsSelected();
		}
		else
		{
			return new ArrayList<>(vehicleProfsSelected);
		}
	}

	public List<LeveledText> getVehicleProfsSelectedTexts()
	{
		return getVehicleProfsSelected().stream().map(v -> new LeveledText(level, name, v.getName())).toList();
	}

	public void setVehicleProfsSelected(List<VehicleClass> vehs)
	{
		if (isCopy)
		{
			original.setVehicleProfsSelected(vehs);
		}
		else
		{
			updateWithAlert(vehicleProfsSelected, vehs, (v) ->
			{
				vehicleProfsSelected.clear();
				vehicleProfsSelected.addAll(v);
			}, PropertyListener.VEHPROFS);
		}
	}

	public Selectable getSelected()
	{
		if (isCopy)
		{
			return original.getSelected();
		}
		else if (selected != null)
		{
			// Handle Upgrades
			return (Selectable) selected.getHighestFeature(getTopLevel());
		}
		return null;
	}

	public void setSelected(Selectable sel)
	{
		if (isCopy)
		{
			original.setSelected(sel);
		}
		else
		{
			updateWithAlert(selected, sel, (v) ->
			{
				if (this.selected != null)
				{
					// Dropping this so don't want it to be listened to anymore
					this.selected.removePropertyChangeListener(PropertyListener.getListener());
				}
				this.selected = new Selectable(v);
				this.selected.setParent(this);
			}, PropertyListener.SELECTED);
		}
	}

	public Feat getFeat()
	{
		if (isCopy)
		{
			return original.getFeat();
		}
		else if (feat != null)
		{
			// Handle Upgrades
			return (Feat) feat.getHighestFeature(getTopLevel());
		}
		return null;
	}

	public void setFeat(Feat ft)
	{
		if (isCopy)
		{
			original.setFeat(ft);
		}
		else
		{
			updateWithAlert(feat, ft, (v) ->
			{
				if (this.feat != null)
				{
					// Dropping this so don't want it to be listened to anymore
					this.feat.removePropertyChangeListener(PropertyListener.getListener());
				}
				this.feat = new Feat((Feat) v); // Copy the feat for a new instance
				this.feat.setParent(this);
			}, PropertyListener.SELECTED);
		}
	}

	public void selectSpecificSpell(Spell s)
	{
		if (isCopy)
		{
			original.selectSpecificSpell(s);
		}
		else
		{
			updateWithAlert(specificSpellChosen, s, (v) ->
			{
				specificSpellChosen = v;
			}, PropertyListener.SPELLS);
		}
	}

	public List<Spell> getSpecificSpellsSelected()
	{
		if (isCopy)
		{
			return original.getSpecificSpellsSelected();
		}
		else
		{
			List<Spell> s = new ArrayList<>();
			if (specificSpellChosen != null)
			{
				s.add(specificSpellChosen);
			}
			return s;
		}
	}

	public Skill getSkillWAbilitySelected()
	{
		return skillWAblSelected;
	}

	public void setSkillWAbilitySelected(Skill s)
	{
		if (isCopy)
		{
			original.setSkillWAbilitySelected(s);
		}
		else
		{
			updateWithAlert(skillWAblSelected, s, (v) ->
			{
				this.skillWAblSelected = v;
			}, PropertyListener.SKILLPROFS);
		}
	}

	public Map<Skill, Ability> getSkillsWAblMap()
	{
		Map<Skill, Ability> map = new HashMap<>();
		if (getSkillWAbilitySelected() != null)
		{
			map.put(getSkillWAbilitySelected(), extraAblForSkillOpt);
		}
		return map;
	}

	public List<AbilityIncrease> getAbilityIncreasesSelected()
	{
		return new ArrayList<>(abilityIncreasesSelected);
	}

	public void setAbilityIncreasesSelected(List<AbilityIncrease> abl)
	{
		if (isCopy)
		{
			original.setAbilityIncreasesSelected(abl);
		}
		else
		{
			updateWithAlert(abilityIncreasesSelected, abl, (v) ->
			{
				abilityIncreasesSelected.clear();
				abilityIncreasesSelected.addAll(v);
			}, PropertyListener.ABILITYSCOREINC);
		}
	}

	@Override
	public JSONObject saveState()
	{
		if (isCopy)
		{
			return original.saveState();
		}
		JSONObject json = new JSONObject();

		json = putList(json, "resistanceSelected", resistancesSelected.stream().map(r -> r.toString()).toList());
		json = putList(json, "skillsSelected", skillsSelected);
		json = putList(json, "skillExpertSelected", skillExpertsSelected);
		json = putList(json, "languagesSelected", languagesSelected);
		json = putList(json, "vehiclesSelected", vehicleProfsSelected);
		json = putList(json, "toolsSelected", toolsSelected);

		if (selected != null)
		{
			JSONObject selObj = new JSONObject();
			selObj.put("name", selected.getName());
			selObj.put("type", selected.getType());
			selObj.put("state", selected.saveState());
			json = putObj(json, "selected", selObj);
		}
		if (feat != null)
		{
			JSONObject ftObj = new JSONObject();
			ftObj.put("name", feat.getName());
			ftObj.put("state", feat.saveState());
			json = putObj(json, "feat", ftObj);
		}
		if (specificSpellChosen != null)
		{
			json = putObj(json, "specificSpellChosen", Spell.saveToJSONObject(specificSpellChosen));
		}
		if (skillWAblSelected != null)
		{
			json = putStr(json, "skillWAbl", skillWAblSelected.toString());
		}
		if (!abilityIncreasesSelected.isEmpty())
		{
			json = putList(json, "abilityIncreases",
					abilityIncreasesSelected.stream().map(ai -> ai.getAbility().toString()).toList());
		}
		List<JSONObject> spellsChosen = new ArrayList<>();
		for (Map.Entry<Integer, List<SpellChoice>> scs : spellChoices.entrySet())
		{
			JSONObject choice = new JSONObject();
			choice.put("level", scs.getKey());
			JSONArray selections = new JSONArray();
			for (SpellChoice sc : scs.getValue())
			{
				selections.put(Spell.saveToJSONObject(sc.getSpell()));
			}
			choice.put("selections", selections);
			spellsChosen.add(choice);
		}
		json = putObjList(json, "spellsChosen", spellsChosen);

		return json;
	}

	@Override
	public void loadState(JSONObject data)
	{
		setResistancesSelected(
				getList(data, "resistanceSelected").stream().map(r -> DamageType.typeFromStr(r)).toList());
		setSkillsSelected(getList(data, "skillsSelected").stream().map(s -> Skill.skillByName(s)).toList());
		setSkillExpertsSelected(getList(data, "skillExpertSelected").stream().map(s -> Skill.skillByName(s)).toList());
		setLanguagesSelected(getList(data, "languagesSelected").stream().map(l -> Language.getByName(l)).toList());
		setVehicleProfsSelected(
				getList(data, "vehiclesSelected").stream().map(v -> VehicleClass.getByName(v)).toList());
		setToolProfsSelected(getList(data, "toolsSelected").stream().map(t -> Tool.getByName(t)).toList());

		JSONObject selectedObj = data.optJSONObject("selected");
		if (selectedObj != null)
		{
			Selectable sel = Selectable.getSelectableByTypeAndName(selectedObj.getString("type"),
					selectedObj.getString("name"));
			sel.loadState(selectedObj.getJSONObject("state"));
			setSelected(sel);
		}
		JSONObject featObj = data.optJSONObject("feat");
		if (featObj != null)
		{
			Feat ft = Feat.getByName(featObj.getString("name"));
			ft.loadState(featObj.getJSONObject("state"));
			setFeat(ft);
		}
		JSONObject specificSpell = data.optJSONObject("specificSpellChosen");
		if (specificSpell != null)
		{
			selectSpecificSpell(Spell.getFromJSONObject(specificSpell));
		}
		String skillWAblSelectedName = data.optString("skillWAbl");
		if (!skillWAblSelectedName.isBlank())
		{
			setSkillWAbilitySelected(Skill.skillByName(skillWAblSelectedName));
		}
		setAbilityIncreasesSelected(getList(data, "abilityIncreases").stream().map(a ->
		{
			Ability abl = Ability.valueOf(a);
			for (AbilityIncrease ai : abilityIncreaseOptions)
			{
				if (ai.getAbility() == abl)
				{
					return ai;
				}
			}
			return abilityIncreaseOptions.get(0);
		}).toList());
		getObjList(data, "spellsChosen").forEach((choice) ->
		{
			int level = choice.getInt("level");
			List<SpellChoice> sc = spellChoices.get(level);
			List<JSONObject> spellsSelected = getObjList(choice, "selections");
			for (int i = 0; i < sc.size() && i < spellsSelected.size(); i++)
			{
				sc.get(i).setSpell(Spell.getFromJSONObject(spellsSelected.get(i)));
			}
		});
	}

	public Feature(Feature original)
	{
		this();

		isCopy = true;
		this.original = original;

		// Copy all configuration
		this.name = original.name;
		this.level = original.level + 1;
		this.text = original.text;
		this.sheetNotes = original.sheetNotes;
		this.speed = original.speed;
		this.lvl1Hp = original.lvl1Hp;
		this.allLvlHp = original.allLvlHp;
		this.halfProfAll = original.halfProfAll;
		this.initProf = original.initProf;
		this.saveProfs.addAll(original.saveProfs);
		this.weaponProfs.addAll(original.weaponProfs);
		this.tools.addAll(original.tools);
		this.toolOptions.addAll(original.toolOptions);
		this.vehSelType = original.vehSelType;
		this.armorTrains.addAll(original.armorTrains);
		this.skillProfs.addAll(original.skillProfs);
		this.skillExps.addAll(original.skillExps);
		this.freeSpells.addAll(original.freeSpells);
		this.freeLangs.addAll(original.freeLangs);
		this.freeRes.addAll(original.freeRes);
		this.ACAbilities.addAll(original.ACAbilities);
		this.optResistances.addAll(original.optResistances);
		this.optResistancesCount = original.optResistancesCount;
		this.skillOptions.addAll(original.skillOptions);
		this.skillCount = original.skillCount;
		this.optSkillExps.addAll(original.optSkillExps);
		this.optSkillExpsCount = original.optSkillExpsCount;
		this.langOptionNames.addAll(original.langOptionNames);
		this.langSelectCount = original.langSelectCount;
		this.optSpellChoices.addAll(original.optSpellChoices);
		this.optSelectableType = original.optSelectableType;
		this.featTrait = original.featTrait;
		this.optFeatIgnoreReqs = original.optFeatIgnoreReqs;
		this.resistanceByHomeworldTrait.putAll(original.resistanceByHomeworldTrait);
		this.skillsAddExtraAbility.putAll(original.skillsAddExtraAbility);
		this.spellChoices.putAll(original.spellChoices);
		this.addExtraSpellLists.addAll(original.addExtraSpellLists);
		this.featNames.addAll(original.featNames);
		this.isAbilityScoreIncrease = original.isAbilityScoreIncrease;
		// We, obviously, do not copy upgrades
	}
}
