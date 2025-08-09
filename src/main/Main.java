package main;

import javax.swing.JFrame;

public class Main {
	public static void main(String[]args) {
		JFrame window = new JFrame("Simple chess");
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(true);
		//Hna zedt lgamepanel l window
		GamePanel gp= new GamePanel();
		window.add(gp);
		window.pack();
		
		window.setLocationRelativeTo(null);
		window.setVisible(true);
		//hna drna appel d launchGame li kadir l'appel brassha l run methode bach dakshi ikhdem
		gp.launchGame();
	}
}