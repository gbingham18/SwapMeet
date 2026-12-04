# SwapMeet — Beta Test Plan & Acceptance Criteria

Run through this before inviting the client to the Google Play internal test track.
Requires **two test accounts on two devices** (or one device + emulator) so both sides
of the trade flow can be exercised. One device should be Android 13+ (notification
permission flow) and, if possible, one older (minSdk is 24).

Legend: ☐ not run · ✅ pass · ❌ fail (note the ticket/fix)

---

## 0. Release pre-flight (blockers — must be done before Play upload)

- ✅ **Application ID**: now `com.grantbingham.swapmeet`; registered in Firebase and
  `google-services.json` refreshed (contains both old and new clients).
- ✅ **Release signing**: upload keystore at `upload-keystore.jks` with credentials in
  `keystore.properties` (both gitignored — **back them up somewhere safe**; they exist
  only on this machine). `./gradlew :app:bundleRelease` produces a signed AAB.
- ✅ **Firestore security rules**: were in test mode (world read/write, expiring
  2026-08-09). Replaced with proper auth-based rules — see `firestore.rules`, wired
  into `firebase.json`, deployed 2026-07-16. Users can only write their own docs
  (others may only update `rating`/`totalRatings`); listings writable by owner only;
  trades readable/writable by participants only (status-only updates); messages by
  trade participants only.
