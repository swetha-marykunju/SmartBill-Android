package com.example.expensetracker;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class TransViewModel extends AndroidViewModel {
    private final TransRepository repository;
    private final LiveData<List<Transaction>> allTransactions;

    public TransViewModel(@NonNull Application application){
        super(application);
        repository = new TransRepository(application);
        allTransactions = repository.getAllTransactions();
    }

    public LiveData<List<Transaction>> getAllTransactions() {
        return allTransactions;
    }
    public LiveData<Double> getTotalSpending(){
        return repository.getTotalSpending();
    }
    public LiveData<List<Transaction>> searchTransactions(String query){
        return repository.searchTransactions(query);
    }
    public LiveData<List<Transaction>> getTransactionsByCategory(String category){
        return repository.getTransactionsByCategory(category);
    }
    public LiveData<List<String>> getAllCategories() {
        return repository.getAllCategories();
    }
    public LiveData<List<CategorySum>> getCategorySums() {
        return repository.getCategorySums();
    }
    public void deleteAll() {
        repository.deleteAll();
    }
    public void insert(Transaction transaction){
        repository.insert(transaction);
    }
    public void update(Transaction transaction){
        repository.update(transaction);
    }
    public void delete(Transaction transaction){
        repository.delete(transaction);
    }
}
