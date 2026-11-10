# Use cases

This document describes the uses cases of the spreadsheets application.
The use cases are also displayed on the [use cases](use-cases.png) diagram.

| #    | Actor  | Action                     | Description                                                                      |
|------|--------|----------------------------|----------------------------------------------------------------------------------|
| UC1  | User   | Create spreadsheet         | Creates an empty spreadsheet with cells arranged in rows and columns.            |
| UC2  | User   | Set cell content           | Sets a cell (e.g. A1) as a number, text, or formula.                             |
| UC3  | User   | Show cell value            | Asks for the value or the string of a given cell.                                |
| UC4  | User   | Show spreadsheet           | Displays the contents and computed values of the cells.                          |
| UC5  | User   | Save spreadsheet           | Stores the spreadsheet in a file using the S2V format.                           |
| UC6  | User   | Load spreadsheet           | Loads an S2V file; the program builds the spreadsheet and recomputes all values. |
| UC7  | System | Show error message         | Informs the user of any problem through a console message.                       |
| UC8  | System | Compute formula            | Computes the value of a formula, including references to other cells.            |
| UC9  | System | Detect invalid formula     | Reports a syntax error in a formula and rejects it.                              |
| UC10 | System | Detect circular dependency | Detects circular references between cells and prevents the operation.            |
| UC11 | System | Update dependent cells     | After a cell changes, recomputes only the cells that depend on it.               |

## Relations

1. UC2 (set cell content) includes UC9 (detect invalid formula) and UC10 (detect circular dependency) as those actions
   have to be done by the system when the user updates a cell's value.
2. UC9 and UC10 extend UC7 (show error message) to notify the user about the problem.
3. UC2 also includes UC11 (update dependent cells) as the values must be recalculated in other cells.
4. UC6 (load spreadsheet), as well as UC2 and UC11 include UC8 (compute formula), as the cell values must be set
   (computed) when the spreadsheet
   is loaded from a file.
