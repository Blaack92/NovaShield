# 🛡️ NovaShield

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.x-brightgreen)
![Paper](https://img.shields.io/badge/Paper-Compatible-blue)
![Java](https://img.shields.io/badge/Java-17-orange)
![Status](https://img.shields.io/badge/Status-Active-success)
![License](https://img.shields.io/badge/License-GPL--3.0-lightgrey)

**NovaShield** is a  **Paper plugin** that adds a **configurable protection / knockback shield system** to Minecraft servers.

It is designed to be **modern, modular, and highly customizable**, with a strong focus on **performance** and **clean architecture**.

---

## ✨ Features

- 🛡️ **Shield / Forcefield system**
- ⚙️ **Fully configurable radius & strength**
- 👥 **Permission-based access**
- 🔄 **Per-player or global behavior**
- 🚀 **Paper 1.21.x optimized**
- 🧠 **Event-based (no heavy tick loops)**
- 📉 **Low performance impact**
- 🔌 **Modular & extendable design**

---

## 🎯 Use cases

NovaShield is perfect for:

- Spawn protection zones
- PvP safe areas
- AFK protection
- Admin / staff shields
- Boss arenas or event zones
- Custom gameplay mechanics

---

## 📦 Requirements

- **Paper** (recommended)
- **Minecraft 1.21.x**
- **Java 17**
- *(No client mods required)*

---

## ⚙️ Commands

| Command            | Description                     |
| ------------------ | ------------------------------- |
| /novashield        | Show NovaShield status and help |
| /novashield toggle | Enable or disable your shield   |
| /novashield on     | Force-enable the shield         |
| /novashield off    | Force-disable the shield        |
| /novashield reload | Reload the plugin configuration |
| /novashield info   | Show current shield settings    |


---

## 🔐 Permissions

| Permission        | Description                                 |
| ----------------- | ------------------------------------------- |
| novashield.use    | Base permission to use NovaShield           |
| novashield.toggle | Allow toggling the shield                   |
| novashield.bypass | Bypass shield effects (immune to knockback) |
| novashield.admin  | Admin permission (reload, full access)      |
| novashield.*      | Full access to all NovaShield features      |


> 💡 If `novashield.use` is not granted, the player cannot use NovaShield at all.


---

```
⚙️ Configuration (example)
```text
shield:
  enabled: true
  radius: 5.0
  knockback-strength: 1.5
  affect-players: true
  affect-mobs: false
```
---

🧱 Architecture
---

NovaShield follows modern plugin best practices:

    Manager-based architecture

    Event-driven logic

    Minimal scheduler usage

    No constant inventory or entity polling

    Clear separation of concerns:

        core

        manager

        command

        config

        util
---

🚀 Performance

    No permanent tick tasks

    Uses Paper API where possible

    Cached calculations

    Safe main-thread usage

    Designed for large servers
---

📜 License
---

This project is licensed under the GPL-3.0 License.
See the LICENSE file for details.
⭐ Credits

> 💡    Blaack92 – concept, development, architecture

If you like this project, consider giving it a ⭐ on GitHub!

------------------------
⭐ Credits
------------------------
- **Blaack92** – Development, maintenance & support
- **PaperMC** – Server API

If you like this plugin, feel free to leave a ⭐ on GitHub!


If you like this plugin, consider leaving a ⭐ on GitHub or a rating on SpigotMC!


---
📦 All My Resources
---
You can find all my released plugins and resources here:

👉 SpigotMC Profile:
https://www.spigotmc.org/resources/authors/mr_sicilian0.839971/

---
☕ Support the Development
---
If you enjoy my plugins and want to support future updates, you can buy me a coffee ❤️

👉 Ko-fi:
https://ko-fi.com/blaack

Every support helps and is greatly appreciated!

---