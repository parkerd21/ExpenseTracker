package com.expenses;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class ExpenseRepository 
{
  private String filePath;

  public ExpenseRepository(String filePath)
  {
    this.filePath = filePath;
  }
  
  public void writeLinesToFile(Map<String, Expense> expenses) 
  {
    ObjectMapper mapper = new ObjectMapper();
    mapper.writerWithDefaultPrettyPrinter().writeValue(new File(filePath), expenses);
  }

  Map<String, Expense> readLinesFromFileAsMap()
  {
    File file = new File(filePath);
    // List<Expense> expenses = new ArrayList<>();
    Map<String, Expense> expenses = new HashMap<>();
    ObjectMapper mapper = new ObjectMapper();
    
    if (file.exists() && file.length() > 0)
    {
      expenses = mapper.readValue(file, new TypeReference<Map<String, Expense>>(){});
    } 
    else
    {
      expenses = new HashMap<>();
    }

    return expenses;
  }

  public String getFilePath()
  {
    return filePath;
  }
}
