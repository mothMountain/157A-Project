package app;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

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

        
        
        JTextArea textArea = new JTextArea("Members \n");
        
        MemberDAO memberDAO = new MemberDAO();
		try {
			List<Member> startingMembers = memberDAO.getAllMembers();
			
			for (Member startingMember : startingMembers) {
				textArea.append(startingMember.getName() + "\n");
			}
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
        
        
        textArea.setEditable(false);
        mainPanel.add(new JScrollPane(textArea), BorderLayout.CENTER);

        
        //TODO: replace dialog box with function call
        // this one should be an insert
        // maybe adding new books or adding fines, or members (I can add more buttons for each different command)
        JButton createButton = new JButton("create");
        createButton.addActionListener(e -> {
        	JOptionPane.showMessageDialog(this, "U", "Info", JOptionPane.INFORMATION_MESSAGE);
            
        }
            
        );
        
        //TODO: add function call
        // the function should be a search command
        // either we could have the user type in an sql command (not user friendly)
        // or we could only search one table (probably books) by one of it's values (ISBN?) 
        JButton readButton = new JButton("read");
        readButton.addActionListener(e -> {
            
            textArea.setText("UPDATE TEST");
        }
        );
        //TODO: replace dialog box with function call
        // update member info or fines?
        //
        JButton updateButton = new JButton("update");
        updateButton.addActionListener(e -> {
        	JOptionPane.showMessageDialog(this, "U", "Info", JOptionPane.INFORMATION_MESSAGE);
            textArea.setText("SHOW UPDATED TABLE");
        }
            
        );
        //TODO: replace dialog box with function call
        // delete fines or members? 
        //
        JButton deleteButton = new JButton("delete");
        deleteButton.addActionListener(e -> {
        	JOptionPane.showMessageDialog(this, "D", "Info", JOptionPane.INFORMATION_MESSAGE);
            textArea.setText("SHOW UPDATED TABLE");
        }
            
            
        );
        
        JPanel bottomPanel = new JPanel();
        
        bottomPanel.add(createButton);
        bottomPanel.add(readButton);
        bottomPanel.add(updateButton);
        bottomPanel.add(deleteButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        
        add(mainPanel);
    }
	
	//Use LibDatabase to run program, only run LibGUI to test
	public static void main(String[] args) {
        

        
        SwingUtilities.invokeLater(() -> {
            LibGUI app = new LibGUI();
            app.setVisible(true);
        });
    }

}
