import java.math.BigDecimal;
import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.security.SecureRandom;

@JsonPropertyOrder ({"id", "date", "amount", "description"})
public class Expense
{
  private String id;
  private String description;
  private BigDecimal amount;
  private LocalDate date;
  public static final int ID_LENGTH = 5;
  private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
  private static final SecureRandom random = new SecureRandom();

  public Expense()
  {
    this(null, null, BigDecimal.ZERO, LocalDate.now());
  }

  public Expense(String id, String description, BigDecimal amount, LocalDate date)
  {
    if (id == null || id.isBlank())
      this.id = generateId();
    else
      this.id = id;
    setDate(date);
    setDescription(description);
    setAmount(amount);
  }

  public static Expense fromLine(String expenseLine)
  {
    if (expenseLine == null || expenseLine.isBlank())
    {
      return new Expense();
    }
    
    String[] words = expenseLine.split(",");
    
    String parsedId = words[0];
    String parsedDescription = words[1];
    BigDecimal parsedAmount = new BigDecimal(words[2]);
    LocalDate parsedDate = LocalDate.parse(words[3]);

    return new Expense(parsedId, parsedDescription, parsedAmount, parsedDate);
  }

  private static String generateId() 
  {
    StringBuilder sb = new StringBuilder(ID_LENGTH);

    for (int i = 0; i < ID_LENGTH; i++)
    {
      int index = random.nextInt(ALPHANUMERIC.length());
      sb.append(ALPHANUMERIC.charAt(index));
    }

    return sb.toString();
  }

  public void updateExpense(Expense oldExpense)
  {
    this.id = oldExpense.id;
    this.description = oldExpense.description;
    this.amount = oldExpense.amount;
    this.date = oldExpense.date;
  }

  @Override 
  public String toString()
  {
    return this.id +  ", \"" + this.date + "\", " + this.amount + ", " + this.description;
  }


  public String getId()
  {
    return this.id;
  }

  public String getDescription()
  {
    return this.description;
  }

  public final void setDescription(String description)
  {
    if (description == null || description.isBlank())
      this.description = "none";
    this.description = description;
  }

  public BigDecimal getAmount()
  {
    return this.amount;
  }

  public final void setAmount(BigDecimal amount)
  {
    if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0)
    {
      this.amount = BigDecimal.ZERO;
      return;
    }
    this.amount = amount;
  }

  public LocalDate getDate()
  {
    return this.date;
  }

  public final void setDate(LocalDate date)
  {
    if (date != null)
    {
      this.date = date;
    }
  }

  @JsonIgnore
  public int getMonth()
  {
    return this.date.getMonth().getValue();
  }
}
