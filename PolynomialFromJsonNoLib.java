import java.io.*;
import java.math.BigInteger;
import java.util.*;

public class PolynomialFromJsonNoLib {

    static class Point {
        double x, y;
        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    // Convert large value in base to decimal (BigInteger for large numbers)
    private static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Read JSON manually without external libraries
    private static List<Point> readJson(String filename) throws Exception {
        List<Point> points = new ArrayList<>();
        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line.trim());
            }
        }

        String json = sb.toString();
        json = json.substring(1, json.length() - 1); // remove outer {}

        // split by top-level entries
        String[] entries = json.split("},");
        for (String entry : entries) {
            entry = entry.trim();
            if (entry.contains("\"keys\"")) continue;

            String[] parts = entry.split(":", 2);
            if (parts.length < 2) continue;

            String keyStr = parts[0].replaceAll("[^0-9]", "");
            if (keyStr.isEmpty()) continue;
            int x = Integer.parseInt(keyStr);

            String obj = parts[1].replaceAll("[\\{\\}]", "").trim();
            String[] fields = obj.split(",");
            String baseStr = "", valueStr = "";

            for (String f : fields) {
                f = f.trim();
                if (f.contains("\"base\"")) {
                    baseStr = f.split(":")[1].replaceAll("\"", "").trim();
                } else if (f.contains("\"value\"")) {
                    valueStr = f.split(":")[1].replaceAll("\"", "").trim();
                }
            }

            int base = Integer.parseInt(baseStr);
            BigInteger decimalVal = convertToDecimal(valueStr, base);
            if (decimalVal.equals(BigInteger.ZERO)) decimalVal = BigInteger.ONE; // avoid log(0)

            double y = Math.log(decimalVal.doubleValue());
            points.add(new Point(x, y));
        }

        return points;
    }

    // Lagrange interpolation to find the constant term
    private static double findConstantTerm(List<Point> points) {
        double constant = 0.0;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            double term = points.get(i).y;
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    term *= (0 - points.get(j).x) / (points.get(i).x - points.get(j).x);
                }
            }
            constant += term;
        }

        return constant;
    }

    public static void main(String[] args) throws Exception {
        String filename = "input.json"; // put the JSON file here
        List<Point> points = readJson(filename);

        double constant = findConstantTerm(points);
        System.out.println("Constant term of polynomial = " + constant);
    }
}
