package main;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

import javax.swing.JPanel;

import piece.Bishop;
import piece.King;
import piece.Knight;
import piece.Pawn;
import piece.Piece;
import piece.Queen;
import piece.Rook;

public class GamePanel extends JPanel implements Runnable{
	public static final int WIDTH=1100;
	public static final int HEIGHT=1200;
	final int FPS=60;
	Thread gameThread;
	Board board=new Board();
	Mouse mouse = new Mouse();
	
	//Pieces(tst3mlhom bhal backup)
	public static ArrayList<Piece> pieces= new ArrayList<>();
	public static ArrayList<Piece>simPieces=new ArrayList<>();
	//for promotion
	ArrayList<Piece> promoPieces = new ArrayList<>();
	Piece activeP, checkingP ;
	
	//Color settings (dyal pieces)
	public static final int WHITE=0;
	public static final int BLACK=1;
	int currentColor=WHITE;
	
	//BOOLEANS
	boolean canMove;
	boolean validSquare;
	boolean promotion;
	boolean gameover;
	boolean stalemate;
	
	public GamePanel() {
		
		setPreferredSize(new Dimension(WIDTH,HEIGHT));
		setBackground(Color.black);
		addMouseMotionListener(mouse);
		addMouseListener(mouse);
		
		setPieces();
		//testPromotion();
		//testIllegal();
		copyPieces(pieces,simPieces);
		
	}
	public void launchGame() {
		gameThread=new Thread(this);
		gameThread.start();
		
	}
	public void setPieces() {
		//White team
		//kanstfou kola piece f blasstha 
		pieces.add(new Pawn(WHITE,0,6));
		pieces.add(new Pawn(WHITE,1,6));
		pieces.add(new Pawn(WHITE,2,6));
		pieces.add(new Pawn(WHITE,3,6));
		pieces.add(new Pawn(WHITE,4,6));
		pieces.add(new Pawn(WHITE,5,6));
		pieces.add(new Pawn(WHITE,6,6));
		pieces.add(new Pawn(WHITE,7,6));
		pieces.add(new Rook(WHITE,0,7));
		pieces.add(new Rook(WHITE,7,7));
		pieces.add(new Knight(WHITE,1,7));
		pieces.add(new Knight(WHITE,6,7));
		pieces.add(new Bishop(WHITE,2,7));
		pieces.add(new Bishop(WHITE,5,7));
		pieces.add(new Queen(WHITE,3,7));
		pieces.add(new King(WHITE,4,7));
		//Black team
				//kanstfou kola piece f blasstha 
				pieces.add(new Pawn(BLACK,0,1));
				pieces.add(new Pawn(BLACK,1,1));
				pieces.add(new Pawn(BLACK,2,1));
				pieces.add(new Pawn(BLACK,3,1));
				pieces.add(new Pawn(BLACK,4,1));
				pieces.add(new Pawn(BLACK,5,1));
				pieces.add(new Pawn(BLACK,6,1));
				pieces.add(new Pawn(BLACK,7,1));
				pieces.add(new Rook(BLACK,0,0));
				pieces.add(new Rook(BLACK,7,0));
				pieces.add(new Knight(BLACK,1,0));
				pieces.add(new Knight(BLACK,6,0));
				pieces.add(new Bishop(BLACK,2,0));
				pieces.add(new Bishop(BLACK,5,0));
				pieces.add(new Queen(BLACK,3,0));
				pieces.add(new King(BLACK,4,0));
		
	}
	public void testIllegal() {
		pieces.add(new Pawn( WHITE,7,6));
		pieces.add(new King( WHITE,3,7));
		pieces.add(new King( BLACK,0,3));
		pieces.add(new Bishop( BLACK,1,4));
		pieces.add(new Queen( BLACK,4,5));


	}
	public void testPromotion() {
		
	}
	private void copyPieces(ArrayList<Piece> source, ArrayList<Piece>target ) {
		target.clear();
		for(int i = 0;i< source.size();i++) {
			target.add(source.get(i));
		}
	}
	public void run() {
		//GAME LOOP 
		double drawInterval = 1000000000/FPS;
		double delta=0;
		long lastTime=System.nanoTime();
		long currentTime;
		
		while(gameThread!=null) {
			currentTime = System.nanoTime();
			delta +=(currentTime - lastTime)/drawInterval;
			lastTime = currentTime;
			if(delta>=1) {
				update();
				repaint();
				delta--;
			}
		}
		
	}
	//hna t9dr tbdl (matalan number dyal pieces ola chi haja)
	private void update() {
		if(promotion) {
			promoting();
		}
		else if ( gameover == false && stalemate == false ){

			
			// MOUSE BUTTON PRESSED
			if(mouse.pressed) {
				if(activeP == null) {
					//if the activeP is null, check if you can pick up a piece 
					for(Piece piece: simPieces) {
						//If the mouse is on a piece, pick it up as the activeP
						if(piece.color == currentColor && piece.col == mouse.x/Board.SQUARE_SIZE && piece.row == mouse.y/Board.SQUARE_SIZE) {
							activeP = piece;
						}
						
					}
					
				}
				else {
					//if the player is holding a piece , simulate the move
					simulate();
				}
		
			}
			//MOUSE BUTTON RELEASED
			if(mouse.pressed == false) {
				if(activeP !=null) {
					if(validSquare) {
						//MOVE CONFIRMED
						
						//Update the piece list in case a piece has been captured and removed during the simulation
						copyPieces(simPieces,pieces);
						activeP.updatePosition();
						if(isKingInCheck() && isCheckmate()) {
							gameover = true;
							
						}
						else if(isStalemate() && isKingInCheck() == false) {
							stalemate = true;
						}
						else {//l game ba9a
							if( canPromote()) {
								promotion = true;
							}
							else {
								changePlayer();
							}
						}
					}
					else {
						//The move is not valid so reset everything
						copyPieces(pieces,simPieces);
						activeP.resetPosition();
						activeP = null;
					}
				}
			}
		}
		
	}
	private void simulate() {
		canMove=false;
		validSquare=false;
		
		//Reset the piece list in every loop
		//This is basically for restoring the removed piece during the simulation
		copyPieces(pieces, simPieces);
		
		//ila kan mcliqui 3la chi piece tbdel l position dyalha
		activeP.x=mouse.x - Board.HALF_SQUARE_SIZE;//dik ( - Board.Half.... zedtha bach n9dr 3la l piece mn lwst dyalha)
		activeP.y=mouse.y - Board.HALF_SQUARE_SIZE;
		activeP.col = activeP.getCol(activeP.x);
		activeP.row=activeP.getRow(activeP.y);
		
		//check if the place is hovering over a reachable square
		if(activeP.canMove(activeP.col, activeP.row)) {
			canMove=true;
			// ila wsel chi piece dyal black team i7ydo
			if(activeP.hittingP != null) {
				simPieces.remove(activeP.hittingP.getIndex());
			}
			if(isIllegal(activeP) == false && opponentCanCaptureKing() == false) {
				
				validSquare=true;
			}
			
		}
		
	}
	//illegal move Llking may9dch izid Lchi blassa li y9d yaklo fiha team lakhr
	private boolean isIllegal(Piece king) {
		if(king.type == Type.KING) {
			for( Piece piece :simPieces) {
				if(piece !=king && piece.color != king.color && piece.canMove(king.col, king.row)) {
					return true;
				}
			}
		}
		return false;
	}
	private boolean opponentCanCaptureKing() {
		Piece king = getKing(false);
		for(Piece piece : simPieces) {
			if(piece.color != king.color && piece.canMove(king.col, king.row)) {
				return true;
			}
		}
		return false;
	}
	// bach ncheckiw ila dwro lking rah gameover
	private boolean isKingInCheck() {
		Piece king = getKing(true);
		if(activeP.canMove(king.col,king.row)) {
			checkingP = activeP;
			return true;
		}
		else {
			checkingP = null;
		}
		return false;
	}
	//nl9aw king piece f simPieces
	private Piece getKing(boolean opponent) {
		Piece king = null;
		for( Piece piece : simPieces) {
			if(opponent) {
				if(piece.type == Type.KING && piece.color != currentColor) {
					king = piece;
				}
			}
			else {
				if(piece.type == Type.KING && piece.color == currentColor) {
					king = piece;
				}
			}
		}
		return king;
	}
	private boolean isCheckmate() {
		Piece king = getKing(true);
		if(kingCanMove(king)) {
			return false;
		}
		else {
			// But you still have a chance
			// Check if you can block the attack with your piece
			//Check the pos of the checking piece and the king in check
			int colDiff = Math.abs(checkingP.col - king.col);
			int rowDiff = Math.abs(checkingP.row - king.row);
			if(colDiff == 0) {
				//The checking piece is attacking vertically
				if(checkingP.row < king.row) {
					//The checkingP is above the king
					for(int row = checkingP.row; row < king.row ; row++) {
						for(Piece piece : simPieces) {
							if(piece != king && piece.color != currentColor && piece.canMove(checkingP.col, row)) {
								return false;
							}
						}
					}
				}
				if(checkingP.row > king.row) {
					//The checking piece is below the king
					for(int row = checkingP.row; row > king.row ; row--) {
						for(Piece piece : simPieces) {
							if(piece != king && piece.color != currentColor && piece.canMove(checkingP.col, row)) {
								return false;
							}
						}
					}
				}
			}
			else if (rowDiff == 0) {
				//The checking piece is attacking horizontally
				if(checkingP.col < king.col) {
					//The checking piece is to the left 
					for(int col = checkingP.col; col < king.col ; col++) {
						for(Piece piece : simPieces) {
							if(piece != king && piece.color != currentColor && piece.canMove(col, checkingP.row)) {
								return false;
							}
						}
					}
				}
				if(checkingP.col > king.col) {
					//The checking piece is to the right
					for(int col = checkingP.col; col > king.col ; col--) {
						for(Piece piece : simPieces) {
							if(piece != king && piece.color != currentColor && piece.canMove(col, checkingP.row)) {
								return false;
							}
						}
					}
				}
			}
			else if (colDiff == rowDiff) {
				//The checking piece is attacking diagonally
				if(checkingP.row < king.row) {
					//The checking piece is above the king
					if(checkingP.col < king.col) {
					//the checking P is in the upper left
						for(int col = checkingP.col , row = checkingP.row; col < king.col ; col++ , row++) {
							for(Piece piece : simPieces) {
								if(piece != king && piece.color != currentColor && piece.canMove(col, row)) {
									return false;
								}
							}
						}
					}
					if(checkingP.col > king.col) {
						//The checking piece is in the upper right
						for(int col = checkingP.col , row = checkingP.row; col > king.col ; col-- , row++) {
							for(Piece piece : simPieces) {
								if(piece != king && piece.color != currentColor && piece.canMove(col, row)) {
									return false;
								}
							}
						}
					}
				}
				if(checkingP.row > king.row) {
					//The checking piece is below the king
					if(checkingP.col < king.col) {
					//the checking P is in the lower left
						for(int col = checkingP.col , row = checkingP.row; col < king.col ; col++ , row--) {
							for(Piece piece : simPieces) {
								if(piece != king && piece.color != currentColor && piece.canMove(col, row)) {
									return false;
								}
							}
						}
					}
					if(checkingP.col > king.col) {
						//The checking piece is in the lower right
						for(int col = checkingP.col , row = checkingP.row; col > king.col ; col-- , row--) {
							for(Piece piece : simPieces) {
								if(piece != king && piece.color != currentColor && piece.canMove(col, row)) {
									return false;
								}
							}
						}
					}
				}
				
			}
			
		}
		
		return true;
	}
	//hadi akhir wehda bach ncheckiw ila kan king machi in check walakin wakha hkak may9dr idir ta chi move
	private boolean isStalemate() {
		int count = 0;
		//n7sbo numbre dl pieces
		for(Piece piece : simPieces) {
			if(piece.color != currentColor) {
				count ++;
			}
		}
		// ila b9a gha lpiece d lking bohdha
		if( count == 1) {
			if(kingCanMove(getKing(true)) == false) {
				return true;
			}
		}
		return false;
	}
	private boolean kingCanMove(Piece king) {
		//simulate if there is any square where the king can move to 
		if(isValidMove(king,-1,-1)) { return true;}
		if(isValidMove(king,0,-1)) { return true;}
		if(isValidMove(king,1,-1)) { return true;}
		if(isValidMove(king,-1,0)) { return true;}
		if(isValidMove(king,1,0)) { return true;}
		if(isValidMove(king,-1,1)) { return true;}
		if(isValidMove(king,0,1)) { return true;}
		if(isValidMove(king,1,1)) { return true;}
		return false;
	}
	private boolean isValidMove(Piece king, int colPlus , int rowPlus) {
		boolean isValidMove = false;
		// Update the king's position for a second
		king.col += colPlus;
		king.row += rowPlus;
		if(king.canMove(king.col, king.row)) {
			
			if(king.hittingP !=null) {
				simPieces.remove(king.hittingP.getIndex());
			}
			if(isIllegal(king) == false) {
				isValidMove = true;
			}	
		}
		//Reset the king's pos and restore the removed piece
			king.resetPosition();
			copyPieces(pieces, simPieces);
		return isValidMove;
	}
	//bach nswitchiw l other player kola mra 
	public void changePlayer() {
		if(currentColor == WHITE) {
			currentColor = BLACK;
			//Reset black's two stepped status
			for ( Piece piece : pieces) {
				if( piece.color == BLACK) {
					piece.twoStepped = false;
				}
			}
		}
		else {
			currentColor = WHITE;
			//Reset White two stepped status
			for ( Piece piece : pieces) {
				if( piece.color == WHITE) {
					piece.twoStepped = false;
				}
			}
		}
		activeP = null;
	}
	private boolean canPromote() {
		if( activeP.type == Type.PAWN) {
			if(currentColor == WHITE && activeP.row == 0 || currentColor == BLACK && activeP.row ==7) {
				promoPieces.clear();
				promoPieces.add(new Rook(currentColor,9,2));
				promoPieces.add(new Knight(currentColor,9,3));
				promoPieces.add(new Bishop (currentColor,9,4));
				promoPieces.add(new Queen(currentColor,9,5));
				return true;
			}
		}
		return false;
	}
	private void promoting() {
		if(mouse.pressed) {
			for(Piece piece:promoPieces) {
				if(piece.col == mouse.x/Board.SQUARE_SIZE && piece.row == mouse.y/Board.SQUARE_SIZE) {
					switch(piece.type) {
					case ROOK: simPieces.add(new Rook(currentColor,activeP.col,activeP.row)); break;
					case KNIGHT: simPieces.add(new Knight(currentColor,activeP.col,activeP.row)); break;
					case BISHOP: simPieces.add(new Bishop(currentColor,activeP.col,activeP.row)); break;
					case QUEEN: simPieces.add(new Queen(currentColor,activeP.col,activeP.row)); break;
					default: break;
					}
					simPieces.remove(activeP.getIndex());
					copyPieces(simPieces, pieces);
					activeP = null;
					promotion = false;
					changePlayer();
				}
			}
		}
	}
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		
		Graphics2D g2= (Graphics2D)g;
		//rsmt tableau 
		board.draw(g2);
		//rssmt les pièces
		for(Piece p : simPieces) {
			p.draw(g2);
		}
		if(activeP != null) {
			if(canMove) {
				if(isIllegal(activeP) || opponentCanCaptureKing()) {
					g2.setColor(Color.gray);
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.7f));
					g2.fillRect(activeP.col*Board.SQUARE_SIZE, activeP.row*Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
				}
				else {
					g2.setColor(Color.white);//couleur bida li katle3 fquaare fach kankounou mholdin chi piece
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,0.7f));
					g2.fillRect(activeP.col*Board.SQUARE_SIZE, activeP.row*Board.SQUARE_SIZE, Board.SQUARE_SIZE, Board.SQUARE_SIZE);
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,1f));
				}
			}
			
				
			//anrssmo l activePiece flkher bach mayghtihach square ola l couleur
			activeP.draw(g2);
		}
		//STATUTS MESSAGES
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setFont(new Font("Book Antiqua", Font.PLAIN,40));
		g2.setColor(Color.white);
		
		if(promotion) {
			g2.drawString("Promote to :", 840, 150);
			for(Piece piece : promoPieces) {
				g2.drawImage(piece.image, piece.getX(piece.col), piece.getY(piece.row), Board.SQUARE_SIZE, Board.SQUARE_SIZE, null);
			}
		}
		else {
			if(currentColor == WHITE) {
				g2.drawString("White's turn", 840, 550);
				if(checkingP != null && checkingP.color == BLACK) {
					g2.setColor(Color.red);
					g2.drawString("The King", 840, 650);
					g2.drawString("is in check", 840, 700);
				}
			}
			else {
				g2.drawString("Black's turn", 840, 250);
				if(checkingP != null && checkingP.color == WHITE) {
					g2.setColor(Color.red);
					g2.drawString("The King", 840, 100);
					g2.drawString("is in check", 840, 150);
				}
			}
		}
		if(gameover) {
			String s = "";
			if(currentColor == WHITE) {
				s= "White Wins";
			}
			else {
				s="Black Wins";
			}
			g2.setFont(new Font("Arial",Font.PLAIN ,90));
			g2.setColor(Color.green);
			g2.drawString(s, 200, 420);
		}
		if(stalemate) {
			g2.setFont(new Font("Arial",Font.PLAIN ,90));
			g2.setColor(Color.lightGray);
			g2.drawString("Stalemate", 200, 420);
		}
	}	
}