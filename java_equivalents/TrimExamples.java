package java_equivalents;

/**
 * Java examples demonstrating TRIM function equivalents.
 * This class mirrors the examples from trim/trim.cbl
 * 
 * COBOL TRIM function has three modes:
 * 1. FUNCTION TRIM(variable) - removes both leading and trailing spaces
 * 2. FUNCTION TRIM(variable LEADING) - removes only leading spaces
 * 3. FUNCTION TRIM(variable TRAILING) - removes only trailing spaces
 * 
 * @author Migrated from COBOL examples
 * @see trim/trim.cbl
 */
public class TrimExamples {

    public static void main(String[] args) {
        String testString1 = "    hello world       ";
        String testString2;

        System.out.println("=================================================");
        System.out.println("TRIM FUNCTION EXAMPLES");
        System.out.println("=================================================");
        System.out.println();

        System.out.println("Original string with markers:");
        System.out.println("--" + testString1 + "--");
        System.out.println();

        System.out.println("TRIM (both leading and trailing):");
        System.out.println("--" + CobolStringUtils.trim(testString1) + "--");
        System.out.println();

        System.out.println("TRIM LEADING (leading only):");
        System.out.println("--" + CobolStringUtils.trimLeading(testString1) + "--");
        System.out.println();

        System.out.println("TRIM TRAILING (trailing only):");
        System.out.println("--" + CobolStringUtils.trimTrailing(testString1) + "--");
        System.out.println();

        System.out.println("=================================================");
        System.out.println("MOVE EXAMPLES (Assignment)");
        System.out.println("=================================================");
        System.out.println();

        testString2 = "******************************";
        System.out.println("Initial value: " + testString2);
        testString2 = testString1;
        System.out.println("After direct assignment: " + testString2);
        System.out.println();

        testString2 = "******************************";
        System.out.println("Initial value: " + testString2);
        testString2 = CobolStringUtils.trim(testString1);
        System.out.println("After TRIM assignment: " + testString2);
        System.out.println();

        testString2 = "******************************";
        System.out.println("Initial value: " + testString2);
        testString2 = CobolStringUtils.trimLeading(testString1);
        System.out.println("After TRIM LEADING assignment: " + testString2);
        System.out.println();

        testString2 = "******************************";
        System.out.println("Initial value: " + testString2);
        testString2 = CobolStringUtils.trimTrailing(testString1);
        System.out.println("After TRIM TRAILING assignment: " + testString2);
        System.out.println();

        System.out.println("=================================================");
        System.out.println("STRING LITERAL EXAMPLES");
        System.out.println("=================================================");
        System.out.println();

        String stringLiteral = "    String literal    ";
        System.out.println("Original literal:");
        System.out.println("--" + stringLiteral + "--");
        System.out.println();

        System.out.println("TRIM (both):");
        System.out.println("--" + CobolStringUtils.trim("   String literal    ") + "--");
        System.out.println();

        System.out.println("TRIM LEADING:");
        System.out.println("--" + CobolStringUtils.trimLeading("     String literal   ") + "--");
        System.out.println();

        System.out.println("TRIM TRAILING:");
        System.out.println("--" + CobolStringUtils.trimTrailing("   String literal    ") + "--");
        System.out.println();

        System.out.println("=================================================");
        System.out.println("COMPARISON: Java trim() vs strip() (Java 11+)");
        System.out.println("=================================================");
        System.out.println();
        
        String unicodeSpaces = "\u2000\u2001hello\u2002\u2003";
        System.out.println("String with Unicode spaces: [" + unicodeSpaces + "]");
        System.out.println("Using trim() (legacy): [" + unicodeSpaces.trim() + "]");
        System.out.println("Using strip() (Java 11+): [" + unicodeSpaces.strip() + "]");
        System.out.println();
        System.out.println("Note: strip() handles Unicode whitespace better than trim()");
        System.out.println("CobolStringUtils uses strip() for better Unicode support");
    }
}
