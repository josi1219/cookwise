package cookwise.gui;

import cookwise.repository.FileRecipeRepository;
import cookwise.repository.RecipeRepository;
import cookwise.service.RecipeManager;
import java.awt.GraphicsEnvironment;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class GuiMain {
    public static void main(String[] args) {
        RecipeRepository repository = new FileRecipeRepository(Path.of("recipes.csv"));
        RecipeManager manager;
        try {
            manager = new RecipeManager(repository);
        } catch (IllegalStateException e) {
            fail("Storage error: " + e.getMessage() + "\nFix the data file and start again; it has not been modified.");
            return;
        } catch (UncheckedIOException e) {
            fail("Storage error: " + e.getMessage());
            return;
        }
        SwingUtilities.invokeLater(() -> new SwingUI(manager).show());
    }

    private static void fail(String message) {
        System.err.println(message);
        if (!GraphicsEnvironment.isHeadless()) {
            JOptionPane.showMessageDialog(null, message, "CookWise", JOptionPane.ERROR_MESSAGE);
        }
        System.exit(1);
    }
}
