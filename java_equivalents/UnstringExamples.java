package java_equivalents;

import java_equivalents.CobolStringUtils.MutableInteger;
import java_equivalents.CobolStringUtils.UnstringResult;

/**
 * Java examples demonstrating UNSTRING verb equivalents.
 * This class mirrors all 6 examples from unstring/unstring.cbl
 * 
 * COBOL UNSTRING verb features demonstrated:
 * 1. Simple delimiter-based splitting
 * 2. Pointer tracking (WITH POINTER)
 * 3. Multiple destination fields
 * 4. Multiple delimiters with metadata (DELIMITER IN, COUNT IN, TALLYING IN)
 * 5. Multiple delimiters into multiple destinations
 * 6. Formatted number parsing
 * 
 * @author Migrated from COBOL examples
 * @see unstring/unstring.cbl
 */
public class UnstringExamples {

    public static void main(String[] args) {
        example1SimpleUnstring();
        example2UnstringMultipleTimesWithPointer();
        example3UnstringIntoExplicitFields();
        example4UnstringWithMultipleDelimiters();
        example5UnstringMultipleDelimitersMultipleDestinations();
        example6UnstringFormattedNumber();
    }

    /**
     * EXAMPLE 1: Simple UNSTRING
     * This is a simple example of unstringing a value into other variables.
     * 
     * COBOL equivalent (lines 49-64):
     * UNSTRING ws-source-str
     *     DELIMITED BY SPACE
     *     INTO ws-part-1 ws-part-2
     * END-UNSTRING
     */
    private static void example1SimpleUnstring() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 1 : SIMPLE UNSTRING");
        System.out.println();

        String sourceStr = "Hello World";
        System.out.println("SOURCE STRING: " + sourceStr);

        String[] parts = CobolStringUtils.unstring(sourceStr, " ");

