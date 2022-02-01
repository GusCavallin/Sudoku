package sudoku.utils;

import javax.swing.*;
import java.awt.*;

/**
 * Created by IntelliJ IDEA.
 * User: Gus
 * Date: 4/1/11
 * Time: 11:44 AM
 */
class DialogTest extends JFrame
{
    final JLabel lbl = new JLabel("Text entered = ");

    public DialogTest()
    {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setTitle("Dialog Testing");
        setSize(600,300);
        setLocation(200,100);
        JPanel main = new JPanel(new BorderLayout());
        main.add(lbl,BorderLayout.CENTER);
        JButton btn = new JButton("Get some text");
        btn.addActionListener(event -> lbl.setText("<html>Text entered = <br>"+
                new MyJOptionPaneTest().showInputDialog("Enter some text").replaceAll("\\n","<br>")+
                "</html>"));
        main.add(btn,BorderLayout.SOUTH);
        getContentPane().add(main);
    }

    public static void main(String[] args)
    {
        new DialogTest().setVisible(true);
    }
}

