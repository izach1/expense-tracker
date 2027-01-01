# Expense Tracker

This is a simple expense tracker that I made using Java and SQLite to help keep track of expenses. It runs in the terminal and has a menu where you can add, view, or delete expenses. Everything is stored in a database, and a small Python script reads the same database to report how much was spent on food this month.

```
1. Add
2. View
3. Delete
4. Exit
Enter a choice:
```

## Features
- Add an expense with an amount, purchase, category, and date
- View every expense with its ID, along with the overall total
- Delete an expense by its ID, with a message if that ID doesn't exist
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
3. Put it in a folder named `lib` inside the project folder.
4. In the project folder, run:

```
java -cp "lib/*" Main.java
```

To run the Python report, install Python and run the Java program at least once so the database exists. Then run:

```
python report.py
```

## What I learned
- I learned how to write my own methods, including void ones that don't return anything. I had never seen it used before so making some methods with it was helpful to see how it is used and in what way. 
- I also learned how to connect to a SQLite database and run queries. I hadn't realized there was so much setup involved compared to something like Python using Flask.
- I learned how to split one long `main` into smaller methods, so each menu option just calls the method it needs.
- I learned to delete by ID. Two expenses can look exactly the same, and a `DELETE` without a `WHERE` would remove everything.