- ✅ **Storage provisioned + rules**: discovered Cloud Storage for Firebase was never
  enabled on the project — every photo upload would have failed at runtime. Enabled
  the API, created the default bucket `swapmeet-47754.firebasestorage.app` (US
  multi-region, matching Firestore's `nam5`), and deployed `storage.rules`
  (auth-required, image-only, 5 MB cap; listing photos writable by owner only).
  **Exercise §2.3 and §3.1 early** — first real photo-upload test against this bucket.
- ✅ **Save-failure bug**: fixed — create/edit listing, propose trade, and counter-offer
  now stay on screen and show a snackbar when the save fails, and only navigate back on
  success. Verify on-device via airplane mode (see §9.1).
- ✅ **Cloud Functions deployed** to `swapmeet-47754` and verified via
  `firebase functions:list` — `onTradeCreated`, `onTradeUpdated`, `onMessageCreated`
  live in us-central1. Also upgraded the deprecated Node 20 runtime (decommission
  2026-10-30) to Node 22 with firebase-functions v6 / firebase-admin v13, redeployed
  2026-07-16. End-to-end push delivery still needs on-device verification (§6, §8).
- ✅ Version name/code: staying at 1.0 / 1 intentionally for the first internal-test
  upload. Bump `versionCode` in `app/build.gradle.kts` on every subsequent Play upload.

---

## 1. Authentication & session

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 1.1 | ☐ Sign up with a new email, name, optional phone | Account created; lands in the app signed in; user doc appears in Firestore `users/` |
| 1.2 | ☐ Sign up with an already-registered email | Clear inline error; no crash; form state preserved |
| 1.3 | ☐ Sign in with correct credentials | Signed in within ~3s on normal network |
| 1.4 | ☐ Sign in with wrong password | Human-readable error (not a raw Firebase exception string) |
| 1.5 | ☐ Password < 6 chars / email without "@" | Validation blocks submit with inline message |
| 1.6 | ☐ Forgot password → enter email → check inbox | Reset email arrives; new password works |
| 1.7 | ☐ Kill and relaunch the app while signed in | Session persists — no re-login required |
| 1.8 | ☐ Sign out from Profile | Returns to sign-in screen; relaunching stays signed out |

## 2. Profile

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 2.1 | ☐ Profile shows name, email, phone, star rating + count | Matches Firestore data |
| 2.2 | ☐ Edit name/phone and save | Updates persist across app restart |
| 2.3 | ☐ Upload a profile photo | Photo appears; old photo removed from Storage; survives restart |
| 2.4 | ☐ Upload a very large photo (10MP+) | Upload succeeds (client compresses to ≤1024px JPEG); no OOM/crash |

## 3. Create / edit / delete listing (My Items)

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 3.1 | ☐ Create a listing with 5 photos, all fields, 2+ "looking for" chips | Saves; appears in My Items and in the other account's Browse feed within seconds |
| 3.2 | ☐ Submit with missing title/description/location | Save blocked with validation feedback |
| 3.3 | ☐ Edit an existing listing: change title, remove a photo, add a photo | Changes persist; removed photo no longer shown anywhere |
| 3.4 | ☐ Delete a listing | Confirm dialog shown; listing disappears from My Items and from other users' Browse; photos deleted from Storage |
| 3.5 | ☐ Condition & category dropdowns | Labels are user-friendly (note: currently shows raw enum names like "LikeNew" — cosmetic fix) |

## 4. Browse / discovery

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 4.1 | ☐ Browse shows other users' listings with photo, title, location | Feed loads with spinner then content; empty state shown if no results |
| 4.2 | ☐ Keyword search matches title, description, and "looking for" | Case-insensitive; clearing search restores full feed |
| 4.3 | ☐ Category chip filter | Only matching listings shown; combinable with search |
| 4.4 | ☐ Location filter: type a city, pick from autocomplete, choose a radius | Only listings within the radius shown (verify with one in-range and one out-of-range listing) |
| 4.5 | ☐ Clear location filter | Feed returns to "anywhere" |
| 4.6 | ☐ Search with no matches | "No listings found" empty state, not a blank screen |

## 5. Listing detail

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 5.1 | ☐ Open a listing with multiple photos | Carousel swipes left/right; page counter correct |
| 5.2 | ☐ Detail shows condition, description, "looking to trade for", location | All fields render; long description scrolls; Propose Trade button stays pinned at bottom |
| 5.3 | ☐ Open your **own** listing from Browse | No Propose Trade button; Edit action available instead |
| 5.4 | ☐ Stats row (rating / trades / views) | Rating is the owner's current average; Trades is the owner's completed-trade count (goes up by 1 for both traders when a trade is completed); Views goes up by 1 each time another user opens the listing, not when the owner does |

## 6. Trade flow (two devices: A = proposer, B = recipient)

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 6.1 | ☐ A proposes a trade with 2 listed items + 1 unlisted item (photo) + a cash amount + message | Appears in A's Outgoing and B's Incoming within seconds; B gets a push notification |
| 6.2 | ☐ B taps the notification | App opens deep-linked to the trade (test with app in background AND fully killed) |
| 6.3 | ☐ B opens trade detail | Sees target item, all offered items incl. the unlisted photo, the cash amount, and A's message |
| 6.4 | ☐ B **declines** | Status → Declined on both devices; A notified; trade moves to Archive; no chat possible |
| 6.5 | ☐ B taps **Message** (there is no Accept or Counter button) | B lands in chat; A notified ("wants to talk about your offer"); status shows "In discussion" on both devices; names revealed to both |
| 6.6 | ☐ A proposes a **cash-only** offer (no items) | Submit is enabled with only an amount; B's card and detail show the amount |
| 6.7 | ☐ Open a counter offer created before counters were removed (if any exist) | Still loads; recipient sees Decline / Message |
| 6.9 | ☐ Trade tab badge | Pending-incoming count shows on the bottom-nav Trade tab and clears appropriately |
| 6.10 | ☐ Outgoing trade with no response | **Known gap:** spec calls for delete-on-outgoing; not implemented (no UI or repo method). Decide: build it or cut it from the beta scope note |

## 7. Chat & trade completion

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 7.1 | ☐ A and B exchange messages | Messages appear on both devices in real time, correct bubbles/ordering; auto-scrolls to newest |
| 7.1a | ☐ Send a photo, a video (≤ 30 s), and "Share my contact info" from the + button | Each appears on both devices; photo opens full-screen on tap; video plays on tap; contact card shows name, phone, email |
| 7.1b | ☐ Try to send a video longer than 30 s | Rejected with "Videos must be 30 seconds or shorter." |
| 7.2 | ☐ Message while recipient's app is backgrounded/killed | Push notification "Message from {name}"; tap deep-links into the chat |
| 7.3 | ☐ **Complete** the trade (from chat menu or trade detail) | Rating dialog appears; rating updates the other user's profile average; trade → Completed and moves to Archive on both devices; B notified |
| 7.4 | ☐ **Abandon** the trade | Trade → Abandoned, moves to Archive; chat input hidden on both devices |
| 7.5 | ☐ Open a completed/abandoned trade's chat | Read-only (no input); history still visible |
| 7.6 | ☐ Rate the same user from two trades | Profile average is correct (e.g. 5★ then 3★ → 4.0, count 2) |

## 8. Notifications & permissions

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 8.1 | ☐ First launch on Android 13+ | Notification permission prompt appears once |
| 8.2 | ☐ Deny the permission, then receive a trade | App still works; trade appears in-app (just no push) |
| 8.3 | ☐ Sign in on a second device with the same account, then trigger a notification | Notification arrives on the most-recent device (single-token model — verify no crash from the stale token; the Cloud Function self-heals it) |
| 8.4 | ☐ Notification arrives while app is in the foreground | Handled gracefully (banner or in-app update; no duplicate/blank notification) |

## 9. Failure & edge cases

| # | Test | Acceptance criteria |
|---|------|---------------------|
| 9.1 | ☐ Airplane mode → create a listing → save | User sees an error or pending state — **not** a silent pop-back that loses their input (currently fails; see pre-flight) |
| 9.2 | ☐ Airplane mode → send a chat message → reconnect | Message either errors visibly or sends on reconnect; no dupes |
| 9.3 | ☐ Poor network (throttled) | Spinners shown; no ANRs; images load progressively (Coil placeholders) |
| 9.4 | ☐ Propose a trade, then the target listing is deleted by its owner | Trade detail doesn't crash; degrades gracefully |
| 9.5 | ☐ Rotate the device on every screen | No state loss (form input, scroll position within reason), no crash |
| 9.6 | ☐ Process death: background the app for a while mid-flow, return | App restores to a sane state, still signed in |
| 9.7 | ☐ Rapid double-tap on Accept / submit buttons | No duplicate trades/messages created |

## 10. Release-build smoke test (do this on the actual Play internal-test build)

- ☐ Install the signed AAB from the Play internal test track (not a debug APK).
- ☐ Repeat 1.1, 1.3, 3.1, 4.1, 6.1, 6.5, 7.1, 7.3 on the Play-delivered build.
- ☐ If R8/minification gets enabled, re-run the full trade flow — Firestore model
  mapping and kotlinx-serialization are the usual proguard casualties.
- ☐ Check Play Console pre-launch report for crashes after upload.

---

## Known spec gaps to communicate to the client (so they aren't "found" as bugs)

1. **Subscription plan on Profile** — deliberately Phase 2 (per project plan); not in the data model yet.
2. **Rating on Browse cards** — spec wants user rating on the card; not rendered yet.
3. **Listing stats (views / rating / trade count)** — displayed but never updated; hide or wire up.
4. **Delete outgoing trades** — specced, not implemented.
5. **Radius options** are 5/10/25/50/100 mi (spec said 5/10/100) — arguably better; confirm with client.
6. **Condition scale** is New/LikeNew/Good/Fair/Poor vs spec's New/VeryGood/Good/Fair — confirm wording.
7. ~~App opens on the Profile tab~~ — fixed: Browse is now the start destination and first tab.
8. **Categories are car-parts specific** (Engine, Transmission, …) — confirm that's the intended market.
9. **Chat messages have no timestamps** and an empty chat is a blank screen.
