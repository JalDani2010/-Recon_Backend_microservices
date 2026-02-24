package com.tekion.recon.shared.util;

import java.util.regex.Pattern;

public class VinValidator {
    
    private static final Pattern VIN_PATTERN = Pattern.compile("^[A-HJ-NPR-Z0-9]{17}$");
    private static final String TRANSLITERATION = "0123456789.ABCDEFGH..JKLMN.P.R..STUVWXYZ";
    private static final int[] WEIGHTS = {8, 7, 6, 5, 4, 3, 2, 10, 0, 9, 8, 7, 6, 5, 4, 3, 2};
    
    /**
     * Validates a VIN (Vehicle Identification Number)
     * @param vin The VIN to validate
     * @return true if valid, false otherwise
     */
    public static boolean isValid(String vin) {
        if (vin == null || !VIN_PATTERN.matcher(vin).matches()) {
            return false;
        }
        
        return validateCheckDigit(vin);
    }
    
    /**
     * Validates the check digit (9th character) of a VIN
     */
    private static boolean validateCheckDigit(String vin) {
        int sum = 0;
        for (int i = 0; i < 17; i++) {
            char c = vin.charAt(i);
            int value = TRANSLITERATION.indexOf(c);
            if (value == -1) {
                return false;
            }
            sum += value * WEIGHTS[i];
        }
        
        int checkDigit = sum % 11;
        char expectedCheckChar = (checkDigit == 10) ? 'X' : (char) ('0' + checkDigit);
        
        return vin.charAt(8) == expectedCheckChar;
    }
    
    /**
     * Formats a VIN for display (adds dashes for readability)
     */
    public static String format(String vin) {
        if (vin == null || vin.length() != 17) {
            return vin;
        }
        return vin.substring(0, 3) + "-" + vin.substring(3, 9) + "-" + vin.substring(9);
    }
}

