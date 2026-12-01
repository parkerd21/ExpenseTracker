package com.expenses;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest 
{
  @Spy 
  private Clock fixedClock = Clock.fixed(
    Instant.parse("2026-10-27T00:00:00Z"), 
    ZoneId.of("UTC")
  );
   
  @InjectMocks
  private ExpenseService expenseService;

  @Mock
  ExpenseRepository expenseRepository;

  @Test
  public void testAddExpense_add_throwsException()
  {
    assertThrows(Exception.class, () -> {
      expenseService.addExpense(new String[]{"add"});
    });
  }

  @Test
  public void testAddExpense_add_amount_throwsException()
  {
    assertThrows(Exception.class, () -> {
      expenseService.addExpense(new String[]{"add", "--amount"});
    });
  }

  @Test 
  public void testAddExpense_add_amount_NaN_throwsException()
  {
    assertThrows(Exception.class, () -> {
      expenseService.addExpense(new String[]{"add", "--amount", "one"});
    });
  }

  @Test
  public void testAddExpense_add_amount_10() throws Exception
  {
    Expense expected = new Expense("", new BigDecimal("10"), LocalDate.now(fixedClock));
    Expense actualExpense = expenseService.addExpense(new String[]{"add", "--amount", "10"});

    assertExpense(actualExpense, expected);
  }

  @Test 
  public void testAddExpense_description_check() throws Exception
  {
    Expense expected = new Expense("Pizza Hut", new BigDecimal("25"), LocalDate.now(fixedClock));
    Expense actualExpense = expenseService.addExpense(new String[]{"add", "--amount", "25", "--description", "Pizza Hut"});

    assertExpense(actualExpense, expected);
  }

  @Test
  public void testAddExpense_date_check() throws Exception
  { 
    Expense expected = new Expense("", new BigDecimal("50"), LocalDate.of(2026, 11, 1));
    Expense actualExpense = expenseService.addExpense(new String[]{"add", "--date", "2026-11-01", "--amount", "50.00"});

    assertExpense(actualExpense, expected);
  }

  @Test
  public void testUpdateExpense_null_args_throws_error()
  {
    NullPointerException exception = assertThrows(NullPointerException.class, () -> 
    {
      expenseService.updateExpense(null);
    });

    assertEquals("args cannot be null", exception.getMessage());
  }

  @Test 
  public void testUpdateExpense_one_matching_arg_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.updateExpense(new String[]{"update"});
    });

    assertEquals("args cannot be empty", exception.getMessage());
  }

  @Test 
  public void testUpdateExpense_empty_string_args_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.updateExpense(new String[]{"", "", ""});
    });

    assertEquals("No enum constant com.expenses.Expense.EXPENSE_ACTION.", exception.getMessage());
  }

  @Test
  public void testUpdateExpense_command_not_update_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.updateExpense(new String[]{"ADD", "", ""});
    });

    assertEquals("invalid arguments for update", exception.getMessage());
  }

  @Test 
  public void testUpdateExpense_update_without_id_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.updateExpense(new String[]{"Update", "--description", "Best view ever."});
    });

    assertEquals("Must provide the id of the expense you'd like to update", exception.getMessage());
  }

  @Test 
  public void testUpdateExpense_update_with_bad_id_throws_error()
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense = new Expense("a1b2c3", "xbox", new BigDecimal("500"), LocalDate.now());
    expenseMap.put(expense.getId(), expense);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    NoSuchElementException exception = assertThrows(NoSuchElementException.class, () -> 
    {
      expenseService.updateExpense(new String[]{"Update", "--description", "Best view ever.", "--id", "abc123"});
    });

    assertEquals("No expense found with ID: " + "abc123", exception.getMessage());
  }


  @Test
  public void testUpdateExpense_args_is_empty_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.updateExpense(new String[]{});
    });

    assertEquals("args cannot be empty", exception.getMessage());
  }

  @Test 
  public void testUpdateExpense_descriptionIsNull_amountIsNull_dateIsNull_doesNoUpdate() throws Exception
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense = new Expense("abc123", "xbox", new BigDecimal("500"), LocalDate.now());
    expenseMap.put(expense.getId(), expense);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    Expense actual = expenseService.updateExpense(new String[]{"Update", "--id", "abc123"});
    
    assertExpenseIncludeId(actual, expense);
  }

  @Test 
  public void testUpdateExpense_description_amount_date_allUpdate() throws Exception
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense = new Expense("abc123", "xbox", new BigDecimal("500"), LocalDate.now());
    expenseMap.put(expense.getId(), expense);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    Expense actual = expenseService.updateExpense(new String[]{
      "Update", "--id", "abc123", "--description", "console", "--amount", "499.99", 
      "--date", LocalDate.now().minusDays(2).toString()
    });
    
    assertExpenseIncludeId(actual, expense);
  }

  @Test 
  public void testDeleteExpense_null_args_throws_error()
  {
    NullPointerException exception = assertThrows(NullPointerException.class, () -> 
    {
      expenseService.deleteExpense(null);
    });

    assertEquals("args cannot be null", exception.getMessage());
  }

  @Test 
  public void testDeleteExpense_empty_string_args_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.deleteExpense(new String[]{"", "", ""});
    });

    assertEquals("No enum constant com.expenses.Expense.EXPENSE_ACTION.", exception.getMessage());
  }

  @Test 
  public void testDeleteExpense_one_matching_arg_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.deleteExpense(new String[]{"delete"});
    });

    assertEquals("delete command is missing arguments", exception.getMessage());
  }

  @Test
  public void testDeleteExpense_command_not_delete_throws_error()
  {
    IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
    {
      expenseService.deleteExpense(new String[]{"ADD", "", ""});
    });

    assertEquals("invalid arguments for delete", exception.getMessage());
  }

  @Test
  public void testDeleteExpense_ID_value_not_found_returns_null() throws Exception
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense = new Expense("abc123", "xbox", new BigDecimal("500"), LocalDate.now());
    expenseMap.put(expense.getId(), expense);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    Expense actual = expenseService.deleteExpense(new String[]{"delete", "--id", "bad123"});
    assertNull(actual);
  }

  @Test 
  public void testDeleteExpense_happy_path() throws Exception
  {
    Map<String, Expense> expenseMap = new HashMap<>(); 
    Expense expense1 = new Expense("expense1ID", "xbox", new BigDecimal("500"), LocalDate.now());
    Expense expense2 = new Expense("expense2ID", "milk", new BigDecimal("3.55"), LocalDate.now());
    expenseMap.put(expense1.getId(), expense1);
    expenseMap.put(expense2.getId(), expense2);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    Expense actual = expenseService.deleteExpense(new String[]{"delete", "--id", "expense2ID"});
    assertExpense(expense2, actual);

    verify(expenseRepository).writeLinesToFile(expenseMap);
  }


  @Test
  public void testGetSummary_noExpenses()
  {
      String summary = expenseService.getSummary(new String[]{"summary"});
      assertEquals("$0", summary);
  } 

  @Test 
  public void testGetSummary_oneExpense()
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense = new Expense(null, "xbox", new BigDecimal("500"), LocalDate.now());
    expenseMap.put(expense.getId(), expense);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    String summary = expenseService.getSummary(new String[]{"summary"});
    
    assertEquals("$500", summary);
  }

  @Test 
  public void testGetSummary_threeExpenses()
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    Expense expense1 = new Expense(null, "xbox", new BigDecimal("500"), LocalDate.now());
    Expense expense2 = new Expense(null, "switch2", new BigDecimal("449.99"), LocalDate.now());
    Expense expense3 = new Expense(null, "controller", new BigDecimal("49.95"), LocalDate.now());
    expenseMap.put(expense1.getId(), expense1);
    expenseMap.put(expense2.getId(), expense2);
    expenseMap.put(expense3.getId(), expense3);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    String summary = expenseService.getSummary(new String[]{"summary"});

    assertEquals("$999.94", summary);
  }

  @Test
  public void testGetSummary_month_twoExpenses_oneMatches()
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    LocalDate date = LocalDate.of(2026, 8, 18);
    Expense expense1 = new Expense(null, "xbox", new BigDecimal("500"), date.minusMonths(2));
    Expense expense2 = new Expense(null, "switch2", new BigDecimal("449.99"), date);
    expenseMap.put(expense1.getId(), expense1);
    expenseMap.put(expense2.getId(), expense2);
    when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

    String summary = expenseService.getSummary(new String[]{"summary", "--month", "8"});

    assertEquals("$449.99", summary);
  }

  @Test 
  public void testGetSummary_month_tenExpenses_fiveMatches()
  {
    Map<String, Expense> expenseMap = new HashMap<>();
    for (int i = 0; i < 10; i++)
    {
      LocalDate date = LocalDate.of(2026, 8, 18);
      
      if (i % 2 == 0)
        date = date.minusMonths(2);
      
      Expense expense = new Expense(null, "item" + i, new BigDecimal("100" + i*10), date);
      expenseMap.put(expense.getId(), expense);
    }

     when(expenseRepository.readLinesFromFileAsMap()).thenReturn(expenseMap);

     String summary = expenseService.getSummary(new String[]{"summary", "--month", "8"});
     assertEquals("$50250", summary);
  }

  private void assertExpense(Expense actualExpense, Expense expected)
  {
    assertEquals(actualExpense.getAmount().compareTo(expected.getAmount()), 0);
    assertEquals(actualExpense.getDescription(), expected.getDescription());
    assertEquals(actualExpense.getDate(), expected.getDate());
  }

  private void assertExpenseIncludeId(Expense actualExpense, Expense expected)
  {
    assertExpense(actualExpense, expected);
    assertEquals(actualExpense.getId(), expected.getId());
  }
}