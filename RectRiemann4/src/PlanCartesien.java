import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Path2D;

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
	private Path2D.Double axes, ligneBrisee;

	private TypeFonction fonctionDesiree = TypeFonction.REGULIERE;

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
		AffineTransform mat = new AffineTransform();

		creerAxes();
		creerApproxCourbe();

		// on dessine les axes
		g2d.setColor(Color.blue);
		mat.scale(pixelsParUniteX, pixelsParUniteY);
		mat.translate(-xMin, yMax);
		mat.scale(1, -1);
		g2d.draw(mat.createTransformedShape(axes));

		// on dessine la courbe

		g2d.setColor(Color.magenta);
		g2d.draw(mat.createTransformedShape(ligneBrisee));

	}// fin paintComponent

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

		if (fonctionDesiree == TypeFonction.REGULIERE) {
			y = 0.2 * Math.pow(x, 2) + x - 4;
		} else {
			y = ((2 * x * x - 2 / (x * x)) / 100);
		}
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

	/**
	 * Modifie au besoin laquelle des deux fonctions on veut dessiner
	 * 
	 * @param type Indicateur de quelle fonction evaluer (2 choix pour cette
	 *             application)
	 */
	public void setFonctionDesiree(TypeFonction type) {
		this.fonctionDesiree = type;
		repaint();
	}

}// fin classe