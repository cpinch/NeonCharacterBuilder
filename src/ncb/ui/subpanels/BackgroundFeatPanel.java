package ncb.ui.subpanels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.loadables.Background;
import ncb.data.loadables.Feat;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundFeatPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Feat> feats;
	private final JLabel label;
	private final SelectablePanel desc;

	public BackgroundFeatPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.HOMEWORLD, this);

		setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
		setLayout(new GridBagLayout());
		setOpaque(false);
		GridBagConstraints c = UILib.getStandardGBC();

		label = UILib.addLabel(this, "Feat: ");
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");
		c.gridx++;
		feats = UILib.getComboBox(new Feat[0], this);
		add(feats, c);
		c.gridx = 0;
		c.gridy++;
		c.gridwidth = 2;

		c.weighty = 1;
		desc = new SelectablePanel(sheet);
		UILib.addScrollPaneFor(this, desc, c);

		updateProperty(PropertyListener.BACKGROUND);
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (e.getSource().equals(feats))
			{
				Feat f = (Feat) feats.getSelectedItem();
				if (f != null)
				{
					bg.setFeat(f);
					desc.setSelected(f);
				}
			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (bg.getSpecificFeatNames().isEmpty())
			{
				Feat bgFeat = bg.getFeat();
				feats.removeActionListener(this);
				feats.removeAllItems();
				Feat.getAllValidFeatsOfType(sheet, "Origin").forEach(f -> feats.addItem(f));
				feats.addActionListener(this);
				if (((DefaultComboBoxModel<Feat>) feats.getModel()).getIndexOf(bgFeat) > 0)
				{
					feats.setSelectedItem(bgFeat);
				}
				else if (feats.getItemCount() > 0)
				{
					feats.setSelectedIndex(0);
				}
			}
			else
			{
				Feat bgFeat = bg.getFeat();
				feats.removeActionListener(this);
				feats.removeAllItems();
				bg.getSpecificFeats().forEach(f -> feats.addItem(f));
				feats.addActionListener(this);
				if (((DefaultComboBoxModel<Feat>) feats.getModel()).getIndexOf(bgFeat) > 0)
				{
					feats.setSelectedItem(bgFeat);
				}
				else if (feats.getItemCount() > 0)
				{
					feats.setSelectedIndex(0);
				}
			}
		}
	}
}
