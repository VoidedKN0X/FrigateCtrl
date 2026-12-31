# Changelog

What changed in each FrigateCtrl version. Every release on the [Releases page](https://github.com/VoidedKN0X/FrigateCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v3.20.7 (2026-12-31)

Checked before this release was published, with a made-up Frigate server on a computer, and without a crash of FrigateCtrl.

**On a Samsung Galaxy S9**, with test builds shrunk like the released one: the update from 3.20.6 with the app lock on, where the PIN and the sign-in were kept; a wrong PIN; the lock off and on again, with a restart after each; and the PIN page on its side, also in German and Dutch with large text. The main pages with normal and the largest text. The History page upright and on its side, with both text sizes: "+30s" and "−10s" moved the time by that much, and every step button could be reached. A camera's settings scrolled to the last switch, and the profiles, upright and on their side, with the last one tapped; Cancel switched nothing.

**On an Android emulator:** every page, sheet and question that could be opened without real recordings, in German and French with the largest text, upright and on its side; a wrong PIN with the phone on its side; and the notification that alerts have stopped, after the saved password had been made unreadable: it came once and went after signing in again. 3.20.6 said nothing in the same test.

**Not tried:** a session saved in the very moment the lock goes off (a unit test covers it), a phone whose secure storage really lost its keys, a real Frigate server with its live pictures and recordings, two-way talk, saving or sharing a clip, and a real fingerprint.

### Fixed
- **Turning the app lock off can't lose the session any more.** If Frigate gave FrigateCtrl a new session in the moment the lock went off, it could be saved with the lock's key, which is deleted right after; FrigateCtrl then had to sign in once more by itself. Found by reading the code.
- **If this phone can't open the saved password any more, a notification says that alerts have stopped.** Until now the checks in the background just found nothing, without a word. It can happen when the phone's secure storage loses its keys, for example after a system update.
- **With large text, the Health page can be read.** The cameras' names were broken letter by letter beside their numbers. Names now stand above their numbers, there and in an event's details.
- **With the largest text, the History page can be used.** The time broke in two, and "+30s" was a thin strip at the edge. The steps now have rows of their own, everything under the video scrolls, and the times on the timeline no longer run into each other.
- **With large text, a camera's settings can be scrolled to the last switch**, and with the phone on its side, the profiles to the last one. They were below the edge of the screen. The buttons over the video in History no longer reach under the status bar.
- With large text, a note over the live picture no longer covers "LIVE", and the reason in it can be read to its end.
- With large text, more of these is shown before it's cut off: events, exports and faces, the names of settings, and the headings above them.
- The privacy line in the settings also names the STUN and TURN servers from your Frigate's settings, which two-way talk connects to.
- Loading the cameras or a recording anew while the last load was still running could show an error for a moment.

## v3.20.6 (2026-12-29)

Checked before this release was published, with test builds shrunk like the released one and a made-up Frigate server; no crash was logged. **On a Samsung Galaxy S9:** updated from 3.20.5 with the app lock on, where the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused; the PIN page on its side in German with large text. Events were marked as reviewed and back: each swipe went out once, also a second one on the same event, and with the "Unreviewed" filter the event left the list. When Frigate refused the change or didn't answer, the event went back to what Frigate had. A camera with a moving test picture went on playing when the phone changed between light and dark, also in the small window, and the day chosen in the calendar and the question about logging out stayed. **On an Android emulator:** the same change was tried in 3.20.5 beside it, where the camera connected anew and the open question, the calendar, the chosen day and typed text were lost; now they stay. With a password that Frigate refused, one sign-in went out and nothing more until "Retry"; in the background, one check sent it, the next three sent nothing, and the notification about it came once and went after the next check that worked. Alerts were also checked on a Wi-Fi without internet and on one with a sign-in page. The settings were saved to a file after Android had ended FrigateCtrl while the file page was open. Damaged settings, a damaged lock file and both copies of the lock file damaged were each noticed at the start. The fingerprint (a made-up finger) opened the app and a finger that wasn't saved didn't; "Forgot PIN?" with a screen lock on the phone deleted nothing until the screen lock was given. With the largest text and the phone on its side, "Forgot PIN?" (German and French) and the question about damaged settings (German) were scrolled to the end, logging out (German) fitted, and a day in the last week of the calendar was chosen. **Only with unit tests:** a change that Frigate takes for some of several events. **Not tried:** a real finger, "Forgot PIN?" on a real phone with a screen lock, secure storage that is busy while the lock is turned off, a phone with full storage, and a real Frigate server.

### Fixed
- When Frigate refuses "Mark reviewed" or doesn't answer, the event goes back to what Frigate has. Before, a message came, but the list kept the change.
- **Swiping an event twice in the Events list works.** The second swipe on the same event sent the first change once more instead of taking it back, until the list was closed and opened. One swipe also sent the same change several times. Now each swipe is one change, sent once.
- **A sign-in that Frigate refused is no longer sent again by itself.** With a password that had changed, every picture and every check sent the old one once more, and a server that blocks an address after a few tries could lock you out. Now it goes out once. After that FrigateCtrl waits until you sign in again, tap "Retry", pull the page down or open the app anew. When a session has just ended, only one sign-in goes out for everything that is loading. If that happens in the background, a notification says that alerts have stopped.
- **Alerts are also checked while your internet is down.** On a Wi-Fi without internet the check in the background waited, also when Frigate was right there at home.
- When the app lock is turned off while the phone's secure storage is busy, the saved sign-in could stay locked with a key that was then deleted, so that you had to sign in again. Found by reading the code. Now the lock stays on and says so.
- With the phone on its side, the PIN keys were below the edge of the screen. They now stand beside the dots.
- After a wrong PIN, some of the keys you had pressed lost their background.
- With very large text, or with the phone on its side, a question whose text or title doesn't fit can be scrolled. Its last words were cut off. On its side, a question is wider too, so more of it is in sight.
- With very large text, a question's long button and "Cancel" could overlap, so that a tap could land on the wrong one. They now stand under each other, apart.
- With the phone on its side, the last weeks of the calendar can be scrolled to. They were under the buttons.
- **When the phone changes between light and dark, FrigateCtrl stays where you are.** The page started again: an open question or the calendar closed, typed text was gone, the History went back from the day you had chosen to today, and a playing camera connected anew.

## v3.20.5 (2026-12-26)

Checked before this release was published, with a made-up Frigate server. On a Samsung Galaxy S9 with a build like the released one: updated from 3.20.4 with the app lock on, the PIN and the login were kept and a wrong PIN was refused; deleting an export after a short pause, at a server that closes unused connections (3.20.4: it never arrived; now: it arrived once), and one without an answer (sent once); on the PIN pages a wrong and a too easy PIN, Cancel, Back while the PIN was checked and saved, a new PIN, and the keys staying in their place; the lock off and on again with a restart after each, "Forgot PIN?", and the four main pages. On an Android emulator, with its pretend fingerprint reader: turning on fingerprint unlock (the PIN first), opening with the finger, a finger that isn't known, Cancel, the app locking while Android's question is open, another finger added on the phone (the PIN is needed again), "Forgot PIN?" with a phone screen lock, marking all events as reviewed after a short pause, the new message after a change without an answer, and the PIN pages in German and French with large text. Held sideways, the PIN keys are below the edge and have to be scrolled to, as before. Not tried: a real Frigate server, a real finger, and locking in the very moment a PIN is checked (that part was checked with unit tests).

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- **A change after a short pause no longer fails.** Many servers and proxies end a connection after some seconds without use. An export, a deletion or a "reviewed" sent just after that could end in "it isn't known whether this was done", although the server was there and never got it. Changes now get their own connection, and still go out only once.
- "Not known if it was done" now comes first in the message after a change without an answer, so that it isn't cut off.
- If FrigateCtrl locked in the very moment your PIN was being checked to change it or to turn the lock off, the lock page stayed in front, but your saved login was readable to the app behind it. Found by reading the code. It stays locked now.
- Turning the lock off is refused when the app locks at that same moment, so that nothing it protects can get lost.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.

## v3.20.4 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with a made-up Frigate server. With a server that takes a change and then closes the connection without an answer, one tap on "Delete" for an export in 3.20.3 reached the server six times; in this version once, and FrigateCtrl said that it isn't known whether it was done. When the server sent the change on to another address, FrigateCtrl said that it wasn't carried out. A build like the released one, updated from 3.20.3 with the app lock on: the PIN and the sign-in were kept, also after a restart, and a wrong PIN was refused; on its own, the lock turned on, off and on again. A test build with a made-up confirmation instead of the phone's screen lock: with a damaged lock file the PIN still worked; with both copies of the settings damaged FrigateCtrl said so and waited; Try again brought everything back once the files could be read, and Start over went on with the standard settings and the same sign-in, the damaged files put aside; both times FrigateCtrl opened again by itself and asked for the PIN. "Forgot PIN?" logged out and removed the server and the lock. Not tried on a phone: a damaged sign-in or a login that can't be opened, a log-out that is cut off or meets full storage, turning the lock off with full storage, both copies of the lock file damaged, a web page instead of the server's answer, marking clips as reviewed, "Forgot PIN?" with something that can't be deleted, and the fingerprint with this version.

### Fixed
- **A change is sent to the server once.** When the connection ended before the answer, FrigateCtrl could send the same change again by itself. It now says that no answer came and that the change may have been made, so you can check first.
- When the saved login can't be opened, the Cameras page says that the sign-in is missing instead of that Frigate can't be reached.
- A web page that something in between sends, such as a proxy's sign-in page, is no longer taken as the server's answer to a change. Before, a deleted item could disappear from the list although the server never got the request.
- **The app lock no longer turns itself off when the saved login can't be read.** At its start, FrigateCtrl took "no login found" for a log-out that was cut off, and turned the lock off. It now writes down that you are logging out first, and only that turns the lock off. Without that note, the lock screen stays, also when no login is found.
- **Damaged settings or a damaged sign-in no longer count as none.** Android reads such a file as an empty one, so FrigateCtrl could look signed out or go back to the standard settings without a word, and the next change replaced your own. The settings and the sign-in are now saved in two places with a checksum. If one is damaged, the other counts. If both are, FrigateCtrl says so, changes nothing, and lets you try again or start over. Until then there are no background checks for alerts.
- When you sign out and the sign-in can't be deleted from the phone, usually because its storage is full, FrigateCtrl says so. Before, it came back at the next start without a word.
- **A change that Frigate sends on to another address is no longer taken for done.** Deleting an export, or marking a clip as reviewed, was then answered with "ok" although nothing had happened. FrigateCtrl now says that it wasn't carried out.

### Security
- **The app lock only goes off once that is saved.** On a phone with full storage, turning it off could delete its keys although "off" wasn't saved, and at the next start no PIN opened the lock any more. Now the lock stays on, your PIN keeps working, and FrigateCtrl says so.
- **A damaged lock file no longer opens the app.** Android reads such a file as an empty one, so FrigateCtrl took it for "no app lock". The lock is now saved in two places with a checksum. If one is damaged, the other counts and your PIN keeps working. If both are, the app stays locked.

## v3.20.3 (2026-12-24)

Checked before this release was published, on a Samsung Galaxy S9 with a stand-in server, made-up cameras and made-up failures of the secure key: updating from 3.20.2 with the lock on and a login, with the right and wrong PINs and a change of PIN; the keys of the PIN and the login failing, and the login coming back when they worked again; the way back in with a stand-in for the fingerprint, and the reset with a stand-in for the screen lock, then typing the password again. **Not seen on a phone with a separate security chip, a real fingerprint or a real screen lock:** the S9 has no such chip and neither of the two set up. Also not tried: a real Frigate server, "Alerts while locked", and the message for a phone that only doesn't answer for a moment. This repair, as released in MemoCtrl 0.16.1, brought one phone with this fault back in.

### Fixed
- **The saved password and session are never lost because the phone's secure storage failed for a moment.** FrigateCtrl wrote back what it couldn't read as empty, when unlocking, changing "Alerts while locked" or turning the lock off. Now the saved text stays exactly as it is until you sign in again.
- **When the phone can't open the saved password, FrigateCtrl says so** and asks for it again, instead of trying to sign in to Frigate with an empty one. The server's address, your username and all settings stay.
- Turning the app lock off first saves the login without the lock, and only then forgets the lock's key.
- **"Wrong PIN" for the right PIN after a phone update.** The PIN is checked with a key in the phone's secure hardware, and after a system update some phones can't use that key any more. FrigateCtrl now asks the hardware itself. If the key is lost, the lock screen says so, your fingerprint opens it, and you choose a PIN again. Without a fingerprint, the phone's screen lock lets you reset the lock and keep your server and settings. If the secure storage only didn't answer, it says that instead of counting a wrong try.
- After a fingerprint was added on the phone, fingerprint unlock turns itself off once the PIN has opened the app, instead of saying so at every lock. Turn it on again in Settings.

### Security
- New keys for the PIN and the login are no longer made in the separate security chip but in the phone's ordinary secure hardware, and a key that still works moves over by itself. This gives up some protection against someone who takes the phone apart, for keys that survive a phone update.
- The PIN's key is only replaced after the new copy was read back and opened, and nothing is deleted before that.

## v3.20.2 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9 and a stand-in server with made-up cameras (it sends no real video): updating from 3.20.1 keeps the sign-in; leaving a camera's page and the History page and coming back. Not tried: a real Frigate server, a recording that is playing, alert notifications, and updating with the app lock on.

### Fixed
- **History rests in the background**: its page kept moving the playhead after you left the app. Measured over 20 seconds in the background, three times each: 3.20.1 used 1130, 1240 and 1230 ms of processor time, this version 80, 0 and 10 ms.
- **A camera's page closes all its connections when you leave**: the one for the camera's switches and movement stayed open. When you come back it connects again and asks for the current state. With the live view floating (picture-in-picture) everything keeps running, as before.

## v3.20.1 (2026-12-23)

### Fixed
- The tab bar blurs what scrolls under it again, so titles behind it no longer mix with the tabs.
- Health no longer shows an empty System card when the server sends no processor or graphics numbers.
- When a video can't start, FrigateCtrl says why in plain words instead of "io unspecified".

### Security
- "Forgot PIN?" now deletes your login first and turns the app lock off last, so closing the app halfway can't leave anything without its lock.

## v3.20.0 (2026-12-22)

Checked on a test phone (Galaxy S9, Android 16) against a stand-in Frigate server on a computer, updating from 3.19.2 with a server saved. The face library and the plate filter follow Frigate's own API (0.16 and newer); they have not been tried against a real Frigate server with face recognition on.

### Added
- **Faces.** When your Frigate recognises faces, Explore gets a **Faces** page: the people Frigate knows with the pictures it learnt them from, and the faces it saw lately. Tap a recent face to say who it is (or add someone new) and Frigate learns from it; rename or delete a person, or delete a picture that shows someone else. Changing the library needs an administrator account on the server, as in Frigate itself.
- **Explore by person and by number plate.** When Frigate has recognised people or read plates, Explore shows them as two more rows of filters, and a tracked object shows the plate that was read.
- **Tap the tab you are on to go back to the top** of Cameras, Explore, Exports and Health.

### Security
- **Plain http only on your own network.** A new server on an `http://` address is accepted only at a private address (your home network or VPN, or this phone); for an address on the internet FrigateCtrl asks for https. A server you set up earlier keeps working and shows a clear warning once per start.
- Connections use TLS 1.2 or newer.
- **The notification address is a secret:** its screen is never shown in screenshots or recordings, and a copied address is taken off the clipboard again after a minute.
- Keyboards are asked not to learn from what you type in the app's fields.
- Releases are now also signed with APK Signature Scheme v3, and every build checks the app's permissions, its libraries for known vulnerabilities (Guava was raised to a fixed release) and that the app writes nothing to the system log. Updates install over earlier versions as before.

### Fixed
- "Last checked" under the notification settings reads as one sentence in German and French ("Zuletzt geprüft vor 13 Minuten").
- The example address on the sign-in screen uses 192.168.0.x.

## v3.19.2 (2026-12-15)

Checked on a phone (Android 17) against a test server: signing in, the four tabs, a camera's live view, Back, large text and landscape.

### Fixed
- **A tapped alert opens once.** After Android had closed FrigateCtrl in the background, coming back to it could open the alert's History again; an alert link the app already handled is never taken twice.
- **Large text and display size: every tab fits.** The selected tab's label now gives way (it is left out when it doesn't fit whole) instead of pushing the last tab out of the bar. The tab keeps its name for TalkBack.
- **Landscape: nothing sits under the navigation buttons or the camera cutout.** Screens now keep clear of the side the phone's navigation bar and cutout are on; the background still runs edge to edge.

