# Java Equivalents for COBOL String Processing Functions

This directory contains Java implementations of COBOL string processing functions (TRIM and UNSTRING) from the COBOL-Examples repository.

## Overview

The Java classes in this directory provide equivalent functionality to COBOL's:
- **TRIM function** - String trimming operations (leading, trailing, or both)
- **UNSTRING verb** - String parsing and splitting with advanced features

## Files

### CobolStringUtils.java
Core utility class providing static methods for COBOL-equivalent string operations:

#### TRIM Functions
- `trim(String)` - Removes both leading and trailing whitespace (COBOL: `FUNCTION TRIM(variable)`)
- `trimLeading(String)` - Removes only leading whitespace (COBOL: `FUNCTION TRIM(variable LEADING)`)
- `trimTrailing(String)` - Removes only trailing whitespace (COBOL: `FUNCTION TRIM(variable TRAILING)`)

#### UNSTRING Functions
- `unstring(String, String)` - Basic string splitting by single delimiter
- `unstring(String, String[])` - String splitting by multiple delimiters
- `unstringAdvanced(...)` - Full-featured parsing with metadata capture
- `unstringWithPointer(...)` - Iterative parsing with position tracking
- `unstringFormattedNumber(...)` - Formatted number parsing

#### Helper Classes
- `UnstringResult` - Captures all metadata from UNSTRING operations:
  - Parts extracted
  - Delimiters found
  - Character counts
  - Fields filled count
  - Final pointer position
  - Overflow status
- `MutableInteger` - Simulates COBOL's pass-by-reference pointer behavior

### TrimExamples.java
Demonstrates all TRIM function equivalents, mirroring the examples from `trim/trim.cbl`:
- Basic trimming operations with visual markers
- Assignment patterns (COBOL MOVE equivalent)
- String literal trimming
- Comparison of Java's `trim()` vs `strip()` methods

### UnstringExamples.java
Demonstrates all UNSTRING verb equivalents, mirroring all 6 examples from `unstring/unstring.cbl`:
1. Simple delimiter-based splitting
2. Iterative parsing with pointer tracking
3. Explicit field extraction with overflow detection
4. Multiple delimiters with full metadata capture
5. Multiple delimiters into multiple destinations
6. Formatted number parsing

## COBOL to Java Migration Guide

### TRIM Function Migration

| COBOL | Java Equivalent |
|-------|----------------|
| `FUNCTION TRIM(variable)` | `CobolStringUtils.trim(variable)` or `variable.strip()` |
| `FUNCTION TRIM(variable LEADING)` | `CobolStringUtils.trimLeading(variable)` or `variable.stripLeading()` |
| `FUNCTION TRIM(variable TRAILING)` | `CobolStringUtils.trimTrailing(variable)` or `variable.stripTrailing()` |
| `MOVE FUNCTION TRIM(var) TO dest` | `dest = CobolStringUtils.trim(var);` |

**Note:** Java 11+ provides `strip()`, `stripLeading()`, and `stripTrailing()` methods that handle Unicode whitespace better than the legacy `trim()` method. The `CobolStringUtils` class uses these modern methods.

### UNSTRING Verb Migration

#### Basic Splitting
```cobol
UNSTRING source-str
    DELIMITED BY SPACE
    INTO part1 part2
END-UNSTRING
```
```java
String[] parts = CobolStringUtils.unstring(sourceStr, " ");
String part1 = parts[0];
String part2 = parts[1];
```

#### Multiple Delimiters
```cobol
UNSTRING source-str
    DELIMITED BY "<" OR ">" OR "!"
    INTO part1 part2
END-UNSTRING
```
```java
String[] parts = CobolStringUtils.unstring(sourceStr, new String[]{"<", ">", "!"});
```

#### With Pointer Tracking
```cobol
MOVE 1 TO ws-pointer
UNSTRING source-str
    DELIMITED BY SPACE
    INTO part1
    WITH POINTER ws-pointer
END-UNSTRING
```
```java
MutableInteger pointer = new MutableInteger(1);
UnstringResult result = CobolStringUtils.unstringWithPointer(
    sourceStr, 
    new String[]{" "}, 
    pointer
);
String part1 = result.getParts().get(0);
```

#### With Full Metadata
```cobol
UNSTRING source-str
    DELIMITED BY "<" OR ">"
    INTO dest-str
        DELIMITER IN delim-var
        COUNT IN count-var
    WITH POINTER pointer-var
    TALLYING IN tally-var
    ON OVERFLOW
        DISPLAY "ERROR: OVERFLOW"
END-UNSTRING
```
```java
UnstringResult result = CobolStringUtils.unstringAdvanced(
    sourceStr,
    new String[]{"<", ">"},
    startPointer,
    maxFields
);

for (int i = 0; i < result.getParts().size(); i++) {
    String value = result.getParts().get(i);
    String delimiter = result.getDelimiters().get(i);
    int charCount = result.getCharacterCounts().get(i);
}

int fieldsFilledCount = result.getFieldsFilledCount();
int finalPointer = result.getFinalPointer();
boolean overflow = result.isOverflow();
```

#### Formatted Number Parsing
```cobol
UNSTRING ws-source-num(2:)  *> skip first character
    DELIMITED BY ',' OR '.'
    INTO num1 num2 num3
END-UNSTRING
```
```java
String[] parts = CobolStringUtils.unstringFormattedNumber(
    sourceNum,
    1,  // skip 1 character
    new String[]{",", "."}
);
```

## Compiling and Running

### Compile All Files
```bash
cd /home/ubuntu/repos/COBOL-Examples
javac java_equivalents/*.java
```

### Run TRIM Examples
```bash
java java_equivalents.TrimExamples
```

### Run UNSTRING Examples
```bash
java java_equivalents.UnstringExamples
```

## Key Differences Between COBOL and Java

### String Handling
- **COBOL**: Fixed-length strings with space padding
- **Java**: Variable-length strings without automatic padding

### Array Indexing
- **COBOL**: 1-based indexing (arrays start at 1)
- **Java**: 0-based indexing (arrays start at 0)

### Pointer Behavior
- **COBOL**: Pointers are passed by reference and automatically updated
- **Java**: Use `MutableInteger` wrapper class to simulate pass-by-reference behavior

### Overflow Handling
- **COBOL**: `ON OVERFLOW` clause for explicit overflow handling
- **Java**: Check `isOverflow()` method on `UnstringResult`

### Delimiter Matching
- **COBOL**: `ALL` keyword matches consecutive delimiters as one
- **Java**: Standard regex splitting behavior (consecutive delimiters create empty strings)

## Production Considerations

For production code, consider using Apache Commons Lang's `StringUtils` class, which provides:
- Null-safe string operations
- Additional string manipulation utilities
- Well-tested, widely-used library

Example:
```java
import org.apache.commons.lang3.StringUtils;

String trimmed = StringUtils.trim(input);
String[] parts = StringUtils.split(input, ",");
```

## References

- Original COBOL TRIM examples: `trim/trim.cbl`
- Original COBOL UNSTRING examples: `unstring/unstring.cbl`
- COBOL TRIM documentation: `trim/README.md`
- COBOL UNSTRING documentation: `unstring/README.md`
- SQL usage examples: `sql/sql_example.cbl` (lines 334-336)

## Author

Migrated from COBOL examples by Devin
Original COBOL examples by Erik Eriksen
