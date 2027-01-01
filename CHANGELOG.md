# Changelog

What changed in each PrintCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/PrintCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v1.20.9 (2027-01-01)

Checked before this release was published, with made-up printers on a computer, with builds shrunk like the released one, and without a crash. **On a Samsung Galaxy S9:** updated from 1.20.8 with the app lock on, where a wrong PIN was refused and the right one opened the app. **On an Android emulator:** the panel of a filament slot, in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. Not tried: a real printer and a real fingerprint.

### Fixed
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. PrintCtrl has the same kind of panel; a narrow strip above it stays free now.

## v1.20.8 (2026-12-31)

Checked before this release was published, with a made-up Bambuddy server and a made-up Spoolman on a computer, and without a crash of PrintCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.20.7 with the app lock on, where the PIN and the server were kept, also after a restart; the lock off and on again, and the PIN page on its side, also in German and Dutch with large text. The number fields: 21.5 for the nozzle and 6.5 for the bed were marked and nothing was sent, 215 and 65 were; a price of 12,75; a filament and a spool added to Spoolman, where a weight of 1.0.5 was marked and 750,5 and 850,5 arrived. Weighing and editing a spool with the phone on its side and the keyboard open, in English and in German with the largest text.

**On an Android emulator:** the same number fields and questions, the last field when you add a spool to Bambuddy's inventory, upright and on its side, and the search fields of the archive and the spools.

**Not tried:** a real printer, a real Bambuddy or Spoolman server, and a real fingerprint. The other questions with a field have the same new form; they weren't each opened again.

### Fixed
- **A temperature typed with a point isn't ten times as high any more.** The field for the nozzle or the bed left out every sign that isn't a digit, so 21.5 became 215. It now shows what you type, marks what isn't a whole number in the range, and sets nothing until it is.
- A weight, density, diameter or price that can't be read is marked. When you added a filament or a spool to Spoolman, a weight like that was left out without a word.
- Changing a spool in Bambuddy's inventory no longer rounds its price to two decimals when you didn't touch the price.
- When you add a spool to Bambuddy's inventory, a field low on the page no longer ends up behind the keyboard.
- With the phone on its side and the keyboard open, a question with a field to type in shows the field, and its buttons can be scrolled to. In 1.20.7 the buttons took its room, for example when you edit a spool.
- Spools from Spoolman: the button for the order says "By material", so that it can't be taken for the filter "Material" beside it.

## v1.20.7 (2026-12-31)

Checked before this release was published, with a made-up Bambuddy server, a made-up Spoolman and printers on a computer, and without a crash of PrintCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.20.6 with the app lock on, where the PIN and the server were kept; a wrong PIN; the lock off and on again, with a restart after each; the server saved again with the lock on; and the PIN page on its side, also in German and Dutch with large text. The main pages with normal and the largest text, dark, and with the largest text also light. The question about stopping a print, upright and on its side; Cancel sent nothing. On its side, with normal and the largest text: 80 prints and the spools scrolled to the last one and searched, and the panels for a filament slot, a queued print and a slot choice, each with its last button tapped. "Allow" on the Notifications page with the largest text, which opened Android's page.

**On an Android emulator:** the pages with their sheets and questions, with the largest text in German, upright and on its side, and in French upright; and a wrong PIN with the phone on its side.

**Not tried:** a server saved in the very moment the lock goes off (a unit test covers it), a real printer, a real Bambuddy or Spoolman server, and a real fingerprint.

### Fixed
- **Turning the app lock off can't lose an API key or a password any more.** If a server was saved in the moment the lock went off, its key could be saved with the lock's key, which is deleted right after; you would have had to type it again. Found by reading the code; nobody has seen it happen.
- **Questions can be read to their end with the phone on its side.** The questions about stopping a print, unloading filament and others lost their last lines there, with no way to scroll. Now they are wider and scroll, title and all; the same with large text.
- **With the phone on its side, the archive and the spools have room again.** The title, the search field and the filters stood still above the list there; with large text almost nothing of the list was left. Now they scroll away with it.
- **On its side, the panels for a filament slot, a queued print and choosing a slot can be scrolled.** Their last buttons, such as "Remove from the queue", could be below the edge of the screen.
- With large text, buttons that don't fit beside each other go below each other, and "Allow" on the Notifications page stands under its text, which was cut off.
- With large text, more of these is shown before it's cut off: page titles, headings, long buttons and the tabs of the projects list.
- Searching the filament catalogue again before the first search was done could show an error for a moment.

## v1.20.6 (2026-12-27)

Checked before this release was published, with test builds shrunk like the released ones, a made-up Bambuddy server and printers on a computer, and without a crash. **On a Samsung Galaxy S9:** updating from 1.20.5 with the app lock on, where the PIN and the sign-in stayed; "Adjust filament" with the keyboard open, whose buttons stayed in view, and the message after a change that got no answer; the PIN page with the phone on its side, in Dutch and German with large text; Cancel and Back tapped while the PIN was being saved; the lock turned off and on again with a restart after each; turning on the fingerprint, which asked for the PIN first and stayed off after a wrong PIN, Back and Cancel, with a stand-in for the finger; the main pages in the light theme and with large and the largest text, and the first page in Dutch, German and French. A background check also reached the server on a normal Wi-Fi. With PrintCtrl closed by Android while a file was being chosen: the file for the library arrived once and whole in its folder, after the PIN; the settings were saved whole, also over an earlier, longer file; and when they couldn't be read, no new file was left and an earlier one stayed as it was. **On an Android emulator:** a file sent into a folder of the library without closing PrintCtrl; background checks on a network without internet, and one behind a sign-in page, where the check ran after signing in; and the widget's checks after the update from 1.20.5. **Not tried:** a real printer, a real Bambuddy or Spoolman server, and a real finger.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- A file you upload to the library is also sent when Android closes PrintCtrl while you choose it. Before, nothing happened. Found by reading the code.
- **The keyboard no longer covers the buttons of a dialog.** With "Adjust filament", Cancel and Remove could be behind it. Every dialog now stays above the keyboard, and its text scrolls when there is little room.
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so your printer at home wasn't checked just then. The other side of it: on a Wi-Fi without internet, printers you reach through the internet are now asked too. That gets no answer, and PrintCtrl doesn't report it. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there. The check for the end of drying follows after that, and the widget keeps what it shows.
- When the phone's secure storage doesn't answer for a moment while you turn the lock off, the lock stays on. Before, an API key or a password could be left behind that could never be opened again. This was found by reading the code, never seen.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- With the phone on its side, the PIN keys are beside the title. Before, some or all of them were below the edge of the screen.
- The message when "Forgot PIN?" couldn't delete everything is short enough to be read whole.
- "Not known if it was done" now comes first in the message after a change without an answer, so that it isn't cut off.
- After a wrong PIN, some of the keys you had pressed lost their background.
- When your settings can't be read, saving them to a file leaves no empty file behind, also when Android closed the app while you chose the file.
- With large text, long texts in the settings are no longer cut off with dots.

## v1.20.5 (2026-12-26)

Checked before this release was published, with test builds shrunk like the released ones and a made-up Spoolman server on a computer that closes a connection after one second without a request; no crash was logged. **On a Samsung Galaxy S9:** after updating from 1.20.4 with the app lock on, the PIN and the server were kept. "Remove 5 g", tapped three seconds after the last request, reached the server once. When the server refused it, or took it without an answer, it also went out once, and PrintCtrl said the first, or that it isn't known. The spool pages, the filaments and the account page were opened, and the lock was turned off and on again with a restart after each. **On an Android emulator:** the same, the first page in Dutch, German and French, and the account page with large text and in the light theme. **Not seen:** the fault itself. 1.20.4 was tried five times this way and lost nothing; its cause was seen in other Ctrl apps with the same code. **Not tried:** a Bambuddy server, a real server and the fingerprint. **Only in automatic tests:** that a change doesn't use a connection that was idle.

### Fixed
- **A change no longer fails because the server closed an idle connection.** Many servers close a connection after a few seconds without a request. The next change could then be sent on it and never arrive, and PrintCtrl showed an error although the server was there. Every change now gets a new connection, and still goes out once.

## v1.20.4 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9 with made-up servers that were never contacted, in test copies shrunk like the released one and without access to a network, and without a crash. **By tapping:** updating from 1.20.3 with the app lock on kept the PIN and the server, and the lock was turned off and on again with a restart after each. "Back up settings" and "Restore settings", each with PrintCtrl ended by Android while the file page was open, once with a PIN and once without a lock: PrintCtrl came back on the Settings page, the file held the settings, and restoring it asked first and then brought the server back. In 1.20.3 the same backup ended on the first page with an empty file. With damaged settings PrintCtrl says that they can't be read. Printer names that an old version had saved unencrypted were encrypted at the first start. Adding a server while the list of servers was damaged kept the damaged list under a name of its own. The servers, the unencrypted names and the damage were put there with test commands. **Only in automatic tests or read in the code:** that "Back up settings" saves nothing while your settings or servers can't be read; with settings that stay damaged, its page can't be reached by tapping. **Not tried:** a real Bambuddy or Spoolman server, a real printer and the fingerprint.

### Fixed
- **A settings file never holds the standard settings in place of yours.** While your settings couldn't be read, "Back up settings" wrote the ones that count meanwhile, without your servers, and said it had worked. Now it saves nothing and says so when your settings or your servers can't be read.
- **"Back up settings" and "Restore settings" also work when Android ends PrintCtrl while you pick the file.** Before, PrintCtrl came back on its first page, and the settings file stayed empty without a word. Now it comes back on the page you were on.

### Security
- The names of your printers, kept for notifications, are encrypted as soon as PrintCtrl starts if an old version had saved them unencrypted. Before, that waited until the printers had loaded again.

## v1.20.3 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Bambuddy server. With a server that takes a command and then closes the connection without an answer, one tap on "Pause" in 1.20.2 reached the server three times; in this version once, and PrintCtrl said that it isn't known whether it was carried out. When the server sent the command on to another address, PrintCtrl said that it wasn't carried out and the print stayed as it was. A build like the released one, updated from 1.20.2 with the app lock on: the PIN and the server were kept, a wrong PIN was refused, and the lock turned off and on again. A test build with a made-up confirmation instead of the phone's screen lock: two photos that Bambuddy hadn't confirmed were offered on the print's page; sent without an answer, the photo stayed; sent with an answer, it was removed from the phone; "Delete photo" asked first and then deleted the other. With a damaged lock file the PIN still worked; with damaged settings PrintCtrl said so, Try again brought everything back once the file could be read, and Start over went back to the first page with the damaged file put aside; "Forgot PIN?" removed the server, that file and the lock. Not tried on a phone: taking a photo, Spoolman, turning the lock off or saving settings with full storage, a damaged list of servers, both copies of the lock file damaged, the regular check for notifications over a longer time, a web page instead of the server's answer, "Forgot PIN?" with something that can't be deleted, and the fingerprint with this version.

