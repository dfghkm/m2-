package calorix;

public class CalorieCalculator {

    public enum Sex { MALE, FEMALE }

    // Розрахунок BMR (Mifflin-St Jeor)
    public static double calcBMR(Sex sex, int ageYears, double weightKg, double heightCm) {
        if (ageYears <= 0 || weightKg <= 0 || heightCm <= 0) throw new IllegalArgumentException("Невірні вхідні дані");
        if (sex == Sex.MALE) {
            return 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears + 5.0;
        } else {
            return 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears - 161.0;
        }
    }

    // Добова норма при врахуванні активності (simple multiplier)
    public static double calcDailyCalories(double bmr, double activityFactor, String goal) {
        if (bmr <= 0) throw new IllegalArgumentException("BMR must be >0");
        double base = bmr * activityFactor;
        switch (goal.toLowerCase()) {
            case "maintain":
                return base;
            case "lose": // deficit 15%
                return base * 0.85;
            case "gain": // surplus 15%
                return base * 1.15;
            default:
                return base;
        }
    }

    // Розрахунок грамів макронутрієнтів за відсотками
    public static MacroResult calcMacros(double calories, double proteinPercent, double carbPercent, double fatPercent) {
        double sum = proteinPercent + carbPercent + fatPercent;
        if (Math.abs(sum - 100.0) > 0.001) throw new IllegalArgumentException("Macros must sum to 100%");
        if (calories <= 0) throw new IllegalArgumentException("Calories must be >0");

        double proteinCal = calories * proteinPercent / 100.0;
        double carbCal = calories * carbPercent / 100.0;
        double fatCal = calories * fatPercent / 100.0;

        double proteinGr = proteinCal / 4.0; // 4 kcal per g protein
        double carbGr = carbCal / 4.0;      // 4 kcal per g carbs
        double fatGr = fatCal / 9.0;        // 9 kcal per g fat

        return new MacroResult(proteinGr, carbGr, fatGr);
    }

    public static class MacroResult {
        public final double proteinGr;
        public final double carbGr;
        public final double fatGr;
        public MacroResult(double proteinGr, double carbGr, double fatGr) {
            this.proteinGr = proteinGr;
            this.carbGr = carbGr;
            this.fatGr = fatGr;
        }
    }
}
