package ncb.ui.DataEditor;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.function.Consumer;
import java.util.function.Supplier;

import javax.swing.JRadioButton;

public class PropertyLinkedRadioButton extends JRadioButton implements HasLinkedProperty
{
	private static final long serialVersionUID = 1745018999383177794L;

	private final Supplier<String> getter;
	private final Consumer<String> setter;
	private final String val;

	public PropertyLinkedRadioButton(String val, Supplier<String> getter, Consumer<String> setter)
	{
		this.val = val;
		this.getter = getter;
		this.setter = setter;
		addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				setValue();
			}
		});
	}

	@Override
	public void updateValue()
	{
		if (getter.get().equals(val))
		{
			setSelected(true);
		}
	}

	private void setValue()
	{
		setter.accept(val);
	}
}
