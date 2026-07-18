package com.example.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.model.Transaction;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "SmartExpenseTracker.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "username";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";

    // Transactions Table
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String COL_TRANS_ID = "id";
    private static final String COL_TRANS_TITLE = "title";
    private static final String COL_TRANS_AMOUNT = "amount";
    private static final String COL_TRANS_TYPE = "type";
    private static final String COL_TRANS_CATEGORY = "category";
    private static final String COL_TRANS_DATE = "date";
    private static final String COL_TRANS_NOTES = "notes";
    private static final String COL_TRANS_USER_ID = "user_id";

    // Budget Table
    private static final String TABLE_BUDGET = "budget";
    private static final String COL_BUDGET_ID = "id";
    private static final String COL_BUDGET_USER_ID = "user_id";
    private static final String COL_BUDGET_AMOUNT = "amount";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_EMAIL + " TEXT UNIQUE, " +
                COL_USER_PASSWORD + " TEXT)";
        db.execSQL(createUsersTable);

        // Create Transactions table
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRANS_TITLE + " TEXT, " +
                COL_TRANS_AMOUNT + " REAL, " +
                COL_TRANS_TYPE + " TEXT, " +
                COL_TRANS_CATEGORY + " TEXT, " +
                COL_TRANS_DATE + " TEXT, " +
                COL_TRANS_NOTES + " TEXT, " +
                COL_TRANS_USER_ID + " INTEGER, " +
                "FOREIGN KEY(" + COL_TRANS_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createTransactionsTable);

        // Create Budget table
        String createBudgetTable = "CREATE TABLE " + TABLE_BUDGET + " (" +
                COL_BUDGET_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BUDGET_USER_ID + " INTEGER UNIQUE, " +
                COL_BUDGET_AMOUNT + " REAL, " +
                "FOREIGN KEY(" + COL_BUDGET_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createBudgetTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BUDGET);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- User Operations ---

    public boolean registerUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, username);
        values.put(COL_USER_EMAIL, email);
        values.put(COL_USER_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public int loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_ID + " FROM " + TABLE_USERS + 
                " WHERE " + COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{email, password});
        int userId = -1;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                userId = cursor.getInt(0);
            }
            cursor.close();
        }
        return userId;
    }

    public String getUserName(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_NAME + " FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        String name = "User";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                name = cursor.getString(0);
            }
            cursor.close();
        }
        return name;
    }

    public String getUserEmail(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_USER_EMAIL + " FROM " + TABLE_USERS + " WHERE " + COL_USER_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        String email = "";
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                email = cursor.getString(0);
            }
            cursor.close();
        }
        return email;
    }

    // --- Transaction Operations ---

    public boolean addTransaction(Transaction transaction, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANS_TITLE, transaction.getTitle());
        values.put(COL_TRANS_AMOUNT, transaction.getAmount());
        values.put(COL_TRANS_TYPE, transaction.getType());
        values.put(COL_TRANS_CATEGORY, transaction.getCategory());
        values.put(COL_TRANS_DATE, transaction.getDate());
        values.put(COL_TRANS_NOTES, transaction.getNotes());
        values.put(COL_TRANS_USER_ID, userId);

        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        return result != -1;
    }

    public List<Transaction> getAllTransactions(int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_TRANS_USER_ID + "=? ORDER BY " + COL_TRANS_DATE + " DESC, " + COL_TRANS_ID + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Transaction trans = new Transaction(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getDouble(2),
                            cursor.getString(3),
                            cursor.getString(4),
                            cursor.getString(5),
                            cursor.getString(6)
                    );
                    list.add(trans);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public Transaction getTransactionById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_TRANS_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});
        Transaction trans = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                trans = new Transaction(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getString(5),
                        cursor.getString(6)
                );
            }
            cursor.close();
        }
        return trans;
    }

    public boolean updateTransaction(Transaction transaction) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRANS_TITLE, transaction.getTitle());
        values.put(COL_TRANS_AMOUNT, transaction.getAmount());
        values.put(COL_TRANS_TYPE, transaction.getType());
        values.put(COL_TRANS_CATEGORY, transaction.getCategory());
        values.put(COL_TRANS_DATE, transaction.getDate());
        values.put(COL_TRANS_NOTES, transaction.getNotes());

        int result = db.update(TABLE_TRANSACTIONS, values, COL_TRANS_ID + "=?", new String[]{String.valueOf(transaction.getId())});
        return result > 0;
    }

    public boolean deleteTransaction(int transactionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_TRANSACTIONS, COL_TRANS_ID + "=?", new String[]{String.valueOf(transactionId)});
        return result > 0;
    }

    public List<Transaction> searchTransactions(String text, int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_TRANS_USER_ID + "=? AND (" +
                COL_TRANS_TITLE + " LIKE ? OR " + COL_TRANS_CATEGORY + " LIKE ? OR " + COL_TRANS_NOTES + " LIKE ?) ORDER BY " + COL_TRANS_DATE + " DESC";
        String wildCard = "%" + text + "%";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId), wildCard, wildCard, wildCard});

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Transaction trans = new Transaction(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getDouble(2),
                            cursor.getString(3),
                            cursor.getString(4),
                            cursor.getString(5),
                            cursor.getString(6)
                    );
                    list.add(trans);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public List<Transaction> filterTransactions(String type, String category, int userId) {
        List<Transaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        StringBuilder query = new StringBuilder("SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_TRANS_USER_ID + "=?");
        List<String> args = new ArrayList<>();
        args.add(String.valueOf(userId));

        if (type != null && !type.equalsIgnoreCase("All")) {
            query.append(" AND ").append(COL_TRANS_TYPE).append("=?");
            args.add(type);
        }
        if (category != null && !category.equalsIgnoreCase("All")) {
            query.append(" AND ").append(COL_TRANS_CATEGORY).append("=?");
            args.add(category);
        }
        query.append(" ORDER BY ").append(COL_TRANS_DATE).append(" DESC");

        Cursor cursor = db.rawQuery(query.toString(), args.toArray(new String[0]));

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    Transaction trans = new Transaction(
                            cursor.getInt(0),
                            cursor.getString(1),
                            cursor.getDouble(2),
                            cursor.getString(3),
                            cursor.getString(4),
                            cursor.getString(5),
                            cursor.getString(6)
                    );
                    list.add(trans);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    // --- Budget Operations ---

    public double getMonthlyBudget(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COL_BUDGET_AMOUNT + " FROM " + TABLE_BUDGET + " WHERE " + COL_BUDGET_USER_ID + "=?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(userId)});
        double amount = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                amount = cursor.getDouble(0);
            }
            cursor.close();
        }
        return amount;
    }

    public boolean setMonthlyBudget(int userId, double amount) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BUDGET_USER_ID, userId);
        values.put(COL_BUDGET_AMOUNT, amount);

        long result = db.insertWithOnConflict(TABLE_BUDGET, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        return result != -1;
    }
}
