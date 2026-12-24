<div align="center">

![✿ PinkFileManager](docs/banners/header.svg)

![Java](https://img.shields.io/badge/Java-11%2B-e75a8d?style=for-the-badge)
![UI](https://img.shields.io/badge/UI-Swing-8fae7a?style=for-the-badge)
![Encryption](https://img.shields.io/badge/Encryption-AES--256--GCM-d9779f?style=for-the-badge)
![Dependencies](https://img.shields.io/badge/Dependencies-none-a3b88c?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-c9a66b?style=for-the-badge)

A desktop file manager written in pure Java (Swing), dressed in light pink and beige green,<br>and contained in a single source file.

**Created by Crystelle Villanueva** 🌷

[🌸 About](#about) · [🌿 Features](#features) · [🚀 Start](#start) · [📸 Screens](#screens) · [📖 Guide](#guide) · [🔐 Security](#security) · [❓ FAQ](#faq)

</div>

![Landing page](docs/01-landing.png)

<a id="about"></a>

![🌸 About](docs/banners/about.svg)

| | |
| --- | --- |
| 🎯 **Purpose** | Manage files and folders, and protect, hide and compress them in one place. |
| 👩‍🎨 **Who it’s for** | Students, creatives and everyday computer users. |
| 💗 **Why it exists** | To show that file management can be friendly and lovely to look at while still keeping private files protected. |

<a id="features"></a>

![🌿 Features](docs/banners/features.svg)

| Area | What you can do |
| --- | --- |
| 🗂️ **Organize** | Create, open, edit, rename and delete files and folders |
| ✂️ **Move around** | Copy, cut, paste, and drag and drop |
| 🔎 **Find and inspect** | Search and view properties |
| 🔐 **Protect** | Password-based file encryption (AES-256-GCM, PBKDF2) |
| 🙈 **Hide** | Secret vault with hide and unhide |
| 🗜️ **Compress** | ZIP compression and extraction |
| 🎨 **Personalize** | Pink and green theme switch |

<a id="start"></a>

![🚀 Getting started](docs/banners/start.svg)

**You need:** JDK 11 or newer. No other libraries.

**1. Check your Java version**

```bash
java -version
```

**2. From the project folder, run the app**

```bash
java PinkFileManager.java
```

**3. Sign in with the demo account**

| Username | Password |
| :---: | :---: |
| `admin` | `admin` |

> 🌱 **First time?** Try everything on copies of files in a test folder.

<a id="screens"></a>

![📸 Screenshots](docs/banners/screens.svg)

### 🗂️ File manager
Your main space for browsing and managing files.

![File manager](docs/02-file-manager.png)

### 📁 Create a folder
Start a new folder to keep things tidy.

![Create a folder](docs/03-create-folder.png)

### 📝 Edit a text file
Open and edit text without leaving the app.

![Edit a text file](docs/04-text-editor.png)

### 🔐 Encrypt a file
Set a password to lock a file.

![Encrypt a file](docs/05-encrypt.png)

### 🙈 Secret vault
See hidden items and bring them back.

![Secret vault](docs/06-secret-vault.png)

### 🗜️ Compress to ZIP
Bundle selected items into one archive.

![Compress to ZIP](docs/07-compress-zip.png)


<a id="guide"></a>

![📖 How to use](docs/banners/guide.svg)

| Task | Steps |
| --- | --- |
| 🔒 Encrypt | Select a file, press **Encrypt** and set a password. |
| 🔓 Decrypt | Select the `.enc` file and press **Decrypt**. |
| 🙈 Hide | Select items and press **Hide**. |
| 👀 Unhide | Press **Open Vault**, select items, then **Unhide**. |
| 🗜️ Compress | Select items and press **Compress ZIP**. |
| 📦 Extract | Select a `.zip` file and press **Extract ZIP**. |

### 💞 Keeping a private file safe
Encrypt first, then hide. Hiding alone does not encrypt.

```mermaid
flowchart LR
    A[📄 Your file] -->|Encrypt| B[🔐 .enc file]
    B -->|Hide| C[🙈 Secret vault]
    C -->|Unhide| D[🔐 .enc file]
    D -->|Decrypt| E[📄 Your file]
    classDef pink fill:#f8c8dc,stroke:#8a2d56,color:#4a1830
    classDef green fill:#c9d8b6,stroke:#3f5a36,color:#22331d
    class A,E pink
    class B,C,D green
```

<a id="security"></a>

![🔐 Security notes](docs/banners/security.svg)

> [!WARNING]
> A forgotten encryption password **cannot be recovered**, and deleting is **permanent**. Keep backups of important files.

| Topic | What to know |
| --- | --- |
| 🔑 Demo login | `admin` / `admin` is for demonstration only and is visible in the source code. It does not protect your files. |
| 🗄️ Vault | A `.pinkvault` folder in your home directory. Its password only applies inside this app. |
| 👁️ Hidden files | Files in the vault are **not encrypted**. Encrypt sensitive files before hiding them. |
| 📏 Size limit | Encryption works on single files up to 200 MB. |

<a id="faq"></a>

![❓ FAQ](docs/banners/faq.svg)

<details>
<summary><b>Do I need to compile it first?</b></summary>

No. JDK 11 and newer can run a single source file directly.

</details>

<details>
<summary><b>Can I encrypt a whole folder at once?</b></summary>

Encryption works on single files. You could compress the folder to ZIP first, then encrypt the ZIP if it is 200 MB or less.

</details>

<details>
<summary><b>Is a hidden file safe from other people?</b></summary>

Not by itself. Someone with access to your computer can open the `.pinkvault` folder outside the app.

</details>

<details>
<summary><b>I forgot my encryption password.</b></summary>

It cannot be recovered. Use a backup copy if you have one.

</details>


<a id="structure"></a>

![🌳 Project structure](docs/banners/structure.svg)

```
PinkFileManager/
├── PinkFileManager.java   # the whole application
├── README.md              # you are here
├── LICENSE                # MIT License
└── docs/
    ├── banners/           # section banners
    └── 01 to 07 *.png     # screenshots
```

<a id="license"></a>

![📜 License](docs/banners/license.svg)

Released under the [MIT License](LICENSE).

<div align="center">

✿ Made with care by **Crystelle Villanueva** ✿

</div>
