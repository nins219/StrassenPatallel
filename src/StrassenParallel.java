import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

public class StrassenParallel {

    // Generate a random matrix
    public static int[][] generateMatrix(int n) {
        Random random = new Random();
        int[][] matrix = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                matrix[i][j] = random.nextInt(10);
        return matrix;
    }

    public static int[][] add(int[][] A, int[][] B) {
        int n = A.length;
        int[][] result = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] + B[i][j];
        return result;
    }

    public static int[][] subtract(int[][] A, int[][] B) {
        int n = A.length;
        int[][] result = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                result[i][j] = A[i][j] - B[i][j];
        return result;
    }

    public static class StrassenTask extends RecursiveTask<int[][]> {
        int[][] A, B;

        public StrassenTask(int[][] A, int[][] B) {
            this.A = A;
            this.B = B;
        }

        @Override
        protected int[][] compute() {
            int n = A.length;
            if (n == 1) {
                int[][] result = new int[1][1];
                result[0][0] = A[0][0] * B[0][0];
                return result;
            }

            int newSize = n / 2;
            int[][] A11 = new int[newSize][newSize];
            int[][] A12 = new int[newSize][newSize];
            int[][] A21 = new int[newSize][newSize];
            int[][] A22 = new int[newSize][newSize];
            int[][] B11 = new int[newSize][newSize];
            int[][] B12 = new int[newSize][newSize];
            int[][] B21 = new int[newSize][newSize];
            int[][] B22 = new int[newSize][newSize];

            for (int i = 0; i < newSize; i++) {
                for (int j = 0; j < newSize; j++) {
                    A11[i][j] = A[i][j];
                    A12[i][j] = A[i][j + newSize];
                    A21[i][j] = A[i + newSize][j];
                    A22[i][j] = A[i + newSize][j + newSize];
                    B11[i][j] = B[i][j];
                    B12[i][j] = B[i][j + newSize];
                    B21[i][j] = B[i + newSize][j];
                    B22[i][j] = B[i + newSize][j + newSize];
                }
            }

            StrassenTask m1 = new StrassenTask(add(A11, A22), add(B11, B22));
            StrassenTask m2 = new StrassenTask(add(A21, A22), B11);
            StrassenTask m3 = new StrassenTask(A11, subtract(B12, B22));
            StrassenTask m4 = new StrassenTask(A22, subtract(B21, B11));
            StrassenTask m5 = new StrassenTask(add(A11, A12), B22);
            StrassenTask m6 = new StrassenTask(subtract(A21, A11), add(B11, B12));
            StrassenTask m7 = new StrassenTask(subtract(A12, A22), add(B21, B22));

            m1.fork(); m2.fork(); m3.fork(); m4.fork(); m5.fork(); m6.fork();
            int[][] M7 = m7.compute();
            int[][] M6 = m6.join();
            int[][] M5 = m5.join();
            int[][] M4 = m4.join();
            int[][] M3 = m3.join();
            int[][] M2 = m2.join();
            int[][] M1 = m1.join();

            int[][] C11 = add(subtract(add(M1, M4), M5), M7);
            int[][] C12 = add(M3, M5);
            int[][] C21 = add(M2, M4);
            int[][] C22 = add(subtract(add(M1, M3), M2), M6);

            int[][] C = new int[n][n];
            for (int i = 0; i < newSize; i++) {
                for (int j = 0; j < newSize; j++) {
                    C[i][j] = C11[i][j];
                    C[i][j + newSize] = C12[i][j];
                    C[i + newSize][j] = C21[i][j];
                    C[i + newSize][j + newSize] = C22[i][j];
                }
            }

            return C;
        }
    }

    public static int nextPowerOfTwo(int n) {
        int power = 1;
        while (power < n) power *= 2;
        return power;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter matrix size: ");
        int size = scanner.nextInt();
        int n = nextPowerOfTwo(size);

        int[][] A = generateMatrix(n);
        int[][] B = generateMatrix(n);

        ForkJoinPool pool = new ForkJoinPool();
        long start = System.nanoTime();
        int[][] result = pool.invoke(new StrassenTask(A, B));
        long end = System.nanoTime();

        System.out.println("Adjusted size: " + n);
        System.out.printf("Execution time: %.3f ms\n", (end - start) / 1e6);
    }
}
