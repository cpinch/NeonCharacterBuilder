package ncb.data.loadables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONObject;

import ncb.data.interfaces.Customizable;
import ncb.data.interfaces.HasConfig;

public class VehicleClass implements HasConfig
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
		if (allVehicleClasses.stream().anyMatch(sp -> sp.getName().equals(name)))
		{
			// Dupe, ignore
			return;
		}
		if (name.startsWith("One ") && !allVehicleClasses.isEmpty())
		{
			// Ignore the generic options if we have specific ones
			return;
		}
		VehicleClass newVC = new VehicleClass();
		newVC.setCustom(custom);
		newVC.loadConfig(data);
		allVehicleClasses.add(newVC);
	}

	public VehicleClass()
	{
	}

	// Loading
	private static final List<VehicleClass> allVehicleClasses = new ArrayList<>();

	public static List<VehicleClass> getAllVehicleClasses()
	{
		return new ArrayList<>(allVehicleClasses);
	}

	public static List<VehicleClass> getAllStarshipClasses()
	{
		return new ArrayList<>(allVehicleClasses.stream().filter(v -> v.isStarship()).toList());
	}

	public static VehicleClass getById(int id)
	{
		for (VehicleClass vc : allVehicleClasses)
		{
			if (vc.getId() == id)
			{
				return vc;
			}
		}
		System.err.println("No vehicle class with id " + id + " was loaded.");
		return null;
	}

	public static VehicleClass getByName(String name)
	{
		for (VehicleClass vc : allVehicleClasses)
		{
			if (vc.getName().equals(name))
			{
				return vc;
			}
		}
		System.err.println("No vehicle class with name " + name + " was loaded.");
		return null;
	}

	public static VehicleClass addNewVehicleClass(String newName)
	{
		if (!newName.isBlank())
		{
			VehicleClass vc = new VehicleClass();
			vc.setId(generateId());
			vc.setName(newName);
			allVehicleClasses.add(vc);
			return vc;
		}
		return null;
	}

	public static void sortAll()
	{
		allVehicleClasses.sort((a, b) -> a.getName().compareTo(b.getName()));
	}

	public static int generateId()
	{
		int newId = Collections.max(allVehicleClasses.stream().map(hw -> hw.getId()).toList()) + 1;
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
	private int id = -1;
	private String name = "", desc = "";
	private boolean starship = false;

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

	public boolean isStarship()
	{
		return starship;
	}

	public void setStarship(boolean starship)
	{
		updateConfig(this.starship, starship, (v) ->
		{
			this.starship = v;
		});
	}

	@Override
	public JSONObject saveConfig()
	{
		JSONObject json = new JSONObject();

		json = putInt(json, "id", id);
		json = putStr(json, "name", name);
		json = putStr(json, "desc", desc);
		json = putBool(json, "starship", starship);

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		id = data.optInt("id", -1);
		name = data.getString("name");
		desc = data.optString("desc", "");
		starship = data.optBoolean("starship", false);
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

		return getId() == ((VehicleClass) o).getId();
	}

}
