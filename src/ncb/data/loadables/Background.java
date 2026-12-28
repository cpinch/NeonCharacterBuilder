package ncb.data.loadables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONObject;

import ncb.data.Feature;
import ncb.data.StartingEquipment;
import ncb.data.enums.Ability;
import ncb.data.interfaces.Customizable;
import ncb.main.PropertyListener;

public class Background extends Feature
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

	public static void loadFromFile(JSONObject data, boolean custom)
	{
		if (data == null)
		{
			return;
		}
		String name = data.getString("name");
		if (allBackgrounds.stream().anyMatch(bg -> bg.getName().equals(name)))
		{
			// Dupe, ignore
			return;
		}
		Background newBg = new Background();
		newBg.setCustom(custom);
		newBg.loadConfig(data);
		allBackgrounds.add(newBg);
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

	public boolean isSpellcaster()
	{
		return !getAll(Feature::getSpellsGranted).isEmpty();
	}

	// Loading
	private static final List<Background> allBackgrounds = new ArrayList<>();

	public static List<Background> getAllBackgrounds()
	{
		return new ArrayList<>(allBackgrounds);
	}

	public static Background getByName(String name)
	{
		for (Background bg : allBackgrounds)
		{
			if (bg.getName().equals(name))
			{
				return bg;
			}
		}

		System.err.println("Unknown background " + name);
		return null;
	}

	public static Background addNewBackground(String name)
	{
		Background b = new Background();
		b.setId(generateId());
		b.setName(name);
		allBackgrounds.add(b);
		return b;
	}

	public static void sortAll()
	{
		allBackgrounds.sort((a, b) -> a.getName().compareTo(b.getName()));
	}

	public static int generateId()
	{
		int newId = Collections.max(allBackgrounds.stream().map(hw -> hw.getId()).toList()) + 1;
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
	private String desc;
	private final List<StartingEquipment> equipment = new ArrayList<>();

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

	public List<StartingEquipment> getEquipmentOptions()
	{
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
	public JSONObject saveConfig()
	{
		JSONObject json = super.saveConfig();

		json = putStr(json, "desc", desc);
		json = putObjList(json, "equipment", equipment.stream().map(e -> e.saveConfig()).toList());

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		super.loadConfig(data);

		desc = data.optString("desc", "");
		getObjList(data, "equipment").forEach(e ->
		{
			StartingEquipment eq = new StartingEquipment();
			eq.loadConfig(e);
			equipment.add(eq);
		});
	}

	// State
	private final List<Ability> abilityOptions = new ArrayList<>();
	private Homeworld homeworld;
	private int selectedEquipmentIndex = 0;

	public List<Ability> getAbilityOptions()
	{
		return abilityOptions;
	}

	public void setAbilityOptions(List<Ability> ablOpts)
	{
		updateWithAlert(abilityOptions, ablOpts, (v) ->
		{
			this.abilityOptions.clear();
			this.abilityOptions.addAll(ablOpts);
		}, PropertyListener.BGABILITYOPTIONS);
	}

	public Homeworld getHomeworld()
	{
		return homeworld;
	}

	public void setHomeworld(Homeworld h)
	{
		updateWithAlert(homeworld, h, (v) ->
		{
			this.homeworld = h;
		}, PropertyListener.HOMEWORLD);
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
	public JSONObject saveState()
	{
		JSONObject json = super.saveState();

		json = putList(json, "abilityOptions", abilityOptions.stream().map(a -> a.toString()).toList());
		if (homeworld != null)
		{
			json = putStr(json, "homeworld", homeworld.getName());
		}
		json = putInt(json, "selectedEquipmentIndex", selectedEquipmentIndex);

		return json;
	}

	@Override
	public void loadState(JSONObject data)
	{
		super.loadState(data);

		setAbilityOptions(getList(data, "abilityOptions").stream().map(a -> Ability.valueOf(a)).toList());
		String homeworldName = data.optString("homeworld", "");
		if (homeworldName != null)
		{
			setHomeworld(Homeworld.getByName(homeworldName));
		}
		setSelectedEquipmentIndex(data.optInt("selectedEquipmentIndex", 0));
	}
}