### Documentation
- README: FrigateCtrl bundles no fonts (it uses your phone's), so the font licence section and the unused licence file are gone.

## v3.19.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v3.19.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Cats get a 🐾 behind their label in Explore.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v3.18.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Tab bar** is more see-through over the screen content, in the new bar tone. "Reduce transparency" in Settings makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v3.17.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn security camera on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own pink, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is glass with a thin edge, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v3.16.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v3.16.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v3.16.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v3.15.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "FrigateCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v3.14.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **The "Colour from wallpaper" switch is in Settings now.** 3.14.0 described it but the switch itself was missing; it's under the "Hide in recent apps" switch.

## v3.14.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets FrigateCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "FrigateCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v3.13.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** FrigateCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** FrigateCtrl's accent is now pink instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint pink glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Selected chips are white pills** (black in light mode) instead of violet.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v3.12.3 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Security

- **Notification buttons can't silence a camera from the lock screen any more.** On a locked phone (with notification content shown on the lock screen, Android's default), anyone holding the phone could tap **Snooze 1 h** on an alert and mute that camera for an hour, or **Mark reviewed** to clear it. Both buttons now ask for the phone's PIN, pattern, password or fingerprint first. And with FrigateCtrl's own app lock on and locked, **Snooze 1 h** now says "Unlock FrigateCtrl first to snooze this camera" instead of snoozing, as **Mark reviewed** already did.
- **"Forgot PIN?" now asks for the phone's own screen lock first.** Resetting the app lock logs you out and forgets the server, so it shouldn't be open to anyone who picks up your unlocked phone. After you confirm, FrigateCtrl asks for the phone's PIN, pattern, password or a fingerprint; only then is the lock reset. Cancelling leaves everything as it was. A phone without a screen lock keeps the old confirmation alone.

### Fixed

- **Motion search no longer spins forever on an answer it can't read.** If Frigate's status answer couldn't be read (for example a reverse proxy returning a web page), the motion search kept asking every 1.5 seconds for as long as the screen was open, with a spinner and no message. It now stops after about 15 seconds of unreadable answers (or after 30 minutes in any case), asks Frigate to cancel the search and shows "Motion search failed".
- **Memory freed when leaving History during a scrub.** Leaving History right after scrubbing, while a preview clip was still being fetched or decoded, kept that clip (up to 24 MB) and its video decoder in memory until Android cleaned up later. It is now freed as soon as that last lookup finishes.

### Changed

- **Smaller app.** The release build no longer keeps all of the app's data code unshrunk "in case something reflects on it" (nothing does: answers from Frigate are read by hand), and no longer keeps file names and line numbers for crash reports (the crash report was removed in 3.12.2). Cameras, History and notifications should work exactly as before; this needs a check on a phone.

## v3.12.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The crash report is gone.** FrigateCtrl no longer catches its own crashes to save the error on the phone, and Settings no longer has a **Troubleshooting** group with **Last crash report** (with Copy and Delete). If FrigateCtrl stops because of an error, Android's usual "has stopped" message is all that happens. A crash report an older version saved on the phone is deleted the first time this version starts.
- **The live view report is gone.** FrigateCtrl no longer writes down how each live view went (decoders, video and audio formats, dropped frames, every reconnect and its reason), and **Last live view report** is gone from Settings too. The report an older version left on the phone is deleted the first time this version starts. Live view itself works exactly as before: it still reconnects when the picture freezes, falls back to snapshots, turns the sound off after repeated freezes and shows the same notes on the picture.
- **Log lines are stripped from the release build.** The release build already removed debug, verbose and info log lines; it now also removes warning, error and other log lines, so nothing FrigateCtrl or a library writes to Android's log ends up in the app you install. FrigateCtrl's own code doesn't log at all.
- Nothing else changes: the README tip about copying the live view report and the two privacy notes about the reports are gone with them.

## v3.12.1 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Frigate's uptime uses your language's short units.** The uptime on the Health page was always written with English letters (like "14d 2h"). It now uses the phone's own short units, so French shows "14j 2h", German its own abbreviations, and English stays as it was.
- **Decimal numbers on the Health page and the timeline zoom follow your language.** Detection speed, temperatures, frames per second, storage sizes and the timeline's zoom ("1.5 h") always used a decimal point; in Dutch, French and German they now use a decimal comma, like the rest of the phone.

## v3.12.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **FrigateCtrl in French and German, following the phone's language.** With the phone set to French or German, every screen, message and notification of FrigateCtrl is now in that language (French with the polite "vous", German with the informal "du"); with Dutch it stays Dutch and with any other language English. Under Settings > Apps > FrigateCtrl > Language you can also pick French or German for FrigateCtrl alone. As in Dutch, Frigate's own names (Birdseye, go2rtc, NVR, PTZ), units, ntfy and the app name are not translated, what your server sends (camera names, object labels, descriptions, error text) stays as Frigate writes it, and the troubleshooting reports stay in English. The translation has not been read on a phone yet: tell me where a word is off.

