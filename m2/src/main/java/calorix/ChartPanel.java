package calorix;

import javax.swing.*;
import java.awt.*;

public class ChartPanel extends JPanel {
    private double proteinGr = 0, carbGr = 0, fatGr = 0;

    public ChartPanel() {
        setPreferredSize(new Dimension(300, 300));
    }

    public void setData(double p, double c, double f) {
        this.proteinGr = p;
        this.carbGr = c;
        this.fatGr = f;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        double total = proteinGr + carbGr + fatGr;
        if (total <= 0) {
            g.setColor(Color.GRAY);
            g.drawString("No data", getWidth()/2 - 20, getHeight()/2);
            return;
        }
        int x = 10, y = 10, w = Math.min(getWidth()-20, getHeight()-20), h = w;

        double start = 0;
        double pAngle = proteinGr/total * 360.0;
        double cAngle = carbGr/total * 360.0;
        double fAngle = fatGr/total * 360.0;

        g.setColor(new Color(102, 178, 255)); // protein - blueish
        g.fillArc(x, y, w, h, (int)Math.round(start), (int)Math.round(pAngle));
        start += pAngle;
        g.setColor(new Color(102, 255, 178)); // carbs - green
        g.fillArc(x, y, w, h, (int)Math.round(start), (int)Math.round(cAngle));
        start += cAngle;
        g.setColor(new Color(255, 178, 102)); // fats - orange
        g.fillArc(x, y, w, h, (int)Math.round(start), (int)Math.round(fAngle));

        // legend
        int lx = x + w + 10, ly = y + 10;
        g.setColor(new Color(102,178,255));
        g.fillRect(lx, ly, 14, 14);
        g.setColor(Color.BLACK);
        g.drawString(String.format("Protein: %.1fg", proteinGr), lx + 18, ly + 12);

        g.setColor(new Color(102,255,178));
        g.fillRect(lx, ly + 22, 14, 14);
        g.setColor(Color.BLACK);
        g.drawString(String.format("Carbs: %.1fg", carbGr), lx + 18, ly + 34);

        g.setColor(new Color(255,178,102));
        g.fillRect(lx, ly + 44, 14, 14);
        g.setColor(Color.BLACK);
        g.drawString(String.format("Fat: %.1fg", fatGr), lx + 18, ly + 56);
    }
}
