package ncb.ui.DataEditor.Selectors;

import java.awt.BorderLayout;
import java.util.List;

import ncb.data.interfaces.Customizable;
import ncb.data.loadables.Background;
import ncb.ui.DataEditor.EditPanel;
import ncb.ui.DataEditor.SelectorPanel;
import ncb.ui.DataEditor.Editors.BackgroundEditPanel;

public class DataBgSelector extends SelectorPanel
{
	private static final long serialVersionUID = 4961059827421084614L;

	private final BackgroundEditPanel bpp = new BackgroundEditPanel();

	public DataBgSelector()
	{
		super("Background");

		updateItems();

		display.add(bpp, BorderLayout.CENTER);
	}

	@Override
	protected Customizable createNew(String name)
	{
		return Background.addNewBackground(name);
	}

	@Override
	protected EditPanel getEditPanel()
	{
		return bpp;
	}

	@Override
	protected List<? extends Customizable> getItemsList()
	{
		return Background.getAllBackgrounds();
	}
}
