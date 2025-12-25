package com.example.expensetracker;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface TransactionDao {
    @Insert
    void insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("SELECT * FROM transactions_tb ORDER BY date DESC")
    LiveData<List<Transaction>> getAllTransactions();

    @Query("SELECT SUM(amount) FROM transactions_tb")
    LiveData<Double> getTotalSpending();

    @Query("SELECT * FROM transactions_tb WHERE title LIKE :query OR amount LIKE :query ORDER BY title DESC")
    LiveData<List<Transaction>> searchTransactions(String query);

    @Query("SELECT * FROM transactions_tb WHERE category = :cat ORDER BY date DESC")
    LiveData<List<Transaction>> getTransactionsByCategory(String cat);

    @Query("SELECT DISTINCT category FROM transactions_tb")
    LiveData<List<String>> getAllCategories();

    @Query("DELETE FROM transactions_tb")
    void deleteAllTransactions();

    @Query("SELECT category, SUM(amount) as total FROM transactions_tb GROUP BY category")
    LiveData<List<CategorySum>> getCategorySums();
}

