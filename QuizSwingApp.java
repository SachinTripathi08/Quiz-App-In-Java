import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class QuizSwingApp {
    private final QuestionsService service;
    private final Question[] questions;
    private int currentIndex = 0;

    private JFrame frame;
    private JLabel questionNumberLabel;
    private JLabel questionTextLabel;
    private JRadioButton option1;
    private JRadioButton option2;
    private JRadioButton option3;
    private JRadioButton option4;
    private ButtonGroup optionsGroup;
    private JButton nextButton;
    private JButton leaderboardButton;
    private JPanel contentPanel;

    public QuizSwingApp() {
        this.service = new QuestionsService();
        this.questions = service.getQuestions();
        buildUi();
        loadQuestion(0);
    }

    private void buildUi() {
        frame = new JFrame("Java Quiz");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(520, 360);
        frame.setLocationRelativeTo(null);

        contentPanel = new JPanel();
        contentPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        questionNumberLabel = new JLabel("Question");
        questionNumberLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        questionTextLabel = new JLabel("Question text");
        questionTextLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));

        contentPanel.add(questionNumberLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(questionTextLabel);
        contentPanel.add(Box.createVerticalStrut(12));

        option1 = new JRadioButton();
        option2 = new JRadioButton();
        option3 = new JRadioButton();
        option4 = new JRadioButton();

        optionsGroup = new ButtonGroup();
        optionsGroup.add(option1);
        optionsGroup.add(option2);
        optionsGroup.add(option3);
        optionsGroup.add(option4);

        contentPanel.add(option1);
        contentPanel.add(option2);
        contentPanel.add(option3);
        contentPanel.add(option4);
        contentPanel.add(Box.createVerticalStrut(16));

        nextButton = new JButton("Next");
        nextButton.addActionListener(e -> handleNext());

        leaderboardButton = new JButton("Leaderboard");
        leaderboardButton.addActionListener(e -> showLeaderboardDialog());

        JPanel buttonPanel = new JPanel(new BorderLayout());
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftPanel.add(leaderboardButton);
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.add(nextButton);
        buttonPanel.add(leftPanel, BorderLayout.WEST);
        buttonPanel.add(rightPanel, BorderLayout.EAST);

        contentPanel.add(buttonPanel);

        frame.setContentPane(contentPanel);
    }

    private void loadQuestion(int index) {
        if (index < 0 || index >= questions.length) {
            return;
        }
        Question q = questions[index];
        questionNumberLabel.setText("Question " + q.getId());
        questionTextLabel.setText("<html><body style='width: 440px'>" + q.getQuestion() + "</body></html>");
        option1.setText(q.getOption1());
        option2.setText(q.getOption2());
        option3.setText(q.getOption3());
        option4.setText(q.getOption4());
        optionsGroup.clearSelection();

        if (index == questions.length - 1) {
            nextButton.setText("Finish");
        } else {
            nextButton.setText("Next");
        }
    }

    private void handleNext() {
        String selected = getSelectedOption();
        if (selected == null) {
            JOptionPane.showMessageDialog(frame, "Please select an option before continuing.");
            return;
        }
        service.recordAnswer(currentIndex, selected);
        currentIndex++;
        if (currentIndex >= questions.length) {
            showScore();
        } else {
            loadQuestion(currentIndex);
        }
    }

    private String getSelectedOption() {
        if (option1.isSelected()) return option1.getText();
        if (option2.isSelected()) return option2.getText();
        if (option3.isSelected()) return option3.getText();
        if (option4.isSelected()) return option4.getText();
        return null;
    }

    private void showScore() {
        Integer lastScore = service.getLastScore();
        int score = service.calculateScore();
        int total = service.getTotalQuestions();
        service.saveScore(score, total);

        JPanel resultPanel = new JPanel();
        resultPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));

        JLabel resultTitle = new JLabel("Quiz Complete");
        resultTitle.setFont(new Font("SansSerif", Font.BOLD, 18));
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel scoreLabel = new JLabel("Your score: " + score + " / " + total);
        scoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 16));
        scoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lastScoreLabel;
        if (lastScore == null) {
            lastScoreLabel = new JLabel("Last score: none yet");
        } else {
            lastScoreLabel = new JLabel("Last score: " + lastScore + " / " + total);
        }
        lastScoreLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lastScoreLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton leaderboardButton = new JButton("View Leaderboard");
        leaderboardButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        leaderboardButton.addActionListener(e -> showLeaderboardDialog());

        JButton restartButton = new JButton("Restart");
        restartButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartButton.addActionListener(e -> restartQuiz());

        resultPanel.add(resultTitle);
        resultPanel.add(Box.createVerticalStrut(12));
        resultPanel.add(scoreLabel);
        resultPanel.add(Box.createVerticalStrut(6));
        resultPanel.add(lastScoreLabel);
        resultPanel.add(Box.createVerticalStrut(12));
        resultPanel.add(leaderboardButton);
        resultPanel.add(Box.createVerticalStrut(12));
        resultPanel.add(restartButton);

        frame.setContentPane(resultPanel);
        frame.revalidate();
        frame.repaint();
    }

    private void restartQuiz() {
        currentIndex = 0;
        frame.setContentPane(contentPanel);
        frame.revalidate();
        frame.repaint();
        loadQuestion(0);
    }

    private void showLeaderboardDialog() {
        java.util.List<String> lines = service.getLeaderboardLines(5);
        StringBuilder sb = new StringBuilder();
        if (lines.isEmpty()) {
            sb.append("No scores yet.");
        } else {
            for (String line : lines) {
                sb.append(line).append("\n");
            }
        }
        JTextArea area = new JTextArea(sb.toString());
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setRows(8);
        area.setColumns(20);
        JOptionPane.showMessageDialog(frame, new JScrollPane(area), "Leaderboard",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void show() {
        frame.setVisible(true);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> new QuizSwingApp().show());
    }
}
