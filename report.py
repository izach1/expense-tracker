import csv
import sqlite3

db = sqlite3.connect(":memory:")
db.execute("CREATE TABLE expenses(amount REAL, purchase TEXT, category TEXT, date TEXT)")

with open("expenses.csv", newline="") as file:
    db.executemany("INSERT INTO expenses VALUES(?,?,?,?)", csv.reader(file))

query = """
SELECT SUM(amount) FROM expenses WHERE category='food' AND date LIKE '2026-12-%%'
"""

for row in db.execute(query):
    print(row)