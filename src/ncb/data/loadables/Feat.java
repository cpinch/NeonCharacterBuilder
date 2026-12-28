package ncb.data.loadables;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.json.JSONObject;

import ncb.data.AbilityIncrease;
import ncb.data.Feature;
import ncb.data.enums.Ability;
import ncb.data.interfaces.Customizable;
import ncb.main.CharacterSheet;

public class Feat extends Selectable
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

	public Feat()
	{
		super();
	}

	public Feat(Feat copy)
	{
		super(copy);

		this.featType = copy.featType;
	}

	public static void loadFromFile(JSONObject data, boolean custom)
	{
		if (data == null)
		{
			return;
		}
		String name = data.getString("name");
		if (allFeats.stream().anyMatch(ft -> ft.getName().equals(name)))
		{
			// Dupe, ignore
			return;
		}
		Feat newFt = new Feat();
		newFt.setCustom(custom);
		newFt.loadConfig(data);
		allFeats.add(newFt);
	}

	// Loading
	private static final List<Feat> allFeats = new ArrayList<>();

	public static List<Feat> getAllLoadedFeats()
	{
		return new ArrayList<>(allFeats.stream().filter(f -> !f.isAblIncCopy()).collect(Collectors.toList()));
	}

	public static List<Feat> getAllValidFeats(CharacterSheet sheet)
	{
		List<Feat> filteredFeats = new ArrayList<>();

		for (Feat f : getAllLoadedFeats())
		{
			if (f.prereqsMet(sheet))
			{
				filteredFeats.add(f);
			}
		}

		return filteredFeats;
	}

	public static List<Feat> getAllFeatsOfType(CharacterSheet sheet, String featType)
	{
		List<Feat> filteredFeats = new ArrayList<>();

		for (Feat f : getAllLoadedFeats())
		{
			if (f.featType.equals(featType))
			{
				filteredFeats.add(f);
			}
		}

		return filteredFeats;
	}

	public static List<Feat> getAllValidFeatsOfType(CharacterSheet sheet, String featType)
	{
		List<Feat> filteredFeats = new ArrayList<>();

		for (Feat f : getAllLoadedFeats())
		{
			if (f.featType.equals(featType) && f.prereqsMet(sheet))
			{
				filteredFeats.add(f);
			}
		}

		return filteredFeats;
	}

	public static List<Feat> getAllValidOriginFeatsWithAblInc(CharacterSheet sheet)
	{
		List<Feat> filteredFeats = new ArrayList<>();

		for (Feat f : allFeats)
		{
			if (f.getFeatType().equals("Origin") && f.isAblIncCopy() && f.prereqsMet(sheet))
			{
				filteredFeats.add(f);
			}
		}

		return filteredFeats;
	}

	public static Feat getById(int id)
	{
		for (Feat f : allFeats)
		{
			if (f.getId() == id)
			{
				return f;
			}
		}
		System.err.println("Unknown feat id " + id);
		return null;
	}

	public static Feat getByName(String name)
	{
		for (Feat f : allFeats)
		{
			if (f.getName().equals(name))
			{
				return f;
			}
		}
		System.err.println("Unknown feat " + name);
		return null;
	}

	public static Feat addNewFeat(String newName)
	{
		if (!newName.isBlank())
		{
			Feat ft = new Feat();
			ft.setId(generateId());
			ft.setName(newName);
			allFeats.add(ft);
			return ft;
		}
		return null;
	}

	public static void sortAll()
	{
		allFeats.sort((a, b) -> a.getName().compareTo(b.getName()));
	}

	public static int generateId()
	{
		int newId = Collections.max(allFeats.stream().map(hw -> hw.getId()).toList()) + 1;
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
	private String featType = "";
	private boolean isAblIncCopy = false;

	public String getFeatType()
	{
		return featType;
	}

	public void setFeatType(String type)
	{
		updateConfig(featType, type, (v) ->
		{
			this.featType = type;
		});
	}

	public boolean isAblIncCopy()
	{
		return isAblIncCopy;
	}

	@Override
	public JSONObject saveConfig()
	{
		JSONObject json = super.saveConfig();

		json = putStr(json, "type", featType);

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		super.loadConfig(data);

		type = "Feat";
		featType = data.optString("type", "");

		if (featType.equals("Origin"))
		{
			// Also create a copy with an ability score increase
			Feat fCopy = new Feat(this);
			fCopy.setName(this.getName() + " + Increase");
			fCopy.addNewFeature("Ability Score Increase");
			Optional<Feature> feature = fCopy.getFeatures().stream()
					.filter(f -> f.getName().equals("Ability Score Increase")).findAny();
			if (feature.isPresent())
			{
				feature.get().setAbilityIncreaseOptions(Arrays.asList(Ability.realValues()).stream()
						.map(a -> new AbilityIncrease(a, 1, 20)).collect(Collectors.toList()));
			}
			fCopy.setCustom(false);
			fCopy.isAblIncCopy = true;
			allFeats.add(fCopy);
		}
	}
}
