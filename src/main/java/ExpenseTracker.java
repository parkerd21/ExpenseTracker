
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

// to run from command line
public class ExpenseTracker 
{
  enum EXPENSE_ACTION 
  {
    ADD, UPDATE, DELETE, LIST, SUMMARY
  }

  static final String DESCRIPTION = "--description";
  static final String AMOUNT = "--amount";
  static final String ID = "--id";
  static final String MONTH = "--month";

  private static final String FILE_PATH = "src/main/resources/expenses.txt";

    public static void main(String [] args) 
    {
        for (String arg : args) 
        {
          System.out.print(arg + " ");
        }
        String action = args.length > 0 ? args[0] : "";
        EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(action.toUpperCase());

        switch (expenseAction) 
        {
          // add --description "Lunch" --amount 20
          case ADD:
              addExpense(args);
              break;
          case UPDATE:
            // update --id ABC12 --description "Pizza" --amount 15
              // updateExpense(args);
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

    public static void addExpense(String[] args) 
    {
      // pull this out into a method parseExpense or something
      String description = "";
      String amount = "";
      for(int i = 1; i < args.length; i++)
      {
        switch (args[i])
        {
          case DESCRIPTION:
            description = args[i + 1];
            break;
          case AMOUNT:
            amount = args[i + 1];
            break;
        }
      }

      Expense expense = new Expense(description, new BigDecimal(amount));
      writeToFile(expense, FILE_PATH);
    }

    public static void writeToFile(Expense expense, String filePath) 
    {
      String data = expense.getId() + " " + expense.getDate() + " \"" + expense.getDescription() + "\" " + expense.getAmount();
      File file = new File(filePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) 
        {
            writer.write(data);
            writer.newLine();
        } catch (IOException e) 
        {
            e.printStackTrace();
        }
    }

}