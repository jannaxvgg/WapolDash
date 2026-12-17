package wapoldash;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.sound.sampled.*;

public class Main extends JFrame {
    private final CardLayout layout = new CardLayout();
    private final JPanel screens = new JPanel(layout);
    private final GamePanel game = new GamePanel();
    private final JLabel highScoreLabel = new JLabel();
    private final JLabel preview = new JLabel("", SwingConstants.CENTER);
    private final JLabel characterName = new JLabel("", SwingConstants.CENTER);

    private final String[] names = {
        "WAPOL", "WADOL", "WOOKI"
    };

    private int highScore;
    private Clip gameplayMusic;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }

    public Main() {
        super("Wapol Dash");
        loadHighScore();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setResizable(false);
        setLocationRelativeTo(null);

        screens.add(createMenu(), "MENU");
        screens.add(game, "GAME");
        setContentPane(screens);

        updatePreview();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveHighScore();
                if (gameplayMusic != null) gameplayMusic.close();
            }
        });
    }

    private JPanel createMenu() {
        JPanel panel = new JPanel(new GridLayout(1, 2));
        panel.setBackground(new Color(18, 24, 48));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(new Color(18, 24, 48));
        left.setBorder(BorderFactory.createEmptyBorder(100, 40, 80, 30));

        JLabel title = new JLabel("WAPOL DASH");
        title.setFont(new Font("Monospaced", Font.BOLD, 38));
        title.setForeground(new Color(255, 210, 80));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("RUN • JUMP • SURVIVE");
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton play = button("PLAY", 20, new Color(65, 105, 225));
        play.setMaximumSize(new Dimension(220, 50));
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.addActionListener(e -> {
            playEffect("sounds/button.wav");
            game.startGame();
            layout.show(screens, "GAME");
            game.requestFocusInWindow();
        });

        highScoreLabel.setFont(new Font("Monospaced", Font.BOLD, 14));
        highScoreLabel.setForeground(Color.LIGHT_GRAY);
        highScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        updateHighScore();

        left.add(title);
        left.add(Box.createVerticalStrut(12));
        left.add(subtitle);
        left.add(Box.createVerticalStrut(65));
        left.add(play);
        left.add(Box.createVerticalStrut(35));
        left.add(highScoreLabel);

        JPanel right = new JPanel(new BorderLayout(10, 15));
        right.setBackground(new Color(18, 24, 48));
        right.setBorder(BorderFactory.createEmptyBorder(100, 20, 80, 40));

        JLabel choose = new JLabel("CHOOSE CHARACTER", SwingConstants.CENTER);
        choose.setFont(new Font("Monospaced", Font.BOLD, 20));
        choose.setForeground(Color.WHITE);

        characterName.setForeground(new Color(255, 210, 80));
        characterName.setFont(new Font("Monospaced", Font.BOLD, 14));

        JPanel character = new JPanel(new BorderLayout());
        character.setOpaque(false);
        character.add(preview, BorderLayout.CENTER);
        character.add(characterName, BorderLayout.SOUTH);

        JButton previous = button("<", 18, new Color(45, 55, 85));
        JButton next = button(">", 18, new Color(45, 55, 85));

        previous.addActionListener(e -> {
            playEffect("sounds/button.wav");
            game.changeCharacter(-1);
            updatePreview();
        });

        next.addActionListener(e -> {
            playEffect("sounds/button.wav");
            game.changeCharacter(1);
            updatePreview();
        });

        JPanel arrows = new JPanel();
        arrows.setOpaque(false);
        arrows.add(previous);
        arrows.add(next);

        right.add(choose, BorderLayout.NORTH);
        right.add(character, BorderLayout.CENTER);
        right.add(arrows, BorderLayout.SOUTH);

        panel.add(left);
        panel.add(right);
        return panel;
    }

    private JButton button(String text, int size, Color color) {
        JButton b = new JButton(text);
        b.setFont(new Font("Monospaced", Font.BOLD, size));
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        return b;
    }

    private void updatePreview() {
        int selected = game.getSelectedCharacter();
        BufferedImage image = game.getCharacterImage();
        characterName.setText(names[selected]);

        if (image != null) {
            preview.setIcon(new ImageIcon(
                image.getScaledInstance(180, 180, Image.SCALE_SMOOTH)));
            preview.setText("");
        } else {
            preview.setIcon(null);
            preview.setText("NO IMAGE");
        }
    }

    private void updateHighScore() {
        highScoreLabel.setText("HIGH SCORE: " + highScore);
    }

    private void loadHighScore() {
        Properties data = new Properties();

        try (FileInputStream in = new FileInputStream("savegame.properties")) {
            data.load(in);
            highScore = Integer.parseInt(data.getProperty("highScore", "0"));
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {
        Properties data = new Properties();
        data.setProperty("highScore", String.valueOf(highScore));

        try (FileOutputStream out = new FileOutputStream("savegame.properties")) {
            data.store(out, "Wapol Dash Save Data");
        } catch (IOException e) {
            System.out.println("Could not save high score.");
        }
    }

    // Background music
    private void playGameplayMusic() {
        try {
            if (gameplayMusic == null) {
                AudioInputStream audio = AudioSystem.getAudioInputStream(
                    new File("sounds/mainbgm.wav"));
                gameplayMusic = AudioSystem.getClip();
                gameplayMusic.open(audio);
                audio.close();
            }

            if (!gameplayMusic.isRunning()) {
                gameplayMusic.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception e) {
            System.out.println("Could not play gameplay music: " + e.getMessage());
        }
    }

    private void pauseGameplayMusic() {
        if (gameplayMusic != null && gameplayMusic.isRunning()) {
            gameplayMusic.stop();
        }
    }

    private void resumeGameplayMusic() {
        if (gameplayMusic != null && !gameplayMusic.isRunning()) {
            gameplayMusic.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    private void stopGameplayMusic() {
        if (gameplayMusic != null) {
            gameplayMusic.stop();
            gameplayMusic.setFramePosition(0);
        }
    }

    // Short sound effects
    private void playEffect(String file) {
        try {
            AudioInputStream audio = AudioSystem.getAudioInputStream(
                new File(file));
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            audio.close();

            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();
        } catch (Exception e) {
            System.out.println("Could not play sound: " + file);
        }
    }

    private class GamePanel extends JPanel {
        private final int PLAYER_X = 100;
        private final int PLAYER_SIZE = 64;
        private final Random random = new Random();
        private final ArrayList<Obstacle> obstacles = new ArrayList<>();
        private final ArrayList<PowerUp> powerUps = new ArrayList<>();
        private final javax.swing.Timer timer;
        private final JButton restartButton;
        private final JButton menuButton;
        private final BufferedImage[] characters = new BufferedImage[3];

        private BufferedImage playerImage;
        private int selectedCharacter;
        private int playerY = 436;
        private int jumpVelocity;
        private int groundOffset;
        private int runFrame, runCounter;
        private int lives, score, slowMoTimer;
        private boolean isJumping, isPaused, isGameOver, shieldActive;

        GamePanel() {
            setBackground(new Color(18, 24, 48));
            setLayout(null);
            setFocusable(true);
            loadCharacters();

            obstacles.add(new Obstacle(900, 476, 25, 32));
            obstacles.add(new Obstacle(1400, 460, 35, 48));
            obstacles.add(new Obstacle(1900, 444, 40, 64));

            timer = new javax.swing.Timer(16, e -> {
                if (!isPaused && !isGameOver) updateGame();
                repaint();
            });

            restartButton = gameButton("RESTART", 350, 340, 200, 45);
            restartButton.setFont(new Font("Monospaced", Font.BOLD, 18));
            restartButton.setBackground(new Color(65, 105, 225));
            restartButton.setVisible(false);
            restartButton.addActionListener(e -> {
                playEffect("sounds/button.wav");
                startGame();
            });
            add(restartButton);

            menuButton = gameButton("MAIN MENU", 720, 20, 150, 35);
            menuButton.addActionListener(e -> {
                playEffect("sounds/button.wav");
                timer.stop();
                stopGameplayMusic();
                saveHighScore();
                updateHighScore();
                layout.show(screens, "MENU");
            });
            add(menuButton);

            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("SPACE"), "jump");
            getActionMap().put("jump", new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    if (!isJumping && !isPaused && !isGameOver) {
                        jumpVelocity = -15;
                        isJumping = true;
                        playEffect("sounds/jump.wav");
                    }
                }
            });

            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("P"), "pause");
            getActionMap().put("pause", new AbstractAction() {
                public void actionPerformed(ActionEvent e) {
                    if (!isGameOver) {
                        isPaused = !isPaused;
                        playEffect("sounds/Pause.wav");

                        if (isPaused) pauseGameplayMusic();
                        else resumeGameplayMusic();
                    }
                }
            });
        }
        private JButton gameButton(String text, int x, int y, int w, int h) {
            JButton b = button(text, 13, new Color(45, 55, 85));
            b.setBounds(x, y, w, h);
            return b;
        }

        private void loadCharacters() {
            String[] files = {
                "assets/wapols.png",
                "assets/wapols2.png",
                "assets/wapols3.png"
            };

            for (int i = 0; i < files.length; i++) {
                try {
                    characters[i] = ImageIO.read(new File(files[i]));
                } catch (IOException e) {
                    System.out.println("Missing image: " + files[i]);
                }
            }

            if (characters[0] != null) {
                if (characters[1] == null)
                    characters[1] = tintImage(characters[0], 0.55f, 0.75f, 1.25f);

                if (characters[2] == null)
                    characters[2] = tintImage(characters[0], 1.25f, 1.05f, 0.55f);

                playerImage = characters[0];
            }
        }

        private BufferedImage tintImage(BufferedImage source,
                                        float red, float green, float blue) {
            BufferedImage result = new BufferedImage(
                source.getWidth(), source.getHeight(),
                BufferedImage.TYPE_INT_ARGB);

            for (int y = 0; y < source.getHeight(); y++) {
                for (int x = 0; x < source.getWidth(); x++) {
                    int pixel = source.getRGB(x, y);
                    int a = pixel >>> 24;
                    int r = Math.min(255, (int) (((pixel >> 16) & 255) * red));
                    int g = Math.min(255, (int) (((pixel >> 8) & 255) * green));
                    int b = Math.min(255, (int) ((pixel & 255) * blue));

                    result.setRGB(x, y,
                        (a << 24) | (r << 16) | (g << 8) | b);
                }
            }
            return result;
        }

        void changeCharacter(int direction) {
            selectedCharacter = (selectedCharacter + direction + 3) % 3;
            playerImage = characters[selectedCharacter];
        }

        int getSelectedCharacter() {
            return selectedCharacter;
        }

        BufferedImage getCharacterImage() {
            return playerImage;
        }

        void startGame() {
            lives = 3;
            score = 0;
            playerY = 436;
            jumpVelocity = 0;
            groundOffset = 0;
            runFrame = runCounter = slowMoTimer = 0;

            isJumping = isPaused = isGameOver = shieldActive = false;

            int x = 900;
            for (Obstacle obstacle : obstacles) {
                obstacle.resetSpeed();
                obstacle.setPosition(x);
                x += obstacle.width + 450;
            }

            powerUps.clear();
            restartButton.setVisible(false);

            playGameplayMusic();
            timer.start();
            requestFocusInWindow();
        }

        private void updateGame() {
            // Jump and running animation
            if (isJumping) {
                playerY += jumpVelocity++;
                if (playerY >= 436) {
                    playerY = 436;
                    jumpVelocity = 0;
                    isJumping = false;
                }
            } else if (++runCounter >= 8) {
                runFrame = (runFrame + 1) % 2;
                runCounter = 0;
            }

            // Floor movement
            int floorSpeed = slowMoTimer > 0 ? 4 : 5;
            groundOffset -= floorSpeed;
            if (groundOffset <= -40) groundOffset += 40;

            score++;

            if (score % 500 == 0)
                for (Obstacle o : obstacles) o.increaseSpeed();

            if (score % 900 == 0 && powerUps.size() < 2)
                powerUps.add(new PowerUp(1100, 430,
                    random.nextBoolean() ? "SLOW-MO" : "SHIELD"));

            if (slowMoTimer > 0) slowMoTimer--;

            // Move obstacles
            for (int i = 0; i < obstacles.size(); i++) {
                Obstacle o = obstacles.get(i);
                o.update(slowMoTimer > 0);

                if (o.x + o.width < 0) respawnObstacle(i);
            }

            // Move and collect power-ups
            for (int i = powerUps.size() - 1; i >= 0; i--) {
                PowerUp p = powerUps.get(i);
                p.x -= 5;

                if (p.x + p.size < 0) {
                    powerUps.remove(i);
                } else if (p.collidesWith(PLAYER_X, playerY, PLAYER_SIZE)) {
                    playEffect("sounds/power ups.wav");

                    if (p.type.equals("SLOW-MO")) slowMoTimer = 600;
                    else shieldActive = true;

                    powerUps.remove(i);
                }
            }

            // Check obstacle collisions
            for (int i = 0; i < obstacles.size(); i++) {
                if (obstacles.get(i).collidesWith(
                        PLAYER_X, playerY, PLAYER_SIZE)) {
                    if (shieldActive) shieldActive = false;
                    else lives--;

                    respawnObstacle(i);
                }
            }

            if (lives <= 0) endGame();
        }

        private void respawnObstacle(int index) {
            int farthest = 1100;

            for (int i = 0; i < obstacles.size(); i++) {
                if (i != index) {
                    Obstacle o = obstacles.get(i);
                    farthest = Math.max(farthest, o.x + o.width + 450);
                }
            }

            obstacles.get(index).setPosition(farthest);
        }

        private void endGame() {
            isGameOver = true;
            timer.stop();
            stopGameplayMusic();
            playEffect("sounds/game over.wav");

            if (score > highScore) {
                highScore = score;
                saveHighScore();
                updateHighScore();
            }

            restartButton.setVisible(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            g.setColor(new Color(18, 24, 48));
            g.fillRect(0, 0, getWidth(), getHeight());

            g.setColor(new Color(25, 32, 58));
            g.fillRect(0, 500, getWidth(), 100);

            g.setColor(new Color(65, 105, 225));
            g.fillRect(0, 500, getWidth(), 4);

            g.setColor(new Color(55, 70, 105));
            for (int x = -40; x < getWidth(); x += 40) {
                g.fillRect(x + groundOffset, 540, 16, 4);
                g.fillRect(x + groundOffset + 20, 565, 8, 4);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("Monospaced", Font.BOLD, 18));
            g.drawString("LIVES: " + lives, 30, 40);
            g.drawString("SCORE: " + score, 30, 75);
            g.drawString("HIGH SCORE: " + highScore, 30, 110);

            g.setFont(new Font("Monospaced", Font.BOLD, 13));
            String power = slowMoTimer > 0 ? "SLOW-MO"
                : shieldActive ? "SHIELD" : "NONE";
            g.drawString("POWER: " + power, 30, 145);

            if (playerImage != null) {
                int offset = (!isJumping && runFrame == 1) ? -3 : 0;
                g.drawImage(playerImage, PLAYER_X, playerY + offset,
                    PLAYER_SIZE, PLAYER_SIZE, this);
            }

            for (Obstacle o : obstacles) o.draw(g);
            for (PowerUp p : powerUps) p.draw(g);

            if (isPaused || isGameOver) {
                g.setColor(new Color(0, 0, 0, 170));
                g.fillRect(0, 0, getWidth(), getHeight());

                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 42));
                drawCentered(g, isGameOver ? "GAME OVER" : "PAUSED", 300);
            }
        }

        private void drawCentered(Graphics g, String text, int y) {
            g.drawString(text,
                (getWidth() - g.getFontMetrics().stringWidth(text)) / 2, y);
        }
        private class Obstacle {
            int x, y, width, height, speed = 5;

            Obstacle(int x, int y, int width, int height) {
                this.x = x;
                this.y = y;
                this.width = width;
                this.height = height;
            }

            void update(boolean slow) {
                x -= slow ? Math.max(3, speed - 2) : speed;
            }

            void setPosition(int x) {
                this.x = x;
            }

            void increaseSpeed() {
                if (speed < 9) speed++;
            }

            void resetSpeed() {
                speed = 5;
            }

            boolean collidesWith(int px, int py, int size) {
                return x < px + size && x + width > px
                    && y < py + size && y + height > py;
            }

            void draw(Graphics g) {
                g.setColor(new Color(130, 145, 175));

                Polygon left = new Polygon(
                    new int[]{x + 2, x + width / 2, x + width / 4},
                    new int[]{y + 14, y + 14, y}, 3);

                Polygon right = new Polygon(
                    new int[]{x + width / 2, x + width - 2,
                        x + width * 3 / 4},
                    new int[]{y + 14, y + 14, y}, 3);

                g.fillPolygon(left);
                g.fillPolygon(right);

                g.setColor(new Color(75, 85, 110));
                g.fillRect(x, y + 12, width, height - 12);

                g.setColor(new Color(130, 145, 175));
                g.drawRect(x, y + 12, width, height - 12);
            }
        }

        private class PowerUp {
            int x, y;
            final int size = 28;
            final String type;

            PowerUp(int x, int y, String type) {
                this.x = x;
                this.y = y;
                this.type = type;
            }

            boolean collidesWith(int px, int py, int playerSize) {
                return x < px + playerSize && x + size > px
                    && y < py + playerSize && y + size > py;
            }

            void draw(Graphics g) {
                g.setColor(type.equals("SLOW-MO")
                    ? new Color(90, 190, 255)
                    : new Color(120, 230, 150));

                g.fillRoundRect(x, y, size, size, 8, 8);

                g.setColor(Color.WHITE);
                g.setFont(new Font("Monospaced", Font.BOLD, 17));
                g.drawString(type.equals("SLOW-MO") ? "T" : "S",
                    x + 7, y + 20);
            }
        }
    }
}