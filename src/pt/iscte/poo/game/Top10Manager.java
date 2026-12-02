package pt.iscte.poo.game;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Gere a tabela de highscores (Top 10) com persistencia em ficheiro.
 */
public class Top10Manager {

    private static final String FILE_PATH = "highscores.txt";
    private static final int MAX_ENTRIES = 10;

    public static class ScoreEntry {
        private final String player;
        private final int totalMoves;
        private final long elapsedSeconds;

        public ScoreEntry(String player, int totalMoves, long elapsedSeconds) {
            this.player = player;
            this.totalMoves = totalMoves;
            this.elapsedSeconds = elapsedSeconds;
        }

        public String getPlayer() {
            return player;
        }

        public int getTotalMoves() {
            return totalMoves;
        }

        public long getElapsedSeconds() {
            return elapsedSeconds;
        }
    }

    private final List<ScoreEntry> entries = new ArrayList<>();

    /**
     * Construtor que carrega os registos existentes do ficheiro.
     */
    public Top10Manager() {
        load();
    }

    /**
     * Adiciona uma pontuacao, ordena por menos movimentos e menor tempo, e limita a 10.
     */
    public void addScore(String player, int totalMoves, long elapsedSeconds) {
        String cleanName = (player == null || player.isBlank()) ? "Jogador" : player.trim();
        entries.add(new ScoreEntry(cleanName, totalMoves, elapsedSeconds));
        sortAndTrim();
        save();
    }

    /**
     * Formata a tabela dos 10 melhores resultados para apresentacao.
     */
    public String formatTop10() {
        if (entries.isEmpty()) {
            return "Top 10 vazio.";
        }
        StringBuilder sb = new StringBuilder("=== TOP 10 HIGHSCORES ===\n");
        for (int i = 0; i < entries.size(); i++) {
            ScoreEntry e = entries.get(i);
            sb.append(i + 1)
                    .append(". ")
                    .append(e.getPlayer())
                    .append(" - Movimentos: ")
                    .append(e.getTotalMoves())
                    .append(" | Tempo: ")
                    .append(e.getElapsedSeconds())
                    .append(" s\n");
        }
        return sb.toString();
    }

    private void sortAndTrim() {
        entries.sort(Comparator
                .comparingInt(ScoreEntry::getTotalMoves)
                .thenComparingLong(ScoreEntry::getElapsedSeconds));
        while (entries.size() > MAX_ENTRIES) {
            entries.remove(entries.size() - 1);
        }
    }

    private void load() {
        entries.clear();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return;
        }
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split(";");
                if (parts.length == 3) {
                    String name = parts[0].trim();
                    int moves = Integer.parseInt(parts[1].trim());
                    long seconds = Long.parseLong(parts[2].trim());
                    entries.add(new ScoreEntry(name, moves, seconds));
                }
            }
            sortAndTrim();
        } catch (FileNotFoundException | NumberFormatException e) {
            System.err.println("Erro ao carregar highscores: " + e.getMessage());
        }
    }

    private void save() {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (ScoreEntry e : entries) {
                out.println(e.getPlayer() + ";" + e.getTotalMoves() + ";" + e.getElapsedSeconds());
            }
        } catch (IOException e) {
            System.err.println("Erro ao guardar highscores: " + e.getMessage());
        }
    }
}
