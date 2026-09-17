import java.math.BigDecimal;
import java.time.LocalDate;
import java.security.SecureRandom;


public class Expense
{
  private String id;
  private String description;
  private BigDecimal amount;
  private LocalDate date;
  private static final int ID_LENGTH = 5;
  private static final String ALPHANUMERIC = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
  private static final SecureRandom random = new SecureRandom();

  public Expense(String description, BigDecimal amount) 
  {
    this(description, amount, LocalDate.now());
  }

  public Expense(String description, BigDecimal amount, LocalDate date)
  {
    this.id = generateId();
    this.date = date;
    this.description = description;
    setAmount(amount);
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

  @Override 
  public String toString()
  {
    return this.id + " " + this.date + " \"" + this.description + "\" " + this.amount;
  }


  public String getId()
  {
    return this.id;
  }

  public String getDescription()
  {
    return this.description;
  }

  public void setDescription(String description)
  {
    this.description = description;
  }

  public BigDecimal getAmount()
  {
    return this.amount;
  }

  public void setAmount(BigDecimal amount)
  {
    if (amount.compareTo(BigDecimal.ZERO) < 0)
    {
      throw new IllegalArgumentException("amount must be zero or greater");
    }
    this.amount = amount;
  }

  public LocalDate getDate()
  {
    return this.date;
  }

  public int getMonth()
  {
    return this.date.getMonth().getValue();
  }
}
