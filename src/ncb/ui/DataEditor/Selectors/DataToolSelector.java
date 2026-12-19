package ncb.ui.DataEditor.Selectors;

import java.awt.BorderLayout;
import java.util.List;

import ncb.data.interfaces.Customizable;
import ncb.data.loadables.Tool;
import ncb.ui.DataEditor.EditPanel;
import ncb.ui.DataEditor.SelectorPanel;
import ncb.ui.DataEditor.Editors.ToolEditPanel;

public class DataToolSelector extends SelectorPanel
{
	private static final long serialVersionUID = 7915891727989905182L;

	private final ToolEditPanel tep = new ToolEditPanel();

	public DataToolSelector()
	{
		super("Tool");

		display.add(tep, BorderLayout.CENTER);
	}

	@Override
	protected Customizable createNew(String name)
	{
		return Tool.addNewTool(name);
	}

	@Override
	protected EditPanel getEditPanel()
	{
		return tep;
	}

	@Override
	protected List<? extends Customizable> getItemsList()
	{
		return Tool.getAllTools();
	}
}
