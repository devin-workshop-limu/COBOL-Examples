# COBOL Examples 
This is a collection of example and test COBOL programs I've written. I'm currently in the process of updating 
each folder with a README.md file and more comments so that the examples are easier to follow along with.

All program were written using [GnuCOBOL](https://gnucobol.sourceforge.io/) in Linux.

## Summary of Examples

This repository contains practical, runnable examples demonstrating core COBOL language features and modern integration capabilities. Each example is self-contained with its own README, expected output, and compilation instructions.

### String Processing Examples

#### 1. TRIM Function
**Location:** `trim/trim.cbl`

Demonstrates removing whitespace from strings using the `FUNCTION TRIM()` intrinsic function. Shows three modes:
- Removing both leading and trailing spaces (default)
- Removing leading spaces only
- Removing trailing spaces only

#### 2. UNSTRING Verb
**Location:** `unstring/unstring.cbl`

Shows how to parse delimited strings into multiple fields. Includes six progressive examples covering:
- Simple splitting with single delimiter
- Pointer management for sequential parsing
- Multiple delimiters
- Delimiter capture
- Character counting
- Parsing formatted numbers

### Program Structure Examples

#### 3. Sub-program Calling
**Location:** `sub_program/main_app.cbl`, `sub_program/sub.cbl`

Demonstrates modular code organization by calling sub-programs with parameter passing. Key concepts:
- Parameter passing BY REFERENCE (changes affect caller)
- Parameter passing BY CONTENT (changes don't affect caller)
- WORKING-STORAGE persistence between calls
- LOCAL-STORAGE reset behavior
- CANCEL statement for resetting sub-program state

#### 4. REDEFINES Clause
**Location:** `redifines/redefines.cbl`

Shows memory reinterpretation by viewing the same memory location with different data structures. Demonstrates:
- Polymorphic customer records (person vs. corporation)
- Type conversion between character and numeric formats
- Multiple views of the same memory

#### 5. Table Search
**Location:** `search/search.cbl`

Demonstrates both sequential search (`SEARCH`) and binary search (`SEARCH ALL`) on indexed table arrays:
- Binary search requires sorted data with ASCENDING/DESCENDING keys
- Sequential search works on unsorted data
- INDEXED BY clause for table navigation

### User Input/Output Examples

#### 6. ACCEPT Statement
**Location:** `accept/accept.cbl`

Shows various forms of reading user input including:
- Basic console input
- Timeout for automatic continuation
- Auto-skip after field is filled
- No-echo mode for sensitive input
- Uppercase conversion

**Location:** `accept/accept-secure.cbl`

Demonstrates the `SECURE` keyword for password entry with asterisk masking on screen (data stored in plain text in memory).

#### 7. ACCEPT FROM
**Location:** `accept/accept_from.cbl`

Demonstrates retrieving system data including:
- Command-line arguments (full string and individual arguments)
- Environment variables
- Date and time (various formats)
- Screen dimensions (rows and columns)
- Exception status codes

#### 8. Screen Size
**Location:** `screen_size/get_screen_size.cbl`

Shows two methods for getting terminal dimensions:
- `ACCEPT FROM LINES/COLUMNS` (triggers screen mode)
- `CBL_GET_SCR_SIZE` API (returns binary values)

### Database and Data Serialization Examples

#### 9. SQL Integration
**Location:** `sql/sql_example.cbl`

Demonstrates connecting to PostgreSQL databases using the esqlOC precompiler. Shows:
- Embedded SQL queries with `EXEC SQL` statements
- Variable-length string handling in WHERE clauses
- Cursor operations (DECLARE, OPEN, FETCH, CLOSE)
- Connection string configuration for ODBC
- Error handling with SQLCODE and SQLSTATE

**Supporting files:**
- `sql/create_test_db.sql` - Database schema and test data
- `sql/generated_sql_ex.cbl` - Example of precompiled output

#### 10. XML Generation
**Location:** `xml_generate/xml_generate.cbl`

Shows creating XML documents from COBOL records using the `XML GENERATE` command. Features:
- XML declaration generation
- Field renaming with `name of ... is ...` clause
- Attribute types with `type of ... is attribute`
- Whitespace suppression with `suppress when spaces`
- Requires GnuCOBOL compiled with `--with-xml2`

### Additional Examples

The repository also includes these additional examples:

- **JSON Generation** (`json_generate/json_generate.cbl`) - Creating JSON from COBOL records
- **Mouse Handling** (`mouse/mouse_example.cbl`) - Interactive mouse input and drawing
- **Command-line Arguments** (`read_command_args/`) - Parsing program arguments
- **Numeric Validation** (`is_numeric/`) - Testing numeric data patterns
- **COMP Data Types** (`comp_test/`) - Binary data type conversion
- **DISPLAY Statement** (`display_test/`) - Output formatting options
- **Performance Timing** (`display_timing/`) - Benchmarking operations
- **Merge and Sort** (`merge_sort/`) - File merge and sort operations
- **NUMVAL Function** (`numval_test/`) - Converting strings to numbers
- **Report Writer** (`report_writer/`) - Report generation with input data

### Compilation Notes

Most examples compile with the standard GnuCOBOL command:
```bash
cobc -x example.cbl
./example
```

Some examples require additional dependencies:
- **XML examples** require GnuCOBOL built with `--with-xml2`
- **JSON examples** require GnuCOBOL built with `--with-json`
- **SQL examples** require esqlOC precompiler, unixODBC, and PostgreSQL
- **Mouse examples** require ncurses/pdcurses library

Each example directory contains its own README with specific compilation instructions and expected output.    



