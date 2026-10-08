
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
      System.out.println();
      String action = args.length > 0 ? args[0] : "";
      EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(action.toUpperCase());

      ExpenseService expenseService = new ExpenseService(FILE_PATH);

      switch (expenseAction) 
      {
        // add --description "Lunch" --amount 20
        case ADD:
          expenseService.addExpense(args);
          break;
        case UPDATE:
          // update --id H4MOM --description "Pizza" --amount 15
          expenseService.updateExpense(args);
          break;
        case DELETE:
          // delete --id 1234
          expenseService.deleteExpense(args);
          break;
        case LIST:
          expenseService.listExpenses(args);
          break;
        case SUMMARY:
          expenseService.showSummary(args);
          break;
      }
    }
}