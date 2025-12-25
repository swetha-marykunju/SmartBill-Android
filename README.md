EXPENSE TRACKER WITH OCR RECIEPT SCANNING

A modern, native Android application built in Java designed to simplify personal finance management.
This app leverages Google ML Kit to automate data entry by scanning physical receipts and provides real-time financial insights through data visualization.

KEY FEATURES

Receipt OCR Scanning: Uses Google ML Kit to extract titles and prices from photos of receipts, reducing manual entry.

Real-time Currency Conversion: Integrated Retrofit to fetch live exchange rates (USD/EUR) via the Frankfurter API.

Data Visualization: Interactive PieChart (MPAndroidChart) to visualize spending habits by category.

Smart Search: Real-time filtering logic to find specific transactions instantly.

Robust Data Safety: Full Room Database integration with LiveData for persistent, offline-first storage.

Professional UX: Supports "Swipe-to-Delete" with an Undo safety net (Snackbar).

TECH STACK

Language: Java

Architecture: MVVM (Model-View-ViewModel)

Database: Room Persistence Library

Networking: Retrofit & GSON

ML: Google ML Kit (Text Recognition)

UI Components: RecyclerView (ListAdapter), Material Design 3, MPAndroidChart
