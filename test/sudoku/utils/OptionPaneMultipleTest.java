package sudoku.utils;

import javax.swing.*;

/**
 * Created by IntelliJ IDEA.
 * User: Gus
 * Date: 4/1/11
 * Time: 11:43 AM
 */
public class OptionPaneMultipleTest extends JFrame
{
	public OptionPaneMultipleTest()
	{
		JTextField firstName = new JTextField();
		JTextField lastName = new JPasswordField();
		Object[] msg = {"First Name:", firstName, "Last Name (password):", lastName};

		JOptionPane op = new JOptionPane(
			msg,
			JOptionPane.QUESTION_MESSAGE,
			JOptionPane.OK_CANCEL_OPTION,
			null,
			null);

		JDialog dialog = op.createDialog(this, "Enter Name...");
		dialog.setVisible(true);

		int result = JOptionPane.OK_OPTION;

		try
		{
		    result = ((Integer)op.getValue()).intValue();
		}
		catch(Exception uninitializedValue)
		{}

		if(result == JOptionPane.OK_OPTION)
		{
			System.out.println(firstName.getText() + " : " + lastName.getText());
		}
		else
		{
			System.out.println("Canceled");
		}
		System.exit(0); //  Without it, the program keeps running.
	}


	public static void main(String[] args)
	{
		JFrame frame = new OptionPaneMultipleTest();
		frame.setDefaultCloseOperation( EXIT_ON_CLOSE );
		frame.setAlwaysOnTop(true);
		frame.pack();
		frame.setVisible(true);
	}
}
