# Manual test checklist

Tested on: Android Emulator (Medium Phone, API 37). Date: 2026-12-03.

| # | Scenario | Expected | Result |
|---|---|---|---|
| 1 | Rotate the screen on Shelf, Search, Details, Settings, Add Book | Data and typed text stay | ✅ |
| 2 | Search with no internet → Retry after turning internet on | Error message, then results | ✅ |
| 3 | Search for nonsense ("zzzzqq") | "No books found" | ✅ |
| 4 | Add the same book twice from Search | Button shows "Added", no duplicate on the shelf | ✅ |
| 5 | Delete a book, then press Back | Returns to the shelf, book is gone | ✅ |
| 6 | Tap Back twice very fast on Details | Stays on the shelf | ❌ blank screen |
| 7 | Open a book's details | Book shows right away | ❌ "Book not found" flashed for a moment |
| 8 | Close the app completely and reopen | Shelf and theme are kept (Room + DataStore) | ✅ |
| 9 | Add Book with empty fields / wrong year | Error under each field, nothing saved | ✅ |
| 10 | Export shelf to a file, delete books, import the file | Books come back, Snackbar shows counts | ✅ |
| 11 | Import a file that is not a backup (e.g. a .txt) | Error message, app does not crash | ✅ |
| 12 | Import when some books are already on the shelf | Duplicates are skipped | ✅ |
| 13 | Open the file picker and press Back | Nothing happens, no crash | ✅ |
| 14 | Empty shelf | Message and a "Find books" button | ❌ no button |
| 15 | Tap a book, settings, statistics or search twice very fast | Screen opens once | ❌ opened twice, Back had to be pressed twice |