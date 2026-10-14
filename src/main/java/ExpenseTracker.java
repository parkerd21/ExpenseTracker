
// to run from command line
public class ExpenseTracker 
{
  private static final String FILE_PATH = "src/main/resources/expenses.json";

  public static void main(String [] args) throws Exception
  {
    ExpenseRepository expenseRepository = new ExpenseRepository(FILE_PATH);
    new ExpenseService(expenseRepository).execute(args);
    System.exit(0);
  }
}