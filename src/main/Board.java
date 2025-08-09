// Board.java
package main;

import java.awt.Color;
import java.awt.Graphics2D;

public class Board {  // Utilisation de 'Board' avec une majuscule
    final int MAX_COL = 8; // Modifiez les valeurs en fonction de votre jeu d'échecs
    final int MAX_ROW = 8; // Modifiez les valeurs en fonction de votre jeu d'échecs
    public static final int SQUARE_SIZE = 100; // Chaque carré de 100x100 pixels
    public static final int HALF_SQUARE_SIZE = 50; // Chaque carré de 100x100 pixels

    public void draw(Graphics2D g2) {
        int c = 0;
        for (int row = 0; row < MAX_ROW; row++) {
            for (int col = 0; col < MAX_COL; col++) {
                if (c == 0) { // Utilisez '==' au lieu de '=' pour la comparaison
                    g2.setColor(new Color(210, 165, 125));
                    c = 1;
                } else {
                    g2.setColor(new Color(175, 115, 70));
                    c = 0;
                }
                g2.fillRect(col * SQUARE_SIZE, row * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
            }
            if(c==0) {
            	c=1;
            }
            else {
            	c=0;
            }
        }
    }
}

