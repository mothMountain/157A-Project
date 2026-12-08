package app;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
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
		AuthorDAO authorDAO = new AuthorDAO();
		BookCopyDAO bookCopyDAO = new BookCopyDAO();
		BookDAO bookDAO = new BookDAO();
		BorrowDAO borrowDAO = new BorrowDAO();
		BranchDAO branchDAO = new BranchDAO();
		FineDAO fineDAO = new FineDAO();
		MemberDAO memberDAO = new MemberDAO();
		
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel label = new JLabel("LibDatabase", SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        mainPanel.add(label, BorderLayout.NORTH);

        
        
        JTextArea textArea = new JTextArea("Members \n");
        
        
		try {
			List<Member> startingMembers = memberDAO.getAllMembers();
			
			for (Member startingMember : startingMembers) {
				textArea.append(startingMember.toString() +"\n");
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
        JButton createButton = new JButton("create member");
        createButton.addActionListener(e -> {
        	String userName = JOptionPane.showInputDialog("please enter their name:");
        	String userContact = JOptionPane.showInputDialog("please enter their Contact:");
            if (userName != null && userContact != null) {
            	 try {
            		 memberDAO.addMember(userName, userContact);
                 }  catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
            	
            	 
            } 
        	
            
        }
            
        );
        
        JButton searchButton = new JButton("search members");
        searchButton.addActionListener(e -> {
        	
        	String userInput = JOptionPane.showInputDialog("please enter the member's name or contact");
        	if (userInput != null) {
        	textArea.setText("Members \n");
            try {
    			List<Member> searchedMembers = memberDAO.searchMembers(userInput);
    			
    			for (Member startingMember : searchedMembers) {
    				textArea.append(startingMember.toString() +"\n");
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
        	
        }
        }
        );
        //TODO: add function call
        // the function should be a search command
        // either we could have the user type in an sql command (not user friendly)
        // or we could only search one table (probably books) by one of it's values (ISBN?) 
        JButton readButton = new JButton("show all members");
        readButton.addActionListener(e -> {
            
            textArea.setText("Members \n");
            try {
    			List<Member> startingMembers = memberDAO.getAllMembers();
    			
    			for (Member startingMember : startingMembers) {
    				textArea.append(startingMember.toString() +"\n");
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
        }
        );
        //TODO: replace dialog box with function call
        // update member info or fines?
        //
        JButton updateButton = new JButton("update members");
        updateButton.addActionListener(e -> {
        	
        	String userInput = JOptionPane.showInputDialog("update which member? (please enter the ID):");
            if (userInput != null) {
            	 try {
                     int n = Integer.parseInt(userInput.trim());
                     String userName = JOptionPane.showInputDialog("please enter their new name:");
                 	 String userContact = JOptionPane.showInputDialog("please enter their new Contact:");
                     if (userName != null && userContact != null) {
                     	 
                     		memberDAO.updateMember(n,userName,userContact);
                     		 
                          
         				
                     	
                     	 
                     } 
                     
                     
                 } catch (NumberFormatException e2) {
                     JOptionPane.showMessageDialog(null, "Invalid input. Please enter a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
                 } catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
            	
            	 
            } 
            
            textArea.setText("Members \n");
            try {
    			List<Member> startingMembers = memberDAO.getAllMembers();
    			
    			for (Member startingMember : startingMembers) {
    				textArea.append(startingMember.toString() +"\n");
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
        }
            
        );
        //TODO: replace dialog box with function call
        // delete fines or members? 
        //
        JButton deleteButton = new JButton("delete member");
        deleteButton.addActionListener(e -> {
        	
            //textArea.setText("SHOW UPDATED TABLE");
            
            String userInput = JOptionPane.showInputDialog("delete which member? (please enter the ID):");
            if (userInput != null) {
            	 try {
                     int n = Integer.parseInt(userInput.trim());
                     memberDAO.deleteMember(n);
                 } catch (NumberFormatException e2) {
                     JOptionPane.showMessageDialog(null, "Invalid input. Please enter a whole number.", "Error", JOptionPane.ERROR_MESSAGE);
                 } catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
            	
            	 
            } 
            
            textArea.setText("Members \n");
            try {
    			List<Member> startingMembers = memberDAO.getAllMembers();
    			
    			for (Member startingMember : startingMembers) {
    				textArea.append(startingMember.toString() +"\n");
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
            
            
        }
            
            
        );
        
        JButton searchBooksButton = new JButton("search books");
        searchBooksButton.addActionListener(e -> {
        	
        	String userInput = JOptionPane.showInputDialog("please enter the book's name or genre or ISBN");
        	if (userInput != null) {
        	textArea.setText("Books \n");
            try {
    			List<Book> searchedBook = bookDAO.searchBooks(userInput);
    			
    			for (Book foundBooks : searchedBook) {
    				textArea.append(foundBooks.toString() + '\n');
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
        	
        }
        }
        );
        
        JButton unpayedFinesButton = new JButton("unpaid fines");
        unpayedFinesButton.addActionListener(e -> {
            
            textArea.setText("Unpaid Fines \n");
            try {
    			List<Fine> UnpaidFines = fineDAO.getUnpaidFines();
    			
    			for (Fine uFine : UnpaidFines) {
    				textArea.append(uFine.toString() +"\n");
    			}
    		} catch (SQLException e2) {
    			// TODO Auto-generated catch block
    			e2.printStackTrace();
    		}
        }
        );
        
        JButton addFineButton = new JButton("add Fine");
        addFineButton.addActionListener(e -> {
        	String userID = JOptionPane.showInputDialog("please enter their name:");
        	String fineType = JOptionPane.showInputDialog("please enter their Contact:");
        	String fineAmount = JOptionPane.showInputDialog("please enter their Contact:");
        	
        	
        	
        	
            if (userID != null && fineType != null && fineAmount != null) {
            	int n = Integer.parseInt(userID.trim());
            	BigDecimal fValue = new BigDecimal(fineAmount);
            	try {
            		 fineDAO.addFine(n, fineType, fValue);
                 }  catch (SQLException e1) {
					// TODO Auto-generated catch block
					e1.printStackTrace();
				}
            	
            	 
            } 
        	
            
        }
            
        );
        
        
        JPanel bottomPanel = new JPanel(new GridLayout(0, 4, 5, 5));
        
        bottomPanel.add(createButton);
        bottomPanel.add(searchButton);
        bottomPanel.add(readButton);
        bottomPanel.add(updateButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(searchBooksButton);
        bottomPanel.add(unpayedFinesButton);
        bottomPanel.add(addFineButton);
        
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
