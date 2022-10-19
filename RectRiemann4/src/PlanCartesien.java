import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

import javax.swing.JPanel;

/**
 * Composant permettant de tracer une fonction en segments avec une forme Path2D
 * Il est possible de recadrer la portion visible de la fonction.
 *
 * @author Tin Pham
 */
public class PlanCartesien extends JPanel {
	private static final long serialVersionUID = 1L;

	private final double DEFAUT_X_MIN = -8;
	private final double DEFAUT_X_MAX = 8;
	private final double DEFAUT_Y_MIN = -8;
	private final double DEFAUT_Y_MAX = 8;

	private double xMin = DEFAUT_X_MIN;
	private double xMax = DEFAUT_X_MAX;
	private double yMin = DEFAUT_Y_MIN;
	private double yMax = DEFAUT_Y_MAX;

	private int nbSegmentsPourApproximer = 80;

	private Path2D.Double axes, ligneBrisee, reperes;
	private Rectangle2D.Double rect;
	private Path2D.Double gridX, gridY, reperesX, reperesY;

	private double a = 2.4;
	private double b = 1.1;
	private double c = 0.8;
	private int nbRect = 10;

	/**
	 * Constructeur qui crée le composant et fixe la couleur de fond
	 */
	public PlanCartesien() {
		setBackground(Color.white);
	}// fin du constructeur

	/**
	 * Dessiner la fonction sur le composant
	 * 
	 * @param g Le contexte graphique
	 */
	@Override
	public void paintComponent(Graphics g) {
		super.paintComponent(g);
		Graphics2D g2d = (Graphics2D) g;
		double pixelsParUniteX = getWidth() / (xMax - xMin);
		double pixelsParUniteY = getHeight() / (yMax - yMin);

		double posTexteX;
		double posTexteY;

		AffineTransform mat = new AffineTransform();

		creerAxes();
		creerApproxCourbe();
		creerGrid();

		//creerRect();

		
		// on dessine les axes
		g2d.setColor(Color.blue);
		mat.scale(pixelsParUniteX, pixelsParUniteY);
		mat.translate(-xMin, yMax);
		mat.scale(1, -1);
		g2d.draw(mat.createTransformedShape(axes));

		// on dessine la courbe

		g2d.setColor(Color.magenta);
		g2d.draw(mat.createTransformedShape(ligneBrisee));

		g2d.setColor(Color.lightGray);
		g2d.draw(mat.createTransformedShape(gridX));
		g2d.draw(mat.createTransformedShape(gridY));

		g2d.setColor(Color.black);
		for (int k = (int) xMin + 1; k < (int) (xMax - yMin - 1); k++) {
			posTexteX = (-xMin + k) * pixelsParUniteX;
			g2d.drawString(k + "", (int) (posTexteX), getHeight() / 2);
		}
		for (int k = (int) yMin + 1; k < (int) (yMax - xMin - 1); k++) {
			posTexteY = (-xMin + k) * pixelsParUniteY;

			g2d.drawString(-k + "", getWidth() / 2, (int) (posTexteY));

		}

	/*	g2d.setColor(Color.black);

		/*g2d.setColor(Color.black);

		g2d.fill(mat.createTransformedShape(rect));

		g2d.draw(mat.createTransformedShape(rect)); */


	}// fin paintComponent


	/*private void creerRect() {

		double aire;
		for (int i = (int) (xMin + nbRect / 2); i < (xMax - i) / nbRect; i++) {
			evalFonction(i);
			Rectangle2D.Double rect = new Rectangle2D.Double(0, 0, i, evalFonction(i));
			aire = ((xMax - i) / nbRect) * i;
			aire += aire;
		}
	}
*/

	/**
	 * Creation du Path2D formant la grille
	 */
	private void creerGrid() {
		gridX = new Path2D.Double();
		for (int k = (int) xMin + 1; k < (int) (xMax - yMin - 1); k++) {
			gridX.moveTo(xMin, k);
			gridX.lineTo(xMax, k);
		}
		gridY = new Path2D.Double();
		for (int k = (int) yMin + 1; k < (int) (yMax - xMin - 1); k++) {
			gridY.moveTo(k, yMin);
			gridY.lineTo(k, yMax);
		}

	}

	/**
	 * Creation du Path2D formant les axes
	 */
	private void creerAxes() {
		axes = new Path2D.Double();
		axes.moveTo(xMin, 0);
		axes.lineTo(xMax, 0);
		axes.moveTo(0, yMin);
		axes.lineTo(0, yMax);
	}

	/**
	 * Creation de l'approximation de la courbe sous la forme d'un Path2D
	 */
	private void creerApproxCourbe() {
		double x, y;

		ligneBrisee = new Path2D.Double();
		x = xMin; // on commence a l'extreme gauche
		y = evalFonction(x);
		ligneBrisee.moveTo(x, y);

		for (int k = 1; k < nbSegmentsPourApproximer + 1; k++) {

			x = xMin + k * (xMax - xMin) / nbSegmentsPourApproximer; // on calcule le nouveau x, un peu plus loin,
																		// où on évaluera la fonction de nouveau

			y = evalFonction(x); // modifier cette ligne!!!
			ligneBrisee.lineTo(x, y); // modifier cette ligne!!!

		} // fin for

	}

	/**
	 * Evaluation de la valeur de la fonction en vigueur pour un x donné
	 * 
	 * @param x Valeur de x
	 * @return Valeur de la fonction pour ce x, en fonction de la fonction en
	 *         vigueur
	 */
	private double evalFonction(double x) {
		double y;

		y = a * Math.sin(x) - b * Math.cos(x) + c;

		return (y);
	}

	/**
	 * Modifie le nombre de petits segments de droite qui formeront la courbe
	 * (nombre d'echantillonages)
	 * 
	 * @param nbSegmentsPourApproximer Le nombre de segments voulus
	 */
	public void setNbSegmentsPourApproximer(int nbSegmentsPourApproximer) {
		this.nbSegmentsPourApproximer = nbSegmentsPourApproximer;
		repaint(); // refaire la courbe!
	}

	/**
	 * Permet de modifier les limites entre lesquelles la fonction sera tracee
	 * 
	 * @param xMin Abcisse minimale visible
	 * @param xMax Abcisse maximale visible
	 * @param yMin Ordonnee minimale visible
	 * @param yMax Ordonnee maximale visible
	 */

	public void recadrer(double xMin, double xMax, double yMin, double yMax) {
		this.xMin = xMin;
		this.xMax = xMax;
		this.yMin = yMin;
		this.yMax = yMax;
		repaint(); // refaire la courbe!
	}

	public void setA(double a) {
		this.a = a;
		repaint();
	}

	public void setB(double b) {
		this.b = b;
		repaint();
	}

	public void setC(double c) {
		this.c = c;
		repaint();
	}

	public void setNbRect(int nbRect) {
		this.nbRect = nbRect;
		repaint();
	}

	public void reinitialisation() {
		setNbRect(10);
		setA(2.4);
		setB(1.1);
		setC(0.8);

		repaint();
	}
	
	public void zoomIn() {
		this.xMin = xMin+1;
		this.xMax = xMax-1;
		this.yMin = yMin+1;
		this.yMax = yMax-1;
		
		repaint();
	}
	
	public void zoomOut() {
		this.xMin = xMin-1;
		this.xMax = xMax+1;
		this.yMin = yMin-1;
		this.yMax = yMax+1;
		
		repaint();
	}

}// fin classe