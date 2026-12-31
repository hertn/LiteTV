# Changelog

## 2.6.1

The time, easy to see.

- Pressing OK while watching now also shows the current time, at the top right.
- In the channel list and the quick guide the time has moved from the bottom to the top right.
- The time sits on a dark card there and on Program Info, so channel logos and bright pictures no longer hide it.
- While a pinned channel is at the top right, the time moves beside it.

## 2.6.0

What is on now, on your TV's home screen.

- Home screens with a top shelf, such as Skinny Launcher, can now show what is on your channels right now: a picture of the show, a LIVE badge, the channel and the time. Press OK on one to watch it.
- It shows your Favorites. Pick a playlist instead, or turn it off, in Settings > Playlists & TV Guide > Top Shelf. It keeps itself up to date while LiteTV is closed.
- Shows appear with their own logo when there is one, otherwise with their name in big letters. Pictures that already have the title in them are swapped for clean ones where possible.
- To find logos and clean pictures, LiteTV looks up the names of the shows on the shelf in Stremio's public catalog. Only the names are sent, and nothing is looked up when Top Shelf is off.
- Needs Android 8 or later, and a TV guide with pictures looks best.
- Other apps and home automation can open LiteTV on a chosen channel.

## 2.5.1

Search fixes: try channels before you switch, and no more getting stuck in search results.

- Search results no longer take over the channel list. Left and Right always open your own playlists and Favorites.
- OK on a channel or a show on now plays it in a preview window at the top right of Search, so you can check it works without leaving the results. OK again watches it full screen.
- A channel that does not play gets a grey "Not working" card, and it stays marked next time.
- The cards show a still of each channel once it has played, so you can see what a channel is before you open it.
- After you watch a result, the channel list switches to where that channel lives: Favorites if it is one, otherwise its own playlist and category.
- Back while watching goes to the channel before, as usual (it no longer jumps back into Search).
- The focused card in Search has a ring in your theme colour, so it is easier to see.
- Holding Back in Search clears the words only while you are on the letters; anywhere else it closes Search. A hold that starts in a menu never closes the app.
- Search no longer closes by itself while a preview is playing.
- Show pictures in Search load again after they drop out of memory.

## 2.5.0

A new Search, made like Apple TV's.

- Search is now a full page instead of a pop-up: a big search field, one row of letters, and results that update by themselves as you type. There is no Search button to press. Results start from the second letter, so short names like "F1" work.
- The results come in rows you scroll sideways: Channels (cards in the colour of the channel's logo), On Now (with the show's picture, a LIVE badge and how far it is) and Later (with the day, time and a bell when a reminder is set). Suggestions appear under the letters as you type.
- Mix words: "nbc thanksgiving" finds Thanksgiving shows on NBC channels.
- Talk instead of typing: press the mic button on the remote (or the mic key at the start of the letters) and say a channel or show.
- Letters with accents: hold OK on a letter for its other forms, such as ä, é, ñ or ß.
- Moving along the letters is faster: holding Left or Right speeds up, and quick presses glide. Play/Pause types a space and Rewind deletes, so you never have to travel to the ends of the row.
- Back deletes a letter. Holding Back clears the words, and holding it again closes the menus.
- After you watch a result, Up/Down and CH+/CH- go through the channels you found, until you open a category or a playlist. Search keeps your words and your place for next time.
- A small card with the channel's logo, name and show now appears in the corner every time you change channel.
- Holding Left or Right in a button bar now stops at the end of the bar instead of running into the next menu.
- The highlight in the channel list now passes over the channel logos, and the logo boxes no longer flash white.
- Menus redraw less often, so moving around feels smoother on slower TVs.
- App Update now checks for the newest version again before it downloads, so it never installs an older one.

## 2.4.4

A clearer update badge and a deeper Christmas red.

- When an update is waiting, the Settings row in the main menu now shows a rounded "Update" badge in your theme colour, like on Apple TV, instead of "● Update" after the name. When Settings is selected, the badge flips colour so it stays visible.
- The Christmas theme's red is now a deeper, richer red (it looked pale before). White text on it is also easier to read.

## 2.4.3

OK no longer races through menus when you hold it.

- Fixed: holding OK in a menu used to keep pressing it, opening one screen after another. OK now acts once, when you let go.
- The selected item now shows when OK is pressed: it sinks back a little while you hold the button, and springs up when you let go, like on Apple TV. With animations turned off in the TV's settings it changes without moving.

