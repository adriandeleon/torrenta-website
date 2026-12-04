// Generates src/lib/commands.ts (the Keybindings page, the palette demo) and src/lib/version.ts
// from a Torrenta checkout: every registered command, which is every dotted command.<id> key of
// messages.properties (KBD-03; CommandCatalogueTest holds the catalogue to the registry), with that
// key as its title; its chords from the Command records in MainWindow.buildCommands() and the
// default keymap (keymaps/cua.json, KBD-09); and the pom's version.
//
//   java scripts/GenCommands.java [/path/to/torrenta]
//
// The checkout is the argument, else $TORRENTA_REPO, else ../torrenta. Run it from the site's root.
// A JDK 25 compact source file (JEP 512): no build step, nothing outside java.base.
//
// Each command's row on the Keybindings page is anchored by its id, which is what the app's palette
// help key opens (PAL-08: AppInfo.commandDocs, https://torrenta-project.dev/keybindings#<id>), so
// every command has a row, chord or not.

static final Path OUT = Path.of("src/lib");

// The window's commands, grouped as the menus are, in the page's order. The menus are built from
// helpers shared with the context menu, so the source cannot answer this reliably. Every other
// command lands in a group by its id (autoGroup): the tabs' and dialogs' context menus, the filters,
// the Settings rows by page. One that fits nowhere lands in "Other" and is reported, so a new
// command is never silently dropped.
static final LinkedHashMap<String, List<String>> GROUPS = groups();

// A compact source file has no static initialiser blocks, hence the method.
static LinkedHashMap<String, List<String>> groups() {
    var GROUPS = new LinkedHashMap<String, List<String>>();
    GROUPS.put(
            "Adding torrents",
            List.of(
                    "file.create",
                    "file.open",
                    "file.addMagnet",
                    "file.addFromClipboard",
                    "file.importFromClient",
                    "torrent.newVersion"));
    GROUPS.put(
            "The selection",
            List.of(
                    "torrent.pauseResume",
                    "torrent.forceResume",
                    "torrent.recheck",
                    "torrent.reannounce",
                    "torrent.sequential",
                    "torrent.superSeed",
                    "torrent.limits",
                    "torrent.setLocation",
                    "torrent.chooseFiles",
                    "torrent.rename",
                    "torrent.export",
                    "torrent.openFolder",
                    "torrent.remove",
                    "torrent.removeWithData",
                    "edit.undo",
                    "edit.selectAll"));
    GROUPS.put("Queue", List.of("torrent.queue.top", "torrent.queue.up", "torrent.queue.down", "torrent.queue.bottom"));
    GROUPS.put(
            "Categories and tags", List.of("torrent.setCategory", "torrent.editTags", "torrent.manageCategories"));
    GROUPS.put(
            "Copy",
            List.of("torrent.copyName", "torrent.copyHash", "torrent.copyMagnet", "torrent.copyUpdatableLink"));
    GROUPS.put(
            "Views",
            List.of(
                    "view.transfers",
                    "view.search",
                    "search.clear",
                    "view.rss",
                    "view.next",
                    "view.previous",
                    "rss.runRules"));
    GROUPS.put(
            "The window",
            List.of(
                    "palette.show",
                    "filter.focus",
                    "filter.saveView",
                    "view.focusSidebar",
                    "view.focusNextRegion",
                    "view.focusPreviousRegion",
                    "tool.sidebar",
                    "view.sidebarSide",
                    "tool.detail",
                    "view.detailSide",
                    "view.toggleToolbar",
                    "view.toggleStatusBar",
                    "view.toggleSimple",
                    "view.toggleDensity",
                    "view.density.comfortable",
                    "view.density.compact",
                    "view.zoomIn",
                    "view.zoomOut",
                    "view.zoomReset"));
    GROUPS.put("Logs and statistics", List.of("view.eventLog", "view.messageLog", "view.statistics", "view.debugLog"));
    GROUPS.put(
            "Application",
            List.of(
                    "app.settings",
                    "speed.toggleAlternative",
                    "engine.switchProfile",
                    "engine.retry",
                    "app.syncNow",
                    "app.exportConfiguration",
                    "app.importConfiguration",
                    "app.quit"));
    GROUPS.put(
            "Help",
            List.of(
                    "help.documentation",
                    "help.keyboardShortcuts",
                    "help.checkForUpdates",
                    "help.downloadUpdate",
                    "help.skipUpdate",
                    "help.reportProblem",
                    "help.pauta",
                    "help.about"));
    return GROUPS;
}