### Fixed
- **A command is sent to Bambuddy once.** When the connection ended before the answer, PrintCtrl could send the same command again by itself: moving the head, pausing or starting a print. It now says that no answer came, so you can check the printer first.
- **A photo for the archive stays until Bambuddy has it.** If sending fails, the photo stays in PrintCtrl's own storage, without its location, and the print's page offers "Send again" and "Delete photo". Before, it was gone.
- When the phone's storage is full, a change to the settings or servers is refused with a message and everything stays as it was saved.
- Saved files are replaced in one step, so the old one is still there if the phone stops in between.
- Adding a server while the list of servers is damaged keeps a copy of the damaged list.
- The regular check for notifications no longer stops and starts again each time PrintCtrl starts.
- A web page that something in between sends, such as a proxy's sign-in page, is no longer taken as the server's answer to a change. Before, a deleted item could disappear from the list although the server never got the request.
- **Damaged settings no longer count as none.** When the file with your settings couldn't be read, PrintCtrl started with the standard settings without a word, and the next change replaced your own. Now it says so, changes nothing, and lets you try again or start over. Your servers are in that file too, so until then nothing connects, the "Hide in …" options count as on, and PrintCtrl no longer looks as if no server was ever set up. A file that is only unreadable for a moment is tried again by itself.
- **A change that Bambuddy or Spoolman sends on to another address is no longer taken for done.** Deleting something, or pausing a print, was then answered with "ok" although nothing had happened. PrintCtrl now says that it wasn't carried out.

### Security
- **The app lock only goes off once that is saved.** On a phone with full storage, turning it off could delete its keys although "off" wasn't saved, and at the next start no PIN opened the lock any more. Now the lock stays on, your PIN keeps working, and PrintCtrl says so.
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so PrintCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.

## v1.20.2 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Bambuddy server. A build like the released one, updated from 1.20.1 with the app lock on: the PIN and the login were kept, also after a restart, and a wrong PIN was refused. A test build with made-up failures of the secure keys and a made-up fingerprint: with the PIN's key failing, nothing on the phone changed, and the PIN worked again once the key did; the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, the reset kept the server and the settings, the old PIN was refused and the new one opened the app after a restart; the API key was still there, because the lock doesn't seal it while the progress notification is on, as it is after installing; typing a new API key then worked. Not tried with PrintCtrl: a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real Bambuddy or Spoolman server, the login for Spoolman, an API key that can't be opened (sealed by the lock, or because the secure storage failed or only didn't answer), a damaged list of servers, changing a server's address, and the new pages in Dutch, German and French.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. PrintCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved API key or password that can't be opened is never thrown away.** It stays exactly as it was saved until you type it again, and nothing is sent to the server without it. The same goes while PrintCtrl is locked and the lock seals it.
- **A damaged list of servers no longer looks like an empty one.** PrintCtrl says that the list can't be read, and keeps a copy when you add a server.

### Security
- New keys for the PIN and your API key and password are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- When you add or change an address of a server, a saved API key or password only goes to the servers it was saved for. For another one, PrintCtrl asks for it again.
- What the notification checks remember (names of prints, for example) is never saved unencrypted any more.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v1.20.1 (2026-12-23)

Checked on a test phone (Galaxy S9, Android 16) with test builds of this version, stand-in servers and made-up data: the update over 1.20.0 keeps the server and the PIN; a reset that was cut off right after confirming is finished at the next start, with the servers gone and the lock off; a normal reset; skipping a part with a tap on its name; opening items with a tap and a long press. With a spool list open and one change a second, the app used 1.5 to 1.9 seconds of processor time per 15 seconds in the background in 1.20.0 (3 runs), and 0 to 0.07 now; coming back connects again and the list is where it was. What happens when something can't be deleted is checked by automatic tests only.

### Security
- **"Forgot PIN?" can no longer be cut off halfway.** The app now first writes down that a reset was started, then starts again, deletes everything and takes the lock off as the very last step. If the app is closed, crashes or the phone goes off in between, the next start finishes the reset before anything is shown. Before, closing the app in the middle could leave printers or saved keys on the phone. If something can not be deleted, the lock stays on and the app says so.
- The text before a reset now also says that the app's settings are erased.

### Fixed
- **Less battery:** the live connection to Spoolman of the spool pages closes when you leave the app. When you come back it opens again and what you see is brought up to date. Before, it stayed open in the background for as long as the page was open.
- **Skip parts:** the whole row ticks a part, not just the small box.

## v1.20.0 (2026-12-22)

### Changed
- **PrintCtrl works much less in the background while something prints.** Off the screen it reads the printers' updates once every 20 seconds instead of every second, and only redraws the progress notification when something in it changed. A pause, a stop or the end of a print still shows at once.
- PrintCtrl no longer stays awake for the progress notification when Android's notifications are off for it.
- The progress notification's background work now really stops a minute after the last print. With a printer switched on it could go on for as long as the printer sent its temperatures.
- The time under the ring now says what it is: when the print is done.
- The name at the top is written like in the other Ctrl apps.

## v1.19.0 (2026-12-22)

Checked on a phone against stand-in Bambuddy and Spoolman servers before this release was published: the widget on the home screen with a running print, without one and with "Hide in widgets" on. The Push app row was only tested without a phone: it needs two push apps.

### Added
- **Print progress on the home screen.** A widget with the printer, the file, the percent and the time left of the running print; "No print running" otherwise. It is redrawn from what PrintCtrl already knows (the printers the app and the progress notification follow, and the background check). While a widget is on the home screen, PrintCtrl also asks your server once every half hour. Tapping it opens PrintCtrl. Nothing is kept for it while no widget is placed, and no picture of the print is stored.
- **Hide in widgets** (Settings → Privacy): the widget then only says "Locked".
- **Any UnifiedPush app can deliver the instant alerts.** PrintCtrl still suggests ntfy and uses it when it is the only one; with several installed, Notifications has a **Push app** row. Only messages from the chosen app that carry PrintCtrl's secret are accepted, as before.

### Changed
- The app is 26 kB larger for both (the earlier widget, built with a widget library, cost about 700 kB).

## v1.18.0 (2026-12-22)

Checked on a phone against stand-in Bambuddy and Spoolman servers before this release was published: setup, every tab in dark and light, large text, landscape and four languages, and that a saved server survives the update from 1.17.2.

### Fixed
- **"Test and save" could fail with "Something went wrong" although the server answered.** The answer was read on the wrong thread, which Android refuses; it only worked when the whole answer had already arrived. Every request now reads its answer in the background.
- **The Queue tab could crash** when a job started printing at the moment the queue was loaded (the job was then in the list twice). Each job now shows once.
- **Turning the phone** (bar ↔ side rail) reset the page you were on. Pages now stay as they were.
- A list to choose from with two entries of the same name no longer crashes.
- Side rail labels no longer touch the rail's edge in landscape.

### Added
- **Tapping the tab you're already on** takes its list back to the top (bottom bar and side rail).

### Changed
- A row that only shows information shows all of its lines instead of stopping at four.
- The selected tab's name shows whenever it fits (it could stay hidden after it once didn't fit).
- **A new server on plain HTTP** is only accepted when its address is on your own network (home, VPN); an internet address is refused with the reason. Servers you saved earlier keep working as they were.
- The keyboard is asked not to learn from what you type in the app.

### Security
- PrintCtrl now has 22 unit tests (push messages, printer and AMS state, the queue, which saved address is used), and a release is only made when they pass, the app's permissions are exactly the documented ones, no library has a known vulnerability and the app doesn't log. Releases are signed with APK Signature Scheme v2 and v3 (same key).

## v1.17.2 (2026-12-15)

Checked on a phone with a debug build before this release was published, without a server: the setup screen in large text, landscape and Dutch, and coming back after Android closed the app. The other fixes are the same as in the Ctrl apps checked on the phone, and are checked here in the code (this app has no unit tests).

### Fixed
- **Opening the app from a notification, link, share or shortcut after Android had closed it in the background** could do nothing; the app now takes it. Rotating the screen no longer takes the same one twice.
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Empty and error messages** stay clear of the bottom bar and scroll when large text doesn't fit them on screen, so their button is always reachable.
- **Password managers** no longer offer to save secrets that aren't your login (the Bambuddy API key).

## v1.17.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v1.17.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Keep a printer's screen open while a print finishes and the oven goes "Ding!".

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v1.16.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v1.15.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn 3D printer on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own teal, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v1.14.3 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text in the cards no longer touches the edge.** The filled cards, such as the printer cards, had space above and below their contents but none on the left and right, so labels, numbers and rows sat right against the card's rounded edge. Every card now keeps 16dp of space on each side, like the design.

## v1.14.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.

## v1.14.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v1.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v1.13.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "PrintCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v1.12.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in PrintCtrl's own colour.

## v1.12.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets PrintCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A print in progress shows a glowing ring.** The print's progress is now a big percentage inside a ring that fills as it prints, with the time left inside and the finish time under it, like the ring in AdCtrl.

## v1.11.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** PrintCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** PrintCtrl's accent is now teal instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint teal glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v1.10.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **"Forgot PIN?" now asks for your phone's own screen lock first.** Before, anyone holding your unlocked phone could tap **Forgot PIN?** on PrintCtrl's lock screen and reset it (which removes Bambuddy and Spoolman) to get past the app lock. Now, after you confirm in the dialog, Android shows its own screen-lock prompt (your phone PIN, pattern or password, or a strong fingerprint) and the reset only happens once that succeeds. Cancelling the prompt changes nothing. If your phone has no screen lock at all, the reset works as before, straight after the confirmation. The dialog text says so in all four languages. Not yet tried on a phone.

### Fixed

- **A planned drying that has already started no longer shows as "Starts at …" with a Cancel button.** When Bambuddy started a scheduled AMS drying while the printer page stayed open (or the page was opened again from the back stack), the old "Starts at 22:00" row stayed next to the live drying, and its **Cancel** stopped the running drying without the "Stop drying?" question. The list of planned dryings is now fetched again whenever drying starts or stops on that AMS and when the page is opened again, and planned rows are hidden while the AMS is drying; the **Stop** button (which asks first) is the way to end a running drying.
- **The progress notification no longer starts on its own after you turned it off.** A background check or push message that woke PrintCtrl up could read the settings before they had loaded and use the default ("progress notification on"), starting the notification anyway. It now always uses your saved setting. The same goes for which printer events notify you when printer updates arrive right after the app starts.

### Privacy

- **Result photos no longer stay behind in PrintCtrl's cache.** Leaving a print's page while a photo was still uploading, or picking a picture that couldn't be read, left the photo in the app's cache folder: the scaled-down copy and, for **Take a photo**, the camera's original, which can include where it was taken. Both are now always deleted when the upload ends, however it ends, and anything left over from before is cleared when PrintCtrl locks, when it starts (photos older than 15 minutes, so a photo the camera app is still saving isn't touched) and when you remove Bambuddy.

## v1.10.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Finish times and scheduled times read properly when they aren't today.** The finish time of a print (on the Printers screen and in the progress notification), a queued print's start time and a scheduled AMS drying put a day in front of the clock without fixing the words around it, so it read "Done at tomorrow 14:05", "Klaar om morgen 14:05", "Fin à demain 14:05" or "Fertig um Mo. 3 Nov. 14:05". Each language now puts its own words around the time: "Done at 14:05" / "Done tomorrow at 14:05" / "Done on Mon 3 Nov at 14:05", "Klaar morgen om 14:05", "Fin demain à 14:05", "Fertig am Mo. 3 Nov. um 14:05". The same goes for "Starts …" in the queue and "Drying scheduled …".

## v1.10.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **PrintCtrl in French and German, following the phone's language.** With the phone set to French or German, every screen, message and notification of PrintCtrl is now in that language (French with the polite "vous", German with the informal "du"); Dutch stays Dutch and any other language gets English. PrintCtrl now also tells Android which languages it has, so Android's per-app language setting (Settings > Apps > PrintCtrl > Language) lists English, Dutch, French and German. As in Dutch, Bambuddy's own menu and permission names (Settings › API Keys, Read Status, Manage Inventory and so on), Bambuddy, Spoolman, SpoolmanDB, AMS, ntfy and units stay as they are, so they match what you see in Bambuddy. The translation has not been read on a phone yet.

