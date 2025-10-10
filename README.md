Java program that downloads PDF reports from URLs listed in a `.csv` file.  
It automatically handles fallback links, skips already downloaded files, and runs downloads in parallel using multiple threads.


## Features

- Reads a `.csv` file with dynamic URLs  
- Uses multiple threads for faster downloading  
- Automatically creates an `output/pdf/` folder if it doesn’t exist  
- Skips files that are already downloaded (checks by filename)  
- Reports which files were downloaded or skipped  
- Works with **Javalin Context** for easy web output  



## How it works

1. The program reads URLs from the `.csv` file (columns 37 and 38).
2. It tries the primary link first; if that fails, it uses the fallback.
3. Each file is saved in the `output/pdf/` folder.
4. If a file with the same name already exists, it is **skipped**.
5. Results are collected and shown via `ctx.result(...)`.

---

## Running the program

1. Place your `.csv` file in the `src/data/` folder.
2. Run the program from your IDE or terminal (it uses `System.getProperty("user.dir")` for paths).
3. After running, the downloaded PDFs will appear in: '/output/pdf/'


## Requirements

- Java 17 or higher  
- Javalin library (for handling the `Context` object)
- Internet connection (for downloads)
