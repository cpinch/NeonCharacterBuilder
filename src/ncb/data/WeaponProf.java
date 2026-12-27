package ncb.data;

import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;

import ncb.data.enums.WeaponCategory;

public class WeaponProf
{
	private final String text;
	private final WeaponCategory category;

	public WeaponProf(String text, WeaponCategory category)
	{
		this.text = text;
		this.category = category;
	}

	public WeaponProf(JSONObject data)
	{
		this.text = data.getString("text");
		this.category = WeaponCategory.valueOf(data.getString("category"));
	}

	public String getText()
	{
		return text;
	}

	public WeaponCategory getCategory()
	{
		return category;
	}

	public JSONObject getConfig()
	{
		JSONObject obj = new JSONObject();
		obj.put("text", text);
		obj.put("category", category.name());
		return obj;
	}

	public static List<WeaponProf> simplify(List<WeaponProf> profs)
	{
		List<WeaponProf> wp = new ArrayList<>();

		boolean hasSimple = false, hasMartial = false, hasImprov = false;
		for (WeaponProf prof : profs)
		{
			if (prof.getText().equals(WeaponCategory.Simple.name()))
			{
				hasSimple = true;
			}
			else if (prof.getText().equals(WeaponCategory.Martial.name()))
			{
				hasMartial = true;
			}
			else if (prof.getText().equals(WeaponCategory.Improvised.name()))
			{
				hasImprov = true;
			}
		}

		if (hasSimple)
		{
			wp.add(new WeaponProf(WeaponCategory.Simple.name(), WeaponCategory.Simple));
		}
		else if (hasMartial)
		{
			wp.add(new WeaponProf(WeaponCategory.Martial.name(), WeaponCategory.Martial));
		}
		else if (hasImprov)
		{
			wp.add(new WeaponProf(WeaponCategory.Improvised.name(), WeaponCategory.Improvised));
		}

		for (WeaponProf prof : profs)
		{
			if (prof.category.equals(WeaponCategory.Simple) && hasSimple)
			{
				continue;
			}
			else if (prof.category.equals(WeaponCategory.Martial) && hasMartial)
			{
				continue;
			}
			else if (prof.category.equals(WeaponCategory.Improvised) && hasImprov)
			{
				continue;
			}
			else
			{
				wp.add(prof);
			}
		}

		return wp;
	}
}