// The group of a command no curated group names, by its id's first segment; null for none.
static String autoGroup(String id, Properties messages) {
    String first = id.substring(0, id.indexOf('.'));
    return switch (first) {
        case "filter" -> "Filters and saved views";
        case "files" -> "Files tab";
        case "peers" -> "Peers tab";
        case "trackers", "webSeeds" -> "Trackers tab";
        case "detailLog" -> "Log tab";
        case "search" -> "Search";
        case "rss" -> "RSS";
        case "debugLog", "eventLog", "messageLog" -> "Log windows";
        case "addDialog", "tags", "import", "rule" -> "Dialogs";
        case "settings" -> settingsGroup(id, messages);
        default -> null;
    };
}

// A Settings row's command by its page: settings.<segment>.…, the page's title from the catalogue.
static String settingsGroup(String id, Properties messages) {
    String segment = id.split("\\.")[1];
    String page = switch (segment) {
        case "keys" -> "keyboard";
        case "watch" -> "watchFolders";
        case "providers", "definitions" -> "search";
        case "feeds", "rules" -> "rss";
        case "categories", "tags" -> "labels";
        case "profiles" -> "engine";
        default -> segment;
    };
    String title = messages.getProperty("settings." + page + ".title");
    return title == null ? null : "Settings: " + title;
}

// Keys reached by more than the command's own chord: keymap entries that are not commands of their
// own (the view digits, the omnibox's Ctrl+F, the palette's M-x), by the command they reach.
static final Map<String, List<String>> EXTRA_KEYS = Map.of(
        "view.transfers", List.of("view.number.1"),
        "view.search", List.of("view.number.2"),
        "view.rss", List.of("view.number.3"),
        "filter.focus", List.of("filter.find"),
        "palette.show", List.of("palette.metaX"));

// Chords no keymap moves (ui.Chords.FIXED): Select All is the list's own Ctrl+A.
static final Map<String, List<String>> FIXED = Map.of("edit.selectAll", List.of("Shortcut", "A"));

record Cmd(String id, String title, List<List<String>> keys) {}

