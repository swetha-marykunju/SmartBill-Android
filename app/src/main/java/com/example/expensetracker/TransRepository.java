package com.example.expensetracker;

import android.app.Application;

import androidx.lifecycle.LiveData;

import java.util.List;

public class TransRepository {
    private final TransactionDao transactionDao;
    private final LiveData<List<Transaction>> allTransactions;

    public TransRepository(Application application){
        TransAppDatabase db = TransAppDatabase.getInstance(application);
        transactionDao = db.transactionDao();
        allTransactions = transactionDao.getAllTransactions();
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }
    public LiveData<Double> getTotalSpending(){
        return transactionDao.getTotalSpending();
    }
    public LiveData<List<Transaction>> searchTransactions(String query){
        String q = "%" + query + "%";
        return transactionDao.searchTransactions(q);
    }
    public LiveData<List<Transaction>> getTransactionsByCategory(String category){
        return transactionDao.getTransactionsByCategory(category);
    }
    public LiveData<List<String>> getAllCategories() {
        return transactionDao.getAllCategories();
    }

    public LiveData<List<CategorySum>> getCategorySums() {
        return transactionDao.getCategorySums();
    }

    public void deleteAll() {
        TransAppDatabase.executor.execute(()->{
            transactionDao.deleteAllTransactions();
        });
    }

    public void insert(Transaction transaction){
        TransAppDatabase.executor.execute(()->{
            transactionDao.insert(transaction);
        });
    }
    public void update(Transaction transaction){
        TransAppDatabase.executor.execute(()->{
            transactionDao.update(transaction);
        });
    }
    public void delete(Transaction transaction){
        TransAppDatabase.executor.execute(()->{
            transactionDao.delete(transaction);
        });
    }
}
