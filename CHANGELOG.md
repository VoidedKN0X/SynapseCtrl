# Changelog

All notable changes to SynapseCtrl. Every release on GitHub, in Obtainium and in the CtrlF-Droid repo uses the entry for its version.

## v1.12.8 (2027-01-01)

Checked before this release was published, with a made-up Synapse server on a computer and without a crash of SynapseCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.12.7 with the app lock on, where a wrong PIN was refused, the right one opened the app and the server was kept.

**On an Android emulator**, each time with what the server was sent: the rate limit window without a limit of its own, unchanged, half filled in, with a burst of 0, with 1.5, with 0 after the question, with a new limit and back to the server's default; a limit that couldn't be loaded; a server notice to a name no user can have, to a user of another server and to a right one; a display name opened and left as it was; registration tokens, unchanged and changed; the rate limit window in German, French and Dutch, also with the largest text; and the list for removing someone from a room, in six text sizes on its side and in three upright.

**Not tried:** a real Synapse server, and a real fingerprint.

### Fixed
- **Saving a user's rate limit without changing it turned every limit off for that user. Please look at the users for whom you ever saved this window.** For a user without a limit of their own it showed 0 and 0, and "Save" sent that; for Synapse, 0 messages per second means no limit at all. Such a user's page now says "No rate limit"; "Back to the server default" puts the server's own limit back. The fields are empty now, the window says that the server's own limit applies, and nothing is sent unless you change something.
- Typing 0 messages per second on purpose asks first. A burst of 0, with which a user couldn't send anything, and a number in only one of the two fields can't be saved, and the window says why. When the limit couldn't be loaded, it can't be changed.
- **The number of sign-ups of a registration token that has ended can be changed again.** "Save" also sent its end date, and Synapse takes none that has passed. Now only what you changed is sent, and nothing when you changed nothing.
- A server notice to a name no user can have, or to a user of another server, is marked and can't be sent.
- A display name is only saved after a change.
- In the light theme, a switch that is on is easier to see: it has a darker colour.
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. SynapseCtrl has the same kind of panel; a narrow strip above it stays free now.

## v1.12.7 (2026-12-31)

Checked before this release was published, with a made-up Synapse server on a computer and without a crash of SynapseCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.12.6 with the app lock on, where the PIN and the server were kept, also after a restart; the lock off and on again, and the PIN page on its side, also in German and Dutch with large text. A display name and a rate limit changed with the phone on its side and the keyboard open, in English and in German with the largest text; and the number fields.

**On an Android emulator:** the same questions, and each of these fields: 1.5 for the messages per second, the sign-ups of a token, the days of a purge and the limit of a redaction, and 12,5 for the burst count, were marked and nothing was sent; a whole number arrived as it was typed.

**Not tried:** a real Synapse server, and a real fingerprint. The other questions with a field have the same new form; they weren't each opened again.

### Fixed
- **With the phone on its side and the keyboard open, a question with a field to type in shows the field, and its buttons can be scrolled to.** The buttons stood behind the keyboard, and part of the field too, for example when you change a display name.
- **A number typed with a point isn't ten times as high any more.** The fields for the rate limit, for how often a token can be used, and for deleting old messages left out every sign that isn't a digit, so 1.5 became 15. They now show what you type and mark what isn't a whole number, and nothing is sent until it is.

## v1.12.6 (2026-12-31)

Checked before this release was published, with a made-up Synapse server on a computer and without a crash of SynapseCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.12.5 with the app lock on, where the PIN and the server were kept, also after a restart; a wrong PIN, and the PIN page on its side; the changed text in English, German, French and Dutch; the search fields and the low fields with the keyboard open. Every switch and choice of the settings and the notifications, still there after a new start, and the settings file saved and read back in. Registration tokens made, changed and deleted; old media, one file and media by its ID removed or quarantined; a user made and changed: each sent once.

**Not tried:** a real Synapse server, and a real fingerprint.

### Fixed
- **After a change, the page shows the new state at once.** For about four seconds it still showed the old one, and a second change made in that time was dropped without a word. This was the case for users, rooms, media, reports and registration tokens.
- The text under the app lock said that SynapseCtrl only talks to your own servers. That left something out: the health checks also connect to the public addresses your server names. The text says so now. What the app connects to hasn't changed.
- When creating a user, sending a server notice or adding a server, a field low on the page no longer ends up behind the keyboard.
- With the phone on its side and the keyboard open, the word you type to search is in sight on the Rooms and Users tabs. It stood behind the keyboard.

## v1.12.5 (2026-12-30)

Checked before this release was published, with a made-up Synapse server on a computer and without a crash of SynapseCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 1.12.4 with the app lock on, where the PIN and the server were kept; a wrong PIN; the lock off and on again, with a restart after each; and the PIN page on its side, also in German and Dutch with large text. With normal and the largest text, dark and light: a rate limit saved, a file of a user quarantined, a report about a user deleted, a registration token made, and old media purged, each sent once; and the questions about a new password and about removing messages closed again, with nothing sent.

**On an Android emulator:** every page, sheet and question that could be opened, in German and French with the largest text, upright and on its side.

**Not tried:** a token saved in the very moment the lock goes off (a unit test covers it), a real Synapse server, and a real fingerprint.

**Correction (31 December 2026):** "every page, sheet and question" was too much. Two pages, creating a user and adding a server, had been measured in German, held upright, only with read-only mode on. They were measured afterwards with it off, on the same emulator: nothing was cut off or out of reach.

