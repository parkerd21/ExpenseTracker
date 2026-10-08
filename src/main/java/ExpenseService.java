import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class ExpenseService {
  
  enum EXPENSE_ACTION 
  {
    ADD, UPDATE, DELETE, LIST, SUMMARY
  }

  static final String DESCRIPTION = "--description";
  static final String AMOUNT = "--amount";
  static final String ID = "--id";
  static final String MONTH = "--month";
  static final String DATE = "--date";

  private final String filePath;

  public ExpenseService(String filePath)
  {
    this.filePath = filePath;
  }


  public void addExpense(String[] args) throws Exception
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
    Map<String, Expense> expenseMap = readLinesFromFileAsMap();
    expenseMap.put(expense.getId(), expense);

    writeLinesToFile(expenseMap);
  }

  public void updateExpense(String[] args) throws Exception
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

    Map<String, Expense> expenseMap = readLinesFromFileAsMap();

    Expense targetExpense = expenseMap.get(id);
    
    targetExpense.setDescription(description != null ? description : targetExpense.getDescription());
    targetExpense.setAmount(amount != null ? amount : targetExpense.getAmount());
    targetExpense.setDate(date != null ? date : targetExpense.getDate());

    writeLinesToFile(expenseMap);
  }

  public void deleteExpense(String[] args) throws Exception
  {
    String id = args[2];
    Map<String, Expense> expenseMap = readLinesFromFileAsMap();
    expenseMap.remove(id);
    writeLinesToFile(expenseMap);
  }

  public void listExpenses(String[] args) throws Exception
  {
    Map<String, Expense> expenseMap = readLinesFromFileAsMap();
    String format = "%-6s %-12s %-7s %s %n";
    System.out.printf(format, "ID", "Date", "Amount", "Description");
    for (Expense expense : expenseMap.values())
    {
      System.out.printf(format, expense.getId(), expense.getDate(), expense.getAmount(), expense.getDescription());
    }
  }

  public void showSummary(String[] args)
  {

    
  }

  public Map<String, Expense> readLinesFromFileAsMap() throws Exception
  {
    File file = new File(filePath);
    // List<Expense> expenses = new ArrayList<>();
    Map<String, Expense> expenses = new HashMap<>();
    ObjectMapper mapper = new ObjectMapper();
    
    if (file.exists() && file.length() > 0)
    {
      expenses = mapper.readValue(file, new TypeReference<Map<String, Expense>>(){});
    } 
    else
    {
      expenses = new HashMap<>();
    }

    return expenses;
  }

  public void writeLinesToFile(Map<String, Expense> expenses) 
  {
    ObjectMapper mapper = new ObjectMapper();
    mapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), expenses);
  }
}