## v1.9.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Mark a finished print good or failed, with photos and notes.** A finished print's page in the Archive has a new **How did it turn out?** card. **Good** and **Failed** record Bambuddy's own verdict for the print (the same one its website asks for); **Failed** first asks what went wrong and for notes, both optional. Tap the chosen one again to clear it. **Add photo** takes a picture with the camera app or picks one, and sends it to Bambuddy with the print; tap a photo to see it larger or delete it (that asks first). Photos are scaled down to at most 2560 pixels and sent as JPEG without the place or time they were taken, because Bambuddy doesn't take the HEIC pictures many phones make. A Bambuddy too old for the verdict simply ignores it, and PrintCtrl then says so. The camera permission the app already had for scanning labels is now also used for **Take a photo**, and only then. Built by CI only; not yet run on a phone.
- **Queue several copies at once.** Adding a print to the queue has a **Copies** stepper (1 to 20). Bambuddy makes one queue entry per copy and groups them as a batch.
- **Plate preview before printing.** On the same screen, tap the picture to see the chosen plate large, with its name, number of objects, print time and filament, before you add it to the queue.
- **Model sources.** A print's page now has a **Model source** card: the MakerWorld page and the designer when the file carries them, and **Your link**, which you can set, change or clear (for a Printables or Thingiverse page, say). Library files have the same under their ⋮ menu › **Model source**, where it also shows the page Bambuddy imported the file from. Only http and https links are ever opened.
- **Review queue.** The Archive tab has a new inbox button for Bambuddy's review queue: print files that arrived through its virtual printer in review mode. **Approve** moves a file into the archive, **Discard** deletes it from Bambuddy after asking. Approving needs "add to queue" permission on the API key, discarding "delete from queue".
- **Spool usage history.** A spool's page lists what each print took from it (print, date, result, grams and cost), newest first, as Bambuddy recorded it. It works for Spoolman spools (what Bambuddy charged to them) and for Bambuddy's own inventory. PrintCtrl only reads this list: it still never deducts filament itself, so nothing is counted twice.
- **Scheduled drying.** The drying dialog for an AMS 2 Pro or AMS HT has a new **Start** slider: leave it on **Now**, or drag it up to 24 hours ahead and Bambuddy starts the drying then, also with PrintCtrl closed. While a print runs on a printer that can't dry during a print, only "later" is offered. What's scheduled shows under the AMS with a **Cancel** button, and a run that failed to start shows why, with **Dismiss**. Drying still only shows for units with a heater, so not for an AMS lite on an A1. It needs a Bambuddy version with scheduled drying; on older ones the slider isn't shown.

- **PrintCtrl in Dutch.** The whole app is translated into Dutch (Belgian Dutch, informal). It follows your phone's language: with the phone in Dutch the app is Dutch, otherwise English. There is no language setting in the app. Names such as Bambuddy, Spoolman, AMS and the permission names you turn on in Bambuddy stay as they are, and so does what your servers themselves answer.

## v1.8.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** PrintCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **The live camera uses much less memory per frame.** Every camera frame (up to 10 a second) used to get a new full-size picture in memory, which was thrown away a moment later: at 1080p about 8 MB per frame, which makes the phone clean up memory constantly and can make the camera stutter. PrintCtrl now keeps three pictures per camera and uses them in turn. A picture is only written again after the screen has moved on from it: after a newer frame is shown, PrintCtrl waits three screen refreshes before the older pictures count as free, and only while the camera is actually on screen. When a picture is not known to be free yet (frames arriving in a burst, the app in the background), that frame simply gets a new picture as before. The camera picture itself, saving a picture to the gallery and the camera staying connected between screens are unchanged. The three pictures are let go 30 seconds after you leave the camera, when the stream stops; the last picture shown is kept as before.
- **Newer build tools and libraries; nothing changes in how PrintCtrl looks or works.** PrintCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.9.1 → 2.10.0, navigation-compose 2.9.1 → 2.9.8, datastore-preferences 1.1.7 → 1.3.0, kotlinx-serialization-json 1.9.0 → 1.13.0 and kotlinx-coroutines 1.10.2 → 1.11.0. OkHttp (4.12.0), Coil (3.2.0), WorkManager (2.10.2), CameraX (1.4.2) and zxing-cpp (2.3.0) stay as they were. No library was added, and CI still checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library is in the app.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions PrintCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. PrintCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build (the app itself is unchanged).** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. The first release made this way has not been published yet.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml` ever disagrees with SECURITY.md and README.md about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v1.7.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **What PrintCtrl remembers for notifications is now encrypted on the phone.** To notice that a print finished, failed or paused while the app is closed, PrintCtrl keeps a little state between checks. Three of those saved items name your printers or jobs, and they are now encrypted (AES-256-GCM) before they are saved:
  - the last state seen per printer, with the **job's name** and its error codes (`print_events`);
  - which print already had its first-layer picture, with the **job's name** (`first_layer`);
  - the list of **printer names** and numbers that lets a push notification open the right printer (`known_printers`).

  They are encrypted with a new random "data key" that is kept in PrintCtrl's private folder (`data.key`), itself encrypted by a key in the phone's secure hardware (the Android Keystore; StrongBox, the separate security chip, on phones that have one). That key needs no PIN or fingerprint, so notifications, the 15-minute background check and push messages keep working while the phone or PrintCtrl is locked. It is separate from the key that protects your API key and logins and from the app lock, and neither of those changed.
- **How the switch happens.** Nothing has to be converted up front: each saved item is replaced by an encrypted one the next time PrintCtrl saves it (for the printer state and the printer names that is the first time your printers load after updating; the first-layer note is replaced at the next print). PrintCtrl reads both the old and the encrypted form, so no notification is missed during the switch.
- **If the key is ever lost** (the phone's Keystore was reset, for example), the encrypted items can't be opened. They are only a memory of the last check, so PrintCtrl treats them as "never seen": the next check sets a new starting point and one change that happened in between might not be notified (or one first-layer picture might be posted again). Nothing you entered is lost and there is no error screen. PrintCtrl never replaces an existing `data.key` by itself, so from then on it saves these items unencrypted as before, until its data is cleared or it is reinstalled.
- **With the app lock on, job pictures don't stay on disk while PrintCtrl is locked.** The pictures of print jobs (covers) are saved in the app's cache so lists load fast. That cache on disk is now emptied every time PrintCtrl locks. Pictures already loaded stay in memory while the app keeps running, so you normally notice nothing; after the app was closed and you unlock again, covers are downloaded once more. Without the app lock nothing changes.

### Not encrypted, and why

- **Server addresses, proxy user name and trusted certificate fingerprints** (in the settings file; the API key and passwords in it were already encrypted): PrintCtrl can't start without them, and an unreadable copy would look like a fresh install. Left as they are.
- **Settings** (theme, notification choices, the push address from ntfy and its secret token): plain settings, or needed the instant a push arrives.
- **Which AMS units were drying and which spools were already low**: only numbers, no names.
- **The job-picture cache** itself: it is read while you scroll and can always be downloaded again, so it is emptied on lock (above) instead of encrypted.
- **A downloaded timelapse** in the cache: the video player and the share sheet open it as a file. It is still deleted when the Bambuddy server is removed.
- **Backups made with "Back up settings"** are unchanged: same file, same contents.

### Good to know

- **Going back to an older version:** PrintCtrl 1.6.0 and older can't read the encrypted items. They would simply start from "never seen" (see above); nothing else is affected.
- The encryption protects these items in a copy of the app's files (a backup pulled off the phone, a stolen phone image). It does not protect against something that can already run code as PrintCtrl while it is running: the data key is in the app's memory then.

## v1.6.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home-screen widget is gone.** The "Printer status" widget (printer state, progress, time done and the job's picture) is removed from PrintCtrl, together with everything that kept it up to date. A widget that is already on your home screen stops working after the update and can be removed. Print progress stays in the ongoing progress notification and in the app.
- **The Quick Settings tile is gone.** The "Print progress" tile is removed as well; a tile you had added disappears from Quick Settings.
- **Less kept on the phone.** For the widget, PrintCtrl saved each printer's state, job name, progress and a small copy of the job's picture outside the app's screens. That copy is no longer made, and what was saved is deleted the first time your printers load after updating. Only each printer's name and number are still remembered, so a push notification that arrives while PrintCtrl is closed can still open the right printer.
- **The app is a little smaller:** the widget library (Glance) is no longer included.

### Changed

- **The app lock still locks on time in the background.** With "lock after 1 minute" and longer, PrintCtrl keeps locking itself once that time has passed while you're away (it used to do that when it redrew the widget), so your sealed API key and logins are wiped from memory without waiting for you to open the app.
- The app lock's description in Settings no longer mentions the widget and the tile.
- **The queue loads a little faster:** the printing and the waiting jobs are asked for at the same time instead of one after the other. The list is the same.

### Security

- **A camera stream that never ends a picture is cut off.** When Bambuddy's camera stream doesn't say how big each picture is, PrintCtrl reads until the marker between two pictures. A broken or hostile server or proxy that never sent that marker could make the app keep reading until the phone ran out of memory. PrintCtrl now stops with "picture too large" as soon as more than the largest allowed picture (16 MB) has arrived without one. Normal streams work as before.

## v1.5.11 (2026-11-13)

A security and housekeeping update. Bambuddy, Spoolman, your printers, self-signed certificates and HTTP on your home network work as before.

### Security

- **Answers from your servers are size-limited.** An unexpectedly huge answer from Bambuddy or Spoolman, or a huge camera picture or cover image, is refused with a message instead of filling the phone's memory. Normal answers are far below the limits.
- **The home-screen widget can only be updated by Android itself**, no longer by other apps.
- **Push messages from ntfy:** the secret token that keeps other apps out is now compared in a way that can't be guessed bit by bit from timing.
- **Your saved API keys and passwords get the strongest hardware the phone has:** on a new install, the key that encrypts them is kept in StrongBox, the separate security chip, when your phone has one. Logins you already saved keep working.
- **Nothing is backed up, also from device-protected storage.**
- **The build tool download is checked** against its published SHA-256 checksum.

### Fixed

- A timelapse download that fails or is cancelled no longer leaves a half-downloaded file in the cache.

## v1.5.10 (2026-11-12)

### Changed

- **The queue, smart plug and AI detection stop asking Bambuddy when PrintCtrl isn't on screen.** The print queue (every 20 seconds), a printer's smart plug status (every 15) and Obico's verdict (every 30) kept refreshing with the app in the background, which matters most while the print monitor keeps PrintCtrl running. They now pause when you leave the app and catch up when you come back. Print notifications are not affected.
- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters PrintCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## v1.5.9 (2026-11-05)

PrintCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so PrintCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v1.5.8 (2026-11-05)

Password managers work on the server setup screen again.

### Fixed

- Password managers can fill the server setup screen (Bambuddy and Spoolman addresses, API keys and passwords) again. 1.5.7 hid it from every app that reads the screen through accessibility, which also blocked password managers that fill that way; now only the lock screen, the PIN screens and "Forgot PIN?" are hidden from them. Other apps' floating windows are still kept off the server setup screen, and screen readers such as TalkBack keep working everywhere.

## v1.5.7 (2026-11-05)

More protection for the PIN screen and for files other apps hand to PrintCtrl. PrintCtrl works exactly as before.

### Security

- **No floating windows over the PIN screen.** While the lock screen, choosing or changing the app PIN, the server setup screen or a "can't be undone" confirmation (Forgot PIN, stop a print, delete from the library or trash, remove from the queue) is showing, other apps' floating windows such as chat heads and "draw over other apps" overlays are hidden, so no app can cover or imitate these screens to trick a tap or watch your PIN. They come back as soon as the screen closes, and other screens aren't affected (Android 12+, no prompt).
- **The PIN and server setup screens are hidden from apps that read the screen.** On Android 14+, apps that use Android's accessibility features to read other apps' screens can't see the lock, PIN or server setup screens with your API keys and passwords. Real accessibility tools such as screen readers still work there.
- **Shared and opened files must really belong to the app sending them.** On Android 15+, Android itself now refuses a share or "Open with PrintCtrl" when the sending app passes along a 3MF, STL or G-code file it isn't allowed to open itself, so another app can't use PrintCtrl to upload files it has no access to. Sharing and opening files from your file manager, browser or slicer works as before.
- **Stricter requests from other apps.** On Android 16+, other apps can only open PrintCtrl with the requests it declares (opening the app, sharing or opening a print file, the widget, the quick settings tile and push from your UnifiedPush app), not with made-up requests aimed directly at its parts.

### Project

- **Checked downloads:** every library and plugin the build downloads is now checked against its recorded SHA-256 checksum, and the build stops if one doesn't match.
- **README:** a "Check a download" note (the APK's SHA-256 in the release notes and `gh attestation verify`), the new permission in the permissions table, and how to update the dependency checksums when building from source.

## Project updates (2026-11-05)

### Project

- **Releases can be checked against this repo.** From the next release on, the release notes list the APK's SHA-256 checksum, and each APK gets a signed build provenance attestation from GitHub: `gh attestation verify <apk> -R VoidedKN0X/PrintCtrl` shows it was built by this repo's build workflow from the tagged commit.
- **Least privilege in CI:** every workflow starts with no permissions, and each job gets only what it needs. Only the job that publishes a release can write to the repo, and only it can create attestations.
- **Workflow security check:** a new workflow runs zizmor, a security linter for GitHub Actions, on every change to the workflows. zizmor is installed at one pinned version, checked against its published file hashes.
- **Code scanning:** GitHub's CodeQL analyses the Kotlin code weekly and on every app change; results go to the repo's Security tab and never block a release.
- **Dependency verification:** a new, manually started workflow records the SHA-256 checksum of every library and plugin the build downloads, so the build can refuse anything that doesn't match. No app changes, so no new version.

## v1.5.6 (2026-11-05)

Privacy and security fixes for the app lock, notifications and settings backups. PrintCtrl works as before, including plain HTTP to your own Bambuddy and Spoolman servers on your home network or over Tailscale.

### Security

- **The widget and Quick Settings tile no longer show your printers while PrintCtrl is locked.** With the app lock on, they showed printer and job names, progress and the job's picture even while the app was locked. They now say "PrintCtrl is locked" until you unlock it. They switch as soon as PrintCtrl locks, also when you chose to lock after 1, 5 or 15 minutes or 1 hour away, and switch back when you unlock. Background checks keep running and the widget is up to date again right after you unlock. Tapping them still opens PrintCtrl's lock screen.
- **Pause and Resume in a notification now need your app PIN.** With the app lock on, these buttons paused or resumed the print straight from the notification, without asking for the app PIN (only the phone's screen lock). They now open the printer's page in PrintCtrl, like Stop already did, so you unlock it first and then pause or resume there. Without the app lock they work straight from the notification as before.
- **Notifications don't name anything while the app lock is on.** With the app lock on, notifications now leave out printer, job, file and spool names and the camera picture, even when the phone itself is unlocked (the lock screen already hid them). They still say what happened, for example "Print finished", "Filament ran out", "AMS finished drying" or "Filament running low", and the progress notification still shows the percentage, layers and time left. Messages pushed from Bambuddy that PrintCtrl has no special handling for show as "Printer update" without their text. Tapping a notification still opens that printer, behind the lock screen.
- **Restoring a settings backup no longer trusts certificates from the file.** A settings file can hold the certificate fingerprints you trusted for self-signed servers, and restoring it trusted them for new addresses without asking. Now only certificates already trusted on this phone for the same address are kept; for a new address PrintCtrl shows the fingerprint to check the first time you test and save it, and the restore points you to that server.
- **Restoring a settings backup asks before allowing plain HTTP.** Restoring a file with http:// addresses that weren't set up yet allowed unencrypted connections to them without the usual warning. PrintCtrl now shows the "Use an unencrypted connection?" warning with those addresses first, and restores nothing if you say no. Addresses that were already set up keep working as before.
- **A redirect can no longer move an unencrypted connection to another server.** Plain HTTP is only used for a server address you chose. Until now that check looked only at the address a request started at, so if a server (or something between you and it) answered with a redirect to a different address, PrintCtrl followed it over plain HTTP. Every step of a redirect now has to be an address you allowed for HTTP; otherwise the request stops with the "blocked an unencrypted connection" error. Redirects within your own servers, and redirects up to HTTPS, keep working.

## v1.5.5 (2026-11-05)

A security and privacy check of the whole app and its repo. PrintCtrl works exactly as before.

### Security

- **Release builds no longer write debug or info messages to the phone's log**, from PrintCtrl or from the libraries it uses. PrintCtrl itself never logged your API key, server address or camera tokens, and now nothing from its libraries ends up there either.
- **Two fewer entry points for other tools.** The receivers that the background-work and baseline-profile libraries add for adb and app-store tooling are removed. Only the system could use them, but PrintCtrl doesn't need them.

### Project

- **Build checks:** every build now verifies that the Gradle wrapper is an official Gradle release, and checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library has made it into the app.
- **Repo:** signing keys, keystore settings and Google service files are ignored by git, so they can't be committed by accident.
- **README:** the permissions table now lists every permission the app has, including keeping the phone awake during a background check and setting the checks up again after a restart, the Privacy section says PrintCtrl is Google-free and has no update check, and the Ctrl series list has every app in the series, including CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## v1.5.4 (2026-11-02)

A security check of the whole app, with two small fixes and a friendlier project page.

### Security

- **Restoring a settings file can no longer move your saved API key to a new address.** Before, a server already set up here kept its API key and proxy login after a restore as long as the file shared one address with it, even when the file also brought a second address you hadn't set up. Now the key and login are only kept when every address in the file is one this server already has; otherwise PrintCtrl asks you to enter them again, as it does on a new phone.
- **Restoring a settings file can no longer change which certificate is trusted for a server you already use.** When the key is kept, the certificate fingerprints you approved on this phone stay exactly as they are and the ones in the file are ignored.

### Fixed

- **Bambuddy's QR code is checked more strictly.** The scanner on the Bambuddy setup screen only accepts Bambuddy's own API key code with an `http://` or `https://` address and a sensible key. Other odd codes now show "That isn't Bambuddy's API key code." instead of being taken as an address, and can't make the scanner fail.

