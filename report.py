import sqlite3
from datetime import date

db = sqlite3.connect("expenses.db")
month = date.today().strftime("%Y-%m")   # for example 2027-01

query = "SELECT SUM(amount) FROM expenses WHERE category='food' AND date LIKE ?"

total = db.execute(query, (month + "%",)).fetchone()[0]
print("Food this month:", total or 0)