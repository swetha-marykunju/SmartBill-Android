package com.example.expensetracker;

import com.google.mlkit.vision.text.Text;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public class ReceiptProcessor {

    public static String extractAmount(Text visionText) {
        double maxPrice = 0.0;
        String detectedAmount = "";


        Pattern pricePattern = Pattern.compile("(\\d+[.,]\\s?\\d{2})");

        for (Text.TextBlock block : visionText.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                String lineText = line.getText().toLowerCase();

                boolean isTotalLine = lineText.contains("total") ||
                        lineText.contains("amount") ||
                        lineText.contains("due");

                Matcher matcher = pricePattern.matcher(lineText);
                while (matcher.find()) {
                    try {
                        String priceStr = matcher.group(1).replaceAll("\\s", "").replace(",", ".");
                        double price = Double.parseDouble(priceStr);

                        if (isTotalLine) {
                            return String.format("%.2f", price);
                        }

                        if (price > maxPrice && price < 10000) {
                            maxPrice = price;
                            detectedAmount = String.format("%.2f", maxPrice);
                        }
                    } catch (Exception e) {
                    }
                }
            }
        }
        return detectedAmount;
    }
}
