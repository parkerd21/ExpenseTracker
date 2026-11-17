package com.expenses;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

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

  public enum EXPENSE_ACTION 
  {
    ADD, UPDATE, DELETE, LIST, SUMMARY
  }

  public Expense()
  {
    this(null, null, BigDecimal.ZERO, LocalDate.now());
  }

  public Expense(String description, BigDecimal amount, LocalDate date)
  {
    this(null, description, amount, date);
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

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;

    if (obj == null || getClass() != obj.getClass())
      return false;
    
    Expense other = (Expense) obj;
    if (!Objects.equals(id, other.id)) 
      return false;
    if (!Objects.equals(description, other.description)) 
      return false;
    if (!Objects.equals(date, other.date))
      return false;

    if (this.amount == null || other.amount == null)
      return this.amount == other.amount;
    return this.amount.compareTo(other.amount) == 0;
  }

  @Override 
  public int hashCode()
  {
    // Normalize BigDecimal scale for consistent hashing, or use 0 if null
    Object normalizedAmount = (amount != null) ? amount.stripTrailingZeros() : null;
    return Objects.hash(id, description, normalizedAmount, date);
  }
}
