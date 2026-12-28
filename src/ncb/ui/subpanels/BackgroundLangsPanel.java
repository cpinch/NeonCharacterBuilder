package ncb.ui.subpanels;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;

import ncb.data.loadables.Background;
import ncb.data.loadables.Homeworld;
import ncb.data.loadables.Language;
import ncb.data.loadables.Species;
import ncb.main.CharacterSheet;
import ncb.main.PropertyListener;
import ncb.ui.ListensForChanges;
import ncb.ui.UILib;

public class BackgroundLangsPanel extends JPanel implements ActionListener, ListensForChanges
{
	private static final long serialVersionUID = -2739120980015488390L;

	private final CharacterSheet sheet;

	private final JComboBox<Language> lang1, lang2, lang3;
	private final JLabel suggestions;
	private final JLabel label;

	public BackgroundLangsPanel(CharacterSheet sheet)
	{
		this.sheet = sheet;

		setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
		setLayout(new GridBagLayout());
		setOpaque(false);
		PropertyListener.listenForChanges(PropertyListener.BACKGROUND, this);
		PropertyListener.listenForChanges(PropertyListener.LANGUAGES, this);
		GridBagConstraints c = UILib.getStandardGBC();
		c.insets = new Insets(0, 0, 0, 0);

		label = UILib.addLabel(this, "Languages: ", c);
		label.putClientProperty(FlatClientProperties.STYLE, "font: bold");
		c.gridx++;

		lang1 = UILib.getComboBox(new Language[]
		{ Language.getByName("Common") }, this);
		add(lang1, c);
		c.gridx++;
		lang2 = UILib.getComboBox(Language.getAllLanguages().toArray(new Language[0]), this);
		add(lang2, c);
		c.gridx++;
		lang3 = UILib.getComboBox(Language.getAllLanguages().toArray(new Language[0]), this);
		add(lang3, c);
		c.gridx = 1;
		c.gridy++;

		c.gridwidth = 3;
		suggestions = UILib.addLabel(this, "", c);
		suggestions.putClientProperty(FlatClientProperties.STYLE, "foreground: $suggestion");
	}

	@Override
	public void actionPerformed(ActionEvent e)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (lang1.getSelectedItem() != null && e.getSource().equals(lang1) || e.getSource().equals(lang2)
					|| e.getSource().equals(lang3))
			{
				bg.setLanguagesSelected(List.of((Language) lang1.getSelectedItem(), (Language) lang2.getSelectedItem(),
						(Language) lang3.getSelectedItem()));

			}
		}
	}

	@Override
	public void updateProperty(String prop)
	{
		Background bg = sheet.getBackground();
		if (bg != null)
		{
			if (bg.getLanguageSelectionOptions().isEmpty())
			{
				List<Language> selectedLangs = new ArrayList<>(bg.getLanguagesSelected());
				if (selectedLangs.isEmpty())
				{
					if (lang1.getItemCount() > 0)
					{
						lang1.setSelectedIndex(0);
					}
					if (lang2.getItemCount() > 0)
					{
						lang2.setSelectedIndex(0);
					}
					if (lang3.getItemCount() > 0)
					{
						lang3.setSelectedIndex((lang3.getItemCount() > 1 ? 1 : 0));
					}
				}
				else
				{
					lang1.setSelectedItem(selectedLangs.get(0));
					lang2.setSelectedItem(selectedLangs.get(1));
					lang3.setSelectedItem(selectedLangs.get(2));
				}

				suggestions.setText("<html><i>Suggested Languages: "
						+ String.join(", ", getLanguageSuggestions(sheet.getSpecies(), bg.getHomeworld())));
			}
			else
			{
				// We don't support backgrounds having set langauges for now, but could by
				// adding this block
			}
		}
	}

	private static List<String> getLanguageSuggestions(Species s, Homeworld h)
	{
		List<String> langs = new ArrayList<>();

		String speciesHomeworldName = (s == null || s.getHomeworld() == null) ? "" : s.getHomeworld().getName();
		String charHomeworldName = h == null ? "" : h.getName();

		List<Language> allLanguages = Language.getAllLanguages();

		for (Language l : allLanguages)
		{
			if (l.getName().equals("Common"))
			{
				// This is forced, so ignore
				continue;
			}

			List<String> spokenAt = l.getSpokenAt();
			if (spokenAt.contains("Galaxy-wide") || spokenAt.contains(speciesHomeworldName)
					|| spokenAt.contains(charHomeworldName))
			{
				langs.add(l.getName());
			}
		}

		return langs;
	}
}
