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
    │   ├── RecipeMatcher.java        # Coverage calculation and descending ranking
    │   └── RecipeManager.java        # Recipe collection CRUD and duplicate checks
    └── ui/
        └── ConsoleMenu.java          # Interactive CLI menu (View, Details, Search, Add)
```

---

## Current Milestone (~75% Implementation)

* **Model (`cookwise.model`):** `Recipe` and `MatchResult` with encapsulation, overloaded constructors (`this(...)`), `static` ID generation, `final` constants, validated setters, and overridden `toString()`.
* **Repository (`cookwise.repository`):** `RecipeRepository` interface, `BaseRepository` abstract class (demonstrating `private`, package-private, `protected`, and `public` access modifiers), and `MemoryRepository` (`extends BaseRepository`, `super(...)`, seeded sample recipes).
* **Service (`cookwise.service`):** `IngredientCleaner` (whitespace/case/plural normalization + overloaded `cleanAll`), `RecipeMatcher` (coverage calculation, missing-item extraction, descending ranking), and `RecipeManager` (add, lookup, update, delete, duplicate-title prevention via `RecipeRepository`).
* **UI & App (`cookwise.ui`, `cookwise.app`):** `ConsoleMenu` with working View All, View Details, Search by Available Ingredients, and Add Recipe flows (`Update`, `Delete`, and Exception Handling reserved for the remaining ~25%), wired from `Main`.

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
