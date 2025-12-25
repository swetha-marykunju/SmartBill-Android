package com.example.expensetracker;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.textfield.TextInputLayout;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.util.Calendar;

public class AddTransactionSheet extends BottomSheetDialogFragment {
    private EditText edtTitle, edtAmt;
    private TextView txtSelectDate;
    private TextInputLayout layoutAmt;
    private onTransactionSaveListener listener;

    private Transaction existingTransaction;
    private AutoCompleteTextView edtCategory;
    private String[] commonCategories = {"Food", "Transport", "Shopping", "Rent", "Salary", "General"};

    private long selectedDate = System.currentTimeMillis();
    private ActivityResultLauncher<String> requestPermissionLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private Uri imageUri;

    public void setExistingTransaction(Transaction transaction){
        this.existingTransaction = transaction;
    }
    public interface onTransactionSaveListener{
        void onSave(Transaction transaction);
    }
    public void setOnTransactionSaveListener(onTransactionSaveListener listener){
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view = inflater.inflate(R.layout.add_transactions, container, false);

        edtTitle = view.findViewById(R.id.edit_text_title);
        edtAmt = view.findViewById(R.id.edit_text_amount);
        layoutAmt = view.findViewById(R.id.layout_amount);
        Button btnSave = view.findViewById(R.id.button_save);

        edtCategory = view.findViewById(R.id.edit_text_category);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_list_item_1, commonCategories);
        edtCategory.setAdapter(catAdapter);

        if(existingTransaction != null){
            edtTitle.setText(existingTransaction.getTitle());
            edtAmt.setText(String.valueOf(existingTransaction.getAmount()));
            edtCategory.setText(existingTransaction.getCategory());
        }

        btnSave.setOnClickListener(v->{
            String title = edtTitle.getText().toString().trim();
            String strAmt = edtAmt.getText().toString().trim();
            String rawCategory = edtCategory.getText().toString().trim();


            if(title.isEmpty() || strAmt.isEmpty()){
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String category;
            if (rawCategory.isEmpty()) {
                category = "General";
            } else {
                category = rawCategory.substring(0, 1).toUpperCase() + rawCategory.substring(1).toLowerCase();
            }



            double amt = Double.parseDouble(strAmt);

            if(existingTransaction != null){
                btnSave.setText("Update Transaction");
                Transaction updatedTransaction = new Transaction(
                        title,
                        amt,
                        category,
                        selectedDate = existingTransaction.getDate()
                );
                updatedTransaction.setId(existingTransaction.getId());

                if (listener != null) {
                    listener.onSave(updatedTransaction);
                }
            } else{

                btnSave.setText("Add Transaction");
                Transaction transaction = new Transaction(title, amt, category, selectedDate);

                if (listener != null) {
                    listener.onSave(transaction);
                }
            }
            dismiss();

        });

        requestPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(), isGranted -> {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(getContext(), "Camera permission required to scan receipts", Toast.LENGTH_SHORT).show();
                    }
                });

        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(), isSuccess -> {
                    if (isSuccess && imageUri != null) {
                        try {
                            InputImage image = InputImage.fromFilePath(requireContext(), imageUri);
                            processReceiptImage(image);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });



        txtSelectDate = view.findViewById(R.id.txt_select_date);
        txtSelectDate.setOnClickListener(v-> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(), (view1, year1, month1, dayOfMonth) -> {
                Calendar selected = Calendar.getInstance();
                selected.set(year1, month1, dayOfMonth);
                selectedDate = selected.getTimeInMillis(); // Update our variable

                txtSelectDate.setText(dayOfMonth + "/" + (month1 + 1) + "/" + year1);
            }, year, month, day);

            datePickerDialog.show();
        });

        setupCameraListener();
        return view;
    }

    private void processReceiptImage(InputImage image) {
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String result = ReceiptProcessor.extractAmount(visionText);
                    if (!result.isEmpty()) {
                        edtAmt.setText(result);
                        edtAmt.requestFocus();
                        Toast.makeText(getContext(), "Scanned Amount: $" + result, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), "Scanning failed. Please enter manually.", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
    private void openCamera() {
        java.io.File photoFile = new java.io.File(requireContext().getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES), "receipt_temp.jpg");
        imageUri = androidx.core.content.FileProvider.getUriForFile(requireContext(),
                requireContext().getPackageName() + ".fileprovider", photoFile);

        takePictureLauncher.launch(imageUri);
    }

    private void setupCameraListener() {
        layoutAmt.setEndIconOnClickListener(v -> {
            // Check permission first
            if (ContextCompat.checkSelfPermission(requireContext(), android.Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                requestPermissionLauncher.launch(android.Manifest.permission.CAMERA);
            }
        });
    }
}
