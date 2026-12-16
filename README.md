# CookWise

**An Ingredient-First Personal Recipe Matching and Management System**

Course Project for **Object-Oriented Programming (SWEG3101)**  
Department of Software Engineering, Addis Ababa Science and Technology University (AASTU)  
Section D — Group G1

---

## Overview

CookWise is a Java command-line application that lets users manage a personal collection of recipes and discover what they can cook using the ingredients they currently have on hand. Instead of searching only by dish name, users provide available ingredients and CookWise normalizes ingredient names, compares them against saved recipes, ranks matches by ingredient coverage percentage, excludes recipes with no matched ingredient, and lists any missing ingredients.

Recipes are kept in a local UTF-8 CSV file (`recipes.csv`) that is loaded at startup and rewritten after every change. An optional Swing window in the separate `gui/` folder offers a read-only view over the same services; it is an extra beyond the documented command-line scope.

---

## Project Structure

```text
src/
└── cookwise/
    ├── app/
    │   └── Main.java                     # Application entry point (CLI, --demo)
    ├── model/
    │   ├── Recipe.java                   # Encapsulated recipe entity and validation
    │   └── MatchResult.java              # Match result model (coverage and missing items)
    ├── repository/
    │   ├── RecipeRepository.java         # Persistence interface (loadAll / saveAll)
    │   ├── FileRecipeRepository.java     # CSV-backed persistence (recipes.csv)
    │   ├── CsvCodec.java                 # CSV quoting/parsing and list encoding
    │   └── MemoryRepository.java         # In-memory double with starter recipes
    ├── service/
    │   ├── IngredientNormalizer.java     # Whitespace, case, and regular plural normalization
    │   ├── IngredientMatcher.java        # Coverage calculation, zero-match exclusion, ranking
    │   └── RecipeManager.java            # Recipe CRUD coordination
    └── ui/
        └── ConsoleUI.java                # Interactive CLI menu

gui/                                      # Optional, beyond documented CLI scope
└── cookwise/
    └── gui/
        ├── GuiMain.java                  # GUI entry point
        └── SwingUI.java                  # Read-only Swing window over the same services
```

---

## Current Milestone

* **Model:** `Recipe` with encapsulation, overloaded constructors (`this(...)`), `static` ID generation that stays collision-free after reloading saved recipes, `final` bounds, validated setters, `getDetails()`, and overridden `toString()`. `MatchResult` stores matched/total counts, missing ingredients, coverage percentage (`getCoverage()`), and sorts best-first via `Comparable` with alphabetical tie-breaks.
* **Repository Layer:** `RecipeRepository` interface; `FileRecipeRepository` implementing it with `recipes.csv` via `java.nio.file.Files` and buffered reader/writer, RFC-4180 style quoting for `,` `"` and line breaks, `;`-separated lists with `\;` escaping, and clean storage-error reporting; `MemoryRepository` as an in-memory double seeded with three starter recipes.
* **Service Layer:** `IngredientNormalizer` (trimming, collapsing whitespace, lowercasing, simple plural reduction, comma splitting); `IngredientMatcher` (coverage, missing items, exclusion of zero-coverage recipes, descending ranking); `RecipeManager` (CRUD coordination through the repository interface).
* **UI Layer:** `ConsoleUI` interactive menu (list, view, add, update, delete, ingredient matching, title search) and `SwingUI` read-only viewer/matcher in `gui/`.
* **Runner:** `Main` starts the CLI; `Main --demo` runs the non-interactive normalization demo; `GuiMain` starts the Swing window.

---

## Menu Options

```text
1) List all recipes
2) View recipe details
3) Add a recipe
4) Update a recipe
5) Delete a recipe
6) Match my ingredients
7) Search recipes by title
0) Exit
```

When matching, enter ingredients separated by commas (e.g. `eggs, tomatoes, onions`). Recipes are ranked by ingredient coverage percentage (matched required ingredients / total required ingredients × 100), recipes with no matched ingredient are excluded, ties are ordered alphabetically by title, and the missing ingredients are listed for each result. If nothing matches, a single message is shown instead of an empty list.

---

## Data Storage

* File: `recipes.csv` in the working directory (created on first run from the three starter recipes).
* Format: UTF-8, header row `id,title,ingredients,preparationTime,servings,steps`, one recipe per row. Title, ingredients and steps are quoted; a `"` inside a field is doubled. Ingredients and steps are separated by `;` (a literal `;` or `\` inside an item is escaped with `\`).
* A malformed record stops startup with a message naming the record number and field (e.g. `recipes.csv, record 2: servings must be a positive integer but was "0"`). The file is never modified when loading fails.

---

## Build & Run

From the project root:

**PowerShell (Windows):**
```powershell
javac --release 21 -d out (Get-ChildItem -Recurse -Filter *.java src, gui | ForEach-Object FullName)
java -cp out cookwise.app.Main
java -cp out cookwise.gui.GuiMain
```

**Bash (Linux/macOS):**
```bash
javac --release 21 -d out $(find src gui -name "*.java")
java -cp out cookwise.app.Main
java -cp out cookwise.gui.GuiMain
```

* CLI only: compile just `src` (`javac --release 21 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)`); `src` has no dependency on `gui`.
* Add `--demo` to the CLI command to run the non-interactive sample output instead of the menu.
* `GuiMain` opens a single window: recipes table, details pane, ingredient field with Match, results table, and Refresh.