## v3.11.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Live wall.** With two or more cameras, the Cameras tab has a **Live wall** chip: every camera (of the group you picked, if any) plays live side by side, without sound, each on its sub-stream when its live streams name one. Tap a camera to open it. The first 6 cameras play video; any after that show a snapshot every second, because a phone can only decode a few videos at once. With a single camera the chip is not shown.
- **Birdseye.** When Birdseye is on and restreamed in your Frigate config (`birdseye: restream: true`), a **Birdseye** chip plays it live like a camera. Without the restream Frigate only offers Birdseye in a format a phone can't play natively, so the chip is not shown then.
- **Explore: search tracked objects.** A new **Explore** tab lists everything Frigate tracked (each person, car, ...) with its thumbnail, camera, time and confidence, newest first. Filter by the last 24 hours, 7 days, 30 days or all time, by camera and by object, and load older ones with **Show older ones**. When your server has semantic search on, a search box finds objects by description ("red car", "person with a dog"). Tap one for its snapshot, zones, start and end, Frigate's description if it wrote one, and **Open in History**, which jumps to that moment.
- **Buttons on alert notifications.** Every alert notification now has **Mark reviewed** (tells Frigate the review item was seen and removes the notification) and **Snooze 1 h** (no notifications from that camera for an hour; only on this phone, Frigate keeps recording and the alerts still show in History). Snoozed cameras are listed under Settings > Notifications, where a tap ends the snooze early. With the app lock on and FrigateCtrl locked, Mark reviewed asks you to unlock first, because the login is sealed then.
- **Scrub previews on the timeline.** While you drag the History timeline to a moment that isn't loaded yet, the picture now comes from Frigate's preview clips (the same small videos its web page scrubs with) and follows your finger almost at once. Before, every position asked the server to cut a frame out of the recording, which took about a second each. A preview clip is downloaded once and kept in memory only, never on disk. The hour that is still being recorded uses Frigate's cached preview frames. If Frigate has no preview for a moment, the old way is used.
- **Ready for Frigate 0.18: profiles and motion search.** These two only appear when your server runs Frigate 0.18 or newer; on 0.17 and older nothing changes and the server is never asked for them. **Profiles:** when your config has profiles, a **Profile** chip on the Cameras tab shows the active one and lets you switch to another or to none, after a confirmation. **Motion search:** a new button in History opens a screen where you drag a rectangle over part of the camera's picture and pick the last hour, 6 hours, 24 hours or 3 days; Frigate then searches the recordings for moments where that part changed, with a progress bar and a Stop button, and tapping a result opens History there.
- **Back up and restore settings.** At the bottom of Settings: **Save settings to a file** writes FrigateCtrl's own settings (camera grid, live view, History and the notification filters) to a small file, and **Read settings from a file** lists exactly what would change and asks before replacing anything. The file never contains the server address, your login, the PIN or the push address. Reading a file can switch "Hide in screenshots" and "Hide in recent apps" on but never off, and never touches the app lock, whether notifications are on, certificates or plain HTTP.
- **FrigateCtrl in Dutch.** The app now follows your phone's language: with the phone set to Dutch, every screen, message and notification of FrigateCtrl is in Dutch (Belgian Dutch, informal "je"); with any other language it stays English. There is no language switch in the app; Android decides, and under Settings > Apps > FrigateCtrl > Language you can also pick English or Dutch for FrigateCtrl alone. Frigate's own names (Birdseye, go2rtc, NVR, snapshot, stream, PTZ presets), units and the app name are not translated, and what your server sends (camera names, object labels such as "person" or "car", descriptions, error text) stays as Frigate writes it. The troubleshooting reports you can copy into a bug report stay in English. The translation was written with this release and has not been read on a phone yet: tell me where a word is off.

### Project

- **Checksum list regenerated without the old entries.** `gradle/verification-metadata.xml` was regenerated on CI with the fixed workflow and committed exactly as printed (its SHA-256 matches the log). It now lists only the 397 components the build downloads today; the leftovers from earlier library and build-tool versions are gone.
- **The checksum list no longer collects old entries.** The hand-started workflow that regenerates `gradle/verification-metadata.xml` used to add the new checksums to the existing file, so entries for library versions that are no longer used stayed in it. It now clears the old entries first and writes only what the build uses, and prints the file's SHA-256 so the copy that gets committed can be checked against the log. Nothing in the app changes.
## v3.10.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Fixed

- **Fixed before release: the app would have crashed at start with the new build tools.** FrigateCtrl uses WorkManager for its background work, and WorkManager stores its jobs in a small Room database that is created by name when the app starts. The shrinker (R8) in Android Gradle Plugin 9 is stricter than the old one and removed the constructor that needs, which makes the app stop right at launch (a known problem with Room 2.6.1 under Android Gradle Plugin 9). A keep rule for that constructor, the same one newer Room versions ship themselves, is now in `app/proguard-rules.pro`. No released version was affected: the new build tools have not been in any release. Built by CI only; not yet run on a phone.

### Changed

- **History uses far less data while it is open.** To keep the timeline growing at the live edge, FrigateCtrl asked Frigate for the full list of recording segments of the 24 hours around the playhead every 30 seconds (thousands of entries for a camera that records all day). It now asks only for the segments from two minutes before the newest one it already has and puts those in place of the end of its list; the rest of the list is kept. The whole list is still loaded when you move to another part of the timeline, and once every 5 minutes. What you might notice: a recording somewhere in the middle of the day that Frigate deletes (its clean-up of recordings it does not have to keep) can stay on the timeline for up to 5 minutes instead of 30 seconds. Review items (alerts and detections) are still loaded in full every 30 seconds, because they change after they are made.
- **Less memory churn while a camera shows snapshots instead of video.** Until live video plays (and when it cannot), the camera page shows a fresh snapshot twice a second. Each one used to get a new full-size picture in memory that was thrown away half a second later. Three pictures are now used in turn; the one on screen is never the one being written, and it is only written again after the two frames after it were shown. The picture is the same. This applies to pictures refreshed once a second or faster; the Cameras overview with a slower refresh works as before.
- **The app opens a little faster.** Your Frigate login is kept encrypted by the phone's secure hardware, and reading it held up the first screen for a moment. It is now read in the background while the screen is drawn; the first request to Frigate waits for it if it is not there yet. Nothing changes with the app lock on: the login stays sealed until you unlock.
- **Newer build tools and libraries; nothing changes in how FrigateCtrl looks or works.** FrigateCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.9.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.1.20 → 2.4.21 (with its Compose compiler plugin) and Compose BOM 2025.04.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: activity-compose 1.10.1 → 1.13.0, core-ktx 1.16.0 → 1.18.0, lifecycle 2.8.7 → 2.10.0 and kotlinx-coroutines 1.10.2 → 1.11.0; the Material icons library is now pinned at 1.7.8, the version it already was. Media3 (1.6.1), OkHttp (4.12.0), WorkManager (2.10.2), fragment (1.8.6) and biometric (1.2.0-alpha05) stay as they were. No library was added, and CI still checks that no Google Play services, Firebase, ML Kit, Play Core or Tink library is in the app.
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions FrigateCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. FrigateCtrl's own keep rules are unchanged.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

### Security

