<div align="center">

# PinkFileManager

#### A softer way to manage your files.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━

**JAVA 11+**　 /　 **SWING UI**　 /　 **AES-256-GCM**

**ZERO DEPENDENCIES**　 /　 **MIT LICENSE**

━━━━━━━━━━━━━━━━━━━━━━━━━━━━

A desktop file manager written in pure Java, featuring a soft pink,  
beige, and sage green interface, all contained in a single source file.

**Created by Crystelle Villanueva**

<br>

[About](#about) · [Features](#features) · [Getting Started](#getting-started)  
[Screenshots](#screenshots) · [User Guide](#user-guide) · [Security](#security-notes)  
[FAQ](#faq) · [Project Structure](#project-structure) · [License](#license)

<br>

<img src="docs/01-landing.png" alt="PinkFileManager landing page" width="95%">

</div>

---

## About

<div align="center">

*File management doesn't have to look boring.*

</div>

PinkFileManager is a lightweight desktop application designed to make everyday file management more pleasant. It combines file organization, text editing, encryption, compression, and a secret vault in a single application.

Its interface uses soft pink, warm beige, and sage green to create a cozy and approachable desktop experience.

| | |
| :--- | :--- |
| **Purpose** | Manage, organize, protect, and compress files in one place. |
| **Audience** | Students, creatives, and everyday computer users. |
| **Technology** | Pure Java with Swing. |
| **Design** | Soft pastel colors and a switchable theme. |
| **Architecture** | Single source file with no external dependencies. |

---

## Design Identity

<div align="center">

### The Color Palette

| Soft Pink | Dusty Rose | Sage Green | Warm Beige |
| :---: | :---: | :---: | :---: |
| `#F8C8DC` | `#D9779F` | `#C9D8B6` | `#F5E9D8` |

*Soft tones, simple controls, and a comfortable workspace.*

</div>

---

## Features

| Category | Functionality |
| :--- | :--- |
| **File Management** | Create, open, edit, rename, and delete files and folders. |
| **File Operations** | Copy, cut, paste, and drag and drop items. |
| **Search** | Find files and inspect their properties. |
| **Encryption** | Password-based AES-256-GCM encryption with PBKDF2. |
| **Secret Vault** | Hide and unhide files through a dedicated vault. |
| **Compression** | Compress files into ZIP archives and extract them. |
| **Themes** | Switch between pink and green interface themes. |
| **Text Editor** | Open and edit text files directly within the application. |

---

## Getting Started

### Requirements

- JDK 11 or newer
- No external libraries
- No additional dependencies

### 01 — Check Java

```bash
java -version
```

### 02 — Run the Application

Open a terminal inside the project folder and execute:

```bash
java PinkFileManager.java
```

### 03 — Sign In

Use the following demonstration account:

| Username | Password |
| :---: | :---: |
| `admin` | `admin` |

> [!TIP]
> When using the application for the first time, test its features using copies of files in a temporary folder.

---

## Screenshots

<div align="center">

### Application Preview

*An overview of the application's interface and functionality.*

</div>

### 01 — File Manager

The main workspace for browsing, organizing, and managing files and folders.

<div align="center">
  <img src="docs/02-file-manager.png" alt="File manager interface" width="90%">
</div>

### 02 — Create a Folder

Create new folders directly from the application.

<div align="center">
  <img src="docs/03-create-folder.png" alt="Create folder dialog" width="85%">
</div>

### 03 — Text Editor

Open and edit text files without leaving the application.

<div align="center">
  <img src="docs/04-text-editor.png" alt="Built-in text editor" width="85%">
</div>

### 04 — File Encryption

Protect individual files using password-based encryption.

<div align="center">
  <img src="docs/05-encrypt.png" alt="File encryption dialog" width="85%">
</div>

### 05 — Secret Vault

Browse hidden files and restore them when needed.

<div align="center">
  <img src="docs/06-secret-vault.png" alt="Secret vault interface" width="85%">
</div>

### 06 — ZIP Compression

Bundle selected files and folders into a ZIP archive.

<div align="center">
  <img src="docs/07-compress-zip.png" alt="ZIP compression dialog" width="85%">
</div>

---

## User Guide

| Task | Instructions |
| :--- | :--- |
| **Encrypt** | Select a file, press **Encrypt**, and set a password. |
| **Decrypt** | Select the `.enc` file and press **Decrypt**. |
| **Hide** | Select items and press **Hide**. |
| **Unhide** | Press **Open Vault**, select items, and press **Unhide**. |
| **Compress** | Select items and press **Compress ZIP**. |
| **Extract** | Select a `.zip` file and press **Extract ZIP**. |

### Private File Workflow

Encrypt sensitive files before hiding them inside the vault.

```text
  Original File
       |
       v
  Set a Password
       |
       v
  Encrypted File (.enc)
       |
       v
  Secret Vault
```

To restore the original file, unhide it and decrypt it using the correct password.

> [!IMPORTANT]
> Hiding a file does not encrypt it. Always encrypt sensitive files before placing them inside the vault.

---

## Security Notes

> [!WARNING]
> Forgotten encryption passwords cannot be recovered. Deleting files is permanent. Always maintain backups of important files.

| Topic | Details |
| :--- | :--- |
| **Encryption** | AES-256-GCM with password-based key derivation using PBKDF2. |
| **Demo Login** | The `admin` / `admin` credentials are visible in the source code and are intended for demonstration only. |
| **Vault Location** | The vault is stored in the `.pinkvault` folder inside the user's home directory. |
| **Vault Password** | The password restriction applies within the application only. |
| **Hidden Files** | Files are not automatically encrypted when moved into the vault. |
| **File Size Limit** | Individual files up to 200 MB can be encrypted. |

---

## FAQ

<details>
<summary><b>Do I need to compile the application first?</b></summary>

<br>

No. JDK 11 and newer support running a single Java source file directly.

```bash
java PinkFileManager.java
```

</details>

<details>
<summary><b>Can I encrypt an entire folder?</b></summary>

<br>

Encryption operates on individual files. You can compress a folder into a ZIP archive first and then encrypt the archive, provided it does not exceed 200 MB.

</details>

<details>
<summary><b>Are files inside the secret vault encrypted?</b></summary>

<br>

No. The vault hides files within the application's interface, but it does not automatically encrypt them.

Encrypt sensitive files before hiding them.

</details>

<details>
<summary><b>Can someone access the vault outside the application?</b></summary>

<br>

Yes. Someone with access to your computer may access the `.pinkvault` directory directly.

The vault's application-level password is not a substitute for encryption.

</details>

<details>
<summary><b>What happens if I forget my encryption password?</b></summary>

<br>

The encryption password cannot be recovered. You will need a backup of the original file.

</details>

<details>
<summary><b>Does the application require external libraries?</b></summary>

<br>

No. PinkFileManager uses Java Swing and standard Java libraries.

</details>

---

## Project Structure

```text
PinkFileManager/
├── PinkFileManager.java
├── README.md
├── LICENSE
└── docs/
    ├── 01-landing.png
    ├── 02-file-manager.png
    ├── 03-create-folder.png
    ├── 04-text-editor.png
    ├── 05-encrypt.png
    ├── 06-secret-vault.png
    └── 07-compress-zip.png
```

| File | Description |
| :--- | :--- |
| `PinkFileManager.java` | Complete application source code. |
| `README.md` | Project documentation. |
| `LICENSE` | MIT License. |
| `docs/` | Application screenshots. |

---

## License

This project is released under the [MIT License](LICENSE).

---

<div align="center">

### PinkFileManager

*Simple. Organized. Personal.*

━━━━━━━━━━━━━━━━━━━━━━━━━━━━

**Crystelle Villanueva**

*Made with Java and a love for thoughtful design.*

</div>
