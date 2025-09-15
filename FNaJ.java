import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;


public class FNaJ {

    private static final Map<String, Clip> clips = new HashMap<>();

    public static void playSound(String filePath) {
        try {
            File soundFile = new File(filePath);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundFile);

            Clip clip = AudioSystem.getClip();
            clip.open(audioIn);
            clip.start();

            // Save reference so we can stop later
            clips.put(filePath, clip);

        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
        e.printStackTrace();
        }
    }

    public static void stopSound(String filePath) {
    Clip clip = clips.get(filePath);

    if (clip == null) {
        return;
    }

    if (clip.isRunning()) {
        clip.stop();
        clip.flush();
        clip.close();
    }

    clips.remove(filePath); // Clean up the map
}

    public static String getJavaFileDirectory(Class<?> clazz) {
        // Get the absolute path of the class file
        String classFilePath = clazz.getProtectionDomain().getCodeSource().getLocation().getPath();

        // If the class is in a JAR, the path will point to the JAR file.
        // If it's a loose class file, it will point to the class file itself.

        // Create a File object from the path
        File file = new File(classFilePath);

        // If it's a directory (meaning the class is not in a JAR), return its path
        if (file.isDirectory()) {
            return file.getAbsolutePath();
        } else {
            // If it's a file (either a .class file or a JAR), get its parent directory
            return file.getParent();
        }
    }
    
    static volatile String userInput = null;

    private static boolean menu = true;

    private static boolean viewDown = false;
    private static boolean noMap = true;
    private static boolean camera = false;
    private static boolean leftCam = false;
    private static boolean rightCam = false;
    private static boolean bottomCam = false;
    private static boolean rightSide = false;
    private static boolean leftSide = false;
    private static boolean rightDoor = false;
    private static boolean leftDoor = false;
    private static boolean alive = true;
    
    public static void main(String args[]) throws IOException {
        Random random = new Random();
        
        boolean playAgain = true;
        boolean repeat = true;
        byte mH = 0;
        byte t = 0;
        byte j = 0;
        boolean blueBaby = false;
        String[] mHI = new String[6];
        String[] tI = new String[6];
        String[] jI = new String[6];
        int night = 1;
        double hour = 0;
        double minutes = 0;
        double entityMove = 0;
        double power = 100;
        String line = "poop";
        byte jFreeze = 0;
        int rand;
        int lastMHMoveMinute = -1;
        int lastTMoveMinute = -1;
        int lastJMoveMinute = -1;
        int lastBBMoveMinute = -1;
        int currentMinute = 0;
        int displayMinute = 0;
        int displayHour = 0;
        String leftDoorI = " ";
        String rightDoorI = " ";
        String nightS = "1";
        double powerDrain = 0;
        long time;
        double cd = 0;
        String baseDir = getJavaFileDirectory(FNaJ.class);
        double staticTimer = 3.0;
        int lastMH = 0;
        int lastJ = 0;
        int lastT = 0;
        double ambienceTimer = 0;
        double blueBabyCountdown = 9999;
        double AudioLureTimer = 0;
        boolean powerOut = false;
        double textTimer = 0;

        if (night > 6) {
            night = 6;
        }

        File fnajtttSeed = new File("fnajtttSeed.txt");

        if (fnajtttSeed.exists() == false) {
            fnajtttSeed.createNewFile();
            FileWriter writer = new FileWriter(fnajtttSeed);
            writer.write("1");
            writer.close();
            System.out.println("Created file in " + fnajtttSeed.getAbsolutePath());
        }

        BufferedReader br = new BufferedReader(new FileReader("fnajtttSeed.txt"));

        line = br.readLine();
        night = Integer.parseInt(line);
        br.close();

        JFrame frame = new JFrame("Five Nights at Johntontraviontavious");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1920, 1080);

        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setBounds(0, 0, 1920, 1080);
        frame.add(layeredPane);

        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(Color.BLACK);
                g.fillRect(-10, -10, 1930, 1090);
            }
        };
        mainPanel.setLayout(null); // or whatever layout you’re using
        frame.setContentPane(mainPanel);

        JTextArea mapArea = new JTextArea();
        mapArea.setEditable(false);

        mapArea.setOpaque(false);   // <-- key!

        frame.getContentPane().setBackground(Color.BLACK);
        mapArea.setBackground(Color.BLACK);
        mapArea.setForeground(Color.WHITE);
        mapArea.setFont(new Font("Monospaced", Font.BOLD, 16));

        // Put it in a scroll pane (optional)
        JScrollPane scrollPane = new JScrollPane(mapArea);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        layeredPane.setDoubleBuffered(true);
        mapArea.setDoubleBuffered(true);

        // Set bounds for the layeredPane
        scrollPane.setBounds(-5, -5, 1930, 1090);

        // Add to layered pane **on top of images**
        layeredPane.add(scrollPane, Integer.valueOf(2));
        frame.add(layeredPane);
        frame.setUndecorated(true);                     // Remove borders/title bar
        frame.setExtendedState(JFrame.MAXIMIZED_BOTH);  // Maximize
        frame.setVisible(true);
        frame.requestFocus();

        frame.setFocusable(true);
        frame.requestFocusInWindow();

        mapArea.setDoubleBuffered(true);       // the text itself
        scrollPane.setDoubleBuffered(true);    // the scroll container
        layeredPane.setDoubleBuffered(true);   // the overall stacking container


        // Bind keys to actions
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("D"), "toggleRightDoor");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("A"), "toggleLeftDoor");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("S"), "electricalSurge");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("L"), "audiolure");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("V"), "camera");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("N"), "nomap");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("Q"), "viewleftdoor");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("E"), "viewrightdoor");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("W"), "viewdown");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("1"), "newgame");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("8"), "continue");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("R"), "leftcam");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("T"), "rightcam");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("F"), "bottomcam");
        mapArea.getInputMap().put(KeyStroke.getKeyStroke("SPACE"), "spaceAction");

        mapArea.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int x = e.getX();
                int y = e.getY();

                if (menu) {
                    if (x >= 81 && x <= 449 && y >= 515 && y <= 581) {
                        userInput = "1";
                    }

                    if (x >= 80 && x <= 395 && y >= 665 && y <= 729) {
                        userInput = "8";
                    }
                }

                if (viewDown) {
                    if (x >= 1220 && x <= 1358 && y >= 770 && y <= 826) {
                        userInput = "S";
                    }
                    if (x >= 1233 && x <= 1365 && y >= 704 && y <= 769) {
                        userInput = "L";
                    }
                    if (x >= 273 && x <= 1638 && y >= 955 && y <= 1079) {
                        userInput = "SPACE";
                    }
                }

                if (noMap) {
                    if (x >= 837 && x <= 1327 && y >= 324 && y <= 921) {
                        userInput = "W";
                    }
                    if (x >= 0 && x <= 191 && y >= 188 && y <= 972) {
                        userInput = "Q";
                    }
                    if (x >= 1641 && x <= 1919 && y >= 190 && y <= 1079) {
                        userInput = "E";
                    }
                    if (x >= 273 && x <= 1638 && y >= 955 && y <= 1079) {
                        userInput = "SPACE";
                    }
                }

                if (leftSide) {
                    if (x >= 0 && x <= 1145 && y >= 0 && y <= 1079) {
                        userInput = "A";
                    }
                    if (x >= 1161 && x <= 1919 && y >= 0 && y <= 1079) {
                        userInput = "SPACE";
                    }
                }

                if (rightSide) {
                    if (x >= 0 && x <= 644 && y >= 0 && y <= 1079) {
                        userInput = "SPACE";
                    }
                    if (x >= 472 && x <= 1919 && y >= 0 && y <= 1079) {
                        userInput = "D";
                    }
                }

                if (camera) {
                    if (x >= 273 && x <= 1638 && y >= 955 && y <= 1079) {
                        userInput = "SPACE";
                    }
                    if (x >= 1406 && x <= 1483 && y >= 407 && y <= 484) {
                        userInput = "Q";
                    }
                    if (x >= 1528 && x <= 1609 && y >= 350 && y <= 408) {
                        userInput = "W";
                    }
                    if (x >= 1654 && x <= 1731 && y >= 421 && y <= 479) {
                        userInput = "E";
                    }
                }

                if (alive == false) {
                    if (x >= 0 && x <= 1920 && y >= 0 && y <= 1920) {
                        userInput = "W";
                    }
                }
            }
        });


        mapArea.getActionMap().put("spaceAction", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "SPACE";
                // whatever else you want spacebar to do
            }
        });

        mapArea.getActionMap().put("toggleRightDoor", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "D";
            }
        });

        mapArea.getActionMap().put("toggleLeftDoor", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "A";
            }
        });

        mapArea.getActionMap().put("electricalSurge", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "S";
            }
        });

        mapArea.getActionMap().put("audiolure", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "L";
            }
        });

        mapArea.getActionMap().put("camera", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "V";
            }
        });
        mapArea.getActionMap().put("nomap", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "N";
            }
        });
        mapArea.getActionMap().put("viewleftdoor", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "Q";
            }
        });
        mapArea.getActionMap().put("viewrightdoor", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "E";
            }
        });
        mapArea.getActionMap().put("newgame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "1";
            }
        });
        mapArea.getActionMap().put("continue", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "8";
            }
        });
        mapArea.getActionMap().put("viewdown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "W";
            }
        });
        mapArea.getActionMap().put("leftcam", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "R";
            }
        });
        mapArea.getActionMap().put("rightcam", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "T";
            }
        });
        mapArea.getActionMap().put("bottomcam", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                userInput = "F";
            }
        });

        int width = frame.getContentPane().getWidth();
        int height = frame.getContentPane().getHeight();

        // Load image (check if it exists first)
        File bedroomFile = new File(baseDir, "bedroom.png");
        if (!bedroomFile.exists()) {
            System.out.println("Image not found: " + bedroomFile.getAbsolutePath());
        }
        File leftDoorFile = new File(baseDir, "leftdoor.png");
        File rightDoorFile = new File(baseDir, "rightdoor.png");
        File leftDoorClosedFile = new File(baseDir, "leftdoorclosed.png");
        File rightDoorClosedFile = new File(baseDir, "rightdoorclosed.png");
        File leftDoorEnemyFile = new File(baseDir, "leftdoorenemy.png");
        File rightDoorEnemyFile = new File(baseDir, "rightdoorenemy.png");
        File menuFile = new File(baseDir, "black.png");
        File rightCam0File = new File(baseDir, "rightcam0.png");
        File rightCam1File = new File(baseDir, "rightcam1.png");
        File rightCam2File = new File(baseDir, "rightcam2.png");
        File rightCam3File = new File(baseDir, "rightcam3.png");
        File staticFile = new File(baseDir, "static.gif");
        File bottomCam0File = new File(baseDir, "bottomcam0.png");
        File bottomCam1File = new File(baseDir, "bottomcam1.png");
        File bottomCam2File = new File(baseDir, "bottomcam2.png");
        File bottomCam3File = new File(baseDir, "bottomcam3.png");
        File bottomCam4File = new File(baseDir, "bottomcam4.png");
        File leftCam0File = new File(baseDir, "leftcam0.png");
        File leftCam1File = new File(baseDir, "leftcam1.png");
        File leftCam2File = new File(baseDir, "leftcam2.png");
        File leftCam3File = new File(baseDir, "leftcam3.png");
        File wegaJumpscareFile = new File(baseDir, "wegajumpscare.png");
        File nightmareJumpscareFile = new File(baseDir, "nightmarejumpscare.png");
        File jonJumpscareFile = new File(baseDir, "jonjumpscare.png");
        File frontViewFile = new File(baseDir, "FrontView.png");
        File bedroom1File = new File(baseDir, "bedroom1.png");
        File bbJumpscareFile = new File(baseDir, "bbjumpscare.png");
        File newspaperFile = new File(baseDir, "newspaper.png");
        File night1EndFile = new File(baseDir, "night1end.png");
        File night2EndFile = new File(baseDir, "night2end.png");
        File cameraMapFile = new File(baseDir, "cameramap.png");
        File cameraButtonFile = new File(baseDir, "camerabutton.png");

        ImageIcon leftDoorImage = new ImageIcon(leftDoorFile.getAbsolutePath());
        ImageIcon rightDoorImage = new ImageIcon(rightDoorFile.getAbsolutePath());
        ImageIcon leftDoorClosedImage = new ImageIcon(leftDoorClosedFile.getAbsolutePath());
        ImageIcon rightDoorClosedImage = new ImageIcon(rightDoorClosedFile.getAbsolutePath());
        ImageIcon leftDoorEnemyImage = new ImageIcon(leftDoorEnemyFile.getAbsolutePath());
        ImageIcon rightDoorEnemyImage = new ImageIcon(rightDoorEnemyFile.getAbsolutePath());
        ImageIcon bedroomImage = new ImageIcon(bedroomFile.getAbsolutePath());
        ImageIcon menuImage = new ImageIcon(menuFile.getAbsolutePath());
        ImageIcon rightCam0Image = new ImageIcon(rightCam0File.getAbsolutePath());
        ImageIcon rightCam1Image = new ImageIcon(rightCam1File.getAbsolutePath());
        ImageIcon rightCam2Image = new ImageIcon(rightCam2File.getAbsolutePath());
        ImageIcon rightCam3Image = new ImageIcon(rightCam3File.getAbsolutePath());
        ImageIcon staticImage = new ImageIcon(staticFile.getAbsolutePath());
        ImageIcon bottomCam0Image = new ImageIcon(bottomCam0File.getAbsolutePath());
        ImageIcon bottomCam1Image = new ImageIcon(bottomCam1File.getAbsolutePath());
        ImageIcon bottomCam2Image = new ImageIcon(bottomCam2File.getAbsolutePath());
        ImageIcon bottomCam3Image = new ImageIcon(bottomCam3File.getAbsolutePath());
        ImageIcon bottomCam4Image = new ImageIcon(bottomCam4File.getAbsolutePath());
        ImageIcon leftCam0Image = new ImageIcon(leftCam0File.getAbsolutePath());
        ImageIcon leftCam1Image = new ImageIcon(leftCam1File.getAbsolutePath());
        ImageIcon leftCam2Image = new ImageIcon(leftCam2File.getAbsolutePath());
        ImageIcon leftCam3Image = new ImageIcon(leftCam3File.getAbsolutePath());
        ImageIcon wegaJumpscareImage = new ImageIcon(wegaJumpscareFile.getAbsolutePath());
        ImageIcon nightmareJumpscareImage = new ImageIcon(nightmareJumpscareFile.getAbsolutePath());
        ImageIcon jonJumpscareImage = new ImageIcon(jonJumpscareFile.getAbsolutePath());
        ImageIcon frontViewImage = new ImageIcon(frontViewFile.getAbsolutePath());
        ImageIcon bedroom1Image = new ImageIcon(bedroom1File.getAbsolutePath());
        ImageIcon bbJumpscareImage = new ImageIcon(bbJumpscareFile.getAbsolutePath());
        ImageIcon newspaperImage = new ImageIcon(newspaperFile.getAbsolutePath());
        ImageIcon night1EndImage = new ImageIcon(night1EndFile.getAbsolutePath());
        ImageIcon night2EndImage = new ImageIcon(night2EndFile.getAbsolutePath());
        ImageIcon cameraButtonImage = new ImageIcon(cameraButtonFile.getAbsolutePath());
        ImageIcon cameraMapImage = new ImageIcon(cameraMapFile.getAbsolutePath());

        // Custom JLabel that scales the image
        JLabel bedroomLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bedroomImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel menuLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                menuImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftDoorLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftDoorImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightDoorLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightDoorImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightDoorClosedLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightDoorClosedImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftDoorClosedLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftDoorClosedImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftDoorEnemyLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftDoorEnemyImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightDoorEnemyLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightDoorEnemyImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightCam0Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightCam0Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightCam1Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightCam1Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightCam2Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightCam2Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel rightCam3Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                rightCam3Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel staticLabel = new JLabel(staticImage);
        staticLabel.setBounds(0, 0, frame.getWidth(), frame.getHeight());


        JLabel bottomCam0Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bottomCam0Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bottomCam1Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bottomCam1Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bottomCam2Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bottomCam2Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bottomCam3Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bottomCam3Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bottomCam4Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bottomCam4Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftCam0Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftCam0Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftCam1Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftCam1Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftCam2Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftCam2Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel leftCam3Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                leftCam3Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel wegaJumpscareLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                wegaJumpscareImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel nightmareJumpscareLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                nightmareJumpscareImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel jonJumpscareLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                jonJumpscareImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel frontViewLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                frontViewImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bedroom1Label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bedroom1Image.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel bbJumpscareLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                bbJumpscareImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel newspaperLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                newspaperImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel night1EndLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                night1EndImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel night2EndLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                night2EndImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel cameraButtonLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                cameraButtonImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        JLabel cameraMapLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(
                cameraMapImage.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
                );
            }
        };

        // Assuming you already have 'layeredPane' created
        layeredPane.add(bedroomLabel, Integer.valueOf(1));
        layeredPane.add(menuLabel, Integer.valueOf(0));
        layeredPane.add(leftDoorLabel, Integer.valueOf(1));
        layeredPane.add(rightDoorLabel, Integer.valueOf(1));
        layeredPane.add(leftDoorClosedLabel, Integer.valueOf(1));
        layeredPane.add(rightDoorClosedLabel, Integer.valueOf(1));
        layeredPane.add(leftDoorEnemyLabel, Integer.valueOf(1));
        layeredPane.add(rightDoorEnemyLabel, Integer.valueOf(1));
        layeredPane.add(rightCam0Label, Integer.valueOf(1));
        layeredPane.add(rightCam1Label, Integer.valueOf(1));
        layeredPane.add(rightCam2Label, Integer.valueOf(1));
        layeredPane.add(rightCam3Label, Integer.valueOf(1));
        layeredPane.add(staticLabel, Integer.valueOf(1));
        layeredPane.add(bottomCam0Label, Integer.valueOf(1));
        layeredPane.add(bottomCam1Label, Integer.valueOf(1));
        layeredPane.add(bottomCam2Label, Integer.valueOf(1));
        layeredPane.add(bottomCam3Label, Integer.valueOf(1));
        layeredPane.add(bottomCam4Label, Integer.valueOf(1));
        layeredPane.add(leftCam0Label, Integer.valueOf(1));
        layeredPane.add(leftCam1Label, Integer.valueOf(1));
        layeredPane.add(leftCam2Label, Integer.valueOf(1));
        layeredPane.add(leftCam3Label, Integer.valueOf(1));
        layeredPane.add(wegaJumpscareLabel, Integer.valueOf(1));
        layeredPane.add(nightmareJumpscareLabel, Integer.valueOf(1));
        layeredPane.add(jonJumpscareLabel, Integer.valueOf(1));
        layeredPane.add(frontViewLabel, Integer.valueOf(1));
        layeredPane.add(bedroom1Label, Integer.valueOf(1));
        layeredPane.add(bbJumpscareLabel, Integer.valueOf(1));
        layeredPane.add(newspaperLabel, Integer.valueOf(1));
        layeredPane.add(night1EndLabel, Integer.valueOf(1));
        layeredPane.add(night2EndLabel, Integer.valueOf(1));
        layeredPane.add(cameraMapLabel, Integer.valueOf(2));
        layeredPane.add(cameraButtonLabel, Integer.valueOf(2));

        bedroomLabel.setOpaque(true);
        bedroomLabel.setBackground(Color.BLACK); // same as frame background

        leftDoorLabel.setVisible(false);
        rightDoorLabel.setVisible(false);
        leftDoorClosedLabel.setVisible(false);
        rightDoorClosedLabel.setVisible(false);
        leftDoorEnemyLabel.setVisible(false);
        rightDoorEnemyLabel.setVisible(false);
        bedroomLabel.setVisible(false);
        menuLabel.setVisible(true);
        rightCam0Label.setVisible(false);
        rightCam1Label.setVisible(false);
        rightCam2Label.setVisible(false);
        rightCam3Label.setVisible(false);
        staticLabel.setVisible(false);
        bottomCam0Label.setVisible(false);
        bottomCam1Label.setVisible(false);
        bottomCam2Label.setVisible(false);
        bottomCam3Label.setVisible(false);
        bottomCam4Label.setVisible(false);
        leftCam0Label.setVisible(false);
        leftCam1Label.setVisible(false);
        leftCam2Label.setVisible(false);
        leftCam3Label.setVisible(false);
        wegaJumpscareLabel.setVisible(false);
        nightmareJumpscareLabel.setVisible(false);
        jonJumpscareLabel.setVisible(false);
        frontViewLabel.setVisible(false);
        bedroom1Label.setVisible(false);
        bbJumpscareLabel.setVisible(false);
        newspaperLabel.setVisible(false);
        night1EndLabel.setVisible(false);
        night2EndLabel.setVisible(false);
        cameraButtonLabel.setVisible(false);
        cameraMapLabel.setVisible(false);


        // Force label to fill the frame
        bedroomLabel.setSize(frame.getWidth(), frame.getHeight());
        leftDoorLabel.setSize(frame.getWidth(), frame.getHeight());
        rightDoorLabel.setSize(frame.getWidth(), frame.getHeight());
        leftDoorClosedLabel.setSize(frame.getWidth(), frame.getHeight());
        rightDoorClosedLabel.setSize(frame.getWidth(), frame.getHeight());
        leftDoorEnemyLabel.setSize(frame.getWidth(), frame.getHeight());
        rightDoorEnemyLabel.setSize(frame.getWidth(), frame.getHeight());
        menuLabel.setSize(frame.getWidth(), frame.getHeight());
        rightCam0Label.setSize(frame.getWidth(), frame.getHeight());
        rightCam1Label.setSize(frame.getWidth(), frame.getHeight());
        rightCam2Label.setSize(frame.getWidth(), frame.getHeight());
        rightCam3Label.setSize(frame.getWidth(), frame.getHeight());
        staticLabel.setSize(frame.getWidth(), frame.getHeight());
        bottomCam0Label.setSize(frame.getWidth(), frame.getHeight());
        bottomCam1Label.setSize(frame.getWidth(), frame.getHeight());
        bottomCam2Label.setSize(frame.getWidth(), frame.getHeight());
        bottomCam3Label.setSize(frame.getWidth(), frame.getHeight());
        bottomCam4Label.setSize(frame.getWidth(), frame.getHeight());
        leftCam0Label.setSize(frame.getWidth(), frame.getHeight());
        leftCam1Label.setSize(frame.getWidth(), frame.getHeight());
        leftCam2Label.setSize(frame.getWidth(), frame.getHeight());
        leftCam3Label.setSize(frame.getWidth(), frame.getHeight());
        wegaJumpscareLabel.setSize(frame.getWidth(), frame.getHeight());
        nightmareJumpscareLabel.setSize(frame.getWidth(), frame.getHeight());
        jonJumpscareLabel.setSize(frame.getWidth(), frame.getHeight());
        frontViewLabel.setSize(frame.getWidth(), frame.getHeight());
        bedroom1Label.setSize(frame.getWidth(), frame.getHeight());
        bbJumpscareLabel.setSize(frame.getWidth(), frame.getHeight());
        newspaperLabel.setSize(frame.getWidth(), frame.getHeight());
        night1EndLabel.setSize(frame.getWidth(), frame.getHeight());
        night2EndLabel.setSize(frame.getWidth(), frame.getHeight());

        cameraMapLabel.setBounds(frame.getWidth() - 650, 225, 600, 600);
        cameraButtonLabel.setBounds(frame.getWidth()/3, frame.getHeight() - 100, frame.getWidth()/3, 80); 
        mapArea.setFocusable(false);

        long startTime = System.currentTimeMillis();
        while (playAgain) {
            menu = true;
            night1EndLabel.setVisible(false);
            night2EndLabel.setVisible(false);
            menuLabel.setVisible(true);

            playSound(baseDir + "\\MenuMusic.wav");
            mapArea.setText("");
            try {
                Thread.sleep(60);
            }
            catch (InterruptedException e) {
                mapArea.append("Error\n");
            }

            do {
                try {
                    Thread.sleep(50);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } while (userInput == null || !userInput.equals("1") && !userInput.equals("8"));
            
            if (userInput != null && userInput.equals("1")) {
                night = 1;
                newspaperLabel.setVisible(true);
                menuLabel.setVisible(false);
                try {
                    Thread.sleep(5000);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
                newspaperLabel.setVisible(false);
            }

            stopSound(baseDir + "\\MenuMusic.wav");
            mapArea.setText("");
            playSound(baseDir + "\\NightStart.wav");
            menuLabel.setVisible(false);
            for (int i = 0; i < 24; i++) {
                mapArea.append(" \n");
            }
            mapArea.append("                                                                                                 NIGHT " + night) ;
            try {
                    Thread.sleep(4000);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }

            userInput = null;
            mH = 0;
            j = 0;
            t = 0;

            bedroomLabel.setVisible(true);

            startTime = System.currentTimeMillis();
            for (int i = 0; i <= 5; i++) {
                mHI[i] = "  ";
                tI[i] = "  ";
                jI[i] = "  ";
            }
            mHI[0] = ":)";
            power = 100;
            alive = true;
            blueBabyCountdown = 99999;
            menu = false;
            
            while (hour <= 4.5 && alive) {
                lastMH = mH;
                lastJ = j;
                lastT = t;
                if (power <=0) {
                    rightDoor = false;
                    leftDoor = false;
                }

                //

                width = frame.getContentPane().getWidth();
                height = frame.getContentPane().getHeight();
                
                if (textTimer <= 0) {
                mapArea.setText("");
                mapArea.append(" \n");
                mapArea.append("                                                                                            TIME: " + displayHour + ":" + displayMinute + "\n");
                mapArea.append("                                                                                            POWER: " + String.format("%.0f", power) + "\n");
                mapArea.append("                                                                                            NIGHT: " + night + "\n");
                }
                if (camera) {
                    
                    if (staticTimer <= 0) {
                        cameraMapLabel.setVisible(true);
                        cameraButtonLabel.setVisible(true);
                    } else {
                        cameraMapLabel.setVisible(false);
                        cameraButtonLabel.setVisible(false);
                    }
                    bedroomLabel.setVisible(false);
                }
                if (noMap) {
                    cameraButtonLabel.setVisible(true);
                    cameraMapLabel.setVisible(false);
                }
                if(leftSide && leftDoor) {
                    rightDoorLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(true);
                    leftDoorLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                }
                else if (leftSide) {
                    rightDoorLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    leftDoorLabel.setVisible(true);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                }
                else if (noMap && blueBaby == false) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(true);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                }
                else if (noMap && blueBaby == true) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(true);
                }
                else if (rightSide && rightDoor) {
                    rightDoorLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(true);
                    leftDoorClosedLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                }
                else if(rightSide && mH == 4) {
                    rightDoorLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(true);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                }
                else if (rightSide) {
                    rightDoorLabel.setVisible(true);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                }
                else if (camera && staticTimer > 0) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(true);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                }
                else if (camera && rightCam && mH == 1) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(true);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && rightCam && mH == 2) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(true);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && rightCam && mH == 3) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(true);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && rightCam) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(true);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && bottomCam && j == 0) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(true);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && bottomCam && j == 1) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(true);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && bottomCam && j == 2) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(true);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && bottomCam && j == 3) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(true);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && bottomCam && j == 4) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(true);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                    bedroom1Label.setVisible(false);
                }
                else if (camera && leftCam && t == 1) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(true);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && leftCam && t == 2) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(true);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && leftCam && t == 3) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(true);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && leftCam && t == 4) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(true);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera && leftCam) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(true);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    bedroom1Label.setVisible(false);
                    stopSound(baseDir + "\\CamStatic.wav");
                }
                else if (camera) {
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    staticLabel.setVisible(true);
                    bedroom1Label.setVisible(false);
                    if (staticTimer < 0) {
                        playSound(baseDir + "\\CamStatic.wav");
                        staticTimer = 1.5;
                    }
                }
                else if (viewDown) {
                    rightDoorLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    staticLabel.setVisible(false);
                    frontViewLabel.setVisible(true);
                    bedroom1Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                    cameraMapLabel.setVisible(false);
                }
                if (noMap && blueBaby) {
                    blueBabyCountdown = 5.0;
                }
                if (camera == false) {
                    stopSound(baseDir + "\\CamStatic.wav");
                    mapArea.append("\n");
                }
                
                if (power < 0 && textTimer <=0) {
                    mapArea.append("                                                                       YOUR POWER HAS RAN OUT. YOU CANNOT DO ANYTHING\n");
                    mapArea.append("\n");
                    if (powerOut == false) {
                        stopSound(baseDir + "\\OfficeAmbience.wav");
                        playSound(baseDir + "\\PowerOut.wav");
                        powerOut = true;
                    }
                }
                    
                    if (userInput != null && userInput.equals("D") && rightDoor && cd <= 0 && power > 0 && rightSide) {
                        rightDoor = false;
                        playSound(baseDir + "\\OpenDoor.wav");
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("D") && cd <= 0 && power > 0 && rightSide) {
                        rightDoor = true;
                        playSound(baseDir + "\\CloseDoor.wav");
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("A") && leftDoor && cd <= 0 && power > 0 && leftSide) {
                        leftDoor = false;
                        playSound(baseDir + "\\OpenDoor.wav");
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("A") && cd <= 0 && power > 0 && leftSide) {
                        leftDoor = true;
                        playSound(baseDir + "\\CloseDoor.wav");
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("S") && cd <= 0 && power > 0 && viewDown) {
                        j -= random.nextInt(3) + 1;
                        if (j < 0) {
                            j = 0;
                        }
                        jFreeze = 3;
                        power -= 5;
                        playSound(baseDir + "\\PowerSurge.wav");
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("SPACE") && cd <= 0 && power > 0 && noMap) {
                        noMap = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = false;
                        camera = true;
                        rightCam = false;
                        leftCam = true;
                        playSound(baseDir + "\\CamChange.wav");
                    }
                    else if (userInput != null && userInput.equals("SPACE") && cd <= 0 && rightDoor == false && leftDoor == false && noMap == false) {
                        if (camera) {
                            playSound(baseDir + "\\CamChange.wav");
                        }
                        camera = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = false;
                        noMap = true;
                        leftCam = false;
                        rightCam = false;
                        bottomCam = false;
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("Q") && cd <= 0 && noMap) {
                        leftSide = true;
                        camera = false;
                        noMap = false;
                        rightSide = false;
                        viewDown = false;
                        leftCam = false;
                        rightCam = false;
                        bottomCam = false;
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("E") && cd <= 0 && noMap) {
                        camera = false;
                        noMap = false;
                        leftSide = false;
                        viewDown = false;
                        rightSide = true;
                        leftCam = false;
                        rightCam = false;
                        bottomCam = false;
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("W") && cd <= 0 && noMap) {
                        camera = false;
                        noMap = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = true;
                        leftCam = false;
                        rightCam = false;
                        bottomCam = false;
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("Q") && cd <= 0 && camera) {
                        noMap = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = false;
                        leftCam = true;
                        rightCam = false;
                        bottomCam = false;
                        playSound(baseDir + "\\CamChange.wav");
                        staticTimer = 0.30;
                        cd = 0.10;
                    }
                    else if (userInput != null && userInput.equals("E") && cd <= 0 && camera) {
                        noMap = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = false;
                        leftCam = false;
                        rightCam = true;
                        bottomCam = false;
                        staticTimer = 0.30;
                        cd = 0.10;
                        playSound(baseDir + "\\CamChange.wav");
                    }
                    else if (userInput != null && userInput.equals("W") && cd <= 0 && camera) {
                        noMap = false;
                        leftSide = false;
                        rightSide = false;
                        viewDown = false;
                        leftCam = false;
                        rightCam = false;
                        bottomCam = true;
                        staticTimer = 0.30;
                        cd = 0.10;
                        playSound(baseDir + "\\CamChange.wav");
                    }
                    else if (userInput != null && userInput.equals("L") && cd <= 0 && AudioLureTimer <= 0 && viewDown) {
                        playSound(baseDir + "\\AudioLure.wav");
                        if (mH < 4) {
                            mH -= random.nextInt(3);
                        }
                        if (t < 4) {
                            t -= random.nextInt(2);
                        }
                        AudioLureTimer = 30;
                        cd = 0.10;
                    }

                if (night == 1) {
                    if (currentMinute % 15 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(2);
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(35) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 20 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(20) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                }
                if (night == 2) {
                    if (currentMinute % 13 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(2);
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(35) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 15 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(5) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                    if (currentMinute % 60 == 0 && currentMinute != lastJMoveMinute) {
                        j += 1;
                        lastJMoveMinute = currentMinute;
                    }
                }
                if (night == 3) {
                    if (currentMinute % 10 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(2);
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(35) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 13 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(20) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                    if (currentMinute % 55 == 0 && currentMinute != lastJMoveMinute) {
                        j += 1;
                        lastJMoveMinute = currentMinute;
                    }
                }
                if (night == 4) {
                    if (currentMinute % 7 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(2);
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(35) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 10 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(20) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                    if (currentMinute % 43 == 0 && currentMinute != lastJMoveMinute) {
                        j += 1;
                        lastJMoveMinute = currentMinute;
                    }
                    if (currentMinute % 60 == 0 && currentMinute != lastBBMoveMinute) {
                        if (random.nextInt(20) == 1 && noMap == false) {
                            blueBaby = true;
                        }
                        lastBBMoveMinute = currentMinute;
                    }
                }
                if (night == 5) {
                    if (currentMinute % 5 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(1) + 1;
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(35) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 7 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(20) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                    if (currentMinute % 31 == 0 && currentMinute != lastJMoveMinute) {
                        j += 1;
                        lastJMoveMinute = currentMinute;
                    }
                    if (currentMinute % 26 == 0 && currentMinute != lastBBMoveMinute) {
                        if (random.nextInt(15) == 1 && noMap == false) {
                            blueBaby = true;
                        }
                        lastBBMoveMinute = currentMinute;
                    }
                }
                if (night == 6) {
                    if (currentMinute % 4 == 0 && currentMinute != lastMHMoveMinute) {
                        mH += random.nextInt(1) + 1;
                        lastMHMoveMinute = currentMinute;
                        if (random.nextInt(30) == 1) {
                            playSound(baseDir + "\\LuigiScream.wav");
                        }
                    }
                    if (currentMinute % 5 == 0 && currentMinute != lastTMoveMinute) {
                        t += random.nextInt(2);
                        lastTMoveMinute = currentMinute;
                        if (random.nextInt(20) == 1) {
                            playSound(baseDir + "\\NightmareLaugh.wav");
                        }
                    }
                    if (currentMinute % 27 == 0 && currentMinute != lastJMoveMinute) {
                        j += 1;
                        lastJMoveMinute = currentMinute;
                    }
                    if (currentMinute % 19 == 0 && currentMinute != lastBBMoveMinute) {
                        if (random.nextInt(10) == 1 && noMap == false) {
                            blueBaby = true;
                        }
                        lastBBMoveMinute = currentMinute;
                    }
                }


                if (mH == 4 && rightDoor && random.nextInt(30) == 1) {
                    mH = 0;
                    playSound(baseDir + "\\DoorKnock.wav");
                }
                if (mH == 5 && rightDoor == false) {
                    alive = false;
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    stopSound(baseDir + "\\PowerOut.wav");
                    cameraButtonLabel.setVisible(false);
                    cameraMapLabel.setVisible(false);
                    layeredPane.repaint();
                    frame.repaint();
                    mapArea.setText("");
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    wegaJumpscareLabel.setVisible(true);
                    playSound(baseDir + "\\wegajump.wav");
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    try { Thread.sleep(2500); } catch(Exception e) {}
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    mapArea.setText("");
                    for (int i = 0; i < 20; i++) {
                        mapArea.append("\n");
                    }
                    wegaJumpscareLabel.setVisible(false);
                    mapArea.append("                                                                                        You were killed by Wega!\n");
                    mapArea.append("                                                                                    He comes from the right doorway\n");
                    mapArea.append("                                                               Before he attacks you, he will stand in the doorway, peeking through the darkness\n");
                    mapArea.append("                                                                 Close the door on him until you hear a banging sound, by then he will be gone\n");
                    mapArea.append("                                                                            Use the audio lure to lead him away from your room\n");
                    mapArea.append("                                                                                                 \n");
                    mapArea.append("                                                                                          Click to continue\n");
                    do {
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
                } while (userInput == null || !userInput.equals("W"));
                    alive = false;
                    break;
                }

                if (t == 4 && leftDoor && random.nextInt(30) == 1) {
                    t = 0;
                    playSound(baseDir + "\\DoorKnock.wav");
                }
                if (t == 5 && leftDoor == false) {
                    alive = false;
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    stopSound(baseDir + "\\PowerOut.wav");
                    layeredPane.repaint();
                    frame.repaint();
                    mapArea.setText("");
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                    cameraMapLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    nightmareJumpscareLabel.setVisible(true);
                    playSound(baseDir + "\\nightmarejump.wav");
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    try { Thread.sleep(4000); } catch(Exception e) {}
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    nightmareJumpscareLabel.setVisible(false);
                    mapArea.setText("");
                    for (int i = 0; i < 20; i++) {
                        mapArea.append("\n");
                    }
                    mapArea.append("                                                                                    You were killed by Nightmare!\n");
                    mapArea.append("                                                                                    He comes from the left doorway\n");
                    mapArea.append("                                                                   You cannot see him in the doorway, you must look at him on the cameras\n");
                    mapArea.append("                                                               Close the door on him until you hear a banging sound, by then he will be gone\n");
                    mapArea.append("                                                                  He is often not tricked by the audio lure, but he still occaisionally is\n");
                    mapArea.append("                                                                                                 \n");
                    mapArea.append("                                                                                         Click to continue\n");
                    do {
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
                } while (userInput == null || !userInput.equals("W"));
                    alive = false;
                    break;
                }
                if (j == 5) {
                    alive = false;
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    stopSound(baseDir + "\\PowerOut.wav");
                    layeredPane.repaint();
                    frame.repaint();
                    mapArea.setText("");
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                    cameraMapLabel.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    jonJumpscareLabel.setVisible(true);
                    playSound(baseDir + "\\JonJump.wav");
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    try { Thread.sleep(2000); } catch(Exception e) {}
                    jonJumpscareLabel.setVisible(false);
                    mapArea.setText("");
                    for (int i = 0; i < 20; i++) {
                        mapArea.append("\n");
                    }
                    mapArea.append("                                                                                 You were killed by Jontontraviontavis!\n");
                    mapArea.append("                                                                                    He comes from the front hallway\n");
                    mapArea.append("                                                                   He is not visible in the closet, he can only be seen on the cameras\n");
                    mapArea.append("                                                                        Use the electrical surge to drive him back when necessary\n");
                    mapArea.append("                                                                                                 \n");
                    mapArea.append("                                                                                         Click to continue\n");
                    do {
                try {
                    Thread.sleep(100);
                }
                catch (InterruptedException e) {
                    e.printStackTrace();
                }
                } while (userInput == null || !userInput.equals("W"));
                    alive = false;
                    break;
                }

                if (blueBabyCountdown > 0 && camera) {
                    blueBabyCountdown = 9999;
                    blueBaby = false;
                }
                if (blueBabyCountdown < 0) {
                    alive = false;
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    stopSound(baseDir + "\\PowerOut.wav");
                    layeredPane.repaint();
                    frame.repaint();
                    mapArea.setText("");
                    rightDoorLabel.setVisible(false);
                    leftDoorLabel.setVisible(false);
                    rightDoorClosedLabel.setVisible(false);
                    leftDoorClosedLabel.setVisible(false);
                    bedroomLabel.setVisible(false);
                    rightDoorEnemyLabel.setVisible(false);
                    leftDoorEnemyLabel.setVisible(false);
                    rightCam0Label.setVisible(false);
                    rightCam1Label.setVisible(false);
                    rightCam2Label.setVisible(false);
                    rightCam3Label.setVisible(false);
                    staticLabel.setVisible(false);
                    cameraButtonLabel.setVisible(false);
                    cameraMapLabel.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bottomCam0Label.setVisible(false);
                    bottomCam1Label.setVisible(false);
                    bottomCam2Label.setVisible(false);
                    bottomCam3Label.setVisible(false);
                    bottomCam4Label.setVisible(false);
                    leftCam0Label.setVisible(false);
                    leftCam1Label.setVisible(false);
                    leftCam2Label.setVisible(false);
                    leftCam3Label.setVisible(false);
                    frontViewLabel.setVisible(false);
                    bbJumpscareLabel.setVisible(true);
                    playSound(baseDir + "\\BlueBabyJump.wav");
                    stopSound(baseDir + "\\OfficeAmbience.wav");
                    try { Thread.sleep(15000); } catch(Exception e) {}
                    jonJumpscareLabel.setVisible(false);
                    mapArea.setText("");
                    System.exit(0);
                    for (int i = 0; i < 30; i++) {
                        mapArea.append("\n");
                    }
                    mapArea.append("                                                                                                    You were killed by Blue Baby!\n");
                    try { Thread.sleep(3000); } catch(Exception e) {}
                    alive = false;
                    break;
                }
                
                for (int i = 0; i <= 5; i++) {
                    mHI[i] = "  ";
                    tI[i] = "  ";
                    jI[i] = "  ";
                }

                if (mH > 5) {
                    mH = 0;
                }
                if (t > 5) {
                    t = 0;
                }
                if (j > 5) {
                    j = 0;
                }
                
                switch (j) {
                    case 0:
                        jI[0] = ":O";
                        break;
                    case 1:
                        jI[1] = ":O";
                        break;
                    case 2:
                        jI[2] = ":O";
                        break;
                    case 3:
                        jI[3] = ":O";
                        break;
                    case 4:
                        jI[4] = ":O";
                        break;
                }
                switch (mH) {
                    case 0:
                        mHI[0] = ":)";
                        break;
                    case 1:
                        mHI[1] = ":)";
                        break;
                    case 2:
                        mHI[2] = ":)";
                        break;
                    case 3:
                        mHI[3] = ":)";
                        break;
                    case 4:
                        mHI[4] = ":)";
                        break;
                }
                switch (t) {
                    case 0:
                        tI[0] = ":(";
                        break;
                    case 1:
                        tI[1] = ":(";
                        break;
                    case 2:
                        tI[2] = ":(";
                        break;
                    case 3:
                        tI[3] = ":(";
                        break;
                    case 4:
                        tI[4] = ":(";
                        break;
                }

                if (leftDoor) {
                    leftDoorI = "|";
                }
                else {
                    leftDoorI = " ";
                }

                if (rightDoor) {
                    rightDoorI = "|";
                }
                else {
                    rightDoorI = " ";
                }

                if (userInput != null) {
                    userInput = null;
                }
                
                jFreeze -= 1;
                if (jFreeze < 0) {
                    jFreeze = 0;
                }

                powerDrain = 0.5/60.0;

                if (rightDoor) {
                    powerDrain += 1.0/40.0;
                } if (leftDoor) {
                    powerDrain += 1.0/40.0;
                } if (camera) {
                    powerDrain += 1.0/60.0;
                }

                if (ambienceTimer < 0 && alive && power > 0) {
                    playSound(baseDir + "\\OfficeAmbience.wav");
                    ambienceTimer = 9.703;
                }

                if (mH > lastMH || t > lastT || j > lastJ) {
                    staticTimer = 1.5;
                    if (camera) {
                        playSound(baseDir + "\\CamStatic.wav");
                    }
                }

                if (textTimer <= 0) {
                    textTimer = 0.1;
                }

                power -= powerDrain;
                cd -= 1.0/10.0;
                staticTimer -= 1.0/10.0;
                ambienceTimer -= 1.0/10.0;
                blueBabyCountdown -= 1.0/10.0;
                AudioLureTimer -= 1.0/10.0;
                textTimer -= 1.0/10.0;

                try {
                    Thread.sleep(60);
                }
                catch (InterruptedException e) {
                    mapArea.append("Error waiting a frame to load new map!\n");
                }

                if (random.nextInt(50000) == 1) {
                    playSound(baseDir + "\\Daisy.wav");
                }

                time = System.currentTimeMillis() - startTime;
                minutes = time/1000.0;
                hour = minutes/60.0;
                if (minutes < 60) {
                    displayMinute = (int)Math.round(minutes);
                }
                else if (minutes > 60 && minutes < 120) {
                    displayMinute = (int)Math.round(minutes) - 60;
                }
                else if (minutes > 120 && minutes < 180) {
                    displayMinute = (int)Math.round(minutes) - 120;
                }
                else if (minutes > 180 && minutes < 240) {
                    displayMinute = (int)Math.round(minutes) - 180;
                }
                else if (minutes > 240 && minutes < 300) {
                    displayMinute = (int)Math.round(minutes) - 240;
                }
                else if (minutes > 300 && minutes < 360) {
                    displayMinute = (int)Math.round(minutes) - 300;
                }

                displayHour = (int)Math.floor(hour);

                entityMove = hour*2.67;
                currentMinute = (int)Math.round(minutes);
            }

            if (alive) {
                layeredPane.repaint();
                frame.repaint();
                mapArea.setText("");
                stopSound(baseDir + "\\OfficeAmbience.wav");
                playSound(baseDir + "\\6amSound.wav");
                stopSound(baseDir + "\\PowerOut.wav");
                rightDoorLabel.setVisible(false);
                leftDoorLabel.setVisible(false);
                rightDoorClosedLabel.setVisible(false);
                leftDoorClosedLabel.setVisible(false);
                bedroomLabel.setVisible(false);
                rightDoorEnemyLabel.setVisible(false);
                leftDoorEnemyLabel.setVisible(false);
                rightCam0Label.setVisible(false);
                rightCam1Label.setVisible(false);
                rightCam2Label.setVisible(false);
                rightCam3Label.setVisible(false);
                staticLabel.setVisible(false);
                bottomCam0Label.setVisible(false);
                bottomCam1Label.setVisible(false);
                bottomCam2Label.setVisible(false);
                bottomCam3Label.setVisible(false);
                bottomCam4Label.setVisible(false);
                leftCam0Label.setVisible(false);
                leftCam1Label.setVisible(false);
                leftCam2Label.setVisible(false);
                leftCam3Label.setVisible(false);
                jonJumpscareLabel.setVisible(false);
                bbJumpscareLabel.setVisible(false);
                nightmareJumpscareLabel.setVisible(false);
                wegaJumpscareLabel.setVisible(false);
                bedroom1Label.setVisible(false);
                frontViewLabel.setVisible(false);

                for (int i = 0; i < 24; i++) {
                    mapArea.append("\n");
                }
                mapArea.append("                                                                                  You survived night " + night + "!\n");
                try { Thread.sleep(9500); } catch(Exception e) {}
                switch (night) {
                    case 2:
                        nightS = "2";
                        night2EndLabel.setVisible(true);
                        playSound(baseDir + "\\lullaby.wav");
                        mapArea.setText("");
                        try { Thread.sleep(16092); } catch(Exception e) {}
                        break;
                    case 3:
                        nightS = "3";
                        break;
                    case 4:
                        nightS = "4";
                        break;
                    case 5:
                        nightS = "5";
                        break;
                    case 6:
                        nightS = "6";
                        break;
                    default:
                        nightS = "1";
                        night1EndLabel.setVisible(true);
                        playSound(baseDir + "\\lullaby.wav");
                        mapArea.setText("");
                        try { Thread.sleep(16092); } catch(Exception e) {}
                        break;
                }
                try { Thread.sleep(200); } catch(Exception e) {}
                night++;

                FileWriter writer = new FileWriter("fnajtttSeed.txt");
                writer.write(nightS);
                writer.close();

                
            }
            repeat = true;
            power = 100;
            hour = 0;
            rightDoor = false;
            leftDoor = false;
            mH = 0;
            t = 0;
            j = 0;
            camera = false;
            rightSide = false;
            leftSide = false;
            viewDown = false;
            noMap = true;
        }
    }
}