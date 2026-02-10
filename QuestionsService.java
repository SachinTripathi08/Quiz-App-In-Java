import java.util.Scanner;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
public class QuestionsService {
    
    Question[] questions= new Question[5];

    String selection[]=new String[5];
    
    public QuestionsService()
    {
        questions[0]= new Question(1,"what is the most popular programming language?","java","c++","python","ruby","java");
        questions[1]= new Question(2,"which company developed the java programming language?","microsoft","sun microsystems","google","apple","sun microsystems");
        questions[2]= new Question(3,"which symbol is used to terminate a statement in java?","comma","colon","semicolon","fullstop","semicolon");
        questions[3]= new Question(4,"which of these is not a java feature?","object-oriented","platform-independent","use of pointers","robust","use of pointers");
        questions[4]= new Question(5,"which keyword is used to inherit a class in java?","this","super","extends","implements","extends");
    
    }


    public void playQuiz() 
    {
        int i=0;
       for (Question q : questions) {
          System.out.println("Questoin no.: " + q.getId());
            System.out.println(q.getQuestion()); 
            System.out.println(q.getOption1());   
            System.out.println(q.getOption2());
            System.out.println(q.getOption3());
            System.out.println(q.getOption4());
            Scanner scanner = new Scanner(System.in);
            selection[i]= scanner.nextLine();
            i++;
       }


        for(String s:selection)
        {
            System.out.println(s);
        }
    }
    public void printScore()
    {
        int score=0;
        for(int i=0;i<questions.length;i++)
            {
                Question que=questions[i];
                String answer=que.getAnswer();
                String userAnser = selection[i];
                if(answer.equals(userAnser))
                {
                    score++;
                }
        }
        System.out.println("Your score is: "+score+"/"+questions.length);
    }

    public Question[] getQuestions() {
        return questions;
    }

    public void recordAnswer(int index, String answer) {
        if (index < 0 || index >= selection.length) {
            return;
        }
        selection[index] = answer;
    }

    public int calculateScore() {
        int score = 0;
        for (int i = 0; i < questions.length; i++) {
            Question que = questions[i];
            String answer = que.getAnswer();
            String userAnswer = selection[i];
            if (answer != null && answer.equals(userAnswer)) {
                score++;
            }
        }
        return score;
    }

    public int getTotalQuestions() {
        return questions.length;
    }

    private Path getScoreFilePath() {
        return Paths.get("quiz_scores.csv");
    }

    public void saveScore(int score, int total) {
        Path filePath = getScoreFilePath();
        String line = System.currentTimeMillis() + "," + score + "," + total;
        try {
            Files.write(filePath, (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    Files.exists(filePath) ? java.nio.file.StandardOpenOption.APPEND
                            : java.nio.file.StandardOpenOption.CREATE);
        } catch (Exception e) {
            // Best-effort persistence; ignore errors to avoid breaking the quiz flow.
        }
    }

    public Integer getLastScore() {
        Path filePath = getScoreFilePath();
        if (!Files.exists(filePath)) {
            return null;
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            if (lines.isEmpty()) {
                return null;
            }
            String last = lines.get(lines.size() - 1).trim();
            if (last.isEmpty()) {
                return null;
            }
            String[] parts = last.split(",");
            if (parts.length < 3) {
                return null;
            }
            return Integer.parseInt(parts[1]);
        } catch (Exception e) {
            return null;
        }
    }

    public List<String> getLeaderboardLines(int limit) {
        Path filePath = getScoreFilePath();
        List<String> results = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return results;
        }
        try {
            List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            List<ScoreEntry> entries = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) continue;
                String[] parts = trimmed.split(",");
                if (parts.length < 3) continue;
                long ts = Long.parseLong(parts[0]);
                int score = Integer.parseInt(parts[1]);
                int total = Integer.parseInt(parts[2]);
                entries.add(new ScoreEntry(ts, score, total));
            }
            entries.sort(Comparator.comparingInt(ScoreEntry::getScore).reversed()
                    .thenComparingLong(ScoreEntry::getTimestamp).reversed());
            int count = Math.min(limit, entries.size());
            for (int i = 0; i < count; i++) {
                ScoreEntry e = entries.get(i);
                results.add((i + 1) + ". " + e.getScore() + " / " + e.getTotal());
            }
        } catch (Exception e) {
            return results;
        }
        return results;
    }

    private static class ScoreEntry {
        private final long timestamp;
        private final int score;
        private final int total;

        ScoreEntry(long timestamp, int score, int total) {
            this.timestamp = timestamp;
            this.score = score;
            this.total = total;
        }

        long getTimestamp() { return timestamp; }
        int getScore() { return score; }
        int getTotal() { return total; }
    }

}
