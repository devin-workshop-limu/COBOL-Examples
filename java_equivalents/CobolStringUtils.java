package java_equivalents;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Java equivalents for COBOL string processing functions (TRIM and UNSTRING).
 * 
 * This class provides Java implementations of COBOL's TRIM function and UNSTRING verb,
 * covering all the features demonstrated in the COBOL-Examples repository.
 * 
 * @author Migrated from COBOL examples by Devin
 * @see trim/trim.cbl
 * @see unstring/unstring.cbl
 */
public class CobolStringUtils {

    /**
     * TRIM function - removes both leading and trailing whitespace.
     * Equivalent to COBOL: FUNCTION TRIM(variable)
     * 
     * @param input the string to trim
     * @return string with leading and trailing whitespace removed
     */
    public static String trim(String input) {
        if (input == null) {
            return null;
        }
        return input.strip();
    }

    /**
     * TRIM LEADING function - removes only leading whitespace.
     * Equivalent to COBOL: FUNCTION TRIM(variable LEADING)
     * 
     * @param input the string to trim
     * @return string with leading whitespace removed
     */
    public static String trimLeading(String input) {
        if (input == null) {
            return null;
        }
        return input.stripLeading();
    }

    /**
     * TRIM TRAILING function - removes only trailing whitespace.
     * Equivalent to COBOL: FUNCTION TRIM(variable TRAILING)
     * 
     * @param input the string to trim
     * @return string with trailing whitespace removed
     */
    public static String trimTrailing(String input) {
        if (input == null) {
            return null;
        }
        return input.stripTrailing();
    }

    /**
     * Result class for UNSTRING operations that captures all the metadata
     * that COBOL's UNSTRING provides (delimiter, character count, etc.)
     */
    public static class UnstringResult {
        private List<String> parts;
        private List<String> delimiters;
        private List<Integer> characterCounts;
        private int fieldsFilledCount;
        private int finalPointer;
        private boolean overflow;

        public UnstringResult() {
            this.parts = new ArrayList<>();
            this.delimiters = new ArrayList<>();
            this.characterCounts = new ArrayList<>();
            this.fieldsFilledCount = 0;
            this.finalPointer = 0;
            this.overflow = false;
        }

        public List<String> getParts() {
            return parts;
        }

        public List<String> getDelimiters() {
            return delimiters;
        }

        public List<Integer> getCharacterCounts() {
            return characterCounts;
        }

        public int getFieldsFilledCount() {
            return fieldsFilledCount;
        }

        public int getFinalPointer() {
            return finalPointer;
        }

        public boolean isOverflow() {
            return overflow;
        }

        void addPart(String part, String delimiter, int charCount) {
            this.parts.add(part);
            this.delimiters.add(delimiter);
            this.characterCounts.add(charCount);
            this.fieldsFilledCount++;
        }

        void setFinalPointer(int pointer) {
            this.finalPointer = pointer;
        }

        void setOverflow(boolean overflow) {
            this.overflow = overflow;
        }
    }

    /**
     * Basic UNSTRING - splits a string by a single delimiter.
     * Equivalent to COBOL: UNSTRING source DELIMITED BY delimiter INTO dest1 dest2 ...
     * 
     * @param source the source string to split
     * @param delimiter the delimiter to split by
     * @return array of split parts
     */
    public static String[] unstring(String source, String delimiter) {
        if (source == null || source.isEmpty()) {
            return new String[0];
        }
        return source.split(Pattern.quote(delimiter));
    }

    /**
     * UNSTRING with multiple delimiters - splits a string by any of the provided delimiters.
     * Equivalent to COBOL: UNSTRING source DELIMITED BY delim1 OR delim2 OR ... INTO dest1 dest2 ...
     * 
     * @param source the source string to split
     * @param delimiters array of delimiters to split by
     * @return array of split parts
     */
    public static String[] unstring(String source, String[] delimiters) {
        if (source == null || source.isEmpty()) {
            return new String[0];
        }
        
        StringBuilder regexPattern = new StringBuilder();
        regexPattern.append("[");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("]");
        
        return source.split(regexPattern.toString());
    }

