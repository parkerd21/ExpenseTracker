package com.expenses;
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
      if (args == null || args.length < 1)
        throw new IllegalArgumentException("Invalid input. Please include a command.");
      String response = new ExpenseService(expenseRepository, Clock.systemDefaultZone()).execute(args);
      System.out.println(response);
    }
    catch(IllegalArgumentException e)
    {
      System.err.println(e.getLocalizedMessage());
    }
    catch (Exception e)
    {
      System.err.println("Error: Could not complete the command. Please check your input and try again.");
    }
    System.exit(0);
  }
}