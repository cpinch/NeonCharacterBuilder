package ncb.data.loadables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;

import ncb.data.ClassSpells;
import ncb.data.Feature;
import ncb.data.SpellChoice;
import ncb.data.SpellSlots;
import ncb.data.StartingEquipment;
import ncb.data.WeaponProf;
import ncb.data.enums.Ability;
import ncb.data.enums.ArmorTraining;
import ncb.data.enums.Skill;
import ncb.data.interfaces.Customizable;
import ncb.data.interfaces.GetAll;
import ncb.main.PropertyListener;

public class CharacterClass extends Feature
{
	private boolean custom = false;

	@Override
	public boolean isCustom()
	{
		return custom;
	}

	@Override
	public void setCustom(boolean b)
	{
		this.custom = b;
	}

	@Override
	public Customizable getParent()
	{
		return null;
	}

	@Override
	public void setParent(Customizable p)
	{
	}

	public CharacterClass()
	{
		super();
		classSpells.setParent(this);
	}

	@Override
	public List<? extends GetAll> getChildren()
	{
		return getClassFeatures();
	}

	public static void loadFromFile(JSONObject data, boolean custom)
	{
		if (data == null)
		{
			return;
		}
		String name = data.getString("name");
		if (allClasses.stream().anyMatch(cls -> cls.getName().equals(name)))
		{
			// Dupe, ignore
			return;
		}
		CharacterClass newCls = new CharacterClass();
		newCls.setCustom(custom);
		newCls.loadConfig(data);
		allClasses.add(newCls);
	}

	public void addClassFeature(String name)
	{
		Feature f = new Feature();
		f.setName(name);
		f.setParent(this);
		classFeatures.add(f);
		setCustom(true);
	}

	public void removeClassFeature(int id)
	{
		Optional<Feature> fOpt = classFeatures.stream().filter(f -> f.getId() == id).findAny();
		if (fOpt.isPresent())
		{
			classFeatures.remove(fOpt.get());
			setCustom(true);
		}
	}

	public void removeLastClassFeature()
	{
		classFeatures.remove(classFeatures.size() - 1);
		setCustom(true);
	}

	@Override
	public List<Spell> getSpecificSpellsSelected()
	{
		List<Spell> spells = super.getSpecificSpellsSelected();
		if (isSpellcaster())
		{
			spells.addAll(classSpells.getAllSelectedSpells(level));
		}
		return spells;
	}

	public ClassSpells getClassSpells()
	{
		return classSpells;
	}

	public List<SpellList> getSpellLists()
	{
		List<SpellList> sls = new ArrayList<>();
		if (isSpellcaster())
		{
			// Always have our class spell list
			sls.add(SpellList.getForClass(getName()));
		}

		// Add any extra spell lists we can choose from thanks to features
		sls.addAll(getAll(Feature::getExtraSpellLists));

		return sls;
	}

	/**
	 * We need to grab the spell choices from its ClassSkills. This is used by the
	 * getAll that is called by SpellsPanel, and we want that to keep using the
	 * getAll so it grabs from class features too
	 */
	public List<SpellChoice> getSpellChoicesByLevel(int spellLevel)
	{
		if (isSpellcaster())
		{
			return classSpells.getSpellChoicesByLevel(level, spellLevel);
		}
		return Collections.emptyList();
	}

	@Override
	public Map<Integer, List<SpellChoice>> getSpellChoices()
	{
		return Collections.emptyMap();
	}

	public String getEquipmentItems()
	{
		if (equipment.isEmpty())
		{
			return "";
		}
		return equipment.get(selectedEquipmentIndex).getItems();
	}

	public int getEquipmentNotes()
	{
		if (equipment.isEmpty())
		{
			return 0;
		}
		return equipment.get(selectedEquipmentIndex).getNotes();
	}

	public boolean multiclassPrereqsMet(Map<Ability, Integer> abilityScores)
	{
		if (multiclassPrereqAll)
		{
			for (Ability a : multiclassPrereqAbilities)
			{
				if (abilityScores.get(a) < multiclassRequiredScore)
				{
					return false;
				}
			}
			return true; // If all meet, the prereq is met
		}
		else
		{
			for (Ability a : multiclassPrereqAbilities)
			{
				if (abilityScores.get(a) >= multiclassRequiredScore)
				{
					return true; // If any meet, the prereq is met
				}
			}
			return false;
		}
	}

