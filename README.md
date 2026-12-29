# Expense Tracker

This is a simple expense tracker that I made using Java and SQLite to help keep track of expenses. The program asks the user for the amount, purchase, category, and date. It then stores them in a database and asks if there are any other expenses you'd like to add, if you say no it prints the totals for each purchase, what each purchase cost, and money spent on food this month.

## Features
- Checks that amounts and dates are valid
- Shows the amount spent on food this month
- Totals for each category
- Expenses are still there the next time the program is opened

## Built with
- Java and JDBC
- SQLite
- Python, for a SQL report

## How to run it
1. Install Java.
2. Download the SQLite driver: https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.55.0.0/sqlite-jdbc-3.55.0.0.jar
3. Put in a folder named lib
4. In the project folder, run:

```
java -cp "lib/*" Main.java
```

## What I learned
- I learned how to write my own methods, including void ones that don't return anything. I had never seen it used before so making some methods with it was helpful to see how it is used and in what way. 
- I also learned how to connect to a SQLite database and run queries. I hadn't realized there was so much setup involved compared to something like Python using Flask. 