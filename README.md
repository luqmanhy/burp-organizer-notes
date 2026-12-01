# Organizer Notes

A Burp Suite extension that streamlines note-taking during penetration testing. Create categorized notes, then attach them as annotations when sending HTTP requests to Burp Organizer.

## Features

- Create, edit, delete, search, and sort categorized notes from the **OrgNotes** tab.
- Attach a note to selected requests from the context menu and send them to Organizer.
- Pick a note with a hotkey in the HTTP message editor:
  - macOS: `Cmd+Option+O`
  - Windows/Linux: `Ctrl+Alt+O`
- Pin frequently used notes. The picker shows pinned and recently used notes first.
- Configure the extension in **Burp Settings → Organizer Notes**:
  - Hotkey
  - Default category
  - Delete confirmation
  - Context menu preview length
  - Automatic JSON backup
- Import and export notes as JSON.

## Requirements

- Burp Suite Professional or Community Edition with Montoya API support (built against Montoya API 2025.6).

## Installation

### From the BApp Store

Install **Organizer Notes** directly from Burp: **Extensions → BApp Store**.

### Manual installation

1. Download the latest JAR from [Releases](https://github.com/luqmanhy/burp-organizer-notes/releases).
2. Open Burp Suite.
3. Go to **Extensions → Installed → Add**.
4. Set **Extension type** to **Java**.
5. Select the JAR file and click **Next**.
6. A new **OrgNotes** tab should appear.

## Usage

### Managing notes

1. Open the **OrgNotes** tab.
2. Use **Manage Categories** to create categories.
3. Use **Add Note**, **Edit Note**, and **Delete Notes** to manage notes.
4. Use the search field to filter by note text or category. Click a column header to sort.

### Sending notes to Organizer

1. Right-click one or more HTTP requests in Burp.
2. Select a note from the categorized context menu.
3. The selected requests are sent to Organizer with the note attached as an annotation.

Existing annotations are preserved, and the selected note is appended.

### Hotkey picker

1. Focus a request in the HTTP message editor, such as Repeater.
2. Press `Cmd+Option+O` on macOS or `Ctrl+Alt+O` on Windows/Linux.
3. Search for a note, optionally pin or unpin it, and click **Send**.

The hotkey is available in the HTTP message editor context. Context menu actions support multiple selected requests.

### Settings and backup

Open **Burp Settings**, search for **Organizer Notes**, and configure the hotkey, default category, delete confirmation, context menu preview length, and automatic JSON backup.

Automatic backup writes notes to a JSON file in the background. The default path is `~/organizer-notes-backup.json` and can be changed in the settings panel.

## Screenshots

<p align="center">
<a href="https://github.com/luqmanhy/burp-organizer-notes"><img src="/static/orgnotes-1.png" alt="Organizer Notes"></a><br>
<a href="https://github.com/luqmanhy/burp-organizer-notes"><img src="/static/orgnotes-2.png" alt="Organizer Notes"></a><br>
<a href="https://github.com/luqmanhy/burp-organizer-notes"><img src="/static/orgnotes-3.png" alt="Organizer Notes"></a><br>
</p>

## Contributing

Contributions are welcome. Submit [Pull Requests](https://github.com/luqmanhy/burp-organizer-notes/pulls) or report [Issues](https://github.com/luqmanhy/burp-organizer-notes/issues).

## License

This project is licensed under the [MIT License](https://opensource.org/license/mit). See the full license text in the repository: [LICENSE](https://github.com/luqmanhy/burp-organizer-notes/blob/main/LICENSE).
