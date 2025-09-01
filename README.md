Label Printing Application

Overview

This is a Java Swing application designed to print customer codes and dates onto an existing A4 sticker sheet with pre-printed barcodes. It supports label selection, print preview, multi-page handling and tracks printed labels.
Features

Page & Grid Setup: 
Configurable A4 (210 × 297 mm) grid with rows, columns, margins and cell padding. Displays serial index, tick box, customer code and date (default DD/MM/YYYY, customizable format).

Label Selection: 
Select labels by range (Start/End Barcode) or specific positions. Visual indicators for selectable, printed and unprinted labels.

Customer Code & Date: 
Global inputs for customer code and date (defaults to today), with optional per-label overrides.

Print Preview & Printing: 
Shows accurate A4 preview with pagination for multi-page jobs. Marks printed labels post-print.

Printed Status Tracking: 
Persists printed status, marks printed labels (greyed out with ✅), shows "REPRINT" watermark.

Start & End Barcode: 
Inputs for range-based selection, supporting large multi-page ranges.

Multiple Pages: 
Generates additional A4 pages with consistent grid and margins as needed.