- **The signing key is no longer available to the build (the app itself is unchanged).** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Releases are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. The first release made this way has not been published yet.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml` ever disagrees with SECURITY.md and README.md about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and the plugin portal is no longer a plugin source at all (`settings.gradle.kts`): everything the build needs is on Maven Central and Google's Maven. Dependency verification itself is unchanged and as strict as before.

## v3.9.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The Detection tile in Quick Settings is gone.** The tile that showed and switched object detection for one camera is removed from FrigateCtrl, together with **Settings > Quick Settings tile** where you chose its camera. A tile you had added disappears from Quick Settings, and the camera you had chosen for it is forgotten. Switching detection on or off still works on the camera screen, as before.

### Changed

- **Smoother Cameras, History and System health screens.** The answers from Frigate (its full configuration, a day of recording segments, review items, the system statistics) are now worked through in the background instead of on the thread that draws the screen, so scrolling and video no longer hitch while they load. What is shown is the same.
- **The History timeline and the unread-alert badges load sooner.** Recordings and review items are asked for at the same time instead of one after the other, and the unread-alert counts on the Cameras screen are fetched while the cameras load.
- **Less battery use on mobile data and Wi-Fi.** FrigateCtrl sent a keep-alive ping every 20 seconds on every connection to Frigate, also idle ones, which kept the phone's radio awake. Only the live connections that need it to notice a dropped link still ping: live view, the camera switches and two-way talk.
- **The app opens a little faster:** the background alert check is set up off the main thread at start-up.

### Security

- **Two-way talk: the microphone goes only to FrigateCtrl's own talk page.** The hidden web view that carries your voice to the camera now checks which page asks for the microphone and only says yes to the app's built-in page; anything else is refused. It could already not browse anywhere else, so this is an extra lock on the same door. The page also can't ask for your location.

## Project updates (2026-11-19)

### Project

- **The weekly code scan no longer fails at random.** CodeQL has to watch the app being compiled, but its build could take the compiled code from Gradle's build cache instead, and then the scan stopped with "CodeQL detected code written in Java/Kotlin but this run didn't build any of it" (and GitHub mailed a failed run). The scan's build now runs with `--no-build-cache`, so the code is always compiled. No app changes, so no new version.

## v3.8.0 (2026-11-13)

A Quick Settings tile for object detection, and server exports you can follow from start to gallery.

### New

- **Detection tile in Quick Settings.** Add the **Detection** tile from your phone's Quick Settings edit screen and choose its camera under **Settings > Quick Settings tile**. It shows whether object detection is on for that camera, updated live while the panel is open, and a tap switches it on or off. It works like the switch on the camera screen: it changes the running Frigate only, not your config file, and it doesn't need MQTT. Switching always asks you to unlock your phone first, and while FrigateCtrl is locked by the app lock the tile only says "Locked" and shows nothing about the camera.
- **Follow an export from the History screen.** After you start an export on the server (the export button on a clip selection or an event), a bar above the timeline follows it: waiting to start, how far Frigate is (as a percentage on Frigate 0.18 and newer, a moving bar on older versions), then a **Save to gallery** button that downloads it to Movies/FrigateCtrl. If Frigate can't make it, the bar says why.
- **Export progress in the Exports tab.** Exports that are still being made show their percentage (Frigate 0.18 and newer) with a progress bar, and saving or sharing an export shows how much of it has downloaded.

### Fixed

- **Deleting exports works on Frigate 0.18.** Frigate 0.18 removed the old way to delete an export; FrigateCtrl now uses the new one there and still works with older versions.
- **Time-lapse exports on Frigate 0.18.** Frigate 0.18 ignores the old time-lapse option, so a time-lapse export came out in real time. On 0.18 and newer, FrigateCtrl now asks for a time-lapse with Frigate's own time-lapse settings.

## v3.7.14 (2026-11-13)

### Security

- **Saved logins are protected by the phone's secure chip where it has one.** On a fresh install (or after clearing FrigateCtrl's data), the key that encrypts your Frigate password and session token is now created in the phone's StrongBox secure element when the phone has one, and in the normal Android Keystore otherwise. If you already use FrigateCtrl nothing changes for you: your existing key keeps working and you stay signed in.
- **Oversized images are refused.** Snapshots, thumbnails and notification pictures larger than 24 MB are no longer read into memory, so a misbehaving server or proxy can't make FrigateCtrl run out of memory. Real camera snapshots are far smaller and load as before.

### Performance

- **Camera pictures use less memory.** The in-memory picture cache is now limited by size (an eighth of the memory Android gives FrigateCtrl, at most 64 MB) instead of by count, so a handful of full-resolution snapshots can't push memory use up. Pictures are still never written to storage.

### Project

- The Gradle wrapper download is now checked against its published SHA-256 checksum before a build runs.

## 3.7.13 (2026-11-12)

### Changed

- **Slightly smaller download.** The bundled JetBrains Mono font (numbers, readouts and labels) no longer carries the Cyrillic, Vietnamese and maths-alphabet letters FrigateCtrl never shows itself, which takes about 0.1 MB off the download and 0.2 MB off the installed app. Everything looks the same; if a name or a log line shown in that font uses one of those scripts, those letters are now drawn with your phone's own font.
- **One font file for Space Grotesk instead of four.** Regular, Medium, SemiBold and Bold now all come from one variable font file, which takes about another 0.15 MB off the download. Text should look the same as before.

## 3.7.12 (2026-11-05)

FrigateCtrl now needs Android 15 or newer.

### Changed

- **Needs Android 15 or newer.** Android 13 no longer gets security updates and Android 14's end early 2027, so FrigateCtrl now supports Android 15, 16 and 17 only. On older phones the version you have keeps working, but it won't get updates.

## 3.7.11 (2026-11-05)

Floating windows from other apps can no longer cover the lock screen, PIN screens or confirmations, and FrigateCtrl now targets Android 16.

### Security

- **No floating windows over the lock screen, PIN screens and confirmations.** While the lock screen, choosing or changing your PIN, turning the lock off, **Forgot PIN?**, or a confirmation (log out, delete an export, trust a server certificate, use an unencrypted HTTP connection) is showing, other apps' floating windows, such as chat heads and screen overlays, are hidden. A malicious app can then no longer lay something over a button to trick you into tapping it. They show again as soon as that screen closes, and they're never hidden over live view, recordings or picture-in-picture. This uses a new permission, "Hide other apps' floating windows", which Android grants at install without asking.
- **Lock and PIN screens are hidden from apps that misuse accessibility** (Android 14 and newer). Only real accessibility tools, such as TalkBack and other screen readers, can read the lock screen and PIN pad; other apps with accessibility access can't see what's on them. Screen readers work exactly as before.
- **Stricter handling of requests from other apps** (Android 16 and newer). Other apps can only open FrigateCtrl the way it expects: the home-screen icon and ntfy's push messages keep working, and anything else is refused by Android.

### Changed

- **Targets Android 16.** FrigateCtrl is now built for Android 16 (API 36). Nothing changes in how it looks or works: the Back gesture, edge-to-edge layout, picture-in-picture and rotation behave as before.

### Project

- **Every library and Gradle plugin download is checked.** The build now refuses any library or plugin whose SHA-256 checksum doesn't match the list in the repo, so a changed or swapped download can't end up in the app.
- README: a **Check a download** section (the SHA-256 in the release notes and `gh attestation verify`), the new permission in the permissions table, and how to update the checksum list when a dependency changes.

## Project updates (2026-11-05)

### Project

- **Releases can be checked against this repo.** Each release now carries a signed build provenance attestation (made by GitHub with Sigstore) that ties the APK to this repo's build workflow and the tagged commit, and the release notes list the APK's SHA-256 checksum.
- **Tighter build workflows.** Every workflow starts with no permissions and each job gets only what it needs; only the release job can write, and only to publish the release and its attestation.
- **New security checks on GitHub:** zizmor checks the workflows for security problems on every workflow change, and CodeQL scans the app's code every week and on every app change (results in the Security tab; it never blocks a release).
- **New manual workflow** that records the SHA-256 of every library and Gradle plugin the build downloads, so the build can refuse anything that has been changed or swapped. No app changes, so no new version.

## 3.7.10 (2026-11-05)

Video playback no longer hands playback diagnostics to Android.

### Privacy

- **No playback diagnostics are handed to Android.** The video players for live view, recordings and exports used to report playback details (such as the stream format, buffering and errors) to Android's own media diagnostics service, which can pass them on to Google when the phone shares usage and diagnostics data. All three players now have this turned off, so no playback diagnostics are handed to Android. Live view, recordings and exports play exactly as before.

## 3.7.9 (2026-11-05)

Two permissions FrigateCtrl never used are gone, and release builds no longer keep library debug logging.

### Privacy

- **Two unused permissions removed.** The old Android 8 fingerprint permission (`USE_FINGERPRINT`) is gone: fingerprint unlock for the app lock already uses the current biometrics permission, so nothing changes there. The foreground-service permission (`FOREGROUND_SERVICE`) is gone too: Android's background work library added it, but the alert check never runs as a foreground service.
- **No debug logging in release builds.** Debug, verbose and info messages from the libraries FrigateCtrl uses are now stripped from the app, so nothing about your server or cameras can end up in the phone's system log. FrigateCtrl's own code already logged nothing.

### Project

- The build now checks that the Gradle wrapper is an official Gradle release, and fails if any Google Play services, Firebase, ML Kit, Play Core or Tink library ever ends up in the app.
- `.gitignore` also covers signing-key property files, `.p12` keys and `google-services.json`, so they can't be committed by accident.
- README: every permission in the app is now listed with what it's for, the ntfy download link is listed under Privacy, and the Ctrl series list now has all 28 apps.

## Project updates (2026-11-03)

### Project

- **README:** the Ctrl series list now links to ChatCtrl, the Matrix chat app in the series. No app changes, so no new version.
- **README:** the Ctrl series list now includes SumCtrl, the offline calculator, unit converter and work-tools app. No app changes, so no new version.

## 3.7.8 (2026-11-02)

Alert notifications no longer show a camera picture while FrigateCtrl is locked.

### Security

- **No camera pictures in notifications while the app is locked.** With the app lock and **Alerts while locked** both on, alert notifications used to include the camera snapshot even though FrigateCtrl was locked, so a picture from inside your home could be seen in the notification shade once the phone was unlocked, without your app PIN. While FrigateCtrl is locked, alerts now show the camera, what was seen and the time, but no picture, and the snapshot isn't downloaded at all. Once you unlock FrigateCtrl, new alerts include the picture again. Without the app lock nothing changes, and the lock screen still only shows "New alert".
- The **Alerts while locked** explanation in Settings > Notifications now says that those alerts come without the camera picture.

### Project

- New **SECURITY.md**: how to report a security problem privately, and the release key's fingerprint.
- New issue forms for bug reports and feature requests, with a reminder to remove server addresses, passwords and camera pictures before posting.
- README: clearer install steps (which file to download from the Releases page), a new **Is it safe to install?** section with the signing fingerprint and what every permission is for, a **How FrigateCtrl is made** section, the full Ctrl series list, and the empty Screenshots section removed.

## 3.7.7 (2026-11-02)

Bottom sheets no longer show a stray grey box or outline.

### Fixed

- **Bottom sheets no longer show a stray grey box or outline.** The thin border around bottom sheets was drawn in the wrong place: Android positions the sheet after the border is drawn, so a grey rectangle sat partway down the open sheet (cutting across the top rows) and a loose rounded outline showed higher up on the screen. Sheets are now a plain card-coloured panel with rounded top corners and no outline; the darkened background behind them already sets them apart. Their colour, corners, drag handle and everything in them are unchanged. This fixes every bottom sheet in the app:
  - the **Events** sheet in History,
  - the **camera settings** sheet (camera on/off, detection, recording, snapshots, audio, notifications) on the camera screen,
  - the **choice sheets** in Settings (grid columns, thumbnail refresh, lock again, timeline span, event pre-roll).
- Dialogs keep their thin border (it's drawn in the right place there), and popup menus keep the look from 3.7.6.

## 3.7.6 (2026-11-02)

Popup menus no longer show a grey box around them.

### Fixed

- **Popup menus have no grey box around them any more.** The menus still had Material's default shadow and tint, which Android draws inside the popup window, so they showed a grey, square-ish edge (easiest to see in light mode). They now have a flat card background (dark grey in dark mode, white in light mode), 16 dp rounded corners, a thin card-coloured border and no shadow, the same as the rest of the Ctrl / Signal look. This applies to every menu in the app:
  - the **⋮ menu on an event** in the History events list (Mark reviewed / unreviewed, Save clip, Share clip),
  - the **⋮ menu on an export** on the Exports screen (Play, Save to gallery, Share, Rename, Delete),
  - the **stream picker** at the top of the camera screen.
- **Menu text and icons follow the theme.** Item text uses the normal text colour and the icons the muted grey in both light and dark mode; Delete stays red. Nothing a menu does has changed.

## 3.7.5 (2026-10-31)

Fixes the live view starting over a couple of seconds after you open a camera.

### Fixed

- **The live view no longer restarts right after it starts.** Opening a camera started the live video before the camera's details had loaded from Frigate, using the camera's own name as the stream. A second or two later the details arrived, and if the camera's live stream has a different name in your Frigate config (under `live: streams:`), or *Prefer sub stream* is on, FrigateCtrl switched to that stream and the video started again from scratch. It now waits for the details (showing the camera's latest snapshot meanwhile) and connects once, straight to the right stream.
- **Going fullscreen, rotating the phone or floating as picture-in-picture keeps the video playing.** Each of these used to close the live stream and open a new one, so the picture went back to a snapshot for a moment. The same connection now carries on.

## 3.7.4 (2026-10-25)

More fixes for a live view that froze on some phones (Samsung in particular) while working fine on others, and an on-device report to find out why if it still happens.

### Fixed

- **A frozen picture is noticed even while the sound keeps playing.** On some phones the video decoder gets stuck while the camera's sound carries on, so the live view looked frozen but FrigateCtrl thought it was still playing. It now watches for new video frames: if none is shown for 5 seconds while the live view should be playing, it reconnects. The check from 3.7.3 (the video standing still for 8 seconds) stays as well.
- **Steadier playback when catching up with the live edge.** When the live view falls behind it plays slightly faster (1.15×) to catch up. It used to switch between normal and faster speed as often as every second, which some phones' sound output handles badly. It now only speeds up when it's more than 2 seconds behind and goes back to normal once it's less than 0.7 seconds behind.
- **Muted live view plays without sound at all.** With the live view muted, FrigateCtrl now turns the camera's sound off completely instead of only setting the volume to zero, so the phone doesn't decode sound nobody hears and the video no longer depends on the sound output. Unmuting reconnects with sound, starting at the live edge.
- **Sound turns itself off when it keeps freezing the video.** If the picture freezes twice on the same camera, FrigateCtrl reconnects that camera without sound until you leave the screen, and shows a short note: "Sound off: video kept freezing with sound on this phone" (tap it to hide it).
- **Another video decoder is tried when the first one fails.** If the phone's preferred video decoder can't start with the camera's stream, the live view now falls back to another decoder on the phone instead of giving up.

### New

- **Last live view report (on this phone only).** After a live view, **Settings > Troubleshooting > Last live view report** shows how it went: your phone model, the Android and FrigateCtrl version, the video and audio decoders used, the video format (codec, size, frame rate) and sound format (codec, sample rate, channels), dropped frames, whether the sound was off, and every reconnect with its reason (stream closed by the server, picture stopped, no new frames, or an error). **Copy** copies it as sensitive, so it isn't previewed, and **Delete** removes it. It names only the camera, never your server address, logins or tokens, is never sent anywhere, and logging out deletes it.

## 3.7.3 (2026-10-25)

Fixes for a live view that froze, especially on Samsung phones.

### Fixed

- **The live view no longer freezes on the last frame when the stream drops.** When Frigate's go2rtc or your reverse proxy closed the live stream (a camera reconnecting, the stream restarting, a proxy timeout), FrigateCtrl treated it as the end of the video and stayed on the last picture for good. It now reconnects by itself, showing the camera's latest snapshot until the video is back.
- **A picture that stops moving reconnects by itself.** If the live video stands still for 8 seconds while it should be playing (a stalled connection, or a phone's video decoder getting stuck, which some Samsung phones do), FrigateCtrl now reconnects instead of staying frozen.
- **Coming back to the app shows live video again, not old video.** Leaving FrigateCtrl only paused the live view while the camera kept sending, so coming back played video from when you left, fell further and further behind, and could look frozen. Leaving the app now closes the live stream, and coming back starts a fresh one at the live edge. Picture-in-picture keeps playing as before.
- **No more piling up video in memory.** If the player stops reading the live stream for any reason, FrigateCtrl now drops and reconnects the stream instead of storing everything the camera sends.

## 3.7.2 (2026-10-25)

A cleanup and privacy pass after 3.7.1. Nothing changes in how FrigateCtrl looks or works.

### Changed

- **Less background traffic.** Camera pictures that refresh by themselves (camera tiles and the live view's snapshot fallback), System health, the Exports list and the History timeline stop asking your Frigate server for updates while FrigateCtrl is in the background, and pick up again as soon as you come back. Picture-in-picture still counts as on screen, so the floating live view keeps updating.

### Security

- **Fewer ways in for other apps.** Two debugging hooks that came with Android libraries (WorkManager's diagnostics receiver and the profile installer's receiver) could be sent broadcasts by other apps. FrigateCtrl doesn't use them, so they're removed from the app.

### Fixed

- **Old theme settings removed.** The theme choices from before 3.6.0 (light, dark, pure black and wallpaper colours) were still kept in FrigateCtrl's settings although nothing used them. They're deleted from your phone the first time 3.7.2 starts.
- **Internal cleanup:** removed unused code and text left over from the old theme picker, and System health's refresh stops cleanly when you leave it.

## 3.7.1 (2026-10-25)

Fixes for FrigateCtrl stopping with "keeps stopping" when you close or leave the app, and an on-device crash report to help find anything that's left.

### Fixed

- **Closing or leaving the app no longer crashes it.** With the app lock on, leaving FrigateCtrl (Home, Back, swiping it away, or the live view floating as picture-in-picture) locks it and closes its connections to your Frigate server. Closing an encrypted (https) connection was done on the main thread, which Android can refuse with an error that stopped the app. It's now done in the background.
- **No crash when the app is closed while it locks.** When FrigateCtrl is closed (Back on the first screen, or swiped away from recent apps) at the moment it locks, it no longer tries to draw the lock screen in a window that's going away. It still opens locked next time.
- **Fingerprint prompt.** If Android refuses to show the fingerprint prompt when you turn fingerprint unlock on (for example while the app is being left), FrigateCtrl says it couldn't set it up instead of stopping.
- **Background check and notifications can't stop the app.** If Android or WorkManager refuses to schedule the background check, a check fails in an unexpected way, Android rejects a notification, or a notification channel can't be made, FrigateCtrl carries on (the next check tries again) instead of stopping. A test notification that can't be shown just doesn't appear.
- **Pushes from ntfy and notification taps can't stop the app.** A broken broadcast from ntfy is ignored, and a broken intent that opens FrigateCtrl just opens it as usual.
- **Leaving a screen while it's busy.** Saving or sharing a clip or export, starting a server export, and the Exports list refresh stop cleanly when you leave the screen or the app locks.

### New

- **Last crash report (on this phone only).** If FrigateCtrl ever stops because of an error, the error is saved on your phone with the time, the FrigateCtrl and Android version and your phone model. **Settings > Troubleshooting > Last crash report** then shows it, with **Copy** (copied as sensitive, so it isn't previewed) and **Delete**. The section only appears when there's a report. Server addresses lose any login and query string, and tokens and passwords are masked. Nothing is ever sent anywhere, and logging out deletes it.

## 3.7.0 (2026-10-25)

Alert notifications with the snapshot, and Frigate's server-side exports in the app. FrigateCtrl had no notifications or background work before; both are off until you turn them on.

### New

- **Alert notifications.** Turn them on under **Settings > Notifications** (behind your profile picture). FrigateCtrl asks Android for permission to show notifications at that moment, and only then. Each new alert gets its own notification with the snapshot of what was seen as a large picture, the objects (person, car, dog, ...), the camera and the time. Tapping it opens FrigateCtrl at that camera's History a few seconds before the alert started (your event pre-roll), and removes the notification. With the app lock on, you unlock first and History opens right after. Several alerts are stacked together in the notification shade.
- **Background check.** FrigateCtrl asks your Frigate server for new review items every 15 minutes, or every 30 minutes, 1, 2 or 6 hours, only with a network connection. Android can delay it to save battery. Only alerts from the moment you turn notifications on are notified, at most eight per check (newest first), and a check never looks back more than six hours, so turning the phone on after a night off doesn't bring a flood.
- **Instant alerts with ntfy (optional).** Turn on **Instant alerts with ntfy** and FrigateCtrl registers with the ntfy app and shows its push address, with a copy button. Frigate can't send to ntfy itself, so a Home Assistant automation or an MQTT-to-ntfy bridge forwards Frigate's `frigate/reviews` messages to that address (the README has a short example). A push only wakes FrigateCtrl up: it then asks your Frigate server what's new, right away. A push can carry a review id or Frigate's whole review message, and that review item is fetched even if it isn't in the list yet. Pushes and the background check share one list of what was already notified, so an alert never notifies twice. The page warns when ntfy isn't installed (with a link to get it), when ntfy's server can't be reached, when registration failed (tap to try again), and when ntfy may be stopped in the background by battery saving.
- **What to notify about.** **Alerts only** (the default) or **Alerts and detections**. A detection that later becomes an alert notifies once more, as an alert.
- **Per-camera and per-object filters.** Every camera and every object label Frigate has seen has its own switch. Cameras added later notify until you switch them off. An alert notifies if at least one of its objects is switched on.
- **Quiet hours.** Pick a range (for example 23:00 to 07:00, past midnight works); alerts in it still arrive, but without sound or vibration.
- **Notification channels per severity.** Alerts (high importance) and detections (normal importance) are separate channels, so you can give them their own sound in Android's settings; **Sound and importance** opens them.
- **Test notification.** Sends a notification that looks like a real alert, with the latest picture from one of your cameras.
- **Alerts while locked** (only shown with the app lock on). Off by default, which is the most secure: your login stays encrypted with your app PIN and the background check waits until you unlock, then catches up right away. On: your login is encrypted with the phone's key only, so alerts arrive while FrigateCtrl is locked. Turning the app lock off and on again starts from the secure setting.
- **Exports tab.** A new tab between Cameras and System health lists the exports on your Frigate server, newest first, with their thumbnail, name, camera and time, and filters by camera. Exports Frigate is still making show "Being made" with a spinner and turn ready by themselves (the list refreshes every 3 seconds while one is in progress, otherwise every 30 seconds).
- **Export a range on the server.** In a camera's History, mark a range with the scissors as for a clip and tap the new cloud button, or pick **Export on server** in an event's menu. Give it a name if you like and choose real time or a 25× **time-lapse**; Frigate makes the MP4 on the server, where it also shows on Frigate's own Exports page. Errors from Frigate (such as no recordings in that range) are shown as Frigate words them.
- **Play, save, share, rename and delete exports.** Tap an export to play it full screen with seek controls. Its menu saves it to Movies/FrigateCtrl, shares it through the share sheet (only the temporary copy in FrigateCtrl's own cache is shared, and it's deleted within an hour), renames it, or deletes it from the server after you confirm. Renaming works with Frigate 0.14 and 0.15 (name in the address) and 0.16 (name in the request). Renaming and deleting need an admin Frigate user; FrigateCtrl says so if yours isn't.

### Security

- **Pushes can't make FrigateCtrl show anything.** Every broadcast from ntfy must carry the secret token of FrigateCtrl's registration (and, on Android 14 and newer, a sender that says it's another app is refused). Nothing in a push is shown: at most a review id is taken from it, and only letters, digits, dots, dashes and underscores are passed on to your server.
- **Notification taps can't be faked.** FrigateCtrl's main screen can be opened by other apps (it's the launcher), so it only opens a camera's History from an intent that carries a random secret kept in FrigateCtrl's own storage. The camera name is checked too.
- **On the lock screen**, notifications only say "New alert" or "New detection": no camera, objects or picture.
- **Logging out** turns notifications off, removes the ntfy registration, stops the background check and clears every FrigateCtrl notification.

### Changed

- **Settings** has a new **Notifications** section at the top, showing whether alert notifications are on.
- **README**: Notifications section with the optional ntfy setup, and the new features and requirements.

## 3.6.0 (2026-10-25)

Light mode that follows the device theme: FrigateCtrl is now light when your phone is set to light and dark when it's set to dark, switching by itself as soon as you change it (including on a schedule). There's no setting for it in the app, and wallpaper colours (Material You) still aren't used.

### New

- **Signal Light.** A light version of the Ctrl / Signal look: a warm off-white background (#F5F5F1), white cards with thin light-grey borders, near-black text and grey secondary text. Everything that was dark in 3.5.0 has a light counterpart, on every screen: Cameras, System health, the camera screen around the video, History around the video, the events list, PTZ controls, the camera settings sheet, the You page, Settings, sign-in and server settings, the lock screen and every PIN screen, dialogs, sheets, the date picker and menus.
- **Follows the phone, nothing to set.** The app uses your phone's dark theme setting. The status and navigation bars follow too: the same colour as the app's background, with dark icons in light mode and light icons in dark mode. The window opens in the right colour from the first frame, so there's no dark flash when the app starts in light mode.

### Changed

- **Accent in light mode.** The violet fill (#B48CFF) is the same in both modes and stays on hero cards, primary buttons such as Connect and Support FrigateCtrl, the selected tab in the bottom bar, switches that are on, filled PIN squares, the play button and the selected chips, always with dark text and icons on it. Violet text and icons on the light background (the slash in FRIGATE/CTRL, "LIVE" and other status words, status dots, selected options, links such as "Mark all", the focused text field border and cursor, the outlined fingerprint key, loading spinners) use a deeper violet (#6A3BDB) so they stay readable on white. In dark mode they keep the lighter violet.
- **Light-mode details.** Switches that are off are light grey with a grey knob. Progress meters in System health are near-black on a light track (amber from 75 %, red from 90 %, as before). Errors and "Log out" are a deeper red (#D93636). Empty PIN squares have a light-grey outline, and the keypad keys are white with a thin border. The floating bottom bar is white and slightly see-through, with a light border. The timeline colours for motion, detections and recordings are a little darker in light mode so they stand out on the light background.

### Unchanged

- **Video stays dark in both modes.** The live picture, recordings, the scrub preview, picture-in-picture and full-screen or landscape viewing keep their black background, and the chips and buttons drawn over the video (LIVE, PLAYBACK, zoom, Talking, mute, picture-in-picture, full screen, clip, date, events) stay dark with light text so they read on any picture. Camera tiles on the Cameras tab also keep their dark fade behind the camera name, so the name and the LIVE label read the same over any picture.

## 3.5.0 (2026-10-25)

FrigateCtrl gets the new Ctrl / Signal look that every Ctrl app is moving to: near-black, one violet accent, Space Grotesk for text and JetBrains Mono for numbers and labels. Only the look changes. Every screen, switch, gesture and setting works as before.

### Changed

- **New dark-only theme.** Near-black background (#08080A), dark grey cards (#141417) with thin borders, light text and a single violet accent (#B48CFF) for everything that's on, live or selected. The status and navigation bars use the same background, edge to edge, with light icons.
- **New fonts, built in.** All text is in Space Grotesk; times, counts, addresses, readouts and section labels are in JetBrains Mono. Both fonts are included in the app (nothing is downloaded, no Google font service), under the SIL Open Font License 1.1. The licence texts are in the app and credited in the README.
- **New top bar on Cameras and System health.** The FRIGATE/CTRL wordmark (with a violet slash) on the left, your profile picture on the right as a rounded square with your initial and a small violet badge while you're connected. Tapping it opens the You page as before. Under it, a small mono label ("NVR · ONLINE", "FRIGATE · LIVE") and the big tab title.
- **Alerts hero card on Cameras.** A violet card at the top shows the number of new alerts from the last 24 hours in big type, with the number of cameras beside it. These are the same counts that were on the line under the title, which is still there.
- **Camera tiles.** Rounded 18 dp tiles with a thin border. Each camera's name is now an upper-case mono label at the bottom with a square live dot (violet when the camera is on, grey when it's off) and a violet "LIVE". Alert and PTZ badges are small rounded squares. The label always sits on a dark fade now, instead of switching to dark text over bright pictures.
- **Group filters, event filters and PTZ presets** are rounded-rectangle chips, violet when selected.
- **Floating bottom bar.** The frosted-glass pill is replaced by a solid floating bar with a thin border. The selected tab is a violet block with its icon and name, the other tab is an icon only. Lists leave room for it at the bottom.
- **System health.** A violet hero card shows detection fps in big type with the Frigate version, uptime and the update notice. Camera fps and skipped fps sit in two cards below it. Every section (System, Detectors, Storage, Cameras) is a bordered card with a mono label. Meters are thin 6 dp bars (white, amber at 75 %, red at 90 %), and detector and camera rows end in a mono value and a square status dot.
- **Live view.** The camera screen has a square back button, the camera name, and a violet mono "LIVE" line under it. The stream picker and camera settings are square buttons. The video has 18 dp corners and a border. The LIVE, PLAYBACK, zoom and "Talking" chips are mono labels with square dots, and the buttons over the video are dark rounded squares. The PTZ joystick, zoom and focus controls, presets, History button (with the alert count in a violet badge) and Talk button sit in one bordered card at the bottom.
- **Camera settings sheet** (detection, recording, snapshots and the rest) uses the new rows and switches, with each switch's icon turning violet while it's on.
- **History.** Square buttons at the top for clips, date and events (with the number of unreviewed events on the events button). The time readout is in larger mono type with the date as a mono label, and the timeline's hour labels are mono too. Readout, timeline and playback controls sit in one bordered card at the bottom. The play button is a violet rounded square, the speed button is violet, and the step buttons are dark rounded rectangles in mono. The legend uses square dots and mono labels.
- **Events list.** Plain rows with thin dividers: the thumbnail, the labels, the time and length in mono, and an "ALERT" or "DETECTION" tag with a square dot (grey once reviewed). Swiping right to mark reviewed shows a violet strip.
- **New lock screen.** A violet rounded-square lock badge, "VKNXWORKS · CTRL", and "Locked" in big type. The PIN is shown as small squares (violet when filled), and the keypad has three columns of rounded keys in mono. Fingerprint unlock is now a violet-outlined key at the bottom left of the keypad (when fingerprint unlock is on and allowed), and delete is an icon at the bottom right. While the PIN can be confirmed by hand, the bottom-left key becomes a violet confirm key. Choosing, changing and turning off the PIN use the same pad. How the lock works hasn't changed.
- **New You page.** A close button with a "YOU" label, a violet rounded-square profile picture with your username and, in mono, your server address and Frigate version. Then the Server, App (Settings and Log out) and About sections as bordered cards with mono labels and thin dividers. **Support FrigateCtrl** is now a violet button at the bottom, followed by the version and "GOOGLE-FREE · TELEMETRY-FREE · ARM64".
- **Settings.** A square back button and title instead of the large collapsing bar. Sections have mono labels and sit in bordered cards with thin dividers between rows. The current choice of a setting (grid columns, refresh, lock timing and so on) is shown in mono on the right, and the choice sheet lists options as plain rows.
- **New switches everywhere.** Rounded-rectangle switches (violet with a dark knob when on, grey when off) in Settings, the camera settings sheet and sign-in. Screen readers still announce them as switches.
- **Sign-in and server settings.** The wordmark, a violet camera badge, a mono label and a big title. The fields have rounded borders that turn violet while you type, the self-signed certificate switch uses the new switch, and Connect is a large violet button. Errors show in a red-tinted box.
- **Dialogs and sheets** (log out, forgot PIN, certificate and http warnings, the date picker, the events and choice sheets) use the dark card colour with 26 dp corners and a thin border. Certificate fingerprints are shown in mono.
- **Picture-in-picture while locked** shows a violet lock on the app's background instead of a white lock on black.

### Removed

- **Theme and wallpaper colours.** The Appearance section in Settings (Follow system / Dark / Light / Pure black, and Use wallpaper colours) is gone, because FrigateCtrl is dark only now, like every Ctrl app. The light theme and Material You wallpaper colours aren't used any more, whatever you had chosen before.
- **The frosted-glass blur** behind the bottom bar, and the library that drew it (Haze). The app is a little smaller as a result.

## 3.4.4 (2026-10-21)

### Fixed

- **Fingerprint unlock works again after you leave the app.** Once you'd left FrigateCtrl with the back gesture or by swiping home, the lock screen no longer asked for your fingerprint when you came back, and tapping **Use fingerprint** could do nothing either; only the PIN worked until the app was force-closed. The fingerprint prompt was asked for while FrigateCtrl was still going to the background or coming back on screen, the phone dropped it without answering, and the lock screen never asked again for that lock. Now the prompt only opens once FrigateCtrl is fully back on screen, a prompt that never answered can't block the next one (tapping **Use fingerprint** always opens a fresh one), and the lock screen offers your fingerprint again every time you come back to it, including when you expand the floating live view. The same applies to the prompt for turning on fingerprint unlock in **Settings**.

## 3.4.3 (2026-10-21)

### Security

- **Picture-in-picture no longer gets around the app lock.** A floating live view only pauses the app, so FrigateCtrl never noticed you had left: the lock timer didn't start, and expanding the floating window back to full screen opened the app without asking for your PIN, however long you had been away. Floating the live view (by going home or with the picture-in-picture button) now counts as leaving the app, and expanding it counts as coming back, with the usual lock check: the lock screen shows when the lock is due. With **Lock again** set to as soon as you leave, FrigateCtrl locks the moment the view floats and the floating window only shows a lock.
- **The live view no longer floats by itself when that would show it unprotected**: automatic picture-in-picture is now off while **Hide in screenshots** is on, and while the app lock is set to lock as soon as you leave. The picture-in-picture button on the camera screen still works.
- **The login is always encrypted with the app lock's PIN after unlocking.** If FrigateCtrl stopped in the split second between setting up the app lock and encrypting your saved login, the login stayed encrypted with the phone's key only. The next unlock now finishes the job.

### Privacy

- **No Google dependency metadata in the APK.** Android's build tools used to add an encrypted list of the app's libraries to the APK's signature block that only Google can read, which F-Droid flags. It's switched off now, as in the other Ctrl apps.

### Changed

- **README**: the App lock section explains how picture-in-picture and the lock work together.

## 3.4.2 (2026-10-21)

### Changed

- **Cameras and System health use the series tab title**: the big title at the top of both tabs now looks like every Ctrl app (large title on the left, your profile picture on the right) instead of the small coloured icon tile with a bold title. Nothing it showed is gone: on Cameras, your server's address, the number of cameras and the number of new alerts are on the line under the title, with the "Not encrypted (HTTP)" label under that when it applies; on System health, the live status ("Live · refreshes every 5 s", "Offline · showing last data" or "Loading…") is under the title.
- **Whole sentences instead of joined pieces, ready for translations**: event times with their length, recording storage with its rate per hour and the " · " between details are now each one piece of text. The wording stays the same.

## 3.4.1 (2026-10-21)

### Changed

- **All text is now in one place, ready for translations.** About 200 pieces of text that were written straight into the code (camera and history screens, System health, the camera settings sheet, PTZ controls, sign-in, certificate and connection warnings, Settings rows, clip and talk messages and error messages) now come from the app's text resources. The wording stays the same.

### Fixed

- **Counts read correctly in the singular**: the Cameras header now says "1 cam" and "1 new alert" instead of "1 cams" and "1 new alerts".

## 3.4.0 (2026-10-21)

Settings now open from your profile picture, the same in every Ctrl app.

### New

- **Your profile picture at the top right** of the Cameras and Health tabs. It shows the first letter of your Frigate username, or the round placeholder picture the other Ctrl apps use when your Frigate has no login (port 5000). Frigate has no profile pictures of its own. Tapping it opens the new **You** page
- **The You page** shows who you're logged in as, your Frigate server's address and Frigate version, then **Server & login** (change the address, login or certificate), **Settings** and **Log out**, and **About** (Support FrigateCtrl, Report a bug, Source code, Licence) with the version underneath, in the same layout as NaviCtrl, MemoCtrl, ProxCtrl and TrueCtrl
- **System health has the profile picture too**, so you can open the You page from either tab

### Changed

- **Settings moved to your profile picture**: before, Settings opened from the gear button at the top right of the Cameras screen. The gear is gone; tap your profile picture, then **Settings** for Appearance, Privacy and security, Cameras, Live view and History. It's the only way in, as in every Ctrl app
- **Server & login, Log out and About moved from Settings to the You page.** Log out still asks first. Cancelling or going back from Server & login now returns to the You page
- **README**: Getting started says where Settings, the server and login, log out and About are; the App lock, Privacy and Support sections say "tap your profile picture" instead of the gear button

## 3.3.4 (2026-10-21)

### Changed

- **Hide in screenshots** and **Hide in recent apps** are now two separate switches in Settings › Privacy and security, both off by default, the same in every Ctrl app. Hide in screenshots makes screenshots and screen recordings show a blank screen; Hide in recent apps shows a blank card in the recent-apps view instead of the app (screenshots still work). Before, one setting hid your cameras from screenshots, recordings and the recent-apps preview and was on by default, and the recent-apps view always showed a blank card. **What changes for you:** if you had turned that setting on yourself, both new switches are on. If you never changed it, both are now off, so screenshots of your cameras work and the recent-apps view shows FrigateCtrl; turn the switches on if you want the old behaviour. With the app lock on, the recent-apps view always shows a blank card.
- **Always protected, whatever the switches say:** sign-in, the lock screen and the PIN screens are never in screenshots, screen recordings or casting.
- The app lock's text and the Privacy and security rows now come from the app's translatable text resources, with the same wording as the other Ctrl apps. Nothing else changes in how they work.
- **README**: the App lock section now uses the same wording as the other Ctrl apps and describes the two switches, and the feature list and Privacy section no longer say cameras are hidden by default.

## 3.3.3 (2026-10-21)

### Security

- **Sign-in, the lock screen and the PIN screens are never in screenshots, screen recordings or casting**, even with "Hide in screenshots and recent apps" turned off. This covers the server and login screen where you type your password, the lock screen, and choosing, changing or confirming your app PIN. A recording would otherwise show which keys of the PIN pad were pressed.

## 3.3.2 (2026-10-21)

The app lock and Settings now look and work the same as in every other Ctrl app.

### Changed

- **New lock screen look**, the same as in the other Ctrl apps: a round lock badge, PIN dots that show a spinner while your PIN is checked, and **Forgot PIN?** (it still asks first, then logs out and resets).
- **Turning the app lock on, changing the PIN and turning the lock off now use the same full-screen PIN pad** as the lock screen, instead of a dialog with text boxes. Choosing a PIN asks for it twice; changing it asks for your current PIN first; turning the lock off asks for your PIN.
- **Settings are grouped like in the other Ctrl apps**: **Appearance** first, then **Privacy and security** (formerly "Security"), Cameras, Live view, History, Server and **About** at the bottom. Rows have the same look as the other apps, and choices such as Theme, Lock again, Grid columns and Thumbnail refresh open a list to pick from.
- **Privacy and security** has the same rows, wording and icons as every Ctrl app: **App lock**, **Change app PIN**, **Unlock with fingerprint**, **Lock again** (now worded "As soon as you leave the app", "After 1 minute away" … "Only when the app restarts") and **Hide in screenshots and recent apps** (formerly "Hide content in screenshots & recents"). A note under the section says FrigateCtrl only talks to your own Frigate server.
- **Theme choices are the same as in the other Ctrl apps**: Follow system, Dark, Light or **Pure black**. Pure black is now one of the themes instead of a separate switch: if you had Dark with pure black on, you now get the Pure black theme; with "System" and pure black on, FrigateCtrl follows the system with the normal dark colours (pick Pure black again if you want it). "Material You colours" is now called **Use wallpaper colours**.
- **The fingerprint prompts** now say what they're for ("Confirm it's you to see your cameras" when unlocking, "Confirm your fingerprint" when turning fingerprint unlock on), and say so if fingerprint unlock couldn't be set up or didn't unlock.
- **README**: a new App lock section that explains the PIN, fingerprint unlock, the wrong-PIN wait, Lock again, hiding the app in screenshots and recent apps, and Forgot PIN. The Ctrl series table now lists AdCtrl and MemoCtrl.

## 3.3.1 (2026-10-21)

### Security

- **Trips out of the app no longer skip the lock if you stay away.** Sharing a clip and opening links still don't count as leaving the app, but if you don't come back within 5 minutes (or your "Lock again" time, if that's longer), FrigateCtrl locks anyway. Before, such a trip never locked, however long you were gone.

## 3.3.0 (2026-10-21)

The app lock now works the same way in every Ctrl app, with the strongest protection of the options we compared.

### Changed

- **Your PIN is upgraded the first time you unlock.** Nothing to do if your PIN already has 6 or more digits. If it's shorter (or as easy to guess as 1111 or 1234), FrigateCtrl asks you to choose a new PIN of 6 to 12 digits right after unlocking, before the app opens.
- **Fingerprint unlock has to be turned on again** after the upgrade (**Settings > Security > Unlock with fingerprint**), because it now unlocks the key that encrypts your login. It still only accepts strong biometrics such as the fingerprint sensor. Your PIN is now also needed after the phone restarts and at least every 72 hours, the same as Android does for your screen lock.
- **More "Lock again" choices**: instantly (still the default), after 1, 5 or 15 minutes, after 1 hour, or only when the app restarts. "30 s" is gone; if you had it, the lock now locks instantly.
- **Sharing a clip and opening links no longer count as leaving the app.** Coming back from the share sheet or the browser doesn't ask for your PIN again, even with "Instantly". Going to the home screen or another app yourself still does. Picture-in-picture also still counts as being in the app.
- **New PINs need 6 to 12 digits**, and very obvious ones (one repeated digit, or a run like 123456) are refused.
- **"Forgot PIN? Log out" now asks first**, and explains what's removed.
- **Logging out turns the app lock off**, together with removing the server and login.

### Security

- **Your login is encrypted with your PIN while FrigateCtrl is locked.** The saved password and session token are encrypted with a key that only exists in memory while the app is unlocked. It's wiped the moment the app locks, and live streams, talk and open connections to your server are closed. A locked app, or a copy of its files, can't use your login.
- **The PIN can't be guessed off the phone.** It's never stored. It's stretched with 600,000 rounds of PBKDF2 (5 times more than before) and mixed with a secret held in the phone's secure hardware (StrongBox where available), so copying FrigateCtrl's files to a computer isn't enough to try PINs there.
- **Wrong PINs still lock the screen**: after 5 tries you wait 30 seconds, doubling with every further 5 wrong tries up to 15 minutes. Restarting the app or the phone, or changing the clock, doesn't reset the wait. A wait that was running when you updated still counts.
- **Fingerprint unlock can't be faked**: the fingerprint has to unlock a key in the phone's secure hardware, so a tampered "success" on a rooted phone doesn't open the app. Adding a new fingerprint turns fingerprint unlock off until you turn it on again.

## 3.2.13 (2026-10-20)

### Changed

- **64-bit ARM phones only.** FrigateCtrl now ships only the 64-bit ARM (arm64-v8a) build that nearly every phone from the last several years uses, like every Ctrl app, so the download is smaller. Old 32-bit phones and x86 devices (emulators, some Chromebooks) are no longer supported.
- **README**: Requirements say 64-bit ARM phones only

## 3.2.12 (2026-10-20)

FrigateCtrl is now Google-free and de-Googled. Nothing changes in how you use it.

### Privacy

- **No mention of Google left in the app's own code.** FrigateCtrl has no Google Play services, Firebase or other Google services and never contacts Google: it only talks to your Frigate server and the STUN/TURN servers in your go2rtc config. The last mentions of Google in the app's code and setup file (notes about the emoji font, the built-in web view and the old public STUN server) are gone. It works the same on de-Googled phones such as GrapheneOS, CalyxOS, /e/OS and LineageOS without Google apps.

### Changed

- **README**: the Google-free line now reads "Google-free and de-Googled": no Google Play services, Firebase or other Google services, the app never contacts Google, and it works the same on de-Googled phones (GrapheneOS, CalyxOS, /e/OS, LineageOS without Google apps). It's the only place Google is mentioned in the README, and the Privacy section no longer repeats it.
- **README**: the note that two-way talk's built-in web view has online page checks and usage reports turned off moved from Requirements to the Privacy section.

## 3.2.11 (2026-10-20)

FrigateCtrl is now telemetry-free.

### Privacy

- **No more usage stats: FrigateCtrl is now telemetry-free.** The optional anonymous usage stats are gone completely, along with the Usage stats setting and the one-time question. The app no longer contacts VKNXWorks' stats server at all, and the settings it used are deleted from your phone when you update. FrigateCtrl has no analytics, crash reporting or tracking of any kind: it only talks to your own Frigate server (and, for two-way talk, the STUN/TURN servers from your go2rtc config).

### Changed

- **README**: a new Privacy section and a "Telemetry-free" badge replace the old Usage stats section
- **README**: a Screenshots section (screenshots are coming soon), and a link preview image (`.github/assets/social-preview.png`) with FrigateCtrl's icon, name and summary, for when the repo is shared on Reddit, Discord or elsewhere

## 3.2.10 (2026-10-19)

### Changed

- **One About section in every Ctrl app**: Support, Report a bug, Source code and Licence (GPL-3.0), with the version underneath, at the bottom of Settings (the gear button at the top of the Cameras screen). Every Ctrl app now has the same four rows, in the same order, with the same wording and icons.
  - **Support FrigateCtrl** opens VKNXWorks' GitHub Sponsors page in your browser.
  - **Report a bug** (new) opens FrigateCtrl's GitHub issues page, where you can report a problem or suggest an idea.
  - **Source code** (new) opens FrigateCtrl's GitHub repository.
  - **Licence** (new) opens the GNU General Public License v3.0, the licence FrigateCtrl is released under.
- The version is no longer a row of its own under About: it now sits in a small line below the section, reading "FrigateCtrl 3.2.10 · VKNXWorks".

## 3.2.9 (2026-10-19)

### New

- **Support FrigateCtrl** under Settings → About opens VKNXWorks' GitHub Sponsors page in your browser. FrigateCtrl is free and open source, and this is the place to sponsor its development if you'd like to. Settings opens from the gear button at the top of the Cameras screen; the new row is the first one under About, above the version.
- The README's **Support the project** section now also points to the **Support FrigateCtrl** button.

## 3.2.8 (2026-10-19)

FrigateCtrl is now completely Google-free. Nothing changes in how you use it.

### Privacy

- **Emoji no longer make FrigateCtrl ask Google for a font.** A standard Android library inside the app asked Google Play services for a downloadable emoji font every time FrigateCtrl started, which could make Google Play services fetch that font from Google. This lookup is now switched off: emoji are drawn with your phone's own emoji font. On phones without Google Play services nothing changes; on other phones, emoji can look slightly different if the phone's built-in emoji font is older.
- **The built-in web view no longer reports to Google.** Two-way talk runs in Android's built-in web view, which by default checks pages with Google Safe Browsing and may send usage reports to Google. Both are now turned off for FrigateCtrl. It works exactly as before.
- **Checked: FrigateCtrl is Google-free.** It contains no Google Play services, Firebase, ML Kit, Google Cast or Play Core, and it doesn't load fonts or anything else from Google's servers. It also never switches server addresses by itself: it always uses the address you set up, and only you can change it.

### Changed

- **README: new Google-free line** under Requirements: works without Google Play services, contains no Google libraries that contact Google, and draws emoji with your phone's own emoji font, and the web view used for two-way talk has Google Safe Browsing and usage reports turned off.
- **README brought up to date with 3.2.7.** The feature list now also mentions camera-group filters, **mark all** and the **Unreviewed** filter in the events list, the camera on/off and audio detection switches, memory and camera FPS on the Health tab, hiding cameras from screenshots and the recent-apps preview (on by default, separate from the app lock), and certificate pinning for self-signed certificates. It no longer says screenshots are only blocked while the app is locked. **Getting started** now explains the **Trust** step for a self-signed certificate and the warning for plain `http://` addresses, and **Requirements** notes the microphone permission is only needed for two-way talk. Nothing in the app has changed.

