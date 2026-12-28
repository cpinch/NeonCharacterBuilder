package ncb.data.loadables;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.json.JSONObject;

import ncb.data.interfaces.Customizable;
import ncb.data.interfaces.HasConfig;

public class Tool implements HasConfig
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
		if (allTools.stream().anyMatch(sp -> sp.getName().equals(name)))
		{
			// Dupe, ignore
			return;
		}
		if (name.startsWith("One ") && !allTools.isEmpty())
		{
			// Ignore the generic options if we have specific ones
			return;
		}
		Tool newT = new Tool();
		newT.setCustom(custom);
		newT.loadConfig(data);
		allTools.add(newT);
	}

	public Tool()
	{
	}

	// Loading
	private static final List<Tool> allTools = new ArrayList<>();

	public static List<Tool> getAllTools()
	{
		return new ArrayList<>(allTools);
	}

	public static List<Tool> getToolsWithTag(String tag)
	{
		List<Tool> tools = new ArrayList<>();
		for (Tool t : allTools)
		{
			if (t.getTags().contains(tag))
			{
				tools.add(t);
			}
		}
		return tools;
	}

	public static List<Tool> getToolsForOption(String opt)
	{
		if (opt.equals("Any"))
		{
			return Tool.getAllTools();
		}
		else if (opt.startsWith("(") && opt.endsWith(")")) // Tag
		{
			return Tool.getToolsWithTag(opt.substring(1, opt.length() - 1));
		}
		else
		{
			return List.of(Tool.getByName(opt));
		}
	}

	public static Tool getById(int id)
	{
		for (Tool t : allTools)
		{
			if (t.getId() == id)
			{
				return t;
			}
		}
		System.err.println("No tool with id " + id + " was loaded.");
		return null;
	}

	public static Tool getByName(String name)
	{
		for (Tool t : allTools)
		{
			if (t.getName().equals(name))
			{
				return t;
			}
		}
		System.err.println("No tool with name " + name + " was loaded.");
		return null;
	}

	public static Tool addNewTool(String newName)
	{
		if (!newName.isBlank())
		{
			Tool t = new Tool();
			t.setId(generateId());
			t.setName(newName);
			allTools.add(t);
			return t;
		}
		return null;
	}

	public static void sortAll()
	{
		allTools.sort((a, b) -> a.getName().compareTo(b.getName()));
	}

	public static int generateId()
	{
		int newId = Collections.max(allTools.stream().map(hw -> hw.getId()).toList()) + 1;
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
	private String name = "";
	private final List<String> tags = new ArrayList<>();
	private int cost = 0;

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

	public List<String> getTags()
	{
		return tags;
	}

	public void setTags(List<String> tags)
	{
		updateConfig(this.tags, tags, (v) ->
		{
			this.tags.clear();
			this.tags.addAll(v);
		});
	}

	public int getCost()
	{
		return cost;
	}

	public void setCost(int cost)
	{
		updateConfig(this.cost, cost, (v) ->
		{
			this.cost = v;
		});
	}

	@Override
	public JSONObject saveConfig()
	{
		JSONObject json = new JSONObject();

		json = putInt(json, "id", id);
		json = putStr(json, "name", name);
		json = putList(json, "tags", tags);
		json = putInt(json, "cost", cost);

		return json;
	}

	@Override
	public void loadConfig(JSONObject data)
	{
		id = data.optInt("id", -1);
		name = data.getString("name");
		tags.clear();
		tags.addAll(getList(data, "tags"));
		cost = data.optInt("cost", 0);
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

		return getId() == ((Tool) o).getId();
	}

}
