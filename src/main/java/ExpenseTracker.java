import java.time.Clock;
// to run from command line
public class ExpenseTracker 
{
  private static final String FILE_PATH = "src/main/resources/expenses.json";

  public static void main(String [] args) throws Exception
  {
    ExpenseRepository expenseRepository = new ExpenseRepository(FILE_PATH);
    try 
    {
      String response = new ExpenseService(expenseRepository, Clock.systemDefaultZone()).execute(args);
      System.out.println(response);
    }
    catch (Exception e)
    {
      System.err.println("Error: Could not complete the command. Please check your input and try again.");
    }
    System.exit(0);
  }
}