	// Loading
	private static final List<CharacterClass> allClasses = new ArrayList<>();

	public static List<CharacterClass> getAllClasses()
	{
		return new ArrayList<>(allClasses);
	}

	public static CharacterClass getByName(String name)
	{
		for (CharacterClass cc : allClasses)
		{
			if (cc.getName().equals(name))
			{
				return cc;
			}
		}
		System.err.println("Unknown class " + name);
		return null;
	}

	public static CharacterClass getById(int id)
	{
		for (CharacterClass cc : allClasses)
		{
			if (cc.getId() == id)
			{
				return cc;
			}
		}
		System.err.println("Unknown class id " + id);
		return null;
	}

	public static void sortAll()
	{
		allClasses.sort((a, b) -> a.getName().compareTo(b.getName()));
	}

	public static CharacterClass addNewClass(String newName)
	{
		if (!newName.isBlank())
		{
			CharacterClass cc = new CharacterClass();
			cc.setId(generateId());
			cc.setName(newName);
			allClasses.add(cc);
			return cc;
		}
		return null;
	}

	public static int generateId()
	{
		int newId = Collections.max(allClasses.stream().map(hw -> hw.getId()).toList()) + 1;
		if (newId > 0)
		{
			return newId;
		}
		else
		{
			return 1;
		}
	}

	// Configuration
	private String desc = "";
	private int hd = 6;
	private Ability spellcastingAbility = null;
	private final List<Ability> primaryAbilities = new ArrayList<>();
	private final List<Ability> primaryAbilityOptions = new ArrayList<>();
	private final List<StartingEquipment> equipment = new ArrayList<>();
	private final List<Feature> classFeatures = new ArrayList<>();
	private boolean fullSlots = false;
	private final List<SpellSlots> spellSlots = new ArrayList<>();
	private boolean multiclassPrereqAll = false;
	private final List<Ability> multiclassPrereqAbilities = new ArrayList<>();
	private final int multiclassRequiredScore = 13;
	private Feature multiclassFeatures = new Feature("Multiclass Features");

	public String getDesc()
	{
		return desc;
	}

	public void setDesc(String desc)
	{
		updateConfig(this.desc, desc, (v) ->
		{
			this.desc = v;
		});
	}

	public int getHd()
	{
		return hd;
	}

	public void setHd(int hd)
	{
		updateConfig(this.hd, hd, (v) ->
		{
			this.hd = v;
		});
	}

	public boolean isSpellcaster()
	{
		return spellcastingAbility != null;
	}

	public boolean isFullCaster()
	{
		// Half-casters (like the 5E Ranger) only get spells up to level 5, this matters
		// for multiclassing
		return spellSlots.get(spellSlots.size() - 1).getHighestSlotLevel() > 5;
	}

	public Ability getSpellcastingAbility()
	{
		return spellcastingAbility;
	}

	public void setSpellcastingAbility(Ability abl)
	{
		updateConfig(this.spellcastingAbility, abl, (v) ->
		{
			this.spellcastingAbility = v;
		});
	}

	public List<Ability> getPrimaryAbilities()
	{
		return new ArrayList<>(primaryAbilities);
	}

	public void setPrimaryAbilities(List<Ability> abilities)
	{
		updateConfig(this.primaryAbilities, abilities, (v) ->
		{
			this.primaryAbilities.clear();
			this.primaryAbilities.addAll(v);
		});
	}

	public List<Ability> getPrimaryAbilityOptions()
	{
		return new ArrayList<>(primaryAbilityOptions);
	}

	public void setPrimaryAbilityOptions(List<Ability> abilities)
	{
		updateConfig(this.primaryAbilityOptions, abilities, (v) ->
		{
			this.primaryAbilityOptions.clear();
			this.primaryAbilityOptions.addAll(v);
		});
	}

	public List<StartingEquipment> getEquipmentOptions()
	{
		if (multiclass)
		{
			// None for multiclassed
			return Collections.emptyList();
		}
		return new ArrayList<>(equipment);
	}

