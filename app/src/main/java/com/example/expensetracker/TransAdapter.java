package com.example.expensetracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;

public class TransAdapter extends ListAdapter<Transaction, TransAdapter.TransViewHolder> {

    public TransAdapter(){
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public TransViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaction, parent, false);
        return new TransViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TransViewHolder holder, int position) {
        Transaction currentTransaction = getItem(position);
        holder.txtTitle.setText(currentTransaction.getTitle());
        holder.txtCat.setText(currentTransaction.getCategory());
        holder.txtAmt.setText(String.format("$%.2f", currentTransaction.getAmount()));
        holder.txtCat.setText(currentTransaction.getCategory());
        long timestamp = currentTransaction.getDate();
        SimpleDateFormat sdf = new SimpleDateFormat("dd MM yyyy");
        String formattedDate = sdf.format(timestamp);

        holder.txtDate.setText(formattedDate);

        holder.itemView.setOnClickListener(v->{
            if(listener != null && position != RecyclerView.NO_POSITION){
                listener.onItemClick(currentTransaction);
            }
        });
    }

    private static final DiffUtil.ItemCallback<Transaction> DIFF_CALLBACK = new DiffUtil.ItemCallback<Transaction>() {
        @Override
        public boolean areItemsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Transaction oldItem, @NonNull Transaction newItem) {
            return oldItem.getAmount() == newItem.getAmount() &&
                    oldItem.getTitle().equals(newItem.getTitle()) &&
                    oldItem.getCategory().equals(newItem.getCategory());
        }
    };
    public Transaction getItemAt(int position){
        return getItem(position);
    }

    private onItemClickListener listener;

    public interface onItemClickListener{
        void onItemClick(Transaction transaction);
    }

    public void setOnItemClickListener(onItemClickListener listener){
        this.listener = listener;
    }


    public static class TransViewHolder extends RecyclerView.ViewHolder{
        private final TextView txtTitle, txtAmt, txtCat, txtDate;

        public TransViewHolder(@NonNull View itemView){
            super(itemView);
            txtTitle = itemView.findViewById(R.id.text_view_title);
            txtAmt = itemView.findViewById(R.id.text_view_amount);
            txtCat = itemView.findViewById(R.id.text_view_category);
            txtDate = itemView.findViewById(R.id.text_view_date);
        }
    }
}