## 3.2.7 (2026-10-19)

Fourth security and privacy review, focused on what the app sends and to whom.

### Security

- **Two-way talk no longer contacts Google.** When your go2rtc config doesn't list any STUN/TURN servers, talk used to fall back to Google's public STUN server (`stun.l.google.com`), which let Google see your phone's IP address every time you used talk. Now talk only uses the servers in your own go2rtc config (`go2rtc: webrtc: ice_servers:`), and none otherwise. At home, and with go2rtc's WebRTC port (8555) reachable, talk works as before. If talk stops connecting away from home, add a STUN server to that list; the README explains how
- **Switching usage stats off takes effect straight away.** Turning off **Settings > Usage stats** now also throws away any stats still waiting to be sent and stops one that's being sent at that moment, and the next time you switch them on starts a new random session. Before, a stat that was already on its way could still go out

### Changed

- The README's **Usage stats** section now says that, apart from those opt-in stats, FrigateCtrl only talks to your own Frigate server (and, for talk, the STUN/TURN servers from your go2rtc config)

## 3.2.6 (2026-10-19)

### Changed

- **New app icon, matching the rest of the Ctrl series.** The icon is now the same dark keycap as the other Ctrl apps, with a red video camera with a lens and a record light on its screen. The themed (monochrome) icon on Android 13+ home screens uses the same design.
- **All Ctrl apps in the README.** The README's Ctrl series table now lists all 14 apps. New in the table: [ArrCtrl](https://github.com/VoidedKN0X/ArrCtrl) (Radarr, Sonarr, Prowlarr, Bazarr, qBittorrent, autobrr and Cleanuparr in one app), [PaperCtrl](https://github.com/VoidedKN0X/PaperCtrl) (scan and browse documents on Paperless-ngx), [ProxCtrl](https://github.com/VoidedKN0X/ProxCtrl) (manage your Proxmox VE server) and [TrueCtrl](https://github.com/VoidedKN0X/TrueCtrl) (monitor and manage your TrueNAS server). Every app in the table is also in the [CtrlF-Droid repo](https://voidedkn0x.github.io/CtrlF-Droid/) for automatic updates.

