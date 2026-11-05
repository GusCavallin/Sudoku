package sudoku.utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Created by IntelliJ IDEA.
 * User: Gus
 * Date: 4/1/11
 * Time: 11:45 AM
 */
class MyJOptionPaneDemo extends JOptionPane
{
    public static String showInputDialog(final String message)
    {
        String data;
        class GetData extends JDialog implements ActionListener
        {
            final JTextArea ta = new JTextArea(5,10);
            final JButton btnOK = new JButton("   OK   ");
            final JButton btnCancel = new JButton("Cancel");
            String str = null;
            public GetData()
            {
                setModal(true);
                getContentPane().setLayout(new BorderLayout());
                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                setLocation(400,300);
                getContentPane().add(new JLabel(message),BorderLayout.NORTH);
                getContentPane().add(ta,BorderLayout.CENTER);
                JPanel jp = new JPanel();
                btnOK.addActionListener(this);
                btnCancel.addActionListener(this);
                jp.add(btnOK);
                jp.add(btnCancel);
                getContentPane().add(jp,BorderLayout.SOUTH);
                pack();
                setVisible(true);
            }
            public void actionPerformed(ActionEvent ae)
            {
                if(ae.getSource() == btnOK) str = ta.getText();
                dispose();
            }
            public String getData(){return str;}
        }
        data = new GetData().getData();
        return data;
    }
}