	public void setEquipmentOptions(List<StartingEquipment> equipment)
	{
		updateConfig(this.equipment, equipment, (v) ->
		{
			this.equipment.clear();
			this.equipment.addAll(v);
		});
	}

	@Override
	public List<String> getFeatureNamesAtLevel(int lvl)
	{
		List<String> names = new ArrayList<>();
		classFeatures.forEach(f -> names.addAll(f.getFeatureNamesAtLevel(lvl)));
		return names;
	}

	public List<Feature> getAllClassFeatures()
	{
		classFeatures.sort((a, b) -> Integer.compare(a.getLevel(), b.getLevel()));
		return new ArrayList<>(classFeatures);
	}

	public List<Feature> getClassFeatures()
	{
		List<Feature> features = getClassOnlyFeatures();
		if (subclass != null)
		{
			features.addAll(subclass.getSubclassFeatures());
		}
		return features;
	}

	public List<Feature> getClassOnlyFeatures()
	{
		List<Feature> features = new ArrayList<>();
		for (Feature f : classFeatures)
		{
			if (f.getLevel() > level)
			{
				continue;
			}
			// Handle upgrades
			features.add(f.getHighestFeature(level));
		}
		return features;
	}

	public void setClassFeatures(List<Feature> features)
	{
		updateConfig(this.classFeatures, features, (v) ->
		{
			this.classFeatures.clear();
			this.classFeatures.addAll(v);
		});
	}

	public boolean isFullSlots()
	{
		return fullSlots;
	}

	public void setFullSlots(boolean b)
	{
		updateConfig(this.fullSlots, b, (v) ->
		{
			this.fullSlots = v;
		});
	}

	public List<SpellSlots> getAllSpellSlots()
	{
		return new ArrayList<>(spellSlots);
	}

	public SpellSlots getSpellSlots()
	{
		return getSpellSlotsForLevel(level);
	}

	public SpellSlots getSpellSlotsForLevel(int clsLvl)
	{
		while (spellSlots.size() < clsLvl)
		{
			SpellSlots sp = new SpellSlots();
			sp.setParent(this);
			spellSlots.add(sp);
		}
		return spellSlots.get(clsLvl - 1);
	}

	public boolean multiclassPrereqRequireAll()
	{
		return multiclassPrereqAll;
	}

	public void setMulticlassPrereqRequireAll(boolean all)
	{
		updateConfig(multiclassPrereqAll, all, (v) ->
		{
			multiclassPrereqAll = v;
		});
	}

	public List<Ability> getMulticlassPrereqAbilities()
	{
		return multiclassPrereqAbilities;
	}

	public void setMulticlassPrereqAbilities(List<Ability> abls)
	{
		updateConfig(multiclassPrereqAbilities, abls, (v) ->
		{
			multiclassPrereqAbilities.clear();
			multiclassPrereqAbilities.addAll(abls);
		});
	}

	public Feature getMulticlassFeature()
	{
		return multiclassFeatures;
	}