## 2.4.2

Favorite Groups reorder like playlists.

- Reorder Groups (Settings > Favorites) has the same grab handle as the Playlists panel instead of a dot: the selected group shows the handle, and once picked up it turns into arrows with an outline in your theme colour.
- Hold OK picks a group up or drops it, as on Playlists; a short OK still works. The hints now read "OK move" and "Up / Down move, OK drop".
- Fixed: holding OK on that page used to flip the group between picked up and dropped over and over.

## 2.4.1

A small fix to the button bar.

- The selected button at the start or end of a button bar no longer crowds the bar's edge. It now grows inwards, so both ends keep the same padding. This applies to the channel list's buttons and the TV Guide's show card.

## 2.4.0

Manage playlists on the TV, menus that scroll the same way everywhere, and Back that gets you out fast.

**Playlists on the TV**

- Hold OK on a playlist in the Playlists panel for a small card beside it: **Move**, **Remove** or **Cancel**.
- Move picks the playlist up (a grab handle turns into arrows): Up / Down moves it, OK drops it. Each move is saved and the playlist you are on stays active.
- Remove asks first and starts on Cancel. Favorites from a removed playlist stay saved and come back if you add it again.
- The Playlists panel shows the grab handle on the selected playlist, a hint at its foot, and a notice the first few times it opens.

**Menus**

- Every menu list works the same way: holding Up or Down scrolls to the end and stops; pressing again there goes round to the other end. The round Back button counts as the top. (The channel list and guides keep their triple-tap jump.)
- The Playlists and Categories panels scroll smoothly: the highlight moves freely and the list only scrolls at the edge, instead of sticking a few rows down.
- **Hold Back** now closes every open menu at once, wherever you are. With nothing open it unpins a pinned channel, and only then exits the app.
- The Themes preview text now matches what seasonal themes really change.

## 2.3.0

Pin a channel to the corner, seasonal themes that come alive, and simpler Settings.

**Pin a channel**

- New **Pin** tile on the OK screen: the channel shrinks into a corner and keeps playing muted while you watch something else, handy for waiting out an ad break. It shows the logo, the show, LIVE and the time left.
- The pinned tile lets you **Swap** the two channels, move it to another **Corner** (each OK goes round the corners) or **Unpin** it.
- While a channel is pinned, Back swaps with it, and the new **Swap Pinned** remote action (Yellow by default) does the same. Hold Back to unpin; hold it again to exit.
- Going back to the pinned channel shows a "pinned" notice; OK brings it back full screen.

**Seasonal themes**

- **Christmas**: red highlight, snow falling over the menus, and a blinking garland on the main menu.
- **New Year**: sparkling gold highlight, gold confetti and a string of gold beads with twinkling stars on the main menu.
- **Halloween**: green highlight, and three bats fly out of the main menu each time it opens.
- Seasonal icon: the turkey shows on Thanksgiving Day only, and a snowflake ("Winter") follows until December.

**Settings and menus**

- Settings opens on six categories: Remote Buttons, Appearance, Playback, Playlists & TV Guide, Favorites and App.
- Every page and pop-up has a round Back button at the top; Search, Playlists and Add Playlist lost their Cancel and Close buttons.
- All menus open at the same height, and highlights have rounder corners.
- Menus now slide out when they close instead of vanishing.
- The channel info card shows only when you change channel, not on Back or swaps.
- Remote Buttons stops at the bottom of its list, the Themes preview sits at the top, and the "OK to use" hints are gone.
- Faster first start after an update.

## 2.2.1

Small fixes to panels and the OK screen.

- The last item in the Playlists and Categories panels is no longer cut off by the panel's bottom edge.
- Favorite Groups and Error Log are now cards sized to what they hold, with their hints inside the card.
- Back from Program Info or the TV Guide, opened from the OK screen while watching, now goes straight back to the picture.

## 2.2.0

A TV Guide grid, a Reminders page, reminders that repeat, a channel list that goes round, and a smoother, animated look.

**TV guide**

