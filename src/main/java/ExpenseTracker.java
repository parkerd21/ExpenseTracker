import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.function.Function;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.type.TypeReference;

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

  private static final String FILE_PATH = "src/main/resources/expenses.json";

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

    public static void addExpense(String[] args) throws Exception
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
      
      // read from file first to append since writing directly will not append
      List<Expense> fileData = readLinesFromFile(FILE_PATH);
      fileData.add(expense);

      writeLinesToFile(fileData, FILE_PATH);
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
      List<Expense> fileLineExpenses = readLinesFromFile(FILE_PATH);
      Map<String, Expense> expenseMap = fileLineExpenses.stream().collect(Collectors.toMap(Expense::getId, Function.identity()));

      Expense targetExpense = expenseMap.get(id);
      
      targetExpense.setDescription(description != null ? description : targetExpense.getDescription());
      targetExpense.setAmount(amount != null ? amount : targetExpense.getAmount());
      targetExpense.setDate(date != null ? date : targetExpense.getDate());

      writeLinesToFile(fileLineExpenses, FILE_PATH);
    }

    public static List<Expense> readLinesFromFile(String filePath) throws Exception
    {
      File file = new File(filePath);
      List<Expense> expenses = new ArrayList<>();
      ObjectMapper mapper = new ObjectMapper();
      
      if (file.exists() && file.length() > 0)
      {
        expenses = mapper.readValue(file, new TypeReference<List<Expense>>() {});
        // list = mapper.readValue(file, new TypeReference<List<Map<String, Object>>>(){}); TODO maybe have another method that does this one since we need a map of them anyway to update by id
      } 
      else
      {
        expenses = new ArrayList<>();
      }

      return expenses;
    }

    public static void writeLinesToFile(List<Expense> expenses, String filePath) 
    {
      ObjectMapper mapper = new ObjectMapper();
      mapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), expenses);
    }

}