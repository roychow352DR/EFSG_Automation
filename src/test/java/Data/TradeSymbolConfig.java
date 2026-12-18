package Data;

import utils.BaseTest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public class TradeSymbolConfig {

    public static boolean isInitialMarginZero = false;

    public String getDecimalPlace(String symbol) {
        return switch (symbol) {
            case "XAUUSD" -> "2";
            case "XAGUSD" -> "3";
            case "RKGCNH" -> "2";
            case "HKGHKD" -> "0";
            case "GBPUSD" -> "5";
            case "RKSCNH" -> "4";
            default -> "";
        };
    }

    public Double getMinLotSize(String symbol) {
        return switch (symbol) {
            case "XAUUSD" -> 0.01;
            case "XAGUSD" -> 0.01;
            case "RKGCNH" -> 0.01;
            case "HKGHKD" -> 0.01;
            default -> 0.0;
        };
    }

    public Double getMaxLotSize(String symbol,String entity) {
        if (entity.equalsIgnoreCase("EBL_MT5")) {
            return switch (symbol) {
                case "XAUUSD" -> 5.00;
                case "XAGUSD" -> 5.00;
                case "RKGCNH" -> 5.00;
                case "HKGHKD" -> 5.00;
                default -> 0.0;
            };
        }
        else if (entity.equalsIgnoreCase("EIEHK")){
            return switch (symbol) {
                case "XAUUSD" -> 10.00;
                case "XAGUSD" -> 10.00;
                case "RKGCNH" -> 10.00;
                case "HKGHKD" -> 10.00;
                default -> 0.0;
            };
        }
        return 0.0;
    }

    public Integer getInitialMargin(String symbol) {
        if (isInitialMarginZero) return 0;
        else {
            return switch (symbol) {
                case "XAUUSD" -> 3000;
                case "XAGUSD" -> 3000;
                case "RKGCNH" -> 3000;
                case "HKGHKD" -> 3000;
                default -> 0;
            };
        }
    }

    public String getStepSize() {
        return getStepSize(BaseTest.productEntity);
    }

    public String getStepSize(String entity) {
        // EIEHK lot stepper moves 0.01. EBL_MT5 moves 0.05.
        if (entity != null && (entity.equalsIgnoreCase("EIEHK") || entity.equalsIgnoreCase("EGM"))) {
            return "0.01";
        }
        return "0.05";
    }

    public String getConfirmationMarginRate(String entity, String symbol) {
        // EIEHK estimated and confirmation margin use the contract-value rate. XAUUSD is 2.7%. XAGUSD is 8%.
        if (entity != null && entity.equalsIgnoreCase("EIEHK")) {
            return eiehkInitialMarginRate(symbol);
        }
        return null;
    }

    // EIEHK initial margin is a percentage of contract value. XAUUSD is 2.7%. XAGUSD is 8%.
    // A zero-margin scenario returns 0.00. Symbols without a rate return null.
    public String calculateEiehkInitialMargin(String symbol, String contractValue) {
        if (isInitialMarginZero) {
            return "0.00";
        }
        String rate = eiehkInitialMarginRate(symbol);
        if (rate == null) {
            return null;
        }
        if (contractValue == null || contractValue.isBlank()) {
            throw new IllegalArgumentException("Contract value is required to calculate EIEHK initial margin for " + symbol);
        }
        // Same displayed rounding as AppInstrumentDetailsPage.roundDisplayedAmount.
        // Decimal HALF_UP turns 2099045.00 * 0.027 = 56674.215 into 56674.22.
        // The double product is just under that half-cent and displays 56674.21.
        double product = Double.parseDouble(contractValue.trim().replace(",", ""))
                * Double.parseDouble(rate);
        return new BigDecimal(product)
                .setScale(2, RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String eiehkInitialMarginRate(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return null;
        }
        return switch (symbol.trim().toUpperCase(Locale.ROOT)) {
            case "XAUUSD" -> "0.027";
            case "XAGUSD" -> "0.08";
            default -> null;
        };
    }

    public Integer getContractSize(String symbol){
        return switch (symbol) {
            case "XAUUSD" -> 100;
            case "XAGUSD" -> 5000;
            case "RKGCNH" -> 1000;
            case "HKGHKD" -> 100;
            default -> 0;
        };
    }

    public String getDefaultLotSize(String entity)
    {
        return switch (entity) {
            case "EBL_UAT" -> "1.0";
            default -> "0.10";
        };
    }

}