- New **TV Guide** grid: every channel down the side and its shows across a two-hour timeline, with a line at the current time and the played part of each live show shaded. OK watches a live show, sets a reminder on a later one or plays catch-up on a past one; hold OK for Program Info. Open it from the main menu, the channel list's buttons, the OK screen or the Guide button.
- The per-channel guide is now the **Quick Guide** (▶ by default). The chosen day is a white pill, and picking another day lands on the show at the same time of day instead of last night's late show. OK on a date goes to its shows.

**Reminders**

- Reminders repeat: set one on a show and every airing of it at that time on that channel gets one, until you remove it. Episode numbers like (1/8) are ignored, and reminders you already had carry over.
- New **Reminders** page in the main menu: only the days that have reminders, each with its time, channel logo and show. OK opens Program Info.
- In Program Info, the "Later on" shows can be selected and OK sets or removes a reminder.

**Channel list and Quick Guide**

- The list goes round: past the last channel it starts again from the first, with a thin line and a round arrow where it does, so there are no more empty rows at the ends. Holding ▲ or ▼ stops at the end; one more press goes round.
- Three quick taps of ▲ or ▼ jump to the top or bottom.
- Scrolling glides: the channels spring into place while the highlight stays still.
- The TV Guide button is back in the channel list's buttons.

**OK screen and menus**

- OK while watching now shows Program Info and TV Guide tiles before Audio, Subtitles, Aspect and Delay, and hides itself after 5 seconds if nothing is pressed.
- Watch in Program Info just closes it when that show is already on.
- Main menu: Search, Playlists, TV Guide, Reminders, Hidden Channels and Settings. Last Channel is gone (Back does that) and Remote Buttons moved into Settings.
- New **Hidden Channels** page: hidden channels as a grid of logos, OK unhides one.
- Favorites is now the first row of the Playlists panel, with "All Favorites" and your playlist's groups as its categories.
- Closing the Playlists pop-up goes back to the main menu.

**Look and feel**

- Screens fade into each other, panels slide in and notices pop up. All of it is off when the TV's animations are turned off.
- The main menu rows shrink to fit.
- The shading behind the top of the TV Guide fades out instead of ending in a hard line.

## 2.1.0

A new About page, tidier pop-ups and notices, and aspect ratio settings that work on every channel.

**Aspect ratio**

- Most channels send a 16:9 picture even when a 4:3 show or a widescreen film is inside it with black bars, so the old Zoom and Stretch never did anything. The options are now **Fit**, **Zoom** (enlarges the picture and trims the edges), **Wider** (for bars at the sides) and **Taller** (for bars at the top and bottom).
- Option lists with up to five choices show them all, without empty space, and point at the tile they belong to, like the button bar does.

**Look and feel**

- New **About** page at the bottom of Settings: version, what LiteTV is, your playlists and TV guides, this TV, and QR codes for the GitHub page and Ko-fi.
- Search, Playlists & TV Guides and Add Playlist are now cards on the left, like the rest of the app, with rows like the main menu instead of big buttons. No more coloured border.
- Settings is narrower, and the selected row explains itself under its name. The version number moved to the main menu, next to the LiteTV name.
- Notices (reminders, sleep timer, aspect ratio and so on) appear as a small card in the top-right corner instead of over the menus.
- Typing a channel number shows just the number, big, in the top-right corner.
- Button hints show the remote's buttons as keys. Screens that you leave with Back no longer say so.
- New icons for Blur Behind Menus, Transparency and Error Log.
- The Themes preview card is only as big as its contents.

**Fixes**

- Audio or Subtitles with only one choice is dimmed and says "Only one", instead of showing a notice.
- Typing the number of the channel you're already watching no longer restarts it.
- The number buttons do nothing while you watch catch-up, so a stray press can't take you back to live.
- With Transparency off, Blur Behind Menus can no longer be changed.

## 2.0.1

Bug fixes, mostly for slower TVs like the Chromecast with Google TV HD.

- Streams no longer stop for a few seconds every now and then. The player used to wait until its buffer was almost empty before loading more, so any slow moment on the network ran it dry. It now keeps loading all the time.
- Buffer Size is now **Buffering**, with two choices: Fast Start (default) or Steady (for weak Wi-Fi).
- New **Transparency** setting under Appearance. Turn it off for solid menus, which are lighter on slow TVs.
- The blur behind menus uses far less of the TV's processor and looks the same.
- A guide or playlist download that fails (for example right after the TV wakes up, before Wi-Fi is ready) is tried again up to 3 times.
- "Reading EPG 1 of 3" now counts every EPG you have set up, not just the current playlist's.
- In Themes, the New Year row no longer covers the OK and BACK hints.

