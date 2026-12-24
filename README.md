# ✿ PinkFileManager

A soft, simple and secure home for your files. A desktop file manager written in pure Java (Swing), in a light pink and beige green theme, contained in a single source file.

**Created by Crystelle Villanueva**

![Landing page](docs/01-landing.png)

## About

- **Purpose:** manage files and folders, and protect, hide and compress them in one place.
- **Who it’s for:** students, creatives and everyday computer users.
- **Why it was created:** to show that file management can be friendly and lovely to look at while still keeping private files protected.

## Features

- Create, open, edit, rename and delete files and folders
- Copy, cut, paste, drag and drop, search and properties
- Password-based file encryption (AES-256-GCM, PBKDF2)
- Secret vault with hide and unhide
- ZIP compression and extraction
- Pink and green theme switch

## Getting started

Requires JDK 11 or newer. No other libraries are needed.

```bash
java PinkFileManager.java
```

Demo login: username `admin`, password `admin`.

## Screenshots

### File manager
![File manager](docs/02-file-manager.png)

### Create a folder
![Create folder](docs/03-create-folder.png)

### Edit a text file
![Text editor](docs/04-text-editor.png)

### Encrypt a file
![Encrypt](docs/05-encrypt.png)

### Secret vault
![Secret vault](docs/06-secret-vault.png)

### Compress to ZIP
![Compress to ZIP](docs/07-compress-zip.png)

## How to use

| Task | Steps |
| --- | --- |
| Encrypt | Select a file, press **Encrypt** and set a password. |
| Decrypt | Select the `.enc` file and press **Decrypt**. |
| Hide | Select items and press **Hide**. |
| Unhide | Press **Open Vault**, select items, then **Unhide**. |
| Compress | Select items and press **Compress ZIP**. |
| Extract | Select a `.zip` file and press **Extract ZIP**. |

## Security notes

- The `admin` / `admin` login is for demonstration only and is visible in the source code. It does not protect your files.
- The vault is a `.pinkvault` folder in your home directory. Its password only applies inside this app, and the files in it are not encrypted. Encrypt sensitive files before hiding them.
- Encryption works on single files up to 200 MB. A forgotten password cannot be recovered.
- Deleting is permanent. Keep backups of important files.

## Project structure

```
├── PinkFileManager.java
├── README.md
├── LICENSE
└── docs/        screenshots
```

## License

Released under the [MIT License](LICENSE).
