package com.labelprinter;

import javax.swing.*;
import java.awt.*;
import java.awt.print.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class PrintHandler implements Printable {
    private List<Label> labels;
    private int rows, cols;
    private double marginTop, marginLeft, marginRight, marginBottom, cellPadding;
    private String dateFormat;
    private static final double A4_WIDTH_MM = 210;
    private static final double A4_HEIGHT_MM = 297;
    private static final int DPI = 72; // Standard for printing
    private int labelsPerPage;
    private int totalPages;

    public PrintHandler(List<Label> labels, int rows, int cols, double marginTop, double marginLeft,
                        double marginRight, double marginBottom, double cellPadding, String dateFormat) {
        this.labels = labels;
        this.rows = rows;
        this.cols = cols;
        this.marginTop = marginTop;
        this.marginLeft = marginLeft;
        this.marginRight = marginRight;
        this.marginBottom = marginBottom;
        this.cellPadding = cellPadding;
        this.dateFormat = dateFormat;
        this.labelsPerPage = rows * cols;
        this.totalPages = (int) Math.ceil((double) labels.size() / labelsPerPage);
    }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        if (pageIndex >= totalPages) return NO_SUCH_PAGE;

        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());

        // Scale mm to pixels
        double scale = DPI / 25.4; // mm to inches to pixels
        double pageWidth = A4_WIDTH_MM * scale;
        double pageHeight = A4_HEIGHT_MM * scale;
        double cellWidth = (A4_WIDTH_MM - marginLeft - marginRight) / cols * scale;
        double cellHeight = (A4_HEIGHT_MM - marginTop - marginBottom) / rows * scale;

        int startLabel = pageIndex * labelsPerPage;
        for (int i = 0; i < labelsPerPage; i++) {
            int labelIndex = startLabel + i;
            if (labelIndex >= labels.size()) break;

            Label label = labels.get(labelIndex);
            int row = i / cols;
            int col = i % cols;

            double x = marginLeft * scale + col * cellWidth;
            double y = marginTop * scale + row * cellHeight;

            // Draw sticker border
            g2d.drawRect((int) x, (int) y, (int) cellWidth, (int) cellHeight);

            // Draw tick box
            g2d.drawRect((int) (x + cellPadding * scale), (int) (y + cellPadding * scale), (int) (10 * scale), (int) (10 * scale));

            // Draw serial index
            g2d.drawString(String.valueOf(label.getPosition()), (int) (x + cellPadding * scale + 15 * scale), (int) (y + cellPadding * scale + 10 * scale));

            // Draw customer code if not null
            String customerCode = label.getCustomerCode();
            if (customerCode != null) {
                g2d.drawString(customerCode, (int) (x + cellPadding * scale), (int) (y + cellPadding * scale + 20 * scale));
            }

            // Draw date
            String dateStr = label.getDate() != null ? label.getDate() : new SimpleDateFormat(dateFormat).format(new Date());
            g2d.drawString(dateStr, (int) (x + cellPadding * scale), (int) (y + cellPadding * scale + 30 * scale));

            // If reprint, add watermark
            if (label.isPrinted()) {
                g2d.setColor(Color.RED);
                g2d.drawString("REPRINT", (int) (x + cellWidth / 2), (int) (y + cellHeight / 2));
                g2d.setColor(Color.BLACK);
            }
        }

        return PAGE_EXISTS;
    }

    public void showPreview() {
        JFrame previewFrame = new JFrame("Print Preview");
        previewFrame.setSize(1600, 1200); //This is the modification, need to be done for fix the appearance of Preview
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(container);
        previewFrame.add(scrollPane);

        double previewScale = 1.0; // Increased to 1.0 for full-scale A4 appearance
        int previewWidth = (int) (A4_WIDTH_MM * DPI / 25.4 * previewScale);
        int previewHeight = (int) (A4_HEIGHT_MM * DPI / 25.4 * previewScale);

        PageFormat pf = new PageFormat();
        Paper paper = new Paper();
        double fullWidth = A4_WIDTH_MM * DPI / 25.4;
        double fullHeight = A4_HEIGHT_MM * DPI / 25.4;
        paper.setSize(fullWidth, fullHeight);
        paper.setImageableArea(0, 0, fullWidth, fullHeight);
        pf.setPaper(paper);

        for (int page = 0; page < totalPages; page++) {
            BufferedImage bi = new BufferedImage((int) fullWidth, (int) fullHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = bi.createGraphics();
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, (int) fullWidth, (int) fullHeight);
            g2d.setColor(Color.BLACK); // Reset color to black after filling background
            try {
                print(g2d, pf, page);
            } catch (PrinterException e) {
                e.printStackTrace();
            }
            g2d.dispose();

            // Scale the image for preview
            BufferedImage scaledImage = new BufferedImage(previewWidth, previewHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2dScaled = scaledImage.createGraphics();
            g2dScaled.drawImage(bi, 0, 0, previewWidth, previewHeight, null);
            g2dScaled.dispose();

            JLabel pageLabel = new JLabel(new ImageIcon(scaledImage));
            pageLabel.setBorder(BorderFactory.createTitledBorder("Page " + (page + 1)));
            container.add(pageLabel);
        }

        previewFrame.revalidate();
        previewFrame.repaint();
        previewFrame.setVisible(true);
    }

    public void printLabels() {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setPrintable(this);
        if (job.printDialog()) {
            try {
                job.print();
            } catch (PrinterException e) {
                e.printStackTrace();
            }
        }
    }
}