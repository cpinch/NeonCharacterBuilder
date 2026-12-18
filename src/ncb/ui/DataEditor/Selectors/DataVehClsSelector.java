package ncb.ui.DataEditor.Selectors;

import java.awt.BorderLayout;
import java.util.List;

import ncb.data.interfaces.Customizable;
import ncb.data.loadables.VehicleClass;
import ncb.ui.DataEditor.EditPanel;
import ncb.ui.DataEditor.SelectorPanel;
import ncb.ui.DataEditor.Editors.VehicleEditPanel;

public class DataVehClsSelector extends SelectorPanel
{
	private static final long serialVersionUID = 7915891727989905182L;

	private final VehicleEditPanel vep = new VehicleEditPanel();

	public DataVehClsSelector()
	{
		super("Vehicle Class");

		display.add(vep, BorderLayout.CENTER);
	}

	@Override
	protected Customizable createNew(String name)
	{
		return VehicleClass.addNewVehicleClass(name);
	}

	@Override
	protected EditPanel getEditPanel()
	{
		return vep;
	}

	@Override
	protected List<? extends Customizable> getItemsList()
	{
		return VehicleClass.getAllVehicleClasses();
	}
}
