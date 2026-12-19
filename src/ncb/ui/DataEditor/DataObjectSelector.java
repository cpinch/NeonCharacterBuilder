package ncb.ui.DataEditor;

import java.awt.CardLayout;

import javax.swing.JPanel;
import javax.swing.JTextPane;

import ncb.ui.UILib;
import ncb.ui.DataEditor.Selectors.DataBgSelector;
import ncb.ui.DataEditor.Selectors.DataClsSelector;
import ncb.ui.DataEditor.Selectors.DataFtSelector;
import ncb.ui.DataEditor.Selectors.DataHwSelector;
import ncb.ui.DataEditor.Selectors.DataLgSelector;
import ncb.ui.DataEditor.Selectors.DataSelSelector;
import ncb.ui.DataEditor.Selectors.DataSlSelector;
import ncb.ui.DataEditor.Selectors.DataSpSelector;
import ncb.ui.DataEditor.Selectors.DataSpeSelector;
import ncb.ui.DataEditor.Selectors.DataSubClsSelector;
import ncb.ui.DataEditor.Selectors.DataToolSelector;
import ncb.ui.DataEditor.Selectors.DataVehClsSelector;

public class DataObjectSelector extends JPanel
{
	private static final long serialVersionUID = 4159386163855374790L;

	private final JTextPane instructions;
	private final DataBgSelector bgSel = new DataBgSelector();
	private final DataClsSelector clsSel = new DataClsSelector();
	private final DataFtSelector ftSel = new DataFtSelector();
	private final DataHwSelector hwSel = new DataHwSelector();
	private final DataLgSelector lgSel = new DataLgSelector();
	private final DataSelSelector selSel = new DataSelSelector();
	private final DataSpeSelector speSel = new DataSpeSelector();
	private final DataSlSelector slSel = new DataSlSelector();
	private final DataSpSelector spSel = new DataSpSelector();
	private final DataSubClsSelector subSel = new DataSubClsSelector();
	private final DataVehClsSelector vehSel = new DataVehClsSelector();
	private final DataToolSelector toolSel = new DataToolSelector();

	CardLayout layout = new CardLayout();

	public DataObjectSelector()
	{
		setLayout(layout);

		instructions = UILib.getTextDisplay(
				"<html>Welcome to the Data Editor. This tool is designed to facilitate entering the data from the Neon Odyssey books in order to get the most value out of the character builder.<br><br>To the left you will find the various types of objects that can be created/updated. Once you select one you will see a list of all objects of that type that exist if you wish to update them and a New button to add more.<br><br>See the Data Editor Instructions doc for specifics on how each object's data is configured.<br><br>Don't forget to Save your changes with the button at the bottom. Any changes you make will persist for the current session but they will only be retained for the future if you save them to a custom nlib file.");

		add(instructions, "Instruction");
		add(bgSel, DataTypeSelector.bgStr);
		add(clsSel, DataTypeSelector.clsStr);
		add(ftSel, DataTypeSelector.ftStr);
		add(hwSel, DataTypeSelector.hwStr);
		add(lgSel, DataTypeSelector.lgStr);
		add(selSel, DataTypeSelector.selStr);
		add(speSel, DataTypeSelector.speStr);
		add(slSel, DataTypeSelector.slStr);
		add(spSel, DataTypeSelector.spStr);
		add(subSel, DataTypeSelector.subStr);
		add(toolSel, DataTypeSelector.toolStr);
		add(vehSel, DataTypeSelector.vehCls);
	}

	public void setType(String type)
	{
		layout.show(this, type);
	}
}
