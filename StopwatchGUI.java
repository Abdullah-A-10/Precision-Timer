import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class StopwatchGUI extends JFrame {
    private Stopwatch stopwatch;
    private Timer displayTimer;
    private JLabel timeLabel;
    private JButton startButton, pauseButton, resetButton, lapButton;
    private DefaultListModel<String> lapListModel;
    private JList<String> lapList;
    
    // Store lap times 
    private List<Long> lapTimes;
    private long lastLapTime;
    
    // Labels for segmented time display
    private JLabel hoursLabel, minutesLabel, secondsLabel, millisLabel;
    
    // Color scheme
    private static final Color DARK_BG = new Color(25, 25, 35);
    private static final Color DARKER_BG = new Color(20, 20, 25);
    private static final Color LIGHT_TEXT = new Color(230, 230, 240);
    private static final Color ACCENT_COLOR = new Color(0, 180, 255);
    private static final Color ACCENT_DARK = new Color(0, 120, 200);
    private static final Color PAUSE_COLOR = new Color(255, 170, 50);
    private static final Color RESET_COLOR = new Color(255, 90, 90);
    private static final Color LAP_COLOR = new Color(80, 220, 120);
    
    // Sound constants
    private static final int START_BEEP_FREQ = 800;
    private static final int PAUSE_BEEP_FREQ = 600;
    private static final int RESET_BEEP_FREQ = 400;
    private static final int LAP_BEEP_FREQ = 1000;
    private static final int BEEP_DURATION = 150;
    
    public StopwatchGUI() {
        stopwatch = new Stopwatch();
        lapTimes = new ArrayList<>();
        lastLapTime = 0;
        setupGUI();
        setupDisplayTimer();
    }
    
    private void setupGUI() {
        setTitle("Digital Stopwatch");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        
        // Main container with gradient background
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gradient = new GradientPaint(
                    0, 0, DARK_BG, 
                    getWidth(), getHeight(), new Color(35, 35, 45)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Time display panel (center)
        JPanel timePanel = createTimePanel();
        
        // Control buttons panel (south)
        JPanel controlPanel = createControlPanel();
        
        // Lap times panel (east)
        JPanel lapPanel = createLapPanel();
        
        mainPanel.add(timePanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);
        mainPanel.add(lapPanel, BorderLayout.EAST);
        
        add(mainPanel);
        
        // Window settings
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(900, 500));
    }
    
    private JPanel createTimePanel() {
        // Main time panel with gradient border
        JPanel panel = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // gradient border
                int borderWidth = 3;
                for (int i = 0; i < borderWidth; i++) {
                    float ratio = (float) i / borderWidth;
                    Color borderColor = new Color(
                        (int)(ACCENT_COLOR.getRed() * (1 - ratio) + 60 * ratio),
                        (int)(ACCENT_COLOR.getGreen() * (1 - ratio) + 60 * ratio),
                        (int)(ACCENT_COLOR.getBlue() * (1 - ratio) + 80 * ratio),
                        150
                    );
                    g2d.setColor(borderColor);
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRoundRect(i, i, getWidth() - 2*i - 1, getHeight() - 2*i - 1, 20, 20);
                }
            }
        };
        panel.setBackground(DARKER_BG);
        panel.setBorder(new EmptyBorder(25, 25, 20, 25));
        
        // title label at the top
        JLabel titleLabel = new JLabel("PRECISION TIMER", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD | Font.ITALIC, 20));
        titleLabel.setForeground(LAP_COLOR);
        titleLabel.setBorder(new EmptyBorder(0, 0, 20, 0));
        
        // Create main time display panel
        JPanel timeDisplayContainer = new JPanel(new BorderLayout());
        timeDisplayContainer.setOpaque(false);
        
        // Create panel for segmented time display
        JPanel timeSegmentsPanel = new JPanel(new GridBagLayout());
        timeSegmentsPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 5, 0, 5);
        
        // Create time segments with labels on top
        String[] timeUnits = {"HOURS", "MINUTES", "SECONDS", "MILLISECONDS"};
        
        for (int i = 0; i < 4; i++) {
            // Create container for each time segment
            JPanel segmentContainer = new JPanel(new BorderLayout(0, 5));
            segmentContainer.setOpaque(false);
            
            // Create label for time unit (above the number)
            JLabel unitLabel = new JLabel(timeUnits[i], SwingConstants.CENTER);
            unitLabel.setFont(new Font("Arial", Font.BOLD, 16));
            unitLabel.setForeground(new Color(180, 180, 200));
            
            // Create the time number display
            JLabel timePartLabel = new JLabel("00", SwingConstants.CENTER);
            timePartLabel.setFont(new Font("Consolas", Font.BOLD, 100));
            timePartLabel.setForeground(ACCENT_COLOR);
            timePartLabel.setOpaque(true);
            timePartLabel.setBackground(new Color(30, 30, 40));
            timePartLabel.setBorder(new CompoundBorder(
                new LineBorder(new Color(70, 70, 90), 3),
                new EmptyBorder(15, 20, 10, 20)
            ));
            
            // Store references to time labels
            switch (i) {
                case 0: hoursLabel = timePartLabel; break;
                case 1: minutesLabel = timePartLabel; break;
                case 2: secondsLabel = timePartLabel; break;
                case 3: 
                    millisLabel = timePartLabel; 
                    timePartLabel.setFont(new Font("Consolas", Font.BOLD, 80));
                    break;
            }
            
            // Add components to segment container
            segmentContainer.add(unitLabel, BorderLayout.NORTH);
            segmentContainer.add(timePartLabel, BorderLayout.CENTER);
            
            // Add segment to panel
            gbc.gridx = i * 2;
            gbc.weightx = 1.0;
            timeSegmentsPanel.add(segmentContainer, gbc);
            
            // Add separator between segments
            if (i < 3) {
                JLabel separator = new JLabel(i == 2 ? "." : ":", SwingConstants.CENTER);
                separator.setFont(new Font("Consolas", Font.BOLD, 90));
                separator.setForeground(ACCENT_COLOR);
                separator.setOpaque(false);
                
                gbc.gridx = i * 2 + 1;
                gbc.weightx = 0.0;
                timeSegmentsPanel.add(separator, gbc);
            }
        }
        
        // Hidden full time label (for lap times)
        timeLabel = new JLabel("00:00:00.000");
        timeLabel.setVisible(false);
        
        // Add all components
        timeDisplayContainer.add(timeSegmentsPanel, BorderLayout.CENTER);
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(timeDisplayContainer, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createControlPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Button size
        Dimension buttonSize = new Dimension(140, 50);
        
        startButton = createStyledButton(">> START", ACCENT_COLOR, ACCENT_DARK);
        startButton.setPreferredSize(buttonSize);
        startButton.addActionListener(e -> {
            playBeep(START_BEEP_FREQ, BEEP_DURATION);
            startStopwatch();
        });
        
        pauseButton = createStyledButton(">> PAUSE", PAUSE_COLOR, new Color(200, 130, 40));
        pauseButton.setPreferredSize(buttonSize);
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> {
            playBeep(PAUSE_BEEP_FREQ, BEEP_DURATION);
            pauseStopwatch();
        });
        
        resetButton = createStyledButton(">> RESET", RESET_COLOR, new Color(200, 60, 60));
        resetButton.setPreferredSize(buttonSize);
        resetButton.addActionListener(e -> {
            playBeep(RESET_BEEP_FREQ, BEEP_DURATION);
            resetStopwatch();
        });
        
        lapButton = createStyledButton(">> LAP", LAP_COLOR, new Color(60, 180, 100));
        lapButton.setPreferredSize(buttonSize);
        lapButton.setEnabled(false);
        lapButton.addActionListener(e -> {
            playBeep(LAP_BEEP_FREQ, BEEP_DURATION);
            recordLap();
        });
        
        // Add buttons to panel
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(startButton, gbc);
        
        gbc.gridx = 1;
        panel.add(pauseButton, gbc);
        
        gbc.gridx = 2;
        panel.add(resetButton, gbc);
        
        gbc.gridx = 3;
        panel.add(lapButton, gbc);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color baseColor, Color darkColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw gradient background
                GradientPaint gradient;
                if (getModel().isPressed()) {
                    gradient = new GradientPaint(0, 0, darkColor, 0, getHeight(), baseColor.darker());
                } else if (getModel().isRollover()) {
                    gradient = new GradientPaint(0, 0, baseColor.brighter(), 0, getHeight(), baseColor);
                } else {
                    gradient = new GradientPaint(0, 0, baseColor, 0, getHeight(), darkColor);
                }
                
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Draw gradient border
                int borderWidth = 2;
                for (int i = 0; i < borderWidth; i++) {
                    float ratio = (float) i / borderWidth;
                    Color borderColor = new Color(
                        (int)(baseColor.brighter().getRed() * (1 - ratio) + baseColor.darker().getRed() * ratio),
                        (int)(baseColor.brighter().getGreen() * (1 - ratio) + baseColor.darker().getGreen() * ratio),
                        (int)(baseColor.brighter().getBlue() * (1 - ratio) + baseColor.darker().getBlue() * ratio)
                    );
                    g2d.setColor(borderColor);
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRoundRect(i, i, getWidth() - 2*i - 1, getHeight() - 2*i - 1, 15, 15);
                }
                
                // Draw text
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                
                // Text shadow for better visibility
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.drawString(getText(), x+1, y+1);
                
                // Main text
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont().deriveFont(Font.BOLD, 14));
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add tooltips
        if (text.contains("START")) button.setToolTipText("Start timing (10ms precision)");
        else if (text.contains("PAUSE")) button.setToolTipText("Pause stopwatch");
        else if (text.contains("RESET")) button.setToolTipText("Reset to zero");
        else if (text.contains("LAP")) button.setToolTipText("Record lap time");
        
        return button;
    }
    
    private JPanel createLapPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw gradient border for lap panel
                int borderWidth = 2;
                for (int i = 0; i < borderWidth; i++) {
                    float ratio = (float) i / borderWidth;
                    Color borderColor = new Color(
                        (int)(LAP_COLOR.getRed() * ratio + 40 * (1 - ratio)),
                        (int)(LAP_COLOR.getGreen() * ratio + 40 * (1 - ratio)),
                        (int)(LAP_COLOR.getBlue() * ratio + 50 * (1 - ratio)),
                        150
                    );
                    g2d.setColor(borderColor);
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRoundRect(i, i, getWidth() - 2*i - 1, getHeight() - 2*i - 1, 15, 15);
                }
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(350, 0));
        
        // Title label
        JLabel titleLabel = new JLabel(" LAP TIMES ", SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw gradient background for title
                GradientPaint gradient = new GradientPaint(
                    0, 0, new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), ACCENT_COLOR.getBlue(), 50),
                    getWidth(), 0, new Color(LAP_COLOR.getRed(), LAP_COLOR.getGreen(), LAP_COLOR.getBlue(), 50)
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                super.paintComponent(g);
                
                // Draw gradient underline
                g2d.setStroke(new BasicStroke(2));
                GradientPaint underlineGradient = new GradientPaint(
                    0, getHeight() - 2, ACCENT_COLOR,
                    getWidth(), getHeight() - 2, LAP_COLOR
                );
                g2d.setPaint(underlineGradient);
                g2d.drawLine(10, getHeight() - 2, getWidth() - 10, getHeight() - 2);
            }
        };
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(ACCENT_COLOR);
        titleLabel.setBorder(new EmptyBorder(8, 5, 8, 5));
        
        // Create header panel
        JPanel headerPanel = new JPanel(new GridLayout(1, 3)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw header bottom border with gradient
                g2d.setStroke(new BasicStroke(1));
                GradientPaint borderGradient = new GradientPaint(
                    0, getHeight() - 1, ACCENT_COLOR,
                    getWidth(), getHeight() - 1, ACCENT_COLOR.darker()
                );
                g2d.setPaint(borderGradient);
                g2d.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
            }
        };
        headerPanel.setBackground(new Color(40, 40, 50));
        headerPanel.setBorder(new EmptyBorder(8, 15, 8, 15));
        
        JLabel lapHeader = new JLabel("LAP", SwingConstants.CENTER);
        lapHeader.setForeground(ACCENT_COLOR);
        lapHeader.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel lapTimeHeader = new JLabel("LAP TIME", SwingConstants.CENTER);
        lapTimeHeader.setForeground(LAP_COLOR);
        lapTimeHeader.setFont(new Font("Arial", Font.BOLD, 12));
        
        JLabel totalTimeHeader = new JLabel("TOTAL TIME", SwingConstants.CENTER);
        totalTimeHeader.setForeground(ACCENT_COLOR);
        totalTimeHeader.setFont(new Font("Arial", Font.BOLD, 12));
        
        headerPanel.add(lapHeader);
        headerPanel.add(lapTimeHeader);
        headerPanel.add(totalTimeHeader);
        
        lapListModel = new DefaultListModel<>();
        lapList = new JList<>(lapListModel);
        lapList.setFont(new Font("Consolas", Font.PLAIN, 14));
        lapList.setForeground(LIGHT_TEXT);
        lapList.setBackground(new Color(40, 40, 50));
        lapList.setSelectionBackground(ACCENT_COLOR);
        lapList.setSelectionForeground(Color.WHITE);
        lapList.setBorder(new EmptyBorder(10, 15, 10, 15));
        
        // Custom cell renderer for lap list
        lapList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                
                label.setBorder(new CompoundBorder(
                    new MatteBorder(0, 0, 1, 0, new Color(60, 60, 70)),
                    new EmptyBorder(8, 15, 8, 15)
                ));
                label.setOpaque(true);
                
                if (isSelected) {
                    label.setBackground(ACCENT_COLOR);
                    label.setForeground(Color.WHITE);
                } else {
                    // Alternate row colors
                    if (index % 2 == 0) {
                        label.setBackground(new Color(45, 45, 55));
                    } else {
                        label.setBackground(new Color(50, 50, 60));
                    }
                    label.setForeground(LIGHT_TEXT);
                }
                
                return label;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(lapList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(new Color(40, 40, 50));
        scrollPane.setColumnHeaderView(headerPanel);
        
        // Lap counter panel
        JPanel lapFooter = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw top border with gradient
                g2d.setStroke(new BasicStroke(1));
                GradientPaint borderGradient = new GradientPaint(
                    0, 0, ACCENT_COLOR,
                    getWidth(), 0, ACCENT_COLOR.darker()
                );
                g2d.setPaint(borderGradient);
                g2d.drawLine(0, 0, getWidth(), 0);
            }
        };
        lapFooter.setOpaque(false);
        lapFooter.setBorder(new EmptyBorder(5, 15, 5, 15));
        
        JLabel lapCountLabel = new JLabel(" Laps: 0 ");
        lapCountLabel.setForeground(new Color(180, 180, 200));
        lapCountLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        lapFooter.add(lapCountLabel, BorderLayout.WEST);
        
        // Update lap count when list changes
        lapListModel.addListDataListener(new javax.swing.event.ListDataListener() {
            @Override
            public void intervalAdded(javax.swing.event.ListDataEvent e) {
                lapCountLabel.setText(" Laps: " + lapListModel.size() + " ");
            }
            
            @Override
            public void intervalRemoved(javax.swing.event.ListDataEvent e) {
                lapCountLabel.setText(" Laps: " + lapListModel.size() + " ");
            }
            
            @Override
            public void contentsChanged(javax.swing.event.ListDataEvent e) {
                lapCountLabel.setText(" Laps: " + lapListModel.size() + " ");
            }
        });
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(lapFooter, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private void setupDisplayTimer() {
        displayTimer = new Timer(10, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDisplay();
            }
        });
    }
    
    private void updateDisplay() {
        long elapsed = stopwatch.getElapsedTimeMillis();
        long hours = elapsed / 3600000;
        long minutes = (elapsed % 3600000) / 60000;
        long seconds = (elapsed % 60000) / 1000;
        long millis = elapsed % 1000;
        
        // Update segmented display
        hoursLabel.setText(String.format("%02d", hours));
        minutesLabel.setText(String.format("%02d", minutes));
        secondsLabel.setText(String.format("%02d", seconds));
        millisLabel.setText(String.format("%03d", millis));
        
        // Update hidden full time label for lap times
        timeLabel.setText(String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis));
    }
    
    private String formatTime(long milliseconds) {
        long hours = milliseconds / 3600000;
        long minutes = (milliseconds % 3600000) / 60000;
        long seconds = (milliseconds % 60000) / 1000;
        long millis = milliseconds % 1000;
        
        return String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, millis);
    }
    
    private String formatShortTime(long milliseconds) {
        long minutes = milliseconds / 60000;
        long seconds = (milliseconds % 60000) / 1000;
        long millis = milliseconds % 1000;
        
        if (minutes > 0) {
            return String.format("%02d:%02d.%03d", minutes, seconds, millis);
        } else {
            return String.format("%02d.%03d", seconds, millis);
        }
    }
    
    //  Play beep sound
    private void playBeep(int frequency, int duration) {
        try {
            Toolkit.getDefaultToolkit().beep();
             // New Beeps
            
            Runnable beepRunnable = () -> {
                try {
                    
                    javax.sound.sampled.AudioFormat af = 
                        new javax.sound.sampled.AudioFormat(8000f, 8, 1, true, false);
                    javax.sound.sampled.SourceDataLine sdl = 
                        javax.sound.sampled.AudioSystem.getSourceDataLine(af);
                    sdl.open(af);
                    sdl.start();
                    
                    byte[] buf = new byte[1];
                    for (int i = 0; i < duration * 8; i++) {
                        double angle = i / (8000.0 / frequency) * 2.0 * Math.PI;
                        buf[0] = (byte)(Math.sin(angle) * 127);
                        sdl.write(buf, 0, 1);
                    }
                    
                    sdl.drain();
                    sdl.stop();
                    sdl.close();
                } catch (Exception ex) {
                    // Fall back to default beep
                    Toolkit.getDefaultToolkit().beep();
                }
            };
            new Thread(beepRunnable).start();
            
        } catch (Exception e) {
            // Silent fallback if sound fails
        }
    }
    
    private void startStopwatch() {
        stopwatch.start();
        displayTimer.start();
        startButton.setEnabled(false);
        pauseButton.setEnabled(true);
        resetButton.setEnabled(true);
        lapButton.setEnabled(true);
        startButton.setToolTipText("Running...");
    }
    
    private void pauseStopwatch() {
        stopwatch.pause();
        displayTimer.stop();
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        startButton.setText(">> RESUME");
        startButton.setToolTipText("Resume timing");
    }
    
    private void resetStopwatch() {
        stopwatch.reset();
        displayTimer.stop();
        
        // Reset segmented display
        hoursLabel.setText("00");
        minutesLabel.setText("00");
        secondsLabel.setText("00");
        millisLabel.setText("000");
        timeLabel.setText("00:00:00.000");
        
        lapListModel.clear();
        lapTimes.clear();
        lastLapTime = 0;
        startButton.setEnabled(true);
        pauseButton.setEnabled(false);
        lapButton.setEnabled(false);
        startButton.setText(">> START");
        startButton.setToolTipText("Start timing (10ms precision)");
    }
    
    private void recordLap() {
        long currentTime = stopwatch.getElapsedTimeMillis();
        long lapDuration;
        
        if (lapTimes.isEmpty()) {
            // First lap
            lapDuration = currentTime;
        } else {
            // Subsequent laps: time since last lap
            lapDuration = currentTime - lastLapTime;
        }
        
        // Store the lap time
        lapTimes.add(lapDuration);
        lastLapTime = currentTime;
        
        int lapNumber = lapTimes.size();
        
        // Create formatted lap entry
        String lapDurationStr = formatShortTime(lapDuration);
        String totalTimeStr = formatTime(currentTime);
        
        // Format lap entry with aligned columns
        String lapInfo = String.format("%-10s %-14s %s", 
            "Lap " + lapNumber, 
            lapDurationStr, 
            totalTimeStr);
        
        lapListModel.addElement(lapInfo);
        
        // Scroll to show latest lap
        lapList.ensureIndexIsVisible(lapListModel.size() - 1);
        
        // Visual feedback
        Timer flashTimer = new Timer(150, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Visual feedback completed
            }
        });
        flashTimer.setRepeats(false);
        flashTimer.start();
    }
}