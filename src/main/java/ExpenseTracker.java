
// to run from command line
public class ExpenseTracker 
{
  private static final String FILE_PATH = "src/main/resources/expenses.json";

  public static void main(String [] args) throws Exception
  {
    ExpenseRepository expenseRepository = new ExpenseRepository(FILE_PATH);
    String response = new ExpenseService(expenseRepository).execute(args);
    System.out.println(response);
    System.exit(0);
  }
}