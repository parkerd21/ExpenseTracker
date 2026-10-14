import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class ExpenseService 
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

  private final ExpenseRepository expenseRepository;

  public ExpenseService(ExpenseRepository expenseRepository)
  {
    this.expenseRepository = expenseRepository;
  }

  public void execute(String[] args) throws Exception
  {
    for (String arg : args) 
    {
      System.out.print(arg + " ");
    }
    System.out.println();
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
        // delete --id 1234
        deleteExpense(args);
        break;
      case LIST:
        listExpenses(args);
        break;
      case SUMMARY:
        showSummary(args);
        break;
    }
  }

  void addExpense(String[] args) throws Exception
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
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    expenseMap.put(expense.getId(), expense);

    expenseRepository.writeLinesToFile(expenseMap);
  }

  void updateExpense(String[] args) throws Exception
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

    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();

    Expense targetExpense = expenseMap.get(id);
    
    targetExpense.setDescription(description != null ? description : targetExpense.getDescription());
    targetExpense.setAmount(amount != null ? amount : targetExpense.getAmount());
    targetExpense.setDate(date != null ? date : targetExpense.getDate());

    expenseRepository.writeLinesToFile(expenseMap);
  }

  void deleteExpense(String[] args) throws Exception
  {
    String id = args[2];
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    expenseMap.remove(id);
    expenseRepository.writeLinesToFile(expenseMap);
  }

  void listExpenses(String[] args) throws Exception
  {
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    String format = "%-6s %-12s %-7s %s %n";
    System.out.printf(format, "ID", "Date", "Amount", "Description");
    for (Expense expense : expenseMap.values())
    {
      System.out.printf(format, expense.getId(), expense.getDate(), expense.getAmount(), expense.getDescription());
    }
  }

  void showSummary(String[] args)
  {

    
  }
}