### Fixed
- **Turning the app lock off can't lose a server's token any more.** A token saved in the moment the lock went off could be saved with the lock's key, which is deleted right after. This was found by reading the code; nobody has seen it happen.
- With large text, more of these is shown before it's cut off: the names and explanations of settings and other rows, file names of a user's media, and reports. Buttons that don't fit beside each other go below each other.
- With very large text, a question's long button and "Cancel" could overlap, so that a tap could land on the wrong one. They now stand under each other, apart.
- With very large text, the name of a field that takes two lines no longer covers the text above it (rate limit, new registration token, removing messages, purging old history).

## v1.12.4 (2026-12-29)

Checked on a Samsung Galaxy S9 before this release was published, with a made-up Synapse server on a computer and test builds shrunk like the released one, without a crash of SynapseCtrl: the update from 1.12.3 with the app lock on, where the PIN and the server were kept; a wrong PIN, the PIN page on its side, Cancel and Back while the lock is saved, and the lock off and on again; and the new icon on Android's own app info page, light and dark.

**Not tried:** the themed icon on a home screen, a real Synapse server, and a real fingerprint.

### Fixed
- The app icon had a black patch between its dots; now only the lines are there, also in the themed icon. Nothing else in the app changed.

## v1.12.3 (2026-12-29)

Checked before this release was published, with a made-up Synapse server on a computer and test builds shrunk like the released one, without a crash of SynapseCtrl.

On a Samsung Galaxy S9: the update from 1.12.2 with the app lock on, where the PIN and the server were kept, also after a restart; a wrong PIN, the PIN page on its side, Cancel and Back while the lock is saved, and the lock off and on again. The server refusing the sign-in while SynapseCtrl was closed: one notification, nothing more sent by three more checks, one try when SynapseCtrl was opened, and Retry once the server took it again. A new password brought everything back and took the notification away, and so did removing the server; a page from something in between, which isn't a refusal, didn't stop the checks. A page that couldn't reach the server loaded again when SynapseCtrl came back to the front, and asked nothing more when it had answered last time. An e-mail address saved after a few seconds of rest on a server that ends its connections: sent once, and saved. The settings file: written whole, also when Android ended SynapseCtrl behind its file page and the PIN was asked in between; when a made-up storage app refused, SynapseCtrl said so and left no file, and an earlier file stayed as it was. Every switch in the settings with the largest text, in English and German.

On an Android emulator: background checks with internet and without, none behind a made-up sign-in page, where "Check now" said why; Retry while the server gave no answer, after which the next Retry still asked; one try after the PIN when SynapseCtrl was opened locked; turning on the fingerprint, with a stand-in for the finger, only after the PIN; a setting that couldn't be saved; settings that can't be read, with "Try again" and "Start over"; long questions in German with the largest text and the phone on its side, readable to the last word; and words typed into a question, still there after turning the phone.

**Not tried:** a real Synapse server, a real fingerprint, and a phone that is really full.

### Fixed
- **Background checks also run while the internet is down.** They waited for a network that reaches the internet, so your server at home wasn't checked just then. The other side of it: on a Wi-Fi without internet, a server you reach through the internet can now be reported as not reachable. On a Wi-Fi with a sign-in page, such as in a hotel, no check runs until you have signed in there, and "Check now" says so.
- **A change no longer gets lost on a connection the server has already ended.** Many servers end an unused connection after a few seconds. In 1.12.2, a change or a sign-in with a password right after that could fail, also several times in a row, although the server could be reached and never got it. Now every change gets a new connection. It still goes out only once.
- The messages after removing a server, when it couldn't be signed out there or an old file couldn't be deleted, are shorter, so that they aren't cut off.
- **A sign-in the server refused isn't sent again by itself.** After a wrong access token, SynapseCtrl's pages and background checks kept sending it, and many servers block you after a few tries. Now SynapseCtrl stops, says why, and shows "Sign in again" and "Retry". Retry asks once more, and so does opening the app. When a background check finds it, one notification says that the checks have stopped. A sign-in page of a proxy or VPN in between doesn't count as the server's answer, so after that everything goes on by itself.
- **Turning on fingerprint unlock asks for your app PIN first.** Before, somebody who got hold of the unlocked phone and could add a fingerprint to it could keep a way into SynapseCtrl.
- **A sign-in can't stay locked when you turn the app lock off.** Each saved sign-in was read twice; if the phone's secure storage failed just at the second reading, it stayed encrypted with the lock that was going, and SynapseCtrl would have asked you to sign in again. Found by reading the code, not seen on a phone.
- **A page that says "Can't reach" loads again when you come back to SynapseCtrl.** It stayed that way until you tapped Retry or opened the page again, also when the connection was long back.
- A setting that can't be saved, for example on a full phone, says so. The switch only jumped back.
- On the PIN page, a long message that goes away no longer moves the keys. While a PIN is being saved the page says so, and Cancel and Back wait for it.
- A long name of a setting isn't cut off after two lines any more with large text.
- The explanation under a switch in the settings isn't cut off any more with large text.
- A question whose words don't fit on the screen, with large text or the phone on its side, scrolls. The end of it was cut off. With the phone on its side its title scrolls along with the words.
- A settings file that can't be written no longer leaves an empty or half file behind.

## v1.12.2 (2026-12-26)

Checked on a Galaxy S9 before this release, in English, with test builds of this version and a stand-in for a Synapse server on a computer: the update from 1.12.1 with the PIN still working and a wrong one refused; the app lock turned off and on again, each with a restart; "Forgot PIN?", after which no server, login or PIN was left on the phone; a damaged list of servers, with and without its second copy, and damaged settings, which "Try again" brought back; a notice to one user with a server that takes it and hangs up, sent six times by 1.12.1 and once now; and an e-mail address added while the server's answer didn't hold the account's list: 1.12.1 removed the others, now nothing is changed, and with a proper answer the others stay. The phone's own screen lock was a stand-in: this phone has none. The repair for "Wrong PIN" from 1.12.1, as released in MemoCtrl 0.16.1, brought one phone with this fault back in.