## 3.2.5 (2026-10-19)

### New

- **Optional anonymous usage stats.** After you connect to your Frigate server, FrigateCtrl asks once whether you'd like to share anonymous usage stats. Nothing is sent unless you tap **Share stats**, and you can switch it on or off any time in **Settings > Usage stats**
- **What's shared:** which screens you open (for example "Cameras", "Live", "History" or "Settings", never which camera), that you opened live view, scrubbed the history timeline, used PTZ controls or played an event (and whether from the events list or the skip buttons), the app version, Android version, phone model, language, phone or tablet, and whether you prefer the sub stream
- **What's never shared:** your server address, username, passwords, camera names, zones, what was detected (people, cars and so on), event IDs, recording times or footage, PTZ commands or presets, or any ID that follows you between sessions. Each session gets a new random ID, and stats from before and after you switch them off and on again aren't linked
- **Where it goes:** to VKNXWorks' own self-hosted server (Aptabase), not to Google or any analytics company. Builds you make from source can't send stats at all, and the setting doesn't appear in them

### Changed

- **PrintCtrl in the Ctrl series list.** The README's table of Ctrl apps now includes [PrintCtrl](https://github.com/VoidedKN0X/PrintCtrl), the app for Bambu Lab printers through a self-hosted Bambuddy server, and Spoolman spools.
- The README has a new **Usage stats** section listing exactly what's collected