void main(String[] args) throws IOException {
    Path repo = Path.of(args.length > 0
                    ? args[0]
                    : Objects.requireNonNullElse(System.getenv("TORRENTA_REPO"), "../torrenta"))
            .toAbsolutePath()
            .normalize();
    Path window = repo.resolve("src/main/java/com/torrenta/ui/MainWindow.java");
    Path catalogue = repo.resolve("src/main/resources/com/torrenta/i18n/messages.properties");
    if (!Files.exists(window)) {
        System.err.println("No Torrenta checkout at " + repo + " (pass its path, or set TORRENTA_REPO)");
        System.exit(1);
    }

    Properties messages = new Properties();
    try (Reader r = Files.newBufferedReader(catalogue, StandardCharsets.UTF_8)) {
        messages.load(r);
    }
    Path keymaps = repo.resolve("src/main/resources/com/torrenta/keymaps");
    KEYMAP.putAll(keymap(
            Files.readString(keymaps.resolve("cua.json")), Files.readString(keymaps.resolve("cua.mac.json"))));
    KEYMAP.putAll(FIXED);

    // Every command, in the catalogue's order: a dotted command.<id> key that is not a .desc. The few
    // undotted command.* keys are words the window uses elsewhere (CommandCatalogueTest's list).
    List<String> ids = new ArrayList<>();
    try (var lines = Files.lines(catalogue, StandardCharsets.UTF_8)) {
        Matcher key = Pattern.compile("^command\\.([^=\\s]+)\\s*=").matcher("");
        for (String line : (Iterable<String>) lines::iterator) {
            if (!key.reset(line).find()) continue;
            String id = key.group(1);
            if (id.contains(".") && !id.endsWith(".desc")) ids.add(id);
        }
    }

    // The chords: the Command records of buildCommands() and menuCommands(), up to the Settings table's.
    String source = Files.readString(window);
    int start = source.indexOf("private List<Command> buildCommands()");
    int end = source.indexOf("private List<Command> settingsTableCommands(", start);
    if (start < 0 || end < 0) throw new IllegalStateException("buildCommands() not found in " + window);
    String body = source.substring(start, end);
    List<String> warnings = new ArrayList<>();
    Map<String, List<List<String>>> keysById = new HashMap<>();
    for (int at = body.indexOf("new Command("); at >= 0; at = body.indexOf("new Command(", at + 1)) {
        List<String> a = arguments(body, at + "new Command(".length());
        String id = unquote(a.get(0));
        if (id == null) continue; // "filter.show." + status.key(): titled by the catalogue all the same
        if (!ids.contains(id)) warnings.add("a Command with no command." + id + " in the catalogue");
        // (id, chord, enabled, run) or (id, chord, hint, enabled, run): the hint is what the menus show
        // for a key the scene or the list handles itself.
        List<List<String>> keys = new ArrayList<>();
        List<String> accelerator = chord(a.get(1), messages);
        if (accelerator != null) keys.add(accelerator);
        List<String> hint = a.size() == 5 ? chord(a.get(2), messages) : null;
        if (hint != null && !keys.contains(hint)) keys.add(hint);
        keysById.put(id, keys);
    }

    Map<String, Cmd> byId = new LinkedHashMap<>();
    for (String id : ids) {
        String title = messages.getProperty("command." + id).replace("{0}", "Torrenta");
        List<List<String>> keys = new ArrayList<>(keysById.getOrDefault(id, List.of()));
        for (String extra : EXTRA_KEYS.getOrDefault(id, List.of())) {
            List<String> k = KEYMAP.get(extra);
            if (k == null) throw new IllegalStateException("no keymap entry " + extra);
            if (!keys.contains(k)) keys.add(k);
        }
        byId.put(id, new Cmd(id, title, keys));
    }

    LinkedHashMap<String, List<Cmd>> groups = new LinkedHashMap<>();
    Set<String> grouped = new HashSet<>();
    for (var group : GROUPS.entrySet()) {
        List<Cmd> cmds = new ArrayList<>();
        for (String id : group.getValue()) {
            Cmd c = byId.get(id);
            if (c == null) {
                warnings.add("grouped but no longer a command: " + id);
                continue;
            }
            cmds.add(c);
            grouped.add(id);
        }
        groups.put(group.getKey(), cmds);
    }
    // The other groups in the page's order: the tabs, the windows and dialogs, then the Settings pages
    // in the window's order. A group with no command is left out when written.
    for (String g : List.of(
            "Filters and saved views",
            "Search",
            "RSS",
            "Files tab",
            "Peers tab",
            "Trackers tab",
            "Log tab",
            "Log windows",
            "Dialogs")) groups.put(g, new ArrayList<>());
    for (String page : List.of(
            "general",
            "keyboard",
            "adding",
            "watchFolders",
            "automation",
            "search",
            "rss",
            "sync",
            "remote",
            "labels",
            "engine",
            "connection",
            "protocol",
            "ipFilter",
            "speed",
            "queue")) {
        String title = messages.getProperty("settings." + page + ".title");
        if (title != null) groups.put("Settings: " + title, new ArrayList<>());
    }
    List<Cmd> other = new ArrayList<>();
    for (Cmd c : byId.values()) {
        if (grouped.contains(c.id())) continue;
        String g = autoGroup(c.id(), messages);
        if (g == null) {
            warnings.add("not in any group, listed under Other: " + c.id());
            other.add(c);
        } else groups.computeIfAbsent(g, x -> new ArrayList<>()).add(c);
    }
    if (!other.isEmpty()) groups.put("Other", other);

    StringBuilder ts = new StringBuilder();
    ts.append("// AUTO-GENERATED by scripts/GenCommands.java — do not edit by hand.\n")
            .append("// Source: the command.<id> keys of messages.properties, MainWindow.buildCommands() and\n")
            .append("// keymaps/cua.json in the Torrenta repository. Re-run the script after a command or a chord changes.\n\n")
            .append("// A chord is its keys in order. \"Shortcut\" is Ctrl, or ⌘ on macOS; \"Ctrl\" is Control on\n")
            .append("// every platform (Ctrl+Tab). A key that is not a chord (Space, Delete) is a chord of one.\n")
            .append("export type Chord = string[];\n")
            .append("export type Cmd = { id: string; title: string; keys: Chord[] };\n")
            .append("export type CmdGroup = { title: string; commands: Cmd[] };\n\n")
            .append("export const commandGroups: CmdGroup[] = [\n");
    groups.forEach((title, cmds) -> appendGroup(ts, title, cmds));
    ts.append("];\n");

    // Two commands on one chord: only one of them can fire, so it is worth knowing.
    Map<List<String>, List<String>> owners = new LinkedHashMap<>();
    for (Cmd c : byId.values()) {
        for (List<String> k : c.keys()) owners.computeIfAbsent(k, x -> new ArrayList<>()).add(c.id());
    }
    owners.forEach((k, owned) -> {
        if (owned.size() > 1) warnings.add("chord " + String.join("+", k) + " is on " + String.join(", ", owned));
    });

    Files.createDirectories(OUT);
    Files.writeString(OUT.resolve("commands.ts"), ts.toString());
    String version = version(repo);
    Files.writeString(
            OUT.resolve("version.ts"),
            "// AUTO-GENERATED by scripts/GenCommands.java — do not edit by hand.\n"
                    + "// Source: Torrenta's pom.xml <version>, or the newest released CHANGELOG.md section\n"
                    + "// while the pom is on a -SNAPSHOT between releases.\n\n"
                    + "export const version = \"" + version + "\";\n");

    groups.values().removeIf(List::isEmpty);
    System.out.println("commands.ts: " + byId.size() + " commands in " + groups.size() + " groups; version.ts: "
            + version + " (from " + repo + ")");
    for (String w : warnings) System.err.println("warning: " + w);
}

