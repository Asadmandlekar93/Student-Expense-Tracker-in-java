# Student Expense Tracker

Java Swing project for recording student expenses with CSV file storage.

## Features

- Add daily expenses with date, category, amount, and description
- View all saved expenses in a table
- See month-wise category totals
- Enter a monthly budget and get a budget alert in the summary

## Project Structure

- `src/studentexpensetracker/Expense.java`
- `src/studentexpensetracker/ExpenseRepository.java`
- `src/studentexpensetracker/ExpenseService.java`
- `src/studentexpensetracker/StudentExpenseTrackerUI.java`

## Compile

```powershell
New-Item -ItemType Directory -Force out | Out-Null
javac -d out src\studentexpensetracker\*.java
```

## Run

```powershell
java -cp out studentexpensetracker.StudentExpenseTrackerUI
```

## Storage

Expense data is saved in `data/expenses.csv`.