## 3.2.4 (2026-10-18)

Third security review: checks that the previous version's protections can't be worked around.

### Security

- **Restarting the phone no longer shortens the wrong-PIN wait**: after a restart the full wait now counts again from when the phone started, instead of trusting the phone's date and time (which could be set forward to end the wait early). A wait that had already run out is forgotten, so a later restart doesn't bring it back
- **Fingerprint unlock can't be set up behind your back**: unlocking with a fingerprint only works with the key made when you turned fingerprint unlock on in Settings. If that key is missing (for example after updating from 3.2.2 or older) or fingerprints were added since, FrigateCtrl asks for your PIN and you turn fingerprint unlock on again; it never quietly makes a new key that would accept a newly added fingerprint
- **Wrong PINs are saved instantly**: each wrong PIN is written to storage before the app reacts, so closing the app straight after a wrong guess can't make it forget the attempt
- **The lockout applies everywhere at once**: a wait started under **Change PIN** or **Turn off app lock** now also blocks the lock screen straight away
- **Saved password only reused for the exact same server**: leaving the password empty in **Server settings** keeps the saved one only if the address uses the same http/https and port as before, so switching to plain http or to another port on the same machine needs the password typed again

## 3.2.3 (2026-10-18)

Second security review.

### Security

- **Fingerprint unlock is tied to a real fingerprint match**: unlocking now uses a key in the phone's secure hardware that only works right after a strong fingerprint match, so a faked "success" can't open the app. If you add a new fingerprint to the phone, FrigateCtrl asks for your PIN once and you turn fingerprint unlock on again in Settings
- **Changing the phone's clock no longer skips the wrong-PIN wait**: the lockout after too many wrong PINs is timed with a clock that can't be changed, and setting the date back can't stretch it either
- **Guessing the PIN in Settings counts too**: a wrong current PIN under **Change PIN** or **Turn off app lock** counts toward the same lockout as the lock screen
- **Nothing is copied to a new phone**: the server address, encrypted login, trusted certificate, PIN and settings are excluded from cloud backups and from phone-to-phone transfers
- **Saved password stays hidden**: **Server settings** no longer fills in your saved password (where the eye button could show it). Leave the field empty to keep it; it's only reused for the same server and username
- **Recorded clips don't linger**: temporary clips for sharing are deleted after an hour (also on the next start), straight away if saving or downloading fails, and all of them on logout. A failed save no longer leaves a broken video in your gallery, and camera names can't steer a clip's file name outside its folder
- Logging out also clears camera thumbnails kept in memory
- Screenshots and recents are blocked from the very first frame when **Hide content in screenshots & recents** is on