Only tested on a computer or read in the code: a notice to everyone, the other changes that are now sent once, removing a server, and a full phone. Not tried: a real Synapse server, a real fingerprint or screen lock, a phone with a separate security chip, push, and the other languages on the phone.

### Fixed
- **A change is sent once.** When Synapse had taken a request and the connection broke before its answer, SynapseCtrl's network library sent the request again by itself. A server notice could then arrive several times. Now every change goes out once: notices, users, rooms, media, registration tokens and settings.
- **No answer is no longer shown as "Can't reach the server".** When a change went out and no answer came, SynapseCtrl says that it isn't known whether it was done. After a notice to everyone it says how many users may have got it.
- **Removing a server only counts when it is gone from this phone.** On a full phone it could come back later, with an access token that no longer worked. Now SynapseCtrl says that it couldn't be removed. Removing the last server also deletes damaged files that were kept aside, because its login may be in there. The access token is logged out at the server after that, no longer before.
- **A damaged file can no longer turn the app lock off.** Android reads such a file as empty, and SynapseCtrl then took it for "no PIN was ever set". The lock now has a second copy. If neither can be read, SynapseCtrl stays locked and offers the reset with the phone's own screen lock.
- **Turning the app lock off only counts once that's saved.** If it can't be saved, for example on a full phone, the lock stays on with the same PIN and says so. Before, its keys could be gone while the lock was still there, and no PIN would have opened it.
- **Settings that can't be read are no longer taken for the standard ones.** SynapseCtrl says so, keeps the file, and lets you try again or start over. Until then "Confirm changes", "Hide in screenshots" and "Hide in recent apps" count as on, and the background checks pause.
- **The list of servers and their logins is kept twice.** When neither copy can be read, SynapseCtrl says so and can look again, and adding a server puts the damaged files aside instead of writing over them.
- **Adding an e-mail address or phone number can't remove the others.** Synapse replaces an account's whole list, so SynapseCtrl reads it again just before. When that answer didn't hold the list, for example because something in between answered instead of Synapse, SynapseCtrl took it for "none" and the others were removed from the account. Now nothing is changed then, and SynapseCtrl says so.

## v1.12.1 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Synapse server. A build like the released one, updated from 1.12.0 with the app lock on: the PIN and the login were kept, also after a restart, and a wrong PIN was refused; turned on its side and back, a page kept what was typed on it. A test build with made-up failures of the secure keys and a made-up fingerprint: with the PIN's key failing, nothing on the phone changed, and the PIN worked again once the key did; the fingerprint opened the lock and a new PIN was chosen; with the fingerprint failing too, the reset kept the server, and SynapseCtrl asked to sign in again, which then worked; until then nothing went to the server. Not tried with SynapseCtrl: a phone that really lost its key, a real fingerprint, the reset with a real screen lock, a real Synapse server, and the new pages in Dutch, German and French.

### Fixed
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. SynapseCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your servers and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- **A saved access token that can't be opened is never thrown away.** It stays exactly as it was saved until you sign in again, and nothing is sent to the server without it.
- Turning the phone no longer empties what you were typing on a page.

### Security
- New keys for the PIN and your access token are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v1.12.0 (2026-12-22)

Checked on a phone (Android 16) against a stand-in Synapse server: every tab in English, Dutch, French and German, light and dark, at large text and in landscape; installed over 1.11.3 with a server set up, which was still there afterwards.

### Added
- **The rooms that fill your database.** Rooms has a new **Database** filter: the ten rooms that take the most space in the server's database, biggest first, each with Synapse's estimate of its size. These are the rooms where **Purge old history** frees the most. Needs Synapse 1.83 or newer.
- **Loose ends (forward extremities).** A room's page now shows how many it has and says when that is too many: the usual reason a room has become slow for the server. **Clear loose ends** fixes it after a confirmation; nothing in the room is deleted. Not offered in read-only mode.
- **Show an invite as a QR code**, for someone standing next to you: their camera shows your server and the registration token. The code is kept out of screenshots like the rest of the Invites page.
- **Tap the tab you're on to go back to the top** of its list, on all five tabs (also on the side rail in landscape).