	@Override
	public JSONObject saveConfig()
	{
		JSONObject json = super.saveConfig();

		json = putStr(json, "desc", desc);
		json = putInt(json, "hd", hd);
		json = putStr(json, "spellcastingAbility", (spellcastingAbility == null ? "" : spellcastingAbility.toString()));
		JSONObject primary = new JSONObject();
		primary = putList(primary, "primaryAbilities", primaryAbilities.stream().map(a -> a.toString()).toList());
		primary = putList(primary, "primaryAbilityOptions",
				primaryAbilityOptions.stream().map(a -> a.toString()).toList());
		json = putObj(json, "primaryAbility", primary);
		json = putObjList(json, "equipment", equipment.stream().map(e -> e.saveConfig()).toList());
		json = putObjList(json, "features", classFeatures.stream().map(f -> f.saveConfig()).toList());
		json = putObj(json, "classSpells", classSpells.saveConfig());
		json = putBool(json, "fullSlots", fullSlots);
		json = putObjList(json, "spellSlots", spellSlots.stream().map(s -> s.saveConfig()).toList());
		json = putBool(json, "multiclassPrereqAll", multiclassPrereqAll);
		json = putList(json, "multiclassPrereqAbilities",
				multiclassPrereqAbilities.stream().map(a -> a.toString()).toList());
		json = putObj(json, "multiclassFeatures", multiclassFeatures.saveConfig());

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		super.loadConfig(data);

		desc = data.optString("desc", "");
		hd = data.optInt("hd", 0);
		String spellcastingAbilityName = data.optString("spellcastingAbility", "");
		if (!spellcastingAbilityName.isBlank())
		{
			spellcastingAbility = Ability.valueOf(spellcastingAbilityName);
		}
		JSONObject primary = data.optJSONObject("primaryAbility");
		if (primary != null)
		{
			primaryAbilities.clear();
			primaryAbilities
					.addAll(getList(primary, "primaryAbilities").stream().map(a -> Ability.valueOf(a)).toList());
			primaryAbilityOptions.clear();
			primaryAbilityOptions
					.addAll(getList(primary, "primaryAbilityOptions").stream().map(a -> Ability.valueOf(a)).toList());
		}
		getObjList(data, "equipment").forEach(e ->
		{
			StartingEquipment eq = new StartingEquipment();
			eq.loadConfig(e);
			equipment.add(eq);
		});
		getObjList(data, "features").forEach(f ->
		{
			Feature fe = new Feature();
			fe.setParent(this);
			fe.loadConfig(f);
			classFeatures.add(fe);
		});
		classSpells.loadConfig(data.optJSONObject("classSpells"));
		fullSlots = data.optBoolean("fullSlots", false);
		List<JSONObject> slotsList = getObjList(data, "spellSlots");
		spellSlots.clear();
		for (JSONObject slot : slotsList)
		{
			spellSlots.add(new SpellSlots(slot));
		}
		multiclassPrereqAll = data.optBoolean("multiclassPrereqAll", false);
		multiclassPrereqAbilities.clear();
		multiclassPrereqAbilities
				.addAll(getList(data, "multiclassPrereqAbilities").stream().map(s -> Ability.valueOf(s)).toList());
		JSONObject mcF = data.optJSONObject("multiclassFeatures");
		if (mcF != null)
		{
			multiclassFeatures.loadConfig(mcF);
		}
	}

	// Class Spells has both config (spell option counts) and state (spells
	// selected)
	private final ClassSpells classSpells = new ClassSpells(this);

	// State
	private Ability selectedPrimary = null;
	private int selectedEquipmentIndex = 0;
	private int level = 1;
	private Subclass subclass;
	private boolean multiclass = false;

	public Ability getSelectedPrimary()
	{
		return selectedPrimary;
	}

	public void setSelectedPrimary(Ability a)
	{
		updateWithAlert(selectedPrimary, a, (v) ->
		{
			this.selectedPrimary = a;
		}, PropertyListener.PRIMARYABILITY);
	}

	public int getSelectedEquipmentIndex()
	{
		return selectedEquipmentIndex;
	}

	public void setSelectedEquipmentIndex(int i)
	{
		updateWithAlert(selectedEquipmentIndex, i, (v) ->
		{
			this.selectedEquipmentIndex = i;
		}, PropertyListener.EQUIPMENT);
	}

	@Override
	public int getLevel()
	{
		return level;
	}

	@Override
	public void setLevel(int lvl)
	{
		updateWithAlert(level, lvl, (v) ->
		{
			this.level = lvl;
		}, PropertyListener.CLASSLEVEL);
	}

	public Subclass getSubclass()
	{
		return subclass;
	}

	public void setSubclass(Subclass sc)
	{
		if (level >= 3)
		{
			updateWithAlert(subclass, sc, (v) ->
			{
				this.subclass = v;
				this.subclass.setCls(this);
			}, PropertyListener.SUBCLASS);
		}
	}

	public boolean isMulticlass()
	{
		return multiclass;
	}

	public void setMulticlass(boolean mul)
	{
		// There's no alert for this
		this.multiclass = mul;
	}

