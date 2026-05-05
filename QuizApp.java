import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class QuizApp extends JFrame implements ActionListener, KeyListener {

    // ── Questions grouped by difficulty ──────────────────
    String[] easyQuestions = {
            "What is 5 + 3?",
            "Which of these is a programming language?",
            "What does CPU stand for?",
            "Which is a loop in Java?",
            "What is the size of int in Java?"
    };
    String[][] easyOptions = {
            {"6", "7", "8", "9"},
            {"HTML", "Java", "CSS", "Excel"},
            {"Central Process Unit", "Central Processing Unit", "Computer Processing Unit", "Core Processing Unit"},
            {"repeat", "loop", "for", "iterate"},
            {"2 bytes", "4 bytes", "8 bytes", "16 bytes"}
    };
    int[] easyAnswers = {2, 1, 1, 2, 1};

    String[] mediumQuestions = {
            "Which keyword is used to inherit a class in Java?",
            "What is the default value of a boolean in Java?",
            "Which of these is NOT an OOP concept?",
            "What does JVM stand for?",
            "Which method is the entry point of a Java program?"
    };
    String[][] mediumOptions = {
            {"implements", "extends", "inherits", "super"},
            {"true", "false", "0", "null"},
            {"Encapsulation", "Compilation", "Inheritance", "Polymorphism"},
            {"Java Virtual Memory", "Java Visual Machine", "Java Virtual Machine", "Java Variable Manager"},
            {"start()", "run()", "init()", "main()"}
    };
    int[] mediumAnswers = {1, 1, 1, 2, 3};

    String[] hardQuestions = {
            "Which interface must be implemented to create a thread in Java?",
            "What is the output of: System.out.println(10 / 3)?",
            "Which exception is thrown when dividing by zero in Java?",
            "What does the 'static' keyword mean in Java?",
            "Which collection class allows duplicate values and maintains insertion order?"
    };
    String[][] hardOptions = {
            {"Runnable", "Threadable", "Executable", "Callable"},
            {"3.33", "3", "3.0", "Error"},
            {"NullPointerException", "ArithmeticException", "NumberFormatException", "StackOverflowError"},
            {"Belongs to object", "Cannot be changed", "Belongs to class, not object", "Runs on a thread"},
            {"HashSet", "TreeSet", "HashMap", "ArrayList"}
    };
    int[] hardAnswers = {0, 1, 1, 2, 3};

    // ── Difficulty stages ─────────────────────────────────
    String[][]   allQuestions = {easyQuestions,   mediumQuestions,   hardQuestions};
    String[][][] allOptions   = {easyOptions,     mediumOptions,     hardOptions};
    int[][]      allAnswers   = {easyAnswers,      mediumAnswers,     hardAnswers};
    String[]     stageNames   = {"Easy",           "Medium",          "Hard"};
    Color[]      stageColors  = {new Color(0,150,0), new Color(200,120,0), new Color(180,0,0)};
    int[]        stageTimes   = {15,                 12,                   10};

    // ── Components ────────────────────────────────────────
    JLabel  questionLabel, timerLabel, scoreLabel, questionNumLabel, stageLabel;
    JButton opt1, opt2, opt3, opt4;
    JButton[] optionBtns;

    // ── State ─────────────────────────────────────────────
    int     stage           = 0;   // 0=easy, 1=medium, 2=hard
    int     currentQuestion = 0;   // within current stage (0–4)
    int     score           = 0;   // total score across all stages
    int     timeLeft        = 15;
    boolean answered        = false;
    long    quizStartTime;
    Thread  timerThread;

    QuizApp() {
        setTitle("Student Quiz App");
        setSize(620, 430);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- NORTH ---
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        stageLabel = new JLabel("Stage: Easy");
        stageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        stageLabel.setForeground(stageColors[0]);

        questionNumLabel = new JLabel("Question 1 of 5", JLabel.CENTER);
        questionNumLabel.setFont(new Font("Arial", Font.BOLD, 14));

        timerLabel = new JLabel("Time: 15s", JLabel.RIGHT);
        timerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timerLabel.setForeground(Color.BLUE);

        topPanel.add(stageLabel,       BorderLayout.WEST);
        topPanel.add(questionNumLabel, BorderLayout.CENTER);
        topPanel.add(timerLabel,       BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER ---
        questionLabel = new JLabel("", JLabel.CENTER);
        questionLabel.setFont(new Font("Arial", Font.PLAIN, 17));
        questionLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        add(questionLabel, BorderLayout.CENTER);

        // --- SOUTH ---
        JPanel southPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        southPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));

        JPanel optionsPanel = new JPanel(new GridLayout(2, 2, 8, 8));

        opt1 = new JButton(); opt2 = new JButton();
        opt3 = new JButton(); opt4 = new JButton();
        optionBtns = new JButton[]{opt1, opt2, opt3, opt4};

        for (int i = 0; i < optionBtns.length; i++) {
            optionBtns[i].setFont(new Font("Arial", Font.PLAIN, 14));
            optionBtns[i].addActionListener(this);   // E11
            optionBtns[i].addKeyListener(this);      // E12
            optionsPanel.add(optionBtns[i]);
        }

        scoreLabel = new JLabel("Score: 0 / 15", JLabel.CENTER);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 15));
        scoreLabel.setForeground(new Color(0, 120, 0));

        southPanel.add(optionsPanel);
        southPanel.add(scoreLabel);
        add(southPanel, BorderLayout.SOUTH);

        addKeyListener(this);
        setFocusable(true);

        quizStartTime = System.currentTimeMillis();
        loadQuestion();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // Load current stage + question
    void loadQuestion() {
        answered = false;
        timeLeft = stageTimes[stage];

        stageLabel.setText("Stage: " + stageNames[stage]);
        stageLabel.setForeground(stageColors[stage]);
        questionNumLabel.setText("Question " + (currentQuestion + 1) + " of 5  |  Stage " + (stage + 1) + " of 3");
        timerLabel.setForeground(Color.BLUE);

        String q = allQuestions[stage][currentQuestion];
        questionLabel.setText("<html><center>" + q + "</center></html>");

        for (int i = 0; i < optionBtns.length; i++) {
            optionBtns[i].setText((i + 1) + ". " + allOptions[stage][currentQuestion][i]);
            optionBtns[i].setBackground(null);
            optionBtns[i].setEnabled(true);
        }

        startTimer();
    }

    // E13: background thread for countdown
    void startTimer() {
        timerThread = new Thread(new Runnable() {
            public void run() {
                while (timeLeft > 0 && !answered) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ex) {
                        break;
                    }
                    timeLeft--;

                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            timerLabel.setText("Time: " + timeLeft + "s");
                            if (timeLeft <= 5) timerLabel.setForeground(Color.RED);
                            if (timeLeft == 0) timeUp();
                        }
                    });
                }
            }
        });
        timerThread.setDaemon(true);
        timerThread.start();
    }

    void timeUp() {
        answered = true;
        optionBtns[allAnswers[stage][currentQuestion]].setBackground(Color.GREEN);
        for (JButton btn : optionBtns) btn.setEnabled(false);
        timerLabel.setText("Time's up!");
        moveNext();
    }

    // E11: ActionListener
    public void actionPerformed(ActionEvent e) {
        for (int i = 0; i < optionBtns.length; i++) {
            if (e.getSource() == optionBtns[i]) {
                checkAnswer(i);
            }
        }
    }

    void checkAnswer(int selected) {
        if (answered) return;
        answered = true;

        if (timerThread != null) timerThread.interrupt();

        int correct = allAnswers[stage][currentQuestion];

        if (selected == correct) {
            score++;
            optionBtns[selected].setBackground(Color.GREEN);
        } else {
            optionBtns[selected].setBackground(Color.RED);
            optionBtns[correct].setBackground(Color.GREEN);
        }

        scoreLabel.setText("Score: " + score + " / 15");
        for (JButton btn : optionBtns) btn.setEnabled(false);
        moveNext();
    }

    void moveNext() {
        Timer delay = new Timer(1500, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentQuestion++;
                if (currentQuestion < 5) {
                    // More questions in this stage
                    loadQuestion();
                } else if (stage < 2) {
                    // Move to next stage
                    currentQuestion = 0;
                    stage++;
                    showStageTransition();
                } else {
                    // All stages done
                    showFinalResult();
                }
            }
        });
        delay.setRepeats(false);
        delay.start();
    }

    // Show stage transition screen between stages
    void showStageTransition() {
        getContentPane().removeAll();
        setLayout(new GridLayout(4, 1, 10, 10));

        JLabel done = new JLabel("Stage " + stageNames[stage - 1] + " Complete!", JLabel.CENTER);
        done.setFont(new Font("Arial", Font.BOLD, 22));
        done.setForeground(stageColors[stage - 1]);

        JLabel sc = new JLabel("Score so far: " + score + " / " + (stage * 5), JLabel.CENTER);
        sc.setFont(new Font("Arial", Font.BOLD, 18));

        JLabel next = new JLabel("Next Stage: " + stageNames[stage], JLabel.CENTER);
        next.setFont(new Font("Arial", Font.ITALIC, 16));
        next.setForeground(stageColors[stage]);

        JButton continueBtn = new JButton("Continue to " + stageNames[stage]);
        continueBtn.setFont(new Font("Arial", Font.BOLD, 15));
        continueBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                rebuildUI();
                loadQuestion();
            }
        });

        add(done); add(sc); add(next); add(continueBtn);
        revalidate(); repaint();
    }

    // Rebuild main quiz UI (needed after transition screens)
    void rebuildUI() {
        getContentPane().removeAll();
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));
        topPanel.add(stageLabel,       BorderLayout.WEST);
        topPanel.add(questionNumLabel, BorderLayout.CENTER);
        topPanel.add(timerLabel,       BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        add(questionLabel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        southPanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        JPanel optionsPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        for (JButton btn : optionBtns) optionsPanel.add(btn);
        southPanel.add(optionsPanel);
        southPanel.add(scoreLabel);
        add(southPanel, BorderLayout.SOUTH);

        revalidate(); repaint();
    }

    void showFinalResult() {
        long totalSecs = (System.currentTimeMillis() - quizStartTime) / 1000;
        int  mins      = (int)(totalSecs / 60);
        int  secs      = (int)(totalSecs % 60);

        getContentPane().removeAll();
        setLayout(new GridLayout(5, 1, 10, 10));

        JLabel title = new JLabel("Quiz Completed!", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel result = new JLabel("Final Score: " + score + " / 15", JLabel.CENTER);
        result.setFont(new Font("Arial", Font.BOLD, 20));
        result.setForeground(new Color(0, 120, 0));

        JLabel time = new JLabel("Time Taken: " + mins + " min " + secs + " sec", JLabel.CENTER);
        time.setFont(new Font("Arial", Font.PLAIN, 16));

        JLabel remark = new JLabel(getRemark(), JLabel.CENTER);
        remark.setFont(new Font("Arial", Font.ITALIC, 16));
        remark.setForeground(Color.DARK_GRAY);

        JButton restartBtn = new JButton("Restart Quiz");
        restartBtn.setFont(new Font("Arial", Font.BOLD, 15));
        restartBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
                new QuizApp();
            }
        });

        add(title); add(result); add(time); add(remark); add(restartBtn);
        revalidate(); repaint();
    }

    String getRemark() {
        if      (score == 15)  return "Outstanding! Perfect Score!";
        else if (score >= 12)  return "Excellent! Well done.";
        else if (score >= 9)   return "Good job! Keep it up.";
        else if (score >= 6)   return "Fair. Practice more.";
        else                   return "Keep studying. You can do it!";
    }

    // E12: KeyListener — press 1/2/3/4 to answer
    public void keyPressed(KeyEvent e) {
        char key = e.getKeyChar();
        if      (key == '1') checkAnswer(0);
        else if (key == '2') checkAnswer(1);
        else if (key == '3') checkAnswer(2);
        else if (key == '4') checkAnswer(3);
    }
    public void keyTyped(KeyEvent e)    { }
    public void keyReleased(KeyEvent e) { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new QuizApp();
            }
        });
    }
}