### Changed
- **The Overview shows its numbers at once.** It used to wait for every health check before showing anything; with a check that doesn't answer (a closed federation port, for example) that meant looking at a spinner until the check gave up. Now the users, rooms, media and reports appear as soon as the server has sent them, and the health checks fill in when they are done.
- **A copied password leaves the clipboard after a minute** (new accounts and password resets), unless you copied something else in the meantime.
- **The keyboard is asked not to learn** what you type in the app (user IDs, room names, server addresses).
- **Releases are now also signed with APK Signature Scheme v3**, with the same key as before: updates install as usual. Each build is checked for libraries with known flaws and for permissions that weren't there before, and the app's first unit tests (reading the server's answers, read-only mode, the "type the ID" confirmations, addresses, the QR encoder) must pass before a release is made.

### Fixed
- **An unexpected answer from the server could close the app** instead of showing a message (a text where a number was expected, for example). Older or SQLite-based servers that send yes/no values as 0 and 1 in the user list are now read correctly.
- **Room details were cut after three lines**: access rules, details and the list of state events by type now show everything.
- **The name of the tab you're on sometimes stayed hidden** in the bottom bar after switching tabs; it now shows whenever it fits.
- **Large text:** the Overview's tiles no longer break words in the middle or cut the number ("34 …"): they go under each other, and tiles in one row are equally tall. A room's tags move to the next line instead of squeezing its name down to a few letters.
- **German and French:** "gesehen vor 13 Minuten" and "vu il y a 2 heures" instead of a capital letter in the middle of the line.
- **Typing only "https://" as the address** was accepted as a server called "https".

## v1.11.3 (2026-12-22)

Checked on a phone (Android 16) with a debug build: the setup screen in English, Dutch, French and German.

### Changed
- **Neutral examples in the hints.** The examples shown in the server name, username and address fields (and in the README) now use neutral names and addresses (`example.org`, `alice`) in every language. Nothing else changed.

## v1.11.2 (2026-12-15)

Checked on a phone with a debug build before this release was published, without a server: the setup screen in large text, landscape and Dutch, and coming back after Android closed the app. The other fixes are the same as in the Ctrl apps checked on the phone, and are checked here in the code (this app has no unit tests).

### Fixed
- **Opening the app from a notification, link, share or shortcut after Android had closed it in the background** could do nothing; the app now takes it. Rotating the screen no longer takes the same one twice.
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Empty and error messages** stay clear of the bottom bar and scroll when large text doesn't fit them on screen, so their button is always reachable.
- **Password managers** no longer offer to save secrets that aren't your login (an access token).

## v1.11.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v1.11.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Open the user @neo and the screen briefly turns into the Matrix.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v1.10.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v1.9.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn network of connected dots on teal on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own teal, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v1.8.3 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text in the cards no longer touches the edge.** The filled cards, such as the number tiles on the Overview, had space above and below their contents but none on the left and right, so labels, numbers and rows sat right against the card's rounded edge. The number tiles now keep 14dp and the other cards 16dp of space on each side, like the design.

## v1.8.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.

## v1.8.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v1.8.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** The overview opens with active users inside a glowing ring, lit for their share of all accounts. Rooms, media and reports sit in one row under it.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v1.7.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "SynapseCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v1.6.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in SynapseCtrl's own colour.

## v1.6.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets SynapseCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "SynapseCtrl" small and grey instead of the capitalised wordmark.

## v1.5.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** SynapseCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** SynapseCtrl's accent is now teal instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint teal glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Selected chips are white pills** (black in light mode) instead of violet.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly. Section names are no longer in capitals.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v1.4.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **"Forgot PIN?" now asks for your phone's own screen lock first.** Before, anyone holding your unlocked phone could tap **Forgot PIN?** on SynapseCtrl's lock screen and reset it (removing your servers) to get past the app lock. Now, after you confirm in the dialog, Android shows its own screen-lock prompt (your phone PIN, pattern or password, or a strong fingerprint) and the reset only happens once that succeeds. Cancelling the prompt changes nothing. If your phone has no screen lock, the reset works as before, straight after the confirmation. The dialog text says so in all four languages. Not yet tried on a phone.

### Fixed

- **The purge and room-deletion progress dialogs no longer keep asking forever.** Synapse keeps the progress of a purge or a deletion only in memory, for a while after it ends, and loses it when it restarts. Once it was gone, the progress dialog asked Synapse again every 2 seconds for as long as it stayed open, still showing "Purging…". Now it stops as soon as Synapse says it doesn't know the job any more, or after 5 failed checks in a row, and the dialog says the status is no longer available and how to check the result (look at the room's messages, or the room list); its button then reads **Done**. While SynapseCtrl is in the background the dialogs don't ask at all, and they carry on when you come back.
- **A purge or deletion without an ID no longer opens a dialog that can't work.** If Synapse answered without a purge or delete ID, the dialog opened anyway and asked for the status of an empty ID. SynapseCtrl now just says the job started and that its progress can't be followed.

## v1.4.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **SynapseCtrl in French and German, following the phone's language.** The whole app is now also translated into French (polite "vous" form) and German (informal "du" form), so it covers English, Dutch, French and German. Android picks the language from your phone's settings and falls back to English for any other language. SynapseCtrl now also tells Android which languages it has, so Android 13 and later offer English, Dutch, French and German under Settings › Apps › SynapseCtrl › Language. Technical names (Synapse, LiveKit, ntfy, MatrixRTC, file paths, Matrix IDs, homeserver.yaml settings) stay as they are, and so do error texts that come from your server.

