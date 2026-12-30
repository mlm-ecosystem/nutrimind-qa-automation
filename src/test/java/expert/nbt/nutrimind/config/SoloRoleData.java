package expert.nbt.nutrimind.config;

public final class SoloRoleData {
    private SoloRoleData() {}

    public static String descriptionFor(String role) {
        return switch (role) {
            case "Рабочий на ночных дежурствах" -> "Мужчина или женщина на ночных дежурствах";
            case "Бездетный в мегаполисе" -> "Бездетный мужчина, работает в дневное время";
            case "Человек с ожирением" -> "человек с избыточной массой тела или ожирением";
            case "Уставшая мама" -> "Уставшая мать маленьких детей";
            default -> throw new AssertionError("Missing expected goal description for role: " + role);
        };
    }
}
