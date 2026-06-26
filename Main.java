import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Main {
    public static void main(String[] args) {
        HashMap<String, int[]> tabela = new HashMap<>();
        // int[] = { pontos, saldoDeGols, golsFeitos, golsSofridos, vitorias, empates, derrotas, jogos }
        //           [0]      [1]           [2]          [3]           [4]       [5]      [6]       [7]

        try {
            BufferedReader leitor = new BufferedReader(new FileReader("jogos.txt"));
            String linha;

            while ((linha = leitor.readLine()) != null) {
                linha = linha.trim();
                if (linha.isEmpty()) continue;

                String[] partes = linha.split(",");
                if (partes.length < 4) continue;

                String timeA = partes[1].trim();
                String timeB = partes[2].trim();
                String resultado = partes[3].trim();

                // Ignora partidas adiadas (contém "ADI")
                if (resultado.contains("ADI")) continue;

                String[] gols = resultado.split("x");
                int golsA = Integer.parseInt(gols[0]);
                int golsB = Integer.parseInt(gols[1]);

                // Garante que os times estão na tabela
                tabela.putIfAbsent(timeA, new int[8]);
                tabela.putIfAbsent(timeB, new int[8]);

                int[] statsA = tabela.get(timeA);
                int[] statsB = tabela.get(timeB);

                statsA[7]++; // jogos
                statsB[7]++;
                statsA[2] += golsA; // gols feitos
                statsB[2] += golsB;
                statsA[3] += golsB; // gols sofridos
                statsB[3] += golsA;
                statsA[1] = statsA[2] - statsA[3]; // saldo
                statsB[1] = statsB[2] - statsB[3];

                if (golsA > golsB) {         // vitória do time A
                    statsA[0] += 3;
                    statsA[4]++;
                    statsB[6]++;
                } else if (golsB > golsA) {  // vitória do time B
                    statsB[0] += 3;
                    statsB[4]++;
                    statsA[6]++;
                } else {                     // empate
                    statsA[0]++;
                    statsB[0]++;
                    statsA[5]++;
                    statsB[5]++;
                }
            }

            leitor.close();

        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo jogos.txt: " + e.getMessage());
            return;
        }

        // Ordenação: pontos DESC → saldo de gols DESC → gols feitos DESC
        ArrayList<String> times = new ArrayList<>(tabela.keySet());
        Collections.sort(times, (a, b) -> {
            int[] sA = tabela.get(a);
            int[] sB = tabela.get(b);
            if (sB[0] != sA[0]) return sB[0] - sA[0];   // pontos
            if (sB[1] != sA[1]) return sB[1] - sA[1];   // saldo de gols
            return sB[2] - sA[2];                         // gols feitos
        });

        // Impressão da tabela
        String linha = "+-----+-------------------------+---+---+---+---+--------+-------+";
        System.out.println(linha);
        System.out.printf("| %-3s | %-23s | %-1s | %-1s | %-1s | %-1s | %-6s | %-5s |%n",
                " # ", "Time", "J", "V", "E", "D", "Pontos", "Saldo");
        System.out.println(linha);

        for (int i = 0; i < times.size(); i++) {
            String time = times.get(i);
            int[] s = tabela.get(time);
            System.out.printf("| %2dº | %-23s | %1d | %1d | %1d | %1d | %6d | %5d |%n",
                    (i + 1), time, s[7], s[4], s[5], s[6], s[0], s[1]);
        }

        System.out.println(linha);
    }
}
