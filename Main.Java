import java.util.*;

public class Main {

    static class Process {
        int id, at, bt, ct, tat, wt, rem;
        boolean done;

        Process(int id, int at, int bt) {
            this.id = id;
            this.at = at;
            this.bt = bt;
            this.rem = bt;
            this.done = false;
        }
    }

    static void printResults(List<Process> list) {
        list.sort(Comparator.comparingInt(p -> p.id));
        double totalWT = 0, totalTAT = 0;

        System.out.printf("\n%-5s %-4s %-4s %-4s %-4s %-4s\n", "Src", "AT", "BT", "CT", "TAT", "WT");
        System.out.println("-------------------------------");
        for (Process p : list) {
            System.out.printf("P%-4d %-4d %-4d %-4d %-4d %-4d\n", p.id, p.at, p.bt, p.ct, p.tat, p.wt);
            totalWT += p.wt;
            totalTAT += p.tat;
        }
        System.out.println("-------------------------------");
        System.out.printf("Ort. Bekleme (Avg WT): %.2f\n", totalWT / list.size());
        System.out.printf("Ort. Donus (Avg TAT) : %.2f\n", totalTAT / list.size());
    }

    static void runFCFS(List<Process> list) {
        list.sort(Comparator.comparingInt((Process p) -> p.at).thenComparingInt(p -> p.id));
        int time = 0;

        System.out.print("\nGantt Semasi (FCFS):\n|");
        for (Process p : list) {
            if (time < p.at) {
                System.out.printf(" BOS (%d-%d) |", time, p.at);
                time = p.at;
            }
            System.out.printf(" P%d (%d-%d) |", p.id, time, time + p.bt);
            time += p.bt;
            p.ct = time;
            p.tat = p.ct - p.at;
            p.wt = p.tat - p.bt;
        }
        System.out.println();
        printResults(list);
    }

    static void runSJF(List<Process> list) {
        int completed = 0, time = 0;
        int n = list.size();

        System.out.print("\nGantt Semasi (SJF):\n|");
        while (completed < n) {
            Process current = null;
            for (Process p : list) {
                if (!p.done && p.at <= time) {
                    if (current == null || p.bt < current.bt || (p.bt == current.bt && p.at < current.at)) {
                        current = p;
                    }
                }
            }
            if (current == null) {
                int nextAT = Integer.MAX_VALUE;
                for (Process p : list) {
                    if (!p.done && p.at < nextAT) {
                        nextAT = p.at;
                    }
                }
                System.out.printf(" BOS (%d-%d) |", time, nextAT);
                time = nextAT;
            } else {
                System.out.printf(" P%d (%d-%d) |", current.id, time, time + current.bt);
                time += current.bt;
                current.ct = time;
                current.tat = current.ct - current.at;
                current.wt = current.tat - current.bt;
                current.done = true;
                completed++;
            }
        }
        System.out.println();
        printResults(list);
    }

    static void runRR(List<Process> list, int quantum) {
        list.sort(Comparator.comparingInt((Process p) -> p.at).thenComparingInt(p -> p.id));
        Queue<Process> queue = new LinkedList<>();
        boolean[] inQueue = new boolean[list.size()];
        int completed = 0, time = 0;
        int n = list.size();

        System.out.printf("\nGantt Semasi (Round Robin, Q=%d):\n|", quantum);
        while (completed < n) {
            for (int i = 0; i < n; i++) {
                if (!inQueue[i] && list.get(i).at <= time && list.get(i).rem > 0) {
                    queue.add(list.get(i));
                    inQueue[i] = true;
                }
            }
            if (queue.isEmpty()) {
                int nextAT = Integer.MAX_VALUE;
                for (Process p : list) {
                    if (p.rem > 0 && p.at < nextAT) {
                        nextAT = p.at;
                    }
                }
                System.out.printf(" BOS (%d-%d) |", time, nextAT);
                time = nextAT;
                continue;
            }
            Process current = queue.poll();
            int exec = Math.min(current.rem, quantum);
            System.out.printf(" P%d (%d-%d) |", current.id, time, time + exec);
            time += exec;
            current.rem -= exec;

            for (int i = 0; i < n; i++) {
                if (!inQueue[i] && list.get(i).at <= time && list.get(i).rem > 0) {
                    queue.add(list.get(i));
                    inQueue[i] = true;
                }
            }
            if (current.rem > 0) {
                queue.add(current);
            } else {
                completed++;
                current.ct = time;
                current.tat = current.ct - current.at;
                current.wt = current.tat - current.bt;
            }
        }
        System.out.println();
        printResults(list);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<Process> list = new ArrayList<>();

        System.out.print("Surec sayisini girin: ");
        int n = sc.nextInt();

        for (int i = 0; i < n; i++) {
            System.out.print("P" + (i + 1) + " Varis Suresi (AT) ve Calisma Suresi (BT): ");
            int at = sc.nextInt();
            int bt = sc.nextInt();
            list.add(new Process(i + 1, at, bt));
        }

        System.out.print("\nAlgoritma Secin:\n1. FCFS\n2. SJF (Kesintisiz)\n3. Round Robin\nSecim: ");
        int choice = sc.nextInt();

        if (choice == 1) {
            runFCFS(list);
        } else if (choice == 2) {
            runSJF(list);
        } else if (choice == 3) {
            System.out.print("Time Quantum degerini girin: ");
            int quantum = sc.nextInt();
            runRR(list, quantum);
        } else {
            System.out.println("Gecersiz secim.");
        }

        sc.close();
    }
}