	@Override
	public JSONObject saveState()
	{
		JSONObject json = super.saveState();

		if (selectedPrimary != null)
		{
			json = putStr(json, "selectedPrimary", selectedPrimary.toString());
		}
		json = putInt(json, "selectedEquipmentIndex", selectedEquipmentIndex);
		json = putInt(json, "level", level);

		json = putObjList(json, "features", classFeatures.stream().map(f -> f.saveState()).toList());

		if (subclass != null)
		{
			JSONObject subclassObj = new JSONObject();
			subclassObj.put("name", subclass.getName());
			subclassObj.put("state", subclass.saveState());
			json = putObj(json, "subclass", subclassObj);
		}
		json = putObj(json, "classSpells", classSpells.saveState());

		json = putObjList(json, "features", classFeatures.stream().map(f ->
		{
			JSONObject d = new JSONObject();
			if (f.getId() > 0)
			{
				d.put("id", f.getId());
			}
			d.put("fname", f.getName());
			d.put("flvl", f.getLevel());
			d.put("fstate", f.saveState());
			return d;
		}).toList());

		json = putBool(json, "multiclass", multiclass);

		return json;
	}

	@Override
	public void loadState(JSONObject data)
	{
		super.loadState(data);

		String selectedPrimaryName = data.optString("selectedPrimary", "");
		if (!selectedPrimaryName.isBlank())
		{
			setSelectedPrimary(Ability.valueOf(selectedPrimaryName));
		}
		setSelectedEquipmentIndex(data.optInt("selectedEquipmentIndex", 0));
		setLevel(data.optInt("level", 1));
		JSONObject subclassO = data.optJSONObject("subclass");
		if (subclassO != null)
		{
			Subclass sub = Subclass.getByName(subclassO.getString("name"));
			sub.loadState(subclassO.getJSONObject("state"));
			setSubclass(sub);
		}
		classSpells.loadState(data.optJSONObject("classSpells"));

		List<JSONObject> featureData = getObjList(data, "features");
		for (int i = 0; i < featureData.size(); i++)
		{
			JSONObject f = featureData.get(i);
			int fid = f.optInt("id", -1);
			String fname = f.getString("fname");
			int flvl = f.getInt("flvl");

			// First try to match by id if possible
			if (fid > 0)
			{
				boolean found = false;
				for (Feature f2 : classFeatures)
				{
					if (f2.getId() == fid)
					{
						f2.loadState(f.getJSONObject("fstate"));
						found = true;
						break;
					}
				}
				if (found)
				{
					continue;
				}
			}

			// If id is not available, match by index if possible
			Feature f3 = classFeatures.get(i);
			if (f3.getName().equals(fname) && f3.getLevel() == flvl)
			{
				f3.loadState(f.getJSONObject("fstate"));
				continue;
			}

			// Final fallback, match by name/level
			System.err.println(
					"Configuration and state mismatch, this character was saved with a different dataset. Mapping by name/level, which is less accurate.");

			for (Feature f4 : classFeatures)
			{
				if (f4.getName().equals(fname) && f4.getLevel() == flvl)
				{
					f4.loadState(f.getJSONObject("fstate"));
					break;
				}
			}
		}

		multiclass = data.optBoolean("multiclass", false);
	}

	// Other features multiclass affects

	@Override
	public List<Ability> getSaveProfs()
	{
		if (multiclass)
		{
			// None for multiclassed
			return Collections.emptyList();
		}
		return super.getSaveProfs();
	}

	@Override
	public List<WeaponProf> getWeaponProfs()
	{
		if (multiclass)
		{
			// Special for multiclassed
			return multiclassFeatures.getWeaponProfs();
		}
		return super.getWeaponProfs();
	}

	@Override
	public List<Tool> getToolProfs()
	{
		if (multiclass)
		{
			// Special for multiclassed
			return multiclassFeatures.getToolProfs();
		}
		return super.getToolProfs();
	}

	@Override
	public List<ArmorTraining> getArmorProfs()
	{
		if (multiclass)
		{
			// Special for multiclassed
			return multiclassFeatures.getArmorProfs();
		}
		return super.getArmorProfs();
	}

	@Override
	public List<Skill> getSkillSelectionOptions()
	{
		if (multiclass)
		{
			// Special for multiclassed
			return multiclassFeatures.getSkillSelectionOptions();
		}
		return super.getSkillSelectionOptions();
	}

	@Override
	public int getSkillSelectionCount()
	{
		if (multiclass)
		{
			// Special for multiclassed
			return multiclassFeatures.getSkillSelectionCount();
		}
		return super.getSkillSelectionCount();
	}
}