### Project

- New **SECURITY.md**: how to report a security problem privately, and the release key's fingerprint.
- New issue forms for **bug reports** and **feature requests**, and a link for private security reports.
- README: clearer install steps (which file to tap on the Releases page), a new **Is it safe to install?** section with the signing fingerprint and a permissions table, a **How PrintCtrl is made** section, the full Ctrl series list, and a note that PrintCtrl isn't affiliated with Bambu Lab, Bambuddy or Spoolman. The empty Screenshots section is gone.

## v1.5.3 (2026-11-02)

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The sheets that slide up from the bottom had a thin border that Android drew in the wrong place: a grey rectangle cut across the sheet partway down (often right through the first row), and a stray rounded outline showed near the top of the screen. The border is gone; sheets are now a plain surface with rounded top corners, and the dimmed background behind them already sets them apart. This fixes every bottom sheet in PrintCtrl:
  - choice lists (sort, material and location filters, print speed, and the pickers in Settings such as low-stock level, currency, camera frame rate and when to lock again)
  - **Choose a slot** when sending a print
  - a queued job's actions in **Queue**
  - picking a spool from Bambuddy's inventory or from Spoolman for an AMS slot
  - assigning an inventory spool to a printer slot
  - an AMS slot's actions on the printer page
- Dialogs keep their thin border (it was always drawn correctly there), and popup menus keep the flat style from 1.5.2. Nothing else changes.

## v1.5.2 (2026-11-02)

### Fixed

- **Popup menus no longer show a grey box.** The menu that opens from the **⋮** button on files and folders in the **Library** (rename, move, delete and so on) used Android's default shadow, which was drawn as a grey, square-ish edge around the menu, most visible in light mode. It's now a flat Signal surface in both themes: graphite (#141417) in dark mode and white in light mode, 16 dp rounded corners, a thin 1 dp border and no shadow.
- **Menu items match the theme.** Menu text uses the normal text colour, icons the muted grey, disabled items the disabled grey, and destructive actions such as **Delete** stay red.

Nothing else changes: the menu has the same items and does the same things. This was the only popup menu in PrintCtrl; there are no tooltips or other popups with the same problem.

## v1.5.1 (2026-10-25)

### Fixed

- **No more crash when closing PrintCtrl with the app lock on.** With the lock set to lock as soon as you leave, pressing Back on the first screen or swiping PrintCtrl away from recent apps could crash it, because the lock screen (and its fingerprint prompt) tried to open on a window that was already closing. PrintCtrl still locks straight away and opens on the lock screen next time.
- **No more crash from the progress notification.** If Android refused to start or keep the print progress notification (for example when PrintCtrl was in the background without "allow background activity", or when a new print started just as the notification was about to stop), PrintCtrl could crash. It now simply tries again with the next update or background check.
- **Background notifications and the widget can't crash the app.** A failure while handling a printer update, an ntfy push or a background check (an odd answer from a server, a notification Android refused) now only skips that one update; the next one is handled as usual, also while PrintCtrl is closed.
- **No "cancelled" error toast after leaving a screen.** Leaving a screen while it was still sending something to Bambuddy or Spoolman (saving, deleting, starting drying, …) could show a meaningless "was cancelled" message. That message is gone; real errors still show.
- **"AMS drying finished" after a failed Stop:** if **Stop drying** didn't reach Bambuddy, the cycle kept running but PrintCtrl would no longer tell you when it finished. Now a cycle only counts as stopped by you once Bambuddy accepted the stop.
- **No background checks for drying with its notification off:** with **AMS drying finished** turned off, PrintCtrl no longer plans an extra background check for the end of a drying cycle.

### Changed

- Internal cleanup: removed unused texts left over from the old theme and wallpaper settings and earlier screens.

### Unchanged

- PrintCtrl still never takes filament off a spool by itself; Bambuddy keeps counting filament use into Spoolman.

## v1.5.0 (2026-10-25)

### New

- **AMS drying** on the printer page, under each **AMS 2 Pro** or **AMS HT** (the units with a heater). It isn't shown for an AMS or **AMS lite** (like the one on an A1), which can't dry.
  - **Start drying** opens a dialog with Bambuddy's drying presets per material (PLA, PETG, TPU, ABS, ASA, PA, PC, PVA, plus any you changed in Bambuddy's settings), picked for the material in the AMS. Temperature (45° up to 65° on an AMS 2 Pro, 85° on an AMS HT) and duration (1 to 24 hours) can be adjusted, and **Rotate spools while drying** can be turned on unless a slot of that AMS is loaded into the printer.
  - While it dries the row shows the stage (checking, heating, drying, cooling down), the material, the target temperature, the AMS's temperature now and the time left, live over Bambuddy's WebSocket. **Stop drying** asks first.
  - Printers that only dry from their own screen (P1P, P1S) show a running cycle but explain that it can't be started or stopped from the app; printers whose model or firmware Bambuddy can't dry on say so. While a print runs, Start is only offered on printers that can dry during a print.
  - When the AMS says it can't dry (not enough power, external adapter needed, filament at the outlet, firmware updating, …) the reason is shown under the row.
  - Sent through Bambuddy's `POST /printers/{id}/drying/start` and `/drying/stop`; needs **Control printer** on the API key.
