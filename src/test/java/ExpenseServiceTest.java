
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest 
{

  @InjectMocks
  private ExpenseService expenseService;

  @Mock
  ExpenseRepository expenseRepository;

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
}