    /**
     * Advanced UNSTRING with full metadata capture.
     * This method provides all the features of COBOL's UNSTRING including:
     * - Pointer tracking (WITH POINTER)
     * - Delimiter capture (DELIMITER IN)
     * - Character count (COUNT IN)
     * - Fields filled count (TALLYING IN)
     * - Overflow detection (ON OVERFLOW)
     * 
     * Equivalent to COBOL:
     * UNSTRING source
     *     DELIMITED BY delim1 OR delim2 OR ...
     *     INTO dest1 DELIMITER IN delim-var1 COUNT IN count-var1
     *          dest2 DELIMITER IN delim-var2 COUNT IN count-var2
     *     WITH POINTER pointer-var
     *     TALLYING IN tally-var
     *     ON OVERFLOW ...
     * 
     * @param source the source string to split
     * @param delimiters array of delimiters to split by
     * @param startPointer starting position (1-based, like COBOL)
     * @param maxFields maximum number of fields to extract (for overflow detection)
     * @return UnstringResult containing all parts and metadata
     */
    public static UnstringResult unstringAdvanced(String source, String[] delimiters, 
                                                   int startPointer, int maxFields) {
        UnstringResult result = new UnstringResult();
        
        if (source == null || source.isEmpty()) {
            result.setFinalPointer(startPointer);
            return result;
        }
        
        int currentPos = startPointer - 1;
        
        if (currentPos < 0 || currentPos >= source.length()) {
            result.setFinalPointer(startPointer);
            return result;
        }
        
        StringBuilder regexPattern = new StringBuilder();
        regexPattern.append("([^");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("]+)");
        regexPattern.append("([");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("])?");
        
        Pattern pattern = Pattern.compile(regexPattern.toString());
        Matcher matcher = pattern.matcher(source.substring(currentPos));
        
        int fieldsExtracted = 0;
        while (matcher.find() && fieldsExtracted < maxFields) {
            String value = matcher.group(1);
            String delimiter = matcher.group(2);
            
            if (value != null && !value.isEmpty()) {
                result.addPart(value, delimiter != null ? delimiter : "", value.length());
                fieldsExtracted++;
            }
        }
        
        if (matcher.hitEnd()) {
            result.setFinalPointer(source.length() + 1);
        } else {
            result.setFinalPointer(currentPos + matcher.end() + 1);
        }
        
        if (fieldsExtracted >= maxFields && !matcher.hitEnd()) {
            result.setOverflow(true);
        }
        
        return result;
    }

    /**
     * UNSTRING with pointer tracking - extracts one field at a time from a source string.
     * This is useful for iterative parsing where you want to extract fields one by one.
     * 
     * Equivalent to COBOL:
     * UNSTRING source
     *     DELIMITED BY delimiter
     *     INTO dest
     *     WITH POINTER pointer-var
     * 
     * @param source the source string to parse
     * @param delimiters array of delimiters
     * @param pointer current position in the string (1-based, will be updated)
     * @return UnstringResult with a single part extracted
     */
    public static UnstringResult unstringWithPointer(String source, String[] delimiters, 
                                                      MutableInteger pointer) {
        UnstringResult result = new UnstringResult();
        
        if (source == null || source.isEmpty() || pointer.value > source.length()) {
            result.setFinalPointer(pointer.value);
            return result;
        }
        
        int currentPos = pointer.value - 1;
        
        StringBuilder regexPattern = new StringBuilder();
        regexPattern.append("([^");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("]+)");
        regexPattern.append("([");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("])?");
        
        Pattern pattern = Pattern.compile(regexPattern.toString());
        Matcher matcher = pattern.matcher(source.substring(currentPos));
        
        if (matcher.find()) {
            String value = matcher.group(1);
            String delimiter = matcher.group(2);
            
            if (value != null && !value.isEmpty()) {
                result.addPart(value, delimiter != null ? delimiter : "", value.length());
            }
            
            int newPointer = currentPos + matcher.end() + 1;
            pointer.value = newPointer;
            result.setFinalPointer(newPointer);
        } else {
            pointer.value = source.length() + 1;
            result.setFinalPointer(source.length() + 1);
        }
        
        return result;
    }

    /**
     * Helper class for mutable integer (to simulate COBOL's pointer variable behavior).
     * In COBOL, the pointer variable is passed by reference and updated by UNSTRING.
     */
    public static class MutableInteger {
        public int value;
        
        public MutableInteger(int value) {
            this.value = value;
        }
    }

    /**
     * UNSTRING for formatted numbers - parses a formatted number string.
     * Equivalent to COBOL example 6 in unstring.cbl (lines 242-247).
     * 
     * @param formattedNumber the formatted number string (e.g., "$123,456.12")
     * @param skipPrefix number of characters to skip at the beginning
     * @param delimiters array of delimiters to split by
     * @return array of number parts
     */
    public static String[] unstringFormattedNumber(String formattedNumber, int skipPrefix, 
                                                    String[] delimiters) {
        if (formattedNumber == null || formattedNumber.length() <= skipPrefix) {
            return new String[0];
        }
        
        String numberPart = formattedNumber.substring(skipPrefix);
        
        StringBuilder regexPattern = new StringBuilder();
        regexPattern.append("[");
        for (String delimiter : delimiters) {
            regexPattern.append(Pattern.quote(delimiter));
        }
        regexPattern.append("]");
        
        return numberPart.split(regexPattern.toString());
    }
}
