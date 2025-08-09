package main;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class Mouse extends MouseAdapter{
	public int x,y;
	public boolean pressed;
	
	@Override
	public void mousePressed(MouseEvent e) {
		pressed=true;
	}
	@Override
	public void mouseReleased(MouseEvent e) {
		pressed = false;
	}
	//kandetectiw lmouse fin kayna o katakhd x o y la valeur dyal lblassa selon x et y 
	@Override
	public void mouseDragged(MouseEvent e) {
		x = e.getX();
		y= e.getY();
	}
	@Override
	public void mouseMoved(MouseEvent e) {
		x=e.getX();
		y=e.getY();
	}
	
	
}