## 3.2.2 (2026-10-18)

- Version numbers are now plain, with no build number on the end, and a new version only comes out when something in the app actually changes. Nothing else in the app has changed.

## 3.2.1 (2026-10-16)

Security hardening.

- Setup no longer quietly falls back from HTTPS to HTTP. HTTP is only used after you confirm it, and the server is marked "Not encrypted (HTTP)"
- "Allow self-signed certificates" is replaced by certificate pinning: you confirm the server's certificate fingerprint once, and only that certificate is accepted after that
- Existing installs using the old setting are asked to confirm once before anything is sent
- Your login cookie is never sent to another host, even through a redirect
- **Hide content in screenshots & recents** works without a PIN (on by default)
- Smaller APK

## 3.2.0 (2026-10-16)

- **Floating glass tab bar**: the bottom tabs are now a frosted-glass pill with a springy selection, and content scrolls underneath

## 3.1.1 (2026-10-16)

- **New icon**: a classic camera with a violet lens, with a proper themed (monochrome) version

## 3.1.0 (2026-10-15)

- **Health tab** next to Cameras (moved out of Settings)

## 3.0.0 (2026-10-15)

- **Mark events reviewed** (swipe, menu or mark all), with an unreviewed filter and badges
- **Save or share clips** of events or any range you select on the timeline
- **Picture-in-picture** live view
- **Pinch and double-tap zoom** on live and recorded video
- **Per-camera switches**: camera, detection, recording, snapshots, audio detection and notifications
- **System health**: detectors, CPU/GPU, storage and camera FPS
- **Two-way talk** for cameras that support it

## 2.5.0 (2026-10-15)

- **App lock** with PIN and fingerprint, auto-lock after a delay, and hiding the app from Recents
- Live and history playback pause when the app goes to the background

## 2.4.0 (2026-10-15)

- New package name `com.vknxworks.frigatectrl`. Android treats this as a new app: uninstall the old one and set it up again

## 2.3.0 (2026-10-15)

- Requires Android 13 or newer

## 2.2.0 (2026-10-15)

- **Frigate Remote is now FrigateCtrl**. It updates over the existing install

## 2.1.1 (2026-10-15)

First release.

- Camera grid with pull to refresh, camera-group filters and 24-hour alert badges
- **Live view** with native video, sound, fullscreen, and PTZ controls: presets, a joystick and zoom in a bottom dock
- **History** with a precise scrubbing timeline and event playback
- Material You colours, light/dark/system theme and a pure-black option
- Settings for grid columns, thumbnail refresh, sub stream, start muted, keep screen on, timeline span, event pre-roll and haptic ticks
