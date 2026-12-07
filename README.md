# Shared Expense Tracker

A Java console program for tracking shared hostel or mess expenses. Add each
expense with its payer, amount, and description, review the expense log, and
see a settlement summary showing who owes whom. Expenses are split equally
among the roommates entered at startup.

The expense log is stored in an `ArrayList`, and net balances are stored in a
`HashMap`. Amounts are handled in cents, with any leftover cents assigned to
roommates in the order they were entered.

## How to run

Install a Java Development Kit (JDK), then run these commands from the project
directory:

```text
javac Task4Java.java
java Task4Java
```

## Sample output

```text
Enter the number of roommates: 3
Enter roommate 1's name: Ava
Enter roommate 2's name: Ben
Enter roommate 3's name: Cara

Shared Expense Tracker
1. Add an expense
2. View expense log
3. Show who owes whom
0. Quit
Choose an option: 1
Who paid? Ava
Amount paid: $30.00
What was it for? Groceries
Expense added.

Shared Expense Tracker
1. Add an expense
2. View expense log
3. Show who owes whom
0. Quit
Choose an option: 3

Settlement Summary
Ben owes Ava $10.00
Cara owes Ava $10.00
```
