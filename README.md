# CookWise

**An Ingredient-First Personal Recipe Matching and Management System**

Course Project for **Object-Oriented Programming (SWEG3101)**  
Department of Software Engineering, Addis Ababa Science and Technology University (AASTU)  
Section D — Group G1

---

## Overview

CookWise is a Java command-line application that lets users manage a personal collection of recipes and discover what they can cook using the ingredients they currently have on hand. Instead of searching only by dish name, users provide available ingredients and CookWise normalizes ingredient names, compares them against saved recipes, ranks matches by ingredient coverage percentage, and lists any missing ingredients.

---

## Project Structure

```text
src/
└── cookwise/
    ├── app/
    │   └── Main.java                 # Application entry point
    ├── model/
    │   ├── Recipe.java               # Encapsulated recipe entity and validation
    │   └── MatchResult.java          # Match result model (coverage and missing items)
    ├── repository/
    │   ├── RecipeRepository.java     # Persistence interface
    │   ├── BaseRepository.java       # Abstract base repository with shared helpers
    │   └── MemoryRepository.java     # In-memory recipe store with starter recipes
    ├── service/
    │   ├── IngredientCleaner.java    # Whitespace, case, and regular plural normalization
    │   ├── RecipeMatcher.java        # Coverage calculation and ranking
    │   └── RecipeManager.java        # Recipe CRUD coordination
    └── ui/
        └── ConsoleMenu.java          # Interactive CLI menu
```

---

## Current Milestone

* **Model:** `Recipe` with encapsulation, overloaded constructors (`this(...)`), `static` ID generation, `final` bounds, validated setters, `getDetails()`, and overridden `toString()`. `MatchResult` stores matched/total counts, missing ingredients, coverage percentage, and sorts best-first via `Comparable`.
* **Repository Layer:** `RecipeRepository` interface, `BaseRepository` abstract class (demonstrating `private`, package-private, `protected`, and `public` access modifiers), and `MemoryRepository` (`extends BaseRepository`, `super(...)`, seeded sample recipes).
* **Service Layer:** `IngredientCleaner` for trimming/collapsing whitespace, lowercasing, simple plural reduction, and comma-separated token splitting. `RecipeMatcher` for coverage calculation, missing-ingredient detection, and ranking. `RecipeManager` coordinating CRUD through the repository interface.
* **UI Layer:** `ConsoleMenu` interactive CLI (list, view, add, update, delete, ingredient matching, title search).
* **Runner:** `Main` starts the interactive menu; `Main --demo` runs the earlier ingredient-normalization demo.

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

When matching, enter ingredients separated by commas (e.g. `eggs, tomatoes, onions`). Recipes are ranked by ingredient coverage percentage and the missing ingredients are listed for each result.

---

## Build & Run

From the project root:

**PowerShell (Windows):**
```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object FullName)
java -cp out cookwise.app.Main
```

**Bash (Linux/macOS):**
```bash
javac -d out $(find src -name "*.java")
java -cp out cookwise.app.Main
```

Add `--demo` to the `java` command to run the non-interactive sample output instead of the menu.
