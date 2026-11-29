package com.expenses;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

import com.expenses.Expense.EXPENSE_ACTION;

import java.time.Clock;

public class ExpenseService 
{
  static final String DESCRIPTION = "--description";
  static final String AMOUNT = "--amount";
  static final String ID = "--id";
  static final String MONTH = "--month";
  static final String DATE = "--date";

  private final Clock clock;
  private final ExpenseRepository expenseRepository;

  public ExpenseService(ExpenseRepository expenseRepository, Clock clock)
  {
    this.expenseRepository = expenseRepository;
    this.clock = clock;
  }

  public String execute(String[] args) throws Exception
  {
    for (String arg : args) 
    {
      System.out.print(arg + " ");
    }
    System.out.println();
    String action = args.length > 0 ? args[0] : "";
    EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(action.toUpperCase());

    String response = "Command not recognized. Please check entry and try again";

    switch (expenseAction) 
    {
      // add --description "Lunch" --amount 20
      case ADD:
        Expense expense = addExpense(args);
        return "expense added: " + expense.toString();
      case UPDATE:
        // update --id H4MOM --description "Pizza" --amount 15
        expense = updateExpense(args);
        return "expense updated: " + expense.toString();
      case DELETE:
        // delete --id 1234
        expense = deleteExpense(args);
        return "expense deleted: " + expense.toString();
      case LIST:
        listExpenses();
        return "List shown successfully";
      case SUMMARY:
        return getSummary(args);
    }

    return response;
  }

  Expense addExpense(String[] args) throws Exception
  {
    String description = "";
    String amount = null;
    LocalDate date = LocalDate.now(clock);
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
    return expense;
  }

  Expense updateExpense(String[] args) throws Exception
  {
    Objects.requireNonNull(args, "args cannot be null");
    if (args.length < 2)
      throw new IllegalArgumentException("args cannot be empty");
    EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(args[0].toUpperCase());
    if (!expenseAction.equals(EXPENSE_ACTION.UPDATE))
      throw new IllegalArgumentException("invalid arguments for update");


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

    if (id == null || id.isBlank())
      throw new IllegalArgumentException("Must provide the id of the expense you'd like to update");

    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();

    Expense targetExpense = expenseMap.get(id);

    if (targetExpense == null)
      throw new NoSuchElementException("No expense found with ID: " + id);
    
    targetExpense.setDescription(description != null ? description : targetExpense.getDescription());
    targetExpense.setAmount(amount != null ? amount : targetExpense.getAmount());
    targetExpense.setDate(date != null ? date : targetExpense.getDate());

    expenseRepository.writeLinesToFile(expenseMap);
    return targetExpense;
  }

  Expense deleteExpense(String[] args) throws Exception
  {
    Objects.requireNonNull(args, "args cannot be null");
    if (args.length < 2)
      throw new IllegalArgumentException("delete command is missing arguments");

    EXPENSE_ACTION expenseAction = EXPENSE_ACTION.valueOf(args[0].toUpperCase());
    if (!expenseAction.equals(EXPENSE_ACTION.DELETE))
      throw new IllegalArgumentException("invalid arguments for delete");
    
    String id = args[2];
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    Expense deletedExpense = expenseMap.remove(id);
    if (deletedExpense != null)
      expenseRepository.writeLinesToFile(expenseMap);
    return deletedExpense;
  }

  void listExpenses() throws Exception
  {
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    String format = "%-6s %-12s %-7s %s %n";
    System.out.printf(format, "ID", "Date", "Amount", "Description");
    for (Expense expense : expenseMap.values())
    {
      System.out.printf(format, expense.getId(), expense.getDate(), expense.getAmount(), expense.getDescription());
    }
  }

  String getSummary(String[] args)
  {
    int month = -1;
    for (int i = 1; i < args.length; i++)
    {
      switch(args[i])
      {
        case MONTH:
          month = Integer.parseInt(args[i + 1]);
          break;
      } 
    }
    
    Map<String, Expense> expenseMap = expenseRepository.readLinesFromFileAsMap();
    
    BigDecimal total = BigDecimal.ZERO;
    for (Expense expense : expenseMap.values())
    {
      if (month > 0 && expense.getMonth() == month)
        total = total.add(expense.getAmount());
      else if (month < 0)
        total = total.add(expense.getAmount());
    }
    return "$" + total;
  }
}
