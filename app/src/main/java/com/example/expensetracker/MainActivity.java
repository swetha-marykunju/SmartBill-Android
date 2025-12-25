package com.example.expensetracker;

import android.os.Bundle;
import androidx.appcompat.widget.SearchView;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TransViewModel transactionViewModel;
    private TransAdapter adapter;
    private RecyclerView recyclerView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        recyclerView = findViewById(R.id.recycler_view);
        FloatingActionButton fab = findViewById(R.id.button_add_transaction);
        TextView txtTotalAmt = findViewById(R.id.total_balance);
        SearchView searchView = findViewById(R.id.search_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setNestedScrollingEnabled(false);
        recyclerView.setHasFixedSize(false);


        adapter = new TransAdapter();
        recyclerView.setAdapter(adapter);

        transactionViewModel = new ViewModelProvider(this).get(TransViewModel.class);
        transactionViewModel.getAllTransactions().observe(this, transactions -> {
           updateUI(transactions);
        });
        transactionViewModel.getTotalSpending().observe(this, total->{
            if(total != null){
                txtTotalAmt.setText(String.format("$%.2f", total));
                fetchExchangeRate(total);
            }else{
                txtTotalAmt.setText("$0.00");
            }
        });

        adapter.setOnItemClickListener(new TransAdapter.onItemClickListener() {
            @Override
            public void onItemClick(Transaction transaction) {

                AddTransactionSheet editSheet = new AddTransactionSheet();
                editSheet.setExistingTransaction(transaction);
                editSheet.show(getSupportFragmentManager(), "edit_transaction");

                editSheet.setOnTransactionSaveListener(updateTransaction->{
                    transactionViewModel.update(updateTransaction);
                    Toast.makeText(MainActivity.this, "Updated!", Toast.LENGTH_SHORT).show();
                });
            }
        });

        fab.setOnClickListener(v->{
            AddTransactionSheet addSheet = new AddTransactionSheet();
            addSheet.show(getSupportFragmentManager(), "add_transaction");

            addSheet.setOnTransactionSaveListener(transaction -> {
                transactionViewModel.insert(transaction);
                Toast.makeText(this, "Transaction Saved!", Toast.LENGTH_SHORT).show();
            });
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Transaction deletedTransaction = adapter.getItemAt(position);
                transactionViewModel.delete(deletedTransaction);
                Snackbar.make(recyclerView, "Deleted " + deletedTransaction.getTitle(), 4000)
                        .setAction("UNDO", v -> {
                            deletedTransaction.setId(0);
                            transactionViewModel.insert(deletedTransaction);
                            recyclerView.scrollToPosition(0);
                        })
                        .show();
            }
        });itemTouchHelper.attachToRecyclerView(recyclerView);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextChange(String newText) {
                performSearch(newText);
                return true;
            }

            @Override
            public boolean onQueryTextSubmit(String query) {
                performSearch(query);
                return true;
            }
        });

        ChipGroup chipGroup = findViewById(R.id.chip_group_filter);

        transactionViewModel.getAllCategories().observe(this, categories -> {
            if (categories == null) return;

            chipGroup.removeAllViews();

            addFilterChip("All");

            for (String category : categories) {
                if (!category.equalsIgnoreCase("All")) { // Prevent duplicates of "All"
                    addFilterChip(category);
                }
            }
        });

        setupChart();
    }
    private void performSearch(String query) {
        View chartCard = findViewById(R.id.card_chart);
        View summaryCard = findViewById(R.id.card_summary);
        View filterScroll = findViewById(R.id.filter_scroll);
        if (!query.isEmpty()) {
            chartCard.setVisibility(View.GONE);
            summaryCard.setVisibility(View.GONE);
            filterScroll.setVisibility(View.GONE);
        } else {
            chartCard.setVisibility(View.VISIBLE);
            summaryCard.setVisibility(View.VISIBLE);
            filterScroll.setVisibility(View.VISIBLE);
        }
        transactionViewModel.searchTransactions(query).removeObservers(this);
        transactionViewModel.searchTransactions(query).observe(this, transactions -> {
            if (transactions != null) {
                updateUI(transactions);
            }
        });
    }

    private void observeAll() {
        transactionViewModel.getAllTransactions().removeObservers(this);
        transactionViewModel.getAllTransactions().observe(this, transactions -> {
            if (transactions != null) {
                updateUI(transactions);
            }
        });
    }

    private void observeCategory(String category) {
        transactionViewModel.getTransactionsByCategory(category).removeObservers(this);
        transactionViewModel.getTransactionsByCategory(category).observe(this, transactions -> {
            if (transactions != null) {
                updateUI(transactions);
            }
        });
    }

    private void addFilterChip(String categoryName) {
        ChipGroup chipGroup = findViewById(R.id.chip_group_filter);

        android.view.ContextThemeWrapper chipContext = new android.view.ContextThemeWrapper(this,
                com.google.android.material.R.style.Widget_MaterialComponents_Chip_Choice);

        Chip chip = new Chip(chipContext);

        chip.setText(categoryName);
        chip.setCheckable(true);
        chip.setClickable(true);

        if (categoryName.equals("All")) {
            chip.setChecked(true);
        }

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (categoryName.equals("All")) {
                    observeAll();
                } else {
                    observeCategory(categoryName);
                }
            }
        });

        chipGroup.addView(chip);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.delete_all_item) {
            showDeleteConfirmationDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear All Data?")
                .setMessage("This will delete every transaction. This cannot be undone.")
                .setPositiveButton("Delete Everything", (dialog, which) -> {
                    transactionViewModel.deleteAll();
                    Toast.makeText(this, "All data cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateUI(List<Transaction> transactions) {
        LinearLayout emptyView = findViewById(R.id.empty_state_view);

        if (transactions == null || transactions.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);

            adapter.submitList(new java.util.ArrayList<>(transactions));
        }
    }

    private void setupChart() {
        PieChart pieChart = findViewById(R.id.pie_chart);


        transactionViewModel.getCategorySums().observe(this, sums -> {
            if (sums == null || sums.isEmpty()) {
                findViewById(R.id.card_chart).setVisibility(View.GONE);
                return;
            }
            findViewById(R.id.card_chart).setVisibility(View.VISIBLE);

            ArrayList<PieEntry> entries = new ArrayList<>();

            for (CategorySum sum : sums) {
                entries.add(new PieEntry((float) sum.total, sum.category));
            }

            PieDataSet dataSet = new PieDataSet(entries, "");

            dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
            dataSet.setValueTextSize(14f);
            dataSet.setValueTextColor(android.graphics.Color.WHITE);

            PieData data = new PieData(dataSet);
            pieChart.setData(data);

            pieChart.getDescription().setEnabled(false);
            pieChart.setCenterText("Expenses");
            pieChart.setHoleRadius(40f);
            pieChart.animateY(800);
            pieChart.invalidate();
        });
    }

    private void fetchExchangeRate(double totalInUsd) {
        retrofit2.Retrofit retrofit = new retrofit2.Retrofit.Builder()
                .baseUrl("https://api.frankfurter.app/")
                .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
                .build();

        CurrencyService service = retrofit.create(CurrencyService.class);

        service.getLatestRates("USD").enqueue(new retrofit2.Callback<CurrencyResponse>() {
            @Override
            public void onResponse(retrofit2.Call<CurrencyResponse> call, retrofit2.Response<CurrencyResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Double euroRate = response.body().rates.get("EUR");
                    if (euroRate != null) {
                        double converted = totalInUsd * euroRate;
                        TextView txtTotal = findViewById(R.id.total_balance);

                        // Set the clean USD amount first, then add the Euro conversion
                        String usdText = String.format("$%.2f", totalInUsd);
                        txtTotal.setText(usdText + " (" + String.format("%.2f", converted) + " €)");
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<CurrencyResponse> call, Throwable t) {
                android.util.Log.e("RETROFIT_ERROR", t.getMessage());
            }
        });
    }

}