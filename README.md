# SimpleEssentials

SimpleEssentials is a lightweight Paper plugin providing core teleportation and home functionality without unnecessary
features or overhead.

It is designed for performance, minimal footprint, and predictable behavior.

---

## Features

### Player Homes

- Set multiple named homes
- Teleport to saved homes
- Overwrite existing homes safely
- Fast lookup using UUID-based storage
- Persistent storage using SQLite

### Teleport Requests

**Status: Not implemented — scheduled for future release**

These features are planned but are not available in the current version.

- `/tpa` request system
- `/tphere` request system
- `/tpaccept` and `/tpdeny`
- No teleport without explicit acceptance

### Administrator Features

- View other players' homes
- Teleport to other players' homes
- Permission-controlled access

---

## Technical Characteristics

- SQLite storage (no external database required)
- UUID-based persistence (safe against name changes)
- WAL journal mode enabled for performance
- No external dependencies
- No memory leaks or static Player references
- Fully compatible with modern Paper versions
- Built for Java 21+

---

## Installation

1. Download the latest `.jar` from Releases
2. Place it in your server's `plugins/` directory
3. Start or restart the server

The configuration file will be generated automatically on first launch.

---

## Configuration

You can customize the maximum number of homes per player in the `config.yml` file:

```yaml
# How many homes can players have
max-homes: 5

# Whether players can set homes in other dimensions
cross-dimension-homes: false
```

---

## Commands

### Player Commands

| Command            | Description                    |
|--------------------|--------------------------------|
| `/sethome <name>`  | Save current location          |
| `/home <name>`     | Teleport to home               |
| `/homes`           | List your homes                |
| `/delhome <name>`  | Delete a home                  |
| `/tpa <player>`    | Request teleport to player     |
| `/tphere <player>` | Request player teleport to you |
| `/tpaccept`        | Accept teleport request        |
| `/tpdeny`          | Deny teleport request          |

---

### Administrator Commands

| Command                 | Description                       |
|-------------------------|-----------------------------------|
| `/homes <player>`       | View another player's homes       |
| `/home <player> <name>` | Teleport to another player's home |

---

## Permissions

### Player Permissions

| Permission                  | Description             |
|-----------------------------|-------------------------|
| `simpleessentials.sethome`  | Set homes               |
| `simpleessentials.home`     | Teleport to homes       |
| `simpleessentials.homes`    | List homes              |
| `simpleessentials.delhome`  | Delete homes            |
| `simpleessentials.tpa`      | Send teleport request   |
| `simpleessentials.tphere`   | Request teleport to you |
| `simpleessentials.tpaccept` | Accept teleport         |
| `simpleessentials.tpdeny`   | Deny teleport           |

---

### Administrator Permissions

| Permission                      | Description                      |
|---------------------------------|----------------------------------|
| `simpleessentials.homes.others` | View other players' homes        |
| `simpleessentials.home.others`  | Teleport to other players' homes |

---

## Compatibility

- Paper 1.21+
- Java 21+
- Online mode supported
- Offline mode supported

---

## Storage

Homes are stored in:
plugins/SimpleEssentials/homes.db

SQLite database. No external database required.

---

## Building

1. Clone the repository
2. Run `./gradlew build`

Output:

build/libs/SimpleEssentials-x.x.jar


---

## License

This project is licensed under the GNU General Public License v3.0.

You may use, modify, and redistribute this software under the terms of the GPL-3.0 license.

Any derivative works must also be licensed under GPL-3.0 and must make source code publicly available.

See LICENSE file for full text.