## v1.3.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Health check: Large requests.** A reverse proxy in front of Synapse can keep answering small requests while it rejects every large one (an upload limit that is too small, or a missing temporary folder for request bodies, which gives an nginx "500" page). Chat apps then fail on uploads, key backups and long messages while everything else looks fine. The Overview now sends one test request of about 300 kB to your server's public address (the one client discovery names), without signing in. Synapse refuses it with its normal "missing token" answer, so **nothing is stored or changed on your server**. If that answer comes back, the check passes. If the proxy answers with its own error page instead (413 or any 5xx that isn't Synapse's JSON), the check fails, shows the status and the proxy's name, and counts as a failing health check for the attention list and the **Health check failing** notification. Any other odd answer, or a connection cut off half-way, is a warning. To keep data use low, the test is repeated at most every 3 hours (every 30 minutes while it isn't passing); pulling down on the Overview runs it at once.
- **Health check: LiveKit media server.** Next to the existing calls check (the MatrixRTC service named in client discovery answers), the Overview now also asks LiveKit itself for its health answer, at the place the two documented setups put it: `/livekit/sfu` next to `/livekit/jwt`, or the root of the host when the call service is announced without a path. "OK" passes, "Not Ready" or no answer fails, a server error is a warning. When LiveKit can't be found there (it has its own address), the row says it wasn't checked instead of raising an alarm. Only GET requests, without your token.
- **Sessions and push** on a user's page: every connection Synapse has on record for the account (IP address, when, which app, per device) and the account's pushers (which app or e-mail address gets its notifications, and through which push gateway).
- **E-mail and phone** on a user's page: the e-mail addresses and phone numbers linked to the account, and a dialog to add or remove them. Synapse replaces the whole list when it is saved, so SynapseCtrl shows how many entries are added and removed first, and applies your change to the list as the server has it at that moment.
- **Find an account by e-mail address.** Type a complete e-mail address in the Users search and a row appears above the list that looks up which account it belongs to and opens it. (The normal search only looks at user IDs and display names.)
- **Redact all messages** of a user (not offered for the account you're signed in with): removes the content of everything the account sent, in every room it is in or banned from. You type the user ID to confirm, can give a reason (visible to everyone) and choose how many events per room are gone through (1000, newest first, unless you change it). The server does the work in the background; a dialog follows it and reports events that couldn't be redacted.
- **Message browser** for a room: the room's events straight from the server's database, newest first, 30 at a time, with sender and time; tap one to see all of it and copy it. Encrypted messages show as encrypted: the server can't read them either.
- **SynapseCtrl in Dutch.** The whole app is translated into Dutch (Belgian Dutch, informal). Android picks the language from your phone's settings: Dutch on a phone set to Dutch, English otherwise. There is no language switch in the app; Android 13 and later also let you choose a language per app in the phone's settings. Technical names (Synapse, LiveKit, ntfy, file paths, Matrix IDs) stay as they are, and so do error texts that come from your server.
- **Back up and restore settings** (profile picture › Settings). **Save settings to a file** writes a small file with SynapseCtrl's own settings: Hide in screenshots, Hide in recent apps, which events the background checks notify about, how often they run and the media limit. Servers, access tokens, the app PIN, trusted certificates and the ntfy push address are never written to it. **Restore settings from a file** first shows what the file would set and asks. Restoring never touches the app lock, never turns background checks or push on or off (that changes how your tokens are encrypted), never turns a privacy switch off, and never adds a server or a certificate.
- **Purge old history** of a room: deletes messages older than a number of days from the server's database to free space. Messages that came from other servers are deleted; your own users' messages only when you switch that on. The room's settings, memberships and newest message always stay. You type the room ID to confirm, and a dialog follows the server's progress.

## v1.2.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Changed

- **The Overview no longer adds up all media on every refresh.** To show the local media size, SynapseCtrl goes through the media statistics of every user, 100 users per request, one request after the other (up to 20). It did that every time the Overview refreshed, which is every time you open the tab more than 30 seconds after the last refresh. The total is now kept (in memory only) for 10 minutes and reused when the Overview refreshes by itself. **Pulling down to refresh always adds it up again**, and so does the first refresh after you delete media in the app (one file under a user's media, or **Delete old local media**). What you might notice: for up to 10 minutes the media size can be older than the other numbers, for example right after someone uploaded a lot; pull down to get the current one.
- **The rest of the Overview shows without waiting for the media size.** Users, rooms, reports, the attention list and the health checks now appear as soon as they are loaded; the media size is added up after that. While it is being added up, the tile shows the last known size (or a dash the first time) and the refresh indicator at the top keeps turning. A **Media over your limit** line in the attention list can therefore appear a moment after the rest. If adding it up fails, the tile shows a dash, as before.
- **One request fewer for the user numbers.** The Overview asked your server three times for user counts (all, active, deactivated). It now asks for active and deactivated and adds them up for the total, which is the same number: Synapse counts both kinds when no filter is given. If one of the two requests fails, the total is left out for that refresh (it used to be asked on its own), and the "new users" notification simply compares again at the next check.
- **Background checks skip the media statistics when they don't need them.** A background check only reads the media size for the **Media storage over a limit** notification. With that notification off (the default), the check no longer asks for the media statistics at all; with it on, it reuses a total that is less than 10 minutes old, for example from the Overview you just looked at, and so the notification can come up to 10 minutes later than before in that case.
- **Newer build tools and libraries; nothing changes in how SynapseCtrl looks or works.** SynapseCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.10.1 → 1.13.0, Core 1.16.0 → 1.18.0, Lifecycle 2.9.1 → 2.10.0, Navigation 2.9.1 → 2.9.8, DataStore 1.1.7 → 1.3.0, kotlinx.serialization 1.9.0 → 1.13.0 and kotlinx.coroutines 1.10.2 → 1.11.0. No library was added, and CI's Google-free dependency audit still passes.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions SynapseCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. SynapseCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** SynapseCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.
- **The refresh indicator can't get stuck any more.** Leaving the Overview while it was still loading could leave it marked as loading until the next refresh finished. It is now always cleared when a load ends or is interrupted.

## Project updates (2026-11-20)

Nothing in the app changed.

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. No release has been published by the new workflow yet; the next version will be the first.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause, reproduced on DateCtrl: with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v1.1.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home screen widget is gone.** The **Synapse status** widget (online or not, active users, open reports) has been removed from SynapseCtrl, together with its background refresh. If you had it on your home screen, Android shows an empty or "can't load" box in its place after updating: remove that box by hand. SynapseCtrl cancels the widget's leftover refresh job and deletes the small file with the widget's last numbers the next time you open the app. App shortcuts (New invite, Users, Reports) are unchanged. SynapseCtrl never had a Quick Settings tile.

### Changed

- **Faster start with a pinned certificate.** The connection setup for a server with a self-signed certificate you trusted used to be made on the main thread while the app was starting, twice. It's now made once, on a background thread, with the first request.
- **One connection object at start instead of two.** SynapseCtrl made the active server's connection twice while starting; it now makes it once.
- **Smoother scrolling in Users and Rooms.** The rows of both lists are now marked as one kind of row, so rows that scroll off the screen are reused for the ones scrolling in, next to the count line and the **Load more** button.

### Fixed

- **Profile pictures come back after a network hiccup.** When loading a picture failed because the network dropped, SynapseCtrl remembered the picture as missing and showed the letter instead until the app was restarted. A network failure is no longer remembered: the picture is tried again the next time it's shown. Pictures the server really doesn't have are still remembered as missing.

### Privacy

- The widget's saved numbers (active users and open reports) are no longer kept on the phone, since the widget is gone.

## v1.0.10 (2026-11-20)

### Changed

- **The app icon matches the other Ctrl apps.** SynapseCtrl's icon was drawn in a darker set of greys than the rest of the series: a near-black background, a darker keycap and a front bar you could hardly see. It now uses the same background, keycap and bar colours as the other Ctrl apps, so the icons look like one family side by side. The purple symbol and the themed (monochrome) icon are unchanged.

## v1.0.9 (2026-11-13)

A security and privacy check-up. Nothing works differently, and you don't need to sign in again.

### Security

- **Access tokens in the phone's security chip:** on phones with StrongBox (a separate security chip, such as Titan M on Pixels), the key that encrypts your saved access tokens is now made inside that chip, and falls back to the normal Android Keystore on phones without one. This applies when the key is first made (a new install, or after clearing SynapseCtrl's data); tokens you already saved stay encrypted with the key they have.
- **Health checks read only small answers:** the Overview's health checks follow your server's well-known files to other hosts, so they now read at most 256 KB from each answer (real ones are a few hundred bytes). A host that sends more simply fails that check instead of filling the phone's memory.
- **Checked build tools:** the build now also checks the SHA-256 of the Gradle build tool it downloads, as it already did for every library.

### Performance

- Reading a saved token no longer opens the Android Keystore again each time, so background checks and the widget connect a little sooner.

## v1.0.8 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters SynapseCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.

## v1.0.7 (2026-11-05)

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's updates end in early 2027, so SynapseCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## v1.0.6 (2026-11-05)

### Security

- **No overlays over the lock screen and confirmations.** While the lock screen, a PIN screen (turning the lock on or off, changing the PIN, confirming a change), "Forgot PIN?", or a confirmation to delete, deactivate, erase, quarantine, kick, remove a server, trust a certificate or use plain HTTP is showing, other apps' floating windows (chat heads, screen overlays) are hidden over it, so no other app can cover it or put a fake screen on top. They come back as soon as that screen closes, and work as usual everywhere else. This uses a new install-time permission, "Hide other apps' floating windows"; there's no prompt.
- **PIN screens hidden from accessibility misuse.** On Android 14 and newer, the lock and PIN screens are marked as sensitive, so apps that misuse accessibility access can't read them. Real accessibility tools such as TalkBack keep working. Sign-in and other password fields aren't marked, so password managers keep filling them as before.
- **Stricter intents from other apps.** On Android 16 and newer, other apps can only reach SynapseCtrl with an intent that really matches it. The New invite, Users and Reports launcher shortcuts are now declared for this, so they, the widget and push through ntfy work as before.

### Project

- **Checked dependencies:** every library and build plugin download is now checked against sha256 checksums in `gradle/verification-metadata.xml`, and the build fails on any mismatch.
- **Verifiable releases:** this is the first release with a signed build provenance attestation and the APK's SHA-256 in the release notes. The README explains how to check a download with `gh attestation verify`.

## Project updates (2026-11-05, workflows)

No new app version: these changes are to the repo's build workflows only.

### Project

- **Signed build provenance:** every release from now on gets a GitHub build attestation, signed through Sigstore, which proves the APK was built by this repo's workflow from the tagged commit. You can check it with `gh attestation verify`.
- **Checksum in the release notes:** the release notes end with the APK's SHA-256, so you can check a download before installing it.
- **Least privilege:** the workflows get no permissions by default; each job gets only what it needs, and only the release job can write to the repo.
- **Workflow security check:** a new zizmor check runs on every change to the workflows, offline, with zizmor pinned by its checksum.
- **Code scanning:** CodeQL analyses the app's code every week and on every app change; results go to the repo's Security tab.
- **Dependency checksums:** a new manually started workflow writes `gradle/verification-metadata.xml`, the list of sha256 checksums every library and build plugin download is checked against.

## v1.0.5 (2026-11-05)

Plain HTTP now works over Tailscale, and one more way for other apps to reach into SynapseCtrl is gone.

### Fixed

- **Plain HTTP works over Tailscale.** SynapseCtrl only allows `http://` for addresses on your own network, but it didn't count Tailscale as your own network, so an address like `http://100.101.102.103:8008` or `http://synapse.tailnet-name.ts.net:8008` was refused even with **Allow plain HTTP for this server** switched on. Tailscale's `100.64.0.0/10` addresses and MagicDNS names ending in `.ts.net` now count as private (its `fd7a:115c:a1e0::` IPv6 addresses already did). You still have to switch on plain HTTP for that server and confirm the warning, and a name must still point to a private or Tailscale address, or SynapseCtrl won't send your access token to it.

### Security

- **Other apps can no longer poke SynapseCtrl's start-up profile.** An AndroidX library added a receiver that lets other apps ask SynapseCtrl to write or skip its start-up performance profile. SynapseCtrl doesn't need it, so it's removed. Nothing changes in how the app works.

### Project

- **README:** says plain HTTP works over Tailscale, with example addresses.

## v1.0.4 (2026-11-05)

A privacy and security tidy-up: one permission less, and the README lists everything SynapseCtrl can do on your phone.

### Privacy

- **One permission removed: "run foreground service" (`FOREGROUND_SERVICE`).** Android's background-work library added it, but SynapseCtrl never runs a foreground service: background checks and widget refreshes run as normal background work. Nothing changes in how notifications or the widget work.
- **Less logging in release builds.** Verbose, debug and info log lines, from SynapseCtrl and from the libraries it uses, are now stripped from the app when it's built, so nothing can end up in the phone's system log through them.

### Project

- **Build checks:** every build now checks that the Gradle wrapper in the repo is the official one before running it, and the repo ignores `google-services.json` so a Google services file can never be committed by accident.
- **README:** the permissions table lists every permission the app has, with the reason for each; the privacy section lists every site the app can open (only as links you tap) and says it's Google-free; the Ctrl series list now has all 28 apps, including CallCtrl, ClockCtrl, ContactCtrl, DateCtrl, LijnCtrl, MailCtrl, RecorderCtrl and TextCtrl.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## v1.0.3 (2026-11-03)

The chat app in the Ctrl series is now called ChatCtrl.

### Changed

- **Invites and new accounts name ChatCtrl.** The invite you share from **Invites** now tells people to install **ChatCtrl** (from the CtrlF-Droid repo) or any Matrix app, like Element X. The note on **Create user** says the new user can sign in with ChatCtrl or any Matrix app.
- **README:** the Ctrl series list links to ChatCtrl.

## v1.0.2 (2026-11-02)

A security and trust update: more screens with secrets are kept out of screenshots, and avatars are checked more strictly.

### Security

- **The Invites page is always kept out of screenshots, screen recordings and the recent apps view**, like server setup. Registration tokens let anyone sign up on your server, so they're treated like passwords now, whatever **Hide in screenshots** says.
- **The new-token dialog and the reset-password dialog** are kept out of screenshots themselves too. A dialog is its own window on Android, so before this it could still show up in a screenshot when **Hide in screenshots** was off, even though the screen behind it was hidden.
- **Your ntfy push address** is kept out of screenshots while it's shown on the Notifications page, because it holds the secret ntfy topic.
- **Avatars are checked before they're loaded.** A profile picture address is set by other people (in their profile or a room), so SynapseCtrl now only loads one that is a normal Matrix media address. Anything else shows the first letter instead and never goes into a request to your server.

### Project

- New **SECURITY.md**: how to report a security problem privately, which versions get fixes, and the release key's fingerprint.
- New **issue forms** for bug reports and feature requests, and a link to report security problems privately instead of in a public issue.
- README: a step-by-step **Install** for people new to GitHub, a new **Is it safe to install?** section (open source, built by GitHub Actions, signed with the same key, every permission explained), **How SynapseCtrl is made**, and the full Ctrl series list. The empty Screenshots section is gone.

## v1.0.1 (2026-11-02)

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The sheet's 1dp border was drawn before the sheet slid into place, so a grey rectangle cut across the open sheet partway down and a rounded outline was left near the top of the screen. Sheets are now a plain surface with 26dp top corners and no outline; the dimmed background already sets them apart. Their colour, corners, drag handle, dim and behaviour are unchanged.
- Applies to every bottom sheet in the app, as they all use the same shared sheet. Dialogs keep their thin border, which was already drawn in the right place. The sliding tab bar was checked and is not affected.

## v1.0.0 (2026-10-31)

SynapseCtrl is complete: everything for running your Synapse server from your phone is in this release.

### New

- **Overview** with Synapse's version, active and deactivated users, rooms, local media size and open event reports. Pull down to load it again.
- **Needs attention** on the Overview: failing health checks, open event reports, servers your server can't reach over federation, local media over your limit and database updates that are running. Tap one to go where it can be handled.
- **Health checks** on the Overview, each with a pass, warning or fail and a short explanation: Synapse reachable at the saved address, client discovery (`/.well-known/matrix/client` points apps to your server, and that address answers), server discovery (`/.well-known/matrix/server`), federation (your server answers other servers with its version and signing keys) and calls (client discovery lists your MatrixRTC LiveKit service, and it answers). No outside tester service is used.
- **Users tab:** every local user with avatar, display name, user ID, admin, deactivated, shadow-banned, suspended and guest tags, when they were last seen and how many devices they have. Search by name or user ID, filter by active, admins, deactivated, guests or all, and sort by user ID, display name, newest or last seen.
- **Create users** with a username, optional display name, a generated strong password you can copy, and an optional server admin switch. SynapseCtrl checks the user ID is free first, so an existing account is never changed by mistake.
- **User page** with the profile (change the display name), creation and last-seen time, devices with their IP address and last activity (log out one, or all), joined rooms, uploaded media and the rate limit.
- **User actions:** reset the password (generated and copyable, optionally logging out every device), make or remove server admin, shadow-ban, suspend, lock the account, override or remove the rate limit, quarantine all their media, send them a server notice, and **deactivate** with an optional GDPR erase, explained, which needs the user ID typed in. Admin, ban, lock and deactivate aren't offered for the account SynapseCtrl is signed in with.
- **Invites:** registration tokens with how often they were used, how many sign-ups are left and when they expire. Create one (random or your own, with a number of uses and 1 day to no end date), change or delete it, and **share a ready-made invite** through Android's share sheet with your server, the token and how to sign up with ChatCtrl or another Matrix app.
- **Rooms tab:** every room with avatar, name or address, local and total members, creator and state events, and space, public, encrypted and local-only tags. Search by name, address or room ID, filter by public, empty or large, and sort by name, members, local members or state events.
- **Room page** with members (local people first, tap to open their account), access and encryption settings, room version, history visibility, state events by type and whether it's blocked.
- **Room actions:** make your admin account room admin, remove a local member (as a kick by your admin account), block or unblock the room, quarantine all its media, and **delete the room** with block, purge and an optional new room for the members, after typing the room ID. The deletion runs on the server and SynapseCtrl shows its progress, who was removed and any new room.
- **Media tab:** local media size and file count, the users with the most media, and each user's files (newest or biggest first) with quarantine, lift quarantine, copy the mxc:// address and delete.
- **Media cleanup:** purge cached remote media not used for 7 to 365 days, and delete local media not opened for 30 days to 2 years and larger than a size you pick, keeping profile pictures if you want. SynapseCtrl counts the matching files first and asks you to type the server name before deleting.
- **Quarantine by media ID**, for a single file from your server or another.
- **Reports tab:** event reports newest first with the reason, score, reporter, sender and room. A report's page shows the reported message itself, and leads to the sender's account and the room; delete a report once it's handled. **User reports** (about a whole account) are listed too.
- **Federation:** every server yours talks to, failing ones first with since when and the next try, and **reset connection** for a server that's back up.
- **Server notices** to one user or to every active local user (bots and bridges left out), with a preview and a confirmation.
- **More notifications** from the background checks: new event reports, failing health checks, new users and local media over a limit you set (5 GB to 1 TB), next to unreachable servers.
- **Home screen widget** with your server online or not, active users and open reports. Tap it to open SynapseCtrl. It refreshes with the Overview, every background check and every 30 minutes, and only says SynapseCtrl is locked while your token is sealed by the app lock.
- **App shortcuts** (long-press the icon): New invite, Users and Reports. With the app lock on, SynapseCtrl asks for your PIN first, and a new invite is only created after you confirm it.
- **Avatars** of users and rooms, loaded as small thumbnails from your own server.

### Changed

- The Users, Rooms, Media and Reports tabs now do what they said was coming.
- The Overview shows the server's numbers, attention list and health checks instead of the sign-in summary, and has rows for Invites, Federation and Server notices.

### Security

- The health checks use their own connection that only makes HTTPS GET requests without your token, to your server name and the hosts its discovery files name.
- Read-only mode hides every new action and refuses to send any change, and every change asks for a confirmation (and your fingerprint or app PIN with **Confirm changes** on).

## v0.1.0 (2026-10-31)

The first version of SynapseCtrl, an admin app for your self-hosted Matrix Synapse server. This version signs in to your server and checks admin access; users, invites, rooms, media, reports and health checks follow in the next versions.

### New

- **Add a Synapse server** by its address, like `https://chat.example.org`, or its LAN address, like `http://192.168.0.10:8008`, when the admin API is only open on your network. SynapseCtrl only ever connects to the exact address you enter.
- **Sign in with a password:** SynapseCtrl logs in once with your admin account's username and password and gets its own access token and device, "SynapseCtrl (Android)". The password is never stored.
- **Or paste an access token** from an admin account, for servers without password login (such as servers using Matrix Authentication Service).
- **Admin check:** before a server is saved, SynapseCtrl confirms the account is a server admin and shows the Synapse version. A token SynapseCtrl just made for an account that isn't an admin is logged out again straight away.
- **Clear errors** for the usual setup problems: wrong password, an account that isn't a server admin, an address where `/_synapse/admin` is blocked (with a hint to use the LAN address), a server without password login, and certificate problems.
- **Self-signed certificates:** SynapseCtrl shows the certificate's SHA-256 fingerprint to compare, and from then on accepts only that exact certificate for that server.
- **Plain HTTP** for addresses on your own network, switched on per server after a warning.
- **Overview** with the server's name, Synapse version, whether it's online, the signed-in admin account and how the connection is secured. Pull down to check again.
- **Tabs for Users, Rooms, Media and Reports**, which show what's coming in the next versions.
- **Several servers:** add, switch between, change or remove servers under Servers on the You page (tap your profile picture).
- **Removing a server logs its access token out** on the server first, so it stops working there too. If the server can't be reached, SynapseCtrl still removes it and tells you to log the token out on the server yourself.
- **Read-only mode** per server: hides every action that changes something, and refuses to send one.
- **App lock** with its own PIN and optional fingerprint unlock. While SynapseCtrl is locked, your access tokens stay encrypted with the PIN and nothing is sent to your servers. **Confirm changes** can ask for the PIN or fingerprint before anything changes on a server.
- **Hide in screenshots** and **Hide in recent apps**, two separate switches, both off by default.
- **Notifications** from SynapseCtrl's own background checks (off until you turn them on): a server that can't be reached twice in a row, or whose access token or admin access stopped working.
- **Push through ntfy** (optional): anything that posts to SynapseCtrl's push address makes it check your servers right away.
- **Signal look**, dark or light with your phone's theme.

### Security

- Access tokens are stored encrypted with a key in the Android Keystore, are only sent in the Authorization header (never in a web address), and are never written to the system log.
- SynapseCtrl never follows redirects and refuses to connect anywhere except your saved servers.
- Google-free and telemetry-free: no Google libraries or services, no analytics, crash reporting or tracking.