- **"AMS drying finished" notification**, a new switch under **Settings › Notifications › Tell me about** (on by default). Bambuddy has no notification for this, so PrintCtrl works it out from the AMS state, in "check every 15 minutes" mode and with ntfy push alike. While a cycle runs, PrintCtrl plans one extra background check for just after it should end, so the notification comes on time with the app closed. A cycle you stop from PrintCtrl isn't reported; a cycle that ends in an AMS error is reported as "stopped drying". The switch is included in settings backups.
- **Delete a spool** from Spoolman: a red **Delete** button on the spool page. The confirmation explains it can't be undone (its labels and NFC tag stop working) and offers **Archive instead**, which hides the spool and can be reversed. After deleting, the toast says once more that it can't be brought back.
- **Filaments and manufacturers** screen (the new button next to the scanner on the Spools tab, when Spoolman is set up) to delete filament types and manufacturers you no longer need, each after a confirmation.
  - Spoolman refuses to delete a filament while any spool, archived ones included, still uses it. PrintCtrl then says so plainly, with how many spools still use it, instead of showing a server error.
  - Deleting a manufacturer keeps its filaments and spools; they just no longer show a manufacturer.

### Not included

- **Raw G-code console**: Bambuddy (checked against its main branch of 2026-10-22) has no endpoint for sending G-code; it only sends fixed commands itself (homing, jogging, temperatures, fans). PrintCtrl talks only to Bambuddy and never to the printer directly, so there's no G-code console. It can be added once Bambuddy offers such an endpoint.

### Fixed

- First 1.5.0 build failed: the new texts had apostrophes Android's resource compiler needs escaped. Fixed before the release was made.

### Unchanged

- PrintCtrl still never takes filament off a spool by itself; Bambuddy keeps counting filament use into Spoolman.

## v1.4.0 (2026-10-25)

### New

