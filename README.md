
# ExpenseTracker

A simple expense tracker to manage finances

Project URL: https://roadmap.sh/projects/expense-tracker

## To run from command line

**For powershell:**  
Navigate to project root ~/ExpenseTracker

**list:**  
`mvn compile exec:java "-Dexec.mainClass=com.expenses.ExpenseTracker" "-Dexec.args=list"`

**add:**  
`mvn compile exec:java "-Dexec.mainClass=com.expenses.ExpenseTracker" "-Dexec.args=add --amount <value> [--description <value>] [--date <value>]"`

**delete:**  
`mvn compile exec:java "-Dexec.mainClass=com.expenses.ExpenseTracker" "-Dexec.args=delete --id <value>"`  

**update:**  
`mvn compile exec:java "-Dexec.mainClass=com.expenses.ExpenseTracker" "-Dexec.args=update --id <value> [--description <value>] [--amount <value>] [--date <value>]"`

**summary:**  
`mvn compile exec:java "-Dexec.mainClass=com.expenses.ExpenseTracker" "-Dexec.args=summary [--month <value>]"`  

## To run by run configs  
navigate to `.vscode/launch.json` to view the run configs. Run the `Prompt for Args` run config to be prompted for the args upon start of application.


## The list of commands and their expected output is shown below:
`$ expense-tracker add --description "Lunch" --amount 20`  
Expense added successfully (ID: 1)  

`$ expense-tracker add --description "Dinner" --amount 10`  
Expense added successfully (ID: 2)  

`$ expense-tracker list`  
ID  Date       Description  Amount  
1   2024-08-06  Lunch        $20  
2   2024-08-06  Dinner       $10  

`$ expense-tracker summary`  
Total expenses: $30

`$ expense-tracker delete --id 2`  
Expense deleted successfully

`$ expense-tracker summary`  
Total expenses: $20

`$ expense-tracker summary --month 8`  
Total expenses for August: $20


