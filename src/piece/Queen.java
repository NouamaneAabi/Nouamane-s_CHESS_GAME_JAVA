package piece;

import main.GamePanel;
import main.Type;

public class Queen extends Piece{

	public Queen(int color, int col, int row) {
		super(color, col, row);
		
		type = Type.QUEEN;
		if(color == GamePanel.WHITE) {
			image = getImage("/piece/w-queen");
		}
		else {
			image = getImage("/piece/b-queen");
		}
	}
	//lqueen t9der t7rek ch7al ma bghat o fin ma bghat
	public boolean canMove(int targetCol,int targetRow) {
		if(isWithinBoard(targetCol,targetRow) && isSameSquare(targetCol,targetRow) == false) {
			//Vertical && horizontal
			if(targetCol == preCol || targetRow == preRow) {
				if(isValidSquare(targetCol,targetRow)&& pieceIsOnStraightLine(targetCol,targetRow) == false) {
					return true;
				}
			}
			//diagonal
			if(Math.abs(targetCol - preCol) == Math.abs(targetRow - preRow)) {
				if(isValidSquare(targetCol,targetRow)&& pieceIsOnDiagonalLine(targetCol,targetRow) == false) {
					return true;
				}
			}
		}
		return false;
	}

}
