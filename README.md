# LouKey

What if a cat typed your passwords? LouKey is an offline password generator for IntelliJ IDEA. A LoubaLab experiment by Issa Loubani.

<p align="center">
  <img src="docs/media/quick-generate.gif" width="728" alt="In IntelliJ IDEA, right-click after PASSWORD= and choose LouKey → Quick Generate. Lou types a disposable example password. One undo clears it.">
</p>

**Quick Generate** inserts plain text at the caret. The demo uses a throwaway value. Keep real passwords out of version control.

## Generate without editing a file

Choose **LouKey → Open LouKey…** to generate a masked password in a popup. Reveal it or copy it when you're ready.

<p align="center">
  <a href="docs/media/loukey.mp4"><img src="docs/media/demo.gif" width="544" alt="Lou wakes up and types a masked 24-character password, then works three times as hard for 96 characters."></a>
</p>

<p align="center">
  <a href="docs/media/loukey.mp4"><strong>Hear Lou type · 7-second MP4 with 8-bit sound</strong></a>
</p>

<details>
<summary>Compare the dark and light themes</summary>

| 24 characters · Typing | 96 characters · Finished |
| --- | --- |
| ![Lou at the keyboard in the dark popup](docs/media/typing.png) | ![Lou celebrating in the light popup](docs/media/finished.png) |

These previews use LouKey’s Swing controls. The exact styling depends on your IDE theme.

</details>

## Using LouKey

Right-click in the editor or on a file in the Project view and open the **LouKey** menu. It is also under **Tools**.

- **Quick Generate** makes Lou appear at the caret and type a password into the file. A right-click puts the caret at the mouse. One undo removes the text. It appears only when an editor is active.
- **Open LouKey…** opens a small window where you can generate, reveal and copy a password without touching your file.
- **Settings…** sets the length (8 to 128) and character groups for both, and turns Lou's sounds on or off.

## Build and test

You need Windows and IntelliJ IDEA 2026.2 or later. The script uses the IDE's own Java and libraries, and downloads nothing.

```powershell
powershell -ExecutionPolicy Bypass -File build.ps1
```

If the IDE is not in `%LOCALAPPDATA%\Programs\IntelliJ IDEA`, add `-Idea "C:\path\to\IntelliJ IDEA"`.

The script compiles, runs the tests and writes `build\LouKey-0.2.0.jar`. To try it, open **Settings | Plugins**, click the gear, choose **Install Plugin from Disk** and select the jar.

## How it works

- Java `SecureRandom.nextInt(bound)` picks each character without modulo bias. If a selected group is missing, the whole password is drawn again, so every valid password is equally likely.
- Lou's animation receives only the password length. It has no part in the randomness.
- Lou's typing and finish sounds are bundled and play on their own thread. Closing the popup or generating again stops them. Without an audio device, LouKey stays silent.
- LouKey has no network or logging code. It saves only your length, character group and sound choices, never a password.
- Quick Generate puts the password in your file as plain text, so the editor's undo history, autosave and Local History can keep it. Be careful not to commit a secret.
- A copied password stays on the system clipboard until something replaces it. Windows clipboard history may keep it if you have that turned on.

## License

[MIT](LICENSE)
