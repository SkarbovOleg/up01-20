import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Лизинг станков «График» — передача истории и журнала на телефон QR-кодами.
 *
 * Заготовка 20, пара 28. Студент: Скарбов Олег.
 * Один кусок — одна запись истории или одна строка журнала.
 * Последовательность: начало, куски с номерами, конец; затем всё повторяется.
 */
public class Передача_15_Скарбов extends JFrame {

    private final List<String> payloads = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private final JLabel imageLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel captionLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel hintLabel = new JLabel("Код меняется каждые 2 секунды", SwingConstants.CENTER);
    private Timer timer;
    private int current = 0;

    public Передача_15_Скарбов(List<String> history, List<String> journal) {
        this(history, journal, 0, true);
    }

    public Передача_15_Скарбов(List<String> history, List<String> journal, int startIndex, boolean auto) {
        super("Лизинг станков «График» — передача на телефон");
        buildSequence(history, journal);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(new Color(0xF4F1EA));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 16, 20));

        JLabel title = new JLabel("ПЕРЕДАЧА НА ТЕЛЕФОН", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(new Color(0x6D787D));
        panel.add(title, BorderLayout.NORTH);

        imageLabel.setPreferredSize(new Dimension(420, 420));
        imageLabel.setBackground(Color.WHITE);
        imageLabel.setOpaque(true);
        panel.add(imageLabel, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(2, 1, 0, 4));
        bottom.setOpaque(false);
        captionLabel.setFont(new Font("Georgia", Font.BOLD, 22));
        captionLabel.setForeground(new Color(0x1F2529));
        hintLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hintLabel.setForeground(new Color(0x6D787D));
        bottom.add(captionLabel);
        bottom.add(hintLabel);
        panel.add(bottom, BorderLayout.SOUTH);

        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);

        showIndex(startIndex);
        if (auto) {
            timer = new Timer(2000, e -> showIndex((current + 1) % payloads.size()));
            timer.start();
        }
        setVisible(true);
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\r", " ").replace("\n", " ");
    }

    private void buildSequence(List<String> history, List<String> journal) {
        int total = history.size() + journal.size();
        int n = 0;
        payloads.add("{\"t\":\"S\",\"n\":" + total + "}");
        labels.add("Начало");
        for (String line : history) {
            n++;
            payloads.add("{\"t\":\"C\",\"i\":" + n + ",\"n\":" + total + ",\"k\":\"H\",\"d\":\"" + esc(line) + "\"}");
            labels.add("Кусок " + n + " из " + total);
        }
        for (String line : journal) {
            n++;
            payloads.add("{\"t\":\"C\",\"i\":" + n + ",\"n\":" + total + ",\"k\":\"J\",\"d\":\"" + esc(line) + "\"}");
            labels.add("Кусок " + n + " из " + total);
        }
        payloads.add("{\"t\":\"E\"}");
        labels.add("Конец");
    }

    public int count() {
        return payloads.size();
    }

    public void showIndex(int index) {
        current = ((index % payloads.size()) + payloads.size()) % payloads.size();
        imageLabel.setIcon(new ImageIcon(makeQr(payloads.get(current))));
        captionLabel.setText(labels.get(current));
    }

    private static BufferedImage makeQr(String text) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
            hints.put(EncodeHintType.MARGIN, 1);
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 420, 420, hints);
            int w = matrix.getWidth();
            int h = matrix.getHeight();
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    img.setRGB(x, y, matrix.get(x, y) ? 0xFF1F2529 : 0xFFFFFFFF);
                }
            }
            return img;
        } catch (Exception e) {
            BufferedImage img = new BufferedImage(420, 420, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 420, 420);
            g.setColor(Color.RED);
            g.drawString("QR недоступен", 140, 210);
            g.dispose();
            return img;
        }
    }
}
