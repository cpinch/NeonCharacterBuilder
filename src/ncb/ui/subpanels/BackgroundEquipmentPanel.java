package ncb.ui.subpanels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import ncb.data.StartingEquipment;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundEquipmentPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -1513890001811947077L;

	private final CharacterSheet sheet;

	private final JComboBox<String> selector;

	public BackgroundEquipmentPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;
		setOpaque(false);
		setLayout(new GridBagLayout());
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.EQUIPMENT, this);
		GridBagConstraints c = UILib.getStandardGBC();
		c.insets = new Insets(0, 0, 0, 0);

		selector = UILib.getComboBox(new String[0], this);
		UILib.addLabeledComponent(this, "Equipment: ", selector, c);
		c.gridy++;
	}

	@Override
	public void updateProperty(String prop)
	{
		if (sheet.getBackground() != null)
		{
			selector.removeActionListener(this);
			selector.removeAllItems();
			List<StartingEquipment> equips = sheet.getBackground().getEquipmentOptions();
			for (int i = 0; i < equips.size(); i++)
			{
				if (equips.get(i).getItems().isBlank())
				{
					selector.addItem(equips.get(i).getNotes() + " Notes");
				}
				else
				{
					selector.addItem(equips.get(i).getItems() + " and " + equips.get(i).getNotes() + " Notes");
				}
			}
			selector.addActionListener(this);
			if (selector.getItemCount() > 0)
			{
				selector.setSelectedIndex(sheet.getBackground().getSelectedEquipmentIndex());
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource().equals(selector))
		{
			int index = selector.getSelectedIndex();
			sheet.getBackground().setSelectedEquipmentIndex(index);
		}
	}
}
