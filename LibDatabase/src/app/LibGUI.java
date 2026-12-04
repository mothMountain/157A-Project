package app;

import javax.swing.*;
import java.awt.*;

public class LibGUI extends JFrame {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	public LibGUI() {
		
        setTitle("Java LibDatabase frontend");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); 
        initUI();
    }
	
	private void initUI() {
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel("LibDatabase", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        mainPanel.add(label, BorderLayout.NORTH);

        
        JTextArea textArea = new JTextArea("TEMP");
        textArea.setEditable(false);
        mainPanel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        
        JButton createButton = new JButton("create");
        createButton.addActionListener(e -> 
            JOptionPane.showMessageDialog(this, "Button clicked!", "Info", JOptionPane.INFORMATION_MESSAGE)
        );
        mainPanel.add(createButton, BorderLayout.SOUTH);
        
        JButton readButton = new JButton("read");
        readButton.addActionListener(e -> 
            JOptionPane.showMessageDialog(this, "Button clicked!", "Info", JOptionPane.INFORMATION_MESSAGE)
        );
        mainPanel.add(readButton, BorderLayout.SOUTH);
        

        
        add(mainPanel);
    }
	public static void main(String[] args) {
        

        
        SwingUtilities.invokeLater(() -> {
            LibGUI app = new LibGUI();
            app.setVisible(true);
        });
    }

}
