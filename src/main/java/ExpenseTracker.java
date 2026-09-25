
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.nio.file.Files;
import java.util.List;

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
  static final String DATE = "--date";

  private static final String FILE_PATH = "src/main/resources/expenses.txt";

    public static void main(String [] args) throws Exception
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
          // update --id H4MOM --description "Pizza" --amount 15
          updateExpense(args);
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
      String description = "";
      String amount = "";
      LocalDate date = LocalDate.now();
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
          case DATE:
            date = LocalDate.parse(args[i+1]);
            break;
        }
      }

      Expense expense = new Expense(null, description, new BigDecimal(amount), date);
      writeLineToFile(expense.toString(), FILE_PATH);
    }

    public static void updateExpense(String[] args) throws Exception
    {
      String id = null;
      String description = null;
      String amountString = null;
      String dateString = null;

      BigDecimal amount = null;
      LocalDate date = null;

      for (int i = 1; i < args.length; i++)
      {
        switch(args[i])
        {
          case ID:
            id = args[i + 1];
            if (id == null || id.isBlank())
            {
              throw new IllegalArgumentException("Must provide the id of the expense you'd like to update");
            }
            break;
          case DESCRIPTION:
            description = args[i + 1];
            break;
          case AMOUNT:
            amountString = args[i + 1];
            if (amountString != null)
              amount = new BigDecimal(amountString);
            break;
          case DATE:
            dateString = args[i + 1];
            if (dateString != null)
              date = LocalDate.parse(dateString);
            break;
        }
      }
      // Expense updatedExpense = new Expense(description, amount, date);

      List<String> fileLines = readLinesFromFile(FILE_PATH);

      String targetLine = getLineById(id, fileLines);
      Expense existingExpense = Expense.fromLine(targetLine);
      
      existingExpense.setDescription(description != null ? description : existingExpense.getDescription());
      existingExpense.setAmount(amount != null ? amount : existingExpense.getAmount());
      existingExpense.setDate(date != null ? date : existingExpense.getDate());

      updateFileLine(fileLines, id, existingExpense.toString(), FILE_PATH);
    }

    public static String getLineById(String id, List<String> fileLines) throws Exception
    {
      for (String line : fileLines)
      {
        if (line.startsWith(id))
        {
          return line;
        }
      }
      throw new Exception("Could not find expense to update");
    }

    public static void updateFileLine(List<String> fileLines, String targetId, String newLine, String filePath) throws Exception
    {
      for (int i = 0; i < fileLines.size(); i++)
      {
        if (fileLines.get(i).startsWith(targetId))
        {
          fileLines.set(i, newLine);
        }
      }
      Files.write(Path.of(filePath), fileLines);
    }

    public static List<String> readLinesFromFile(String filePath) throws Exception
    {
      return Files.readAllLines(Path.of(filePath));
    }

    public static void writeLineToFile(String line, String filePath) 
    {
      File file = new File(filePath);
      try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) 
      {
        writer.write(line);
        writer.newLine();
      } catch (IOException e) 
      {
        e.printStackTrace();
      }
    }

}