static void appendGroup(StringBuilder ts, String title, List<Cmd> cmds) {
    if (cmds.isEmpty()) return;
    ts.append("  {\n    title: ").append(js(title)).append(",\n    commands: [\n");
    for (Cmd c : cmds) {
        ts.append("      { id: ").append(js(c.id())).append(", title: ").append(js(c.title())).append(", keys: [");
        ts.append(String.join(
                ", ",
                c.keys().stream()
                        .map(k -> "[" + String.join(", ", k.stream().map(x -> js(x)).toList()) + "]")
                        .toList()));
        ts.append("] },\n");
    }
    ts.append("    ],\n  },\n");
}

/** The top-level arguments of the call whose argument list starts at {@code from}. */
static List<String> arguments(String s, int from) {
    List<String> out = new ArrayList<>();
    int depth = 0;
    boolean inString = false;
    StringBuilder cur = new StringBuilder();
    for (int i = from; i < s.length(); i++) {
        char ch = s.charAt(i);
        if (inString) {
            cur.append(ch);
            if (ch == '\\') cur.append(s.charAt(++i));
            else if (ch == '"') inString = false;
            continue;
        }
        switch (ch) {
            case '"' -> {
                inString = true;
                cur.append(ch);
            }
            case '(', '{', '[' -> {
                depth++;
                cur.append(ch);
            }
            case ')', '}', ']' -> {
                if (depth == 0) {
                    out.add(cur.toString().strip());
                    return out;
                }
                depth--;
                cur.append(ch);
            }
            case ',' -> {
                if (depth == 0) {
                    out.add(cur.toString().strip());
                    cur.setLength(0);
                } else cur.append(ch);
            }
            default -> cur.append(ch);
        }
    }
    throw new IllegalStateException("unbalanced call at " + from);
}

static final Pattern TR = Pattern.compile("tr\\(\"([^\"]+)\"(?:,\\s*([^)]+))?\\)");
// MainWindow.keyName(KeyCode.DELETE, KeyCombination.SHIFT_DOWN): a key the list handles itself.
static final Pattern KEY_NAME = Pattern.compile("keyName\\(KeyCode\\.(\\w+)((?:\\s*,\\s*KeyCombination\\.\\w+)*)\\)");
static final Pattern CHORDS_OF = Pattern.compile("Chords\\.of\\(\"([^\"]+)\"\\)");

// The default keymap (CUA) by binding name, as the page's keys.
static final Map<String, List<String>> KEYMAP = new LinkedHashMap<>();

/**
 * The "bindings" of cua.json as keys. A {@code C-} that the macOS keymap writes as {@code Cmd-} is
 * "Shortcut" (Ctrl, or ⌘ on a Mac); one it keeps as {@code C-} is "Ctrl" on every platform (Ctrl+Tab).
 */
