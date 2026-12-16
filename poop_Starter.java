import javax.swing.*;
import javax.sound.sampled.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URL;
// Suman Bad As Hell like i wanna fuck him
public class poop_Starter extends JPanel {
    final String[] poops = {
        "Bradshaw", "classic", "corn", "caramel", "sprout", "cookie_dough",
        "pebble", "toxic_slime", "birthday_cake", "steel", "mushroom",
        "honeycomb", "magma", "frostbite", "wizard", "haunted",
        "dragon_ember", "storm_king", "pharaoh", "heavenly_king", "galaxy"
    };

    final ImageIcon[] prizes = new ImageIcon[poops.length];
    final ImageIcon[] frames = new ImageIcon[14];
    final JLabel imageLabel = new JLabel("", JLabel.CENTER);
    final JTextField input = new JTextField(15);
    final JLabel result = new JLabel();
    final Timer timer = new Timer(110, event -> nextFrame());
    Clip sound;
    int frame;

    public poop_Starter() throws IOException {
        setLayout(new BorderLayout());
        for (int i = 0; i < poops.length; i++) {
            ImageIcon icon = loadImage("images/" + poops[i] + ".png");
            Image resized = icon.getImage().getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            prizes[i] = new ImageIcon(resized);
        }
        for (int i = 0; i < frames.length; i++) {
            frames[i] = loadImage("animation/" + i + ".png");
        }

        try (AudioInputStream audio = AudioSystem.getAudioInputStream(asset("animation/plop.wav"))) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            sound = clip;
        } catch (Exception error) {
            System.err.println("Sound unavailable: " + error.getMessage());
        }

        imageLabel.setIcon(prizes[0]);
        add(imageLabel, BorderLayout.CENTER);
        JPanel top = new JPanel();
        top.add(input);
        top.add(result);
        add(top, BorderLayout.NORTH);
        add(new JLabel("  Commands: roll, sell, buy, inventory"), BorderLayout.SOUTH);
        input.addActionListener(event -> runCommand());
    }

    void runCommand() {
        if (timer.isRunning()) return;
        String command = input.getText().trim();
        if (command.equalsIgnoreCase("roll")) {
            input.setEditable(false);
            result.setText("rolling");
            frame = 0;
            nextFrame();
            timer.start();
        } else if (command.equalsIgnoreCase("sell")) {
            result.setText("selling");
        } else if (command.equalsIgnoreCase("buy")) {
            result.setText("buying");
        } else if (command.equalsIgnoreCase("inventory")) {
            result.setText("Viewing inventory");
        } else {
            result.setText("Invalid input");
        }
    }

    void nextFrame() {
        // Play the sound on the last running pose, just before the poop rolls.
        if (frame == 7 && sound != null) {
            sound.stop();
            sound.setFramePosition(0);
            sound.start();
        }
        if (frame < frames.length) {
            imageLabel.setIcon(frames[frame]);
            frame++;
        } else {
            timer.stop();
            int random = (int) (Math.random() * poops.length);
            imageLabel.setIcon(prizes[random]);
            result.setText(poops[random].replace('_', ' '));
            input.setEditable(true);
            input.selectAll();
            input.requestFocusInWindow();
        }
    }

    // Look inside the JAR first, then in the project folder when using VS Code.
    URL asset(String path) throws IOException {
        URL resource = getClass().getResource("/" + path);
        if (resource != null) return resource;
        File file = new File(path);
        if (!file.isFile()) throw new IOException("Missing file: " + file.getAbsolutePath());
        return file.toURI().toURL();
    }

    ImageIcon loadImage(String path) throws IOException {
        ImageIcon icon = new ImageIcon(asset(path));
        if (icon.getIconWidth() < 1) throw new IOException("Cannot load " + path);
        return icon;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                JFrame window = new JFrame("Poop Game Starter");
                window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                window.setContentPane(new poop_Starter());
                window.setSize(900, 600);
                window.setVisible(true);
            } catch (IOException error) {
                JOptionPane.showMessageDialog(null, error.getMessage());
            }
        });
    }
}
