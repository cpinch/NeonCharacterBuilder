package ncb.data.enums;

import java.util.Collections;
import java.util.List;

import ncb.data.loadables.VehicleClass;

public enum VehicleSelectionType
{
	NONE, ANY, STARSHIPS;

	public List<VehicleClass> getValidVehicleClasses()
	{
		switch (this)
		{
			case ANY:
				return VehicleClass.getAllVehicleClasses();
			case STARSHIPS:
				return VehicleClass.getAllStarshipClasses();
			case NONE:
			default:
				return Collections.emptyList();
		}
	}

	@Override
	public String toString()
	{
		return name().substring(0, 1).toUpperCase() + name().substring(1).toLowerCase();
	}

	public static VehicleSelectionType fromString(String s)
	{
		return valueOf(s.toUpperCase());
	}
}
