# NFSU2 Save Editor

A desktop GUI application for editing **Need for Speed Underground 2** save files. Built with Java Swing, it lets you modify player stats directly in the binary save file with automatic backups and a built-in hex viewer.

## Features

- Edit money, reputation, level, races won/lost
- One-click MAX buttons for quick stat boosts
- Automatic timestamped backup before every save
- Hex viewer focused on the edited offsets
- Full save analysis report
- Offset search tool — scan the file for any value to discover unknown offsets

## Versions

| File | Language | Fields |
|---|---|---|
| `NFSU2SaveEditor.java` | Portuguese | Money, reputation, level, races won/lost |
| `NFSU2SaveEditorV2.java` | English | Money only (simplified) |

## Requirements

- Java JDK 8 or higher
- No external dependencies — uses only the standard Java SE library

## Build & Run

```bash
# Compile the Portuguese version
javac NFSU2SaveEditor.java
java NFSU2SaveEditor

# Compile the English version
javac NFSU2SaveEditorV2.java
java NFSU2SaveEditorV2
```

## How to Use

1. Click **Open Save** and select your NFSU2 save file (no extension, or `.usr`)
2. The current values load automatically into the **Edit** tab
3. Change any field — use **MAX** buttons for quick fills
4. Click **Apply Changes** to write the values into memory
5. Click **Save File** to write to disk (a `.backup` file is created automatically)
6. Load the save in-game to verify

### Finding Unknown Offsets

Use the **Search Offsets** tab to locate where any value lives in the file:

1. Note a value in-game (e.g. your current cash: `$1150`)
2. Enter that number and click **Search**
3. The tool lists every offset that holds that value in Int32, Int16, or Byte format
4. Change the value in-game, search again — the offset that changed is the one you want

## Known Offsets

All offsets are little-endian Int32 (4 bytes).

| Field | Offset | Status |
|---|---|---|
| Money | `0xA16A` | Confirmed |
| Reputation | `0xA16E` | Estimated |
| Level | `0xA172` | Estimated |
| Races Won | `0xA176` | Estimated |
| Races Lost | `0xA17A` | Estimated |

> NFSU2 save files have **no checksum** — files can be edited directly without recalculating any hash.

## Project Structure

```
nfsu2/
├── NFSU2SaveEditor.java      # Full-featured editor (Portuguese UI)
├── NFSU2SaveEditorV2.java    # Simplified editor (English UI)
├── MTH                       # Example NFSU2 save file
└── MTH.*.backup              # Auto-generated backup files
```

## License

This project is licensed under the [MIT License](LICENSE). Need for Speed Underground 2 is a trademark of Electronic Arts.
