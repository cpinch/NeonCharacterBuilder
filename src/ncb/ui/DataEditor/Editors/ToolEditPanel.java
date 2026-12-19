package ncb.ui.DataEditor.Editors;

import java.util.Arrays;

import javax.swing.SpinnerNumberModel;

import ncb.data.interfaces.Customizable;
import ncb.data.loadables.Tool;
import ncb.ui.UILib;
import ncb.ui.DataEditor.EditPanel;

public class ToolEditPanel extends EditPanel
{
	private static final long serialVersionUID = -4113129376172120186L;

	private Tool tool;

	@Override
	protected String getItemName()
	{
		return tool.getName();
	}

	@Override
	protected void setItemName(String s)
	{
		tool.setName(s);
	}

	public ToolEditPanel()
	{
		super();

		linkedProperties.add(UILib.addLabeledLinkedTextField(this, "Tags: ", c, () -> getTags(), (s) -> updateTags(s)));
		c.gridy++;

		linkedProperties.add(UILib.addLabeledLinkedSpinner(this, "Cost: ", c, new SpinnerNumberModel(0, 0, 10000, 1),
				() -> tool.getCost(), (i) -> tool.setCost(i)));
		c.gridy++;

		setVisible(false);
	}

	@Override
	public void setSelected(Customizable sel)
	{
		tool = (Tool) sel;

		linkedProperties.forEach(l -> l.updateValue());

		setVisible(true);
	}

	private String getTags()
	{
		return String.join(", ", tool.getTags());
	}

	private void updateTags(String s)
	{
		tool.setTags(Arrays.asList(s.split(",")).stream().map(t -> t.trim()).toList());
	}
}
