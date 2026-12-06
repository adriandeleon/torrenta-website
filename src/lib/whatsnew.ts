// Hand-written highlights of the current release for the home page's "What's new" block. Update
// it with each release, from that release's news post.

export type NewsItem = { title: string; detail: string };

export const whatsNew: NewsItem[] = [
  { title: "Torrenta 0.5.1", detail: "A fix for 0.5.0: a row in the menu bar's menus runs on the first click anywhere on it, not only on its name. Out for Linux (x64), macOS (Apple Silicon) and Windows (x64)." },
  { title: "Your keymap", detail: "Settings → Keyboard → Keymap: CUA, Emacs, IntelliJ IDEA, VS Code or Sublime Text, with your own shortcuts kept on top. The Command Palette follows it." },
  { title: "Every setting in the palette", detail: "Each Settings row is a command: type its name in the Command Palette to open Settings on it, its switch flipped or its field ready." },
  { title: "Zoom and start at login", detail: "View → Zoom In and Out scale every window from 60 % to 200 %, and a switch in Settings starts Torrenta when you log in, behind its tray icon." },
  { title: "Twice as quick to start", detail: "Each installer carries a start-up cache trained on the app: on Linux the window's first frame comes at 2.3 s rather than 4.4 s." },
  { title: "Secrets in the keychain", detail: "Proxy and remote-engine passwords and Torznab API keys move to GNOME Keyring or KWallet, the macOS Keychain or the Windows Credential Manager." },
];