## 2.0.0

A whole new look, made to feel like an Apple TV app, plus reminders and remote button settings.

**New look**

- Dark glass menus over the picture, with white focus, rounded corners and bigger, clearer text. On TVs that can do it, the picture behind the menus is blurred (Settings > Blur Behind Menus).
- New app icon and banner.
- Themes are now one accent colour (Purple, Blue, Teal, Green, Yellow, Orange, Pink, Graphite), plus seasonal themes: Christmas, Halloween and New Year.
- Seasonal decorations are newly painted, with one for each holiday.

**Channel list and guide**

- The channel list shows a LIVE badge, minutes left and a progress bar for what's on now. The playing channel keeps a grey box around its logo.
- The guide is split into days, channel logos and the shows on the selected channel. The selected show's details and buttons sit in a card beside it.
- Upcoming shows have a "Remind Me" button. When the show starts, a card asks if you want to switch to it.

**Watching**

- Changing channel shows the channel, the show, how many minutes are left and when it ends.
- OK (or Info) opens Channel Settings: four tiles for audio, subtitles, aspect ratio and audio delay.
- Hold OK to open the main menu, so remotes without a Menu button (like the Chromecast remote) can get there.
- Program Info is a full page with the show's details and what's on later on that channel.

**Remote Buttons**

- New page in the main menu that lists what every button does.
- Add your own buttons to any action, or reset them to the defaults.

**Other**

- Settings is one line per setting, with an explanation of the selected one at the bottom.
- "On Air Now" left the main menu. Left opens the same list while watching.

## 1.4.7

Update notices you can actually see:

- LiteTV now checks for a new version every time it starts (and then about every 12 hours while it runs), instead of skipping the check when one ran in the last 12 hours.
- When a new version is out, a message says so for 15 seconds every time the app starts, until you install it. Before, it showed only once, for 8 seconds.
- The main menu shows "Settings ● Update" and Settings > App update shows the new version, even after the app or TV restarts.
- Category names like `Docs &amp; Factual` now show as `Docs & Factual`.

## 1.4.6

Audio delay fixes:

- A saved negative delay (sound earlier) now shows correctly in Channel settings, instead of showing 0 ms and resetting to 0 when you press OK.
- Catch-up skipping (+10 s / -10 s) and the catch-up bar no longer drift by the channel's delay on every press or seek.
- Changing the delay while a channel plays no longer freezes the picture (when lowering it); the stream briefly reloads instead.
- Switching between channels with different delays no longer glitches the last frames of the old channel.
- Setting a delay before any channel has played now saves it for the channel shown, instead of doing nothing.
- The delay list hint now says which way Left and Right go (Left: -1 s, Right: +1 s).

## 1.4.5

- New "Audio delay" tile in Channel settings to fix sound that is out of sync with the picture. It goes from -30 s to +30 s in 50 ms steps (Left / Right in the list jump 1 s; + = sound later, - = sound earlier; big delays pause the picture once while the player buffers ahead), is saved per channel, and is used again whenever that channel (or its catch-up) plays.

## 1.4.4

- Fix "Decoding failed" on every channel after the TV had been on for a long time: the live stream now stops when you leave the app (Home, another app), so the TV's video decoders are freed instead of held in the background.

## 1.4.3

- Program info boxes are bigger: the guide info box is taller, and on the full info page the description no longer runs into "On air" and "Duration". Text that still doesn't fit ends in "...".
- Guide descriptions are now kept up to 1000 characters (was 300), so long descriptions are no longer cut off. The guide is re-imported once after updating.
- Favorites from all playlists now show up right at launch, without waiting for the guide to finish loading.
- Faster guide import: programme times are parsed without `SimpleDateFormat`.

## 1.4.2

- Settings now explain today's seasonal icon under "Seasonal decorations" (for example "Today: Halloween season").
- Code cleanup: the 2,900-line `MainActivity.kt` is split into smaller files (Themes, Seasons, Catchup, Ui, Settings, Epg, Playlists, Favorites, Phone and more). No behaviour changes.

## 1.4.1

- Redesigned the playlist setup panel: text on the left, QR code on the right.