static Map<String, List<String>> keymap(String json, String macJson) {
    Map<String, String> pc = bindings(json), mac = bindings(macJson);
    Map<String, List<String>> table = new LinkedHashMap<>();
    pc.forEach((name, token) -> {
        String macToken = mac.getOrDefault(name, token);
        table.put(name, token(token, macToken.contains("Cmd-")));
    });
    return table;
}

static Map<String, String> bindings(String json) {
    Map<String, String> out = new LinkedHashMap<>();
    String inner = json.substring(json.indexOf("\"bindings\""));
    Matcher m = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"").matcher(inner);
    while (m.find()) out.put(m.group(1), m.group(2));
    return out;
}

/** {@code C-S-p}, {@code M-x}, {@code f6} as keys in the page's order: Shortcut or Ctrl, Alt, Shift, key. */
static List<String> token(String token, boolean shortcut) {
    boolean ctrl = false, alt = false, shift = false;
    String rest = token;
    while (true) {
        if (rest.startsWith("C-") && rest.length() > 2) ctrl = true;
        else if (rest.startsWith("M-") && rest.length() > 2) alt = true;
        else if (rest.startsWith("S-") && rest.length() > 2) shift = true;
        else break;
        rest = rest.substring(2);
    }
    List<String> keys = new ArrayList<>();
    if (ctrl) keys.add(shortcut ? "Shortcut" : "Ctrl");
    if (alt) keys.add("Alt");
    if (shift) keys.add("Shift");
    keys.add(keyName(rest));
    return keys;
}

/** A chord or hint expression as its keys, or null for {@code null}. */
static List<String> chord(String expr, Properties messages) {
    if (expr.equals("null")) return null;
    Matcher m = CHORDS_OF.matcher(expr);
    if (m.find()) {
        List<String> keys = KEYMAP.get(m.group(1));
        if (keys == null) throw new IllegalStateException("no chord named " + m.group(1) + " in the keymap");
        return keys;
    }
    m = KEY_NAME.matcher(expr);
    if (m.find()) {
        List<String> keys = new ArrayList<>();
        String mods = m.group(2) == null ? "" : m.group(2);
        if (mods.contains("SHORTCUT_DOWN")) keys.add("Shortcut");
        if (mods.contains("CONTROL_DOWN")) keys.add("Ctrl");
        if (mods.contains("ALT_DOWN")) keys.add("Alt");
        if (mods.contains("SHIFT_DOWN")) keys.add("Shift");
        keys.add(keyName(m.group(1).toLowerCase(Locale.ROOT)));
        return keys;
    }
    String literal = unquote(expr);
    if (literal != null) return List.of(literal.split("\\+"));
    m = TR.matcher(expr);
    if (m.find()) return List.of(messages.getProperty(m.group(1)).split("\\+"));
    throw new IllegalStateException("cannot read the chord in: " + expr);
}

static String keyName(String key) {
    return switch (key) {
        case "home" -> "Home";
        case "end" -> "End";
        case "up" -> "Up";
        case "down" -> "Down";
        case "left" -> "Left";
        case "right" -> "Right";
        case "tab" -> "Tab";
        case "space" -> "Space";
        case "delete" -> "Delete";
        case "escape", "esc" -> "Esc";
        case "enter" -> "Enter";
        default -> key.matches("f\\d+") ? key.toUpperCase() : key.length() == 1 ? key.toUpperCase() : key;
    };
}

static String unquote(String expr) {
    return expr.length() >= 2 && expr.startsWith("\"") && expr.endsWith("\"")
            ? expr.substring(1, expr.length() - 1)
            : null;
}

static String version(Path repo) throws IOException {
    String pom = Files.readString(repo.resolve("pom.xml"));
    // The project's own <version> is the first one, ahead of the parent-less dependency list.
    Matcher m = Pattern.compile("<version>([^<]+)</version>").matcher(pom);
    String v = m.find() ? m.group(1).strip() : "";
    if (!v.isEmpty() && !v.endsWith("-SNAPSHOT")) return v;
    Matcher released = Pattern.compile("(?m)^## \\[?(\\d+\\.\\d+\\.\\d+)\\b")
            .matcher(Files.readString(repo.resolve("CHANGELOG.md")));
    if (released.find()) return released.group(1);
    throw new IllegalStateException("no released version in pom.xml or CHANGELOG.md");
}

static String js(String s) {
    return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
}
