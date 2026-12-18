package ncb.ui.DataEditor.Editors;

import ncb.data.interfaces.Customizable;
import ncb.data.loadables.VehicleClass;
import ncb.ui.UILib;
import ncb.ui.DataEditor.EditPanel;

public class VehicleEditPanel extends EditPanel
{
	private static final long serialVersionUID = -4113129376172120186L;

	private VehicleClass veh;

	@Override
	protected String getItemName()
	{
		return veh.getName();
	}

	@Override
	protected void setItemName(String s)
	{
		veh.setName(s);
	}

	public VehicleEditPanel()
	{
		super();

		linkedProperties.add(UILib.addLabeledLinkedTextArea(this, 3, "Desc/Examples: ", c, () -> veh.getDesc(),
				(s) -> veh.setDesc(s)));
		c.gridy++;

		linkedProperties.add(UILib.addLabeledLinkedCheckbox(this, "Starship?: ", c, () -> veh.isStarship(),
				(b) -> veh.setStarship(b)));
		c.gridy++;

		setVisible(false);
	}

	@Override
	public void setSelected(Customizable sel)
	{
		veh = (VehicleClass) sel;

		linkedProperties.forEach(l -> l.updateValue());

		setVisible(true);
	}
}