        System.out.println("PART1: " + parts[0]);
        System.out.println("PART2: " + parts[1]);
    }

    /**
     * EXAMPLE 2: UNSTRING multiple times into same destination using pointer.
     * The pointer is a running current string position variable. At the start,
     * it's set to one (start of string) and then auto incremented by the unstring
     * command each time it is called. Its value is the position in the source
     * string where it "left off".
     * 
     * COBOL equivalent (lines 67-102):
     * MOVE 1 TO ws-pointer
     * PERFORM 2 TIMES
     *     UNSTRING ws-source-str DELIMITED BY ALL SPACES
     *         INTO ws-part-1
     *         WITH POINTER ws-pointer
     *         ON OVERFLOW
     *             DISPLAY "ERROR: OVERFLOW"
     *         NOT ON OVERFLOW
     *             DISPLAY "Successfully unstrung."
     *     END-UNSTRING
     * END-PERFORM
     */
    private static void example2UnstringMultipleTimesWithPointer() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 2 : UNSTRING MULTIPLE TIMES INTO SAME DEST.");
        System.out.println();

        String sourceStr = "Hello World";
        System.out.println("SOURCE STRING: " + sourceStr);

        MutableInteger pointer = new MutableInteger(1);

        for (int i = 0; i < 2; i++) {
            UnstringResult result = CobolStringUtils.unstringWithPointer(
                sourceStr, 
                new String[]{" "}, 
                pointer
            );

            if (result.isOverflow()) {
                System.out.println("ERROR: OVERFLOW");
            } else {
                System.out.println("Successfully unstrung.");
            }

            if (result.getParts().size() > 0) {
                System.out.println("PART VALUE: " + result.getParts().get(0));
            }
            System.out.println("POINTER: " + pointer.value);
        }
    }

    /**
     * EXAMPLE 3: UNSTRING into explicit fields.
     * This is similar to example 1 but only requires one call to unstring the
     * whole source string due to there being enough destination (into) variables
     * supplied. The pointer isn't used but is added to show that its position is
     * at the end of the source string length after the unstring is performed.
     * 
     * COBOL equivalent (lines 105-133):
     * MOVE 1 TO ws-pointer
     * UNSTRING ws-source-str DELIMITED BY ALL SPACES
     *     INTO ws-part-1 ws-part-2
     *     WITH POINTER ws-pointer
     *     ON OVERFLOW
     *         DISPLAY "ERROR: OVERFLOW"
     *     NOT ON OVERFLOW
     *         DISPLAY "Successfully unstrung."
     * END-UNSTRING
     */
    private static void example3UnstringIntoExplicitFields() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 3 : UNSTRING INTO EXPLICIT FIELDS");
        System.out.println();

        String sourceStr = "Hello World";
        System.out.println("SOURCE STRING: " + sourceStr);

        UnstringResult result = CobolStringUtils.unstringAdvanced(
            sourceStr,
            new String[]{" "},
            1,
            2
        );

        if (result.isOverflow()) {
            System.out.println("ERROR: OVERFLOW");
        } else {
            System.out.println("Successfully unstrung.");
        }

        if (result.getParts().size() >= 2) {
            System.out.println("PART1: " + result.getParts().get(0));
            System.out.println("PART2: " + result.getParts().get(1));
        }
        System.out.println("POINTER: " + result.getFinalPointer());
    }

    /**
     * EXAMPLE 4: UNSTRING with multiple delimiters.
     * This example uses a loop to unstring the source string into a single
     * variable. There are multiple delimiters specified that split the string up.
     * There are also some statistics/useful info added by adding delimiter in,
     * count in, and tallying in keywords.
     * 
     * COBOL equivalent (lines 136-172):
     * MOVE 1 TO ws-pointer
     * PERFORM UNTIL ws-pointer > FUNCTION LENGTH(ws-source-str)
     *     UNSTRING ws-source-str
     *         DELIMITED BY ALL "<" OR ">" OR "!" OR ws-delimiter
     *         INTO
     *             ws-single-dest-str
     *                 DELIMITER IN ws-single-delimiter
     *                 COUNT IN ws-single-char-count
     *         WITH POINTER ws-pointer
     *         TALLYING IN ws-single-fields-filled
     *     END-UNSTRING
     * END-PERFORM
     */
    private static void example4UnstringWithMultipleDelimiters() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 4 : UNSTRING WITH MULTIPLE DELIMITERS");
        System.out.println();

        String sourceStr = "A<B<CD>E%FG!HIJ|KL!MN>OP#QR!ST";
        System.out.println("SOURCE STRING: " + sourceStr);

        MutableInteger pointer = new MutableInteger(1);
        String[] delimiters = {"<", ">", "!", "|"};

        while (pointer.value <= sourceStr.length()) {
            UnstringResult result = CobolStringUtils.unstringWithPointer(
                sourceStr,
                delimiters,
                pointer
            );

            if (result.getParts().size() > 0) {
                System.out.println();
                System.out.println("VALUE: " + result.getParts().get(0));
                System.out.println("DELIMITER: " + result.getDelimiters().get(0));
                System.out.println("CHAR COUNT: " + result.getCharacterCounts().get(0));
                System.out.println("CURRENT POINTER: " + pointer.value);
                System.out.println("TOTAL FIELDS FILLED: " + result.getFieldsFilledCount());
                System.out.println("-------------------------------------------");
            } else {
                break;
            }
        }
    }

    /**
     * EXAMPLE 5: UNSTRING with multiple delimiters into multiple destinations.
     * This example is similar to example 4 except that the source string is
     * unstrung with multiple delimiters into multiple destination strings.
     * 
     * COBOL equivalent (lines 174-227):
     * UNSTRING ws-source-str
     *     DELIMITED BY
     *         ALL "<"
     *         OR ALL ">"
     *         OR "!"
     *         OR ws-delimiter
     *     INTO
     *         ws-multi-dest-str(1)
     *             DELIMITER IN ws-multi-delimiter(1)
     *             COUNT IN ws-multi-char-count(1)
     *         ws-multi-dest-str(2)
     *             DELIMITER IN ws-multi-delimiter(2)
     *             COUNT IN ws-multi-char-count(2)
     *         ...
     *     TALLYING IN ws-multi-fields-filled
     * END-UNSTRING
     */
    private static void example5UnstringMultipleDelimitersMultipleDestinations() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 5 : UNSTRING WITH MULTIPLE DELIMITERS INTO MULTIPLE DESTINATIONS");
        System.out.println();

        String sourceStr = "A<B<CD>EFG!HIJ|KLMN>O";
        System.out.println("SOURCE STRING: " + sourceStr);

        String[] delimiters = {"<", ">", "!", "|"};
        UnstringResult result = CobolStringUtils.unstringAdvanced(
            sourceStr,
            delimiters,
            1,
            6
        );

        for (int i = 0; i < result.getParts().size(); i++) {
            System.out.println();
            System.out.println("STRING NUMBER: " + (i + 1));
            System.out.println("VALUE: " + result.getParts().get(i));
            System.out.println("DELIMITER: " + result.getDelimiters().get(i));
            System.out.println("CHAR COUNT: " + result.getCharacterCounts().get(i));
            System.out.println("-------------------------------------------");
        }

        System.out.println("TOTALS: ");
        System.out.println("FIELDS FILLED: " + result.getFieldsFilledCount());
    }

    /**
     * EXAMPLE 6: UNSTRING formatted number.
     * This example uses UNSTRING to get parts of a formatted number.
     * 
     * COBOL equivalent (lines 231-253):
     * MOVE 123456.12 TO ws-source-num
     * UNSTRING ws-source-num(2:)  *> start at 2 to not include '$'
     *     DELIMITED BY ',' OR '.'
     *     INTO ws-dest-num(1)
     *          ws-dest-num(2)
     *          ws-dest-num(3)
     * END-UNSTRING
     */
    private static void example6UnstringFormattedNumber() {
        System.out.println();
        System.out.println("=================================================");
        System.out.println("EX 6 : UNSTRING FORMATTED NUMBER");
        System.out.println();

        String sourceNum = "$123,456.12";
        System.out.println("SOURCE VALUE: " + sourceNum);

        String[] parts = CobolStringUtils.unstringFormattedNumber(
            sourceNum,
            1,
            new String[]{",", "."}
        );

        for (int i = 0; i < parts.length; i++) {
            System.out.println("PART " + (i + 1) + ": " + parts[i]);
        }
        System.out.println();
    }
}
