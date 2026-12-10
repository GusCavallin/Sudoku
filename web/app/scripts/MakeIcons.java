import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/**
 * Draws the web app's icons into public/icons: an SVG and PNGs from the same shapes, so they
 * match. The output is committed; run this again only to change the icon, from web/app:
 *
 *   java scripts/MakeIcons.java
 */
public class MakeIcons {

  private static final int UNITS = 512;
  private static final Color BACKGROUND = new Color(0x1f2933);
  private static final Color GRID = new Color(0xe4e7eb);
  private static final Color THIN = new Color(0x7b8794);
  private static final Color GIVEN = new Color(0xe4e7eb);
  private static final Color ENTRY = new Color(0x7fb2ff);
  private static final Color SELECTED = new Color(0x4a3b12);
  private static final Color RING = new Color(0xe0a43c);

  /** A shape in the 512-unit square, filled with one colour. */
  record Part(Shape shape, Color color) {}

  public static void main(String[] args) throws IOException {
    Path out = Path.of("public", "icons");
    Files.createDirectories(out);

    // "any": a rounded square, as shown in browser tabs and app lists.
    List<Part> rounded = icon(true, 1.0);
    // "maskable" and Apple: the background fills the square (the system rounds or crops it)
    // and the grid shrinks into the safe zone, a circle of 80% of the width.
    List<Part> fullBleed = icon(false, 0.84);

    Files.writeString(out.resolve("icon.svg"), svg(rounded));
    png(rounded, 192, out.resolve("icon-192.png"));
    png(rounded, 512, out.resolve("icon-512.png"));
    png(fullBleed, 512, out.resolve("icon-maskable-512.png"));
    png(fullBleed, 180, out.resolve("apple-touch-icon.png"));
    System.out.println("Icons written to " + out.toAbsolutePath());
  }

  /** One 3×3 box of a Sudoku: three givens, and the selected cell holding one of your entries. */
  static List<Part> icon(boolean roundedCorners, double scale) {
    List<Part> parts = new ArrayList<>();
    parts.add(new Part(roundedCorners
        ? new RoundRectangle2D.Double(0, 0, UNITS, UNITS, 224, 224)
        : new Rectangle2D.Double(0, 0, UNITS, UNITS), BACKGROUND));

    AffineTransform toCentre = new AffineTransform();
    toCentre.translate(UNITS / 2.0, UNITS / 2.0);
    toCentre.scale(scale, scale);
    toCentre.translate(-UNITS / 2.0, -UNITS / 2.0);

    double left = 88, size = 336, cell = size / 3;
    List<Part> box = new ArrayList<>();
    // The selected cell: amber fill and ring, as on the board.
    Rectangle2D selected = new Rectangle2D.Double(left + cell, left + cell, cell, cell);
    box.add(new Part(selected, SELECTED));
    box.add(new Part(new BasicStroke(10).createStrokedShape(
        new Rectangle2D.Double(left + cell + 9, left + cell + 9, cell - 18, cell - 18)), RING));
    // Thin lines between the cells, then the box's thick border on top.
    BasicStroke thin = new BasicStroke(6);
    for (int i = 1; i < 3; i++) {
      double at = left + i * cell;
      box.add(new Part(thin.createStrokedShape(new Rectangle2D.Double(at, left, 0, size)), THIN));
      box.add(new Part(thin.createStrokedShape(new Rectangle2D.Double(left, at, size, 0)), THIN));
    }
    box.add(new Part(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(
        new RoundRectangle2D.Double(left, left, size, size, 28, 28)), GRID));

    box.add(digit("5", 0, 0, left, cell, GIVEN));
    box.add(digit("3", 2, 0, left, cell, GIVEN));
    box.add(digit("8", 0, 2, left, cell, GIVEN));
    box.add(digit("9", 1, 1, left, cell, ENTRY));
    box.add(digit("1", 2, 2, left, cell, GIVEN));

    for (Part part : box) parts.add(new Part(toCentre.createTransformedShape(part.shape()), part.color()));
    return parts;
  }

  /** A digit's outline (not text), centred in its cell, so every renderer draws the same glyph. */
  static Part digit(String text, int column, int row, double left, double cell, Color color) {
    Font font = new Font("Segoe UI", Font.BOLD, 1).deriveFont(78f);
    if (!font.getFamily().equals("Segoe UI")) font = new Font(Font.SANS_SERIF, Font.BOLD, 78);
    GlyphVector glyphs = font.createGlyphVector(new FontRenderContext(null, true, true), text);
    Shape outline = glyphs.getOutline();
    Rectangle2D bounds = outline.getBounds2D();
    double x = left + column * cell + (cell - bounds.getWidth()) / 2 - bounds.getX();
    double y = left + row * cell + (cell - bounds.getHeight()) / 2 - bounds.getY();
    return new Part(AffineTransform.getTranslateInstance(x, y).createTransformedShape(outline), color);
  }

  static String svg(List<Part> parts) {
    StringBuilder svg = new StringBuilder("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 512 512\">\n");
    for (Part part : parts) {
      svg.append("  <path fill=\"").append(String.format("#%06x", part.color().getRGB() & 0xffffff))
          .append("\" d=\"").append(pathData(part.shape())).append("\"/>\n");
    }
    return svg.append("</svg>\n").toString();
  }

  static String pathData(Shape shape) {
    StringBuilder d = new StringBuilder();
    double[] c = new double[6];
    for (PathIterator it = shape.getPathIterator(null); !it.isDone(); it.next()) {
      switch (it.currentSegment(c)) {
        case PathIterator.SEG_MOVETO -> d.append('M').append(points(c, 1));
        case PathIterator.SEG_LINETO -> d.append('L').append(points(c, 1));
        case PathIterator.SEG_QUADTO -> d.append('Q').append(points(c, 2));
        case PathIterator.SEG_CUBICTO -> d.append('C').append(points(c, 3));
        case PathIterator.SEG_CLOSE -> d.append('Z');
        default -> throw new IllegalStateException();
      }
    }
    return d.toString();
  }

  static String points(double[] c, int count) {
    StringBuilder s = new StringBuilder();
    for (int i = 0; i < count * 2; i++) {
      if (i > 0) s.append(' ');
      s.append(String.format(Locale.ROOT, "%.1f", c[i]).replace(".0", ""));
    }
    return s.toString();
  }

  static void png(List<Part> parts, int pixels, Path file) throws IOException {
    BufferedImage image = new BufferedImage(pixels, pixels, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = image.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    g.scale(pixels / (double) UNITS, pixels / (double) UNITS);
    for (Part part : parts) {
      g.setColor(part.color());
      g.fill(part.shape());
    }
    g.dispose();
    ImageIO.write(image, "png", file.toFile());
  }
}
