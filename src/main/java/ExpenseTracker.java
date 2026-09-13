
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;

// to run from command line
public class ExpenseTracker 
{
  enum EXPENSE_ACTION 
  {
    ADD, UPDATE, DELETE, LIST, SUMMARY
  }

  enum OPTIONS 
  {
    DESCRIPTION, AMOUNT, ID, MONTH
  }

  private static final String FILE_PATH = "src/main/resources/expenses.txt";

    public static void main(String [] args) 
    {
      // System.out.println("Hello World!!");

        for (String arg : args) 
        {
          System.out.println(arg);
        }
        String action = args.length > 0 ? args[0] : "";
        EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(action.toUpperCase());

        switch (expenseAction) 
        {
          case ADD:
              // Handle ADD action
              handleAddAction(args);
              break;
          case UPDATE:
              // Handle UPDATE action
              break;
          case DELETE:
              // Handle DELETE action
              break;
          case LIST:
              // Handle LIST action
              break;
          case SUMMARY:
              // Handle SUMMARY action
              break;
        }
    }

    private static void handleAddAction(String[] args) 
    {
      // Implement logic to add an expense
      boolean hasDescription = args[1].equalsIgnoreCase("--description");
      String description = hasDescription ? args[2] : "";

      boolean hasAmount = args[3].equalsIgnoreCase("--amount");
      String amount = hasAmount ? args[4] : "";

      String id;
      writeToFile("\"" + description + "\" " + amount, FILE_PATH);


    }

    private static void writeToFile(String data, String filePath) {
      File file = new File(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            writer.write(data);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}