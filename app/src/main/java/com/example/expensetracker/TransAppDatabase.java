package com.example.expensetracker;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Transaction.class}, version = 1, exportSchema = false)
public abstract class TransAppDatabase extends RoomDatabase {
    public abstract TransactionDao transactionDao();
    private static volatile TransAppDatabase instanse;

    public static final ExecutorService executor = Executors.newFixedThreadPool(4);

    public static synchronized TransAppDatabase getInstance(Context context){
        if(instanse == null){
            instanse = Room.databaseBuilder(context.getApplicationContext(), TransAppDatabase.class, "transaction_db")
                    .build();
        }
        return instanse;
    }

}
