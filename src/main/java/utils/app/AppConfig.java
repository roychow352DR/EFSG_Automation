package utils.app;

public class AppConfig {

    private final String entity;
    private final String env;

    public AppConfig(String entity, String env) {

        this.entity = entity;
        this.env = env;
    }

    public String getAndroidAppPath() {
        return switch (entity) {
            case "EBL_MT5" -> switch (env) {
                case "mt5uat" ->
                        System.getProperty("user.dir") + "/src/main/resources/com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip";
                case "bauuat" ->
                        System.getProperty("user.dir") + "/src/main/resources/com.emperorfs.ebltrading.android_uat-0.0.303-0909.apk.zip";
                default -> "";
            };
            case "EIEHK" -> switch (env) {
                case "mt5uat" ->
                        System.getProperty("user.dir") + "/src/main/resources/com.efsg.eietrading.android_0.0.220-20261012.apk.zip";
                case "bauuat" ->
                        System.getProperty("user.dir") + "/src/main/resources/com.efsg.eietrading.android_0.0.220-20261012.apk.zip";
                default -> "";
            };
            case "EGM" -> switch (env) {
                case "mt5uat" ->
                        System.getProperty("user.dir") + "/src/main/resources/egm.apk.zip";
                case "bauuat" ->
                        System.getProperty("user.dir") + "/src/main/resources/egm.apk.zip";
                default -> "";
            };
            default -> throw new IllegalArgumentException("Invalid app path");
        };
    }

    public String getAndroidPackage() {
        return switch (entity) {
            case "EBL_MT5" -> switch (env) {
                case "mt5uat" -> "com.emperorfs.ebltrading.android";
                case "bauuat" -> "com.emperorfs.ebltrading.android";
                default -> "";
            };
            case "EIEHK" -> switch (env) {
                case "mt5uat" -> "com.efsg.eiehktrading.android";
                case "bauuat" -> "com.efsg.eiehktrading.android";
                default -> "";
            };
            case "EGM" -> switch (env) {
                case "mt5uat" -> "com.emperorgm.egmtrading.android";
                case "bauuat" -> "com.emperorgm.egmtrading.android";
                default -> "";
            };
            default -> throw new IllegalArgumentException("Invalid app package");
        };
        }

    public String getIosBundleId() {
        return switch (entity) {
            case "EBL_MT5" -> switch (env) {
                case "mt5uat" -> "com.emperorfs.ebltrading.ios";
                case "bauuat" -> "com.emperorfs.ebltrading.ios";
                default -> "";
            };
            case "EGM" -> switch (env) {
                case "mt5uat" -> "com.emperorgm.egmtrading.ios";
                case "bauuat" -> "com.emperorgm.egmtrading.ios";
                default -> "";
            };
            default -> throw new IllegalArgumentException("Invalid iOS bundle for entity: " + entity);
        };
    }

}
