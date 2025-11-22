package calorix;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class SaveUtil {

    // CSV: fields: timestamp, sex, age, weight, height, activityFactor, goal, calories, protein_g, carbs_g, fat_g
    public static void saveCsvLine(File file, String csvLine) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file, true), StandardCharsets.UTF_8))) {
            bw.write(csvLine);
            bw.newLine();
        }
    }

    public static String createCsvHeader() {
        return "timestamp,sex,age,weight,height,activityFactor,goal,calories,protein_g,carbs_g,fat_g";
    }

    public static String createCsvLine(String timestamp, String sex, int age, double weight, double height,
                                       double activityFactor, String goal, double calories,
                                       double protein, double carbs, double fat) {
        return String.format("%s,%s,%d,%.2f,%.2f,%.3f,%s,%.2f,%.2f,%.2f,%.2f",
                timestamp, sex, age, weight, height, activityFactor, goal, calories, protein, carbs, fat);
    }
}
