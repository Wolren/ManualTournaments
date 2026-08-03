# ManualTournaments — Agent Reference

Spigot/Paper tournament plugin. Brackets, fights, kits, arenas, MySQL persistence.

## Project Info

- **Build:** Maven + Shade (Java 8 target, JDK 21 for Paper API)
- **Path:** `D:/Projects/java/minecraft/ManualTournaments`
- **API:** Paper 1.21.11-R0.1-SNAPSHOT
- **Group:** net.flex
- **Version:** 1.5.1

## Build Commands

```bash
# Quick compile
cd "D:/Projects/java/minecraft/ManualTournaments"
JAVA_HOME="C:/Program Files/Java/jdk-21" \
  "/c/Users/Wildbot/AppData/Local/Programs/IntelliJ IDEA Ultimate/plugins/maven/lib/maven3/bin/mvn.cmd" \
  compile

# Full package with shade
JAVA_HOME="C:/Program Files/Java/jdk-21" \
  "/c/Users/Wildbot/AppData/Local/Programs/IntelliJ IDEA Ultimate/plugins/maven/lib/maven3/bin/mvn.cmd" \
  package
```

## Architecture

- **TournamentManager** — singleton with YAML persistence (phase machine: REGISTRATION → IN_PROGRESS → FINISHED/CANCELLED)
- **Fight system** — `FightContext.onFightEnd` for auto-progression between bracket rounds
- **Configurable per tournament** — arena, kit, teamSize, matchTimeout, prize commands
- **Message config** — `{placeholder}` substitution via `tmsg()`
- **MySQL** — connector-java shaded into jar
- **PlaceholderAPI** — server provides at runtime (provided scope)

## Key Patterns

- Static mutable state for Bukkit event model (single-threaded, acceptable)
- Feature detection via try-catch, not version checks
- Reflection for removed classes (Potion API in 1.13+)
- Cross-version compat back to 1.8
- Lombok for boilerplate (provided scope only)

## Load skills

When working on this project, load `minecraft-mod-dev` and `ci-github-workflows` skills from `.opencode/skills/`.
