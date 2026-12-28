package ncb.ui.subpanels;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.loadables.Background;
import ncb.data.loadables.VehicleClass;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundVehiclesPanel extends JPanel implements ListensForChanges, ActionListener
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<VehicleClass> prof1 = new JComboBox<>(
			VehicleClass.getAllVehicleClasses().toArray(new VehicleClass[0]));
	private final JComboBox<VehicleClass> prof2 = new JComboBox<>(
			VehicleClass.getAllVehicleClasses().toArray(new VehicleClass[0]));

	public BackgroundVehiclesPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;
		setBorder(BorderFactory.createEmptyBorder(15, 10, 0, 0));
		setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
		setOpaque(false);
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);

		JLabel label = UILib.addLabel(this, "Vehicle Proficiencies: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");

		prof1.addActionListener(this);
		add(prof1);
		prof2.addActionListener(this);
		add(prof2);

		updateProperty(PropertyListener.BACKGROUND);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(prof1) || e.getSource().equals(prof2))
			{
				VehicleClass vc1 = (VehicleClass) prof1.getSelectedItem();
				prof1.setToolTipText(vc1.getDesc());
				VehicleClass vc2 = (VehicleClass) prof2.getSelectedItem();
				prof2.setToolTipText(vc2.getDesc());
				bg.setVehicleProfsSelected(List.of(vc1, vc2));
			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			List<VehicleClass> vehProfs = bg.getVehicleProfsSelected();
			if (vehProfs.size() >= 2)
			{
				prof2.removeActionListener(this);
				prof2.setSelectedItem(vehProfs.get(1));
				prof2.addActionListener(this);
			}
			else
			{
				if (prof2.getItemCount() > 0)
				{
					prof2.setSelectedIndex(0);
				}
			}
			if (!vehProfs.isEmpty())
			{
				prof1.removeActionListener(this);
				prof1.setSelectedItem(vehProfs.get(0));
				prof1.addActionListener(this);
			}
			else
			{
				if (prof1.getItemCount() > 0)
				{
					prof1.setSelectedIndex(0);
				}
			}
		}
		else
		{
			if (prof1.getItemCount() > 0)
			{
				prof1.setSelectedIndex(0);
			}
			if (prof2.getItemCount() > 0)
			{
				prof2.setSelectedIndex(0);
			}
		}
	}
}
