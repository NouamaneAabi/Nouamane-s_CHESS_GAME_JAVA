package piece;

import main.GamePanel;
import main.Type;

public class King extends Piece {

	public King(int color, int col, int row) {
		super(color, col, row);
		
		type = Type.KING;
		
		if(color == GamePanel.WHITE) {
			image = getImage("/piece/w-king");
		}
		else {
			image = getImage("/piece/b-king");
		}
	}
	//kanchofo ila kan momkin l king i t7rek lchi square return true snn return false
	public boolean canMove(int targetCol,int targetRow) {
		if(isWithinBoard(targetCol,targetRow)) {
			//precol o prerow rah hya l position l9dima dyal piece
			//COND1:ila bghiti t7rek matalan piece one square 3limn khess row difference tkon 0 o col diff tkoun 1
			//COND2: khes diff lwla tkon katssawi 1 o 7ta tanya tkon katssawi 1 bach t7rek b diagonal
			// condition lwla bach nkhliw piece t7rek gha b quare wahd lisr ola limn ola lfo9 ola lt7t o lcondit tanya bach nkhliwha t7rek b diagonal
			if(Math.abs(targetCol - preCol)+ Math.abs(targetRow - preRow) == 1 || Math.abs(targetCol - preCol)* Math.abs(targetRow - preRow) ==1 ){
				if(isValidSquare(targetCol,targetRow)) {
					return true;
				}
				
			}
		}
		
		return false;
	}

}