- **Light mode that follows the device theme**: PrintCtrl now switches between the dark Ctrl / Signal look and a new light one, **Signal Light**, whenever your phone switches between dark and light mode (including scheduled or sunset switching). There's no setting for it in the app; it always follows the phone. Wallpaper colours (Material You) are still never used.
- **Signal Light colours**: a warm off-white background (#F5F5F1), white cards with a thin light-grey border, near-black text (#0B0B0D) and grey secondary text. Everything that's filled with the accent stays the same violet (#B48CFF) with dark text: the big progress card of a printing printer, the job card on the printer page, the main buttons, the selected tab, switches that are on, the PIN squares and the lock and profile squares.
- **Readable violet text on white**: violet text and icons (the slash in **PRINT/CTRL**, **LIVE**, links, the border of the text field you're typing in, the fingerprint key on the lock screen, selected items in lists) use a deeper violet (#6A3BDB) in light mode, because the regular violet is too pale on white. In dark mode they stay #B48CFF.

### Changed

- **Status and navigation bars follow the theme**: light icons on the dark background in dark mode, dark icons on the light background in light mode, still edge to edge. The window behind the app while it starts also follows the theme, so there's no dark flash when your phone is in light mode.
- **Every screen in both modes**: printers, printer page, queue, library, archive and statistics, projects, spools and inventory, settings, profile, notifications, server setup, welcome, dialogs and bottom sheets all use the light palette in light mode. Switches that are off are light grey with a grey knob; progress bars have a light track with a near-black fill; the floating tab bar is white and slightly see-through with a thin border; errors use a deeper red (#D93636).
- **Lock screen in light mode**: white keypad keys with a thin border, PIN squares outlined in grey until typed (then violet), and the violet-outlined fingerprint key. How the lock works hasn't changed.
- **Warnings and low stock** use a deeper amber in light mode so they stay readable on white.
- **Filament colours stay true in both modes**: AMS slots, spool swatches, filament dots and slot badges always show the real filament colour. Very light filament (white, natural, pastels) now gets a darker 1 dp outline so it stays visible on white cards.
- **Home-screen widget follows the theme too**: white card with dark text in light mode, graphite card with light text in dark mode, with the violet progress bar in both.
- **Camera, label scanner and timelapse stay dark** in both modes, so the picture is what stands out.
- The **Theme** setting from before 1.3.0 is still kept in settings and backups, but it doesn't do anything; PrintCtrl only follows the phone.

## v1.3.0 (2026-10-25)

PrintCtrl gets the new **Ctrl / Signal** look shared by every VKNXWorks Ctrl app. Everything works exactly as before: same screens, same features, same settings and same navigation. Only the way it looks has changed.

### Changed

- **New dark look**: a near-black background (#08080A), graphite cards with a thin border, and one violet accent (#B48CFF) for whatever matters most on screen. PrintCtrl's old warm orange is gone from the app, its progress notification and its home-screen widget.
- **New fonts, bundled in the app**: Space Grotesk for all text and headings, and JetBrains Mono for numbers, temperatures, times, addresses and the small capital labels above each section. Both are under the SIL Open Font License and ship inside the APK (nothing is downloaded, no Google font service). They replace Manrope.
- **New top bar on the main tabs**: the **PRINT/CTRL** wordmark on the left and your profile picture on the right as a rounded square. A small violet square on the picture shows that PrintCtrl is connected. Tapping it still opens your profile, servers and Settings. Each tab has a small mono label above its big title (for example **BAMBUDDY · 2 PRINTERS** above **Printers**). The scan, add, projects and library buttons are still next to the profile picture.
- **Printers that are printing get a big violet card**: while a printer prints, prepares or is paused, its card is filled with the accent colour and shows the progress as a giant percentage, the time left and when it'll be done, a progress bar, the job with its picture, nozzle and bed temperatures and the AMS filament colours. Idle, finished, failed and offline printers get a plain dark card with their state in mono capitals and a small square dot.
- **Printer page**: the current job is shown the same way, as a violet card with the progress as a giant percentage, the current stage, the job picture, layers, time left, finish time and elapsed time. Print controls (pause, resume, stop, speed, light, skip parts, plate cleared) are now rounded squares; the active one is violet. Temperature, filament, fan and other sections have mono capital headings.
- **Filament colours stay true**: AMS slots, spool swatches and filament dots still show each filament's real colour; they're now rounded squares instead of circles.
- **Spool lists**: spools sit in dark bordered cards with their real colour swatch, the name, then material, grams left, location and ID in mono. The amount-left bar is light grey, or amber when the spool runs low; **LOW STOCK** is shown in mono capitals.
- **Queue and Archive**: jobs and prints are bordered cards; the job that's printing has a violet border, and each print's result (**SUCCESS**, **FAILED**, **CANCELLED**) is shown in mono capitals with a coloured square. Archive statistics show their label in mono capitals above the number.
- **New tab bar**: a floating dark bar with rounded corners near the bottom of the screen. The selected tab is a violet block with its icon and name; the other tabs are icons only. Lists leave room at the bottom so nothing hides behind it. Tablets and unfolded foldables keep the side rail, now with the violet selection.
- **Sub-screens** (printer, spool, settings and so on) have a square back button and the title in Space Grotesk instead of the old Material top bar.
- **Switches** are now rounded rectangles: violet with a dark knob when on, dark grey with a grey knob when off. TalkBack still announces them as switches.
- **Settings, profile and grouped lists**: rows sit in bordered cards with thin dividers between them and mono capital section labels (**PRIVACY AND SECURITY**, **SERVERS**, **ABOUT**). The profile page shows a violet **PC** square, the app name and the server address in mono. **Support PrintCtrl** is now a violet button at the bottom of the profile page, above **GOOGLE-FREE · TELEMETRY-FREE · ARM64**. The Settings row on the profile page has a sliders icon instead of a gear.
- **App lock**: a violet rounded square with a lock, **VKNXWORKS · CTRL**, a large **PrintCtrl is locked** title, and the PIN shown as small squares that turn violet as you type. The keypad has three columns of tall rounded keys with mono digits. When fingerprint unlock is on, a violet-outlined fingerprint key sits bottom left (it turns into **OK** once you've typed enough digits for a PIN longer than your usual one); the delete key is bottom right. The PIN and fingerprint checks themselves haven't changed.
- **Buttons, text fields, dialogs and sheets**: the main button on a screen is violet with dark text and rounded corners. Text fields are dark with a thin border that turns violet while you type. Dialogs and bottom sheets are dark graphite with rounded corners and a thin border. Progress bars are thin with rounded ends.
- **Icons** throughout are the outlined style.
- **Status and navigation bars** match the near-black background, with light icons, edge to edge.

### Removed

- **Theme and wallpaper colours**: the **Appearance** section in Settings (the **Theme** choice of system, light, dark or black, and **Wallpaper colours**) is gone. PrintCtrl is always dark now and never takes colours from your wallpaper. Your old choice is still kept in settings and backups, but it no longer does anything.
- **Frosted-glass effect** behind the tab bar, along with the blur library that drew it. The new tab bar is a solid, slightly see-through dark bar.

## v1.2.6 (2026-10-22)

### Fixed

- **PrintCtrl now asks for notifications on a fresh install.** On Android 13 and newer an app has to ask before it can show notifications, but PrintCtrl only asked when you switched a notification setting on. The print progress notification is on from the start, so nobody ever switched it on, the question never came, and print progress, first-layer checks and alerts were silently never shown. PrintCtrl now asks once, the first time its main screens are on screen after you've added your servers (and unlocked the app, if the app lock is on). If you've already answered, it doesn't ask again.
- **Allowing notifications from Settings > Notifications works properly.** Tapping the warning at the top used to show Android's question and open Android's notification settings at the same time, so the question was usually lost behind the settings page. Now it shows Android's question while Android still allows it, and only opens PrintCtrl's notification settings when Android won't ask any more (after you've said no twice, or when notifications were switched off in Android's settings). Opening Android's question no longer locks the app either.

### Changed

- **Notification switches no longer look on while notifications are blocked.** While Android blocks PrintCtrl's notifications, **Settings > Notifications** shows **Notifications are blocked** with an **Allow** button, and the **Progress notification**, first-layer check, event and low-stock switches show as off. Turning one of them on asks for notifications first. Your choices are kept, so everything comes back as you had it once notifications are allowed. The screen updates as soon as you come back from Android's settings.
- **The Notifications row in Settings says when they're blocked.** Instead of the alert mode, it shows **Notifications are blocked** in red until notifications are allowed again.

## v1.2.5 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app**: once you'd left PrintCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** did nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while PrintCtrl was still coming back on screen, and the phone dropped it without answering, which left PrintCtrl waiting for an answer that never came. Now the prompt only opens once PrintCtrl is fully back on screen, a prompt that never answered can't block the next one, and the lock screen offers your fingerprint again every time you come back to it, not just the first time after it locked.

## v1.2.4 (2026-10-21)

### Fixed

- **Fingerprint unlock works again**: PrintCtrl didn't ask Android for permission to use the fingerprint sensor, so the phone always answered that no fingerprint was available and **Unlock with fingerprint** in the app lock settings could never be turned on. PrintCtrl now has that permission, so you can turn fingerprint unlock on (strong biometrics only, as before). The PIN keeps working as it did.

### Security

- **Sharing a file to PrintCtrl only accepts files from other apps**: a specially written address (with a user number in front of PrintCtrl's own name, like `content://0@…`) could get past the check that keeps PrintCtrl from reading its own private files when another app "shares" them. The check now looks past that number, so only files offered by another app are accepted.

### Privacy

- **No hidden dependency list in the APK**: Android's build tools used to tuck an encrypted list of the app's libraries, readable only by Google, into the APK's signature block. It's no longer added, so the APK holds nothing that only Google can read and passes F-Droid's check for it. Nothing changes in the app itself.

## v1.2.3 (2026-10-21)

### Changed

- **All text is now in one place, ready for translations**: the last error messages that were still written into the code now come from the app's text file too.
- **Clearer wording for a few errors**: "Bambuddy isn't connected." and "Spoolman isn't connected." now end with a full stop; saving a backup, a camera snapshot or a printer file that can't be written says "Couldn't write the file." (before: "No output" or "No output stream"); a backup that can't be opened says "Couldn't read the file." (before: "No input"); an empty download says "The server sent an empty answer." (before: "Empty answer"); and an oversized camera frame says "A camera frame was too large to show."

## v1.2.2 (2026-10-21)

### Changed

- **Settings moved to your profile picture**, the same as in every Ctrl app: the round button at the top right of every tab is now the series' profile picture (PrintCtrl has no account of its own, so it's the placeholder picture) instead of a person icon. It opens the same page as before, now called **You** (before: "Account"), with your servers, the address in use, **Settings** and **About**. There was already no other way into Settings, so nothing else moved.
- **The You page** now starts with a card showing PrintCtrl and which servers you've set up (Bambuddy, Spoolman or both), like the You page in the other Ctrl apps.
- Messages that pointed to "Account › Servers" or "Account › Address in use" (a refused API key, a changed certificate, the second-address help when adding a server, and the welcome screen) now say to tap your profile picture and look on the You page.
- **README**: Getting started, notifications, addresses, the app lock and Support now say "tap your profile picture › …" and name the **You** page.

## v1.2.1 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in Settings › Privacy and security, both off by default, the same in every Ctrl app. **Hide in screenshots** keeps PrintCtrl out of screenshots and screen recordings (and blanks its preview in recent apps); **Hide in recent apps** only shows a blank card in the recent apps view, so screenshots still work. Until now PrintCtrl's preview in recent apps was always blank: it now shows the app unless you turn on **Hide in recent apps** (or the app lock). If you turned on the single switch in 1.2.0, both new switches start on
- **Always protected, whatever the switches say:** the server setup screen (where the API key can be shown), the lock screen and the PIN screens are never in screenshots or screen recordings, and with the app lock on the recent apps view always shows a blank card
- **README**: the App lock section uses the same wording as the other Ctrl apps and describes the two switches

## v1.2.0 (2026-10-21)

The app lock: the same one as in every other Ctrl app, with its own PIN, optional fingerprint unlock and your API key and logins sealed while PrintCtrl is locked.

### New

- **App lock** (**Account › Settings › Privacy and security › App lock**, off until you turn it on). PrintCtrl asks for its own app PIN when you open it. The PIN needs at least 6 digits and is separate from your phone's; very obvious ones like 111111 or 123456 are refused. You choose it twice when turning the lock on
- **Unlock with fingerprint** (optional): only strong biometrics such as your fingerprint, not face unlock that only uses the camera, which a photo can sometimes fool. The PIN is still needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock
- **Lock again**: as soon as you leave the app (the default), after 1, 5 or 15 minutes or 1 hour away, or only when the app restarts. Picking a file to upload, saving or restoring a settings backup, opening a project link, ntfy or Android's notification and battery settings from PrintCtrl doesn't count as leaving, unless you stay away longer than 5 minutes
- **Change app PIN** asks for your current PIN first, and turning the app lock off asks for the PIN too
- **Forgot PIN?** on the lock screen removes Bambuddy and Spoolman with their API key and logins, and the printer data, pictures and notifications kept on the phone, so you can set them up again. Nothing changes on your servers or printers
- **Hide in screenshots and recent apps** (Settings › Privacy and security, off by default): blocks screenshots and screen recordings everywhere in PrintCtrl. PrintCtrl's preview in recent apps stays blank as before

### Changed

- **Settings** are in the same order as in the other Ctrl apps: Appearance first, then Notifications, the new **Privacy and security**, and then Spools, Costs, Camera and Backup
- **Notifications with the app lock on:** alerts, the progress notification and the first-layer check need to reach Bambuddy while PrintCtrl is locked, so with any of them on your API key and logins stay encrypted with the Android Keystore only, as without the app lock, and every notification keeps working. The Privacy and security group says so while it applies. Turn notifications and the progress notification off to keep them sealed with your PIN too
- **The widget and the Quick Settings tile** keep showing the last printer state while PrintCtrl is locked, and open its lock screen when tapped
- **README**: new App lock section, project links listed under Privacy, and AdCtrl and MemoCtrl added to the Ctrl series table

### Fixed

- **Instant notifications that started PrintCtrl were dropped.** When a push from Bambuddy arrived while PrintCtrl wasn't running, it was ignored if the app hadn't read its settings yet. It now reads them first, so the alert shows
- **Background checks that started PrintCtrl used the default settings**, so they could notify events you had turned off. They now use your saved settings

### Security

- **Your API key and logins are sealed while PrintCtrl is locked** (with notifications and the progress notification off). They're also encrypted with a key that only exists in memory while PrintCtrl is unlocked and is wiped the moment it locks; the connections to your servers drop them too. A locked PrintCtrl, or a copy of its files, can't reach your servers. While locked, none of PrintCtrl's screens are kept, so nothing can be read from them
- **The server setup screen blocks screenshots and screen recordings**, because the API key can be shown in clear text there
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying PrintCtrl's files to a computer isn't enough to try PINs there
- **Wrong PINs lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again with your PIN

## v1.1.1 (2026-10-20)

### Changed

- **64-bit ARM phones only.** PrintCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## v1.1.0 (2026-10-20)

### Changed

- **Push notifications through ntfy only.** Instant alerts ("Instantly, through ntfy") now always come through the [ntfy](https://f-droid.org/packages/io.heckel.ntfy/) app; other push apps can no longer be picked, and the "Push app" choice is gone. PrintCtrl asks ntfy for its address by itself as soon as you choose instant alerts. If you used another push app, PrintCtrl cancels its registration there when you update and switches to ntfy if it's installed. Your push address then changes, so copy the new one under Account › Settings › Notifications and paste it into the webhook provider in Bambuddy. Until ntfy is installed, instant alerts are off, but the hourly background check keeps running, so you still get alerts, just later
- **"Install ntfy" button**: when ntfy isn't on your phone, the notification settings say so and offer an Install ntfy button that opens ntfy on F-Droid. The screen checks again when you come back to it, and PrintCtrl then gets its address from ntfy straight away
- **"ntfy temporarily unavailable"** is shown when ntfy reports that your ntfy server can't be reached for now. Your address stays the same and alerts arrive again once the server is back
- If ntfy refuses the registration, the reason is shown with **Tap to try again**
- **QR code scanning** (Spoolman labels and Bambuddy's API-key QR code) now uses zxing-cpp, an independent open-source barcode reader, instead of the previous reader library. Scanning works as before and still happens entirely on your phone

### Security

- PrintCtrl only takes push messages from the ntfy app: on Android 14 and newer, a push that Android reports as sent by any other app is ignored, on top of the secret token every push must carry

### Privacy

- **Google-free and de-Googled**: nothing from Google is left in PrintCtrl. The QR code reader library published by Google is replaced (see above), and the last mentions of Google are removed from the app's texts and setup notes, such as "PrintCtrl doesn't use Google's push service" in the battery settings. PrintCtrl still has no Google Play services, Firebase or other Google services, never contacts Google, and works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps)
- **README**: a "Google-free and de-Googled" statement, and the notification setup steps now describe ntfy as the only push app, with the background checks as a fallback

## v1.0.3 (2026-10-20)

### Privacy

- **No more usage stats: PrintCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting in Account › Settings and the one-time question after setting up a server. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. PrintCtrl now only talks to your own Bambuddy and Spoolman servers

### Changed

- **README**: a Screenshots section (screenshots are coming soon), a new Privacy section and a "Telemetry-free" badge, and a link preview image (`.github/assets/social-preview.png`) with PrintCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere

## v1.0.2 (2026-10-19)

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of the Account page (tap the profile button at the top right)
- New **Report a bug** row in About opens PrintCtrl's GitHub issues, where you can report a problem or suggest an idea
- The "Source code and issues" row is now just **Source code**, since bugs have their own row

## v1.0.1 (2026-10-19)

### New

- **Support PrintCtrl** under **About** at the bottom of the Account page (tap the profile button at the top right) opens VKNXWorks' GitHub Sponsors page in your browser. PrintCtrl is free and open source, and sponsoring helps keep it that way
- **Source code and issues** in the same **About** section opens PrintCtrl's GitHub repository, where you can read the code or report a bug
- **Licence** in the same section opens the GNU General Public License v3.0 that PrintCtrl is released under

## v1.0.0 (2026-10-19)

PrintCtrl 1.0: managing your print history and library, projects, printer charts, and Bambuddy's own spool inventory for setups without Spoolman.

### New

- **Favourite prints.** Star or unstar a print from its page. Starred prints show a star in History, and a new **Favourites** chip shows only them
- **Notes and tags on prints.** A print's page has an **Edit** button for its notes and tags; tags you've used before are offered to pick from. Tags show on the print's page and in the History list
- **Delete a print.** PrintCtrl first asks Bambuddy what goes with it and tells you how many queue entries are removed too; a print that's running from the queue right now can't be deleted. You choose whether it also leaves the statistics (otherwise its filament, time and cost keep counting). History updates by itself afterwards
- **Library folders.** Browse into folders with a tappable path at the top (Back goes up a folder), and create, rename and delete folders (deleting asks first and warns that everything inside goes too). Read-only NAS folders can't be changed
- **Manage library files.** Each file has a ⋮ menu to **Rename** (the extension is kept), **Move** to another folder or the top of the library, or **Move to trash**. Search looks through every folder and shows which folder a file is in, and uploading while a folder is open puts the file there
- **Library trash** (button at the top of the library): deleted files with their size, the folder they came from and when Bambuddy removes them for good. Restore a file, delete it for good, or empty the trash; anything permanent asks first
- **Projects.** A new button at the top of the Queue tab opens Bambuddy's projects, filtered by Active, Completed, Archived or All. Each card shows the cover picture and colour, status, priority, progress towards the target, prints done, failed and queued, sub-projects and the due date ("Overdue since …" when an active project is late)
- **A project's page:** progress towards the print and parts targets; an overview with what's done, failed, printing and queued, print time, filament, filament and electricity cost, parts to buy and spend against the budget; notes, tags and the project link; sub-projects; its library files with how often each was printed (tap to print one); its prints (tap to open); the parts list with quantities, prices and where to buy; and a timeline. Creating and editing projects isn't in the app yet; do that on Bambuddy's web page
- **Temperature history.** A new row on the printer page opens charts of the nozzle and bed (and chamber or second nozzle on printers that have them) for the last 1 hour, 6 hours, 24 hours or 7 days, with the target as a dashed line, the lowest, average and highest reading, a temperature scale and times. AMS units with a humidity sensor (AMS, AMS 2 Pro, AMS HT) get humidity and temperature charts too. Pull down to refresh; gaps where the printer was off are left open
- **Pressure advance.** A new row on the printer page lists the K-factor calibrations stored on the printer: pick the nozzle size, see each profile's K value, filament, linked AMS slot and any note from Bambuddy, grouped by nozzle type. Read-only, because Bambuddy only lets an admin change them
- **Firmware updates.** The Firmware row on the printer page now says whether the printer is up to date or which update is available (as Bambuddy checks with Bambu Lab). Tap it for the release notes and how to update on the printer or in Bambu Handy. PrintCtrl never starts a firmware update itself
- **Spools without Spoolman.** With only Bambuddy set up, the Spools tab now shows the spools in Bambuddy's own inventory, with search, a material filter, archived spools and "Running low" marking. If Bambuddy keeps its spools in Spoolman, the tab shows those through Bambuddy, with a hint that adding Spoolman itself gives live weights, label scanning and SpoolmanDB
- **A spool's page (Bambuddy inventory):** what's left, the AMS slot it's in, filament details, location, empty-spool weight, price per kg, RFID tag and notes. **Weigh in** (shows the result before saving, and records the reading and when you weighed), set what's left as a correction (both wait while the spool's printer is printing, since Bambuddy adds that print's usage when it finishes and it would otherwise be counted twice), edit the brand, material, type, colour, location, price and note, put it in an AMS slot or take it out, and archive, restore or delete it (asks first)
- **Add a spool to Bambuddy's inventory:** brand, material, type, colour name and colour (with a swatch), full and empty spool weights, what's left (full by default), price per kg, location and note
- **Bambuddy's inventory everywhere spools appear:** "Put a spool in this slot" and "Take the spool out" on the printer page, the not-enough-filament warning when sending a print, and low-stock alerts (tapping one opens the spool) all work with Bambuddy's inventory when Spoolman isn't set up. The "Spools running low" switch in Notifications now shows for these setups too

- **Back up and restore settings** (Account › Settings › Backup). Saves a file wherever you choose with your app settings and your servers (addresses, which address is in use, trusted certificates). API keys, passwords and proxy logins are never included, and neither is your usage-stats choice. Restoring checks the file and asks first; a server already set up at the same address keeps its API key and login, otherwise PrintCtrl tells you which server needs its key entered again and opens its setup
- **Wide screens.** In landscape, on tablets and on unfolded foldables, printer cards sit side by side, and lists and pages keep a comfortable reading width instead of stretching edge to edge. On a wide screen held sideways, the printer page shows the camera on the left with the rest of the page scrolling beside it

### Changed

- The camera on the printer page now tells screen readers that tapping it opens it full screen
- When an action isn't allowed with your API key, the message now names the exact permission to turn on in Bambuddy ("Manage Archives", "Manage Library", "Manage Inventory", "Read Status")
- A print's page puts its action buttons in a row that scrolls sideways, so all of them fit on narrow phones

PrintCtrl still never takes filament off a spool by itself: every change to a spool is one you make and confirm.

## v0.5.0 (2026-10-19)

PrintCtrl no longer picks between your two server addresses on its own: you choose which one it uses. It is also fully Google-free now.

### Changed

- **You choose the address.** If you saved two addresses for Bambuddy or Spoolman (for example home and remote), pick the one PrintCtrl uses under **Account › Address in use**. Each server has its own choice, and PrintCtrl stays on it until you change it, also when your Wi-Fi, mobile data or VPN changes
- **After updating, PrintCtrl uses each server's first address.** Your second address is still saved; pick it under **Address in use** when you want it
- **Editing a server keeps your choice.** Changing a server's key or addresses keeps using the address you picked, as long as it's still one of the saved addresses; otherwise PrintCtrl goes back to the first one
- **"Can't connect" offers the other address.** When the Printers or Spools tab can't get through to a server that has a second address, a bar says which address is in use with a **Use first address** or **Use second address** button. Nothing changes until you tap it
- **Account › Servers** shows the address in use right away instead of "Connecting…" while addresses were being tried
- The help text under **Second address** on the setup screen now explains the manual choice
- **README** brought up to date with v0.4.4: the feature list mentions the nozzle and bed temperature graphs on a printer's page, choosing the currency for print costs, and which printer actions ask before they happen (stop, resume, homing, loading and unloading filament, skipping parts, "plate cleared" and starting a queued job). New bullets describe what PrintCtrl keeps off the lock screen and the recent-apps view, that Pause and Resume in a notification need an unlocked phone, and that files shared to PrintCtrl are only uploaded after you confirm. Requirements say the camera (QR codes) and NFC (spool tags) are optional, and the tips mention the "Not encrypted (HTTP)" mark under Account › Servers

### Removed

- **Automatic address switching.** PrintCtrl no longer tries your addresses one after the other to see which answers, and no longer checks again whenever the phone switches networks

### Privacy

- **Google-free.** PrintCtrl no longer asks Google Play services for an emoji font when it starts; emoji use your phone's own font. PrintCtrl uses no Google Play services, Firebase or Google servers
- **Your API key and proxy login only go to the address you picked.** PrintCtrl no longer sends test requests to your other saved address in the background

## v0.4.4 (2026-10-19)

A security and privacy check of the whole app. Nothing you rely on goes away; a few printer actions now ask before they happen, and less shows on the lock screen.

### Security

- **Pause and Resume in notifications need an unlocked phone.** The buttons on the print progress notification and the first-layer picture used to work straight from the lock screen, so anyone holding your phone could pause or restart a print. Android now asks you to unlock first, then carries out the tap
- **Resuming a print asks first.** Tapping Resume on a printer's page shows "Resume the print?" and a reminder to keep hands and tools away from the print head, so a stray tap can't set the printer moving
- **"Plate cleared" asks first.** Confirming the plate is clear can make Bambuddy start the next queued job straight away, so the button now asks you to check that the build plate is empty and back in place
- **Starting a queued job asks first.** "Start now" in the Queue tab shows "Start … now?" with the same plate check before the job is sent to the printer
- **Unloading filament asks first,** like loading already did: the printer heats the nozzle to pull the filament out
- **Other apps can't open the "Stop the print?" question.** Only the Stop button in PrintCtrl's own notifications opens a printer's page straight into that question. Other apps can still open PrintCtrl, but not with that question already showing
- **Shared files are only uploaded after you agree.** Sharing a 3MF, G-code or STL to PrintCtrl (or opening one with it) now asks "Upload to Bambuddy?" with the file name first. Before, the upload started straight away
- **Only files from other apps are accepted.** PrintCtrl ignores shared file addresses that point into its own storage or at a plain file path, so another app can't trick it into uploading PrintCtrl's own settings to your server. Web pages can no longer hand files to PrintCtrl either
- **The Quick Settings tile asks to unlock the phone** before it opens a printer's page from the lock screen
- **Camera frames have a size limit.** A broken or hostile stream that claims a frame of hundreds of megabytes is dropped and reconnected instead of making the app run out of memory and close
- **Files saved from the SD card get a safe name.** Folder parts, control characters and leading dots are removed from the name before the file goes into Download/PrintCtrl
- **Large uploads no longer load the whole file into memory.** Files you upload to the library are streamed from the phone, so a very large file can't crash the app

### Privacy

- **Less on the lock screen.** When your lock screen hides sensitive content, PrintCtrl's notifications now show only what kind of notification it is ("Print running · 45%", "First layer done", "Printer update", "Filament running low"), without printer or job names and without the camera picture. With full contents allowed on the lock screen they look the same as before
- **No PrintCtrl screen in the recent-apps preview.** Android's app switcher shows a blank card for PrintCtrl instead of a snapshot of your camera, prints or the API key on the setup screen. Before, only the server setup screen was hidden
- **Removing a server removes what the app kept from it.** Removing Bambuddy also clears saved print covers and thumbnails, downloaded timelapses, the widget and Quick Settings tile contents, remembered print states and its notifications; removing Spoolman clears its low-stock records and cached pictures
- **The push address is copied as sensitive.** Anyone who has your ntfy push address can send notifications to your phone, so "Copy address" now marks it as sensitive: Android hides it from the clipboard preview and keyboards don't keep it in their clipboard history
- **Push messages are kept short.** A notification made from a push message shows at most 500 characters of title and text
- **Usage stats stop at once when switched off.** If you turn off usage stats, anything still waiting to be sent is thrown away immediately. Each time you open the app is now a new stats session, even if Android kept PrintCtrl running in the background in between (this only matters if you opted in)

### Changed

- **Servers on plain HTTP are marked.** Under Account › Servers, a server you reach over HTTP now says "Not encrypted (HTTP)" next to its address, as a reminder that its API key or login travels unencrypted
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates. No change to the app itself.

## v0.4.3 (2026-10-19)

### New

- **Optional anonymous usage stats.** After you set up Bambuddy or Spoolman, PrintCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Account › Settings › Usage stats**
- **What's shared:** which screens you open (for example "Printers", "Printer", "Spool" or "Settings", never which printer, spool, file or print), whether Bambuddy, Spoolman or both are set up, your notification mode, which print controls you use (pause, resume or stop, and whether from the app or a notification), which kinds of spool changes you make (weigh, adjust, edit, link an NFC tag, archive, add, put in or take out of an AMS slot), the app version, Android version, phone model, language, and phone or tablet
- **What's never shared:** your server addresses, API keys or logins, printer names or serial numbers, file or job names, spool details such as filament, colour, weight or location, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Builds you make from source can't send stats at all, and the setting doesn't appear in them
- The README has a new **Usage stats** section listing exactly what's collected

## v0.4.2 (2026-10-19)

### New

- **Choose the currency for print costs.** Account › Settings › Costs › Currency shows costs in Statistics and on a print's page in the currency you pick (euro, US dollar, pound, Swiss franc, Nordic and Central European currencies and more), written the way your phone writes money. "Same as Bambuddy" (the default) keeps using the currency set in Bambuddy. Amounts aren't converted: Bambuddy works out costs from the prices you entered there, so this only changes the symbol. Handy when Bambuddy is still on its default of US dollars but your prices are in another currency

## v0.4.1 (2026-10-19)

### Changed

- **The camera opens faster.** One camera stream per printer is now shared by the whole app, so opening the camera full screen from the printer page continues the picture that's already running instead of starting a new connection. After you leave the camera, the stream stays open for another 30 seconds, so going back to the printer (or into full screen again) shows a live picture right away, and Bambuddy keeps its connection to the printer open, which is the slow part to start
- **The last picture shows straight away.** Opening a camera you've watched before shows its last picture at once with a "Connecting…" label, instead of a black box with a spinner, until the live picture takes over
- **Quicker start and reconnect.** The camera's access token is fetched as soon as Bambuddy is reachable rather than when you open the camera, and a dropped stream reconnects after half a second the first time instead of three seconds

### Fixed

- **The camera kept reloading when you scrolled the printer page.** Scrolling the camera out of view stopped the stream, so it had to load again when you scrolled back up. The stream now keeps running for as long as the printer page is open

## v0.4.0 (2026-10-19)

### New

- **Live Update on Android 16.** The print progress notification is now an Android 16 Live Update: a chip in the status bar showing the percentage ("Starting" while the printer gets ready, "Paused" while paused), and a spot at the top of the lock screen and notification shade with a progress bar the printer icon rides along, amber while paused. Phones that show Live Updates (including ColorOS 16) pick it up automatically. If you've turned Live Updates off for PrintCtrl, Notifications › While printing says so and opens the setting. Older Android versions keep the normal progress notification
- **First-layer check.** Once the first layer of a print is down, a notification shows a camera picture of the bed so you can spot a print that isn't sticking or is going wrong, with **Pause** and **Stop** right on it (Stop still asks first). It comes once per print, only while the print is still near its start (a print PrintCtrl first sees further along is skipped rather than reported late), and is cleared when the print ends. It needs PrintCtrl to see the print starting, so it works best with the progress notification on. On by default; turn it off under Notifications › While printing › First-layer check
- **What your prints cost.** Bambuddy already works out each print's filament cost from your spool or filament prices, and its electricity cost from a smart plug. PrintCtrl now shows them:
  - **Statistics:** "Filament cost" and, with a smart plug, "Electricity cost" tiles for everything printed, plus **Cost per month** for this month and the five before it. Reprints count every time, just like Bambuddy's own statistics
  - **A print's page** shows its filament and electricity cost (with the kWh used)
  - Amounts are in the currency set in Bambuddy, written the way your phone writes money. Prices and the currency are set in Bambuddy's settings; the cost lines only appear once Bambuddy has costs to show

## v0.3.0 (2026-10-19)

### New

- **Pick a spool right from an AMS slot.** Tap a slot on the printer page and choose "Put a spool in this slot": a list of your Spoolman spools opens, with spools of the slot's material first and a search box. Picking one links it to the slot through Bambuddy, which also sets the slot's filament on the printer. **Take the spool out** unlinks it again
- **Enough filament?** When you send a file or an earlier print to a printer, each filament now warns in red if the spool linked to its slot has less left than the plate needs (by Spoolman's count), for example "Bambu PLA Basic Black has 42 g left; this needs 87 g"
- **SD card files** on the printer page: browse the folders on the printer's card, see how much space is used, save any file to the phone's Download/PrintCtrl folder, and delete files (asks first). Goes through Bambuddy and needs "Control Printer" on the API key; the app says so if it's missing
- **Filament used by material** in Statistics: grams (or kilograms) per material, using what Bambuddy measured where it could and the slicer's estimate for successful prints otherwise. Prints with more than one material are listed under their combination, such as "PLA + PETG". Counts your latest 2000 prints
- **Low-stock alerts:** a notification when a Spoolman spool drops below your "warn below" amount (Settings › Spools). Each spool alerts once, and again only after it's been back above the threshold (refilled or weighed in). Several at once become one summary notification. Tapping opens the spool (or the Spools tab). Checked with the background alerts and straight after a print ends; the first check, and the first after changing the threshold, only takes note of spools that are already low so you aren't flooded. Turn it off under Notifications › Tell me about › Spools running low
- PrintCtrl is now in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/), with automatic updates in F-Droid, Droid-ify and Neo Store

### Changed

- "Prints by material" in Statistics is now labelled as such, next to the new grams-per-material list

## v0.2.0 (2026-10-19)

The rest of the app: notifications, spool editing with QR and NFC, the print queue, print history, a home-screen widget and a Quick Settings tile, plus more printer controls.

### New

- **Queue and Archive tabs.** With Bambuddy set up, the bar at the bottom now has Printers, Queue, Archive and (with Spoolman) Spools
- **Print progress notification** while a print runs: progress bar, layers, time left, the clock time it'll be done, a camera picture refreshed every two minutes, and Pause/Resume. Stop opens the app and asks first. It stays live for the whole print, even prints longer than six hours, and goes away a minute after the print ends. Turn it off under Account › Settings › Notifications
- **Alerts** for a finished print, a failed or stopped print, a paused print, filament runout, printer errors, AMS problems and AI failure detection, each with its own switch. Two ways to get them, neither using Google services:
  - **Check every 15 minutes:** the phone asks Bambuddy in the background; nothing to set up on the server
  - **Instantly through ntfy (UnifiedPush):** pick the ntfy app, copy the address PrintCtrl shows and add it to Bambuddy as a Webhook notification provider. Bambuddy's own events (finished, failed, errors, AMS, AI detection) arrive straight away; pauses and runout are still picked up by the app itself because Bambuddy has no event for them. Bambuddy's test message shows up too, so you can check the setup
- **Background guide** in the notification settings: shows whether battery optimisation limits PrintCtrl, opens Android's prompt to allow it, and explains the extra ColorOS steps (auto launch, background activity)
- **Queue tab:** Bambuddy's queue with each job's picture, printer, estimated time and filament. Move jobs up and down or to the top, set or clear a start time, start a job that waits for you (with a warning if Bambuddy thinks there isn't enough filament), and remove jobs. Refreshes on its own every 20 seconds
- **Library and printing a file:** browse and search Bambuddy's file library, or upload a file from the phone. Pick the plate (with pictures for multi-plate files), the printer and which AMS slot feeds each filament; slots are matched automatically by material and colour and can be changed. Options for a timelapse, waiting for a manual start, and a start time
- **Slice on the server:** a model that isn't sliced yet can be sliced by Bambuddy's OrcaSlicer or Bambu Studio sidecar, choosing the printer, process and filament profiles, then printed. Only offered when server slicing is turned on in Bambuddy
- **Share to PrintCtrl:** share a 3MF, G-code or STL from another app (or open one with PrintCtrl) to upload it to the library and go straight to printing it
- **Archive tab:** every print Bambuddy recorded with its picture, result, date, time, filament and printer. Search, and filter by result (successful, failed, cancelled) and by printer. A print's page shows how long it took against the estimate, filament, layers and notes, with **Print again** and its **timelapse** when there is one
- **Statistics:** total prints, success rate, print hours, filament used, prints per week for the last eight weeks, and prints per material
- **Spools tab, now complete:**
  - Search, filter by material and location, sort (material, least left, most left, recently used, newest) and show archived spools
  - Live: weights change on screen as Bambuddy reports use during a print
  - A **running low** mark on spools under a threshold you choose (150 g by default, under Settings)
  - **Spool page** with what's left, what it started with, metres left, filament details and temperatures, location, lot number, empty spool weight and NFC tags
  - **Weigh-in:** put the spool on a scale and enter the total; PrintCtrl shows what's left before saving. **Adjust:** remove or add back filament by hand. Both always ask first, and PrintCtrl never takes filament off a spool by itself (Bambuddy already does that for prints)
  - Edit location, lot number and comment; archive and restore spools
  - **Add a spool:** from a filament you already have, from SpoolmanDB (adds the vendor and filament for you), or a new filament you describe
  - **Put a spool in an AMS slot** through Bambuddy, which also sets the slot's filament on the printer
- **Scan a spool:** the scan button reads Spoolman QR labels (WEB+SPOOLMAN:S-… and …/spool/show/… links) with the camera, and NFC tags held to the phone, and opens the spool. Tags are looked up in Spoolman, then in Bambuddy (which knows Bambu RFID tags). **Link NFC tag** on a spool's page links a tag to it. QR reading uses zxing, which is fully open source
- **Printer page additions:**
  - Tap an AMS slot to load or unload its filament, read its RFID tag again, or see which Spoolman spool is in it. Linked spools are named on the slot tiles
  - Tap the nozzle or bed graph to set its target temperature, or turn the heater off
  - **Move** panel while idle: home (asks first), jog X/Y and the bed by 1, 10 or 50 mm, extrude and retract
  - **Skip parts** of the running print (asks first)
  - **Smart plug** from Bambuddy: on/off state, power draw and today's energy, with a switch. Turning it off asks first and warns if a print is running
  - **Maintenance** from Bambuddy: each item with how close it is to due, and Done to log it
  - **AI failure detection** verdict while printing, when Bambuddy's Obico detection watches the printer
- **Scan Bambuddy's QR code** in the Bambuddy setup: the code Bambuddy shows when you create an API key fills in the address and key
- **Home-screen widget** with each printer's state, progress, when it'll be done and the job's picture. It resizes: wider adds the picture, taller shows two printers. Tap a printer to open it
- **Quick Settings tile** with the running print's progress; tap it to open that printer

### Changed

- The notification, widget and tile open the printer they're about
- Notification settings and a "warn below" setting for spools are new under Account › Settings

### Security

- The push receiver only accepts messages carrying a random secret that PrintCtrl gave the push app; switching push off throws the secret away, so the old address stops working
- Pause and resume from the notification can only be triggered by PrintCtrl's own notification

## v0.1.1 (2026-10-18)

### Fixed

- **Connecting to Bambuddy failed with "Not found on the server"** even with a correct address and API key. The app asked for the printer list at an address without the trailing slash Bambuddy expects, and Bambuddy answers that with "not found" instead of correcting it. The connection test, the Printers tab and the live updates now reach your printers. Every address the app uses was checked against Bambuddy 1.2.5.7

## v0.1.0 (2026-10-18)

The first release: server setup and the Printers tab with live status and camera. Notifications, spool editing with QR and NFC, the print queue, print history and home-screen widgets come in later versions.

### New

- **Connect Bambuddy, Spoolman or both.** Each server is optional: on first start you pick the one you use, and you can add, change or remove either later from the account page (the profile button at the top right). The tabs at the bottom match the servers you've set up
- **Connection test before saving.** PrintCtrl checks that the address really is Bambuddy or Spoolman and that Bambuddy accepts your API key, and tells you plainly what's wrong: the server can't be found, the connection was refused, the key was refused, the key is missing a permission, or the certificate isn't trusted
- **Two addresses per server**, such as your home address and the one you use away from home. PrintCtrl uses the first that answers and checks again whenever your phone changes networks
- **Self-signed certificates** can be trusted per server after checking their SHA-256 fingerprint. Only that exact certificate is accepted for that address afterwards, and you're warned if it ever changes. There is no "trust everything" switch
- **Plain HTTP** is possible for servers on your home network, after a warning that your API key would be sent unencrypted
- **Printers tab** with a big card for each printer in Bambuddy: its state, the job name and picture, progress, current and total layers, time left and the clock time it'll be done, nozzle and bed temperatures, the filament in each AMS slot, and any printer messages
- **Live updates** over Bambuddy's live connection while the app is open; a "Live" badge shows when it's connected. If it can't connect, the printers are refreshed every 10 seconds instead. Pull down to refresh at any time
- **Printer page** with everything about one printer:
  - **Live camera** through Bambuddy's shared camera stream, so it never takes the printer's only camera connection away from Bambuddy. Tap it for full screen with pinch to zoom, drag to look around, double-tap to reset, and a button to save the current picture to Pictures/PrintCtrl
  - **Job details** including how long the print has been running
  - **Controls:** pause, resume, stop (always asks first), print speed (Silent, Standard, Sport, Ludicrous) and the light. Controls only work while they make sense, and a refused command explains which API key permission is missing
  - **Plate cleared** button when Bambuddy's queue is waiting for you to clear the plate before starting the next job
  - **Printer messages (HMS)** marked as error, warning or notice, with Bambu's explanation, the full HMS code, and a button to clear them
  - **Temperature graphs** for the nozzle and bed over the last 15 minutes, with the target as a dashed line
  - **AMS and AMS lite** slots with filament colour, material, the share left (for spools with a Bambu tag) and the slot in use. Humidity only appears on units that report it, so it stays hidden on the AMS lite. The external spool shows too
  - **Fans** with a slider for each fan the printer reports (part cooling on the A1; more on other models)
  - Model, firmware and Wi-Fi signal
- **Spools tab** listing your Spoolman inventory with colour swatches (multi-colour filament shows stripes), vendor, filament, material, grams left with a bar, location and spool number
- **Settings:** camera frame rate, keep the screen on in full-screen camera, theme (follow system, dark, light, pure black) and wallpaper colours
- Every text in the app is in one translatable file, ready for other languages

### Security

- Your Bambuddy API key and any Spoolman proxy password are stored encrypted with a key kept in the phone's secure hardware, and the app's data is excluded from backups
- The API key is only ever sent to the server it belongs to. If a server redirects to another site, the key, any login and the camera token are removed first, and requests with data are never passed on
- An HTTPS connection is never quietly switched to plain HTTP
- The setup screen is hidden from the recent-apps preview while a key might be visible
