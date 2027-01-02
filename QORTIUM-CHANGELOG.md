# Qortium Change Log

This is the main human-readable record of the Qortium fork effort.
It is written for non-developers first, with the goal of making each change
easy to follow without reading code.

## What Qortium Is

Qortium is the working name for a stripped-down and cleaned-up fork of Qortal
Core.

The aim is to keep the parts that are useful as a starting foundation while
reducing inherited complexity, removing project-specific assumptions, and
making the codebase easier for other teams to understand and adapt into their
own chain.

## Early Goals

- keep the history clean and easy to read
- make each logical PR merge easy to review
- explain every meaningful change in plain language
- separate Qortium-specific direction from upstream Qortal messaging
- turn stable architectural decisions into tracked documentation over time

## How To Use This File

- update this file with every intentional Qortium PR/squash merge
- use one entry per merged PR
- make each entry title match the squash commit / PR title
- keep each entry to one combined plain-language description
- keep entries understandable to non-developers
- use this file as the public narrative of the fork, alongside the technical
  git history

## Change Entries

### Keep queued QDN downloads and relays with the same node

2027-01-01

When a node replaces an incoming connection, queued file requests and
relay replies can follow it to its new connection. Another node sharing
the same internet address no longer gets picked just because it is on
the same host. For a direct download, Core can reuse an existing connection
to the holder over IP or I2P before trying a new one. Queued requests and
relay replies stay on the type of connection originally selected.

### Hide expired invitations from group and account lists

2026-12-29

Expired invitations no longer take up space on a page or hide active ones.
Invitations without an expiry stay visible even while the node synchronizes
its clock. The node keeps the original records for checking past transactions.

### Retire the temporary Jackson scan exception

2026-12-28

Restore the security check for a Jackson warning that used to appear on a
fixed version. A fresh scan of Core's dependencies passed without exceptions.

### Update the Jackson libraries for JSON data

2026-12-28

Update the Jackson libraries together to 2.23.1 so Core uses compatible versions when reading settings and exchanging JSON data with apps.

### Refresh the reviewed Monero library and Linux native pin

2026-12-25

Move to monero-java 0.8.66 for wallet sync and checkpoint fixes. Verify the new Linux library against its own fingerprint, with the same platform restrictions and opt-in controls.

### Update dependency scanning and reporting to OSV 2.8.1

2026-12-25

Use the same scanner and reporter patch for proposed changes and scheduled checks, including fixes to package matching.

### Update CodeQL uploads to 4.39.7

2026-12-25

Keep the scheduled and pull request dependency reports on the same patched GitHub action.

### Ask before forwarding incoming connections

2026-12-27

Core now waits for your confirmation before asking a router to forward either peer port.
This includes upgrades where automatic forwarding was already selected. The choice
applies to the current settings file and the two ports you reviewed. Changing ports,
resetting the setting or turning it off requires a new confirmation. I2P-only operation
never asks for a direct port. Operators without Home can use the local admin API.

### Restore automatic router port mapping with jUPnP 4

2026-12-27

Core now starts router discovery with jUPnP 4.0.0 and uses the same Jetty and logging libraries as the rest of the app. With UPnP enabled, Core can again ask a compatible router to forward its two listening ports. When it shuts down, it only asks the router to remove mappings it successfully requested. The existing option to turn off UPnP still prevents discovery.

### Update the embedded Jetty server to 12.1.16

2026-12-27

Keep the HTTP server and WebSocket components on the same maintenance release for the Core API and gateway.

### Update JSON-java to bound numeric input during parsing

2026-12-13

Use JSON-java 20260719 so processing unusually long numbers has a limit.
This addresses the dependency warning from the full Core scan.

### chore(deps): bump github/codeql-action from 4.39.1 to 4.39.5

2026-12-13

Update the CodeQL report uploader to 4.39.5 for both scheduled and pull
request dependency scans.

### Skip unused metadata in QDN searches

2026-12-13

When a search only needs names and basic resource details, the database can
skip looking up titles, descriptions and tags. Searches that use these fields
to find matches still check them even when the results omit those details.

### chore(deps): bump io.netty:netty-bom from 4.2.18.Final to 4.2.19.Final

2026-12-13

Align the Netty networking libraries at 4.2.19.Final, including the transport
used for gRPC connections.

### Let queued QDN downloads wait without using up retries

2026-12-13

While a QDN resource is being built, a download now pauses between checks.
Only attempts to load missing data count toward the retry limit. Waiting
and retries share a one-minute budget. A load already in progress keeps its
own timeouts.

### chore(deps): bump google/osv-scanner-action from 2.7.0 to 2.7.1

2026-12-13

Use OSV Scanner 2.7.1 for both pull request and scheduled dependency checks
and the matching reports.

### chore(deps-dev): bump org.apache.maven.plugins:maven-surefire-plugin from 3.6.0 to 3.6.1

2026-12-13

Run Core’s automated tests with Maven Surefire 3.6.1. This changes how the
build runs tests without changing the installed application.

### chore(deps): bump io.github.java-diff-utils:java-diff-utils from 4.17 to 4.18

2026-12-13

Update the library Core uses to compare and patch text to 4.18. This includes
text changes stored with QDN data.

### chore(deps-dev): bump org.codehaus.mojo:versions-maven-plugin from 2.22.0 to 2.23.0

2026-12-13

Update the tool that checks for newer versions of Core’s dependencies to
2.23.0. This changes maintenance tooling only.

### chore(deps): bump com.fasterxml.jackson:jackson-bom from 2.22.3 to 2.22.4

2026-12-13

Update the Jackson libraries together to 2.22.4 so Core uses the same patch
version throughout when reading and writing JSON.

### Keep reward bundle identity tests away from epoch deadlines

2026-10-30

Run the online-account bundle tests near the middle of an epoch so real nonce
computation has time to finish even when CI starts at a ten-minute boundary.
Restore the test clock offset afterward and retain the identity migration,
signature, nonce and membership assertions without changing production timing.

### Expand Previewnet bootstrap peers with verified I2P participants

2026-10-30

Add three chain and two data I2P participants to the participant and Netcup
profiles so new nodes have more starting points beyond the existing IP seeds.
Select them from topology history and verify outbound handshakes and block
downloads with a fresh isolated node. Preserve the existing peers and operator
topology choices, and cover untouched-list upgrades alongside custom data lists.

### Prepare Core 1.8.2 release

2026-10-29

Prepare the next prerelease with the retired Regxa bootstrap defaults removed,
the reviewed dependency updates, and the verified Monero native library. Make
the offline Monero acceptance helper select the JAR for the current project
version so release checks cannot accidentally use a leftover older build.

### Update Monero JNI with verified 0.8.62 native library

2026-10-29

Update the experimental Monero wallet library and its approved Linux native hash
together for the current TLS, restore-height and wallet recovery fixes. Record
the evaluated artifact and source revisions, and check the bundled native hash
in ordinary CI so future dependency updates cannot silently break wallet loading.
Align the offline slow-read check and its documentation with the existing behavior
that retains display progress while hiding live balances during an overdue read.
Keep the existing wallet consent, send controls and supported-platform boundary.

### build(deps): bump grpc.version from 1.84.0 to 1.85.1

2026-10-29

Update the gRPC modules together to 1.85.1 for transport and deserialization fixes, preserving the existing Netty, protobuf, Guava and TLS provider pins.

### build(deps): bump jetty.version from 12.1.13 to 12.1.14

2026-10-29

Update the Jetty server, client and related modules together to 12.1.14 for the latest fixes in the current HTTP server series.

### build(deps): bump org.apache.commons:commons-lang3 from 3.20.0 to 3.21.0

2026-10-29

Update Commons Lang to 3.21.0 while preserving the existing application interfaces and other dependency versions.

### build(deps): bump github/codeql-action from 4.38.2 to 4.39.1

2026-10-29

Update the CodeQL report uploader to 4.39.1 in both vulnerability scan workflows. This maintains build reporting without changing Core runtime behavior.

### build(deps): bump google/osv-scanner-action from 2.6.0 to 2.7.0

2026-10-29

Update the vulnerability scanner and its report generator together to version 2.7.0 in both pull-request and scheduled scans.

### build(deps): bump com.google.guava:guava from 33.7.1-jre to 33.7.2-jre

2026-10-29

Update Guava to 33.7.2-jre to avoid excessive memory allocation when reading certain serialized collections. Keep the rest of the dependency set unchanged.

### Retire the removed Regxa Previewnet seed

2026-10-29

Remove the deleted Regxa VPS from shipped chain and data bootstrap lists, retire its seed profile and launcher flags, and stop packaging it. Existing customized peer lists remain operator-owned; untouched defaults follow the updated profiles. Netcup and the other configured peers remain available, while historical release fixtures retain the old values for upgrade coverage.

### Retain wallet scan timing across page reloads

Keep a bounded history of backend scan observations for ARRR and XMR so Wallet can recover a rough estimate after reloading. Cached reads do not create observations or extend native deadlines. The history is display-only, belongs to the current wallet and work range, and is cleared on owner, recovery, Stop and fatal failure boundaries.

### Preserve last observed wallet data during slow reads

Keep owner-fenced, timestamped display data and scan counts through recoverable XMR read delays while live balances and send readiness remain unavailable. Clear display on wallet changes and Stop; no native getters or watchdog extensions are added.

### Document wallet read phases and queued-stop behavior

The shared wallet API documents optional cached read diagnostics, their distinction from spending readiness, and why an accepted Stop can wait for an existing scan before closing. This keeps future coin adapters and client messages consistent without changing transport or custody permissions.

### Finish queued Monero stops without timing out behind scans

Stopping a wallet immediately revokes its active authority and waits for any current native scan to finish on the same worker. The close deadline begins when that queued close actually starts, preventing a slow scan from needlessly requiring a Core restart. Native-close, account-switch, send and journal failure protections remain in place.

### Distinguish ongoing wallet reads from scheduled retries

Wallet status reports cached, coin-neutral read phases and separates a slow operation still running from a scheduled retry. Display diagnostics remain account-scoped and cannot enable spending or change native deadlines.

### Add shared wallet scan-start policies for ARRR and XMR

Wallet initialization can explicitly resume saved progress, restore from a chosen historical block, or start a never-funded address at the current chain tip. Core saves the chosen height before native creation and reuses it on retries and reopening; existing wallets and unresolved sends retain their checkpoints and safety rules. Monero chain preparation is reported separately without extending read deadlines or enabling spending. Wire serialization checks cover the advertised scan protocol and modes.

### Fail over Monero wallet reads across configured servers

Monero wallets can use an operator-configured server pool while keeping the same local wallet and scan checkpoint. Core keeps a working provider selected, backs off failed reads, tries eligible alternatives on its existing wallet worker, and exposes cached server health through the shared wallet API. Stop and account changes retain their ownership rules, and queued sends recheck read availability before native work; no send is retried automatically.

### Add a versioned generic custody wallet API

- Register common wallet operation routes for ARRR and XMR, with authenticated loopback-only protocol discovery and a shared session header. Existing native resources keep their strict body parsing, ownership, scan and spending rules.
- Preserve exact native response types and amounts, reject unsupported operations before consuming bodies, and retain existing coin endpoints for compatibility. Bitcoiny continues using its existing shared registered-coin API.


### Recover Monero wallet reads after temporary daemon delays

A scan read that goes 90 seconds without forward progress now hides its balances and reports temporary unavailability while the same native worker finishes. A complete successful read for the current account restores availability without requiring a Core restart. Callbacks alone cannot restore wallet data, and opening, closing, send, native-linkage and journal failures keep their strict safety rules. Fixed read-phase labels and timing help diagnose which part of a read stalled without logging wallet data.

### Keep advancing Monero scans alive and record safe worker failure reasons

Monero scans now time out after 90 seconds without validated forward progress instead of 90 seconds of total scan time. Duplicate, backward, invalid and old-session callbacks cannot extend the timeout; opening, closing and send operations retain fixed deadlines. Core records the first worker failure category, operation phase and timing without wallet identifiers or native exception text, so a restart-required incident can be diagnosed before recovery. Financial snapshots still expire independently.


### Report Monero scan progress independently of wallet snapshots

- Keep reporting owner-scoped block progress while a native scan batch is still running, so Home and Wallet can estimate syncing time without mistaking old balances for fresh ones. Account switches, worker deadlines and late callbacks retain their existing safety boundaries.

### Clarify current Monero send implementation and opt-in settings

- Update the wallet guide and send design overview to distinguish the implemented opt-in API from earlier design milestones and the installed read-only deployment.

### Gate Monero sending and cancel queued preparation durably

- Keep experimental sending disabled unless `moneroWalletSendEnabled` is explicitly enabled. Advertise the send protocol and native fee policy to compatible Home clients.
- Record cancellation before queued preparation is admitted, so a lost response cannot strand recovery or allow cancelled work to start. Accepted relays remain non-cancellable.

### Add owner-scoped Monero send API contracts

Add authenticated local prepare, exact-quote commit, cancellation and recovery endpoints around the encrypted Monero send journal. Strict requests and redacted replies keep native signing material private; bounded waits distinguish queued work from durable operations without authorizing retries. Home and Wallet still advertise sending as unavailable pending their separate approval flow and end-to-end testing.


### Integrate Monero send journal with serialized native custody

Connect the internal Monero send protocol to the same native worker used for
wallet reads. Preparation stores one exact transaction and dynamic fee before
approval; relay uses that artifact once, and uncertain results recover through
normal sync and exact transaction lookup. Durable wallet/journal pairing and
a retained process lock prevent missing recovery records or delayed native
shutdown from silently reopening spending. Offline synthetic tests cover
recipient receipt, lost responses and process crashes. App-accessible sending
remains disabled while authenticated APIs and Home/Wallet approval are built.

### Add encrypted Monero send journal and recovery state machine

Add the internal foundation for recording a Monero send before any native work
can begin. Encrypted wallet records retain uncertain outcomes across restarts,
prevent duplicate admission and keep cancellation from releasing a running
operation. Confirmation and rollback checks protect later spends. Failure and
process-crash tests exercise recovery without funds; native sending and the
user-facing send interface remain disabled pending integration and acceptance.

### Document Monero send preparation and durable recovery

Define the next experimental Monero send stages around an exact native fee
quote, explicit approval and one stored transaction. The design requires an
encrypted per-wallet operation record, blocks another spend while its outcome
is unknown, and separates read-only recovery from broadcasting. Sending stays
disabled while journal, lifecycle, interface and platform acceptance are built.

### Add opt-in Monero wallet reads with account-bound native custody

Add a default-off, local-only Monero wallet adapter with pinned native code,
separate encrypted wallet checkpoints and account-session checks. The first
stage exposes receive addresses, sync progress, balances and recent history
without enabling sending. It preserves uppercase XMR seed mixing with the
correct Monero scalar derivation, keeps native wallet metadata out of Core logs,
and validates behavior against public fixtures and an offline test chain.
Home and Wallet integration, other native platforms and production enablement
remain separate stages.

### release: prepare core 1.8.1

Prepare Core 1.8.1 with durable ARRR sends and wallet-scoped recovery, Stashi 1.2.5, clearer wallet ownership and sync status, and the accumulated network and dependency fixes since 1.8.0.

This release also includes previously merged fixes that were missing from the change log:

- Refresh rotated Electrum TLS pins to restore DigiByte connections, retain reachable servers, and provide TLS LBRY endpoints (#326).
- Serialize spend-context previous transactions as a plain JSON object so clients can prepare DOGE and DGB sends correctly (#327).
- Report structured ARRR sync progress, distinguish verified spendable funds from total balance, and reject reads belonging to another active wallet (#328).
- Keep BouncyCastle at 1.85 after the 1.86 BCJSSE regression, preserve gateway/lightwalletd TLS negotiation, and guard startup against thread failures (#329).
- Dismiss the startup splash on the Swing event thread with a bounded fallback, identify the pinned Pirate bundle in provenance errors, and accept supported P2WSH recipients (#334).

Both chain configuration files remain byte-identical to 1.8.0; this release introduces no chain reset or consensus activation change.

### Verify unknown spendable balance keeps sends blocked

- Preserve the total-balance display regression while asserting that missing spendable balance prevents sending.

### Add durable ARRR sends with wallet-scoped recovery

ARRR protocol v2 records each payment before execution, returns an operation to track, and recovers lost replies without sending again. Unknown outcomes block that wallet's sends and trade funding; other wallets remain usable once the native worker is healthy. Fixed 0.0001 ARRR fees, selected-key-group funds checks, network pinning, strict inputs and interrupt-safe transaction-ID persistence protect the custody boundary. No send is replayed after restart.


### 2026-09-29 - fix(arrr): preserve uncertain send outcomes and reject malformed memo bytes

A native send error or late reply can follow a successful broadcast. Treat every
reply without a valid transaction ID and every caller failure after send starts
as outcome unknown, with no automatic retry. Preserve total balance reads when
spendable funds are unknown while still refusing verified reads and sends.
Reject malformed UTF-8 instead of silently changing memo text. Exercise the
production JSON provider configuration and isolated native lanes, including a
deterministic timeout followed by a late successful native response.

### 2026-09-28 - feat(arrr): validated JSON send contract with typed errors (send protocol v1)

Turns the Pirate Chain (ARRR) send endpoint into a documented JSON contract
that checks everything before touching the wallet and reports one clear,
stable reason for each refusal. The request now carries the amount as exact
decimal text (at most eight decimals; exponents, rounding, zero and amounts
above the ARRR supply are refused instead of being silently rounded or
wrapped), a required client idempotency key, and an optional memo that is
checked for size and malformed text but never trimmed or truncated. Only
canonical lowercase Sapling recipients are accepted; Ironwood, unified and
transparent addresses are refused with a distinct reason. The old per-byte fee
field is rejected outright because the fee has always been fixed; the fixed
fee, protocol version and limits are published by a new read-only
`/crosschain/arrr/sendcontract` endpoint. The request body is read by a strict
reader that refuses arrays, nested values, duplicate or unknown fields and
keeps a numeric amount exactly as written, so a malformed body can no longer
be quietly turned into a plausible amount or a shortened memo. Inside the
wallet lane the native wallet first confirms the recipient is a real Sapling
address (a well-formed encoding is not enough), then the send is refused
unless the wallet's verified (spendable) balance is known and covers the
amount plus fee, so the native wallet is never asked to spend funds Core
cannot see; a Unified balance reply without a spendable figure now reports
"not ready" rather than a generic failure. A disabled wallet or a legacy
(non-Unified) backend returns a typed error instead of crashing, and native
failure text is reduced to a stable reason so the recipient, memo and key
never appear in responses or logs. When the native send has started and Core
cannot prove it did not go out (a timeout, a crash, or a reply with no
transaction id), the response says so explicitly and tells the client not to
retry until the wallet history has been checked, because this version does
not yet deduplicate retries. Adds API error codes 1205 (wallet not ready), 1206, 1207 and 1208
(reserved for the upcoming durable send operations) with messages in every
language. Also tightens the general ARRR address check used by the trade
paths to the same canonical lowercase Sapling rule, so uppercase or
Bech32m-encoded addresses that no wallet produces are no longer treated as
valid. The send itself is still synchronous (HTTP 200 with the transaction
id); the durable operation journal and readiness changes follow in later
pull requests.

### 2026-09-29 - chore(arrr): pin the official Stashi v1.2.5 native bundle

Updates the Pirate native wallet to the signed upstream Stashi 1.2.5 bundle,
including transport-selection race fixes and the Windows Tor time-limit fix.
Pins its version-specific QDN publication consistently in Core and the
participant profile. Known 1.2.4, 1.2.3 and 1.2.1 pins migrate forward; custom
operator and local test pins are preserved. Both seed profiles retain all four
publications, with no deletion or early retirement and with ARRR still disabled
on seeds. The Linux native contract passed 27 checks; disposable encrypted
wallets created by both 1.2.4 and 1.2.1 preserved identity, keys, balance and
history through upgrade and reopen. This update does not enable ARRR sending.

### 2026-09-28 - fix(arrr): serve the new owner a loading status during a wallet switch

Fixes a false "busy with another ARRR wallet" error that appeared right after a
successful wallet switch. When Home activated wallet B in place of wallet A,
Core flipped ownership to B immediately, but the cached sync status it serves
while the native wallet lane is busy still belonged to A (or to nothing) until
B's first background synchronization pass finished. Because that first pass is
exactly what keeps the lane busy, B's own status reads during that window were
refused with the cross-wallet busy signal, which Home shows as an error even
though the switch had worked. Core now binds the status cache to the newly
selected wallet the moment ownership flips, using a plain "Opening wallet..."
loading placeholder that carries only the wallet identity (no balances,
heights, or errors, and it is always reported as stale, so it can never pass
for a synchronized wallet). The owner therefore sees a loading state until the
first real observation replaces it. The safety rules are unchanged: a request
for a different wallet still never receives another wallet's cached status and
still gets the structured busy signal, and non-owners are still refused.
The status served while the controller is stopping now applies that same
ownership binding too: it is only served from the cache to the wallet the
cache belongs to (flagged stale), and anyone else receives a plain "stopping"
status with no wallet data. Transient internal wallets used by redeem/refund
do not seed the cache.

### 2026-09-27 - chore(arrr): pin the official Stashi v1.2.4 native bundle

Updates the Pirate native wallet artifact from the interim Stashi 1.2.3 pin to
the bundle published with Stashi 1.2.4, whose release tag and artifact
filename match again. This release carries the partial-history fix Qortium
contributed upstream (a bounded history recovery budget, validated outgoing
accounting, and the opt-in partial-history method Core already calls), plus
wallet storage changes for imported-key birthdays and Ironwood identity that
require the disposable old-wallet upgrade and reopen check. Publishes the
verified bundle to Previewnet under its own version identifier and pins the
new transaction in Core, the participant profile, the settings-merge
migration rule (so nodes still carrying the 1.2.1 or 1.2.3 pin move forward
on their next merge), the seed retention lists, and the release ledger. The
1.2.3 publication never shipped in a stable Core release and is recorded as
an interim pin that still follows the normal retention window (at least 30
days after the replacement stable release and an explicit support end); the 1.2.1 publication
stays retained for released Core 1.8.0. Core defaults remain disabled; the
participant profile retains its existing enablement.

### Preserve known ARRR receipts when address metadata is missing

2026-09-22

Keep the known value of a received note even when its displayed address is unavailable. Missing recipient text no longer turns a proven incoming amount into an unknown total or suppresses a separately labeled estimate.

### Integrate ARRR ownership controls with partial history

2026-09-22

Combine the previously tested explicit account ownership and recovery changes with partial history so the integrated build preserves stop/start and account switching while displaying incomplete transactions.

### Keep incomplete ARRR history visible without guessing amounts

2026-09-22

Use the native wallet's explicit partial-history response when available, keeping pending and restored transactions visible even when their totals are unknown. Preserve unknown amounts and separately labeled estimates through the API, and count a transaction's fee once regardless of recipient count. Older native wallets retain their existing history method; other native errors do not trigger a second request. This requires compatible Home and Wallet adapters to display incomplete amounts, and a native build with the partial-history method for the new behavior.

### Serialize ARRR session discovery as a JSON model

- Return an explicit JSON model for the ARRR session capability probe. The generic map had no registered HTTP writer and returned 500, preventing Home from discovering explicit account controls. Add a provider-level serialization regression test.

### Keep ARRR account ownership and native recovery explicit

2026-09-22

ARRR now has one explicitly selected custody account per Core process. Opening another account or polling its address, balance, history or status cannot cancel the current scan or select a different wallet. A protected wallet-session API separates passive observation from explicit activation, with a revision check so an old confirmation cannot replace a newer choice. Controller stop/start retains account ownership and previously verified receive addresses; a full Core restart requires selection again. Existing explicit redeem/refund work remains transient, and known-new initialization participates in the ownership revision checks. A failed save blocks explicit replacement.

Native work that times out before it starts is now treated as queue contention and retried by the controller, instead of forcing shutdown and a Core restart. Cancelled queued work releases its queue slot immediately. An operation that actually starts and then times out still makes the native lane unavailable until restart.


### 2026-09-14 - feat(arrr): let an interrupted verified key import be retried after restart

A verified Pirate spending-key import that was interrupted (Core stopped,
recovery cancelled or still pending) can now be retried with the exact same
request and receive the native wallet's own "already imported / still
pending" verdict instead of being blocked by the synchronized-wallet gate. The
wallet remembers which light server it last synchronized against, so a
restarted node that reselects that server can finish the pending recovery
without first replaying a full synchronization; a different or merely
selected server still requires a fresh synchronization. A first import still
needs a fully synchronized wallet, and balance, history and send stay blocked
until the recovery replay completes. Adds recovery-barrier tests, storage
round-trip tests, and an acceptance-only pipe plus script that push an
encrypted legacy Qortal v8 wallet through a disposable packaged Core's
loopback import endpoint (secret material stays in memory; receipts are
redacted).

### 2026-09-12 - fix(qdn): retain supported Pirate wallet publications

Publishes the reviewed Stashi 1.2.3 bundle under an immutable version-specific
identifier and updates its Core pin. Adds explicit signature retention so
superseding a QDN resource cannot evict a supported wallet dependency. Seed
profiles retain the new publication and the v1.2.1 signature shipped in Core
1.8.0. Documents a two-version target with an upgrade window and explicit
support retirement before deleting older publications. The generic resource
is preserved because released participant profiles use it; no node deployment
or DELETE transaction is included.

### 2026-09-12 - test(arrr): isolate the native upgrade acceptance environment

Runs the disposable release-upgrade check with only its required environment
and temporary paths, so unrelated wallet, transport, or Java settings cannot
influence the old-wallet creation and new-library reopen checks.

### 2026-09-12 - chore(arrr): prepare the official Stashi v1.2.3 native bundle

Updates the Pirate native wallet artifact from official 1.2.1 to the bundle
published with Stashi 1.2.3, which retains its 1.2.2 filename. The shared
backend improves database migration safety and wallet storage handling.
Adds a disposable old-wallet upgrade and reopen check and corrects the
freshness tool to use verified official release bytes. Publishes the reviewed
bundle to Previewnet, verifies the exact transaction payload and all eight
files on Regxa and Netcup, and pins its confirmed signature in Core and the
Previewnet profile. Core defaults remain disabled; the participant profile
retains its existing enablement.


### 2026-09-07 - fix(test): make the chat wrong-nonce signature check deterministic

Fixes a rare failure in the chat service test that proves a correctly signed
message with the wrong proof-of-work nonce is rejected. The test signed a
message at the current time and left the helper's zero nonce in place, so about
one run in 256 the zero nonce happened to satisfy the difficulty-8 proof of
work and the rejection it was asserting did not happen. It now swaps in the
smallest nonce that provably fails the proof of work for that exact message,
which the signature does not cover, so the outcome no longer depends on the
clock. No production code changes.

### 2026-09-06 - chore(arrr): move the pinned Pirate Unified bundle to official v1.2.1

Moves the Pirate Unified native wallet bundle Core pins from Pirate Network's
official `v1.2.0` release to their official `v1.2.1` release. Between the two
releases upstream renamed its repository from `Pirate-Unified-Light-Wallet` to
`Stashi-Wallet`; the pinned download URL and the freshness watcher now use the
new path (the old one still redirects), and the release is signed with the same
key as before. Only the provenance changes: the release tag, asset filename,
download URL, byte size, and SHA-256.

The upgrade was checked against Core's side of the interface before it was
taken. The JNI crate Core loads is untouched between the two releases. The
wallet beneath it gains a durable sync-interruption latch, so after a failed
synchronization it reports not spendable until an anchor is revalidated; Core
reads only the boolean spendability fields, so its gate becomes stricter, not
looser. The wallet also records its known chain tip only from a
server-validated snapshot; Core's known-new initialization takes its height
from Core's own light client, so it is unaffected. No Core code needed to
change alongside the pin.

The `v1.2.1` release ZIP and its checksum manifest were verified against the
published signing key before use, the archive was rechecked against the signed
checksum, and the acceptance harness was rerun against the new artifact with
the real native library on this host. The reviewed-payload table in the
acceptance document, which had not been refreshed for `v1.2.0`, now lists the
`v1.2.1` entries. The bundle was then republished to Qortium Previewnet as the
same stable `ARBITRARY_DATA/QortiumHomeTest/pirate-unified-wallet` resource,
byte-verified on the publishing seed, independently retrieved on a second
seed, and its transaction signature pinned here as the default bundle source.
Unified and ARRR remain disabled by default; carrying the new pin does not
load native code, start a wallet, or move funds.

### 2026-09-05 - feat(qdn): let domain-mapped hosts front apps and link back to the gateway

Core's domain map lets a node operator serve a QDN resource at the root of a
real domain name, such as showing a published site at `example.com` instead
of at a long gateway path. Until now it could only serve websites by name.
Each entry may now also name a service (for example `APP`) and an
identifier, so a vanity domain can front an app or any other renderable
resource; entries are checked when settings load, so a typo fails at startup
rather than as a mysterious 404 on the live host.

A domain-mapped host renders exactly one resource at its root, so it has no
way to show other QDN content on its own. A new optional setting,
`domainMapGatewayUrl`, names the operator's public gateway (for example
`https://qdn.qortium.app`); pages served through the domain map use it for
links, images and media that point at other resources, and the page's
content-security policy allows images, media and frames from that one
origin only. Scripts and data fetches stay same-origin. Domain-mapped pages
also get the same read-only "interactive features need Home" handler the
gateway already injects.

Nothing changes for nodes without domain-map entries, for the gateway, or for
Home's render path.

### 2026-09-04 - feat(qdn): expose authenticated publish artifacts for pre-signature verification

Adds an API-key-protected, content-addressed download for the encrypted data
and metadata that Core stages while building an unsigned authenticated QDN
publish. This lets Home use the larger authenticated publish limit on a node
the user administers without giving up its rule that the exact packaged bytes
must be verified before a transaction is signed. The existing keyless public
artifact endpoint remains registry-gated and unchanged; knowing a hash still
does not make a private builder artifact publicly downloadable.

### 2026-09-03 - fix(test): stop a missing settings file from poisoning the whole test run

Fixes a test failure that only appeared on some machines. Depending on the
order the test classes happened to run in, a single test could bring down
roughly 470 unrelated tests with it, so the same code passed on one run and
failed badly on the next.

The cause was that two crosschain classes read a value out of the settings
file at the moment the class itself was first loaded, rather than when the
value was actually needed. If the very first test to touch them had not yet
loaded a settings file, that load failed permanently -- Java never retries a
failed class load -- and every later test that needed foreign-blockchain code
in the same run failed too, with errors that pointed nowhere near the real
problem.

Both classes now read their setting on first use instead of at load time. When
settings are present, which is every normal run of the node, nothing changes:
the same values are read, once, and kept. The test that first triggered it now
loads the standard test settings up front like its sibling tests already did,
and the test runner has been told to run classes in a fixed alphabetical order
so that a result on one machine can be reproduced on another. The ordering is
a diagnostic aid only; the actual fix is the deferred settings read.

### 2026-09-03 - chore(arrr): move the pinned Pirate Unified bundle to official v1.2.0

Moves the Pirate Unified native wallet bundle Core pins from Pirate Network's
official `v1.1.9` release to their official `v1.2.0` release, which upstream
publishes under the new "Stashi Wallet" product name from the same repository
and signs with the same release key. Only the provenance changes: the release
tag, asset filename, download URL, byte size, SHA-256, and the immutable
Qortium Previewnet transaction that carries the reviewed bundle.

The upgrade was checked against Core's side of the interface before it was
taken. Every native symbol Core loads, every request Core sends, and every
response field Core reads is unchanged between the two releases, and the
wallet's own storage migrations only add to what is already there. What
`v1.2.0` adds -- per-wallet signing envelopes and broadcasts, an explicit
statement of what a wallet may currently spend, a witness repair fix, and
keeping the Sapling parameters in memory -- is either invisible to Core or
opt-in, so no Core code needed to change alongside the pin.

The `v1.2.0` release ZIP and its checksum manifest were verified against
Pirate Unified's published signing key before use, the archive was rechecked
against the signed checksum, and the same offline acceptance harness that
accepted `v1.1.9` was rerun against the new artifact, including the real
native library on this host. The bundle was then republished to Qortium
Previewnet as the same stable `ARBITRARY_DATA/QortiumHomeTest/pirate-unified-wallet`
resource, independently retrieved and byte-compared on a second seed, and its
transaction signature pinned here. Unified and ARRR remain disabled by
default; carrying the new pin does not load native code, start a wallet, or
move funds.

### 2026-09-02 - ci(arrr): add Pirate Unified wallet bundle freshness watcher

Adds a scheduled, informational-only GitHub Actions job that compares the
Pirate Unified wallet bundle Core has pinned against the latest release from
upstream PirateNetwork and from our QortiumDev fork, and opens or updates a
single tracking issue when upstream has moved past what is pinned. It runs
weekly (and on manual dispatch) only -- never on pull requests, never as part
of a build, and it never affects users. An `acknowledgedUpstreamVersion` file
lets maintainers deliberately defer a known upstream gap, mirroring the
pattern Home already uses for i2pd release freshness. Tooling-only change; no
production code, no repin of the bundle itself.

### 2026-09-02 - feat(crosschain): speak Electrum protocols 1.4 through 1.7

Fixed authenticated wallet reads that were failing with API error 1201 for Digibyte, Namecoin and Firo while Litecoin kept working, and taught Core the newer Electrum protocols rather than avoiding them.

The cause was that Core told every server it could speak protocol versions 1.2 through 2.0 while only implementing the calls from 1.4. Servers running the new ElectrumX 2.0 release took Core at its word and selected protocol 1.7, and at that version the `blockchain.scripthash.*` calls Core depends on no longer exist, so every wallet read against those servers came back as an unknown method. Core now negotiates 1.4 through 1.7, the range it genuinely implements, and speaks whichever of those a server picks: it remembers the version each connection settled on and chooses the matching calls for the life of that connection. At 1.7 that means the new `blockchain.scriptpubkey.*` calls, which take the payment script itself instead of a hash of it and wrap their answers in an object; Core converts those answers back into the same internal form the older calls produce, so nothing downstream can tell the difference. Protocol 1.6 changes are handled too: it removed the relay-fee call and started returning block headers as a list instead of one long concatenated string. That last one turned out to matter widely — of the 466 servers Core ships with, 320 top out at 1.6, and reading their headers with the old expectation would have failed. Protocol versions are also now compared digit group by digit group rather than as decimal numbers, so a server offering 1.10 or 1.20 is correctly seen as newer than 1.7 rather than being mistaken for 1.1 or 1.2 and wrongly accepted. The background foreign-payment notification service follows the same rules, including the detail that the 1.7 rename of the subscription call did not rename what its notifications carry.

This was verified against live servers, one per protocol generation: Digibyte and Namecoin at 1.7, Firo at 1.6, Litecoin at 1.4.2. Asking the same server for the same payment script's history twice — once forced to 1.4 and once at 1.7 — returns identical results. An opt-in acceptance test performs those checks on demand.

Separately, the bundled Electrum server list was regenerated. Firo's three servers had rotated their TLS certificates since the list was last built in July, so Core was rejecting them outright as untrusted; their pins are now current and were re-verified against the live certificates. The refresh tool can now re-pin a server whose certificate has rotated, which previously was impossible — a rotation silently dropped the server from the regenerated list, and that is how Firo, Komodo, Verus, Zcash, Verge and Peercoin lost all of their default servers on an intermediate run. Because accepting a changed pin is a fresh trust decision rather than routine maintenance, it only happens when the operator asks for it with `--accept-rotated-pins`; without the flag a rotated server is still reported and dropped, and when the flag is used every accepted rotation is written to an audit manifest recording the old and new fingerprint and when it was seen. A running node's behaviour is unchanged: it still refuses outright to connect to a server whose certificate does not match its pin.

The observable effect is that Digibyte, Namecoin and Firo wallet reads work again, and against far more servers than before. The shipped list carries 466 endpoints, up from 459: 105 kept their address but presented a new certificate and were re-pinned, 26 were added and 19 were dropped for failing verification. Two of the dropped ones are Ravencoin's `rvn-dashboard.com` and `rvn4lyfe.com`, which now refuse connections outright, taking Ravencoin from five servers to three. LBC keeps its single plaintext TCP seed, restored by hand because the refresh tool cannot verify plaintext servers, and it remains gated behind the existing opt-in setting.

### 2026-09-01 - feat(wallet): add keyless foreign spend context

Adds an authenticated watch-only contract for BTC, LTC, DOGE, DGB, RVN, DASH,
NMC, and FIRO so a trusted client can construct a transaction without sending
an extended private key to Core. The request accepts only a root extended
public key and the expected active chain identity. Discovery is confirmed-only
and bounded; each returned path, outpoint, value, and script is tied to a
deduplicated raw funding transaction whose transaction ID and referenced output
Core independently verifies. Raw transaction sizes are bounded per item and in
aggregate. The route is not in public-node policy, and this change does not add
a raw-broadcast route or expose foreign sending to QDN apps.

### 2026-08-31 - test(arrr): add inspect-only legacy wallet acceptance

Adds an explicitly opt-in Linux x86_64 acceptance tool for examining copied,
unfunded Pirate Lite/Qortal serialization-v8 wallets without importing keys or
starting Core. The exact reviewed legacy library must recover the wallet-wide
birthday and one nonempty Sapling spending-key candidate associated with the
source-reviewed v8 default row from two encrypted fixtures and one unencrypted
fixture; a wrong password must fail closed. Inputs and fixture hashes are
pinned and snapshotted, passwords travel only through inherited descriptors,
source files stay byte-identical, native access is confined to a loopback-only
fixture, and process outputs and raw evidence files are secret-scanned and
deleted before a redacted receipt is retained. Core's later verified-import
boundary remains responsible for authoritative address ownership, index, and
spendability checks.

### 2026-08-31 - test(arrr): add packaged real-v8 migration acceptance

Adds an explicitly opt-in Linux x86_64 acceptance runner for one protected,
encrypted, unfunded Qortal-format Pirate wallet. Three separately packaged Core
processes must decode the real serialization-v8 file with the reviewed legacy
library, migrate the same one-way identity through the authenticated Unified
v1.1.9 QDN bundle, reopen it as ready, preserve the source and disposable legacy
copies, avoid transaction RPCs and network egress, and shut down cleanly. Secret-
capable runtime evidence is scanned and deleted; only a sanitized receipt is
retained. This gate does not make arbitrary wallet import a supported interface.

### 2026-08-30 - fix(preview): preserve wallet state across managed updates

Keeps Previewnet wallet registries under the persistent runtime directory
instead of the replaceable application install tree. The Unix and Windows
launchers share one migration implementation: it recognizes only the former
default wallet location, checks the complete source and destination for
conflicts, copies and byte-verifies every wallet file before changing the
setting, and then removes redundant legacy copies. Existing custom wallet paths
remain untouched, conflicting files stop startup without choosing a winner, and
the Previewnet reset command deliberately retains wallet registries.

### 2026-08-30 - feat(arrr): initialize confirmed-new wallets at the current tip

Adds an authenticated, loopback-only Pirate wallet initialization operation for
the one case where the caller can explicitly confirm that an account-derived
wallet is new and has no historical receipts. Core selects a validated
lightwalletd tip, writes that exact birthday and policy to the wallet's isolated
namespace before native storage is created, and reuses the retained height on
retries and restarts instead of sampling a later tip. The operation fails closed
for existing native namespaces, legacy wallet caches, corrupt state, missing
validated heights, and any mode other than `NEW_AT_CURRENT_TIP`. Ordinary wallet
access remains unchanged and continues to use the conservative configured
birthday so restoring an account on another computer cannot silently hide older
funds.
The same change closes a controller-recovery gap found by packaged testing: if
the native library remains loaded across a wallet-only stop and start, the
replacement controller now explicitly re-arms its background sync loop instead
of leaving the reopened wallet stuck at `Initializing wallet...`.

### 2026-08-30 - feat(arrr): stop wallet scans without stopping Core

Adds an authenticated Pirate wallet stop operation so a long initial or restore
scan can be paused without taking down Core networking, synchronization, or
minting. Stopping first disables new wallet access, cooperatively cancels the
Unified native scan, preserves its persistent registry for a later resume, and
then joins the wallet controller. A failed native cancellation now fails closed
and requires a Core restart instead of silently creating another controller on
top of a scan that may still be running. Repeating the stop while already idle
is safe, and the existing start operation creates a fresh controller when the
operator is ready to resume.
On restart, Core also reissues the native library's idempotent sync request for
an incomplete persistent wallet. This distinguishes restored progress metadata
from a live native task and lets an interrupted scan actually continue.

### 2026-08-30 - feat(arrr): enable Pirate Unified for Previewnet 1.8.0

Enables ARRR through Pirate Unified v1.1.9 in the normal Previewnet participant
profile while keeping both managed seed profiles wallet-disabled. Fresh
participants use the independently verified immutable QDN bundle immediately,
and managed upgrades follow the new default when their wallet map was untouched.
An older profile without a template snapshot advances only when ARRR is the sole
wallet-default change; any other operator wallet customization remains intact.
The Core application version advances to 1.8.0, with release-candidate status
carried by the release tag rather than the application version.

### 2026-08-30 - chore(arrr): pin the published Pirate Unified QDN bundle

Pins the independently verified Qortium Previewnet publication of Pirate
Unified v1.1.9 as Core's default immutable bundle source. Both managed seeds
reconstructed all 693 chunks and matched every file to the reviewed official
artifact before the signature was accepted. The Unified implementation and
ARRR wallet remain disabled by default; carrying the verified pin alone does
not load native code or start a wallet.

### 2026-08-30 - fix(i2p): bound cold-start connections and refill the chain floor

Prevents an I2P cold start from launching an unbounded number of simultaneous
destination lookups, and keeps automatic chain recovery moving when only one
peer survives. Each network layer now caps its in-flight I2P connection
attempts at four while still allowing direct candidates, and a chain node below
its configured peer floor retries one backed-off destination per minute rather
than waiting the full 15-minute I2P backoff. Recovery first tries configured
peers, then destinations that have connected successfully before, without
weakening the normal backoff once the chain floor is restored.

### 2026-08-30 - fix(build): prevent stale Previewnet release packages

Prevents an older Previewnet release ZIP from surviving a successful Maven
build with a fresh timestamp. Maven now removes any existing tester ZIP before
building, and the explicit release packager verifies that its inner jar exactly
matches the current build, embeds the current full source commit, and carries
the current chain configuration from a clean checkout. A disagreement or dirty
source tree removes the ZIP and stops the release workflow instead of leaving a
misleading deployment artifact.

### 2026-08-29 - fix(api): honor segment wildcards in public routes

Makes configured public routes with a wildcard in the middle work as intended,
including the read-only cross-chain routes used by gateway apps. A middle
wildcard matches exactly one non-empty path segment, so the intended blockchain
name is accepted without exposing deeper, missing, or unrelated endpoints. The
existing terminal wildcard behavior remains unchanged for recursive route
families such as public QDN reads.

### 2026-08-29 - feat(gateway): add passive cross-chain reads

Adds four public, read-only cross-chain app capabilities to the Core gateway:
node-supported blockchain discovery, configured server information, foreign
fees, and server connection history. Coin values use Home's strict app-facing
allowlist, fee values keep Home's existing units and round-up behavior, and all
requests remain same-origin GETs. Discovery reports Core's actual metadata
without inventing a QORT entry or claiming Home wallet capabilities. The
expanded gateway contract is advertised as version 1.2.0, route revision v3.

### 2026-08-29 - feat(gateway): add asset and identity reads

Adds four public, read-only app capabilities to the Core gateway: asset
information, asset balances, asset transfers, and batched account identity
resolution. Requests receive the same strict asset and address validation used
by Home, identity batches are de-duplicated and capped at 500 addresses, and no
more than eight address lookups run at once. Avatar results are same-origin
legacy hints rather than downloaded images. The expanded gateway contract is
advertised as version 1.1.0, route revision v2.

### 2026-08-29 - fix(crosschain): keep server-info reads passive

Stops the foreign-chain server-information endpoint from starting network
probes and connection management simply to choose a current server. It now
reports the provider's existing cached state honestly, including the normal
case where no current server has been selected yet, so a public read cannot
turn into a multi-minute scan of hundreds of remote servers.

### 2026-08-29 - chore(arrr): pin the official Pirate Unified v1.1.9 wallet

Replaces the temporary Qortium-built Pirate wallet artifact with Pirate
Network's official v1.1.9 release, preserving exact source, archive, signature,
and per-file provenance. The release contains the cancelled-sync recovery fix
and replaces the address ownership scan that could stall Core after importing
another key group's history. Acceptance follows v1.1.9's clarified contract:
the 32-bit address index is legacy display metadata, while ownership uses the
directly recovered full 88-bit diversifier cursor. The real-native recovery gate now proves both
affected Core identity paths: recording a validated sync and initializing a
new wallet object over the recovered persistent registry, with the recovered
balance retained and the namespace promoted to ready. Unified remains
default-off; this change does not publish the bundle to QDN or deploy it.

### 2026-08-28 - fix(qdn): restrict developer proxy WebSockets to loopback

Removes the developer proxy's broad permission to open a WebSocket to any
host. Local app development can still use hot reload and Core
WebSocket APIs through exact loopback origins on the configured development
server and API ports through `127.0.0.1` and `localhost`. IPv6-backed local
servers remain usable through the `localhost` hostname because CSP does not
portably match literal IPv6 addresses. The proxy remains disabled by default
and retains its existing local-only access checks.

### 2026-08-28 - feat(core): diagnose live blockchain lock stalls

Adds live diagnostics for unusually long blockchain-lock holds instead of only
reporting after the node becomes responsive again. If block minting or chain
synchronization keeps the lock for 30 seconds, Core now records the active
operation, owning thread and Java stack, elapsed time, and number of waiting
threads. Further reports are best-effort and rate-limited to no more than one
every 30 seconds until the work finishes; the waiting-thread count is an
estimate.
Lock and repository-pool timing now use a monotonic clock, and slow repository
connection warnings identify the requesting thread. This is observational only:
it does not force the lock open, interrupt consensus work, or restart the node.

### 2026-08-28 - fix(preview): prevent test jobs from starving the node

Stops the preview launcher from putting Core at the operating system's lowest
possible CPU priority, where an ordinary build or test job could leave peer,
sync, and recovery work without enough time to run. Preview nodes now use a
modest background priority by default, and operators can select any supported
nice level or disable the adjustment through an environment variable. The
launcher records the selected policy so runtime diagnostics show how the node
was started.

### 2026-08-28 - feat(i2p): expose transport health diagnostics

Adds separate chain and QDN/data I2P health signals to the existing node status
API and status WebSocket. Operators can now see whether each SAM session is up,
whether the local router's last LeaseSet self-lookup resolved, when that lookup
finished, and when Core last completed a real inbound I2P peer handshake. The
lookup result is kept honest and distinguishes resolved, not resolved, and
inconclusive checks; it survives automatic session replacement for the life of
the Core process. Existing inbound-reachability fields are now documented as
direct-IP signals so an I2P-only node is not misdiagnosed from those values.

### 2026-08-28 - fix(i2p): release rejected connection tasks

Prevents an I2P peer from remaining falsely marked as connecting when Core is
too busy or shutting down to accept the task that would open its connection.
Rejected chain and data connection tasks now release their peer reservation
immediately, including the second handoff to the dedicated connection pool, so
normal peer selection can recover without requiring a Core restart. Focused
tests cover both network paths.

### 2026-08-28 - fix(i2p): release reservations after repository failures

Prevents a temporary repository failure from making an I2P chain peer look as
though it is still being connected after the attempt has already been
abandoned. The peer address is now released immediately when saving the
connection attempt fails, allowing normal automatic retry and recovery without
requiring a Core restart. A regression test injects the repository failure at
the exact point that previously leaked the reservation.

### 2026-08-28 - fix(qdn): restrict rendered app WebSockets to the serving node

Removes an inherited Content Security Policy wildcard that allowed a rendered
QDN app to open a secure WebSocket to any Internet origin. Rendered apps can
still use the Qortium node's own WebSocket endpoints through the policy's
same-origin rule, preserving known Chat and Chess live updates while closing
the arbitrary external WebSocket channel. The exact document policy is now
covered by a regression test so the wildcard cannot return silently.

### 2026-08-28 - fix(recovery): restart nodes after sustained repository stalls

Adds a default-on repository liveness watchdog for failures where the Core
process remains alive but database calls, synchronization, APIs, and peer
handling are all blocked. A probe runs on its own thread; if one database read
cannot finish for five minutes, Core writes a compact incident file with its
last healthy height, synchronization state, worker counts, and a full thread
dump. It then launches a separate recovery helper and terminates only the
wedged JVM. The helper verifies that exact parent process is gone before
removing the stale database lock and
relaunching the same Core artifact and settings. This avoids relying on an API
that may already be unavailable and avoids deleting a lock still owned by a
live process. Operators can disable or tune the watchdog when diagnosing a
node, planned backup/defragmentation work receives a longer grace period, and a
failed helper launch leaves the process intact for investigation.

### 2026-08-28 - fix(archive): release database transactions before archiver waits

Prevents a live node from freezing when HSQLDB starts an automatic checkpoint
while the block archiver is running. The archiver previously kept a read
transaction open while sleeping and while waiting for synchronization to end;
the checkpoint then waited for the archiver, synchronization waited for the
checkpoint, and the archiver kept waiting because synchronization still looked
active. Every repository user, including peer handling, eventually queued
behind that cycle. The writer now ends its transaction before each pause and
immediately after serializing each block. A real two-session HSQLDB regression
test proves that a checkpoint blocked by the archiver's idle read transaction
finishes as soon as this cleanup runs.

### 2026-08-27 - test(arrr): prove verified recovery end to end and read balances typed

Proves verified import, the dedicated rescan, Core's recovery driver, and
in-process storage reopen against the real Pirate native library, and fixes
what that proof exposed. Core's Unified initialization path is not yet covered;
see the known limitation in the acceptance document.

Balance reads for Unified wallets now use the typed `get_balance` request
instead of the legacy `balance` command. The legacy command additionally
builds a per-address breakdown that Core discards, and building it walks the
wallet's own key looking for every address holding a balance - which an
imported key's address can never satisfy, so it ran to its 4096-address limit
and blew past the native lane's timeout on the first balance read after a
recovery. The typed request returns exactly the two amounts Core uses. Its
amounts arrive as decimal strings, so the parser accepts strings and integers
as the wallet's own decoder does and fails closed on anything else. Legacy
wallets keep the previous path. A fix for the underlying scan is offered
upstream as PirateNetwork/Pirate-Unified-Light-Wallet#45 and is not yet
merged, so the pinned artifact still contains the slow scan; Core's other
callers of the legacy address path are covered by the known limitation
recorded in the acceptance document.

Two recovery-driver defects surfaced only under real native execution. The
driver reissued its rescan during the windows where the native side reports
idle while the replay is still starting or finishing its bookkeeping, and each
reissue truncated the replay that had already recovered the note; an issued
rescan is now left alone for a minimum interval before any idle retry. The
driver also left the completed rescan session running, and live balance and
transaction reads are suppressed while such a session exists, so completion
now ends the session with a clean cancel before clearing the durable record -
and keeps the record if that cancel is not acknowledged.

Two opt-in acceptance tests exercise the real library on loopback fixtures: a
donor account's spending key imported into a different wallet, recovered
through the dedicated rescan, with fail-closed counterexamples for a wrong
address, wrong index, mixed-case key and an above-tip birthday, Bech32
uppercase idempotency, a null-floor retry after completion, and survival of
the imported key group across a storage reopen; plus a driver test that drives
the same recovery through Core's own code path. A receipt runner publishes
their evidence. The pinned native artifact moves to v1.1.8-qortium.3, which
carries the upstream cancelled-sync fix merged as
PirateNetwork/Pirate-Unified-Light-Wallet#44. Unified remains default-off.

### 2026-08-27 - feat(arrr): drive the verified-import rescan with durable recovery state

Makes the historical rescan owed after a verified spending-key import a
first-class, restart-survivable process instead of something a caller must
babysit. When an import reports a pending replay height, Core now stores a
durable recovery record in the wallet's namespace before answering the
caller, and the wallet controller drives the dedicated native rescan from
that exact height — a plain sync deliberately never satisfies it, because
only the native rescan path clears the wallet's own replay gate. The driver
is single-flight: while the native replay runs it only observes (reissuing
a rescan cancels active work), and completion is judged solely by the
native spendability authority (spendable, no rescan required, no repair
queued) — never by sync progress reaching 100%. A Core restart mid-replay
resumes automatically: the record survives, upstream clamps a reissued
height down to its own durable floor, and a failed reissue simply retries
on the next controller pass. While recovery is pending and Unified mode
remains enabled, the wallet truthfully reports itself unsynchronized,
which blocks balance, history, send, and further imports until recovered
funds are actually final. (Disabling Unified mode falls back to the
separate legacy wallet backend; the dormant Unified recovery record is
neither cleared nor damaged and resumes when Unified is re-enabled.) The
sync-status API (plain and structured) gains a recovery marker — PENDING,
RECOVERING, or RECOVERED — omitted entirely when recovery is not involved,
so existing callers see no change. Tests cover the durable record's
round-trip and corruption handling, the full driver decision table with a
scripted native fake (issue, observe-without-reissue, clear-on-terminal,
never-clear-on-malformed, retry-on-unacknowledged), import-response
reconciliation, and the status marker mapping.

### 2026-08-27 - feat(arrr): add the authenticated loopback verified-recovery endpoint

Adds `POST /crosschain/arrr/recovery/import`, a local-operator endpoint that
imports one externally derived Pirate spending key into the opt-in Unified
wallet using the upstream verified request: the key must prove ownership of
its canonical expected address at a stated sequential index before anything
is stored, and an exact retry of the same request is always safe. The
endpoint is deliberately hard to reach: it requires the API key AND a
loopback remote address (a new `Security.requireLoopbackRequest` helper with
no configuration exemption) AND the Unified wallet setting AND a running,
synchronized wallet — the synchronized requirement both gives the native
side the known chain tip its birthday validation needs and guarantees no
Core-driven sync is interrupted by the import. The whole native call runs
as one coordinator-owned operation bound to the requested account, so a
wallet switch can never race it. The spending key exists only in the
request and the native call: it is never logged, never echoed, and error
messages are defensively redacted if they ever contained it. The response
reports the canonical address, retained birthday, and whether a historical
rescan is still owed (`requiredRescanFromHeight`, omitted when none is
pending); driving that rescan and exposing its durable progress is the next
change, so recovered funds are not yet visible after this one. Fast-fail
request validation mirrors the upstream contract (pool names, inclusive
0–4096 index, Bech32 case rules) while the native wallet stays
authoritative — labels deliberately pass through untouched because
upstream's Unicode-aware trim and byte limit are the authority. The native
response parser is strict: coerced string booleans, decimal indexes,
out-of-range values, and a missing rescan-floor property all fail closed.
Tests cover the loopback helper (including the missing-remote-address
fail-open case it must reject), the full precondition and validation
matrix, the exact native request/response contract, and the key-material
redaction.

### 2026-08-27 - chore(arrr): pin the v1.1.8-qortium.1 Unified artifact

Moves the pinned Pirate Unified native artifact from the official `v1.1.7`
release to `v1.1.8-qortium.1`, a build produced by the QortiumDev fork's CI
from upstream code. The new artifact matters because it is the first one
containing the verified spending-key import that upstream merged from our
PR #43 — the request the upcoming external-wallet recovery work depends on.
The fork tag points at the exact upstream `main` commit of that merge with
no source changes, and was built by the upstream project's own unmodified
release workflow; the distinct version string exists so this build can never
be mistaken for an official Pirate release. Only the pinned tag, filename,
size, hash, and download URL change — in the bundle validator, the pin
properties file, one provenance test literal, and the acceptance runbook.
The wallet remains default-off and no behavior changes. The re-pin was
verified on Linux x86_64 against the actual downloaded artifact: staging
validation, the opt-in real-artifact and host-native smoke tests, the full
test suite, and the re-run external acceptance receipts recorded in the
pull request. The runbook's per-platform runtime matrix intentionally
stays `NOT_RUN` until each target is exercised under the new artifact.

### 2026-08-26 - feat(api): public keyless builders for every name transaction

Adds the name family to the public unsigned-builder surface that polls and
group membership already have. A client with no API key can now ask the node
to build (but never sign) a register, update, sell, cancel-sell, or buy-name
transaction, compute the proof-of-work fee alternative itself, sign locally,
and submit — so registering or trading a name never requires handing a node
any key material. A new `/names/public/capabilities` route advertises the
supported actions and the current proof-of-work difficulty, exactly like the
polls capabilities route. The existing key-gated builders behave as before;
the public forms share the same validation, and operators expose them by
adding the routes to their public API path allowlist. Tests cover parity with
the protected builders, restricted-mode availability, and a full zero-fee
register→update→sell→cancel→sell→buy lifecycle through the public forms.

### 2026-08-25 - chore(release): prepare Core 1.7.3

Marks the Core 1.7.3 Preview prerelease. Nodes can now recover automatically
from stale short forks, prune obsolete AT states with bounded set-based
database work, and perform binary-parameter and signature-list repository
queries safely in bounded batches. The release also includes the reviewed
Jackson `2.22.2`, Swagger API `2.2.54`, Swagger UI `5.32.14`, Guava
`33.7.1-jre`, OSV Scanner action `2.5.1`, and CodeQL action `4.37.8` updates.

This release contains the guarded Core foundation and acceptance coverage for
the Pirate Unified wallet, including pinned native artifacts, persistent local
wallet storage, status and balance APIs, historical recovery fixtures, and
validated lightwallet endpoint selection and restart behavior. Pirate remains
disabled in every bundled Preview and test settings profile, Home does not
enable or expose the new path, and no wallet migration, QDN publication,
deployment, or funds movement is part of this release. Compatibility with
existing Pirate wallet files still depends on the upstream verified recovery
import work before Qortium can safely enable the integration.

None of these changes alter Qortium consensus rules, Preview chain
configuration, or activation schedules.

### 2026-08-25 - fix(repository): bind binary params and batch signature lookups

Makes binary database parameters explicit and predictable for primitive byte
arrays, boxed byte arrays, and the remaining portion of byte buffers without
moving a caller's buffer position. Repository lookups for transaction, block,
and stored-chat signatures now ignore unusable values, collapse repeated
signatures by their bytes, and split large requests into bounded batches while
retaining Qortium's complete transaction metadata. This prevents invalid empty
queries and oversized requests without changing schemas, stored records, or
the set of matching results.

### 2026-08-25 - fix(repository): prune AT states with set-based deletion

Makes AT-state pruning ask the database to remove all obsolete states at one
block height in a single operation while preserving every state recorded as
the latest for its AT. This avoids loading complete AT-state objects and
issuing one delete per obsolete row, reducing database work without changing
the schema, persisted data format, pruning boundary, or states that must remain
available for orphaning.

### 2026-08-25 - test(arrr): prove production native admission

Adds a double-opt-in, wallet-free Linux x86_64 gate for the pinned Pirate
Unified Rust/JNI library against every mainnet lightwallet endpoint configured
in Core. The runner validates the retained official artifact and staged bundle,
selects Direct transport only for the disposable native process without
opening a wallet, quarantines every native storage, cache, and log path below
the disposable run directory, proves no wallet storage was created or written,
and makes one bounded configured-server pass. At least two candidates must
pass both the
existing Java TLS/chain/tip/history admission and native
`test_node` chain, TLS, direct-transport, and height agreement in one compatible
cluster. Temporarily unavailable endpoints remain visible rather than being
treated as healthy, while the same run includes the deterministic transient
retention and bounded wrong-chain fallback regressions. Raw native and Maven
evidence is secret-scanned and deleted before an allowlisted receipt is
published atomically. The gate does not initialize, persist, synchronize, or
mutate a wallet; derive an address; query balances or transactions; sign,
broadcast, or move funds; prove independent infrastructure; publish to QDN;
deploy; enable Unified by default; or change Home.

### 2026-08-25 - fix(arrr): retain transient endpoint selection

Prevents one transient native reconciliation failure from silently discarding
the Pirate endpoint that Java explicitly selected. Core now distinguishes an
applied endpoint, a retryable local/native failure, and a proved endpoint
rejection. A missing native response, failed sync cancellation, unacknowledged
endpoint mutation, readback mismatch, changed wallet context, or storage error
keeps the same Java endpoint and returns to the existing controller cadence for
a later attempt rather than spinning in an inner loop. An explicit native
chain, height, TLS, or consensus mismatch still rejects that endpoint and makes
one bounded pass through the remaining configured servers. Deterministic
two-server tests prove that B survives a first cancellation failure and is
persisted on the next attempt, while a wrong-chain B falls back to A. Unified
packaged cutover acceptance now records its no-A-traffic barrier after Java's
selection lease has cancelled any asynchronous A sync and applied B, which is
the first defensible no-more-A boundary. Unified remains disabled by default;
wallet formats, production server inventories, Home, funds, publication, and
deployment are unchanged.

### 2026-08-25 - test(arrr): prove packaged endpoint restart

Extends the unfunded Linux x86_64 packaged lifecycle gate with an explicit
`--cutover` mode. Two deterministic Pirate regtest endpoints stay live while
Core starts exactly twice: the first process creates and synchronizes one wallet
on A, applies Java's selection of the newer B endpoint through the native wallet,
reaches B's exact tip, and persists B; the second process reopens the same wallet
namespace, identity, address, and configured B endpoint without native-wallet
contact with A.
The fixture accepts either native range retrieval or unary block retrieval but
requires exact-tip evidence, freezes A's native RPC count immediately before
Java selects B, and requires the barrier to remain unchanged through native B
application and sync, both shutdowns, and the second process. The original
single-endpoint invocation is unchanged. This local, transaction-free proof
does not cover transient cutover failure recovery, active-sync mutation,
production servers, funds, publication, deployment, default enablement, or Home
behavior; Unified remains disabled by default and the extra fixed endpoint
exists only in the regtest inventory.

### 2026-08-25 - fix(arrr): coordinate native endpoint cutover

Keeps an initialized Pirate Unified wallet on the same validated lightwalletd
server as Core's Java client. Every new Java server selection receives a
monotonic identity and must also pass the native Pirate service's chain, height,
transport, endpoint-readback, and consensus checks. Core explicitly waits for
native synchronization to stop before changing the endpoint, requires a fresh
sync afterward, and holds the Java server selection stable through native
preparation and use. It falls through a bounded set of remaining servers when
the native service rejects a Java-compatible candidate. The selected endpoint is
stored per Qortium account and attempted before native wallet initialization;
if it is unavailable, the same bounded admission and cutover rules apply to a
fallback. A separate packaged two-process gate remains required to validate the
complete cold-restart path.
Readiness uses wallet-bound native sync state with the Java-validated height as
its idle fallback, avoiding the pinned library's stale legacy `info` URI cache.
Deterministic host acceptance now switches an unfunded wallet from loopback A
to a newer loopback B tip, requires B to serve the new compact range, freezes
A's post-cutover native RPC count, confirms the real artifact exposes a
wrong-chain candidate that Core's unit contract rejects, and reuses the same
encrypted registry, wallet ID, and address on B within the host process.
Unified remains disabled by default; cold packaged restart, production native servers,
funds, QDN publication, deployment, and Home are unchanged.

### 2026-08-25 - fix(arrr): validate production lightwallet readiness

Strengthens Pirate lightwallet server admission so a server must do more than
advertise a positive height. Before Core selects it, the endpoint must also
answer `GetLatestBlock` with a positive height within a short deadline, and
that height must agree with `GetLightdInfo`. This rejects the observed
partially initialized server whose latest-block cache was still unavailable.
These readiness failures remain retryable rather than permanently excluding
an endpoint for the lifetime of the Core process. An explicitly opt-in,
read-only production gate
checks every configured endpoint and requires at least two distinct configured
endpoints to expose compatible mainnet tips and two nonempty, hash-linked
compact blocks. It does not claim that those endpoints use independent
infrastructure, initialize a wallet, or show that an already initialized Unified
native wallet follows Java server changes; native endpoint cutover remains a
separate fail-closed tranche.

### 2026-08-24 - test(arrr): prove fresh-install historical recovery

Adds an unfunded, opt-in recovery gate for the second-computer case. A
deterministic compact Sapling note addressed to the public entropy-7 test wallet
appears after the conservative birthday but before startup. Two separate
JVM/native processes, each with fresh and distinct HOME, XDG, temporary, and
wallet-storage roots, derive the same account address, begin with zero local
history, scan the complete birthday-to-tip range, and independently recover the
same confirmed transaction and reported total/verified balance. The pinned
native library must decrypt and validate the note; simple range requests are not
accepted as recovery evidence. Raw wallet-capable evidence is scanned and
deleted. This does not prove production lightwalletd history, real-chain witness
usability, a funded send, publication, deployment, default enablement, or Home
behavior.

### 2026-08-24 - fix(arrr): validate packaged Unified wallet readiness

Adds an unfunded Linux x86_64 acceptance gate that starts a separately packaged
Core exactly twice inside a loopback-only network namespace. The first start
loads the retained local-QDN native bundle, creates one wallet from the
conservative birthday, reaches the exact deterministic tip, and persists a
validated migrating state; the second reopens the same namespace and identity
and promotes it to ready. The gate exposed and fixes three readiness hazards:
initial wallet selection now receives enough bounded time to initialize,
accepted sync work no longer reports ready before tip validation, and persistent
Unified storage requires the exact tip rather than the legacy two-block lag
tolerance. Pirate regtest uses explicit IPv4 loopback, the dual-service fixture
reports the chain name each client expects, and retained evidence contains no
wallet secrets. Historical restore, real legacy migration, production servers,
funds, publication, deployment, default enablement, and Home remain separate.

### 2026-08-24 - test(arrr): expand offline native acceptance evidence

Expands the explicitly opt-in Pirate Unified native acceptance from library
linkage and seed derivation to a temporary, unfunded offline wallet lifecycle.
It now covers fresh initialization, birthday height, address/key export, zero
total and verified balances, empty transaction history, same-process persistent
reopen, encryption-status compatibility, two isolated wallet namespaces, typed
invocation, and loopback-only sync/cancel command compatibility. Returned
wallet material is not written to receipts or logs, and deterministic fixture
storage is removed on normal runner exit. Acceptance receipts now report
artifact staging, offline JNI, and packaged-Core results separately so a host
JNI pass cannot be mistaken for packaged runtime acceptance.

### 2026-08-24 - test(arrr): add Unified artifact and acceptance harness

Pins the five-platform Pirate Unified JNI artifact and adds portable, local-only
staging plus explicit acceptance gates without downloading, publishing, or
enabling it. Each staged native and supporting file receives a size and SHA-256
record; Unified Core rebuilds the pinned QDN transaction payload, binds the
cached manifest to that authenticated source, installs through a complete
sibling staging directory, and rehashes the selected library inside the native
lane immediately before loading it. Legacy bundles remain compatible. Synthetic
tests cover
provenance, inventory, tampering, symlinks, all twelve JNI declarations, and
Apple Silicon mapping. Real artifact validation byte-compares the staged files
to the pinned original ZIP; it and native smoke require separate opt-in
properties and produce non-overwriting evidence receipts. All
platform runtime, packaged-Core, QDN, funded, deployment, default, and Home
steps remain unrun and separately gated.

### 2026-08-24 - feat(arrr): expose compatible Unified status and balance APIs

Adds opt-in Pirate wallet API detail without changing existing callers. The
wallet-balance endpoint still returns the total zatoshi amount by default;
`verified=true` selects the native verified/spendable amount. The sync-status
endpoint still returns its existing plain text by default; `json=true` returns
a sanitized stable state with optional progress and an explicit Core-restart
flag. Legacy and Unified native progress flags share one safety check, disabled
and failed wallet selection states cannot expose another wallet's cached
status, raw native wallet responses are no longer logged, and API, gateway,
domain-map, dev-proxy, and error logs omit query strings and Referer values so
credentials cannot be written there. Unified remains disabled by default, and
send/P2SH request contracts are unchanged.

### 2026-08-24 - feat(arrr): add opt-in persistent Unified wallet storage

Adds the default-off Pirate Unified wallet's persistent storage and recovery
path. Each account receives an isolated directory named from a one-way entropy
hash, while null-seed trade wallets use separate transient directories. A
crash-safe local record distinguishes legacy, migrating, ready, and recoverable
failure states. Existing legacy wallet files are never moved or deleted, every
normal account restores from the conservative configured birthday, and legacy
mode records a one-way address identity before the native library changes. A
migration becomes ready only after reaching a validated chain tip, reopening
cleanly on a later Core start, and matching that wallet identity.
Operators migrating an existing Pirate wallet must first open that account once
with Unified mode disabled, stop Core, then enable Unified mode and restart. A
direct opt-in without this one-time identity preflight fails safely and leaves
the legacy wallet untouched.

### 2026-08-24 - feat(arrr): add gated Unified wallet surface

Adds the Pirate protobuf types, guarded JNI calls, and strictly validated
settings needed by the newer Pirate wallet implementation. The integration is
off by default; while disabled, Core continues selecting the existing pinned
legacy wallet bundle without consulting a Unified signature or enabling its
diagnostic logging.

### 2026-08-24 - fix(arrr): harden status lifecycle and lightwallet failover

Makes the Pirate wallet controller explicitly restartable after a clean stop,
starts it exactly once from the API, and returns cached status while a long
native operation owns the bounded wallet lane. Disabled and degraded states no
longer produce false start success. Lightwallet probes now verify the reported
chain name, retain the existing failed-channel cleanup, and require two
distinct agreeing servers before using relative height to reject stale or
implausibly high peers.

### 2026-08-24 - fix(wallet): serialize process-global native operations

Routes Pirate wallet loading, switching, synchronization, status, save, export,
send, and P2SH calls through one bounded process-wide operation lane. Complete
wallet-selected actions now remain atomic, so another account or background
sync cannot replace the native wallet between initialization and use. If a
running native call times out or its caller is interrupted, Core permanently
marks the lane unavailable until restart instead of starting a replacement
worker against an uncertain native context.

### 2026-08-24 - fix(wallet): pin QDN library loads to transaction data

Prevents the native Pirate wallet library from silently following newer data
published under the same QDN name. Core now loads the exact transaction named
by the configured signature, validates that it is an ARBITRARY_DATA bundle,
keeps each transaction in a full-signature cache directory, and no longer
deletes the shared wallet-library cache when installing one version. This
keeps reviewed native bytes immutable while leaving older local caches intact
for manual recovery or cleanup.

### 2026-08-23 - fix(sync): recover stale short forks automatically

Restores unattended synchronization when a node becomes trapped on a stale
short local fork. Normal chain-weight comparison remains unchanged while the
tip is recent. After the tip becomes stale, Core can retain a strictly higher
replacement branch only when the local fork is at most three blocks deep and
at least two distinct fresh peers report the same common block and first
replacement block. Core then downloads and fully validates the replacement
blocks and commits the reorganization atomically, restoring the original fork
if anything fails. The retired peer-claim orphaning settings remain disabled;
no confirmed block is discarded merely because peers advertise a height or
archive capability.

### 2026-08-21 - chore(release): prepare Core 1.7.2

Marks the Core 1.7.2 Preview prerelease that delivers the portable chat and
group participation work completed since 1.7.1. Clients on public nodes can
now read private-group chat state and control metadata through bounded,
rate-limited endpoints, keep private-group key recovery working across the
retention window, and build unsigned public group join and leave transactions
for local signing, and Core now strictly validates the frozen QENC v2
private-attachment format that Home 2 publishes for direct and group
attachments. Default Preview settings templates allowlist the new public
routes with dedicated rate limits. This entry also records three
Dependabot-maintained updates merged without modifying the bot-authored pull
requests: jUPnP `3.0.5`, Swagger UI `5.32.13`, and the CodeQL action `4.37.7`.
None of these changes alter Qortium consensus rules, and no Preview chain
configuration or activation schedule changes in this release.

### 2026-08-18 - feat(chat): freeze QENC v2 private attachments

Defines the interoperable encrypted-resource format that Home will use for
Qortium private-group and direct-message attachments. QENC v2 now binds the
complete header as authenticated data, uses the full QPGC group/epoch/key
context with a separate attachment key, wraps direct content to both
participants, and encrypts filename, media type, digest, and file bytes inside
one QATT payload. Core strictly validates the new framing while continuing to
accept old QENC v1 and legacy resources unchanged. Language-neutral vectors
freeze both modes, sender reopen, tamper failures, and the complete 1 MiB
service boundary for Home's desktop and Android implementation.

### 2026-08-17 - docs(chat): complete portable group participation phase

Marks C5 complete now that Core exposes default-enabled, abuse-protected public
unsigned join and leave builders. The portability roadmap records their exact
trust boundary and verification coverage, moves the active work to Home's
trusted desktop and Android bridge, and keeps private attachment protocol work
deferred until that later tranche. The public API guide now documents the two
exact routes, local signing flow, inherited work limits, upgrade behavior, and
the group administration routes that remain restricted.

### 2026-08-17 - feat(groups): add portable public join and leave builders

Lets Home build group join and leave transactions through public or custom
Qortium nodes without giving those nodes a private key. The new exact public
routes return unsigned bytes only, use the normal transaction checks and
MemoryPoW-fee nonce layout, and share the existing public builder rate,
concurrency, and body-size limits. Ordinary and seed Previewnet profiles enable
only these two group write builders by default; signing remains local and the
existing invite, approval, moderation, and server-side signing routes stay
restricted. Untouched managed settings gain the routes on upgrade while an
operator's customized public route list remains preserved.

### 2026-08-17 - docs(chat): complete QPGC recovery durability phase

Marks the C3 and C4 portability milestones complete after Core made retained
private messages recoverable across restart and node changes, derived and
enforced QPGC v1's exact member and message limits, and exposed honest
availability data for Home. The roadmap now identifies default-enabled public
unsigned join and leave builders as the next Core tranche before Home begins
route-independent group participation.

### 2026-08-17 - feat(chat): enforce QPGC v1 availability limits

Derives QPGC v1's 39-member and 3,894-byte plaintext ceilings from the exact
4,000-byte CHAT envelope layout and enforces them before key generation,
encryption, proof of work, or storage. Closed-group membership resolution now
counts first, loads at most the supported member set, and reports structured
no-member, inconsistent-membership, unknown-public-key, and member-limit
reasons. The public state response also reports the plaintext byte ceiling so
Home can disable unavailable private-chat sends without ever falling back to
plaintext.

### 2026-08-17 - feat(chat): retain required private-group key announcements

Keeps an accepted QPGC key announcement beyond ordinary CHAT expiry only while
a retained encrypted private-group message still references the same group,
membership epoch, and key. Key requests, rotation requests, malformed controls,
and unrelated announcements continue to expire normally, and the announcement
is removed in the same transactional cleanup that removes its final dependent
message. This preserves portable recovery across restart and node changes
without turning transient CHAT into indefinite history.

### 2026-08-17 - docs(chat): complete portable QPGC read phase

Marks the C2 Core milestone complete after adding default-enabled, abuse-bounded
private-group control/state reads and pinning the existing public direct-message
transport contract. Records C3 dependency-aware announcement retention and C4
availability enforcement as the next Core tranche before Home begins its
portable private-group implementation.

### 2026-08-17 - fix(chat): bound and verify public QPGC reads

Prevents the atomic private-group state endpoint from loading an oversized
membership by counting first and reading at most the supported 39 QPGC v1
members. Oversized or inconsistent membership fails closed without returning a
partial epoch, and indexed control inconsistencies now fail explicitly instead
of producing an unpageable empty result. Additional API coverage verifies the
member-limit response, historical epoch/key filtering, and relayed announcement
outer-sender identity.

### 2026-08-17 - feat(chat): protect portable public chat routes

Classifies the new private-group control/state reads as their own public work
class with configurable 120-per-minute, burst-30, and 16-concurrent defaults,
while leaving ordinary lightweight chat reads unchanged. Seed and ordinary-node
profiles ship those limits and their existing public chat wildcard exposes the
new reads automatically. Regression coverage also pins the complete public-node
QDM1 foundation: public address/chat reads, encrypted direct-message history and
active chats, reference-preserving unsigned CHAT construction, and signed
transaction submission without server-side wallet keys.

### 2026-08-17 - feat(chat): expose bounded QPGC recovery reads

Adds public, read-only private-group control and atomic state APIs so trusted
Home clients can recover QPGC keys through any node route without giving Core a
wallet key or exposing group keys and plaintext. Control pages require explicit
non-message types, use opaque dual-direction cursors, return complete signed
CHAT bytes, cap pages at 100 records and responses at one MiB, and perform no
side effects. State reads hold the blockchain lock while computing one coherent
closed-group membership/public-key epoch and fail closed with structured
missing-group, open-group, missing-key, or member-limit reasons.

### 2026-08-17 - feat(chat): add dual-cursor QPGC envelope queries

Extends the indexed private-group chat store with bounded multi-type pages and
exclusive before/after cursors. Backward history pages remain newest-first,
while forward polling pages are oldest-first so clients can process every
same-timestamp control envelope without gaps or duplication. The existing
single-type repository contract remains compatible for local private-chat
helpers.

### 2026-08-17 - docs(chat): require full public-node feature parity

Clarifies that Qortium's default public-node profile must support the complete
user-facing Chat feature set, including private groups and direct messages, on
desktop and Android. Private keys, decrypted content, proof of work, and signing
remain on the user's device; public Core endpoints provide only bounded,
validated protocol primitives. Node operators can still remove routes as an
explicit local policy choice, but a locked-down custom profile is not the
platform default or an acceptable substitute for full route parity.

### 2026-08-17 - docs(chat): clean portability roadmap formatting

Removes stray line-ending whitespace from the active Core-to-Home chat
portability roadmap so the complete branch passes the repository's diff hygiene
gate. No protocol, database, API, or runtime behavior changes.

### 2026-08-17 - feat(chat): bound private group envelope queries

Replaces private-group chat's full retained-group scans with typed indexed
queries capped at 100 rows per call. User-message listing and counting now run
in SQL, key announcements and requests are selected by their parsed epoch and
key metadata, and rotation checks read only indexed rotation envelopes. A
timestamp-plus-signature cursor prevents duplicate or missing rows when several
CHAT transactions share one timestamp, while normal history continues hiding
QPGC control traffic.

### 2026-08-17 - feat(chat): index private group envelope metadata

Adds local indexed epoch and key identifiers to retained QPGC chat envelopes so
later bounded control lookups do not need to scan and parse every message in a
closed group. Existing retained envelopes are backfilled in place on startup,
malformed historical rows are skipped without blocking the node, and new rows
record their type, epoch, and optional key identifier when they enter the local
chat store. This changes only derived local chat data and does not alter chain
consensus or require a repository reset.

### 2026-08-17 - test(chat): complete private chat interoperability cases

Completes the pre-attachment chat fixture with exact QDM1 shared-secret,
associated-data, and derived-key bytes plus QPGC message and key-wrap context.
Machine-readable cases now prove wrong participants, groups, epochs, key IDs,
nonces, tags, signatures, trailing bytes, oversized data, and incomplete or
duplicate announcement wrappers fail at the intended layer. Reordered wrappers
remain an explicit accepted compatibility case after canonical sorting, while
QENC attachment vectors stay deferred to their later roadmap phase.

### 2026-08-17 - test(chat): freeze CHAT transaction vectors

Extends the shared interoperability fixture through the CHAT transaction layer.
Home can now verify exact unsigned, signing, signature, and signed bytes for an
initial group message, a `chatReference` revision, and a member relaying another
member's signed QPGC key announcement. The relay vector makes the trusted inner
announcement creator distinct from the outer CHAT sender, while fixed nonces
remain serialization inputs rather than claims of current MemoryPoW validity.

### 2026-08-17 - test(chat): freeze QPGC control vectors

Extends the shared chat fixture with exact signed QPGC key announcements,
member wrappers, current and specific key requests, and rotation requests. The
committed signing bytes, signatures, and full envelopes let Home reproduce and
verify the private-group control protocol without copying Java logic. Test-only
package access supplies fixed membership and wrapper nonces, while production
announcement creation continues to use repository membership and secure random
nonces.

### 2026-08-17 - test(chat): freeze private chat crypto vectors

Adds the first language-neutral chat interoperability fixture for Home and Core.
Fixed QDM1 direct-message and QPGC private-group keys, membership order, nonces,
ciphertext, envelopes, and member key wrapping now have exact committed bytes
instead of Java-only round-trip expectations. Production encryption still uses
secure random nonces; deterministic nonce injection is limited to package-local
tests so a later Home implementation can prove byte-for-byte compatibility
without changing the live protocol.

### 2026-08-17 - docs(chat): plan portable QPGC foundations

Records the Core-first roadmap for making Qortium private-group chat recoverable
through local, custom, and public nodes without exposing private keys, group
keys, or plaintext to QDN apps. The tracked phases freeze shared protocol
vectors, replace unbounded group scans with indexed queries, add bounded signed
control and atomic group-state reads, retain key announcements only while
retained messages depend on them, report the QPGC v1 member limit, and later add
protected unsigned join/leave builders. It also maps each Core milestone to the
trusted Home work that follows, keeps Chat last, and explicitly excludes Qortal
Core changes.

### 2026-08-16 - chore(release): prepare Core 1.7.1

Marks the emergency Core 1.7.1 Preview prerelease that fixes a synchronization
deadlock introduced in Core 1.7.0. Nodes can now replace a competing fork that
contains QDN publishes without a second resource-cache database session waiting
on the atomic chain transaction. Failed replacements leave the original chain
and cache state intact, while successful replacements rebuild affected resource
caches from confirmed transactions on the durably adopted chain. No Preview
chain configuration or activation schedule changes in this release.

### 2026-08-16 - fix(sync): prevent QDN cache deadlock during atomic reorg

Prevents Core from stalling while replacing a fork whose blocks contain QDN
publishes. Atomic fork adoption now defers derived resource-cache updates until
the replacement chain is durably committed, discards them when adoption rolls
back, and rebuilds affected entries from confirmed transactions on the final
chain. This removes the second-database-session lock cycle that left some Core
1.7.0 nodes stuck at the first competing QDN block while preserving the
all-or-nothing chain replacement introduced for normal synchronization.

### 2026-08-16 - chore(release): prepare Core 1.7.0

Marks the version for the first Core-only Preview release after the node
reward-bundle consensus work and the completed ultra-review remediation and
release-hardening tranches. Core 1.7.0 includes atomic normal fork adoption,
copy-isolated local archive export, safer synchronization and recovery, retired
destructive hosted bootstrap and peer-claim orphan paths, coherent Preview and
Docker configuration, transport-scoped identities and QDN return addresses,
adaptive networking, repository/API correctness fixes, activation-aware
feature schedule agreement, protected public writes on every listener,
owner-only TLS keystores, and loopback-restricted Windows developer-reference
settings. All Preview block producers and peers must run the compatible Core
release before local next-block height 99,990, when the reward-bundle capture
format and schedule agreement take effect. Home and Chat releases remain
separate work and are not part of this Core candidate.

### 2026-08-16 - docs: complete Windows developer-reference API hardening

Completes A-03 after focused and clean full-suite validation. The inherited
Windows example now stays loopback-bound and restricted, and remote requests
remain denied even when they supply the correct API key. The profile remains
generic and unseeded, and the installer remains a developer reference rather
than a supported release artifact. This is source and local-artifact completion
only; no release or deployment is claimed.

### 2026-08-16 - security(windows): restrict developer-reference API exposure

Changes the inherited Windows installer example to bind Core to IPv4 loopback,
allow full API access only from the IPv4/IPv6 loopback whitelist, keep
restricted API mode enabled, and disable remote API-key bypass. A profile test
loads the tracked file through the real settings model and proves that remote
requests remain denied even with the correct API key. The installer remains a
developer reference rather than a supported release artifact.

### 2026-08-16 - docs: start Windows developer-reference API hardening

Starts A-03 as the final separately reviewed Core 1.7.0 hardening tranche. The
inherited Windows installer remains a developer reference, but its example
settings will bind the API to loopback, require the loopback whitelist, enable
restricted API mode, and reject remote API-key bypass. Generic, Preview, Home,
and Chat behavior remain outside this change.

### 2026-08-16 - docs: complete copy-isolated local archive export

Completes A-02 after focused and clean full-suite validation. Local archive
creation now sanitizes a separately opened repository snapshot, leaves the live
repository and block archive unchanged, and restores any previous completed
archive and checksum if publication fails partway through. The packaged Core
contains the retained local exporter but neither retired hosted importer. This
is source and local-artifact completion only; no release or deployment is
claimed.

### 2026-08-16 - fix(bootstrap): isolate local archive export from live state

Creates local repository archives from a separately opened HSQLDB snapshot, so
minting credentials, trade-bot state, and learned peers are stripped only from
the copy. The live tip, block archive, credentials, trade state, and peer set
remain unchanged. Compression and checksum generation finish in a unique
same-filesystem staging directory before publication; a failure between archive
and checksum replacement restores any prior completed output. Hosted download,
import, and repository-replacement paths remain retired.

### 2026-08-16 - docs: start copy-isolated local archive export

Starts A-02 as a separately reviewed local-maintenance hardening tranche. Local
archive creation will sanitize a copied repository instead of temporarily
deleting minting, trade-bot, or learned-peer rows from the live database. It
must preserve an existing completed archive on any failure and must not restore
hosted bootstrap download, import, or repository-replacement behavior.

### 2026-08-16 - docs: complete normal reorganization atomicity

Completes A-01 after focused and clean full-suite validation. Normal peer-fork
adoption now leaves either the exact original chain or the complete validated
replacement chain in durable storage, including when a later block, block
processing, or the final commit fails. This is source and local-artifact
completion only; no release or deployment is claimed.

### 2026-08-16 - fix(sync): adopt peer forks atomically

Stages every local orphan and every fully validated replacement block in one
repository transaction, then commits the completed fork exactly once. Invalid
later blocks, processing failures, and commit failures restore the exact prior
tip and account state without emitting orphan or new-block callbacks; successful
callbacks run only after the replacement tip is durable. Fork discovery, chain
weighting, block validity, and peer selection rules are unchanged.

### 2026-08-16 - docs: start normal reorganization atomicity hardening

Starts A-01 as a separately reviewed synchronization-safety tranche. Peer fork
blocks will still be fetched, compared, and validated under the existing rules,
but orphaning the current branch and adopting its replacement must become one
durable repository transition. A failed, interrupted, or invalid adoption must
leave the original tip and state intact and must not emit callbacks for changes
that never committed.

### 2026-08-16 - docs: complete ultra-review TLS keystore permissions

Completes T10 and the final finding from the original ultra review. New and
replacement API TLS keystores are owner-only before any private-key bytes are
written, existing broad permissions are repaired without changing contents,
and unsafe or unsupported filesystems fail closed. Focused and clean full-suite
validation plus packaged-JAR inspection passed. This records source and local
artifact completion only, not a release or deployment; the separately discovered
adjacent hardening backlog remains independently scoped.

### 2026-08-16 - test(api): prove keystore is restricted before writing

Adds a write-time assertion that the unique sibling temporary file already has
owner-only permissions and contains zero bytes before the PKCS12 writer receives
it. The existing-file migration test also proves its deliberate `0660` fixture
before repair, closing false positives that checked only the final installed
file.

### 2026-08-16 - security(api): restrict TLS keystore permissions

Persists the shared API TLS PKCS12 keystore through an owner-only temporary
file and atomic same-filesystem replacement, then verifies the installed file
before use. Existing broadly readable keystores are repaired without changing
their contents; API, gateway, domain-map, and development-proxy TLS startup now
fail closed for symlinks, non-regular files, unsupported permission models, or
permissions that cannot be restricted. POSIX mode `0600` and owner-only ACL
filesystems are supported; certificate, password, format, and TLS policy remain
unchanged.

### 2026-08-16 - docs: start ultra-review TLS keystore permissions tranche

Starts T10 as a narrow filesystem-security tranche: persist the existing API
TLS PKCS12 keystore owner-only, repair a broadly readable existing keystore
before use, reject unsafe file targets, and add creation and migration tests.
Certificate contents, passwords, TLS policy, API listeners, and service routing
remain outside this change.

### 2026-08-16 - docs: complete ultra-review configuration and API hygiene

Completes T9 with a strict 17-name trigger registry, a canonical versioned
effective-schedule commitment enforced at Preview height 99,990, an explicit
local-testnet rehearsal schedule, and shared public-write work classification
on both API listeners. Focused and full serialized validation plus packaged-JAR
inspection passed. This is source and local-artifact completion only: all
Preview producers and peers still need a coordinated compatible release before
the capture boundary.

### 2026-08-16 - test(network): make capacity peers handshake-compatible

Gives the data-capacity test peers the real chain and feature-schedule
capabilities that a completed HELLO supplies. This keeps the capacity fixture
production-shaped now that handshake completion performs a final local-height
compatibility check before beginning data work.

### 2026-08-15 - test(network): cover trigger schedule HELLO wire

Round-trips each chain/data and IP/I2P HELLO through the production message
codec and asserts that the schedule version remains numeric and the commitment
remains exact. This closes the gap between map-construction tests and the actual
capabilities peers compare at activation.

### 2026-08-15 - test(api): prove gateway denial precedes work protection

Adds an oversized non-public gateway write that must remain a 403 rather than
being classified or charged by the outer work-protection handler, plus an
in-limit public QDN write that reaches the Jersey resource. This locks the
gateway's protection-before-routing but authorization-before-charging contract.

### 2026-08-15 - fix(network): close feature-schedule handshake cutover race

Rechecks the locally required feature-trigger schedule after a peer is inserted
into the handshaked set. A peer that passed HELLO just before height 99,990 but
was still completing challenge or proof-of-work when the boundary arrived can
no longer miss both the HELLO check and the existing-session cutover sweep.

### 2026-08-15 - test(consensus): cover trigger registry configuration failures

Loads the actual local-testnet schedule through Core's settings path and pins
its height-97 capture boundary. The registry tests now also reject blank,
negative, null, unknown, and misspelled trigger entries through full chain
configuration validation instead of relying only on map-level assertions.

### 2026-08-15 - docs(testnet): explain feature-trigger rehearsal schedule

Documents that the disposable local testnet starts already-active Previewnet
features at genesis and rehearses reward-bundle capture at height 97 with its
first payout at 100. Because the launcher intentionally preserves its generated
local chain configuration, an existing testnet must be explicitly reset before
it adopts the tracked schedule.

### 2026-08-15 - fix(api): protect public writes on every API listener

Uses one raw-path policy for public authorization and work classification,
preserving the existing exact and terminal-wildcard grammar without decoding
or normalizing request paths. Every allowlisted non-GET route now receives a
bounded work class, including future custom routes, and the Preview seed
gateway listener now applies the same body, rate, and concurrency protection
as the main API listener. The originally reported path-variant bypass remains
blocked by access control; this change also closes the real alternate-port gap.

### 2026-08-15 - fix(network): enforce feature-trigger schedules at activation

Advertises the versioned feature-trigger schedule commitment on both peer
layers while keeping the existing chain identity fields unchanged. Schedule
differences remain connectable before the local cutoff; starting with the
locally derived next-block height 99,990, new and already-connected peers must
advertise the exact version and commitment. No peer-supplied height can move
that boundary, and future commitment versions will require a separately staged
compatibility epoch rather than weakening this frozen version-1 check.

### 2026-08-15 - fix(consensus): register and commit feature-trigger schedules

Rejects misspelled or unknown feature-trigger names and derives a separate,
versioned commitment from every registered trigger's effective height,
including legacy fallback fields. Previewnet requires that commitment at the
99,990 reward-bundle capture boundary while leaving its existing base chain
hash and all existing feature heights unchanged. The disposable local testnet
now explicitly enables already-active behavior from genesis and rehearses the
node-reward-bundle transition at height 100 after a reset.

### 2026-08-15 - docs(network): backfill adaptive networking changelog

Adds the three missing exact-title entries for adaptive-networking PRs #212,
#213, and #214. These entries document the original low-bandwidth settings,
three-strikes and chain-first behavior, and feedback-based QDN/GET_BLOCKS
adaptation separately from the later T7 correctness repairs.

### 2026-08-15 - docs: start ultra-review configuration and API hygiene tranche

Starts T9 with an approved activation-aware trigger-compatibility design,
explicit local-testnet trigger decisions, shared public-write route semantics,
and retrospective changelog entries for adaptive-networking PRs #212 through
#214. The base chain hash and current Previewnet trigger heights remain fixed;
implementation must preserve pre-enforcement mixed-version connectivity.

### 2026-08-15 - docs: complete ultra-review repository and API correctness

Records T8 complete in Core source, tests, and the local packaged artifact.
Archive discovery is crash-file-safe, retained CHAT fees round-trip exactly,
live private-group controls match history visibility, and malformed empty PEERS
messages fail at decode. The focused suite passed 80/80 and the clean package
passed 3,098 tests with 67 skips. This is not a release or deployment and does
not change consensus or network encodings.

### 2026-08-15 - fix(chat): gate websocket visibility lookups

Applies the cheap recipient and group match before opening a repository to
classify a live websocket notification. Each group subscriber therefore
consults persisted envelope visibility only for a message that could actually
belong to that subscription.

### 2026-08-15 - fix(network): reject empty PEERS messages

Rejects zero or negative PEERS entry counts at the message boundary because the
first entry is the protocol's mandatory sender-listen address. A defensive
chain handler guard disconnects malformed legacy or internally constructed
messages once rather than indexing an empty list and repeatedly logging an
exception.

### 2026-08-15 - fix(chat): filter live private control envelopes

Makes group-chat websocket notifications consult the same retained envelope
classification as history queries. Private key announcements, key requests,
and rotation controls remain stored and propagated but are no longer emitted
as user-visible live messages; lookup failure is handled fail-closed.

### 2026-08-15 - fix(chat): preserve stored transaction fees

Stores and restores the signed CHAT transaction fee in the node-local chat
index instead of reconstructing every retained message with a zero fee. The
idempotent current-schema migration gives existing retained rows a zero default
and preserves nonzero fees for every raw chat lookup without changing chain
consensus or the transaction format.

### 2026-08-15 - fix(archive): ignore temporary and malformed archive files

Restricts archive discovery to the exact numeric `start-end.dat` filename
written by Core and to regular files. Crash-temporary imports, partial files,
directories, malformed ranges, and overflowing heights are ignored instead of
crashing archive lookup or entering its cache.

### 2026-08-15 - docs: start ultra-review repository and API correctness tranche

Starts T8 with four bounded correctness repairs: ignore temporary or malformed
archive filenames, preserve the signed CHAT fee through chat-store persistence,
apply the history visibility rule to live group-chat websocket delivery, and
reject an empty PEERS message before indexing it. This boundary does not change
archive contents, network encodings, transaction rules, or consensus.

### 2026-08-15 - docs: complete ultra-review adaptive networking

Records T7 complete in Core source, focused tests, and the local packaged
artifact. QDN adaptation is isolated and coalesced by serving peer, QDN yields
only during genuine chain catch-up, GET_BLOCKS retries share a fixed deadline,
and ping tasks cannot overlap per peer. The combined suite passed 74/74 and the
clean package passed 3,092 tests with 67 skips. This is not a release,
deployment, or live mixed-speed network validation.

### 2026-08-15 - fix(network): serialize peer ping tasks

Allows only one ping task at a time for each peer and releases that guard after
success, timeout, disconnect, or interruption. A slow peer can no longer create
overlapping tasks that race the consecutive-miss counter or overwrite newer
round-trip state when the configured ping timeout exceeds the ping interval.

### 2026-08-15 - fix(sync): bound GET_BLOCKS retry time

Bounds an auto-degrading GET_BLOCKS batch to one shared deadline of at most two
configured response windows, including time spent queueing the request. A dead
peer can no longer multiply the full timeout across every halved batch size,
and shutdown or interruption cancels before another attempt. Existing archive
serving and the slow-sync fallback remain unchanged.

### 2026-08-15 - fix(qdn): isolate adaptive batching by peer

Gives each data peer its own QDN AIMD window, coalesces multiple expired chunks
from one peer into one loss per interval, and attributes successful delivery to
the serving peer. QDN now yields only for active synchronization or a vetted
fresh higher tip, so a synchronized node is no longer throttled merely because
it has fewer peers than the minting quorum.

### 2026-08-15 - docs: start ultra-review adaptive networking tranche

Starts T7 with four bounded networking repairs: isolate and coalesce QDN AIMD
feedback by peer, throttle QDN only during genuine chain catch-up, cap the total
GET_BLOCKS retry time, and permit only one ping task per peer. This boundary does
not change network encodings, chain validation, archive serving, or consensus.

### 2026-08-15 - docs: complete ultra-review transport privacy

Records T6 complete in Core source and local artifact validation. QDN file-list
requests, responses, ingress, and relays now scope addresses to the immediate
transport; HELLO routing identities follow the chain/data by IP/I2P matrix; and
online-account identity traffic remains on the chain layer. The focused suite
passed 89/89 and the clean package passed 3,077 tests with 67 skips. This is not
a release or deployment: mixed-version live testing and the Qortium Home legacy
identity migration remain release conditions.

### 2026-08-15 - test(qdn): cover I2P-to-IP relay privacy

Pins the original disclosure direction through the production response relay:
an I2P holder forwarded to a clearnet requester becomes addressless relay-only,
while an unusable direct-only reply is dropped. The mirrored request assertion
and isolated HELLO fixture keep the privacy matrix deterministic across tests.

### 2026-08-15 - test(network): close T6 privacy acceptance matrix

Exercises reward-identity migration through the production manager, initial
HELLO sanitization for all layer and transport combinations, and all four
chain-only online-identity message routes. Clarifies the compatibility comments
for data-layer I2P HELLO capabilities and chain-layer refreshes.

### 2026-08-15 - fix(qdn): preserve configured direct reachability

Uses the configured external IP for transport-scoped QDN advertisements before
peer observations populate the data network's runtime address. Production relay
tests also pin that cross-transport replies discard their direct route and that
direct-only replies with no usable route are dropped.

### 2026-08-15 - fix(network): keep minting identity traffic on chain layer

Ignores legacy online-account and node reward-bundle messages received through
the QDN data overlay. These identities remain available through the chain
network where they are produced and validated, preventing a data connection
from being used as a second cross-layer identity query path.

### 2026-08-15 - fix(qdn): scope file-list addresses to recipient transport

Builds QDN file-list requests and responses separately for each immediate peer.
Clearnet peers receive a direct address only when the data port is provably
reachable; I2P peers receive only the live data-layer destination. Incoming and
relayed addresses are parsed and retained only across the same transport,
cross-transport direct-and-relay replies become relay-only, and unusable
direct-only replies are dropped. Message IDs and wire formats remain unchanged.

### 2026-08-15 - fix(network): scope HELLO identities by layer and transport

Builds and sanitizes HELLO routing capabilities from both the connection layer
and its transport. Chain/IP peers receive only the direct QDN port, chain/I2P
peers only the chain I2P destination, data/IP peers no routing identity, and
data/I2P peers only the data I2P destination. All four retain the chain identity
triple, while legacy or malicious cross-layer address capabilities are stripped
without disconnecting the peer. Chain connections can no longer seed data-layer
I2P addresses.

### 2026-08-15 - fix(minting): persist reward identity beside active settings

Moves the local reward-node identity from a working-directory-dependent path to
the active settings directory so managed installation replacement does not
silently rotate a node's declared reward identity. On first use, Core copies a
valid legacy seed forward atomically with owner-only permissions while retaining
the old file for rollback; existing, corrupt, unreadable, non-regular, and
symbolic-link paths remain fail-closed. Qortium Home must preserve the legacy
file before replacing an older installation, and that separate integration is
tracked as a managed-release requirement.

### 2026-08-15 - docs: start ultra-review transport privacy tranche

Starts T6 with a deliberately narrow boundary: first make the reward-node
identity survive managed Core installation replacement, then scope QDN
file-list requests, responses, ingress, relays, and HELLO identity capabilities
by both connection transport and network layer. The work does not alter bundle
signatures, reward arithmetic, chain identity validation, peer admission, or
archive consensus rules.

### 2026-08-14 - docs(consensus): complete node reward bundle source validation

Records the completed local acceptance gate for Previewnet node reward bundles.
The focused feature and legacy reward matrix passed 96 tests, the exact shipped
transition regression passed at heights 99,989, 99,990, 99,999, and 100,000,
and the clean serialized package run passed 3,063 tests with 67 skips and no
failures or errors. The packaged JAR contains the new identity, bundle protocol,
selection, payout, and version-2 block paths; its embedded Previewnet config
schedules the first bundle-aware payout at height 100,000 while the generic
chain remains unactivated. Independent consensus, security, test-design, and
orphan-ordering reviews found no remaining source blocker. This records source
and local-artifact readiness only: release still requires exact-candidate
multi-node Previewnet testing and a coordinated rollout before capture height
99,990, or a move to a later batch boundary.

### 2026-08-14 - test(consensus): pin Previewnet node reward transition heights

Pins the shipped Previewnet transition at the exact four operational boundary
heights: legacy version 1 at 99,989, bundle-aware capture blocks at 99,990 and
99,999, and the first bundle-aware payout at 100,000. The regression also
proves that consensus rejects the opposite block representation on each side of
the boundary while retaining the existing locally derived height check.

### 2026-08-14 - feat(rewards): distribute batch rewards per node bundle

Switches bundle-aware batch payouts to one allocation per declared reward node
after deterministic account-overlap resolution and an entering-payout-state
eligibility check. Each surviving member receives
`floor(batchSize / survivingMembers)` raw block credit, account levels update
before the node is placed in its highest member's share bin, and share-bin
activation counts nodes rather than keys. Native rewards and fees divide in
order by bin, node, and member with integer dust left unassigned; each member's
existing external reward shares are then applied only to that member's slice.
Chains without asset `0` still advance raw credits and levels without creating
a monetary payout. Orphaning restores the prior trust snapshot before rebuilding
the payout plan, reverses balances while post-credit levels are still present,
and then removes each member's exact nonuniform credit. Legacy blocks retain
their existing reward and dust behavior.

### 2026-08-14 - feat(consensus): validate node reward bundle cohorts

Builds version-2 capture blocks from the bounded, eligible reward-node bundle
cache and commits both the canonical bundle payload and the exact unique member
set. Independent block validation checks canonical ordering, the shared
ten-minute epoch within a two-epoch block-time window, capture-height
eligibility, member and node signatures, MemoryPoW, and the exact flat-set
union. Bundle-aware payout blocks copy the selected capture block's count, set,
epoch, and payload byte-for-byte; reminting and block-minter signatures preserve
the complete commitment. Validation reuses one caller-owned MemoryPoW buffer,
and the local historical account index records absolute keys from the permanent
payload so later self-share changes cannot alter it. Legacy version-1 block
construction and validation remain unchanged; reward arithmetic is switched in
a later commit.

### 2026-08-14 - fix(minting): announce every eligible local key as one node bundle

Fixes the hidden two-key omission by producing a signed reward-node bundle from
every eligible self-share installed on one Core instance, while retaining the
two-key limit only for legacy flat announcements before activation. Incoming
bundles are chain-bound and fully checked for membership, trust, signatures,
and MemoryPoW before admission; copied-identity conflicts resolve
deterministically. Per-epoch caches, concurrent queues, scheduled validation
work, message threads, and relayed batches are all bounded so hostile bundle
traffic cannot grow memory without limit or monopolize verification workers.
Focused tests exercise real three-key production and the adversarial cache,
queue, eligibility, proof, routing, and load boundaries.

### 2026-08-14 - feat(rewards): plan per-node bundle payouts

Adds the deterministic payout planner that turns a committed bundle cohort into
one effective allocation per reward node. It resolves copied accounts using the
original declared bundle sizes before applying payout-height eligibility, drops
empty bundles without re-ranking overlap winners, and assigns each surviving
member `floor(batchSize / survivingMembers)` raw block credit. Focused tests pin
the 1, 2, 3, 100, 101, and 1024-member boundaries and the ordering between
overlap resolution and later eligibility filtering. Block processing is not yet
switched to this planner in this foundation commit.

### 2026-08-14 - feat(consensus): activate Previewnet node reward block format

Activates the bundle-aware block representation for Previewnet's capture window
beginning at height `99990`, leading to the first bundle-aware payout at height
`100000`. Version-2 blocks permanently store the canonical reward-node bundle
cohort, bind its shared epoch and complete bytes into the block-minter signature,
and retain that evidence during repository trimming; version-1 block bytes and
signatures remain unchanged. Configuration validation keeps the trigger on a
batch boundary and after legacy batch activation. This format foundation does
not yet change which bundles a minter selects or how rewards are divided.

### 2026-08-14 - feat(network): add signed online-account reward bundles

Adds the canonical network representation for a reward node to bind its online
minting accounts into one signed bundle. Every member signs the exact node,
network, timestamp, nonce, and full sorted membership commitment, and the
reward-node identity then approves those paired signatures, preventing relays
from regrouping observed account proofs. New bounded request and response
messages relay complete self-contained bundles, while strict size, count,
ordering, duplicate, truncation, and aggregate-work checks reject malformed or
excessive payloads before expensive verification. This protocol foundation does
not yet select bundles for blocks or change reward accounting.

### 2026-08-14 - feat(rewards): resolve duplicate node bundle members

Adds the deterministic payout resolver for an account declared in more than
one node reward bundle. The smallest original bundle retains the account, with
unsigned node-public-key order breaking equal-size ties; losing copies are
removed without circular re-ranking, empty bundles disappear, and results are
canonical regardless of input order. Focused tests pin overlap, tie, duplicate,
and order-independence behavior. Block reward processing is not yet switched to
this resolver in this foundation commit.

### 2026-08-14 - feat(minting): persist reward-node identity

Adds a dedicated persistent Ed25519 identity for binding one Core runtime's
minting keys into a signed reward bundle. The 32-byte private seed is created
atomically at a caller-selected runtime path, kept owner-only where supported,
and reused across restarts; corrupt, unreadable, non-regular, or symlinked
identity paths fail closed instead of silently rotating the node's reward
identity. Focused tests cover creation, concurrent convergence, permissions,
copying, signing, and failure cleanup. The identity is not yet used by block
consensus in this foundation commit.

### 2026-08-14 - docs(consensus): specify Previewnet node reward bundles

Records the approved Previewnet design for grouping every eligible minting key
on one Core instance into one node reward allocation, while allowing separate
Core instances to remain independent. It specifies persistent signed bundle
identity, deterministic duplicate-account handling, level-bin and batch reward
arithmetic, exact orphan symmetry, and the first bundle-aware payout at height
`100000` with capture beginning at `99990`. Implementation and activation will
ship together; if acceptance or rollout cannot finish before the capture
boundary, the payout height must be moved to a later batch boundary. This entry
does not claim release or deployment.

### 2026-08-14 - docs: complete ultra-review configuration coherence

Records completion of the generic-versus-Preview configuration repair. Bare
Core defaults no longer inject Previewnet peers, while new Docker volumes use
the canonical Preview participant profile and coherent `2489x` surfaces without
overwriting existing settings. The tracker records focused, Compose, full-suite,
diff, and independent-review evidence plus the legacy-volume and pre-T5 rollback
boundaries. No release, deployment, live-network, chain, checkpoint, or
consensus change is claimed.

### 2026-08-14 - docs(docker): clarify generic startup and rollback

Clarifies that fresh generic root-script starts no longer receive public
bootstrap peers, while Previewnet users should use its dedicated launcher or
Docker profile and other networks should select the peer layers they need. The
Docker rollback guidance now accounts for pre-T5 images' fixed `14891` health
check and explains how to preserve a T5 Preview volume without silently
changing its network identity or data.

### 2026-08-14 - fix(docker): harden first-run settings installation

Uses an exclusively created same-directory staging file before atomically
installing first-run Docker settings, preventing PID-namespace collisions or a
pre-created staging symlink from exposing partial data or overwriting another
file. Adversarial tests cover concurrent initializers, staging symlinks,
operator-owned settings symlinks, and temporary-file cleanup.

### 2026-08-14 - test(config): pin explicit Previewnet profiles

Adds a cross-profile invariant for the participant and both seed templates so
their Preview chain identity, test-network mode, `2489x` listener ports, and
separate nonempty chain/data seed lists cannot drift independently. This
protects the explicit profile contract after generic Java defaults stop
supplying Previewnet peers.

### 2026-08-14 - docs(preview): align documented outbound-peer target

Corrects the Preview participant guide and tester expectations to match the
tracked profile's existing target of eight outbound chain peers. This is a
documentation-only correction; peer-selection behavior and the live Previewnet
configuration are unchanged.

### 2026-08-14 - fix(docker): initialize new volumes as Previewnet

Makes the Docker distribution explicitly Previewnet: a missing settings file
is installed byte-for-byte from the tracked participant profile, and Dockerfile,
Compose, health, and example environment defaults use its `2489x` ports. An
existing settings path is never overwritten or merged, including empty,
malformed, or custom files. Existing generic `1489x` volumes remain unchanged
and must retain matching Compose port values or be deliberately migrated after
backup; no database or settings conversion is automatic.

### 2026-08-14 - fix(settings): separate generic defaults from Previewnet seeds

Removes Previewnet chain and data seeds from generic Java defaults so a bare
Core start keeps its default chain identity without silently dialing another
network's peers. Explicit Previewnet participant and seed profiles retain both
seed layers and their existing `2489x` ports; remembered and operator-configured
peers are not purged. No chain configuration, network identity, checkpoint, or
consensus rule changes.

### 2026-08-13 - docs: start ultra-review configuration coherence tranche

Starts the bounded repair of mismatched generic, Docker, and Previewnet network
settings. Generic Core will retain its default chain identity without silently
dialing Previewnet seeds, while a newly initialized Docker volume will receive
an explicit tracked Previewnet profile and matching `2489x` ports. Existing
container settings remain operator-owned and are never overwritten; this
tranche changes no live network, checkpoint, feature trigger, or consensus rule.

### 2026-08-13 - docs: complete ultra-review hosted bootstrap retirement

Records completion of the hosted whole-database importer retirement with exact
focused, clean full-suite, packaged-artifact, rollback, and independent-review
evidence. The tracker distinguishes the retained checkpoint-anchored peer
archive fast-sync from the removed hosted path, documents the managed versus
unmanaged rollback boundary, and preserves follow-ups for copy-isolated local
export plus stale controls in external node and CLI tools. No release,
deployment, hosted service, or new signing authority is claimed.

### 2026-08-13 - fix(bootstrap): make local export restoration fail closed

Guarantees that local archive creation releases the blockchain lock and attempts
operation-directory cleanup even if restoring node-local data fails. Restoration
errors now fail the export instead of returning success after potentially
losing minting or trade-bot records. Tests capture block and archive state before
export, verify exact state afterward, exercise an injected restoration failure,
and cover the remaining archive-fast-sync eligibility gate.

### 2026-08-13 - fix(bootstrap): isolate local export temporary files

Limits local archive creation cleanup to its own operation-specific temporary
directory instead of deleting the repository parent's entire shared `tmp`
tree. The unnecessary five-second cleanup delay is removed, checksum files are
always truncated before rewriting, and regression coverage verifies unrelated
temporary files plus live block, archive, and minting-account state survive the
export.

### 2026-08-13 - fix(settings): keep hosted bootstrap retired on rollback

Forces both legacy hosted-bootstrap controls to `false` and an empty host list
in every managed runtime profile, even when an operator previously set unsafe
values. Generated template snapshots omit both names so a complete rollback to
older Core and merge logic preserves the safe values as local overrides. The
same snapshot construction retains the existing rollback protection for the
two retired peer-claim orphaning controls.

### 2026-08-13 - security(bootstrap): retire hosted database replacement

Removes the inherited hosted whole-database downloader and every automatic,
tray, helper-process, and repository-replacement path that could invoke it.
Legacy settings now parse as inert compatibility inputs, the authenticated
admin route returns a deterministic retirement error, and fresh nodes continue
through checkpoint-anchored peer archive fast-sync or normal synchronization.
Local archive creation and current-repository validation remain available; no
new signing key, publisher, hosted service, or archive replay rule is added.

### 2026-08-13 - docs: start ultra-review legacy bootstrap retirement

Starts the bounded removal of the dormant hosted whole-database bootstrap
importer. Qortium operates no servers for that inherited path: fresh nodes use
peer-served archive chunks whose content is checked and whose replay is anchored
to a release-pinned checkpoint. The tranche will therefore remove destructive
hosted download/replacement entry points and make their legacy settings inert
without introducing another signing key, publisher role, network service, or
change to checkpointed archive replay.

### 2026-08-13 - docs: complete ultra-review watchdog retirement tranche

Records the completed security decision to remove automatic peer-claim
orphaning instead of building a second chain-reorganization path. The tracker
now marks that finding complete, records the adversarial, rollback, focused,
full-suite, and independent-review evidence, and preserves a separately
unassigned hardening item for failure atomicity in normal fork adoption. No
release, deployment, or live-network verification is claimed.

### 2026-08-13 - fix(settings): keep retired orphan flags disabled on rollback

Extends managed-settings rollback protection to both retired peer-claim
orphaning keys. A local `true` value for either name is forced to `false`, and
both keys are omitted from the template snapshot so an older merger preserves
the safe runtime values as local overrides instead of reviving the former
development experiment after a downgrade.

### 2026-08-13 - security(sync): retire peer-claim orphaning

Removes the automatic path that could discard confirmed local blocks from peer
height, freshness, quorum, and archive-capability claims. The old setting names
remain accepted only as permanently disabled compatibility inputs, every public
and development profile declares them false, and managed rollback continues to
preserve both safe values across older releases. The corrected recovery policy
and normal synchronizer already retry and adopt a valid higher chain; no
replacement reorg path, chain-selection rule, release, or deployment is
introduced here.

### 2026-08-13 - docs: start ultra-review watchdog evidence redesign

Starts the separately bounded design review of the disabled peer-claim
orphaning experiment. Locally anchored alternative-block evidence was the
initial candidate, but the review was required to prefer retirement if normal
synchronization already handled the motivating case more safely. It did not
enable the mechanism in public profiles, change normal block validity or chain
weighting, or authorize a release or deployment.

### 2026-08-13 - fix(sync): contain recovery and genesis fork hazards

Completes the second ultra-review remediation tranche without changing block
validity or chain weighting. Peer-claim orphaning is now disabled in public
profiles and confined to an explicit test-network experiment, including safe
managed-settings rollback; recovery mode exits as soon as a recent peer returns
outside stale-chain catch-up; and a genesis-only node defers competing block-2
minting while remaining able to discover and sequentially validate a live
higher chain. The advertised peer tip remains unverified, so the watchdog's
evidence model is still scheduled for redesign rather than treated as trusted.

### 2026-08-13 - test(sync): cover recovery entry state transitions

Adds explicit state-machine coverage for the recovery path that was preserved
by the mixed-peer exit repair. Tests now prove that losing every recent peer
first records unavailability, enters recovery only after the configured timeout,
and leaves existing recovery state untouched when no handshaked peer exists, in
addition to the fresh-only, stale-only, and mixed-peer exit cases.

### 2026-08-13 - fix(sync): allow genesis discovery before signer state exists

Keeps a genesis-only node able to synchronize after it defers minting to an
advertised higher tip. The latest peer minter may have created its self-share
after genesis, so the local repository cannot pre-validate that tip signer yet;
Core now retains such peers only at genesis and validates every downloaded block
sequentially as the required account state is established. Post-genesis signer
filtering remains unchanged, and wording now distinguishes a non-null advertised
signature field from a cryptographically validated chain claim.

### 2026-08-13 - fix(settings): preserve watchdog disablement across rollback

Keeps the legacy peer-claim watchdog explicitly disabled even when an operator
rolls back both Core and its managed settings template. Generated runtime files
retain the legacy `false` value while template snapshots intentionally omit that
key, causing older merge logic to preserve the safe value as a local override
instead of silently restoring its former default-on behavior. Profile tests now
verify both the current development flag and the legacy downgrade guard.

### 2026-08-13 - fix(minting): defer genesis minting to a fresh higher peer

Prevents a fresh or restored genesis-only node from creating a competing block
2 when a current-version peer advertises a recent higher tip with a non-null
signature field. The claim remains unverified and only defers local minting;
normal synchronization retrieves and sequentially validates the advertised
chain. Equal-height, stale, missing-signature, and obsolete peer claims do not
trigger the brake, preserving delayed launch of a genuinely new network. Block
formats and validation rules are unchanged.

### 2026-08-13 - fix(sync): exit recovery mode when a recent peer returns

Restores normal synchronization policy when a recent eligible peer is available
outside the separate stale-chain catch-up state. A mixed fresh-and-stale peer set
previously left recovery mode permanently active, continuing to relax peer-age
and minting safeguards. Core now evaluates a separate recent-peer view, exits on
the fresh peer, and removes stale peers from that same synchronization attempt
while preserving all-stale recovery and the separate stale-chain catch-up path.

### 2026-08-13 - security(sync): disable peer-claim recovery watchdog by default

Stops peer-advertised height and archive claims from authorizing automatic
orphaning in generic or Preview configurations. The former default-on setting
is now ignored, managed profile upgrades force its legacy value to `false` for
downgrade safety, and all Preview templates explicitly stay disabled. The
existing experiment remains available only through a newly named, deliberate
local test-network opt-in so its orphan-selection design can be replaced
separately without silently discarding confirmed blocks in public profiles.

### 2026-08-13 - docs: start ultra-review recovery containment tranche

Advances the tracked Core review work to its second bounded tranche after the
first consensus repair was accepted. This tranche is limited to restoring
normal recovery-mode exit when a recent peer returns, preventing a genesis-only
node from minting beside a live higher chain, and making peer-claim orphaning an
explicit development-only opt-in. It does not redesign orphaning, change block
validity or chain weighting, or authorize a release or deployment.

### 2026-08-13 - fix(at): use local height for chain-query activation gates

Makes the three AT chain-query activation checks follow the block height Core
derives from its own repository rather than the height claimed by an incoming
block. A peer can no longer make trust-status, balance, or AT code-hash queries
appear active early, or make an active query appear unavailable, by supplying a
different unsigned height. Boundary tests now exercise both hostile mismatch
directions for every affected query while the existing bytecode tests continue
to cover normal pre-activation and activation behavior.

### 2026-08-13 - docs: refine ultra-review tranche boundaries

Clarifies the ultra-review execution plan after an independent plan audit. The
recovery tranche now explicitly owns genesis-height mint deferral and treats
coordinated rollout as a release condition rather than a code dependency;
Docker configuration has one owner; keystore permissions have a separate local
secret-file tranche; and the first consensus repair requires both hostile
height-mismatch directions for all three affected AT queries.

### 2026-08-13 - docs: track ultra-review remediation plan

Records the independently verified 2026-08 Core review as a durable execution
plan instead of leaving the findings in a private review transcript. The plan
preserves all fifteen capped findings and seven lower-severity items, corrects
the public-write path claim that does not reproduce against the shipped handler
chain, groups the accepted work into small dependency-aware tranches, and sets
explicit tests and review gates before any item can be marked complete. The
first authorized tranche is limited to the AT chain-query activation-height
consensus repair; later recovery, bootstrap, transport, networking, repository,
Docker, and configuration work remains planned or decision-gated.

### 2026-08-12 - Add feedback-based QDN batching and GET_BLOCKS auto-degrade (adaptive networking tranche 2) (#214)

Adds feedback-based QDN batching and automatic GET_BLOCKS degradation for
constrained links. QDN uses validated arrivals and expired requests to adjust
its bounded batch window, while fast synchronization halves timed-out block
batches and recovers after success. Both behaviors have explicit opt-outs and
change no consensus or wire format; later T7 repairs made their accounting
per-peer/coalesced and bounded total retry time.

### 2026-08-12 - Add adaptive networking: three-strikes ping policy and chain-first QDN yielding (#213)

Makes slow links tolerate consecutive ping misses before disconnecting and
caps QDN chunk batches while chain catch-up needs priority. Settings retain an
instant-disconnect compatibility option and bounded QDN progress. Later T7
repairs made the catch-up signal quorum-independent and serialized ping tasks.

### 2026-08-12 - Add low-bandwidth networking knobs: ping/QDN/block-sync timeouts and batch sizes (#212)

Introduces validated operator settings for ping, QDN request, block response,
and QDN batch timing while keeping the old constants as defaults. The operator
guide records a constrained-link profile; these settings are local networking
policy and do not change consensus or message formats.

### 2026-08-12 - feat: add the API-key-protected /admin/dbpool endpoint

Completes the accepted Qortal 6.1.9 triage worksheet. Node operators who
enable connection-pool monitoring can now read the tracked pooled-connection
states over GET /admin/dbpool; without monitoring enabled the endpoint
returns an empty list. Unlike upstream Qortal's version, the endpoint
requires the API key because it exposes connection allocation state,
owning-thread identity, and timestamps. This was the only portable delta
left from 6.1.9 - a line-by-line comparison verified the database query
optimizations, cleanup throttle, and cache configuration were already
present in Qortium.

### 2026-08-12 - docs: add Qortal 6.1.9 upstream comparison

Added an inventory of the upstream Qortal changes between the 6.1.8 and 6.1.9 release points, in the same neutral style as the earlier comparisons. 6.1.9 adds no feature trigger and touches no chain configuration; it is a local database/QDN follow-up, and most of its HSQLDB cache, storage-info, and arbitrary-query work is already present in Qortium through earlier ports and independent changes. The document records each change's review bucket, where Qortium's code already diverges, and a proposed triage worksheet pending owner decisions - the notable proposed skip is the upstream multi-file service redefinition, which conflicts with Qortium's intentional typed multi-file services and single-blob private encryption.

### 2026-08-10 - docs: record August dependency updates

Records five maintenance updates that were merged from Dependabot without
modifying the bot-authored pull requests. Core now uses Jetty `12.1.12`, Swagger
JAX-RS `2.2.53`, and Netty `4.2.17.Final`, bringing upstream fixes for HTTP and
schema handling, TLS and buffer cleanup, compression, and memory management.
The repository's CodeQL action is now `4.37.6` and its OSV Scanner actions are
`2.5.0`, keeping the security workflows current. These dependency-only updates
do not change Qortium consensus rules, chain configuration, transaction formats,
public APIs, or runtime settings.

### 2026-08-10 - fix: refill data peers below the configured minimum

The data network now treats a peer count below `minDataPeers` as degraded instead of
considering any single surviving connection sufficient. If every otherwise suitable
peer is still inside its connection-failure backoff, Core retries one configured or
previously successful candidate per minute until the minimum is restored. At or above
the minimum, the normal longer I2P backoff remains unchanged. This prevents a brief
I2P outage from leaving an otherwise healthy node stranded at one data peer for up to
fifteen minutes, without creating a rapid retry loop against unavailable destinations.

### 2026-08-06 - fix: require wallet-capable Electrum servers

Foreign-chain servers are now accepted only after they prove that they can
return both transaction history and unspent outputs, rather than merely a
chain height. The server-list refresh tool applies the same check. Wallet
history discovery also reports server failures instead of presenting them as
an empty wallet, preventing a broken server from looking like a valid
zero-activity account.

### 2026-08-05 - test: protect optional asset balance API contract

Home and other API clients can ask for either the chain's native balance or a
specific asset through the same account-balance endpoint. The API description
now states that omitting `assetId` selects the native asset and supplying it
selects an existing asset. Focused tests protect the omitted, explicit-native,
non-native, and unknown-asset cases so future Core changes cannot silently
break the wallet bridge contract.

### 2026-08-05 - fix: keep the synchronizer alive when a peer's chain tip vanishes

A node stopped following the chain while still looking perfectly healthy:
it held twelve peers, kept serving QDN, and reported itself only "behind"
in its status, but its block height never moved again until it was
restarted. The cause was a single unexpected error inside the thread that
does the synchronizing. That thread's main loop was written so that any
unforeseen error ended the loop entirely, and the thread then quietly went
away for the rest of the node's life. Nothing else noticed, because every
other part of the node carried on as normal.

The error itself came from a peer whose advertised chain tip disappeared at
exactly the wrong moment. The node picks which peers are worth syncing with
by first discarding any peer whose tip it doesn't know, and then reading
that tip a moment later. In between those two steps, an incoming update
carrying no blocks at all could wipe out what we knew about a peer, so the
second step found nothing where it expected a tip and failed.

Three things changed. An empty update no longer erases a chain tip we
already know, which removes the race at its source. Every place that reads
a peer's chain tip now copes with it being absent, skipping that peer for
the round instead of failing. And the synchronizer's main loop now treats
an unexpected error as costing one cycle rather than the whole thread, so
a future surprise of this kind means a logged blip and a retry a second
later, not a node that silently stops following the chain until someone
notices and restarts it. Shutdown still stops the loop immediately as
before.

### 2026-08-03 - fix: stop serving stale QDN app versions after a synced-in update

A user whose node was fully synced past the Node 1.4.4 publish still saw
the old 1.4.3 app for hours, until a Core restart fixed it. Two bugs
combined: first, when an updated resource's transaction arrived inside a
synchronized block (rather than through this node's own unconfirmed pool),
Core only cleared the resource's built cache if it already had the new
data files at that exact moment - usually it doesn't yet, so nothing was
cleared. Second, the one-hour window during which Core trusts a built
resource without checking for newer versions was extended by every access,
so clicking the app again and again kept the stale copy alive forever.
Now every new transaction clears the built cache regardless of whether the
files have arrived yet, and the trust window is only started by a real
freshness check, never extended by rate-limited access.

### 2026-08-03 - test: never roll a zero sale price in the name buy/sell tests

Two of the name buy/sell tests picked a random re-sale price between 0 and
999, but a zero-price open-market sale is deliberately rejected by the
validator, so about one run in a thousand failed with INVALID_AMOUNT for no
real reason (it hit today's full-suite run). The tests now roll 1 to 1000,
matching how their setup already picks the first sale price.

### 2026-08-03 - test: make the zip-escape and compression-benchmark tests deterministic

Test-only reliability fixes found while validating the 1.6.3 release. The
three zip-escape tests asserted that no file had escaped into the shared
system temp folder, so any leftover file there from unrelated software made
them fail forever on that machine; they now check inside a fresh private
folder each test owns. The serialization benchmark generated a random number
of accounts that could be zero, which crashed the compression library; it
now always encodes at least one. One stale code comment still describing the
old six-hour retry backoff was updated to say thirty minutes.


### 2026-08-03 - chore(release): prepare Core 1.6.3

Marks the version for the next preview release. Since 1.6.2 this is a
network-health release, driven by a live support session with a stuck new
node: fresh installs can sync past the height-30,000 checkpoint again
(serving nodes now answer from their block archive), QDN downloads no longer
sit at "0/1 chunks" for hours (working retry schedule, relay fallback,
longer I2P connection window), both transports keep a fair share of
connections so home users get incoming peers whatever their preference
order, the UPnP setting is changeable from the settings screen, and nodes
behind home routers stop advertising unusable return addresses. Nodes stuck
at 30,000 need no action — they catch up on their own once their peers run
this version. There is no on-chain auto-update for this release.

### 2026-08-03 - fix(settings, qdn): UPnP toggle from the UI, honest download return address

Two small quality fixes rolled into 1.6.3. First, the UPnP setting can now be
changed from the node settings screen like the other connection options — it
previously required hand-editing the settings file, which was exactly the
hurdle a non-technical user hit during this week's support session (a restart
is still needed for it to take effect, and the UI says so). Second, when a
node behind a home router asked the network for a file, it introduced itself
with a broken return address (the literal text "null" plus a port number),
which every receiver silently threw away; it now introduces itself the same
honest way it answers others — with its IP only when that IP is provably
reachable, otherwise its I2P address, otherwise nothing.

### 2026-08-03 - fix(net): give both transports a fair share of connections

Fixes the puzzle where switching I2P to "preferred" made peer counts go UP.
The transport preference was winner-take-all: as long as even one direct-IP
candidate existed, a node would never dial I2P at all. For someone behind a
home router without working port forwarding that was disastrous — their I2P
address (the only address other people can actually reach) was never shared
with the network, because it only spreads over I2P connections, so they got
no incoming connections on either transport. Three changes: every node now
keeps a couple of connections on its non-preferred transport, so both of its
identities stay alive on the network; the node no longer tears down a working
I2P connection just because an unverified direct address for the same peer
looks available; and when answering "who has this file", a node only
advertises its IP address if that address is provably reachable — otherwise
it advertises its I2P address, so downloads no longer dead-end on a home
router's closed port. Together with today's download fixes, this should
noticeably improve both peer counts and QDN reliability for home users,
whatever their transport setting.

### 2026-08-03 - fix(qdn): keep retrying stalled downloads and fall back to relays

Fixes the "0 of 1 chunks for hours" problem with QDN downloads. Three changes
work together. First, the retry schedule for finding who holds a file had a
broken middle tier (a condition that could never be true), so any download
that failed its first half hour of attempts dropped straight to one retry
every six hours; the middle tier now works and the worst case is one retry
every thirty minutes — and any sign that a holder is out there resets the
schedule back to once a minute. Second, when a holder said "connect to me
directly" the node threw away the alternative of fetching through the peer
that relayed the answer; now it remembers that relay option and uses it if
the direct connection fails, instead of losing the chunks until the next
retry round. Third, connections to holders over I2P were cut off after 12
seconds, which is shorter than a normal I2P connection takes to open; they
now get 90 seconds. Downloads that used to sit at "0/1" for hours or days
should now come through in minutes.

### 2026-08-03 - fix(sync): serve archived blocks to syncing peers

Fixes the bug that left every fresh node stuck at the checkpoint (height
30,000) — or at height 1 with fast-sync disabled. Long-running nodes move old
blocks from their working database into a compact archive file and then delete
the originals. The bulk block-serving path used during sync only looked in the
working database, so once the network's serving nodes had archived past the
checkpoint (which happened on 2026-07-21), they answered every catch-up request
with a well-formed empty reply, and newly installed nodes could never get past
it. Serving nodes now read archived blocks straight from the archive file when
the working database no longer has them. Two more layers of protection come
with it: the single-block serving path had an impossible version check that
stopped it ever using the archive (now corrected), and a syncing node that
receives an empty bulk reply from a not-yet-updated peer now retries the same
stretch block-by-block instead of giving up. A stuck node needs no action once
its peers update — it will catch up on its own.

### 2026-07-30 - chore(release): prepare Core 1.6.2

Marks the version for the next preview release. Since 1.6.1, automated
transactions on a chain without a native coin can actually run: from scheduled
activation height 80,000 the runtime charges no per-step fees while the native
asset does not exist, so already-deployed ATs — and their queued incoming
messages — start executing on their own at that height. Because this changes
what every node must agree on, all minting nodes must run this version before
the activation height. The node's API now publishes an automated transaction's
address as `atAddress` in every response, rejects malformed AT addresses
instead of answering "nothing found", and answers a missing AT's data cleanly.
Public gateway pages receive the measured size of the bytes actually
delivered rather than a header that can go stale, so pointer-based avatars no
longer vanish for gateway visitors. Resource-list startup now skips a single
malformed file instead of failing entirely, and the Electrum TLS fingerprint
store — the node's trust-on-first-use record — moved to its own cross-chain
directory with a migration that never discards existing pins.

### 2026-07-30 - fix(at): waive AT step fees when the chain has no native asset

An earlier change made it possible to deploy an automated transaction (AT)
that works in an ordinary asset on a chain that has no native coin — but the
runtime half was missing: before every execution round the node still checked
that the AT could pay per-step fees in the native coin, and still billed those
fees against the AT's native balance. On a chain where the native coin does
not exist, nothing can ever fund that balance, so a deployed AT sat idle
forever without reporting any error. From a new scheduled activation height
(80,000 on Previewnet), a chain whose native asset does not exist simply
charges no step fees, so these ATs can run. Chains that do have a native
asset keep charging fees exactly as before, and all blocks from before the
activation height replay unchanged. ATs deployed while the bug was live —
including their already-confirmed incoming messages — start executing on
their own at the activation height, with nothing to resend. Because this
changes what every node must agree on, all minting nodes need to run this
version before the activation height.

### 2026-07-30 - fix(api): publish the AT address as atAddress everywhere

The same piece of information — an automated transaction's address — was
published under three different names depending on which response you asked
for: `aTAddress` on a DEPLOY_AT transaction, `ATAddress` when fetching an AT,
and `atAddress` on AT map reads and in every other part of the node's API. The
inconsistency was inherited from Qortal and had been there for years. It is the
kind of difference that produces no error and no warning: a program reading
`atAddress` from a DEPLOY_AT transaction simply saw nothing, and could report a
deployment as failed when it had in fact succeeded. That is exactly what
happened while deploying the first automated transaction on Previewnet.

Every response now uses `atAddress`. Tests check the published names directly,
so a future rename cannot quietly change the API again.

Two related faults are fixed at the same time. Asking the node about an AT did
not check that what it was given even looked like an AT address, so any
mistyped or invented address answered "nothing found" — indistinguishable from
a real answer about a real address, and easy to mistake for proof that no
automated transactions existed at all. Malformed addresses are now rejected as
invalid, while a well-formed address with no AT still answers "nothing found",
as before. Asking for the stored data of an AT that does not exist previously
produced an unexplained server error, and now answers "nothing found" too.

Programs reading the AT address from a DEPLOY_AT transaction or from an AT
lookup must use `atAddress`. Anything reading the old names should accept
either name while nodes on older versions remain in use.

### 2026-07-29 - fix(crosschain): preserve Electrum TLS pins during store migration

Moving the Electrum TLS fingerprint store out of the resource-list directory
now leaves its old copy intact if the move cannot be completed. Those
fingerprints are the node's persistent trust-on-first-use decisions, so
deleting them would make the node trust whatever certificate it saw on the
next connection. Regression tests now prove successful migration keeps every
pin, failed migration preserves the original store, and an unrelated JSON
object cannot prevent valid resource lists from loading.

### 2026-07-29 - fix(list): don't let one malformed json file break ResourceListManager

Resource-list startup now skips one malformed or unrelated file instead of
letting its parsing exception prevent the entire list manager from starting.
The Electrum TLS fingerprint store, whose JSON-object format exposed this
collision, now lives in a separate cross-chain directory and migrates from its
old location when possible. This restores QDN block and follow lookups,
including the QDN status lookup used by the Core update endpoint, on affected
nodes.

### 2026-07-29 - fix(gateway): report measured byte length from the read-only bridge

The read-only bridge that public gateway pages use to fetch avatars and node
API data reported the size a response *claimed* to be (its HTTP header)
instead of the size of the bytes it actually delivered. Those two numbers can
differ when something between the node and the page — a browser or a reverse
proxy — decompresses the response while the original header survives. Apps
that check the reported size against the bytes they received, as Qortium
Chat's avatar display does, would then silently discard a perfectly good
image, making every pointer-based avatar vanish for gateway visitors. The
bridge now always reports the size it measured from the delivered bytes and
uses the header only as an early check to skip downloads that announce
themselves as too large. Home's two copies of the same bridge are getting the
identical fix separately. Found in the 2026-07-29 Qortium Chat delta audit.

### 2026-07-28 - chore(release): prepare Core 1.6.1

Marks the version for the next preview release. Since 1.6.0, chain and QDN
peer maintenance now share a safe, activity-aware schedule, protect useful and
in-flight connections, rotate only replaceable outbound peers, and enforce the
QDN data layer's own configured capacity. Large encrypted QDN resources decrypt
with bounded memory, outbound chunk traffic has per-peer byte and message
limits, and authenticated publishing canonicalizes local paths while returning
clear errors for invalid sources and overlong identifiers. Public gateways can
resolve an unambiguous non-default resource from a short address, render
identifier-based sites with the correct base path, expose faucet status from AT
map values, and document the current pointer-aware avatar bridge. The release
also hardens listener-port validation, HTML detection and large/range render
edge cases, along with routine dependency updates.

### 2026-07-28 - docs: describe pointer-aware QDN avatars

The Q-Apps developer guide still described the old Qortal convention where an account's avatar is whatever image sits at a well-known thumbnail address under their name. Qortium replaced that with explicit on-chain avatar pointers some time ago, so the guide now explains the current model: apps ask the host for an account or group avatar through the bridge, receive bounded image bytes with a pending/legacy status where relevant, and never reconstruct avatar addresses by hand. The old avatar examples were reworded to use neutral app-owned images so they no longer teach the outdated pattern. Documentation only — no behaviour changes.

### 2026-07-28 - fix(gateway): render the identifier after the name in the base href

Published gateway sites and apps load their images, styles, and scripts relative to the page's base address. For any resource published under an identifier, the gateway was writing that address with the identifier and the name the wrong way round, so every one of those files was requested from an address that does not exist and failed to load. The address is now written in the same `/{service}/{name}/{identifier}/` form the gateway itself reads back, so those files load. This was most visible for the shorthand addresses added the day before, which returned a page whose content could never appear.

### 2026-07-27 - feat(gateway): resolve bare QDN paths to a singleton non-default identifier

The public QDN gateway now serves a resource for a bare `/{service}/{name}` request even when it was only published under a single non-default identifier, matching the convenience Home and Explore already offer. A default resource still always takes precedence when one exists, and the gateway leaves the request unresolved rather than guessing whenever a name has zero or more than one non-default identifier, so ambiguous or missing resources behave exactly as before. Explicit identifiers in the URL and multi-segment paths under a name are unaffected.

### 2026-07-24 - fix(qdn): stream large AES-GCM resource decryption

Large QDN resources now decrypt with bounded memory instead of allowing the Java cryptography provider to retain the entire resource in one growing heap buffer while it verifies the authentication tag. Core keeps the existing encrypted-resource format and writes tentative plaintext only to a private temporary file, deleting it on any authentication or processing failure and exposing the result only after the final tag succeeds. A constrained-heap regression test proves a 512 MiB encrypted resource can be decrypted in a 96 MiB child JVM.

### 2026-07-24 - fix(network): bound outbound QDN bytes per peer

Each peer can now retain at most 16 MiB and 256 messages of serialized QDN chunk data across its outbound queue and the chunk currently being written to the socket. Admission and release are atomic across the parallel QDN sender threads, and capacity is returned exactly once after a completed write, rejected or failed send, queue drop, or disconnect. A slow QDN consumer therefore applies backpressure within a small bounded footprint instead of letting the 2,000-message queue retain roughly a gigabyte or fill with tiny chunks, leaving most entries available for chain and control messages. Publisher-push chunks requested through QDN's OFFER/WANT exchange remain lazily loaded and retry bounded peer admission until accepted or the peer disconnects. Their upstream lazy factories have a separate 10,000-item per-peer budget matching the public WANT protocol limit, while ordinary lazy factory work now honors the send manager's documented 2,000-message ceiling. Reliable deduplication uses the resource signature and chunk hash together, so an exact duplicate is rejected without conflating identical hashes belonging to different signed resources. Raw-hash queue visibility is reference-counted and follows pipeline ownership instead of expiring active work by age. This explicitly bounds total lazy metadata at about 12,000 items per peer without truncating one maximum-sized valid WANT. The reliable budget is aggregate per peer, so simultaneous valid WANTs share its available capacity. Protocol-oversized messages and post-shutdown work are not retained.

### 2026-07-24 - fix(api): canonicalize authenticated QDN publish paths

Path-based QDN publishing remains available to API-key-authorized local clients, but the selected file or directory is now resolved to its canonical, existing filesystem path before Core checks or processes it. This prevents traversal and alias components from propagating through the publishing pipeline while preserving stable missing, unreadable, invalid, and inaccessible path errors.

### 2026-07-24 - fix(api): clarify QDN publish input errors

QDN publishing now rejects identifiers over the 64-byte UTF-8 transaction limit before any data is staged or an unsigned transaction is built, clearly naming both the field and limit; malformed Unicode input receives a stable client error too. Local publish sources that are missing, unreadable, or not valid filesystem paths now return a stable client-facing API error instead of a generic repository failure containing a raw local path. This applies consistently to path, streamed, base64, ZIP, string, chunked, and transaction-JSON publish routes.

### 2026-07-24 - test(render): cover HTTP byte-range edge cases

Adds render-path checks for empty files, complete-file suffix requests, a sparse file larger than the integer content-length limit, the largest valid range end, overflowing range values, and reversed bounds. These tests lock down the exact status, range headers, advertised length, and bytes a browser or media player receives at the edges of QDN's seeking contract.

### 2026-07-24 - fix(render): detect HTML extensions case-insensitively

Rendered QDN documents with uppercase or mixed-case `.HTML` and `.HTM` extensions now take the same safe rewrite path as lowercase files, so a publisher's filename casing cannot accidentally make a document behave like a raw asset.

### 2026-07-24 - fix(settings): reject colliding listener ports before startup

Core now checks the resolved API, chain-peer, and QDN data listener ports together before it starts any service. A hand-edited settings file or a settings update can no longer accidentally reuse a port that was supplied by a network default, avoiding a node that starts only partly before one listener fails to bind. The error names both conflicting settings and the port to change, and an explicitly configured API port is now checked for the normal valid port range too.

### 2026-07-23 - fix(network): make peer rotation safe and activity-aware

Makes the controller's existing two-minute startup delay and 90-second
maintenance cycle the single schedule for both peer networks. Chain diversity
rotation now considers only replaceable outbound peers and preserves fixed,
synchronizing, low-total-peer, and low-outbound-peer connections. Data peers
rotate by meaningful QDN payload inactivity instead of a fixed 30-minute
connection age, while active requests, relays, queues, output, and prefetch work
are protected. Routine file-list gossip does not keep every data peer young.
Each layer can voluntarily rotate at most one peer per pass, and a soft
ten-minute reconnect preference gives another endpoint an opportunity without
stranding thin or I2P-only nodes.

Adds clear startup validation and the `maxDataPeerIdleTime` setting. The old
`maxDataPeerConnectionTime` name remains a warned compatibility alias for one
release, conflicting values are rejected, and diagnostics expose the effective
value and source. Peer-age and QDN-idle decisions now use monotonic elapsed
time. Previewnet lifetime configuration and the separate data-capacity contract
are described in their own entries.

### 2026-07-23 - fix(network): bound QDN data-peer admissions by their own capacity

QDN connections now use `maxDataPeers`, rather than the chain peer limit, as one clear startup capacity: the data network keeps its configured completed peers plus one tightly controlled handshake slot for a proven duplicate or correct-direction replacement. Incoming TCP, I2P, ordinary outbound, and on-demand QDN connections share that bound, so a connection flood cannot build an unlimited temporary peer queue before periodic cleanup. A new unrelated peer is declined when the data layer is full instead of displacing a working connection, and peer diagnostics now show the live data capacity and any provisional admission.

### 2026-07-23 - preview: set finite chain peer rotation lifetime

Makes the participant and both seed profiles explicitly use the production-like randomized two-to-six-hour chain-peer lifetime instead of the inherited effectively permanent testnet override. This configuration must not be packaged or deployed until P-CORE-35's outbound-only voluntary-rotation policy has merged and passed local acceptance for inbound and low-peer safety; the operational rollout then remains phased, one node at a time.

### 2026-07-23 - fix(gateway): expose the public avatar bridge actions

Brings QDN apps opened through a Core-hosted public gateway in step with
Qortium Home by adding the read-only account and group avatar actions to the
gateway bridge and its advertised action list. Gateway apps now receive the
same bounded base64 image response, pointer metadata, loading state, and legacy
fallback as Home without gaining signing, account, or cross-origin access. An
account address remains mandatory because a public gateway has no selected
wallet.

### 2026-07-23 - refactor(avatars): make avatars a plain resource pointer, not a pinned signature

Supersedes the first avatar design below before it activates. An account or
group avatar is now a plain pointer to a public single-file QDN resource:
service, registered name, and optional identifier. The pointer may target a
resource controlled by someone else, so an avatar designer can update the
image by republishing that resource without requiring another avatar
transaction. Authorization to set an account or group avatar is unchanged.

Core stores and signs the resource tuple directly, resolves its latest revision
when the image is requested, and checks the 500 KB limit and supported raster
image format at serve time. Short revalidation caching replaces the old
year-long immutable cache. The transaction wire limits are enforced in UTF-8
bytes, unknown service IDs are rejected during decoding, and group rollback
coverage now protects avatar chains that cross group updates and clears.

### 2026-07-23 - chore(release): prepare Core 1.6.0

Marks the version for the next preview release. Since 1.5.1 the node gained
plain QDN resource-pointer avatars for accounts and groups; a major expansion of the
automated-transaction engine, including version-3 ATs with persistent key/value
maps, the ability for one AT to read another's state, and new opcodes that let
an AT query trust status, balances and code hashes on chain; and a round of
consensus-safety hardening for AT execution (checked arithmetic, asset sweep on
finish, hashing-step costs, and payout-solvency enforcement). On the QDN and API
side it added read-only QDN actions and browsing through the public gateway, let
QDN apps inherit the host's interface style, sandboxed raw QDN downloads against
stored cross-site scripting, and fixed transaction building across twenty
transaction types along with clearer error responses and more robust network
handling.

The new automated-transaction and avatar behaviours are gated behind an
activation height (70000) so they switch on together across the network. These
triggers sit in the part of the chain configuration that is left out of the
peer-handshake identity hash, so nodes on 1.6.0 still connect normally to nodes
on 1.5.x — at the network level this is an ordinary rolling update. The
coordination it needs is at consensus rather than connection: every node that
helps produce blocks — the seeds and any minters — should be running 1.6.0
before the chain reaches height 70000, otherwise it would fall out of step with
the rest of the network once the new rules switch on.

### 2026-07-23 - fix(qdn): trust the filename over content sniffing when publishing a single file

When a single file is published to QDN, the node records what kind of file it
is, and viewers use that label to decide how to show it. The node used to guess
the kind by peeking at the file's first bytes, and only looked at the filename
when the peek found nothing. That guess is wrong surprisingly often: a perfectly
ordinary text file that happens to open with the right couple of characters
would be labeled as an obscure image format, and then refuse to display
properly. Roughly one in three hundred files was mislabeled this way.

Now the filename comes first: a file called `notes.txt` is labeled as text
because that is what its publisher named it. The byte-peeking still exists, but
only for files whose name gives no answer — a file with no extension at all is
still recognized by its contents. Files already published keep the label they
were published with; this changes new publishes only.

### 2026-07-23 - test(api): pin the request-body catch to binding failures only

Adds a test that protects the promise made by the change below, so a later edit
cannot quietly undo it.

That change answers an unreadable request body with a plain "400 Invalid request
body", and it is safe only because it looks for failures at the single moment the
body is being read. If someone later widened it to catch every kind of failure at
that moment, the node would start blaming the caller's request for problems that
are really its own - the exact outcome the original change was written to avoid.
None of the existing tests noticed that difference, because they provoke node
faults from a later stage that this check never sees.

The new test causes an unrelated failure at the precise moment the body is read,
and requires the node to still report it as a server error rather than as a bad
request. Nothing changes for anyone using the API.

### 2026-07-23 - fix(api): answer malformed request bodies with a clear 400 instead of a blank 500

Makes the node explain itself when an API caller sends a request body it cannot
read, instead of returning a blank error page.

Several POST endpoints take a transaction as JSON. If that JSON was wrong in
certain ways — naming a transaction type that does not exist, or naming a real
transaction type that is not the one the endpoint expects, or sending a list
where an object was required — the node failed while reading the body, before
any of the code that produces a readable error message had a chance to run. The
caller received a bare "internal server error" page with no explanation, which
looks like a fault in the node rather than a mistake in the request.

The node now checks the request body at the one point where it is being read,
and answers those cases with the same plain "400 Invalid request body" reply it
already gave for JSON that was outright unparseable. The check is deliberately
kept at that single point rather than at the node's general error handler,
because the same kind of internal failure can also happen much later, while
writing a reply for a transaction that has already been accepted and sent to the
network. Blaming the caller's request body at that stage would be misleading and
worse than the original problem, so genuine node faults still report as server
errors exactly as before.

Separately, the endpoint that converts a raw transaction into the bytes to be
signed now reports unreadable input as a normal "invalid data" error, matching
the sibling endpoint that decodes a raw transaction. Previously that one input
mistake also escaped as a blank error page.

### 2026-07-23 - fix(api): restore transaction building for twenty transaction types

Repairs a set of API endpoints that were unusable, and made their failure
impossible to diagnose from the outside.

Building an unsigned transaction through the API means sending its details as
JSON and getting the prepared transaction back. To read that JSON, the node has
to work out which kind of transaction it is being handed, and it does that by
looking at a label each transaction type is supposed to carry. Twenty of the
forty-six transaction types had never been given that label, inherited that way
from Qortal Core rather than introduced here.

For those twenty, the node could not identify the transaction at all. It gave up
before reaching any of the code that produces a normal, readable error message,
so the caller received a blank "internal server error" page with nothing in it,
and — unless extra logging had been switched on beforehand — nothing was written
to the node's log either. Anyone hitting this had no way to tell what was wrong.
Payments, name updates, name sales and seventeen other transaction types were
affected.

All twenty now carry the correct label, so those endpoints build transactions
normally again, and genuinely invalid requests get the usual explanatory error
instead of a blank page. One transaction type, cancelling a group invite, was
also missing from the list the node consults when describing a transaction it
already holds, which is fixed too. A new test walks every transaction type there
is and checks it can survive this conversion in both directions, so any
transaction type added in future is covered automatically rather than having to
be remembered.

### 2026-07-22 - fix(network): reject negative declared lengths instead of killing the network thread

Closes a way for anyone on the internet to silently switch off a node's
networking with a single small message, without needing an account, a key, or
any prior relationship with that node.

Messages between nodes describe how much data they carry. A node read that
declared size and immediately reserved that much memory. The checks meant to
catch a bad size only asked "is this bigger than we allow?" and "do we have that
many bytes?" — neither of which rejects a size that is *negative*. A peer could
therefore declare a negative size, and the node would try to reserve a negative
amount of memory and fail in a way nothing was prepared to handle.

The consequence was disproportionate: all of a node's network traffic is handled
by one thread, and this failure escaped every safety net around it, so that
thread stopped for good. The node kept running and looked healthy — it just
silently stopped talking to the network, and only a restart brought it back.

Every place that reads a declared length now rejects a negative one outright,
across peer messages, block decoding and transaction decoding. Two of these were
subtler than a plain negative check would catch: a length could be negative *and*
still satisfy an alignment rule, and a signature-count could be multiplied into a
negative total, so both are now bounded before anything is reserved.

Two further changes make this class of bug non-fatal rather than merely fixed.
Unexpected failures while reading one peer's data now disconnect just that peer
instead of ending the shared network loop, and if the network thread ever does
die it now says so loudly in the log rather than disappearing in silence.

Nothing about valid traffic changes, and no activation height is involved: this
is purely rejecting malformed input that no honest node ever sends.

### 2026-07-22 - feat(at): gate version-3 AT deployment behind an activation height

Updates the pinned automated-transactions runtime to the version that adds
256-bit arithmetic for contracts, and — in the same change — closes the upgrade
hazard that update would otherwise create.

The new runtime introduces a third "creation version" for contracts. Contracts
written at the older versions 1 and 2 behave exactly as before; only a contract
created at version 3 can use the new arithmetic. The runtime already refuses to
run the new arithmetic for older contracts, but that protection covers only
*running* a contract, not *creating* one — and the two runtime versions disagree
about whether a version-3 contract is even well-formed. The older runtime does
not recognise version 3 at all and rejects such a deployment as malformed, while
the newer one accepts it. So had the runtime simply been updated on its own, the
first person to deploy a version-3 contract would have been accepted by updated
nodes and rejected by every node that had not updated yet, and the network would
have split in two over a single transaction.

This change therefore adds an agreed switch-on height for *deploying* version-3
contracts, `atUnsigned256ArithmeticHeight`, set to Previewnet block 70,000
alongside the other automated-transaction features and left off entirely on
mainnet. Before that block every node rejects a version-3 deployment for the
same stated reason, and from that block every node accepts it; deployments at
versions 1 and 2 are unaffected on both sides of the boundary. The check runs
before the runtime ever inspects the submitted contract, so the decision does
not depend on which runtime a node happens to be carrying. It also decides the
height the same way the other consensus gates do — from the node's own copy of
the chain rather than from the height a block claims for itself, because that
claimed height is not covered by the block's signature and a peer could
otherwise relabel the same block to make two honest nodes disagree.

Rejected deployments now report "AT creation version not yet active at this
block height" instead of the generic malformed-contract error, so the reason is
visible to whoever submitted it. These activation heights live in the
hash-excluded feature-trigger list, so the live Previewnet chain-config
fingerprint is unchanged and no node needs to re-sync to keep peering — but
every node does need this release before block 70,000, because a node that
misses it will keep peering normally and then disagree at that height.

### 2026-07-22 - feat(avatars): authorize immutable QDN group and account avatars

Added a Previewnet-gated standard for immutable group and account avatars. A signer authorizes, replaces, or clears only one exact public single-file QDN image revision; Core verifies the confirmed resource transaction, retains it across reorgs, and exposes its signature and resource tuple without trusting a mutable name URL. Null-owned groups retain their normal group-approval rules. Previewnet activates both avatar transaction types at height 70,000; Mainnet remains safely disabled until a separately coordinated activation height is set.

### 2026-07-22 - feat(at): add chain-query opcodes for trust status, balances and code hashes

Added three new read-only query functions that automated transactions (ATs) can
call, each shipping inactive behind its own scheduled activation height so the
network can upgrade safely before anything changes: one returns another
account's trust standing (the same stored rating the chain itself uses, from
Suspicious through Gold), one returns any account's confirmed balance of any
asset, and one lets a contract confirm that another contract's code is exactly
the code it expects (by comparing the fingerprint recorded when that contract
was deployed). Together these let future contracts — such as a faucet that only
serves trusted accounts, or a contract that refuses to talk to an impostor
contract — make decisions from on-chain facts instead of trusting whoever sent
a message. All three queries are timed so every node computing a block sees
identical answers: they read the state as of the previous block, so a change
happening in the same block only becomes visible one block later, and undoing a
block restores the earlier answers. On Previewnet all three switch on at block
70,000 (alongside the map-storage feature); they stay off on mainnet, and the
network's pinned configuration fingerprint is unchanged. No existing behavior
changes before the activation height.

### 2026-07-22 - fix(at): route every remaining AT feature gate to the block's true height

Defense-in-depth completion of the height-source fix below. That fix moved the
checked-arithmetic and block-fee activation gates off the height field that
travels *alongside* a block over the network (which a peer can relabel on the
very same signed block) and onto the block's real, locally-derived position
(parent height + 1). The remaining AT feature gates — persistent-map activation,
the persistent-map new-entry step price, the finish-time asset sweep, and the
hashing step-cost — were still keyed on that peer-supplied height. They were
already latent-safe (their effects fold into the strictly cross-checked AT state
hash, so a relabelled block self-invalidates rather than forking), but while the
pre-70,000 flag day is open we remove the pattern entirely: every AT
feature-activation and pricing gate now reads the same locally-derived height the
payout-solvency and checked-arithmetic gates use. The `blockHeight` value a block
claims is retained only for legitimate execution-height reads (the AT state
record, sleep-until-height wake logic), never for a feature decision.

Behavior before block 70,000 — and for any honest block, where the claimed height
equals the true height — is byte-for-byte identical: all existing map, faucet,
sweep and hashing tests pass unchanged (the SMPL faucet still settles a claim in
448 steps below the hashing trigger and 458 above it). No JSON changed, so the
live Previewnet chain-config fingerprint is unchanged and no node needs to
re-sync. New source-of-height tests mint the chain across each trigger boundary
and prove the map-storage and hashing gates follow the true chain position even
when handed a deliberately mismatched claimed height.

### 2026-07-22 - fix(at): key the checked-arithmetic activation on the block's true height, not the claimed one

Follow-up to the checked-arithmetic hardening below, closing a subtle way two
honest nodes could still disagree. The switch from wrapping to checked
arithmetic turns on at a block height (`atCheckedArithmeticHeight`, Previewnet
block 70,000). The previous version decided that height from the height field
that travels *alongside* a block over the network — but that field is not part
of what the block's signature covers, so a peer can relabel the very same signed
block with a different height. Two nodes handed the same block with different
claimed heights could then pick different arithmetic and split the chain on a
height that isn't the block's real position.

This fix makes every node compute the deciding height the same way, purely from
information it already trusts: a block's real position is its parent's height
plus one. The block-fee check now runs during block validation (where the parent,
and therefore the true height, is known) instead of during network decoding
(where a block can arrive with no chain context at all), and the AT-side money
checks now read the same locally-derived height that the existing payout-solvency
rule already uses. Nothing about the arithmetic itself changed, and behavior
before block 70,000 is byte-for-byte identical to before, so the live Previewnet
chain-config fingerprint is unchanged and no node needs to re-sync.

### 2026-07-22 - feat(at): consensus-safety hardening for AT money, asset sweeps and hashing cost

Three safety improvements to how automated transactions (ATs) handle money,
leftover assets, and expensive hashing work, in preparation for the pre-70,000
Previewnet release. First, every place where amounts or fees are added up
switches to checked arithmetic at a new activation height,
`atCheckedArithmeticHeight` (Previewnet block 70,000): from that height, a total
that would overflow makes the AT stop with a clean fatal error, makes the block
invalid the same way on every node, or — for the newly hardened multi-payment
validation — rejects the transaction outright, instead of silently wrapping
around to a wrong, smaller number. That last part is the root fix: ordinary
multi-payment validation used to add its per-asset totals with wrapping
arithmetic, so a crafted payment list summing past the 64-bit limit could wrap
the required total negative and slip past the sender-balance check; from the
activation height such a transaction is simply invalid. Below the height, every
one of these places keeps today's wrapping behavior byte-for-byte — because the
old overflow is reachable on today's chain, all nodes must keep computing
identical results until the flag day, and only switch to checked arithmetic
together. Second, when an AT finishes it now returns every asset it still holds
to its creator, not just its configured working asset and native fee balance, so
a third asset an AT received can no longer be trapped forever; older behavior is
preserved before the activation height. Third, AT hashing built-ins
(MD5/RIPEMD160/SHA256/HASH160) are priced at 20 execution steps each instead of
a flat 10, so hash-heavy contracts are charged fairly; the SMPL faucet's single
hash keeps a claim well within one execution round (its claim now uses 458 of
the 500-step budget). The checked arithmetic, asset sweep and new hashing price
all activate at Previewnet block 70,000 alongside the other AT features and are
switched on immediately on the test chains. These activation heights live in the
hash-excluded feature-trigger list and the hashing price is a built-in default
rather than shipped config, so the live Previewnet chain-config fingerprint is
unchanged and no node needs to re-sync to keep peering.


### 2026-07-22 - test: end-to-end coverage for the SMPL exactly-once faucet AT

Added end-to-end tests that run the real SMPL faucet contract — the canonical
"one free sample per account" automated transaction built for Previewnet —
against the map-enabled test chain, using the exact deployed bytecode
(hash-verified) rather than a rebuilt copy. The tests deploy the faucet with a
freshly issued indivisible test asset and drive it with real claim messages,
covering the promises the faucet makes: each account is paid exactly once (even
when it sends two claims in the same block), an account is never marked as
claimed without being paid (claims pause while the faucet is empty and resume
after a top-up), claims stop safely when the per-contract map storage limit is
full and resume after governance raises the limit, the creator can shut the
faucet down and reclaim the remaining balance, a rolled-back claim block cleanly
restores balances and claim records before replaying identically, and the map
feature's activation height is enforced — claims fail cleanly before it and work
from the trigger block onward. No behavior changes; this is test coverage only.

### 2026-07-21 - feat(at): add persistent maps and cross-AT reads

Added consensus-backed persistent key/value maps for automated transactions so
contracts can keep registries, claim records, and other state beyond their small
machine data segment. Contracts can write only their own map and can read another
AT's map synchronously, including an earlier writer in the same block. Map changes
stay in a block-local overlay until validation succeeds, commit atomically with AT
state, and reverse with the block on a reorg. Every AT state now commits a canonical
hash of its current map contents so nodes cannot silently disagree about stored
values.

The feature activates on Previewnet at block 70,000. Creating a live entry costs
100 execution steps; reads, overwrites, deletes, no-ops, and cap-rejected writes
retain the normal 10-step function cost. Each AT starts with a 500-entry ceiling
that development-group governance may only raise. Core now pins the matching
QortiumDev AT runtime that exposes the backward-compatible pre-execution pricing
hook and enforces platform-function signature/activation checks before execution.
The repository schema advances to version 3 with current map rows, rollback
journals, and nullable map roots on AT states.

### 2026-07-21 - chore(at): pin the independent QortiumDev AT runtime

Moved the automated-transaction dependency to the independent `QortiumDev/AT`
repository while preserving the full CIYAM, catbref, and IceBurst commit history
and authorship. The repository now carries a standard MIT license, an authorship
and lineage record, inherited release tags, and CI that runs the full AT test
suite. The runtime jar packages the license and authorship notices with the code.

Core now pins and vendors the canonical QortiumDev merge containing the
payout-balance correctness work instead of using a temporary local build or the
older personal-repository coordinate. The tracked jar and minimal Maven metadata
make the exact consensus dependency reproducible without relying on JitPack.

### 2026-07-21 - fix(at): stop ATs overspending, paying fractions, or stalling blocks

Closes three ways an automated transaction could take the whole chain down, all
found while designing a simple giveaway contract.

An AT can pay out in two different ways: the Qortium asset functions added for
non-native working assets, and the older payment instructions inherited from the
CIYAM automated-transaction design. Each kept its own idea of how much money the
contract had left, and neither told the other. A contract that paid once through
the first route and then again through the second spent the same balance twice.
Nothing downstream caught it, because payments an AT generates are the one kind
of transaction the block does not re-check before applying. The overspend was
stopped only by the database refusing to write a negative balance — which means
no funds were ever created, but the block carrying that contract could not be
processed by anybody, and every node would have failed on it identically. Any
account able to deploy a contract could have triggered it.

Separately, a contract could pay out a fraction of an asset that was declared
indivisible, because the whole-number check ran against the amount asked for
rather than the smaller amount actually affordable, and the older payment
instructions did not check at all.

The third problem was size. A contract declares up front how much scratch space
it wants, and that declaration was never checked against the storage limit —
only the contract's size at the moment of deployment was, when the scratch space
is still empty. A small contract could therefore declare a large working area,
deploy successfully, fill it while running, and produce a record too big to
store, again stalling block processing for everyone.

All three are now fixed: the two payment routes share one view of the balance,
every payout is rounded to a whole quantity for indivisible assets before it is
issued, and the declared working area is measured at its fullest when the
contract is deployed. The older payment instructions kept their own internal
tally of the contract's balance and always reduced it by the amount a contract
asked to pay, even when less — or nothing — was actually sent. That tally is now
reduced by exactly the amount paid (a fix made in the automated-transaction
engine itself, which our fork of that library carries), so it stays correct for
everything that reads it: later payments in the same round, the per-step running
cost that a contract's own funds must cover, the balance a contract can pay
"again" next round, and the leftover returned to the creator when it finishes. A
rounded-down payment's remainder now comes back to the creator instead of being
stranded, and a request to pay a negative amount — which the engine would
otherwise have treated as a deposit, inflating the balance — pays nothing and
leaves the balance untouched, so it can neither overspend nor charge more
running cost than the contract funded, both of which would otherwise stall the
block. The same correction covers the Qortium-specific payment used for
non-native working assets: when it pays out the contract's own working asset, it
now reduces that shared balance too, so a contract paying itself empty this way
cannot keep spending running cost against a balance it no longer has. As a
safety net, a contract that somehow still outgrows the storage limit
is skipped for that round instead of stopping the block. All of these
changes — the safety net included, since skipping a contract changes what a
block contains — alter agreed network rules, so they switch on together at
Previewnet block 70000.

### 2026-07-20 - feat(gateway): serve read-only QDN actions in gateway mode

Lets apps viewed through a public gateway read from the network instead of
failing. Apps ask the host they are running inside for data, and when that host
is a gateway rather than the Qortium Home app, only five of those requests were
answered. Everything else was refused with a message saying the action is not
available in read-only gateway mode. That included plain lookups such as
searching QDN for published resources, so the Recipes app, for example, could
load its page but never list any recipes.

The refusal was not protecting anything. The gateway already serves the same
information over its ordinary web address, so an app could fetch it directly;
the request simply had no handler behind it. This adds handlers for the reads
that need nothing but public data: searching and listing QDN resources, reading
a resource's metadata, status, properties and address, looking up names, account
details and balances, reading group listings and membership, searching public
chat messages, and reading account and resource ratings.

Anything needing the signed-in account stays refused, because a gateway has no
signed-in account and no access to anyone's keys: publishing, deleting,
payments, joining or administering groups, voting, minting, private encrypted
chat, and foreign-coin wallets. Requests aimed at a second network, such as the
Qortal-side lookups and the external market-price feed, also stay refused,
because a gateway can only reach its own address.

One behavioural difference is worth knowing. In the Home app, requests such as
"get balance" fall back to the signed-in account when no address is given. A
gateway cannot make that assumption, so those requests now require the address
to be stated. An app that relied on the fallback gets a clear message naming the
missing value instead of a confusing failure from the node.

### 2026-07-20 - chore(release): prepare Core 1.5.1

Marks the version for the next preview release. Since 1.5.0 the node gained
byte-range support for rendered files, so audio and video published to QDN can
be skipped through rather than only played from the start; a maintenance tool
that removes superseded auto-update installers from the network; unconditional
QDN relaying for nodes that have QDN enabled; and fixes for identifier handling
on status queries and for serving QDN routes through the public gateway.

### 2026-07-20 - feat(tools): prune superseded auto-update binaries from QDN

Adds a maintenance tool that removes old auto-update download files from the
network. Each time a new version is published for auto-update, the installer
file it points at (around 76 MB) stays on the network permanently, and every
node following the publishing account downloads all of them. Ten had built up
on the preview network, roughly 764 MB that every follower was storing for no
benefit.

The tool determines which installer is actually in use by asking the node which
one the currently approved release points at, rather than assuming it is simply
the newest. Those two differ whenever a newer release has been published but
not yet approved, and removing the wrong one would leave nodes unable to
complete an update that has already been approved. It keeps the in-use
installer plus a configurable number of recent ones as a fallback, refuses to
run unless it can confirm which release is approved, and only previews what it
would remove until explicitly told to proceed.

It is deliberately a separate tool rather than a step inside publishing,
because at publishing time the new release is not yet approved and the previous
installer is still the one in use.

### 2026-07-20 - qdn: serve rendered files with HTTP byte range support

Makes audio and video published to QDN seekable. When a media player asks for
just one part of a file, so that it can jump to a chosen position without
downloading everything before it, the node previously ignored the request and
sent the whole file from the beginning. Players therefore had no reliable way to
move the position slider beyond whatever had already loaded. Rendered files are
now served with proper partial-content support: the node advertises that ranges
are available, returns exactly the requested portion, and refuses ranges a file
cannot satisfy instead of quietly sending something different.

The rules the raw download route already used are now shared by both routes, so
there is one seeking behaviour across the node rather than two. Web pages
published to QDN are unaffected, because those are rewritten in memory before
being sent and a position within the stored file would not match what the
browser receives. A weakness in the raw download route, where the node could in
rare cases begin reading from the wrong position, is corrected at the same time.

### 2026-07-20 - qdn: make QDN relaying unconditional

Removes the inherited operator switch that allowed a QDN-enabled node to opt out
of relaying discovery, metadata, and chunks for other peers. QDN-enabled Qortium
nodes now always participate in relay while retaining separate storage-policy,
block-list, capacity, hop/time, and queue controls. Existing settings files that
still contain `relayModeEnabled` remain loadable, but the value is ignored; the
setting is no longer writable or shipped in Previewnet templates. The legacy
`/arbitrary/relaymode` endpoint remains temporarily for compatibility and
always returns `true`.

### 2026-07-19 - fix(qdn): honor identifiers on status query requests

Makes the shorter QDN status endpoint honor an `identifier` query
parameter instead of silently checking the default resource. Requests such as
`/arbitrary/resource/status/DOCUMENT/name?identifier=book.epub` now report the
same resource as the identifier-in-the-path form, while an omitted or empty
identifier continues to check the default resource. This prevents clients and
operators from receiving a valid-looking status for the wrong QDN resource.

### 2026-07-19 - fix: keep QDN gateway resources public while allowlisting API routes (#134)

Restores the QDN gateway's core public-serving behavior without reopening the
API routes that its allowlist was added to protect. The gateway now waits until
it knows which resource will handle a request: website and app URLs handled by
the QDN catch-all remain public, including service-qualified, bare-name, and
nested paths, while requests handled by normal API resources must still match
the configured client, HTTP method, and path rules. This avoids a broad `/*`
settings exception that would have made the gateway's API allowlist ineffective.

### 2026-07-19 - fix: apply the public API allowlist to the QDN gateway

Closes a difference between Core's main API port and its public QDN gateway.
The main API already limits anonymous remote callers to the deliberately
configured public routes, but the gateway previously dispatched every request
to the API resources and relied only on each resource's annotations. The
gateway now applies the same IP, API-key, HTTP-method, and path checks before
dispatch. Required QDN rendering, app helper scripts, status checks, and
configured read-only app data remain available, while unrelated routes such as
peer lists, node settings, wallets, and generic write operations are rejected.

### 2026-07-19 - fix: run peer pruning on the intended schedule

Corrects a timer error that made the node wait three and a half minutes before
its first peer-cleanup pass and then repeat cleanup only every three minutes.
The first pass now runs after the intended two-minute startup delay, followed
by a pass every 90 seconds. This helps the node replace stuck, slow, or expired
chain and QDN data peers promptly instead of retaining them for twice as long
as intended.

### 2026-07-16 - fix(polls, qdn): vote order, /apps allowlist, read-only browser bridge, response compression

Fixes multi-option poll votes that could get stuck forever without confirming.
The database stores a vote's chosen options in ascending order, but a vote's
signature covers the exact bytes the voter signed. A multi-option vote
submitted with its options in any other order (for example option 2 before
option 1) passed the initial checks, but when the node rebuilt it from the
database for a block the options came back sorted, the bytes no longer matched
the signature, and the vote silently never confirmed.

Two changes close the gap. The vote-build endpoints (/polls/vote and
/polls/public/vote) now sort multi-option selections into ascending order
before returning the unsigned transaction, so every client signs bytes that
survive the rebuild. And the transaction deserializer now rejects any
multi-option vote whose serialized options are not strictly ascending, so a
vote that could never confirm is refused up front with a clear error instead
of being accepted into the unconfirmed pool. Everything already recorded on
chain is stored in ascending order, so existing blocks are unaffected.

This PR also fixes remotely rendered QDN apps failing on public preview
nodes. Every rendered app or website page loads a small helper script from
the serving node (/apps/q-apps.js) that provides the qdnRequest bridge apps
use to talk to the network. The public API allowlist permitted rendering the
page itself (GET /render/*) but not fetching that helper, so an app rendered
from a public node - for example inside Home on Android in network mode, or
any plain browser on the LAN - loaded its HTML and then lost every
qdnRequest action, read-only ones included. The preview settings now allow
the read-only GET /apps/* scripts alongside GET /render/*, and the allowlist
tests pin the two entries together so they cannot drift apart again.

Finally, it lets modern bundled apps actually read from the node when they
are opened in a plain web browser or through the public gateway, instead of
only inside the Qortium Home desktop app. These apps look for a helper that
Home normally provides and, not finding it, used to try to reach a node at
the viewer's own computer - which is nobody's node - so they came up empty
(for example Chat rendering but showing no messages). The bundled helper
script now installs a small read-only bridge in that situation: it answers an
app's data-read requests by fetching from the very same node that served the
page, so lists, chat history, names, and similar all load. It is strictly
read-only - anything that would send, publish, sign, or spend is refused with
a clear message pointing to the desktop app - and it never overrides the full
bridge when the app is running inside Qortium Home. Because it only reaches
the same node the page already came from, it can see nothing that a direct
visit to that node's public address could not.

Both the API and gateway HTTP servers now compress large text responses
(gzip) when the browser asks for it. A rendered app's JavaScript and styles
are often several hundred kilobytes each; sent uncompressed over a slow or
unreliable connection - a phone on a weak signal, or an appliance browser -
they can take a long time or never finish, leaving a blank page. Compression
typically shrinks them about four-fold (a ~780 KB script becomes under
200 KB on the wire), so pages load faster and are far more likely to finish
on a poor link. Already-compressed content (images, archives) is left
untouched, and the browser transparently decompresses, so nothing changes for
callers beyond speed. The read-only browser bridge also now abandons a stalled
node read after a timeout instead of hanging forever, so an app can recover
and retry rather than freezing on a dropped connection.

### 2026-07-15 - docs: refresh README and testing guidance

Brings the main README back in line with where the project actually is. The
Preview Network section now describes Previewnet as a live public network
whose consensus features activate at scheduled block heights, so testers must
run the latest release (downloadable as `qortium-preview.zip` from GitHub
releases, or built from source) to stay on the network. A new short section
lists what Qortium changes versus Qortal - the dev-group approval split, poll
upgrades, websocket notification subscriptions, trust and rating APIs, I2P
fallback, and QDN auto-update - and a footer adds license, bug-reporting,
release, and homepage links. The local-checks example now uses
`mvn test -DskipJUnitTests=false`, since a bare `mvn test` silently runs zero
tests, and the testing guide's stated coverage gates are corrected to the 50%
instruction, 35% branch, and 48% line thresholds that the build actually
enforces. No code or behavior changes.
### 2026-07-15 - preview: default tester template auto-update mode to NOTIFY

Nodes started from the tester settings template now check for approved
on-chain updates and report them through the update status API instead of
staying silent. Nothing installs automatically: NOTIFY only surfaces that an
approved update exists, so standalone testers learn a new Core is available
without Home. The seed templates keep auto-update OFF because seeds are
updated manually in a controlled rolling order, and the preview operator docs
now describe the split.

### 2026-07-15 - notifications: push incoming foreign payments from ElectrumX

Wallet apps can now receive session-scoped alerts for incoming payments on
Core's ElectrumX-backed foreign chains. A watch-only public wallet key is kept
in memory for the websocket session, expanded with the same receive/change and
gap-limit rules as existing wallet history, and multiplexed through one
separate reconnecting push connection per active coin. Existing deposits form
the starting baseline; new incoming transactions include the coin, hash,
receiving address, eight-decimal amount, confirmation count, and a required
ElectrumX checkpoint for replay suppression. PirateChain remains excluded,
private wallet keys are rejected, the last subscription tears the connection
down, and bounded daemon workers keep foreign notifications isolated from
block processing, trading, ordinary notification delivery, and existing
synchronous ElectrumX calls. Per-session, node-wide, derivation, history,
message, and raw-transaction ceilings reject or fail over abusive inputs;
periodic pings detect blackholed servers; transient transaction-fetch failures
remain retryable; and the notification-only chain instance can never become a
disabled wallet's normal shared instance.

### 2026-07-15 - notifications: add group-aware confirmed-transaction filters

Apps can now watch confirmed group transactions by group ID without also naming
an involved account. This makes join-request alerts practical for group admins,
who are not transaction participants when somebody asks to join. Confirmed
notifications for the group transaction family now carry their direct group ID,
while the unrelated default-group setting keeps its existing meaning and is not
included.

### 2026-07-15 - api: attest and throttle public writes; release 1.5.0

Anonymous public-node writes now have layered availability protection without
changing transaction validity: small builders and transaction submission have
bounded request bodies, separate per-client token buckets, and separate global
concurrency ceilings, while expensive QDN work has a tighter two-request global
ceiling and a size allowance compatible with the existing public publish cap.
Loopback/API-whitelisted callers and valid node-API-key requests keep their
existing trusted behavior. The public QDN builder also gains a narrow
content-addressed read endpoint for its pre-signature ciphertext and metadata;
Home can rehash and decrypt those exact staged bytes, compare them with the
user's selected source, and refuse to sign substituted content. The endpoint
accepts only a canonical SHA-256 Base58 hash, serves only the unsigned `_misc`
store, revalidates the file hash and size, and is covered by the same QDN
limits. Core is advanced to 1.5.0 for this public-write security boundary; no
consensus, database, chain-configuration, or peering behavior changes.
Unsigned MemoryPoW builders also consistently accept the wire-format zero nonce
placeholder that Home verifies and replaces with the computed nonce.

### 2026-07-15 - api: add public unsigned poll builders

Public nodes can now advertise and build unsigned create, vote, and update poll
transactions without receiving an API key or private key. The caller still has
to perform the bounded proof of work, sign locally, and submit the signed bytes;
Core does not perform those sensitive or resource-intensive steps for a public
request. Existing poll builders and all generic signing and proof-of-work
endpoints keep their prior access controls.

### 2026-07-14 - launch: use compact object headers on Java 25+

The start scripts (regular, preview, and Docker) now enable the Java 25
memory-saving "compact object headers" feature automatically when the node is
running on Java 25 or newer — typically reducing heap usage by 10–20% with no
behavior change. Nodes on Java 17–24 are unaffected: the setting only exists
on newer Java, so the scripts check the Java version first and never pass it
to an older runtime (where it would prevent startup). Operator-provided JVM
argument overrides are respected unchanged, and the Docker launcher applies
the setting per run without writing it into the persisted arguments file.

### 2026-07-14 - build: reconcile July dependency updates

Aligns the Jackson databind/core family on `2.22.1`, closing CVE-2026-54515.
The temporary scanner ignore is retained only because current GitHub/OSV Maven
metadata still flags the fixed version, and now documents that narrow reason so
it can be removed as soon as the upstream metadata is corrected. Also records
the tested Jetty `12.1.11`, gRPC `1.82.2`, Netty `4.2.16.Final`, and Bouncy
Castle `1.85` maintenance updates that arrived in the same dependency batch.

### 2026-07-13 - api: keep the SSL keystore password out of settings responses

Stops `GET /admin/settings` and the generated API schema from exposing the
node's SSL keystore password. The setting remains fully supported in the local
settings file and continues to be available to Core itself; this only removes
the secret value from the aggregate API response used by operator interfaces.

### 2026-07-12 - tests: guard REST entity serialization contracts

Adds a broad regression guard for the REST API's JSON contract. The test
discovers the resource classes registered with Jersey, collects every Qortium
response type and request-body type exposed by their endpoints, and asks the
same MOXy/JAXB layer used by the running node to build a serialization context
for each one. A future API data class that is missing required serialization
metadata or a usable constructor will now fail during tests instead of first
appearing to users as an internal server error.

### 2026-07-12 - network: retry allowed I2P peers promptly after outages

Fixes delayed peer recovery for nodes configured to use I2P only. After an
internet interruption, failed I2P connections enter a normal backoff, but
remembered direct-IP peers could keep the candidate list looking non-empty
even though policy forbids dialing them. That prevented the isolated-node
fast retry from selecting the I2P peers and left the node without chain peers
until the full 15-minute I2P backoff expired. Chain and QDN/data peer selection
now discard disallowed transports before making retry and fallback decisions.
Regression tests reproduce the mixed known-peer state on both network layers.

### 2026-07-12 - api: serialize personal resource rating responses; release 1.4.2

Fixes resource-rating reads for people who have already rated an app or
website. Core could find the saved rating, but its API response class was not
configured for JSON serialization, so `/resource-ratings/rating` returned an
internal server error instead of the rating. The response now follows the same
serialization pattern as the other rating API data classes, and a regression
test covers a real saved rating through the endpoint and JSON conversion. Core
is bumped to 1.4.2 for this API-only patch; it does not change consensus rules
or the Previewnet minimum peer version.

### 2026-07-11 - consensus: allow asset-working AT deployment on chains without a native asset; release 1.4.1

Deploying an AT (on-chain automated transaction) was impossible on Previewnet:
deploy validation demanded that the native coin exist whenever the chain
charges per-step AT fees, even though the runtime never charges those fees to
an AT whose working balance is a non-native asset — and Previewnet has no
native coin yet. From the new `deployAtWorkingAssetHeight` feature trigger
(set to 60,000 on Previewnet, the same activation height as the 1.4.0
approval split), that native-coin requirement is only applied when the
deployment actually needs native funds (a paid fee or a native fee reserve).
Behavior before the trigger height is unchanged, so updated and non-updated
nodes agree until activation; nodes must update before height 60,000. This
unblocks the first real asset-working ATs (starting with the CHIP faucet for
the casino test app).

### 2026-07-10 - notifications: multi-value generic filters and richer confirmed-tx payloads

Two small API-only notification upgrades for the 1.4.0 line (no consensus
impact). First, generic notification filters now accept a list of values as
well as a single value — for example one subscription can watch for several
transaction types at once — matching any listed value, while single values
and existing subscriptions behave exactly as before (lists are rejected for
`RESOURCE_PUBLISHED`, whose richer `resourceFilter` already covers that
need). Second, confirmed-transaction notifications now include a little more
useful metadata per type — payment and asset-transfer amounts, rating
values, and the name involved in name transactions — so apps can show a
meaningful notification without a follow-up query; no message content or
private data is ever included.

### 2026-07-10 - consensus: split dev-group approval authority by transaction category; begin 1.4.0 prerelease

Opens the 1.4.0 prerelease line and lands its first change: a governance
split for the development group, scheduled to activate at Previewnet height
60,000. Today the null-owned DEV group has no admins, so every group-approval
vote falls to all members — but under the old rules, appointing the first
admins would silently hand admins *all* voting power, including the votes
that add or remove admins. From the activation height, dev groups with
admins split authority in two: the eight group-management transaction types
(group settings, adding/removing admins, kicks, bans, unbans, invites and
invite cancellations) are decided by all members, while everything else
routed through the group for approval (auto-updates, chain-parameter
updates, assets, and other endorsements) is decided by admins only. Any
member may propose the member-decided actions, admins can never make
themselves unremovable, and if the group ever has no admins again everything
returns to all-member voting. Before the activation height — and for all
ordinary groups — nothing changes. The full rationale and decision history
live in `docs/design/dev-group-approval-split.md`, new tests cover the split
and its activation boundary, and a stale test expectation for the QDN
upload staging directory is also fixed. The activation height sits safely
after the 55,000 batch-rewards flag-day and, like all `featureTriggers`
entries, can be rescheduled without splitting peering; all nodes must run
1.4.0 before height 60,000 once it ships.

### 2026-07-10 - consensus: restore chain-config hash parity with the live network; release 1.3.5

Fixes the v1.3.4 network partition. Nodes only peer with nodes whose chain
config hashes to the same value, and that hash deliberately excludes the
`featureTriggers` block so activation heights can be scheduled without
splitting the network. v1.3.4 correctly moved the batch-rewards trigger into
`featureTriggers` at height 55,000, but also deleted the legacy top-level
start-height placeholder — a hashed field that had been kept, at its old
value, precisely to keep the hash stable. The result was that v1.3.4 nodes
rejected every existing node at the peer handshake (and vice versa), so the
two updated seed servers were partitioned from the rest of Previewnet until
they were rolled back to v1.3.3. This release restores the placeholder,
returning the config hash to the exact value the live network advertises:
v1.3.5 nodes peer normally with v1.3.3 nodes, batch rewards still activate at
height 55,000 for updated nodes, and nodes that have not updated by then fork
off at that height as intended. A new regression test pins the shipped
Previewnet config's hash to the live network value, so any future edit to a
hashed field fails the build and forces a deliberate, coordinated flag-day
decision instead of an accidental one. The v1.3.4 release should not be
installed and is marked as superseded.

### 2026-07-10 - release: move Core to 1.3.4

Bumps the project version from 1.3.3 to 1.3.4, the version the node reports to
peers and in its API (the build version becomes `1.3.4` plus the commit). This
is a time-sensitive Previewnet release carrying the batch block reward
rescheduling to height 55,000: every Previewnet node must be running it before
the chain reaches that height (roughly three days after the fix, at one-minute
blocks), because nodes on the old configuration will disagree about rewards
from the first batch distribution block onward and fork away from the network.
Previewnet `minPeerVersion` defaults stay on the 1.3.0 line; the update is
enforced by the activation height itself rather than by refusing older peers.

### 2026-07-10 - consensus: reschedule Previewnet batch block rewards to height 55000

Batch block rewards were meant to switch on at Previewnet height 50,000, but
they never did: the repository carried two copies of the Previewnet chain
config, and the copy shipped inside the release zip (`preview/previewchain.json`)
was missing the activation trigger that had been added to the canonical copy
(`src/main/resources/previewchain.json`). Nodes load the external file from the
zip in preference to the one bundled in the jar, so every node kept paying
rewards (and counting blocks minted) one block at a time past 50,000. Because
blocks past 50,000 were already minted under per-block rules, the activation
cannot be applied retroactively; the trigger is rescheduled to height 55,000,
which all nodes must be running this config before reaching. To stop the two
copies drifting again, the duplicate under `preview/` is deleted and the
release packaging now ships the canonical `src/main/resources` file, so the
zip and the jar can never disagree. The old placeholder value inherited from
Qortal (a top-level start height of 1,508,000) is removed from the Previewnet
config at the same time, leaving the feature trigger as the single source of
truth.

### 2026-07-09 - qdn: fix single-file publish regression from staging relocation

Fixes the v1.3.2 bug where publishing any single file larger than the small
on-chain data limit (avatars, images, blog posts) failed with API error 115,
"Parameter 'directory' is not a directory". The post-compression cleanup
assumed staged publish inputs were always directories; after the 1.3.2 staging
relocation they can be single files, which are now deleted as files. Includes
a regression test that reproduces the reported failure, and inlines the
path-containment guard at the delete site so static analysis can verify the
cleanup stays inside the node's data and temp directories.

### 2026-07-09 - release: move Core to 1.3.3

Bumps the project version from 1.3.2 to 1.3.3, the version the node reports to
peers and in its API (the build version becomes `1.3.3` plus the commit). This
is a Previewnet patch release for the single post-1.3.2 fix: the QDN
single-file publish regression introduced by the 1.3.2 staging relocation,
which blocked avatar, image, and blog-post publishes for updated nodes.
Previewnet `minPeerVersion` defaults stay on the 1.3.0 line because this patch
does not introduce a new peer-compatibility gate.

### 2026-07-08 - settings: expose QDN publish limits and API-key access flag

Makes the new QDN publish-size limits and the API-key remote-access bypass flag
writable through the node settings API. Operators and trusted local tooling can
now tune authenticated and public publish caps, public chunk-upload caps, public
chunk-session limits, and whether the node API key bypasses public IP/path API
access rules without editing `settings.json` by hand. These settings apply at
runtime and are reported through the settings metadata endpoint.

### 2026-07-08 - release: move Core to 1.3.2

Bumps the project version from 1.3.1 to 1.3.2, the version the node reports to
peers and in its API (the build version becomes `1.3.2` plus the commit). This
is a Previewnet patch release for the post-1.3.1 fixes: QDN publish staging and
disk-cleanup hardening, the node API key's local bypass for the public
IP/path access gate, and generated SSL certificates that last longer and cover
all services created by `createca`. Previewnet `minPeerVersion` defaults stay
on the 1.3.0 line because this patch does not introduce a new
peer-compatibility gate.

### 2026-07-08 - release: move Core to 1.3.1

Bumps the project version from 1.3.0 to 1.3.1, the version the node reports to
peers and in its API (the build version becomes `1.3.1` plus the commit). This
is a Previewnet patch release for the post-1.3.0 fixes and settings polish:
rating read APIs that accept addresses, the `/crosschain` route fix, Log4j
2.26.1, low-peer age-drop protection, and API-writable `minDataPeers`.
Previewnet `minPeerVersion` defaults stay on the 1.3.0 line because this patch
does not introduce a new peer-compatibility gate.

### 2026-07-08 - settings: expose minDataPeers as writable

Adds `minDataPeers` to the API-writable settings metadata so Home, Node, and
trusted local tooling can tune the data-peer preservation threshold through the
same `/admin/settings` patch flow used for related node settings. The value is
validated as an integer from 1 through `maxDataPeers`, applies at runtime
without requiring restart, and remains the threshold used by the data-network
age-drop guard.

### 2026-07-08 - network: gate age-based peer drops on low-peer nodes

Protects low-peer nodes from losing their few working connections just because
those connections aged out. Chain peer age drops now stop at or below
`minBlockchainPeers`, data peer age drops now stop at or below `minDataPeers`,
and both paths drop at most one aged peer per check instead of mass-evicting a
batch of long-lived peers. The data network now actually runs its age-drop path,
which also restores cleanup of stale outbound-failure records, and data peers
again use the shorter `maxDataPeerConnectionTime` window instead of inheriting
the chain peer 2-6 hour window.

### 2026-07-07 - api: fix template root shadowing crosschain endpoints

Fixes the JAX-RS route selection bug where the templated
`/crosschain/{blockchain}` resource could shadow literal crosschain endpoints
such as `/crosschain/blockchains`, `/crosschain/tradeoffers`, and
`/crosschain/price/{blockchain}`. The blockchain path segment now rejects the
reserved literal endpoint names, letting those requests reach the intended
resource while still accepting real Bitcoiny chain names.

### 2026-07-06 - build(deps): bump Log4j to 2.26.1

Updates the Log4j runtime dependencies from 2.26.0 to 2.26.1. This is a
dependency maintenance update only; no Core behavior or Previewnet protocol
rules change with it.

### 2026-07-06 - core: add rating read endpoints with address support

Adds a read-only resource rating lookup endpoint for fetching one rater's
rating of a QDN resource, and lets account-rating read filters accept account
addresses as well as Base58 public keys. Resource rating responses now include
the rater address derived from the public key, so clients can display the
address without doing an extra lookup.

### 2026-07-05 - qdn: add streamed arbitrary upload endpoints

Adds QDN publish-builder routes that accept raw streamed uploads, including
public keyless routes for clients that cannot safely send large base64 request
bodies. Public publishing now also has chunk-upload mirrors with stricter
public size controls, a per-client in-flight limit, and cleanup for abandoned
chunk sessions. The shared publish staging path now owns and removes the temp
files and unzip folders it creates, so failed validation or transaction
building is less likely to leave upload artifacts behind.

### 2026-07-03 - release: move Core to 1.3.0

Bumps the project version from 1.2.3 to 1.3.0, the version the node now reports
to peers and in its API (the build version becomes `1.3.0` plus the commit).
This Previewnet minor release packages the batch-reward feature trigger and
raises the bundled Previewnet minimum peer version to 1.3.0, so nodes using the
standard Previewnet configs will reject peers still running older Core builds.
It also locks future block-reward parameter updates to batch boundaries once
batched rewards are active, preventing a reward change from repricing only part
of a batched reward window while preserving pre-trigger historical validation.
The trust/minting docs now also make the related distribution-height
account-state rule explicit for levels, share bins, minting-group membership,
trust-derived minting status, and payout reward-share rows. Multi-block sync
responses are now byte-bounded to the peer receive-buffer budget, and that
buffer is sized from the message envelope plus the maximum valid single-block
`BLOCKS` payload, so `BLOCKS` responses can still return fewer blocks than
requested without making a near-max-size block unservable.

### 2026-07-03 - docs: document batched reward account-state pricing

Documents the intended batch-reward account-state policy. A batched payout uses
the captured online self-share set for the batch, but it prices account levels,
share bins, minting-group membership, trust-derived minting status, and payout
reward-share rows at the reward-distribution block. This makes the current
snapshot behavior explicit before enabling batch rewards on Previewnet.

### 2026-07-03 - consensus: require batched reward updates on batch boundaries

Adds validation for `BLOCK_REWARD` chain-parameter updates after batched rewards
are active. A reward change may still activate at or before the batch start, but
after that point it must activate on the first block covered by a new reward
batch. This preserves the simple batched reward calculation while preventing a
mid-window update from overpaying or underpaying the covered blocks.

### 2026-07-03 - consensus: enable Previewnet batch rewards via feature trigger

Moves the batch-reward activation height behind the shared `featureTriggers`
chain-config map and enables it for Previewnet at height 50000. The legacy
top-level setting remains as a fallback for older private configs, but bundled
Previewnet config now activates batch rewards through the same trigger mechanism
used by other Previewnet consensus features.

### 2026-07-03 - release: move version to 1.2.3

Bumps the project version from 1.2.2 to 1.2.3, the version the node now reports
to peers and in its API (the build version becomes `1.2.3` plus the commit).
This Previewnet patch release packages the QDN timestamp migration for existing
repositories, legacy trigger-height config cleanup, and the archive fast-replay
shutdown, segmentation, resumability, and cooperative pacing work that landed
after 1.2.2. The change here is only the release version string and changelog
entry; the behavioral changes were merged in the preceding PRs.

### 2026-07-03 - fast-sync: make archive replay cooperative

Adds pacing to checkpoint-backed archive replay so Core no longer tries to rebuild the whole archived prefix in one uninterrupted run. Replay still commits durable 500-block segments and keeps normal sync and minting blocked until the checkpoint-protected replay marker is cleared, but it now releases the blockchain lock between bounded replay windows and briefly pauses before resuming. The replay logs now include committed segment timing and throughput so prerelease testing can show whether archive replay is actually faster on real systems.

### 2026-07-03 - fast-sync: make archive replay segmented and resumable

Changes archive fast-replay from one giant all-or-nothing repository transaction into checkpoint-protected replay segments. Core now records local replay progress in an idempotent repository table, commits each replay segment with that progress marker, blocks normal sync and minting while the marker is active, and resumes from the last committed replay height after a restart. The checkpoint block still has to validate before the replay marker is cleared and the node hands off to normal sync; if replay validation fails, Core orphans the committed replay prefix back to its pre-replay height and discards the staged chunks.

### 2026-07-03 - fast-sync: roll back archive replay cleanly on shutdown

Makes archive fast-replay observe shutdown while it is rebuilding the repository from staged archive chunks. If Core is stopped or restarted during the long checkpoint replay, the replay now exits through the normal rollback path, clears the replay status, and removes staged chunks instead of letting the repository close with an uncommitted transaction. This keeps the checkpoint-safe all-or-nothing replay model while avoiding dirty repository shutdowns during updates or manual restarts.

### 2026-07-03 - consensus: move legacy trigger heights into featureTriggers

Moves the main chain's existing online-account signature and asset-order bounds activation heights into the shared `featureTriggers` object, matching the Previewnet config shape and keeping feature activation metadata in one hash-neutral place. The old top-level fields remain as a parser fallback for older private configs, but they are no longer excluded from the chain-config fingerprint; new bundled configs should use the grouped trigger object instead.

### 2026-07-03 - Fix QDN timestamp migration on existing repositories

Ensures existing Previewnet repositories receive the `created_when` field and
newest-first QDN index that Core 1.2.2 expects on `ArbitraryTransactions`.
Without this startup migration, nodes that already had the current database
schema version could open the repository, then fail while rebuilding the QDN
resource cache because the optimized arbitrary-data queries were looking for a
column that had not been added yet. The migration now runs idempotently during
repository startup and backfills the timestamp from the matching transaction
record before Core continues.

### 2026-07-01 - release: move version to 1.2.2

Bumps the project version from 1.2.1 to 1.2.2, the version the node now reports
to peers and in its API (the build version becomes `1.2.2` plus the commit).
This Previewnet patch release packages the Core settings metadata endpoint,
writable peer and storage settings coverage, the arbitrary-data HSQLDB query
optimization port, the BlockMinter common-block race fix, and the updated
Previewnet peer and data-bootstrap defaults that landed after 1.2.1. The change
here is only the release version string and changelog entry; the behavioral
changes were merged in the preceding PR.

### 2026-07-01 - fix: harden Core settings and peer sync defaults

Adds Core settings metadata for Home and other local tools so they can discover
the active settings file, writable settings, restart-required settings, pending
restart changes, and file/runtime drift before presenting controls to the user.
The writable settings API now covers the peer and storage fields needed by those
controls, including long integer storage limits, while preserving restart
tracking for changes that cannot safely apply live.

Ports the upstream arbitrary-data HSQLDB query optimization into Qortium's
schema layout by storing `created_when` directly on `ArbitraryTransactions`,
indexing `name` plus newest-first timestamps, hydrating limited latest-resource
queries in two steps, and removing the extra transaction join from lightweight
QDN signature scans. The cleanup manager also reuses its transaction list for up
to 6 hours instead of requerying the full arbitrary transaction list every time
it wraps around.

This also fixes a rare BlockMinter race during sync by taking a single
per-peer common-block snapshot before comparing chain weights and making the
peer's common-block cache visible across threads. That avoids a recovered node
throwing a null-pointer exception when the synchronizer clears a peer's common
block data between repeated reads.

Previewnet defaults are updated for the larger current network: normal and seed
configs now require 3 chain peers before treating sync and minting as
sufficiently connected, while keeping the existing outbound targets and 32-peer
caps. The normal preview config also now includes the public seed data ports and
I2P data destinations as QDN/data bootstrap peers so fresh nodes can discover
data peers without relying on merged runtime defaults.

### 2026-06-30 - release: move version to 1.2.1

Bumps the project version from 1.2.0 to 1.2.1, the version the node now reports
to peers and in its API (the build version becomes `1.2.1` plus the commit).
This Previewnet patch release packages the stabilization fixes for I2P fallback
session recovery, archive fast-sync replay, live replay status progress, and the
safe Qortal 6.1.8 parser-hardening follow-ups. It also carries the temporary
OSV scanner tracking entry for the Jackson advisory until the patched 2.x
artifacts are available from Maven Central. This release-prep pass also tightens
the archive replay regression test so it simulates a fresh database without the
orphaned transaction preloaded as unconfirmed; the behavior changes were merged
in the preceding stabilization and security PRs.

### 2026-06-30 - security: track Jackson CVE until patched 2.x artifacts publish

Documents and suppresses the OSV alert for CVE-2026-54515 on
`jackson-databind` 2.22.0 while Jackson's patched 2.x artifacts are not yet
available from Maven Central. The advisory names 2.22.1 as the patched line,
but the latest published Jackson BOM and `jackson-databind` artifacts are still
2.22.0, so a dependency bump cannot build yet. The ignore is wired into the OSV
workflows with that reason and should be removed as soon as a patched Jackson
2.x artifact is published. This does not change Core APIs, consensus behavior,
or Previewnet configuration.

### 2026-06-30 - core: prepare 1.2.1 stabilization fixes

Prepares the next Core stabilization prerelease with fixes found during live
Previewnet and archive fast-sync testing, plus the safe Qortal 6.1.8 validation
follow-ups. I2P fallback sessions now notice an unexpected SAM control
disconnect and rebuild the chain or data fallback session instead of staying
down until another operation happens to touch I2P. Archive fast-sync now saves
non-AT transactions from archived blocks before replay links those transactions
to their block, matching the normal sync invariant and preventing the
`BlockTransactions` foreign-key failure seen on fresh-node replay. While archive
replay is running, local status and the tray can show the replayed height moving
forward without advertising that uncommitted height to peers before the atomic
checkpoint-gated replay commits.

This also adapts the relevant Qortal 6.1.8 parser hardening without adopting
Qortal's version bump or peer-version floor. Grouped online-account and
trade-presence peer messages now validate every group count before reading the
group, `NamesMessage` uses a minimum entry-size precheck so valid short multi-name
responses are not rejected, and AT MESSAGE transactions now deserialize up to the
existing 256-byte validator limit while explicitly rejecting negative,
over-sized, or over-declared message lengths.

### 2026-06-30 - network: harden connection direction reachability for #80

Makes peer connection direction account for real inbound reachability instead
of relying only on the deterministic node-id tie-break. A node that cannot
accept inbound connections now prefers to dial out only when the peer is known
to be dialable, while unknown or mutually unreachable cases keep the node-id
tie-break so both sides do not try to be outbound at once. A reachable node
that has recent failed dial evidence for a peer can accept that peer's inbound
connection immediately, and chain peers now count live I2P chain destinations
as inbound-reachable instead of checking only clearnet. Chain and data
networking now share the outbound failure and direction-mismatch tracking code,
intentionally use the same mismatch backoff, and both keep fixed/bootstrap
peers eligible even after a direction mismatch so bootstrap connectivity is not
accidentally skipped.

### 2026-06-29 - release: prepare core 1.2.0

Bumps Qortium Core from 1.1.3 to 1.2.0 and prepares the public-node write path
Home needs for the next prerelease. Preview settings now keep public chat-send
paths in sync for default and seed nodes, and expose only the keyless unsigned
QDN publish/delete builders under `/arbitrary/public/*`; generic QDN writes,
server-side nonce computation, and server-side signing remain private. Public
QDN publish builders enforce the configurable `publicQdnPublishMaxSize` guard,
defaulting to 100 MiB, while private API-key publish paths and lower
service-specific QDN caps keep their existing behavior. The bundled gRPC
dependency line also moves from 1.82.0 to 1.82.1.

This release also folds in the upstream Qortal 6.1.7 review. 6.1.7 is a
maintenance and hardening release with no new consensus feature triggers and no
activation-height changes, and its safe changes are adopted here:

- **Peer message hardening (non-consensus):** several peer-to-peer messages
  (trade-presence, names, and online-accounts types) begin with an entry count
  that was previously trusted to size a list and drive a read loop. Each now
  rejects a count that is negative or larger than the remaining message bytes
  could possibly contain, so a malicious or corrupt peer can no longer force a
  large allocation or long loop. This affects peer parsing only; block and
  transaction validity are unchanged.
- **Transaction field bounds (consensus-adjacent, verified safe):** the
  arbitrary and AT transaction parsers now reject an over-long encryption
  secret, metadata hash, or AT message — 32 bytes in every case. Because this
  runs on the consensus path, it was verified not to reject any valid history
  before adoption: every producer emits a fixed 32-byte value (a 32-byte
  AES-256 key, a 32-byte SHA-256 hash, and the AT's 32-byte A register), and an
  audit of all 998 arbitrary transactions on the live Previewnet chain found
  only 0- or 32-byte values, with no AT transactions present. No feature
  trigger is required.
- **Group membership validation endpoint (non-consensus):** a new read-only
  endpoint, POST /groups/members/{groupid}/validate, returns per-address
  membership and admin status so clients can validate many addresses at once
  without downloading the full member list.
- **Relay-cache metadata fix (non-consensus):** when a chunk recovered from the
  relay cache is a transaction's metadata file, the transaction is now queued
  for the arbitrary-data cache so later lookups hit the cache instead of
  re-fetching.

The upstream temp-path fix from 6.1.7 was already present in Qortium, and the
upstream version bump is not adopted (Qortium versions independently). The full
neutral inventory and the consensus-safety reasoning are recorded in
docs/upstream/qortal-6.1.7-comparison.md.

### 2026-06-26 - api-docs: darken Swagger UI content surfaces

Adds a dark-surface pass to Qortium's local Swagger UI theme so dark mode no
longer leaves the generated API documentation with bright default Swagger
panels. Scheme selection, endpoint detail bodies, section headers, models,
tables, form fields, response/code blocks, tabs, copy/download controls, and the
authorization dialog now use Qortium's dark documentation palette while keeping
the per-method endpoint accents intact. This is local API documentation styling
only; it does not change Core APIs, consensus, database state, or Previewnet
configuration.

### 2026-06-26 - api-docs: reflect the accent in the dark Swagger banner

The Swagger UI banner showed the selected accent in light mode but was a fixed dark
bar in dark mode. Dark mode now reflects the accent with a faint accent tint and an
accent-colored bottom border (a full accent fill is avoided because the dark accent
tokens are light pastels and would make a harsh bright bar). Also drops redundant
dark-mode button overrides that only re-declared the accent variables the base rules
already use. Local API documentation styling only.

### 2026-06-26 - api-docs: align Swagger UI with Home display settings

Updates the bundled Swagger UI to the latest 5.32 patch release, keeps the API
documentation sections collapsed by default so the large Core API is easier to
scan, adds Swagger's built-in filter box for finding endpoints, and adds a small
Qortium theme layer that can read Home's theme, accent, and text-size settings
from the documentation URL or live display-setting messages. The build now
forces a fresh Swagger UI unpack before applying the Qortium patches, avoiding
repeated injected options when resource generation is run more than once without
a clean build. This only changes the local API documentation interface; it does
not change Core APIs, consensus, database state, or Previewnet configuration.

### 2026-06-24 - Seed the default QDN data-peer bootstrap list with the preview seeds' I2P data destinations

Seed the default QDN data-peer bootstrap list with the preview seeds' I2P data destinations (not just clearnet), so I2P-only nodes can find data peers.

### 2026-06-24 - fix: refresh run.pid after /admin/restart

Keeps the small `run.pid` file accurate after the node restarts itself. A plain
restart (for example, the one triggered when an I2P setting is changed) relaunches
the node directly rather than through the `start.sh` launcher that normally records
the running process id, so `run.pid` was left pointing at the old, already-stopped
process while the new one ran unrecorded. The automatic-update restart already kept
this file up to date; this applies the same step to a plain restart. The benefit is
that anything relying on `run.pid` to tell whether the node is alive — the start and
stop scripts, and Qortium Home's check that decides whether to keep its managed I2P
router running when Home is closed — now stays correct across a restart.

### 2026-06-24 - network: optional recordPeerExchange diagnostic (default off)

Adds an opt-in `recordPeerExchange` setting (default false) that records the peer
lists a node receives through normal peer-exchange discovery. When enabled, every
received PEERS message — on both the chain and data networks — is appended as a
single JSON line to a local `peer-exchange.jsonl` file (timestamp, layer, sending
peer, sender node ID, sender Core version when known, transport, and the advertised
peer addresses). It is a thread-safe,
no-op-when-disabled diagnostic: while off it performs no file I/O and no allocation,
and when on it swallows write errors and never throws into the networking path. The
data captured is exactly what the node already receives during discovery, so there
is no new network behaviour, no new endpoint, and no consensus or database change.
Intended for operators mapping network topology — for example, surfacing I2P↔I2P
links that a node's own connection list cannot reveal.

### 2026-06-23 - preview: keep block and follow lists in the runtime directory

Fixes block lists and follow lists being wiped whenever the Core is updated
through the Home app. The node stores these QDN lists in a `lists` folder, but
the preview launcher never told it where to put them, so they landed inside the
install directory next to the jar. Home replaces that install directory on every
update, taking the user's block and follow lists with it. The launcher now points
`listsPath` at the runtime directory — alongside the database, QDN data, and API
key, which were already kept there — so the lists survive updates. On first start
after this change, any lists found in the old install-directory location are moved
into the runtime directory once, so existing users keep their lists. The preview
`reset` scripts also clear the lists from both the new and old locations. This
applies to participant, regxa-seed, and netcup-seed nodes on Linux, macOS, and
Windows.

### 2026-06-23 - fix: emit QDN metadata file for small multi-file resources

A directory (multi-file) QDN resource that fit in a single chunk and was published
without any user metadata (title/description/tags/category/entry point) produced no
metadata file, so consumers had no file manifest to enumerate its contents — for
example a `GIT_REPOSITORY` would show "0 files". Larger resources already get a
metadata file via the chunk-count check; `needsMetadataFile()` now also returns true
whenever a resource has more than one file, closing the gap for small directories.
The file list is already built before this runs, and validation only requires a
metadata file when the chunk count is greater than one, so emitting one for a
single-chunk resource is safe. Client-side packaging only — no consensus,
transaction-validation, or database changes, and existing resources are unaffected.

### 2026-06-23 - docs: use version-agnostic jar name in preview operator runbook

Updates the seed operator runbook so the step that copies the freshly built jar
into place uses a wildcard (`target/qortium-*.jar`) instead of the old hardcoded
`qortium-1.0.0.jar` name. The shaded jar is named after the project version, so
after the bump to 1.1.x the hardcoded name no longer existed and the copy step
failed. The wildcard always matches the current build, and a short note reminds
operators that the jar name tracks the pom version.

### 2026-06-23 - build(deps): bump io.swagger.core.v3:swagger-jaxrs2

Updates the Swagger JAX-RS integration dependency from 2.2.51 to 2.2.52. This
is a small maintenance update for the API documentation stack and does not
change Qortium consensus, database state, or Previewnet configuration.

### 2026-06-23 - release: move version to 1.1.3

Bumps the project version from 1.1.2 to 1.1.3, the version the node now reports
to peers and in its API (the build version becomes `1.1.3` plus the commit).
This Previewnet patch release carries the I2P transport-scoping cleanup, explicit
chain/data I2P bootstrap settings for the bundled preview config, deferred
feature-trigger activation at height 32000 with the matching checkpoint advance,
and the capability-negotiated handshake proof-of-work baseline. The change here
is only the version string -- no additional code, consensus, or database
behaviour changes with it.

### 2026-06-23 - network: negotiate handshake PoW baseline by capability

Qortium peers now advertise an explicit handshake proof-of-work capability so
upgraded nodes can use the newer, lighter handshake baseline even while the
public version line remains `qortium-1.0.0`. Older peers that do not advertise
the capability keep the existing legacy path, avoiding a block-height or
timestamp switch that could split peers before they finish connecting.

### 2026-06-22 - i18n: add Norwegian Bokmal translations

Adds Norwegian Bokmål language bundles for Core API errors, system tray text,
and transaction validation messages. The translator also treats legacy
Norwegian locale tags such as `no` and `no-NO` as Bokmål so clients using those
tags receive the new Norwegian text instead of falling back to English.

### 2026-06-22 - tools: add a Previewnet topology map generator

Adds an operator tool that queries the Previewnet nodes, records a JSON snapshot
of their peer view, and renders an SVG topology map showing direct and I2P
chain/data links. The output goes under the build target directory, so the tool
can be rerun for live network checks without adding generated maps to the
repository.

### 2026-06-22 - api: add a trust-graph endpoint for account ratings

Adds a new read-only endpoint that returns a ready-to-draw trust graph for one
rating category: a list of account nodes, each with its derived trust standing
(status, level, score, seed-member flag), plus the directed rating edges between
them with their rating and confidence. Without a starting account it returns the
whole active set; given a root account and a depth it returns just that account's
neighbourhood out to the chosen number of hops. This lets an app render the graph
directly from one response instead of scraping and reshaping a capped page of
raw ratings, which silently dropped connections on larger networks.

### 2026-06-22 - api: add ordering and total count to the trust derivation listing

Extends the account trust-derivation listing so apps can sort and page large
result sets instead of being silently cut off at a fixed cap. A new `orderBy`
option chooses the sort field — account, level (the existing default), score,
vote weight, or blocks minted — and every response now reports the full number
of matching accounts in an `X-Total-Count` header, so an app can show
"showing 50 of 1,234" and fetch further pages with `limit`/`offset`. Vote
weight and blocks minted are only available on the freshly calculated (live)
listing, since the stored block snapshots do not record them; asking to sort
stored results by either is rejected as an invalid request.

### 2026-06-22 - account: avoid a redundant account read when deriving trust rows

Small internal tidy-up of the previous change. When building each trust
derivation row the node had been loading the same account record from storage
twice — once for its minted-block count and again, indirectly, for its level.
The level is now taken from the record already in hand, halving the storage
reads done per account while producing the exact same result.

### 2026-06-22 - account: add minting level and blocks-minted to trust derivation rows

Each row returned by the account trust-derivation API now carries the account's
minting level, its number of minted blocks, and its effective vote weight,
alongside the trust status that was already there. Previously an app showing a
list of accounts (such as the Trust app) had to ask the node separately about
every single account just to fill in those columns — hundreds of extra requests
for one screen. Now that information comes back in the same response, so the
list loads in a single request. The values are filled in for live results;
older stored snapshot rows report zero for them for now.

### 2026-06-21 - release: move version to 1.1.2

Bumps the project version from 1.1.1 to 1.1.2, the version the node now reports
to peers and in its API (the build version becomes `1.1.2` plus the commit).
This is a Previewnet patch release focused on making I2P-backed QDN publishing
and fetching reliable for NAT'd nodes: it includes the I2P LeaseSet option and
publication checks, refreshed hello advertisements once I2P comes online, direct
fetching from I2P-only holders, preference for already-connected data holders,
background push offers for freshly published QDN data, and the fix that stops
slow-but-progressing chunk transfers from being reaped mid-send. It also carries
the packaging fix that ensures the preview bundle uses the jar matching the
current project version. The change here is only the version string -- no code,
consensus, or database behaviour changes with it.

### 2026-06-21 - network: push freshly-published QDN data to reachable peers

Adds a way for data to leave a node that cannot be reached from the outside.
Until now, sharing QDN data was entirely "pull": other nodes had to come and
fetch it. A node behind NAT (no public address) can't be fetched from until its
private I2P address fully comes online, so data it just published could sit
stranded even though the node itself is perfectly able to reach out. This change
lets such a node push instead: right after it publishes (or otherwise holds) a
resource, it offers that data to a few peers it is already connected to and that
understand the feature. Each offer just lists which pieces the publisher holds;
nothing is sent yet. A receiver accepts only if its own storage rules allow
keeping the resource, and replies listing the pieces it actually wants; the
publisher then sends exactly those over the normal channel. This gets freshly
published data onto reachable, well-connected nodes (e.g. seeds) quickly, from
where the rest of the network can fetch it normally. Safety is preserved: no data
is sent before it is requested, every received piece is still checksum-verified
(so a dishonest offer achieves nothing), the amount of work per message is
capped, and the whole feature is gated by a capability flag so older nodes are
unaffected, plus a setting (qdnPushOnPublishEnabled, on by default) to turn it
off. The push runs in the background and never interferes with importing the
transaction.

### 2026-06-21 - network: re-advertise I2P address once the session comes up

Fixes a timing gap that left NAT'd nodes unreachable over I2P for hours. When a
node connects to a seed, it immediately sends a short "hello" that lists how it
can be reached. But its private I2P address can take 10-30 seconds to come
online, while the clearnet handshake to the seed completes in under a second --
so that first hello almost always goes out before the I2P address exists, and
the peer never learns it until the connection is recycled hours later. Now, the
moment the I2P address comes online, the node re-sends an updated hello carrying
it, so already-connected peers learn the reachable address right away. A hello
that arrives after the initial handshake is treated as an address refresh: the
receiver re-checks that it is still the same chain and merges in the new address
without disturbing anything else, and without replying (so there is no
back-and-forth). Because older nodes treat an unexpected second hello as an error
and would drop the connection, a node only sends the refresh to peers that
advertise support for it (a small "PHH" capability now included in every hello);
older peers are left alone and simply pick up the address at the next reconnect.

### 2026-06-21 - network: make NAT'd nodes fetchable for QDN and prefer connected holders

Fixes the case where a node behind NAT publishes data that no one else can
fetch. Such a node has no public internet address, so when it told other nodes
where to fetch its data it advertised either nothing or a broken placeholder,
and it flagged itself as "not directly connectable." Other nodes therefore tried
to get its data only by relaying through a third party -- and on this network
that third party is usually reachable only over I2P, which often could not be
dialled, so the fetch dead-ended and the data never arrived. Two changes fix
this. First, a node now counts as directly connectable for data when it has a
working I2P data address even without a public internet address, and it
advertises that I2P address so others can dial it directly instead of giving up
on a relay; clearnet nodes with a public address behave exactly as before, and a
node with neither simply advertises nothing (handled safely rather than emitting
a broken address). Second, when picking where to fetch a chunk from, a node now
prefers a holder it already has an open connection to over one it would have to
dial fresh, since a fresh dial to an I2P-only relay is the case most likely to
fail; among equally-connected holders it still prefers the fewest relay hops.

### 2026-06-21 - network: pin I2P session options and verify LeaseSet publication

Makes a node stop believing it is reachable over I2P when it actually is not.
For other nodes to fetch data from us over I2P, our "LeaseSet" (the directory
entry that tells the network how to reach our hidden address) must be published.
Two gaps let a node look up and running while remaining silently unreachable.
First, the I2P session was created with whatever defaults the local i2pd router
happened to use, which differ by router version and can produce a LeaseSet some
remote routers cannot use; we now pin a fixed, interoperable set of options
(both modern and legacy encryption offered, a few redundant tunnels so the
address stays continuously published instead of flapping, and standard 2-hop
tunnels). Second, the node declared itself "reachable" the instant its tunnels
were built, before confirming the LeaseSet was actually published -- so a
half-published or zombie address looked healthy in the logs. The node now does a
quick self-check after the session comes up: it asks the router to resolve its
own address and only declares success once that works, retrying briefly because
publication can lag tunnel-building by a few seconds. If resolution keeps
failing, it tears the session down and rebuilds (reusing the existing cooldown so
it does not thrash). The check is best-effort: if the router cannot perform the
lookup at all, the session is kept rather than dropped. The misleading "reachable
at" log lines now say tunnels are up but inbound reachability depends on the
LeaseSet, and only report the address as published once the self-check passes.

### 2026-06-21 - network: don't reap slow-but-progressing QDN chunk transfers

Stops a watchdog from killing large QDN data transfers that are simply slow,
which was breaking data delivery over I2P. A background safety check
disconnects any peer whose outgoing message hasn't moved for 60 seconds, to
clear genuinely dead sockets. It measures "hasn't moved" as time since the last
bytes were actually sent, which is correct -- but the timer that backs it was
only reset when bytes flowed, so it could still be holding a stale value from a
much earlier message (or from when the connection was first opened). If a peer
had been quiet for a while and then started sending a fresh chunk, the very
first moment the operating system's send buffer was momentarily full (zero bytes
sent on that attempt) could make the watchdog believe the transfer had already
been stalled for over a minute and cut the connection instantly. This hit large
512 KiB data chunks over slow I2P tunnels especially hard: such a chunk needs
roughly 85 seconds to push through a ~6 KiB/s tunnel, so it was being reaped
mid-send while still making steady forward progress, leaving fetchers stuck with
the small metadata chunk but never the data. The fix resets the no-progress
timer at the start of each outgoing message, so the 60-second window now always
measures stall time for the message currently being sent. A truly dead socket
(no bytes for a full 60 seconds) is still reaped as before; a slow-but-steady
transfer is left alone. Applies to both the chain network and the QDN data
network, which share the same watchdog.

### 2026-06-20 - build: package the current version's jar, not a stale one

Fixes a packaging foot-gun around version bumps. `build.sh` ran `mvn package`
without `clean`, so an older `target/qortium-<old>.jar` from a previous version
could linger, and both `build.sh` and `preview/package-release.sh` selected the
first `target/qortium*.jar` by name -- which is the alphabetically-lowest version,
i.e. the stale jar. Right after a version bump this could quietly package and ship
the previous version's jar. `build.sh` now runs a clean build, and
`package-release.sh` picks the jar whose name matches the project version in
`pom.xml` (falling back to the previous search only if that exact jar is absent),
so the packaged jar always matches the version being released. Build tooling only;
no node, consensus, or database behaviour changes.

### 2026-06-20 - release: move version to 1.1.1

Bumps the project version from 1.1.0 to 1.1.1, the version the node now reports to
peers and in its API (the build version becomes `1.1.1` plus the commit). This is a
Previewnet patch release whose headline is the I2P LeaseSet publication fix below,
which is what makes i2p reachability dependable enough to roll out; it also carries
the seed gateway enablement, the corrected i2p initial peers, and the macOS start
fixes already landed since 1.1.0. The change here is only the version string -- no
code, consensus, or database behaviour changes with it.

### 2026-06-20 - preview: point I2P initialPeers at regxa's chain destination

Corrects the i2p address used to reach the regxa seed over I2P. The earlier change
listed regxa's QDN/data destination by mistake, but the chain network and the data
network each have their own separate i2p destination, and the entry in `initialPeers`
must be the **chain** one. This swaps regxa's i2p initial-peer address from its data
destination (`hg3seiuul…`) to its chain destination (`3u25ana5…`) in the netcup seed
profile and the non-seed preview profile, so nodes that fall back to i2p actually find
the regxa chain node instead of looking in the wrong place. Configuration only.

### 2026-06-20 - network: fix I2P LeaseSet publication (SAM session recreate churn)

Fixes a bug that could leave a node unreachable over i2p even though i2p looked
"up". I2P only lets other people reach you after your router publishes a *LeaseSet*
(a signed set of inbound tunnels). When Core tore down its i2p session and immediately
re-opened one for the same saved i2p identity, the i2p router (`i2pd`) had not yet
finished releasing the old identity, so it handed back a hollow session that built no
inbound tunnels and published no LeaseSet — leaving the node silently unreachable while
appearing connected, and the repeated quick retries kept it stuck. The fix makes Core
wait out a short per-identity cooldown before re-opening a session for the same i2p
destination, and detect the hollow case (a session that comes back almost instantly,
which a real one never does) and rebuild it properly after the cooldown. With this,
nodes reliably publish their LeaseSet and become reachable over i2p, including i2p-only
nodes bootstrapping from the seeds. No consensus or database behaviour changes.

### 2026-06-20 - preview: enable seed gateway and add i2p initial peers

Two preview-network configuration changes for the seed nodes. First, both shared
seed nodes (`settings-preview-seed.json` and `settings-preview-seed-netcup.json`)
now turn on the QDN gateway so they can serve published data over a plain web
gateway, listening on port 8090 with loopback access enabled. Second, the i2p
addresses of the seed VPSes are added to the lists of initial peers each node
tries on startup, alongside the existing IP addresses, so nodes can also reach the
seeds over i2p. Each seed keeps listing only the other seed (not itself), and the
non-seed preview profile (`settings-preview.json`) gets both seed i2p addresses.
Configuration only; no node, consensus, or database behaviour changes.

### 2026-06-20 - scripts: portable sed and grep for macOS

Makes the shell scripts that can run on macOS use portable text tools, since macOS
ships BSD userland which differs from GNU. In `preview/start.sh`, the optional
auto-update-mode override used `sed -i "EXPR" file`; BSD/macOS sed reads the argument
after `-i` as a backup suffix, so the GNU in-place form is broken there -- switched to
a temp-file edit (that path is only reached when `QORTIUM_PREVIEW_AUTO_UPDATE_MODE` is
set, so normal startup was unaffected). The auto-update build helper
(`tools/auto-update-scripts/build-auto-update.sh`) had the same `sed -i` issue when
bumping the pom version, plus two `grep -oP` calls using PCRE lookbehind (a GNU-only
feature absent from BSD grep) to read the project name and version -- all replaced with
portable `sed`/temp-file forms that produce identical output. Part of the same
macOS-compatibility pass as the bash 3.2 array fix; no behaviour change on Linux.

### 2026-06-20 - preview: fix node start on macOS bash 3.2

Fixes `preview/start.sh` failing to launch the node on macOS, where the default
`/bin/bash` is the old 3.2 release. The launcher builds optional Java argument
lists (`nice`, headless/GUI, and JVM memory flags) as arrays, and expanded them
with plain `"${arr[@]}"`. Under `set -u`, bash 3.2 treats expanding an empty
array as an "unbound variable" error and aborts before starting Java; bash 4.4+
(Linux) tolerates it, so only macOS nodes were affected. Each expansion now uses
the `${arr[@]+"${arr[@]}"}` guard, which is empty-array safe on bash 3.2 while
behaving identically when the arrays have values. Startup only; no node behaviour
change.

### 2026-06-20 - release: move version to 1.1.0

Bumps the project version from 1.0.0 to 1.1.0, the version the node now reports to
peers and in its API (the build version becomes `1.1.0` plus the commit, replacing
the earlier `1.0.0` line). This is the first release to drop the `-preview` label
from the version number; the build itself is still a Previewnet package for testers.
The change is only the version string -- no code, consensus, or database behaviour
changes with it.

### 2026-06-19 - review: tray confirm, render perf, and doc/test fixes

Applies the fixes from a full review of the branch. The system-tray "Restart" action now asks for confirmation before shutting down and relaunching the node, matching the existing Bootstrap confirmation, so an accidental click can't restart the node. The tray "Check for updates" action no longer claims the node is up to date when the update check couldn't actually run (for example when QDN is disabled); it reports that the check failed instead. The website/app render path now skips the resource-metadata lookup for genuinely missing files (only navigation-style requests trigger it), so a missing asset returns a fast "not found". The rest are accuracy fixes: the QDN app docs now describe the new routing behaviour, the metadata endpoint path and the image-gallery extension list are corrected, and a couple of tests were tightened. No consensus or database changes.

### 2026-06-19 - docs: client guide for multi-file and private resources

Adds a developer guide for app authors covering everything in the recent QDN work: which services are multi-file, the optional entry point and how to set and read it, how the node picks a default file when none is named, how rendering and single-page-app routing behave, and how private resources are published as one encrypted archive and consumed (the app decrypts and handles file paths itself). It also writes down the parts that are deliberately the app's job rather than the node's -- the upload experience, handling the multi-file fetch case, and pairing sidecar files like subtitles to a video. The existing QDN app docs were updated to list all current private service types and point to the new guide and the encryption format. Documentation only.

### 2026-06-19 - qdn: add private variants for more resource types

Adds private (encrypted) versions of eight more resource types that didn't have one: apps, websites, blogs, file collections, image galleries, code repositories, database snapshots, and databases. A private resource is published as a single client-encrypted blob (the whole resource encrypted as one archive), so these are validated the same way as the other private types -- they must carry the encryption envelope, and publishing unencrypted data to them is rejected. This fills obvious gaps (for example file collections and image galleries could be published privately as single files but not as collections, and there was no private app/website/repo/backup type at all). The new types are additive and client-side only -- no consensus or database changes -- and the content is encrypted and decrypted entirely by the client, never by the node.

### 2026-06-19 - qdn: define publisher/accounts/group encryption modes

Fleshes out the private-resource encryption envelope so client apps can implement it. A private resource is encrypted for one of three audiences: publisher (only the publishing account can read it), accounts (a chosen set of accounts by public key), or group (members of a Qortium group). Publisher and accounts share one mechanism -- a content key wrapped to each recipient's key -- so the envelope has two wire modes (recipients and group). The documentation now fully specifies the byte layout for each mode, how multi-file private resources are handled (encrypt the whole archive as one blob), what the node validates versus what stays a client agreement, and includes client pseudocode. Encryption and decryption remain entirely client-side; the node never holds keys. No consensus or database changes.

### 2026-06-19 - qdn: stronger encryption check for private resources

Replaces the weak "does the data start with a text marker" check for private QDN resources with a structured encrypted-data envelope that Core can actually validate the shape of. When a private resource is published, Core now accepts either the new v1 envelope (a compact binary header that clients place in front of the ciphertext, identifying the encryption mode and cipher) or the original text prefix, and rejects anything that is neither -- so an app that accidentally tries to publish unencrypted data as "private" is stopped, instead of slipping through because it happened to start with the right characters. Core still never holds the decryption key (encryption stays client-side), so it validates the envelope's structure rather than decrypting; the format and a client implementation guide are documented in docs/qdn/encrypted-data-envelope.md. This is a publish/read-time check only, with no consensus or database changes, and existing resources using the old prefix continue to work.

### 2026-06-19 - qdn: add image gallery service and multi-file media

Adds a new IMAGE_GALLERY service for publishing a collection of images as one resource (it accepts only image files -- png, jpg, jpeg, gif, webp, bmp, avif, tif, tiff -- with a 50 MB cap, mirroring how the existing GIF repository works but for any image type). This keeps single images on the IMAGE service while giving galleries their own clearly-typed home, instead of overloading IMAGE or using a generic file bundle. Also switches the public VIDEO, AUDIO, DOCUMENT, and PODCAST services to allow multiple files, so a media resource can carry sidecar files (subtitles, cover art, show notes) alongside the main file, with the entry point picking the primary one.

The private variants (VIDEO_PRIVATE, AUDIO_PRIVATE, DOCUMENT_PRIVATE) and a private gallery are intentionally left single-file for now: privacy currently depends on single-file pre-encryption validation that does not safely extend to multi-file resources, so multi-file private support needs a separate design. Existing resources are unaffected, and there are no consensus or database changes (the published service id is opaque to the chain).

### 2026-06-19 - api: expose entry point in resource metadata

Lets apps read a resource's declared entry point. The resource-metadata response returned by GET /arbitrary/metadata/... now includes the optional entryPoint field, so publishing tools and viewers can show or use the main file without downloading the resource. It is included only when the resource declares one, and a resource whose only metadata is an entry point now returns metadata instead of "not found". This is a read-only mapping change with no consensus or database changes. (The bulk resource-search listings and the local preview endpoint do not yet surface entryPoint; those remain follow-ups.)

### 2026-06-19 - qdn: smart SPA routing fallback for rendered resources

Lets more QDN resources work as single-page apps while keeping static sites correct. Previously only the APP service forwarded unhandled requests to its index file (so a client-side router could handle them), and it did so for every missing file -- including missing images or scripts, which were wrongly served the HTML index. Now any rendered resource that declares an entry point gets the same routing (so a WEBSITE, for example, can be a single-page app), and the forwarding is smart: only navigation-style requests (a path with no file extension, or a browser page load) are sent to the entry file, while genuinely missing assets return a normal "not found". The fallback target is the resource's declared entry point when set, otherwise the usual index file. Plain static sites that do not declare an entry point are unchanged. This is a render-path change only -- no consensus, schema, or service-definition changes -- and it also fixes the long-standing case where a missing asset in an app was served the index page.

### 2026-06-19 - qdn: make multi-file publishing reproducible

Makes publishing a multi-file QDN resource deterministic, so the same files always produce the same published data. Previously the file order depended on the operating system's directory listing and the resource's zip archive embedded the current time, so re-publishing identical content produced a different result each time. Now the file list is sorted, and the zip archive uses a sorted entry order with a fixed timestamp, so identical content yields a byte-identical archive. This is a client-side packaging change only: there are no consensus, transaction-validation, or service-definition changes, and existing resources are unaffected. As a side benefit this removes a source of test flakiness that surfaced when publishing multi-file resources.

### 2026-06-19 - qdn: optional entry point for multi-file resources

Adds an optional "entry point" (a primary file) to QDN resources, so a resource made of several files can still resolve a sensible default file when fetched without naming one. A publisher may now declare an entryPoint when publishing; it is stored in the resource metadata and must be one of the resource's files (publishing fails clearly otherwise). When a resource is fetched without a specific file path, the node resolves the file to serve in order: a single-file resource serves its only file (unchanged); otherwise, if the metadata declares an entryPoint that exists, that file is served; otherwise the request asks for an explicit file path as before. Existing single-file and explicit-path fetches behave exactly as they did, and resources published without an entryPoint are unaffected. This is a client-side change only: there are no consensus, transaction-validation, schema, or service-definition changes, and the on-publish metadata is byte-identical when no entryPoint is set. Note: like the other metadata fields, entryPoint must be resupplied when updating a resource, otherwise it is cleared.

### 2026-06-19 - api: match public chat paths on regular preview nodes

Brings regular Previewnet nodes in line with the seed nodes for public API access, so the "use any public node" option works against ordinary nodes and not just seeds. The same three public endpoints already allowed on the seeds -- POST /chat/public/build, POST /transactions/convert, and POST /transactions/process -- are now also allowed through the public API on the standard Previewnet node config. All three preview configs now expose an identical public path list. As before, the signing endpoint and the proof-of-work compute endpoint are not exposed, so no private keys are handled and there is no public proof-of-work workload. No consensus or database changes.

### 2026-06-19 - api: allow public open-group chat sends on preview seeds

Lets public Previewnet seed nodes accept open-group chat messages without an API key and without ever receiving a private key. Adds a new keyless POST /chat/public/build endpoint that returns the same raw, unsigned chat-transaction bytes as the existing POST /chat, but does not require an API key; it shares its logic with the existing endpoint, which stays API-key protected. The caller computes the proof-of-work and signs locally, then submits the finished transaction. The two preview seed configs now also allow POST /chat/public/build, POST /transactions/convert, and POST /transactions/process through the public API. The signing endpoint POST /transactions/sign is deliberately left out so private keys are never handled by a public node. No consensus or database changes.

### 2026-06-19 - gui: show available update in system tray menu

Makes the system-tray menu remember when an update has been found so the user can act on it later. The node already notifies when an approved update is available, but that notice is easy to miss or dismiss. Now every update check -- whether the automatic periodic check or a manual one from the menu -- records the result, and while an update is known to be available the menu shows a persistent "Install update" entry alongside "Check for updates". Selecting it confirms and installs as before. The tray menu is now rebuilt each time it opens so this entry appears and disappears in step with the actual update state. The new label is translated into all supported languages.

### 2026-06-19 - gui: add check-for-updates action to system tray menu

Adds a "Check for updates" item to the desktop system-tray menu. Selecting it asks the node to look for the latest approved update, then either reports that the node is already up to date or, when a newer build is available, offers to install it right away (which restarts the node). This combines checking and installing into one flow so a check always has a clear next step. The item is hidden when the node is set to install updates automatically, since it would be redundant. The menu label, prompts, and result messages are translated into all supported languages.

### 2026-06-19 - gui: add bootstrap action to system tray menu

Adds a "Bootstrap" item to the desktop system-tray menu, shown just above "Restart". Selecting it asks for confirmation -- because bootstrapping deletes the local database and downloads a fresh copy -- and then runs the same bootstrap mechanism as the existing admin bootstrap. The item only appears when bootstrap hosts are configured, and quietly does nothing if a bootstrap or restart is already underway. The menu label and the confirmation prompt are translated into all supported languages.

### 2026-06-19 - gui: add restart action to system tray menu

Adds a "Restart" item to the desktop system-tray menu, between "Build version" and "Exit". Selecting it restarts the node in place using the same mechanism as the existing admin restart, and quietly does nothing if a restart or bootstrap is already underway. The menu label is translated into all supported languages. This is the first of several planned tray-menu additions; update, check-for-update, and bootstrap actions will follow.

### 2026-06-19 - api: add arbitrary services metadata endpoint

Adds a new read-only `GET /arbitrary/services` endpoint that lists every supported QDN service alongside its rules: numeric id, maximum size, whether it is private/encrypted, whether it is a single file or supports directories, and whether it requires validation. This information already existed inside Core but was not reachable over the API, so apps like Home and the Publish Manager had to hardcode their own copies of these limits. The endpoint lets those apps treat Core as the single source of truth instead. It needs no API key, so public Previewnet seeds can serve it. No existing behavior changes.

### 2026-06-19 - build: honor standard skipTests maven flag

Makes the build understand Maven's standard `-DskipTests` flag in addition to the repo's existing `skipJUnitTests` property. Previously a focused run like `mvn -DskipTests=false -Dtest=SomeTest test` would compile the tests but silently skip running them, because only `skipJUnitTests` was wired into the test runner. Now `skipTests` defaults to whatever `skipJUnitTests` is set to, but a command-line `-DskipTests=true/false` takes precedence, so the standard flag works as people expect. The default still skips tests, and all existing `skipJUnitTests` commands and CI steps keep working unchanged.

### 2026-06-19 - consensus: defer Previewnet feature triggers

Moves the two Previewnet consensus feature triggers from block 27000 to the temporary placeholder height 99999 while rollout is held for more review. The online-account signature V2 and asset-order bounds fixes remain ported and gated, and mainnet plus the local testnet still activate them from genesis. Because feature-trigger metadata is hash-neutral, this delay does not change the chain-config fingerprint used for peer compatibility.

### 2026-06-19 - network: quiet optional I2P fallback setup

Makes the I2P fallback startup path friendlier for standalone Core operators who do not run `i2pd`. Missing SAM now logs one clear informational message for the chain network and one for QDN/data, then moves repeated retry messages to debug while direct TCP continues normally. The root README and documentation index now point manual operators to a new I2P fallback guide that explains the optional `i2pd` setup, safe defaults, verification checks, and how to disable I2P attempts. The preview operator runbook also links to the general guide.

### 2026-06-19 - docs: record final I2P direct-primary proof

Updates the I2P fallback transport notes with the final non-loopback chain-network proof. A disposable local node and a temporary Netcup proof node showed the complete recovery path: the local node learned Netcup over direct TCP, forced a completed outbound I2P chain fallback to the same node ID, then returned to direct TCP once preferred-I2P testing was disabled and the direct address was available again. The notes also record that Regxa stayed online during the test and that Netcup's normal seed service was restored afterward.

### 2026-06-19 - docs: record chain I2P direct-primary lab validation

Updates the I2P fallback transport notes with the controlled local chain-network validation. The notes now record that a two-node lab proved the direct-primary drop branch for chain peers: a completed outbound I2P fallback peer was disconnected once a cached direct TCP route became eligible again. They also document the remaining limitation honestly: the loopback forwarding setup cannot prove final TCP replacement because the receiving node detects the forwarded `127.0.0.1` route as a self-connection, so any final chain TCP replacement proof needs a non-loopback topology.

### 2026-06-19 - docs: record I2P handshake cleanup validation

Updates the I2P fallback transport notes after deploying the stale-handshake cleanup to both public seeds. The notes now record that Netcup and Regxa are both running the cleanup builds, that the focused and full Maven test suites passed, and that the latest seed test did not leave another lingering I2P `HELLO`: Netcup restored a direct QDN/data peer to Regxa and the temporary I2P lookup failed cleanly at the SAM layer. The remaining pre-bundling gap is now narrowed to a clean chain-network live proof of direct-primary recovery, which still needs firewall control or a dedicated test hook.

### 2026-06-19 - network: clean up stale I2P handshakes

Disconnects chain and QDN/data peers that stay stuck in a pre-completed handshake state from the network schedulers instead of waiting only for the slower controller prune cycle. Outbound I2P handshake timeouts now also count as outbound failures, so a stale `.b32.i2p` fallback destination cools down before it is retried. This tightens the lingering I2P `HELLO` case found during live seed recovery testing while keeping direct TCP peers and completed I2P fallback peers on their existing paths.

### 2026-06-19 - docs: record seed I2P fallback validation

Updates the I2P fallback transport notes with the latest two-seed Previewnet validation. Regxa was brought onto the I2P branch with its own user-local `i2pd`, and Regxa/Netcup testing proved that a completed QDN/data I2P fallback connection between direct-reachable public seeds returns to direct TCP once the direct data address is restored. The notes also record that Regxa recovered its data SAM destination after `i2pd` was replaced under a running Core, while calling out the remaining live-test gaps: the chain-network direct-primary proof still needs a way to hold a direct-reachable chain peer on completed I2P without the fixed seed TCP path immediately reconnecting, and Netcup can still leave an outbound I2P data attempt in `HELLO` after this forced recovery scenario.

### 2026-06-19 - docs: record I2P fallback validation status

Updates the I2P fallback transport design notes with the latest live Previewnet validation. The document now records that Netcup and a NAT'd non-seed node recovered SAM sessions after `i2pd` restarts, that `i2pEnabled:false` kept the remote node cleanly TCP-only, that a real QDN JSON resource was rebuilt while the non-seed I2P data peer was active, and that stale I2P chain destinations now cool down on a longer retry interval. It also clarifies the remaining direct-primary live-test limitation: the current two-node non-seed setup proves fallback behavior, but does not provide a direct-reachable completed outbound I2P peer for a clean live TCP-recovery drop proof.

### 2026-06-19 - network: refresh I2P peer identity cache

Keeps the direct-primary fallback rules from losing track of a peer after restart or after an I2P handshake attempt. Completed chain I2P connections now update the same address-to-node-ID cache that TCP and QDN/data handshakes use. Direct TCP handshakes also refresh the cache for an advertised `.b32.i2p` chain address even when that I2P address was already known from an earlier run. If an outbound I2P chain or data handshake is rejected as a duplicate of an existing direct peer, the duplicate path now records the current node ID before disconnecting. Chain I2P connection attempts also use a longer failure backoff than direct TCP, because stale fallback destinations can establish at the SAM layer without completing a Core handshake. This lets the peer selector recognize or cool down persisted I2P addresses that are already covered by direct TCP, reducing repeated fallback dials while preserving I2P for peers that still need it.

### 2026-06-19 - network: restore TCP after temporary I2P fallback

Keeps direct TCP primary after a peer temporarily falls back to I2P during restart or connection-backoff windows. When I2P is not preferred and an outbound I2P fallback peer has a known direct address that the normal dialer would allow, the chain and QDN/data networks now drop the fallback connection so the existing TCP reconnect path can retry it. This prevents full outbound slots from leaving a reachable public seed or direct peer stuck on I2P after TCP becomes eligible again, while preserving I2P as the fallback for peers that still have no direct path.

### 2026-06-18 - docs: record I2P fallback validation results

Records the live fallback-mode test results in the I2P transport design notes. The document now says that non-seed chain and QDN/data peers can connect over I2P with `i2pPreferred` disabled while active public seed paths stay on direct TCP, and it captures the remaining direct-primary polish found during restart testing: temporary I2P seed paths need to move back to TCP once the direct path is eligible again.

### 2026-06-18 - network: suppress I2P fallback for connected TCP peers

Stops normal fallback mode from repeatedly dialing a peer's advertised I2P destination when that same peer is already connected over direct TCP. The chain and QDN/data peer selectors now treat I2P destinations advertised by an active IP peer as already covered, while still allowing `i2pPreferred` to force I2P for testing or privacy. Focused tests cover both chain and data selection so public seeds stay on the fast TCP path and I2P remains reserved for peers that need it.

### 2026-06-18 - docs: document I2P fallback rollout status

Updates the I2P fallback transport design notes and preview runbooks to match the current branch. The design document now records that both chain and QDN/data I2P wiring are implemented, that forced live two-node testing has validated the fallback path, and that the remaining work is normal fallback-mode validation, real QDN resource testing, recovery checks, packaging, and final PR prep. The tester guide and seed operator runbook now explain the current external `i2pd` requirement, local SAM bridge, peer `transport` field, and local-file reseed workaround for hardened hosts.

### 2026-06-18 - network: compare I2P peers without DNS resolution

Stops peer equality checks from trying to resolve `.b32.i2p` addresses through the normal DNS/socket path. I2P peer addresses are now compared directly by their peer-address kind, host, and port, while direct IP peers keep the existing socket-address comparison. This removes noisy runtime errors during I2P peer maintenance and keeps fallback peers visible without treating I2P destinations like resolvable TCP hostnames.

### 2026-06-18 - network: harden I2P peer selection visibility

Tightens I2P fallback behavior after live forced-I2P testing. The chain and data networks now skip their own advertised `.b32.i2p` destinations, avoid launching duplicate outbound I2P dials to the same peer while a previous attempt is still in progress, and log QDN/data I2P dial outcomes with the same clarity as chain dials. Connected peer API responses now include a simple `transport` field so operators can see whether each active chain or data connection is using direct IP transport or I2P without inferring it from the address string.

### 2026-06-18 - network: log I2P chain dial outcomes

Adds clear runtime logging around chain-network I2P outbound dials. Forced-I2P tests now report when the node starts a SAM `STREAM CONNECT`, whether i2pd establishes the stream, and whether the chain peer connection succeeds or fails, making fallback transport problems visible without trace-level logs.

### 2026-06-18 - network: wire I2P fallback into chain peers

Connects the I2P fallback transport to the main chain network. Nodes now bring up a separate chain-network SAM destination, advertise it as an `I2P` handshake capability, learn peer chain destinations from handshakes, preserve `.b32.i2p` addresses in normal peer exchange, and can accept or dial chain peers through I2P while keeping direct TCP as the default path. The existing `i2pPreferred` setting can force I2P for testing, and focused tests cover chain capability advertisement, peer learning, transport selection, and PEERS-message propagation.

### 2026-06-18 - network: refresh I2P SAM sessions during fallback retries

Gives each QDN I2P fallback startup attempt a fresh SAM session nickname while keeping the same persisted I2P destination keys. This prevents a slow or timed-out SAM forward setup from leaving i2pd with a stale session name that blocks later retries with `DUPLICATED_ID`; the node can keep retrying cleanly and still advertise the same stable `.b32.i2p` address once the router finishes building and publishing tunnels.

### 2026-06-18 - network: remove stale peer-version gates and harden I2P data fallback

Removes several old Qortal-era peer-version gates that blocked Qortium `1.0.0` nodes from using capabilities they already support: QDN data-peer discovery no longer requires a `6.0.0` peer, QDN metadata relay no longer filters peers by an inherited relay minimum, fast-sync no longer requires an old `5.5.0` numeric version threshold, and the unused foreign-fee message minimum is removed. This keeps compatibility decisions tied to Qortium's current protocol and capabilities instead of inherited version numbers. The QDN I2P fallback startup path is also made more resilient: if the SAM data session or inbound forward times out during startup, the node closes that failed attempt, logs the retry, and keeps trying instead of leaving I2P unavailable until restart; outbound I2P data connects now log whether I2P is disabled, not ready, or restarting after a down session.

### 2026-06-18 - network: wire I2P fallback into QDN data peers

Connects the I2P fallback transport to the QDN data network. Nodes now bring up a separate data-network SAM destination when I2P is enabled, advertise that destination as an `I2P_QDN` handshake capability, learn both direct TCP and I2P QDN routes from chain peers, and keep direct TCP as the primary path while allowing I2P as the fallback route for peers that cannot accept inbound TCP. The data-network listener handles I2P forwarded streams without blocking the selector thread, outbound data-peer connects can use the I2P stream provider, and new settings expose the SAM host, SAM port, separate chain/data key paths, preferred-transport toggle, and future embedded-router toggle. Focused tests cover the new capability round trip, handshake advertisement, disabled-QDN handling, and direct-versus-I2P data-peer learning behavior.

### 2026-06-18 - network: add I2P fallback transport groundwork

Adds the first foundation for I2P fallback networking: a small transport seam, a thin SAM v3 session client for external i2pd, persistent `.b32.i2p` destination handling, and opt-in live integration tests that prove two local SAM sessions can exchange bytes over I2P and reject an invalid destination. Peer addresses now carry an IP-or-I2P kind, parse valid `.b32.i2p` hosts without DNS or IP-literal validation, keep I2P ports out of the TCP path, and round-trip through the existing PEERS message format. This keeps direct TCP as the normal path while preparing the data and chain networks to add I2P as a fallback route for nodes that cannot accept inbound TCP connections.

### 2026-06-18 - gui: shrink startup splash logo

Reduces the startup splash logo display from 500x500 to 250x250 while keeping the splash width and status text size the same. The splash now uses less vertical space and sizes its window around the smaller logo instead of retaining the older tall frame.

### 2026-06-18 - api: mark configured development groups in group responses

Group API responses now include an API-only `isDevGroup` flag alongside the existing `isMintingGroup` flag. Both values are derived from the chain configuration active at the next block height, so clients can tell whether a group is currently configured for development authority, minting eligibility, both, or neither without guessing from the group name or ID.

### 2026-06-18 - consensus: add hash-neutral feature trigger container

Adds a generic `featureTriggers` object for future consensus activation heights and excludes that whole object from the chain-config fingerprint. Future trigger metadata can now be shipped under one hash-neutral container, so adding a new activation key later does not require a separate preparatory release just to teach older nodes another top-level field to ignore.

The two existing top-level trigger fields are still supported for the current configs and remain excluded from the fingerprint for compatibility. When a trigger height is present in `featureTriggers`, the node uses that value first; otherwise it falls back to the existing top-level field or to the disabled sentinel. Tests now cover that the whole container is hash-neutral and that unknown future trigger names can be parsed and carried without adding new feature-trigger code yet.

### 2026-06-18 - consensus: restore Previewnet feature triggers to chain config

Adds the block-27000 Previewnet activation entries for the online-account signature V2 and asset-order bounds fixes back into both bundled Previewnet chain config copies. These keys were temporarily removed while rollout risk was revisited; restoring them now keeps the coordinated Previewnet hard-fork height explicit in the chain config again.

This no longer changes the chain-config fingerprint, because the core now excludes both feature-trigger fields from the hash used during peer handshakes. That means Previewnet can carry the chosen activation metadata without splitting peer compatibility, while mainnet and the local testnet remain active from genesis and normal chain-defining config fields still affect the fingerprint. The upstream 6.1.6 comparison worksheet now matches the restored Previewnet block-27000 activation state.

### 2026-06-17 - fast-sync: write archive chunks through configured checkpoints

Lets archive nodes write a block-archive chunk that ends at a configured checkpoint even when that chunk has not reached the normal 10 MiB archive-file target yet. This keeps the default chunk size behaviour for ordinary archive progress, but makes checkpoint-backed fast-sync testable on small or young networks like Previewnet, where the whole chain up to the checkpoint can be far smaller than 10 MiB.

When the next configured checkpoint is already within the trimmed, archive-eligible block range, the archiver now points the writer at that checkpoint and relaxes the size gate for that checkpoint-ending file only. The writer still stops at the normal size target first if the range grows large enough, so large networks continue producing regular-sized chunks before the final checkpoint-spanning piece. After a successful write, the archiver advances from the last written block height, which keeps the next archive pass moving forward from the correct height. New tests cover checkpoint selection without introducing another runtime setting.

### 2026-06-17 - consensus: unpin Previewnet feature triggers from chain config

Removes the block-27000 Previewnet activation entries for the online-account signature V2 and asset-order bounds fixes from both bundled Previewnet chain config copies. With those keys omitted, Previewnet falls back to the disabled sentinel values already built into the code, so the hard-forking consensus fixes stay off until a new coordinated activation height is chosen.

The chain-config fingerprint now ignores the two feature-trigger fields in the same way it already ignores checkpoints. That means adding, removing, or revising this rollout metadata no longer makes otherwise-compatible nodes reject each other at the peer handshake. Normal chain-defining config fields still affect the fingerprint, and new tests cover both sides of that behavior. The upstream 6.1.6 comparison note now records that the Previewnet block-27000 activation was withdrawn before release.

### 2026-06-17 - fast-sync: enable archive-chunk fast-replay by default (engages only where a checkpoint is pinned)

Turns the archive-chunk fast-sync on by default, since helping new nodes catch up quickly is the whole point of the feature. The switch that was previously off is now on out of the box, but it stays completely inert unless the network's chain configuration pins a checkpoint to anchor the trust — so in practice this enables fast-sync on previewnet (which pins a checkpoint at height 24000) and changes nothing on mainnet or testnet, neither of which has a checkpoint. It also only ever runs on a genesis-fresh node, so existing nodes keep their chains untouched; a brand-new or reset node with a configured bootstrap still prefers the bootstrap. Previewnet seed nodes already serve chunks by default (serving was never gated behind this switch), so flipping this default lets a fresh previewnet node download and replay those chunks automatically instead of validating every block from genesis.

### 2026-06-17 - fast-sync: archive-chunk requester (part 2) with atomic checkpoint-anchored replay and serving-path hardening

Completes the archive-chunk fast-sync by adding the network requester that the trust core was built for, and hardens the whole feature after an adversarial security review. Still entirely OFF by default — a fresh node does nothing differently unless an operator turns it on.

The new requester (`ArchiveFastSyncManager`) is a one-shot, startup-only background task. On a genesis-fresh node that has opted in, it finds peers advertising an archive, fetches the (untrusted) chunk manifest, and downloads the block-archive chunks covering height 2 up to the release-pinned checkpoint. It downloads the checkpoint-spanning chunk first and rejects an obviously-wrong chain after a single chunk; it streams each chunk to disk and frees it before fetching the next, so memory use stays flat regardless of how far back the checkpoint is; and it refuses any manifest that does not contiguously cover the checkpoint or that claims more data than a sane archive of that height could hold. Each chunk is verified against the SHA-256 the manifest advertises (a tampered chunk is discarded) and against its own header. The blocks are then replayed and committed **all-or-nothing** under the blockchain lock: nothing is written to the database unless the entire range — including the fully validated checkpoint block — succeeds and the block at the checkpoint height reproduces the pinned signature, so a forged prefix is rolled back rather than left behind. After a successful replay the node refreshes its chain-tip view and hands off to normal sync. The manager is wired into node start-up and shut-down, gated behind a new default-off setting, and stays out of the way of a configured bootstrap.

A security review of the trust boundary found and fixed a critical flaw in the replay core: skipping the block-signature check below the checkpoint also skipped every transaction's own signature check (the only place transaction signatures are verified during replay), which would have let a malicious peer keep genuine block signatures while substituting forged, unsigned transactions underneath them. Block and transaction signatures are now verified at every height; only the genuinely expensive online-account signature and memory-proof-of-work checks are skipped below the checkpoint, which the checkpoint already attests. The chunk-serving side (on by default for archive nodes) was hardened too: a peer can no longer force repeated full-archive re-hashing by interleaving bogus requests, chunk slices are now served by a positional read instead of loading the whole file into memory, the serving handlers are bounded by per-message thread limits and guarded against stray exceptions, and the archive file caches were made safe for concurrent serving. New tests cover the manifest-coverage gate and the download-size budget; the existing archive and CORS regression tests continue to pass.

### 2026-06-17 - fast-sync: trusted archive-chunk replay core (verify + checkpoint-gated crypto-skip)

Adds the trust core of the archive-chunk fast-sync — the mechanism that lets a node build its chain state from downloaded block-archive chunks far faster than validating every block from genesis one at a time. This is the consumer half of the chunk-distribution protocol whose serving side already shipped; it is entirely OFF by default and changes nothing until explicitly enabled.

Two pieces: (1) `Block.isValid`/`areOnlineAccountsValid` gain an internal "trusted replay" mode that skips only the expensive per-block signature and memory-proof-of-work checks while still building and locally verifying all derived state — used solely for blocks strictly below a release-pinned checkpoint, whose history the checkpoint already attests. Every existing caller is unchanged (the no-argument methods delegate with trusted-replay off), so behaviour is byte-for-byte identical when the feature is unused. (2) A new `ArchiveChunkImporter` verifies a downloaded chunk against its advertised SHA-256 (content-addressing — a tampered chunk is rejected before it touches disk), sanity-checks its header against the claimed height range, writes it into the local archive, and replays its blocks with the checkpoint-gated crypto-skip. The release-pinned checkpoint is the only trust anchor; the manifest is untrusted and recomputable. New tests cover the integrity gates (genuine chunk accepted, tampered/short/wrong-range chunk rejected). The network requester that fetches chunks from peers, and full replay-to-state integration tests, follow as the next increment.

Upgrades poll creation, editing, voting, storage, and results so polls are more flexible while keeping existing single-option clients working. Poll names and option names now have matching 400-byte validation and database storage, poll descriptions can be omitted and are stored as empty text, and polls may carry an optional `startTime`; scheduled polls cannot be voted on before that time, and the start time can only be changed before the poll has started. The allowed option count rises from 100 to 1000.

Voting now supports selecting multiple options in one transaction through `optionIndexes`, while the legacy `optionIndex` field still works for single-choice votes and `0` still clears a vote. Each submitted vote replaces the voter's full active selection set, duplicate or mixed clear/real selections are rejected, and orphaning restores the previous selection set. Poll result APIs continue to report option-level counts and trust-weighted totals, now with `totalVoters` so multi-select polls can distinguish unique voters from total selected-option votes. The HSQLDB schema is bumped to version 2 with a v1 upgrade path that widens poll storage, adds start-time columns, and expands vote storage to one row per selected option.

### 2026-06-17 - lists: add "!" negation exceptions to QDN lists and make canStoreData block-first

Builds on the four-list rework. The `followedQdn` and `blockedQdn` wildcard lists now support
gitignore-style negation: an entry beginning with `!` is an exception, and within a list the last
pattern that matches a resource decides the outcome. This lets a broad rule carry narrow
exceptions — for example a `blockedQdn` of `["VIDEO", "!VIDEO/BOB"]` blocks every video except those
published under the name BOB, and the same works for `followedQdn`. (A literal leading `!` can be
written as `\!`.) Because order now matters, address-alias entries are expanded to their owned-name
patterns in place rather than appended at the end.

Blocking still always takes precedence over following — a follow never re-admits something the block
list blocks; use a `!` exception inside the block list instead. To make that precedence consistent,
`canStoreData` now checks the block list first like the rest of the code (download, serve, status,
cleanup, search): previously, under the `FOLLOWED` storage policy only, it consulted just the follow
list and ignored the block list, so a resource that was both followed and blocked could still be
retained. It is now rejected, matching `shouldPreFetchData`. New tests cover negation/last-match-wins
in the matcher and block-wins-plus-negation through the storage manager.

### 2026-06-17 - consensus: add the Previewnet height-24000 checkpoint and validate it on all full nodes

Adds the first trusted checkpoint to the Previewnet chain config — block height 24000 pinned to its block signature (verified identical across both seed nodes, and 180+ blocks deep so it is final). A checkpoint lets a node confirm its copy of history matches a known-good block at that height; it is the trust anchor the planned fast-sync will rely on so a node can accept downloaded history without being steered onto a wrong chain. Because checkpoints were already excluded from the chain-config fingerprint in an earlier update, adding this data does not change the fingerprint and so does not disturb peering.

Two supporting changes: checkpoint validation now runs on all non-lite nodes (it was previously gated to "top-only" nodes, a mode Qortium no longer supports, so the check was effectively dead code and never ran). And the behaviour on a checkpoint mismatch is now deliberate: a near-empty node (still effectively at genesis) resyncs from genesis as before, while an already-synced node logs a prominent error and does NOT wipe and resync. The latter avoids a dangerous failure mode — if a shipped checkpoint were ever wrong, every node carries the same data, so auto-wiping would make the whole network resync in a loop; a loud error lets an operator investigate instead. The checkpoint is Previewnet-only (mainnet and testnet have no chain yet).

### 2026-06-17 - lists: rework follow/block lists into four lists with wildcard QDN patterns and read-time chat blocking

Reworks how the node decides which QDN resources to mirror and which chat messages to show. Previously three lists were consulted by name or address (`followedNames`, `blockedNames`, `blockedAddresses`), and the node also scanned any list whose name *started with* one of those words (so `blockedNames_custom1`, `blockedNames_custom2`, … were all merged together). The node now consults exactly four lists, each by its exact name, and never scans prefixed list groups:

- **`followedQdn` / `blockedQdn`** — gitignore-style wildcard patterns over a resource's `SERVICE/NAME/IDENTIFIER`. `*` matches any run of characters within a segment, and omitted trailing segments match anything, so a single entry can target broad sets of resources. Examples: `BLOG_POST` (all blog posts), `APP/BOB` (any app from BOB), `VIDEO/*/cat*` (videos whose identifier starts with `cat`), `*/TOM` (anything published under the name TOM), `*/*/*fish*` (anything whose identifier contains `fish`). The NAME segment may also be an address, which is shorthand for "any name owned by that address" (resolved against current name ownership). SERVICE and NAME are matched case-insensitively; the IDENTIFIER is case-sensitive. These lists keep their previous *power*: they drive what the node auto-downloads, stores, serves and deletes — the background follower now scans recent arbitrary transactions and keeps those matching a follow pattern (and not a block pattern), and blocked resources are still prevented from being fetched/served and are cleaned up from storage. Follow-mode storage capacity, which used to be divided by the number of followed names, is now divided by the number of follow patterns.

- **`blockedChatNames` / `blockedChatAddresses`** — exact names/addresses (names case-insensitive, addresses case-sensitive) whose chat messages are hidden from this node's local chat APIs. Crucially, blocking a chat sender no longer rejects their messages during validation: the messages are still stored and relayed across the network, so other nodes are unaffected. The hiding happens only when *this* node serves chat over its REST endpoints and live websockets (message search, single-message lookup, message counts, active-chat previews, and the live message/active-chat streams), keeping page counts and previews consistent by filtering in the database query where possible.

Because the QDN search filter is now a wildcard pattern match rather than a simple name lookup, the two SQL search paths can no longer push follow/block filtering into the database query; when either is active the node filters and paginates the results in Java instead (the in-memory cache path filters before paging, so it is unaffected). The generic `/lists` API is unchanged and still manages any named list, including these four. Existing on-disk lists under the old names are no longer consulted by the node — operators who used `followedNames`/`blockedNames`/`blockedAddresses` will need to re-create their entries under the new list names (and, for QDN, as wildcard patterns).

A few deliberate behaviours are worth noting. Chat name-blocking matches the sender's *primary* name (the name shown in chat); blocking a name that someone owns only as a secondary name does not hide them — block their primary name or their address instead. The follower auto-downloads followed *named* resources; resources published without a name are not proactively swept (the same as before the change), though they are still filtered and blocked correctly wherever they are encountered. On the rarely-used service-less, latest-only resource search, a name whose newest matching resource is blocked is dropped from that result rather than falling back to an older non-blocked one.

New unit tests cover the wildcard matcher against each documented example and the new list accessors; the existing list, storage-policy, storage-capacity, cache-filter and chat test suites pass against the reworked behaviour.

### 2026-06-17 - core: prefer an explicitly-provided external blockchain config over the bundled one

Fixes a config-loading regression where the node ignored an external blockchain config file that a caller explicitly pointed at, if a config of the same name was also bundled inside the jar. The earlier change that bundles the network config (e.g. `previewchain.json`) with the release made `BlockChain.fileInstance` read the classpath-bundled resource *before* the external file, so an operator (or a test) supplying their own file named `blockchain.json` had it silently shadowed by the bundled one. The node now uses the external file at the given path when it exists, and only falls back to the bundled resource when no external file is present (erroring only when neither is found). Default mainnet startup is unaffected — it supplies no config name and so always loads the bundled `blockchain.json`, and cannot be shadowed by a stray file. This restored 22 pre-existing test failures (the account-trust, network-magic and memory-PoW config-validation tests, which write a deliberately-invalid config to a temp directory and expect it to be loaded and rejected); previewnet, testnet and the test harness all continue to load identical configuration bytes.

Replaces the placeholder `99999` activation height for both consensus feature triggers (`onlineAccountsSignatureV2Height` and `assetOrderBoundsHeight`) with their chosen values. On **Previewnet** both activate at **block 27000** — roughly 2.5 days ahead of the current chain tip at the network's real ~75-second block rate, giving the node operators time to update before the hard fork engages. On **mainnet** and the **local testnet** both are set to **0**, so the fixes apply from the very first block; neither of those chains has launched yet, so there is no legacy period to preserve and the secure behaviour is in force from genesis. The unit-test chain configurations are unchanged. Previewnet operators must be running this build before their chain reaches block 27000, or they will fork off at that height.

Fixes a universal-forgery vulnerability in the online-accounts signature scheme (upstream Qortal audit finding "c-01"). Online accounts — which determine minting eligibility and reward distribution — were signed with a custom aggregate scheme whose challenge did not depend on the signature's nonce point, allowing an attacker to forge valid-looking online-account signatures for accounts they do not control.

Once activated, online accounts and blocks use standard per-account Ed25519 signatures (challenge bound to the nonce point and the public key), each verified individually against its own public key. Blocks at and above the trigger store one signature per online account instead of a single aggregate, and block validation derives the signature count from the stored bytes so both layouts are handled. The change is gated behind a new feature-trigger height, `onlineAccountsSignatureV2Height`: below it, behaviour is byte-for-byte the legacy aggregate scheme so historic blocks replay identically; at and above it the secure per-account scheme applies. The field defaults to a disabled sentinel (fail-closed). New crypto tests reproduce the forgery and confirm the secure verify rejects it while the legacy verify accepted it, and a new test mints and validates a block end-to-end with the secure scheme active; the full existing block, minting and online-account test suites pass with the trigger off, confirming the legacy path is unchanged.

This is a hard fork — it changes block serialization at the activation height. The activation height is a PLACEHOLDER (`99999`) in `blockchain.json` and `previewchain.json` and MUST be replaced with a chosen future height, coordinated network-wide, before any release. Ported from upstream Qortal 6.1.6.

### 2026-06-17 - consensus: bound asset-order amounts behind a feature trigger (c-02)

Fixes a value-minting vulnerability in asset-order processing (upstream Qortal audit finding "c-02"). When an order's committed cost was computed, an intermediate value that exceeded the range of a signed 64-bit integer was silently truncated, which on a refund/credit path could wrap into a negative number and effectively mint asset value out of nothing.

Once activated, the node now rejects any order whose amount or price exceeds the maximum asset quantity, or whose committed cost does not fit in a positive signed long, and on the processing path it fails closed by throwing rather than silently wrapping. The change is gated behind a new feature-trigger height, `assetOrderBoundsHeight`: below that height behaviour is byte-for-byte identical to before, so existing blocks replay unchanged; at and above it the bounds checks apply. The field defaults to a disabled sentinel, so any chain config that omits the key keeps the fix off (fail-closed). New tests cover pre-activation parity, post-activation rejection, the rounded-commitment overflow and divisibility cases, and that the processing path fails closed instead of minting; the full existing asset-order test suite also passes with the trigger active, confirming the change is transparent for normal orders.

The activation height is a PLACEHOLDER (`99999`) in `blockchain.json` and `previewchain.json` and MUST be replaced with a chosen future height, coordinated network-wide, before any release — `99999` may already be below the current chain height. Ported from upstream Qortal 6.1.6.

### 2026-06-17 - docs: record 6.1.6 upstream triage decisions

Filled in the triage worksheet in the Qortal 6.1.6 comparison with the decisions made during review: which non-consensus fixes were ported (with their commit references), that the two consensus fixes (online-accounts signature rework and asset-order bounds) are deferred to a planned hard fork, and that the chat-analysis API and thread-dump diagnostics were not adopted — the former because Qortium's chat is database-backed rather than the in-memory model the upstream feature depends on, the latter because Qortium has no thread-dump scheduler.

### 2026-06-17 - core: start the data cache after bootstrap, just before the API

On startup the node builds an in-memory cache of arbitrary (QDN) resources so the resource-search API can answer quickly. That cache was being started early in startup, before the step that can replace the entire database with a downloaded bootstrap. On a node that bootstraps, the cache was therefore built from the empty pre-bootstrap database and then left stale once the real database was swapped in, so resource searches could return nothing until the cache was next refreshed. The cache is now started later — after the bootstrap and chain-validation step, and immediately before the API begins serving requests — so it is always built from the final database. Behaviour is unchanged on a node that does not bootstrap. Ported from upstream Qortal 6.1.6.

### 2026-06-17 - docs: add Qortal 6.1.6 upstream comparison

Added an inventory of the upstream Qortal changes between the 6.1.5 and 6.1.6 release points, in the same neutral style as the existing 6.1.5 comparison. It records what changed and which review bucket each change belongs to, highlights the two new consensus feature triggers (the online-accounts signature rework and the asset-order bounds fix) and their activation heights, lists the non-consensus changes, and gives porting notes for Qortium. This guides which of the 6.1.6 changes are adopted into the fork and is the companion document for the safe (non-consensus) fixes ported in the surrounding commits.

### 2026-06-17 - core: log storage and archive sizes in human-readable units

Several status log lines reported sizes as a raw number of bytes — for example "Total used: 55700516352 bytes". A new helper, `StringUtils.formatBytes`, turns a byte count into a compact binary-unit string such as "51.88 GB" or "512 bytes". The QDN storage-capacity log line and the block-archive writer's progress and total-size log lines now use it, so those messages are easier to read at a glance. This is a logging-only change with no effect on behaviour. Ported from upstream Qortal 6.1.6.

### 2026-06-17 - qdn: track hosted-data folder size incrementally instead of rescanning

To know how much of its storage allowance is in use, the node periodically measured the total size of its hosted-data and temporary folders by walking every file on disk. On a node hosting a large amount of QDN data that full scan is slow and I/O-heavy, and it ran every ten minutes. The node now keeps a running total in memory that is adjusted as files are written, deleted, or cleared to free capacity, and saves that total to a small file (`qortium-backup/ArbitraryDataFolderSizeEstimate.dat`) so it survives a restart. A full rescan still runs, but only on first start when there is no saved total, and then on a configurable schedule — by default once a day at 23:00 local time — to correct any drift. Two new settings, `dataStorageSizeCalculationHour` and `dataStorageSizeCalculationFrequency`, control that schedule. Ported from upstream Qortal 6.1.6, while keeping Qortium's correct temporary-folder measurement (the upstream version mistakenly measures the data folder twice).

### 2026-06-17 - api: exclude identified resources from default-resource searches

The arbitrary-resource search endpoint (`GET /arbitrary/resources/search`) supports a `default=true` filter that is meant to return only "default" resources — those published without an identifier. When no text query was supplied this filter was not applied at all, so identified (non-default) resources leaked into a default-only search; and when a query was supplied the default case was matched inconsistently. Now `default=true` always restricts results to default resources, a query in default mode searches names only, an empty identifier is treated as no identifier, and asking for `default=true` together with an explicit identifier is rejected as invalid criteria. The correction is applied to both the database query path and the in-memory resource cache, and three new tests cover the no-query, query, and literal-"default"-identifier cases. This brings the search endpoint in line with the `GET /arbitrary/resources` endpoint, which already had the guard. Ported from upstream Qortal 6.1.6.

### 2026-06-17 - tradebot: back up the full trade-bot batch instead of a single record

When a node takes several cross-chain trade offers at once, it prepares one trade-bot record per offer and then funds them all together. Previously the node wrote its safety backup inside that per-offer loop and saved only the single record it had just prepared, so the on-disk backup never reflected the whole batch being processed and could be left inconsistent if the node stopped partway through. The backup now runs once, after every record in the batch has been prepared, and saves all of them — so the backup matches what the node is actually about to fund. Ported from upstream Qortal 6.1.6.

### 2026-06-16 - gui: match splash screen to system theme

The startup splash screen now checks the desktop's light-or-dark appearance when the graphical Core starts. Dark mode keeps the existing black splash with the current Qortium logo and white status text, while light mode uses a white splash with an inverted black logo and black status text. The detection is best-effort across macOS, Windows, and common Linux desktops, includes a manual `qortium.splash.theme` override for light, dark, or system behavior, and falls back to the existing dark splash when the platform setting cannot be read.

### 2026-06-15 - api: add group kicks by group and group bans by member endpoints

Two new REST endpoints complete the symmetric read surface for group kicks and bans.

`GET /groups/kicks/{groupId}` returns all confirmed kick transactions that have occurred in a given group, with optional filters for kicked member address, timestamp range, pagination, and sort order. Previously only `GET /groups/kicks/member?address=` existed, which required knowing a specific member address; Q-Apps had no way to fetch the full kicked-member history for a group.

`GET /groups/bans/member?address=` returns all current bans for a given address across all groups. Previously only `GET /groups/bans/{groupId}` existed, requiring callers to probe every group individually to find a member's ban status.

Both endpoints validate their inputs and return the same data shapes as the corresponding existing endpoints (`GroupKickInfo[]` and `GroupBanData[]` respectively). The underlying repository method for kicks was extended to make the member address filter optional, which is required for the by-group query.

### 2026-06-15 - docs: prepare v1.0.0-preview.14 release notes

Added the release-prep notes for the v1.0.0-preview.14 prerelease. This preview packages the chat-history fix that keeps a group's messages visible after a member leaves, and the minter synchronization-wedge work that stops a node that is merely behind from minting a competing fork, keeps a node retrying synchronization on its own, and automatically recovers a node already stuck on a short self-minted fork. The docs index now points to the newest Core preview release-prep document.

### 2026-06-15 - core: unit-test the fork-recovery watchdog gate logic

Added automated tests covering the decision rules of the new fork-recovery step — confirming it stays inactive for a healthy or legitimately-alone node, waits out its required sustained and cool-down periods, respects its limit on how many blocks it may discard, and only acts once all of its safety conditions are met. The decision logic was separated from the surrounding machinery so it can be tested directly, with no change to how it behaves.

### 2026-06-15 - core: add Tier-3 fork-recovery watchdog (auto-orphan a stale self-fork)

Building on the synchronization-wedge prevention, this adds an automatic recovery step for a node that is already stuck on its own short side-chain. When a node's latest block is old, several distinct healthy peers are clearly ahead of it, and it has been unable to catch up for several minutes, the node now discards its own top block (just the one, with strict limits on how far back it can ever go) and asks to synchronize, so the normal, fully-checked download can take over and rejoin the real chain. It only ever discards its own blocks — it never accepts unverified ones — stays completely inactive on a healthy node or one that is legitimately alone, and can be turned off in settings.

### 2026-06-15 - core: prevent and auto-recover from the stale-catch-up minter sync wedge

A minting node that had fallen behind the network could get permanently stuck on a chain of its own making and stop catching up, even while it still had healthy connections. Two things combined to cause this: when the node's own latest block was old it would start minting new blocks on top of that old block instead of waiting to download the newer ones, and once it had done so it kept its own short side-chain because it briefly looked "heavier" than the real one; separately, the node only ever tried to synchronize in response to a message from another peer, with nothing to make it retry on its own if those messages stopped.

The node no longer mints its own competing block while a healthy, up-to-date peer is visibly ahead of it — it waits and synchronizes instead — and it now retries synchronization on its own on a periodic heartbeat so a node can no longer quietly stall. A peer that is genuinely ahead is now recognized by block height alone, removing a timing quirk that previously let the safeguard miss, and a single late or failed peer message no longer discards the rest of a batch of peer chain-tip updates.

### 2026-06-15 - chat: keep group messages from members who have left

Previously, when an account left (or was removed from) a group, all of its past messages disappeared from that group's chat history straight away. The node was filtering group messages down to only those sent by people who are members of the group right now, so anything said by someone who later left vanished the instant they left — even though the message itself had not yet expired.

The node no longer hides a group message based on whether its sender is still a member. Group messages now stay visible to everyone and simply expire naturally on the normal retention schedule, the same way they always did for members who stay. This affects the live `/chat/messages` and message-count endpoints and the chat WebSocket. The same now-unused "must still be a member" filter was also removed from an older, unused copy of the chat-message code so the two stay consistent. A new test publishes a group message from a non-member and confirms it is still returned.

Added the release-prep notes for the v1.0.0-preview.13 prerelease. This preview packages the upload-based QDN preview endpoint that lets mobile and remote-node clients preview local content without sharing the node's machine, the relaxed render content-security-policy that lets QDN-rendered apps run workers and WebAssembly, and the JAXB discriminator fix that restores the group-transaction build endpoints. The docs index now points to the newest Core preview release-prep document.

### 2026-06-14 - api: allow QDN-rendered apps to run workers and WebAssembly

When the node serves a QDN app, it attaches a content-security-policy to each file. The app's main HTML page was already allowed to run the code many apps need, but the app's separate JavaScript and worker files were served under a stricter policy that forbids the in-worker code execution and WebAssembly that engines like EmulatorJS/Emscripten rely on — so those apps failed to start even after their data had downloaded.

JavaScript assets (including worker scripts) are now served with a policy that permits that in-worker execution and WebAssembly, and that allows spawning workers from the app's own origin or from blob URLs; the app's HTML page also now allows creating workers. All other (non-script) assets stay locked to their own origin exactly as before, so the relaxation is limited to executable scripts. The local developer proxy was updated to match, so proxied development testing behaves like the node's render. A test confirms script assets receive the worker/WebAssembly policy while plain assets stay restrictive.

### 2026-06-13 - api: add upload-based QDN preview for remote clients

The existing preview endpoint builds a temporary, unpublished preview from a file or folder on the node's own machine, so it only works when the app and the node share a computer (the desktop case). This adds a companion endpoint that takes the content in the request body instead — base64-encoded, as a single file or a ZIP of a folder — so the node can build the same preview even when it runs on a different device from the app. That makes local-content preview possible from the mobile app, and from a desktop app pointed at a remote node, where handing the node a local path is impossible. (Base64 is used because that is the body format a mobile app can reliably send to the node.) A single HTML file sent for the website service is wrapped as index.html automatically, matching how the desktop preview stages a standalone page.

The decoded content is staged to a temporary location (bounded in size, and a ZIP is extracted with path-traversal protection), built into the same temporary /render preview URL the existing endpoint returns, and then deleted. The call requires the node's API key, and nothing is signed or published.

### 2026-06-13 - docs: prepare v1.0.0-preview.12 release notes

Added the release-prep notes for the v1.0.0-preview.12 prerelease. This preview packages the serving-side block-archive distribution groundwork, the new local per-block online-account history used by block online-account lookups, the preview chain configuration now bundled inside the jar, and the checkpoint-safe chain-config fingerprint change needed before trusted checkpoints can be rolled out gradually. The notes also record the tested archive message and manifest coverage, call out that automatic archive downloading remains off, and update the docs index to point at the newest Core preview release-prep document.

### 2026-06-13 - test: cover block-archive distribution messages and manifest

Adds tests for the new block-archive distribution work: wire round-trip tests for each of the new peer messages (the values survive serialization and decode unchanged), and tests that build a real two-chunk archive and confirm the manifest reports the correct chunk ranges, sizes and SHA-256 fingerprints, that raw chunk bytes match the on-disk files, and that rebuilding the manifest over the same archive produces an identical result.

### 2026-06-13 - api: expose block-archive manifest endpoint

Adds a read-only API call, GET /blocks/archive/manifest, that returns this node's block-archive manifest as JSON: the archive format version and, for each chunk, its height range, SHA-256 and size. This lets tooling (for example a stable node that publishes a canonical manifest for others to verify against) read the manifest without going through the peer-to-peer layer. It returns an error if the node isn't keeping a block archive.

### 2026-06-13 - network: add block-archive manifest and chunk distribution protocol

Adds the peer-to-peer messages that let nodes share block-archive data directly: one pair to request and return a node's archive manifest, and one pair to request and return a slice of an archive chunk. Chunk files are larger than a single network message may carry, so chunks are transferred in byte-range slices and reassembled by the requester, which can then verify the whole chunk against the manifest. Nodes also now advertise, during the connection handshake, how far they have archived, so a node can later pick peers that hold the ranges it needs.

For now this is only the serving and advertising side: a node answers these requests (controlled by a new setting, on by default) but nothing yet downloads from peers. A second setting is reserved for the future download-and-replay step and is off. Everything here is additive and backward-compatible: the new advertised capability is not part of the check that decides whether two nodes are on the same network, and a node that doesn't recognise the new message types simply ignores them without dropping the connection. That means this can roll out gradually across the network with no coordinated upgrade, priming peers to serve archive data before the download side is switched on later.

### 2026-06-13 - core: add block-archive chunk and manifest read API

A node that keeps a block archive stores it as a series of fixed range files (for example "blocks 2 to 1247"). This adds the ability to read that archive as discrete, shareable chunks: list the chunk ranges, read a chunk's raw bytes, and build a manifest — a list of every chunk with its height range, size, and a SHA-256 fingerprint of the chunk file.

Because archive chunks are byte-identical on any node that archived the same blocks, the manifest is reproducible: two nodes produce the same fingerprints. That is what will later let a node download archive chunks from many peers and verify each one against a trusted manifest before trusting its contents. The manifest is cached and rebuilt only when the archive changes. This is read-only groundwork and changes nothing about how existing nodes behave.

### 2026-06-13 - core: exclude checkpoints from the chain-config fingerprint

Nodes refuse to connect to peers running a different chain configuration, by comparing a fingerprint computed from the whole config file. That fingerprint is now computed with the optional "checkpoints" list left out.

Checkpoints are a trust aid that lets a node confirm its copy of history matches known-good block signatures at chosen heights; they do not define the chain itself, and two nodes with different checkpoint lists (or none) are still on the very same network. Including them in the fingerprint would have meant that simply adding or updating a checkpoint made existing nodes treat the updated ones as a foreign network and stop talking to them — a forced, all-at-once upgrade every time.

With checkpoints excluded, the fingerprint no longer changes when checkpoints are added or edited, so checkpoint data can be rolled out gradually without splitting the network. This change is deliberately introduced while no network has any checkpoints yet, so it does not alter any current fingerprint: old and new builds compute the same value and keep peering normally. It is the groundwork that lets trusted checkpoints be added in a later, separate step.

### 2026-06-13 - preview: bundle preview chain config inside the jar

The preview network's chain configuration (previewchain.json) is now packaged inside the release jar, and the node loads it from there. Previously this file only existed as a loose file shipped alongside the jar, which meant the config — and anything we want to ship with it, such as trusted checkpoints — could go missing, get edited by hand, or fall out of step with the running code.

When a node is told to use a named chain config, it now looks for that config bundled inside the jar first and uses it when present; if the name isn't bundled (for example a custom or local testnet config), it falls back to reading an external file exactly as before. The bundled preview config is a byte-for-byte copy of the existing one, so the chain it describes is unchanged: nodes on the old and new builds compute the same chain-config fingerprint and keep peering with each other normally. Mainnet already loaded its bundled config this way; this brings preview into line.

### 2026-06-13 - core: track per-block online accounts for historical lookup

Each block records which accounts were online using compact positional numbers — a slot in the constantly-changing list of all minting accounts — rather than the accounts themselves. That works for validating a block as it arrives, but the numbers stop meaning anything once minting accounts join or leave, so asking the node "who was online for block N?" later returned nothing useful (an empty list, even for very recent blocks). This made it impossible for apps to show the online accounts behind a block.

The node now keeps its own local record, written as each block is processed, of the actual reward-share identities that were online for every block — stored as stable keys that stay meaningful no matter how the minting set changes afterwards. The block online-accounts API reads this record first and falls back to the old behavior only for blocks a node processed before this change. This is purely local, node-side data: it does not change the blockchain, block contents, or validation in any way, so nodes can adopt it independently without a coordinated network upgrade. A node that re-syncs from scratch fills in the full history; a freshly bootstrapped node fills in from its bootstrap point onward. The record is removed for any block that gets orphaned.

This also fixes two latent crashes in the same lookup that previously made it silently return an empty list: one when an online account was at level 0, and one when any account owned more than one registered name. With the index in place and those crashes fixed, the block online-accounts lookup returns real data for the first time.

### 2026-06-12 - preview: fix relative release package output paths

The preview package builder accepted `--output=target/...` in its usage text and release-prep docs, but it changed into the staging directory before invoking `zip`, so relative output paths were interpreted from the wrong location and failed. The script now resolves caller-relative output paths to absolute paths before packaging, so documented release commands create the preview zip where operators expect.

### 2026-06-12 - docs: prepare v1.0.0-preview.11 release notes

Added the release-prep notes for the v1.0.0-preview.11 prerelease. This preview packages the launcher merge behavior that preserves local operator settings across restarts, the name-free QDN preview endpoint for apps that need to preview files or folders before an account has a registered name, and the small git hygiene cleanup for local assistant notes and generated update-package artifacts. The docs index now points to the newest Core preview release-prep document.

### 2026-06-12 - api: add name-free QDN preview endpoint for any service

QDN previews used to be possible only through the publish endpoints, which insist on a registered name, a synced blockchain, and an accurate clock even though a preview never touches the chain — that is why the preview feature in other clients refuses to work for accounts without a name. A new `POST /arbitrary/preview/{service}` endpoint now accepts a local file or directory path and returns a temporary viewing URL for any QDN service — websites and apps, but also videos, audio, images, and documents — so client apps like Qortium Home can let anyone check how content will look and behave before publishing it. The preview endpoint also reports a proper error instead of a success message when a preview cannot be generated.

### 2026-06-12 - preview: preserve local settings changes across restarts

The preview launcher used to rebuild the runtime settings file from the release template on every start, so any setting changed through the node's settings API or by editing the file by hand — for example enabling the API documentation page — silently reverted to the default on the next stop/start cycle. The launcher now merges instead: a new `MergeSettings` helper inside the node jar compares the runtime settings file against a snapshot of the template that generated it, keeps every setting the operator added, changed, or removed, and lets settings the operator never touched keep following the template shipped with each release. This works the same on Linux/macOS and Windows launchers, existing nodes keep their current changes on first upgrade, and `reset` still returns a node to a clean template state.

Local assistant notes and generated update-package artifacts are now ignored by git, keeping `CLAUDE.md` and `qortium.update` out of normal working-tree status while preserving the source, tests, and release files that should be reviewed and committed.

### 2026-06-11 - qdn: preserve accent setting across app renders

QDN app rendering now carries the selected accent setting through Core-rendered pages, loading screens, development proxy pages, and in-app navigation links, matching the existing theme, language, and text-size propagation. The injected page metadata escapes the accent value before exposing it to app JavaScript, so malformed query values cannot break out of the generated script block.

### 2026-06-11 - core: keep restart tray visible during handoff

Restart, bootstrap, and auto-update handoffs now keep their flashing tray indicator in the helper process that survives after the old Core shuts down, instead of trying to animate from the Core process that is about to exit. Normal restarts also avoid the old fixed wait sequence by polling for shutdown and repository-lock release, so the node can come back as soon as it is ready while keeping bounded safety waits. Auto-update restarts now launch the installed `qortium.jar` after replacement instead of continuing from the staging update jar.

### 2026-06-10 - docs: prepare v1.0.0-preview.9 release notes

Added the release-prep notes for the v1.0.0-preview.9 prerelease. This preview packages the new minting-group lookup API used by Qortium Home and the chat app's start-minting flow, the completed translation pass across all twenty Home languages with its CI completeness test, and the remaining Electrum TLS and developer-proxy hardening. The notes also record that both public preview seeds are switching to QDN auto-update for this release.

### 2026-06-10 - api: report minting groups in group lookups

Group API responses now say whether each group is one of the chain's configured minting groups at the current height. The flag appears in the group list, group search, single-group lookup, groups-by-owner, and groups-by-member endpoints, so apps like Home and the chat app can show minting-related options only where they apply. The endpoints also now share one common routine for filling in the extra display fields (member count, owner's primary name, and the new minting flag), so all group lookups report them consistently.

### 2026-06-10 - i18n: add Portuguese translations

Added Portuguese translations for all three Core message catalogs — API errors, transaction validation results, and the system tray menu — completing Core's language parity with the Home app's twenty languages. Vocabulary follows the Home app's Portuguese catalog (for example nó for node, pares for peers, and cunhagem for minting), written in the same neutral Portuguese readable by both Brazilian and European users. The CI translation test validates the new bundles automatically.

### 2026-06-09 - i18n: add Estonian translations

Added Estonian translations for all three Core message catalogs — API errors, transaction validation results, and the system tray menu — bringing Core toward language parity with the Home app, which gained Estonian alongside its other new languages. Vocabulary follows the Home app's Estonian catalog (for example sõlm for node, partnerid for peers, and mintimine for minting) so users see consistent terminology across the stack. The CI translation test validates the new bundles automatically.

### 2026-06-09 - i18n: add Arabic translations

Added Arabic translations for all three Core message catalogs — API errors, transaction validation results, and the system tray menu — bringing Core toward language parity with the Home app, which gained Arabic alongside its other new languages. Vocabulary follows the Home app's Arabic catalog (for example node, peers, height, and minting terms) so users see consistent terminology across the stack. The CI translation test validates the new bundles automatically.

### 2026-06-09 - test: enforce translation bundle completeness in CI

Translation completeness used to be checked by a standalone helper program that someone had to remember to run by hand, which is how a missing API error key went unnoticed across all seventeen languages. That helper is now a regular JUnit test that verifies every language carries exactly the keys the code can ask for — API error names, transaction validation results, and system tray labels — and that the root English fallback bundles stay identical to the English bundles. The pull request workflow runs the new test alongside the existing API regression test, so any future bundle drift fails CI instead of shipping silently.

### 2026-06-09 - i18n: honor full locale tags for translation lookups

API error translation previously kept only the bare language code from a client's request, so a browser asking for "zh-CN" or "zh-TW" was reduced to "zh" — which has no bundle — and Chinese clients always received English error messages. The API now passes the client's full locale tag through to the translator, so Simplified and Traditional Chinese resolve to their own bundles. The default value of the `localeLang` setting was widened the same way, from the machine's bare language code to its full tag, so nodes on region-specific locales pick the right bundle out of the box; existing explicit `localeLang` values keep working unchanged.

### 2026-06-09 - i18n: fall back to English when a language has no translations

Previously, when Core was asked for a language it has no translations for — for example a node running on an Arabic- or Turkish-language machine — every translated string rendered as a raw placeholder like `!!ar:SysTray.MINTING_ENABLED!!`, because the lookup had no final fallback. Each translation bundle now ships a root English copy that is served whenever no language-specific bundle matches, and the translator no longer detours through the machine's default language on the way there, so the fallback is always predictable English rather than whatever language the host system happens to use.

### 2026-06-09 - i18n: rename Japanese translation bundles from jp to ja

Japanese translations were stored under the "jp" suffix, but "jp" is the country code — the language code that Java and browsers actually send is "ja". Because of that mismatch, a node running on a Japanese-language machine, or an API client asking for Japanese, never found the Japanese bundle and saw raw placeholder text like `!!ja:SysTray.MINTING_ENABLED!!` instead. The three Japanese bundles are now named with the correct "ja" code, matching the code the Home app uses, so Japanese systems pick up the translations automatically.

### 2026-06-09 - i18n: add missing LITE_DATA_CONFLICT API error translations

The API error catalog defines a LITE_DATA_CONFLICT error for lite nodes that receive conflicting answers from different peers, but none of the seventeen translation bundles carried a message for it, so the project's translation checker flagged every language as out of sync. Every ApiError bundle now includes a translated message for this error, and a stray double space in the Romanian transaction-validity bundle was tidied so all bundles parse with identical keys. The translation checker now reports every bundle in sync.

### 2026-06-09 - security: corroborate ElectrumX chain height across servers

Hardened height-based cross-chain decisions against a single malicious or lagging ElectrumX server. `getCurrentHeight()` now samples a bounded subset of connected servers and returns the median reading, so one server lying in either direction cannot skew the refund/locktime timing that bounds atomic-trade safety, and persistent height outliers are penalized so the pool drifts away from them. The check is fail-safe — it never throws or stalls on disagreement, briefly caches the corroborated height to bound load, and falls back to a single-server read when too few servers are connected to corroborate.

### 2026-06-09 - crosschain: refresh Electrum server list with TLS pins

Regenerated the bundled Electrum server list with the updated refresh tool so every SSL server now ships a pinned `certificateSha256Fingerprint` captured from its live leaf certificate. All 442 SSL entries across 18 coin/networks were re-verified against their chain's genesis hash and current height during the refresh, restoring pinned connectivity for the many self-signed servers that strict validation had been rejecting — including NMC, which previously had no usable default servers. LBC keeps its single plaintext TCP seed because no public SSL LBC servers verified; it remains gated behind the existing `allowPlaintextElectrumServers` opt-in.

### 2026-06-09 - security: pin generated Electrum TLS certificates

Taught the Electrum server refresh tool to capture each reachable SSL server's current leaf certificate SHA-256 fingerprint and write it into the generated server list as `certificateSha256Fingerprint`. Fingerprints are captured with a trust manager that records the leaf certificate and then deliberately aborts the handshake, so the generator never trusts an unverified certificate, and self-signed servers are pinned and kept instead of being dropped by strict verification. Regenerating the bundled list now ships explicit pins, giving cross-chain connections certificate-pinned identity for the default servers without a trust-on-first-use exposure window.

### 2026-06-09 - security: add Electrum TLS trust modes with first-use pinning

Added an `electrumTlsTrustMode` setting (`STRICT`, `PINNED_ONLY`, `TOFU`) that governs how SSL ElectrumX servers are trusted when they carry no explicit certificate pin, and made trust-on-first-use the default. In `TOFU` mode Core records each server's leaf certificate SHA-256 fingerprint on the first connection into a persistent `lists/electrum-tls-fingerprints.json` store, then pins to it for every later connection, so a changed certificate is rejected instead of silently re-trusted. This restores connectivity to self-signed ElectrumX servers — which strict certificate validation had begun rejecting — while keeping explicit per-server pins authoritative, `STRICT` available for publicly trusted certificates only, and `PINNED_ONLY` available for operators that want to refuse any unpinned server. A new design note documents the trust model and the CodeQL disposition for the remaining pinned trust-manager alert.

### 2026-06-08 - security: constrain dev proxy asset content types

Changed the developer proxy's non-HTML streaming path so it no longer forwards arbitrary upstream content types directly to the browser. The proxy now defaults streamed assets to `application/octet-stream`, only preserves known frontend asset MIME types, and keeps content-sniffing protection in place so document-like responses such as XML are not rendered through the generic asset stream.

### 2026-06-08 - security: harden dev proxy response streaming

Changed developer-proxy responses so HTML, non-HTML streams, and proxy error bodies include browser content-sniffing protection, with plain-text proxy errors also receiving a restrictive content security policy. The developer proxy still intentionally renders loopback-only development HTML after injecting the QDN bridge, and that intentional local-development render path is now documented for CodeQL instead of being reported as an unreviewed XSS finding.

### 2026-06-08 - docs: prepare v1.0.0-preview.8 release notes

Added a release-prep note for the next Core prerelease after the security-hardening PR merges. The note records the intended preview tag, release highlights, operator compatibility notes, validation already run on the PR, post-merge packaging steps, and a draft GitHub prerelease body with placeholders for final build hashes and the merged commit.

### 2026-06-08 - security: avoid exposing upload chunk error details

Changed QDN chunk upload rejection responses so oversized chunks still return `413 Payload Too Large` but no longer include internal exception text in the response body. Core continues to log the rejected chunk context for operators while callers receive a fixed, non-revealing error message.

### 2026-06-08 - security: reject overloaded QDN chunk processing

Changed QDN chunk processing so a saturated chunk worker pool rejects new chunks instead of running validation and disk I/O on the submitting message worker. When the chunk processor queue is full, Core now logs the dropped chunk and disconnects the sending peer, preserving the dedicated chunk pool boundary during burst load.

### 2026-06-08 - security: protect chain parameter builders

Changed chain-parameter transaction-builder endpoints so they require the Core API key before constructing unsigned update transactions. The builders now share a single authorization and production-mode guard, advertise `apiKey` security in the generated API docs, and return the existing unauthorized API error when callers omit or send an invalid key.

### 2026-06-08 - security: downgrade raw QDN HTML downloads

Changed raw QDN file downloads so browser-executable HTML and XHTML MIME types are served as `application/octet-stream` instead of being trusted from the file extension. QDN apps and sites still render through the dedicated render path, while raw download responses no longer encourage browsers to execute stored HTML directly from the download endpoint.

### 2026-06-08 - security: stop reflecting CORS request headers

Changed API CORS responses so Core no longer echoes arbitrary headers from browser preflight requests. The allowlist is now fixed to the expected API headers, including `X-API-KEY`, which keeps browser compatibility for legitimate calls while removing a header-reflection path from public API responses.

### 2026-06-08 - security: generate API SSL keystore passwords

Changed API SSL startup and certificate regeneration so Core no longer creates generated PKCS12 keystores with the inherited static `default` password. When SSL starts with the legacy default still active, Core now generates a random URL-safe keystore password, saves it into the active settings file atomically, updates the live settings instance, and reuses operator-configured passwords unchanged.

### 2026-06-08 - security: bound QDN chunked uploads

Changed QDN chunk upload handling so Core copies incoming multipart chunks through a bounded temp-file path before replacing stored upload chunks. Chunked uploads now reject requests that would push the assembled upload over the QDN maximum file size with `413 Payload Too Large`, and oversized attempts clean up partial temp files instead of allowing API-key-authenticated callers to grow the upload directory without bound.

### 2026-06-08 - security: bound dev proxy HTML buffering

Added a decoded-size limit for developer-proxy HTML responses before Core buffers and rewrites them for local app development. Oversized HTML, including compressed responses that expand beyond the limit, now returns `413 Payload Too Large` instead of allowing an upstream development server to grow Core heap usage without bound, while non-HTML proxy responses continue to stream directly.

### 2026-06-08 - security: validate QDN download byte ranges

Changed QDN file downloads so HTTP `Range` headers are parsed with strict single-range validation before streaming starts. Malformed or unsatisfiable byte ranges now return `416 Requested Range Not Satisfiable` with the proper `Content-Range` response instead of falling through to unhandled parsing errors or invalid content-length math, and large valid ranges use long content lengths instead of truncating to an integer.

### 2026-06-08 - security: validate Electrum TLS certificates

Replaced the all-trusting Electrum TLS socket factory with default certificate validation and optional SHA-256 certificate pins for explicitly trusted self-signed Electrum servers. Electrum server settings, generated server resources, API server info, and the refresh tool now preserve `certificateSha256Fingerprint` metadata so pinned servers can be configured without weakening TLS validation for every SSL connection.

### 2026-06-08 - security: require explicit developer proxy enablement

Changed the developer proxy so it cannot be started unless `devProxyEnabled` is explicitly set, while keeping start and stop protected by the API key. The proxy now omits `unsafe-eval` from its default HTML content security policy, offers `devProxyUnsafeEvalEnabled` only as a deliberate development compatibility option, and documents that proxied HTML is trusted local development content rather than a production safety boundary.

### 2026-06-08 - security: require opt-in for plaintext Electrum servers

Changed Electrum-compatible BTC-like server selection so plaintext TCP servers are ignored unless `allowPlaintextElectrumServers` is explicitly enabled. Core now applies that policy to generated defaults, configured server overrides, peer-discovered servers, manual add-server requests, and the final socket creation path, keeping SSL as the normal cross-chain transport while preserving a deliberate compatibility escape hatch.

### 2026-06-07 - api: add QDN text size render context

Added text-size support to the QDN render context alongside the existing theme and language values. Render and dev-proxy requests can now pass a `textSize` query parameter, Core injects it into rendered app HTML as `_qdnTextSize`, and the QDN app helper preserves it when apps link to other QDN resources.

### 2026-06-07 - api: honor QDN render identifiers in authorization

Updated QDN render authorization so Core checks the identifier that is actually being rendered instead of always checking only the service and publishing name. Identifier-specific authorizations now protect a single resource, while service/name authorizations still intentionally cover all identifiers under that published service when a broader grant is requested.

### 2026-06-06 - api: fix group bans response schema

Corrected the API documentation for the group bans endpoint so `/groups/bans/{groupid}` advertises `GroupBanData` responses instead of join-request objects. This matches the endpoint's actual return value and keeps generated API docs from implying that bans and pending join requests share the same response shape.

### 2026-06-06 - docs: fix preview runtime directory names

Corrected the managed desktop runtime examples in the preview README so they use the Qortium Home and Core app-data folder names. The preview launcher guidance now points managed installs at `qortium-core` for Core runtime files and `qortium-home` for Home data instead of the old typoed `qortal-*` paths.

### 2026-06-06 - preview: support persistent runtime directories

Changed the preview launchers so generated settings, database files, QDN data, logs, PID files, and API keys can live in a stable runtime directory outside the release folder. The launchers now rewrite the generated local settings to use that runtime directory, and auto-update restarts keep the PID, log directory, and Log4j settings in the replacement process, which lets managed desktop installs keep the same synced Core data and API key across app updates instead of creating a fresh runtime folder each time.

### 2026-06-04 - Stop auto-update restart after failed jar replacement

Changed the auto-update apply helper so it only restarts Core after the verified replacement JAR has actually been copied into place. If the replacement JAR is missing or cannot be written after the retry window, the helper now stops instead of relaunching the existing old JAR, which prevents an approved update from cycling through the same download, failed apply, and restart path repeatedly.

### 2026-06-02 - Preserve preview pid files across auto-updates

Changed the preview launchers and auto-update restart path so Core keeps track of the replacement Java process after an approved update restarts the node. Preview `run.pid` files now get refreshed when the updated process starts, including for already-running preview nodes that still have an existing `run.pid`, which keeps operator scripts and status checks pointed at the live process instead of an old pre-update PID.

### 2026-06-02 - Refresh tray sync progress from peer height

Changed the tray tooltip so its syncing percentage and blocks-remaining count use the same current peer-height progress calculation as the node status API. This keeps the desktop tooltip moving while a preview node catches up, instead of leaving an older remaining-block estimate visible after the local height has advanced.

### 2026-06-02 - Expose preview peer reachability diagnostics

Added inbound and outbound peer counts plus P2P and QDN reachability flags to the node status response so preview testers can tell the difference between outbound-only connectivity and public reachability. Preview participants now target four outbound chain peers when enough reachable peers are available, and the preview docs explain how firewall or router forwarding affects peer counts.

### 2026-06-01 - build(deps-dev): bump org.apache.maven.plugins:maven-surefire-plugin from 3.5.5 to 3.5.6

Updated the Maven Surefire Plugin to the current patch release so Qortium's JUnit test runner stays current. This keeps the existing Maven test workflow and skip flags intact while picking up upstream Surefire maintenance fixes and improvements.

### 2026-06-01 - build(deps-dev): bump org.apache.maven.plugins:maven-dependency-plugin from 3.10.0 to 3.11.0

Updated the Maven Dependency Plugin to the current minor release so Qortium's build tooling stays current. This keeps the existing Swagger UI unpacking workflow intact while picking up upstream dependency-plugin maintenance fixes and improvements.

### 2026-06-01 - build(deps-dev): bump org.webjars:swagger-ui from 5.32.5 to 5.32.6

Updated the bundled Swagger UI webjar to the current patch release so Qortium's generated API documentation interface stays current. The build still unpacks, patches, and serves Swagger UI the same way, while picking up upstream Swagger UI maintenance and dependency fixes.

### 2026-06-01 - build(deps): bump org.apache.tika:tika-core from 3.3.0 to 3.3.1

Updated Apache Tika Core to the current patch release so Qortium keeps the dependency used for upload MIME and extension detection current. This preserves the existing QDN upload detection path while picking up upstream Tika maintenance fixes and dependency updates.

### 2026-06-01 - Document remaining code scanning triage

Added a tracked security triage note for the remaining GitHub CodeQL alerts so the project can separate intended QDN, local-file, developer-proxy, and ElectrumX compatibility behavior from findings that still need design work. This gives future alert dismissals and fixes a shared reference instead of treating the remaining scanner count as one generic bug list.

### 2026-06-01 - Harden cross-chain ledger CSV responses

Changed cross-chain trade ledger exports so market, currency, fee, and exchange labels are escaped before being written into CSV rows. This keeps the ledger export readable while preventing those labels from breaking CSV columns or being treated as spreadsheet formulas when opened.

### 2026-06-01 - Resolve ZIP extraction paths through shared guard

Changed ZIP extraction so archive entries are normalized through the shared relative-path guard before Core creates directories or writes files. Absolute archive entries are now rejected explicitly, and the streaming unzip path has matching traversal coverage, keeping QDN archive extraction inside its intended destination directory.

### 2026-06-01 - Constrain repository data imports to export files

Changed repository data imports so Core reads only a named file from the configured export directory instead of accepting an arbitrary local filesystem path. Startup recovery, bootstrap re-imports, and the admin import endpoint now pass export filenames directly, which keeps local trade-bot and minting-account restore workflows intact while narrowing the remaining repository import path scan surface.

### 2026-06-01 - Parameterize asset balance filters

Changed the asset-balance repository query so asset ID filters are bound as prepared-statement parameters instead of being written directly into the temporary `VALUES` table SQL. The public API already validates those filters as numeric asset IDs, and this keeps the database path consistent with the address filters while reducing the remaining SQL-injection scan surface.

### 2026-06-01 - Clean up ZIP entry sanitizer alerts

Changed ZIP entry-name cleanup to use direct character handling instead of regular expressions, so uploaded names with repeated whitespace cannot trigger slow regex behavior. Also documented the directory inspection step for authenticated local file uploads as intentional, keeping the existing local upload workflow intact while preventing the scanner from treating the recent ZIP-entry validation change as a new path issue.

### 2026-06-01 - Validate ZIP archive entry names

Changed ZIP creation so archive entry names are sanitized and checked as safe relative paths before they are written into an archive. Unsafe enclosing folder names such as parent-directory traversal are now rejected, while ZIP extraction continues to keep sanitized entries inside the target directory. This tightens archive handling without changing the normal QDN compression and extraction flow.

### 2026-06-01 - Guard AT timestamp height arithmetic

Changed automated-transaction timestamp math so block-height additions are done explicitly in `long` values and checked before converting back to the integer height expected by the CIYAM timestamp type. This removes an implicit narrowing conversion flagged by the scanner and makes an impossible overflow fail clearly instead of silently wrapping the target block height.

### 2026-06-01 - Contain upload and list filenames

Added a shared helper for resolving a single filename inside a known base directory, then used it for chunk-upload working files, raw string and base64 upload temp files, and local resource-list JSON files. Upload chunk directories now reject path-like service, name, identifier, filename, and chunk values instead of trimming them down to a leaf name, and resource lists can no longer be created or loaded through traversal-style names. This narrows another set of path-handling security findings while keeping normal chunked QDN uploads and list persistence behavior intact.

### 2026-06-01 - Harden browser-facing security boundaries

Tightened several browser-facing paths highlighted by the security scan. Q-App fallback navigation now confirms generated resource links stay on the current origin before redirecting, the developer proxy validates its loopback source before building the upstream URL, QDN plain-text responses now declare a plain-text content type while the loading page keeps an HTML content type, loading-page template values are escaped before entering JavaScript strings, and cross-chain ledger downloads reuse the safe attachment filename helper. This reduces the remaining XSS, open-redirect, and SSRF scan surface without changing normal QDN rendering, developer proxy, or ledger download behavior.

### 2026-06-01 - Contain arbitrary download file paths

Added a shared filesystem helper for resolving request-style resource paths inside a fixed base directory, including leading-slash paths that should still mean "inside this resource." Raw `/arbitrary` downloads now use that helper for the `filepath` query parameter, and QDN rendering delegates to the same helper, so traversal attempts and invalid path text are rejected consistently before Core reads or streams files.

### 2026-06-01 - Contain QDN render file paths

Changed QDN rendering so requested file paths are resolved through the existing safe base-directory helper before Core reads or streams content from an extracted resource. Leading slashes are still treated as paths inside the QDN resource, but parent traversal, backslash traversal, and invalid path text are rejected before a filesystem path is used. This keeps render requests inside the extracted QDN directory without changing normal APP, WEBSITE, or single-file resource routing.

### 2026-06-01 - Harden QDN render metadata escaping

Changed the QDN HTML rewrite path so injected render metadata is written as escaped JavaScript string data instead of raw script markup, and so generated script, base, and meta tags are built as DOM elements. Relative render assets now receive encoded identifier query parameters without breaking URL fragments, Q-App navigation URLs encode service, name, identifier, path, and query values before building links, and the gateway modal writes message text without treating it as HTML. This reduces the QDN browser-side XSS alert surface while keeping the existing render, gateway, and proxy flows intact.

### 2026-06-01 - Address first CodeQL security findings

Removed an unused API response-unmarshalling path that exposed XML parsing risk, tightened the developer proxy so it only opens loopback HTTP targets, made group approval threshold serialization check the byte range explicitly, sanitized attachment download filenames before building response headers, stopped chunk-upload errors from returning internal exception details, replaced regex-heavy filename cleanup with direct character handling, and changed a local key-storage test page to write private key text without treating it as HTML. This starts reducing the inherited CodeQL alert baseline with narrow fixes that do not change chain rules or QDN storage behavior.

### 2026-06-01 - Move repository references to QortiumDev main

Updated the current repository links, branch-targeted automation, release helper defaults, preview operator and tester instructions, gateway help links, Windows installer metadata, and proxy test fixture to use `QortiumDev/qortium-core` on the `main` branch. This prepares Qortium Core to live under the project organization with a normal default branch while leaving historical changelog and dependency-provenance references untouched.

### 2026-06-01 - Add Core-managed direct private chat helpers

Added local API-key-protected helpers for direct private chats so desktop callers can ask Core to resolve recipient public keys, encrypt direct messages, sign and store CHAT transactions, and list direct conversations with decrypted data when the message uses Qortium's new Core-managed direct message format. This keeps private keys inside the trusted local API boundary and gives Qortium Home a safer surface to build direct messaging on without copying QDN app-side crypto.

### 2026-06-01 - Avoid reserved PID variables in the Windows preview stop helper

Renamed the Windows preview stop helper's local process ID variables so they no longer conflict with PowerShell's built-in `$PID` value. This lets the helper read `run.pid`, stop the preview node, and clean up stale PID files without failing before the stop logic runs.

### 2026-06-01 - Capture Java version output safely in the Windows preview launcher

Changed the Windows preview launcher so Java version detection reads the `java -version` output through redirected process streams instead of treating Java's stderr output as a PowerShell error. This keeps the Java 17 check working under strict error handling before Core starts.

### 2026-06-01 - Hide the Windows preview Java process window

Changed the Windows preview launcher so it starts the Java process without leaving a visible command window behind. This keeps Qortium Home's managed Core startup quieter for Windows testers while preserving the same process arguments, working directory, PID file, and preview log files.

### 2026-05-29 - Tighten the coverage profile baseline

Made the coverage profile easier to use and more meaningful for future checks. Running the coverage profile now turns unit tests on automatically, writes the JaCoCo report during verification, ignores generated Zcash protocol stubs that are not useful coverage targets, and raises the minimum coverage levels to better match the current tested codebase.

### 2026-05-29 - Document optional status progress fields

Clarified the `/admin/status` response documentation so apps know that the sync phase is always present, while numeric progress fields can be absent during a fresh startup before Core has learned a peer target height. This matches the existing behavior and helps clients handle the short connecting or stale window without treating it as an error.

### 2026-05-28 - Gossip inbound peer listen addresses

Changed peer discovery so a node that connects inbound can have its advertised listen address treated as recently reachable in memory. This helps preview participants learn about active outside peers through the seed nodes instead of only seeing the fixed seed list, while leaving long-term peer persistence rules unchanged.

### 2026-05-28 - Expose preview render reads publicly

Allowed preview network public API users to read QDN render URLs from the bundled preview settings. This lets Qortium Home and other preview browsers load public APP, WEBSITE, and media resources through `/render` while keeping render authorization and other write-style routes private.

### 2026-05-28 - build(deps): bump io.netty:netty-bom from 4.2.13.Final to 4.2.14.Final

Updated Qortium's Netty networking library bundle from 4.2.13.Final to 4.2.14.Final. This picks up upstream networking fixes while keeping Qortium's own peer protocol, preview ports, and runtime behavior unchanged.

### 2026-05-28 - security: replace java.util.Random with SecureRandom (Q4 + Q5)

Replaced predictable random number generation in QDN request IDs and online-account nonce setup with shared secure random generators. This makes peer-facing request identifiers and minting-related nonce starting points harder to predict without changing the surrounding transaction, block, or QDN behavior.

### 2026-05-28 - security: validate backup name before SQL string interpolation

Added a strict backup-name check before the repository builds its HSQLDB backup command. Current backup callers already use fixed safe names, but this prevents future code from passing names with quotes, path separators, or other unsafe characters into a database command or backup path.

### 2026-05-28 - security: require API key for GET /admin/settings/{setting}

Locked down the single-setting admin read endpoint so it now requires the local API key like other admin controls. This prevents callers with basic API access from reading internal node settings through reflection without authentication, while keeping normal authenticated administration unchanged.

### 2026-05-28 - Give preview stops more time to shut down cleanly

Extended the preview stop helpers so they wait longer for Core to shut down through the API before forcing the Java process to exit. This gives the node more room to finish database, backup, and update-restart cleanup on slower machines or VPS hosts, while still keeping an eventual force-stop fallback for stuck processes.

### 2026-05-27 - Record QDN auto-update retry smoke target

Added a small operator-note update for testing the improved QDN auto-update retry path. This commit is intentionally non-consensus and exists so preview nodes can prove that a single manual `/admin/update` request keeps retrying a missing QDN binary until the resource is ready, while another node can still test automatic `INSTALL` mode.

### 2026-05-27 - Continue QDN auto-update downloads after stalls

Changed manual QDN auto-update installs so a missing binary download keeps retrying after the first `/admin/update` request instead of requiring another operator call. Update status now reports retry progress, stale download state, next retry timing, and active QDN peer count, while the QDN chunk requester refreshes source discovery when a batch has pending chunks but no useful request path.

### 2026-05-27 - Document preview runtime jar replacement

Updated the preview seed operator runbook to call out that `preview/qortium.jar` takes priority over the freshly built jar in `target/`. Operators now have an explicit copy step after building, which prevents a seed from restarting on an older release-style runtime jar by accident.

### 2026-05-27 - Retry stalled QDN chunk downloads

Changed QDN chunk download retry handling so a timed-out chunk request can retry the same source again instead of permanently treating that peer as already tried. Download batches now keep temporarily unavailable chunks pending for another attempt, which matters for preview auto-updates and other QDN resources that may initially have only one reachable holder.

### 2026-05-27 - Record local QDN auto-update smoke target

Added a small operator-note update for the preview network's local QDN auto-update publish test. This commit is intentionally non-consensus and exists so the nodes can test the normal one-step local publish flow with a newer build, separate from the staged seed-hosted update flow.

### 2026-05-27 - Record staged QDN auto-update smoke target

Added a small operator-note update for the next preview auto-update smoke test. This commit is intentionally non-consensus and exists so the preview nodes can test the staged seed-hosted QDN update flow from a newer build without changing chain rules, genesis data, ports, or public API policy.

### 2026-05-27 - Harden QDN auto-update staging and status

Changed QDN auto-update handling so manual install requests only report `INSTALL_STARTED` after the pinned update binary is local, hash verified, and the apply-update helper has been scheduled. If update chunks are still missing, the admin status now reports download preparation and chunk progress instead of pretending the install started, and background install mode retries missing-data updates sooner. The publish helper can also split seed-hosted QDN staging from local signing, letting a restricted seed host update chunks without holding the publishing private key.

### 2026-05-27 - Fix auto-update helper transaction layouts

Updated the QDN auto-update publishing and approval helper scripts for Qortium's current transaction format. The helpers no longer ask the removed address last-reference API for account references, and the AUTO_UPDATE manifest transaction builder now serializes the current ARBITRARY transaction layout directly. This keeps preview auto-update testing aligned with the cleaned-up baseline transaction model.

### 2026-05-27 - Record preview auto-update smoke target

Added a small operator-note update that creates a newer non-consensus build for
the preview network's first QDN auto-update smoke test. This lets the seed nodes
exercise approved QDN update install paths without changing chain rules,
genesis data, public API policy, or runtime behavior beyond the build identity.

### 2026-05-27 - Prepare preview QDN auto-update testing

Prepared the preview network to test approved QDN-based jar updates without
making automatic installs the default. Preview settings now explicitly keep
auto-update off, public API rules are tested to keep update install endpoints
private, the preview launcher preserves a local seed auto-update mode across
restarts, the background updater checks soon after startup, and the auto-update
publishing and approval helpers now have preview-friendly zero-fee MemoryPoW
paths.

### 2026-05-27 - Expose preview node read APIs

Changed the default preview participant and seed profiles so preview nodes can
serve limited public read-only API and QDN browsing requests while keeping
write, admin, utility, list-management, and peer mutation routes local-only.
Public API path matching now supports prefix wildcards, allowing Home and other
clients to discover usable public nodes from the initial preview network.

### 2026-05-27 - Accept same-block QDN publish and delete

Fixed QDN block validation so a synced node can accept a block that publishes
and then deletes the same resource in transaction order. This prevents nodes
that did not already have both unconfirmed transactions from rejecting an
otherwise valid block, and makes preview sync stalls easier to diagnose by
logging the exact transaction validation reason at normal info level.

### 2026-05-27 - Document preview first-sync expectations

Clarified the public preview tester guide so new testers know that `status --wait`
only means the local API is reachable, and that a fresh preview node may still
need a few minutes to find peers and sync from genesis. This sets expectations
for the current no-snapshot preview flow without adding bootstrap or snapshot
support yet.

### 2026-05-27 - Fix preview release logging

Fixed the preview launcher and release package so application logs are written
reliably to `preview/qortium.log` and launcher output is captured in
`preview/run.log`. The preview package now includes a smoke check that extracts
the tester zip, starts a temporary headless node, and verifies both logs are
created before a release is published.

### 2026-05-27 - Improve admin status sync progress

Expanded the node status response with a clearer sync target height, remaining block count, and sync phase so clients can explain first-run catch-up and stale-node states more accurately. The existing sync percentage is still available for compatibility, but active synchronization no longer reports 100 percent complete while the node is still behind its known target height.

### 2026-05-27 - Fix CHAT typed JSON builder requests

Fixed the CHAT transaction builder so clients can submit either the existing endpoint-style JSON payload or a full transaction-style JSON payload that includes `"type": "CHAT"`. Malformed JAXB/MOXy request bodies are now reported as bad requests instead of falling through as server errors, which gives clients a clearer failure when a submitted JSON body cannot be parsed.

### 2026-05-26 - Document public preview readiness checks

Expanded the public preview tester guide with local status, peer, seed-status, and troubleshooting checks, and added a seed-operator runbook for updating, starting, stopping, firewalling, verifying, and resetting public preview seed nodes. The preview release package now includes both tester and operator guidance so public testing can start from the same repeatable instructions used for the current seed-node setup.

### 2026-05-26 - Fix stale chain catch-up beyond summary batches

Fixed stale chain catch-up when a node is more than one block-summary batch behind reachable peers. Nodes now accept partial peer-summary batches during comparison instead of wrongly expecting the peer's latest tip inside the partial response, and stale catch-up minting now defers to any valid newer peer tip instead of treating a previously filtered tip as permission to mint a local fork.

### 2026-05-26 - Expose limited read-only seed API endpoints

Added a public API allowlist for preview seed nodes so external clients can read only `GET /admin/status` and `GET /peers/known` while the normal API remains restricted to local administration. The Regxa and Netcup seed profiles now enable that limited read-only access for public discovery without exposing settings, logs, peer mutation, or other API routes.

### 2026-05-26 - Limit long MemoryPoW benchmarks to active difficulties

Reduced the optional long MemoryPoW benchmark tests so they stop at difficulty 12, which is the highest difficulty currently used by Qortium's configured fee-alternative settings. This keeps the benchmark useful for active preview parameters without spending many extra minutes on difficulty levels that are not currently user-facing.

### 2026-05-26 - Fix transaction and API test regressions

Fixed several regressions uncovered by the broader test run after recent preview and transaction changes. QDN delete transactions now validate and orphan cleanly when the delete transaction is already in the unconfirmed pool, delete tombstones no longer try to relocate missing data files, AT account lookups now handle invalid public-key bytes safely for read-style checks, and the affected API, chat, message, and QDN tests now assert the current configured behavior.

### 2026-05-26 - Drain queued handshake messages after each handshake task

Fixed a peer-handshake scheduling edge case where multiple handshake messages could be read from a socket at once, but only the first message was scheduled for processing. Follow-up handshake messages that are already queued are now processed after the previous handshake task clears its pending flag, preventing QDN data peers from getting stuck before completion.

### 2026-05-26 - Treat already-stopped preview nodes as stopped

Improved the preview stop script so it treats a node as successfully stopped if the API shutdown request already caused the process to exit before the script reaches the fallback kill step. This removes confusing restart failures during normal preview maintenance.

### 2026-05-26 - Bound preview stop API shutdown requests

Added a timeout to the preview stop script's API shutdown request so a node that accepts the stop command but never closes the HTTP request cannot block the rest of the restart flow. The script can now fall back to process termination and continue with a clean restart instead of hanging indefinitely.

### 2026-05-26 - Keep QDN peer ports distinct from blockchain peer ports

Fixed QDN peer discovery so a blockchain peer and QDN data peer on the same host are treated as distinct endpoints when they use different ports. Preview nodes can now learn and connect to seed QDN ports such as `24894` even when the same seed is already known on the blockchain peer port `24892`.

### 2026-05-26 - Refresh preview genesis timestamp after startup fix

Refreshed the preview genesis timestamp again after the fresh-startup fix was applied. This keeps the final three-node preview reset close to the current clock without changing any other chain settings.

### 2026-05-26 - Allow fresh preview startup with no QDN resources

Fixed fresh-node startup when the QDN resource cache has no rows to update. Empty preview chains now skip empty latest-signature update and deletion batches instead of stopping before the API starts, allowing a reset chain to initialize cleanly.

### 2026-05-26 - Refresh preview genesis timestamp for public reset

Refreshed the preview network genesis timestamp for the next public reset. This lets the three-node preview setup start from a recent chain origin instead of immediately entering stale catch-up mode, while keeping the rest of the preview chain configuration unchanged.

### 2026-05-26 - Reset Qortium Core version to 1.0.0

Reset Qortium Core's active release version to 1.0.0 for the new Qortium baseline. The Maven build version, default peer compatibility floor, preview and testnet peer-version settings, installer metadata, and active version tests now agree on the 1.0.0 line so freshly rebuilt nodes can connect after the preview chain reset.

### 2026-05-26 - Standardize Qortium image resources

Standardized the remaining Qortium image resource filenames and locations so app icons, tray icons, and installer artwork are easier to understand and maintain. Runtime icons now live under clear app and tray resource folders, stale runtime ICO references were removed, and the Windows installer banner uses a direct Qortium installer filename.

### 2026-05-26 - Replace Qortium icon assets

Replaced the remaining inherited application, tray, and Windows installer artwork with the prepared Qortium icon set. The stale splash image and unreferenced installer bitmap were removed so packaged resources no longer carry old branding that is not used by the current desktop or installer flows.

### 2026-05-26 - Document reserved transaction type IDs

Documented the historical transaction type IDs that Qortium is keeping reserved instead of compacting away. Former airdrop, account flag, forging enablement, and account level transaction IDs are now recorded as reserved metadata while remaining inactive, so future work can intentionally revisit those concepts without old or removed transaction IDs being accepted as valid transactions today.

### 2026-05-26 - Reset Qortium archive format baseline

Reset Qortium's block archive serialization baseline so archive version 1 now uses the current compact block layout with AT state hashes. The old per-AT-state archive layout and version 2 archive default were removed from archive reads, writes, rebuilds, serialized block export, and tests, keeping the archive format versioning system ready for future changes without carrying inherited compatibility paths.

### 2026-05-26 - Reset Qortium network protocol baseline

Reset Qortium's peer network protocol baseline so the current capability-aware handshake and compact block, block-summary, peer-list, signature, and online-account messages are the only active formats. The old version-suffixed message classes and peer-version fallback branches were removed or renamed to baseline names, so nodes now rely on Qortium chain identity and minimum-version checks instead of carrying inherited wire-format compatibility paths.

### 2026-05-26 - Reset Qortium transaction version baseline

Reset Qortium's transaction version baseline to version 1 while keeping the current transaction layouts. The old timestamp gate for transaction version 6 was removed, typed AT transactions are now always serialized with their payment-or-message type, and arbitrary transactions now always use the current resource/payment layout under the new baseline.

### 2026-05-26 - Reset Qortium block version baseline

Reset Qortium's block version baseline from the inherited version 4 marker to version 1. New genesis and minted blocks now use the Qortium baseline version directly, chain configs no longer need to carry a block-version field, and an old pre-version-2 feature gate was removed because version 1 now represents the current Qortium block format.

### 2026-05-26 - Reset HSQLDB baseline schema version

Reset the fresh Qortium HSQLDB baseline to schema version 1 now that all current tables are part of the baseline schema. Existing repositories that still report the temporary version 2 state are no longer accepted as current, which keeps the new baseline clean while preserving the update system for future database changes after a chain is started.

### 2026-05-26 - Prefer synchronization during stale chain catch-up

Changed stale chain catch-up so a node that can see a clearly newer peer tip will defer local minting and synchronize first. During stale catch-up, synchronizer peer selection now prefers the highest and newest eligible peer tip instead of picking randomly, reducing the chance that a delayed node creates avoidable local fork blocks while a better seed chain is already reachable.

### 2026-05-26 - Raise preview outbound peer target

Raised the preview network's outbound peer target so tester and seed profiles try to keep two peer connections instead of stopping after one. This gives preview nodes a better chance of staying connected to both public seed paths while keeping the blockchain peer minimum low enough for small-network testing.

### 2026-05-26 - Remove remaining non-image Qortal text

Cleaned up the last active non-image Qortal wording found outside historical and provenance notes. A fresh-database error now refers to inherited upstream database versions, and crypto test messages and temporary paths now use Qortium naming.

### 2026-05-26 - Rename Java package namespace to Qortium

Renamed the active Java package namespace from `org.qortal` to `org.qortium` across source code, tests, build settings, runtime entrypoints, logging config, tools, and installer metadata. This removes one of the last active Qortal identity markers from normal builds and stack traces while keeping historical fork-provenance notes and foreign-coin server defaults unchanged.

### 2026-05-26 - Remove package namespace from public test commands

Updated public testing docs so Maven examples use simple test class selectors instead of the inherited `org.qortal` Java package path. This keeps the remaining package namespace detail out of normal user-facing verification commands while leaving the actual runtime Java package and main class unchanged for a later, larger refactor.

### 2026-05-26 - Remove remaining active Qortal branding

Removed several active Qortal-era names from the public-facing Qortium tree. The command-line helper is now named `qortium` instead of `qort`, the remaining `qortal.ico` resource was replaced with a Qortium-named icon, cross-chain API metadata now says `supportsLocalChainTrades` instead of `supportsQortTrades`, and older test strings and active docs were adjusted to use neutral Qortium wording. Historical provenance notes, upstream-reference docs, foreign-coin server defaults, and the deferred `org.qortal` Java package namespace remain unchanged.

### 2026-05-26 - Move Qortium network ports to Qortium ranges

Changed Qortium's default network ports away from the inherited Qortal ranges. Mainnet now uses the `1489x` range and testnet or preview profiles use the `2489x` range for API, peer, developer proxy, and QDN traffic. The preview and testnet settings, scripts, Docker profiles, helper tools, and setup docs were updated together so new nodes, seed nodes, and local tooling all agree on the Qortium-specific ports.

### 2026-05-26 - Add on-chain QDN resource deletion

Added an on-chain delete method for QDN resources so a name owner can publish a deletion record instead of only replacing a resource with empty files. Deleted resources are removed from the searchable resource cache, stay hidden across cache rebuilds, can be restored by orphaning the delete transaction, and can be republished later with a new PUT. The API now has builders for unsigned delete transactions while the existing local delete endpoint remains focused on clearing cached or hosted data from the local node.

### 2026-05-25 - preview: add second public seed profile

Added the Netcup preview seed at `185.207.104.78` alongside the existing Regxa seed at `146.103.42.59`. Preview participants now start with both seed nodes in their peer list, seed operators have separate launch profiles for each public IP, the seed profiles know about each other, and preview genesis includes a separate Netcup minting authorization. The preview packaging, reset scripts, docs, and local ignored seed-key notes now include the second seed configuration.

### 2026-05-25 - api: allow fee-free builders before mempow nonce

Changed raw unsigned transaction builder validation so MemoryPoW-capable transactions can be built with a zero fee before their fee-alternative nonce has been computed. Normal transaction processing and block validation still require either a paid fee or a valid MemoryPoW nonce, but local API clients can now build transactions such as name registration, pass the raw bytes to the nonce-compute endpoint, and then sign and submit them without needing a native-asset balance first.

### 2026-05-25 - mempow: use monotonic timing for nonce work

Changed memory proof-of-work timing so online account nonce logs measure elapsed work with a monotonic clock and never divide by a zero-millisecond duration. Fast nonce calculations now report a small finite elapsed time and hashrate instead of `Infinity`, and memory proof-of-work timeouts now use monotonic elapsed time so clock or NTP offset changes cannot distort timeout behavior.

### 2026-05-25 - network: let stale catch-up synchronize older tips

Extended stale-chain catch-up handling through the inner synchronizer checks that collect common blocks, compare peer chains, and fetch peer blocks. This prevents delayed preview, testnet, or newly launched chains from passing the first peer filters but then quietly refusing to synchronize because their own latest block timestamp is still older than the normal recent-tip window.

### 2026-05-25 - network: allow stale chains to catch up

Added an explicit stale-chain catch-up mode for nodes whose latest block timestamps are older than the normal recent-tip threshold but whose next block can already be minted safely. This lets delayed preview, testnet, or newly launched chains continue syncing, broadcasting online accounts, and minting toward current time without loosening block timestamp validation. The preview genesis timestamp was also refreshed so the next public preview reset starts near normal one-minute block timing.

### 2026-05-25 - network: reject peers with different chain identity

Added a chain identity check to the peer handshake so nodes advertise and compare their network ID, genesis block signature, and base blockchain config hash before they are accepted as compatible peers. This prevents preview, testnet, mainnet, or stale-package nodes from connecting long enough to exchange blocks that only fail later during sync, making reset and public preview setup safer and easier to diagnose. The preview runtime cleanup and ignore rules now also cover the fallback backup folder name that can be created by older or default settings.

### 2026-05-24 - preview: add release package builder

Added a preview release packaging script that builds or reuses the current jar and creates `target/qortium-preview.zip` with the jar, preview configs, Unix scripts, Windows wrappers, and tester guide. The preview README now documents the packaging command and clarifies that generated runtime files, local settings, logs, API keys, keystores, backups, and preview secrets are intentionally excluded from the release zip.

### 2026-05-24 - preview: improve cross-platform launch scripts

Improved the preview launcher so Unix-like systems can start without `setsid`, release-zip users get clearer jar-location guidance, and successful starts print the next status/stop/reset commands. Added Windows batch and PowerShell wrappers for starting, checking, stopping, and resetting preview nodes, with reset cleanup covering the separate Windows error log.

### 2026-05-24 - preview: add public tester guide

Added a simple public preview tester guide with separate download-zip and source-build paths, OS-specific start/status/stop/reset commands, prerequisites, reset notes, and preview expectations. The existing preview README now points testers to the guide while staying focused on technical seed-node and preview-profile details, and the build helper now prints preview commands after a successful source build.

### 2026-05-24 - api: add generic fee MemoryPoW nonce compute

Added a shared transaction API endpoint for computing MemoryPoW fee-alternative nonces on raw unsigned transactions. This gives public preview users a standard way to prepare zero-fee group joins, approvals, native-asset bootstrap proposals, and other normal transactions before the native asset exists, without adding transaction-specific nonce endpoints for every builder.

### 2026-05-24 - preview: remove native prefunds from genesis

Removed the preview network's genesis native-asset issue and starter account balances so the public preview starts without asset ID `0` and without prefunded accounts. The preview genesis still keeps the initial minting authorizations needed for the seed and local starter nodes to produce blocks, while native rewards remain paused until the development group explicitly bootstraps the native asset later.

### 2026-05-24 - config: lower default MemoryPoW difficulties

Lowered the configured MemoryPoW defaults so preview and forked networks can use proof-of-work as a practical spam control without making normal fee-free transactions unnecessarily slow. Fee alternatives and confirmable messages now use difficulty 12, arbitrary transactions use difficulty 11, unconfirmable messages use difficulty 10, and chat remains at difficulty 8.

### 2026-05-24 - consensus: use one chat proof-of-work difficulty

Removed the native-asset balance threshold from CHAT proof-of-work. Chat messages now use one configured MemoryPoW difficulty whether or not the chain has a native asset and whether or not the sender has any native balance, keeping chat spam prevention predictable across bootstrap and no-native-asset networks.

### 2026-05-24 - consensus: make current message behavior the baseline

Removed the legacy MESSAGE transaction mode that depended on the old MemoryPoW update timestamp. Qortium now always uses the current MESSAGE rules, where only messages to AT addresses can be confirmed in blocks, regular MESSAGE transactions remain unconfirmed coordination records, and the two active message proof-of-work settings use clear confirmable and unconfirmable names instead of v1/v2 labels.

### 2026-05-24 - test: add repeatable MemoryPoW benchmark mode

Added a repeatable benchmark mode to the MemoryPoW test helper so Qortium can measure real transaction proof-of-work costs before changing preview or main chain difficulty settings. The helper now initializes test time correctly for timeout-based runs, reports per-difficulty timing summaries, and keeps the older simple timing mode available for quick manual checks.

### 2026-05-24 - config: move transaction MemoryPoW difficulties into chain config

Moved the MemoryPoW difficulty values used by transaction fee fallback, arbitrary data publishing, chat, and messages out of hard-coded Java constants and into each chain's blockchain configuration. The default values stay the same, but mainnet, preview, testnet, and test chains can now choose their own transaction proof-of-work difficulty profile without rebuilding the jar.

### 2026-05-24 - preview: refresh public candidate chain settings

Refreshed the preview-network genesis timestamp for the public-preview candidate reset and shortened the preview-only chain-parameter activation delay to 20 blocks. This keeps the reset chain aligned with the current launch window and lets the governance proposal workflow be tested through activation before inviting public testers.

### 2026-05-24 - preview: allow local participant transaction builders

Allowed preview participant nodes to use normal local transaction-builder API calls while keeping the public seed node restricted. This lets testers build payments, group joins, governance proposals, and other signed transactions through their own local node without opening the seed API or weakening the local-only API whitelist.

### 2026-05-24 - gui: set application taskbar icon

Centralized Qortium's desktop application icons so the startup splash window and supported Java taskbars use the same stable Qortium logo images instead of tray-state artwork or platform defaults. The GUI startup path now sets the Java taskbar icon when the desktop supports it, keeps headless startup as a safe no-op, and has focused tests proving the packaged app icon resources load correctly.

### 2026-05-24 - preview: detect headless launch mode

Changed the preview-network launcher so it only starts Java in headless mode when the local environment appears to have no desktop display. Local desktop participants can now get the normal Qortium splash and tray UI by default, while VPS and terminal-only nodes still avoid graphical startup automatically. The launcher also supports explicit `--headless` and `--gui` overrides for cases where automatic detection is not the desired behavior.

### 2026-05-24 - preview: harden background launch script

Forced the preview-network launch helper to start Java in headless mode and detach it into its own session. Preview nodes are meant to run as background server processes on local machines and VPS hosts, so avoiding desktop tray initialization and shell-session cleanup makes the launcher more reliable when testing from terminals, SSH sessions, and other automation.

### 2026-05-24 - preview: bootstrap native asset funds

Added the preview network's native asset and initial account balances to genesis so early testers can use normal paid transactions instead of depending on slow memory proof-of-work fallback paths. The seed and local starter minting accounts now begin with preview funds they can use for chat, QDN publishing, minting-group joins, and sending small amounts to new testers during the alpha preview.

### 2026-05-24 - sync: answer startup block requests promptly

Reduced the initial delay before the queued block and block-summary request processors start handling peer requests. Fresh nodes can be asked for their first minted blocks within seconds of startup, so waiting a full minute before answering `GET_BLOCK` requests caused synchronization retries to time out during preview launch and made peers look unresponsive even though the block existed locally.

### 2026-05-24 - preview: handle delayed genesis startup

Made fresh preview-network startup tolerate a genesis timestamp that is already outside the normal recent-block window. The minter can now produce the first post-genesis block without waiting for recovery mode, synchronization can use stale peers while recovery mode is active so delayed chains can catch up instead of forking blindly, and the preview stop helper now force-exits an old node after a timeout so reset scripts do not hang during relaunch.

### 2026-05-24 - preview: refresh alpha launch timestamp

Refreshed the preview-network genesis timestamp for the clean two-node launch after fixing the genesis-only peer synchronization path. This keeps the alpha preview reset aligned with the actual startup window so the seed and local participant can begin from a fresh shared genesis.

### 2026-05-24 - sync: recognize shared genesis-only peers

Fixed a fresh-network synchronization edge case where two nodes that were both still at genesis could misclassify each other as having no common block. Qortium now recognizes a peer reporting the same genesis block as sharing that common block, preventing the peer from being marked as misbehaved before the first post-genesis block is minted.

### 2026-05-24 - preview: refresh alpha genesis timestamp

Refreshed the preview-network genesis timestamp for the initial two-node launch attempt. Keeping the preview genesis close to the scheduled start time prevents the first post-genesis blocks from looking stale to peer selection and synchronization logic while this alpha chain is still being reset freely.

### 2026-05-24 - preview: add initial minting accounts

Added two initial preview minting accounts so the VPS seed and one local test node can start producing blocks from the fixed preview genesis once each node installs its own private minting key locally. The chain config only includes the public account and minting authorization data, while the generated private keys are kept in an ignored local preview secrets folder.

### 2026-05-24 - preview: add public alpha network profile

Added a separate preview-network runtime profile for the shared Qortium alpha demo network. The local `testnet/` folder remains a disposable single-node lab, while `preview/` uses fixed shared chain data, accelerated preview reward and account-level timing, a lower share-bin activation count for small preview groups, connects participants to the VPS seed at `146.103.42.59`, keeps generated runtime files out of git, and documents that minting identities still need to be added later before preview blocks can advance.

### 2026-05-23 - test: suppress expected negative-path error logs

Added a test-only logging helper and used it around restart and minting checks that intentionally trigger failure paths. The production errors still log normally, but expected negative-path tests no longer make the Surefire reports look like they contain real runtime errors.

### 2026-05-23 - utils: avoid EPC critical log during shutdown

Changed the execute-produce-consume worker utility so normal shutdown no longer reports the final worker thread exit as a critical error. Unexpected worker-pool death still logs loudly, but clean shutdowns now leave the test and node logs focused on real problems.

### 2026-05-23 - test: close repository transactions in warning cases

Cleaned up repository tests that intentionally trigger failed orphan work or direct database writes so they now explicitly commit or roll back before closing their repository handles. This removes noisy critical transaction warnings from the test reports and makes the remaining test output easier to trust.

### 2026-05-23 - api: register update-poll transaction JSON fields

Registered update-poll transactions with the shared transaction JSON model so API responses and JSON serialization include the poll update fields, including the owner address, owner public key, poll ID, replacement poll name, and replacement description.

### 2026-05-23 - crosschain: build legacy spends without bitcoinj wallets

Reworked standard Bitcoiny spend creation so legacy wallet spends are built with Qortium's own deterministic key and raw transaction code instead of bitcoinj's wallet parser. This lets Bitcoin test4 and custom altcoin network settings build spend transactions without failing on network identifiers that bitcoinj does not recognize.

### 2026-05-23 - test: parse mock bitcoiny raw transactions

Repaired the mock Bitcoiny blockchain provider so raw transactions registered by tests are also available through the parsed transaction lookup used by HTLC secret discovery. This keeps cross-chain HTLC tests focused on redeem-script behavior instead of failing because the mock provider only stored raw bytes.

### 2026-05-23 - test: repair transaction importer sync setup

Repaired transaction importer tests so local API chat submissions run with the same up-to-date single-node test setup used by transaction API coverage. This keeps the tests focused on chat import, deduplication, and notification behavior instead of failing on missing peer synchronization preconditions.

### 2026-05-23 - arbitrary: preserve metadata mime type fallback

Repaired arbitrary data metadata creation so single-file uploads still fall back to the filename when content-based MIME detection cannot provide a usable value. This keeps common files such as text documents from losing their MIME type in stored metadata.

### 2026-05-23 - polls: repair poll id and update behavior

Repaired poll updates so existing polls are changed by their stable numeric poll ID instead of relying on a generic save path that did not reliably handle renames. The poll tests now read assigned create-poll IDs from the confirmed transaction record and keep update-poll serialization checks focused on the optional end-time field.

### 2026-05-23 - test: use valid synthetic account keys

Changed account and repository performance fixtures to create deterministic accounts from valid private keys instead of treating arbitrary random bytes as public keys. The account balance history test now uses a direct payment for its balance change instead of assuming a newly minted block rewards Alice, keeping the tests stable under current reward and Ed25519 key validation rules.

### 2026-05-23 - test: repair chat fixture setup

Repaired chat and private-group test fixtures so they follow the same rules enforced by normal group creation and secured API calls. The affected tests now use group names within the configured limit and provide the expected test API key when calling secured chat endpoints.

### 2026-05-23 - test: repair chain parameter update coverage

Repaired chain-parameter test coverage so the generic transaction serialization suite knows how to build chain-parameter update transactions, and so account trust tests match the current suspicious-rater validation rules. The tests now explicitly cover that a one-rater suspicious threshold remains invalid under the configured category-policy caps.

### 2026-05-23 - network: keep peer direction as reachability preference

Changed peer direction handling so a working peer connection is not disconnected only because it is not the preferred node-ID direction. Qortium now keeps stable fallback connections until a preferred-direction replacement has actually connected, and it uses a clearer inbound reachability signal for P2P and QDN direct-connect decisions.

### 2026-05-23 - docs: update category policy chain parameter reference

Updated the on-chain chain-parameter design reference so the account trust category policy table is documented as an implemented parameter instead of a planned one. The reference now includes its activation behavior, typed API paths, validation expectations, and trust snapshot impact.

### 2026-05-23 - test: cover account trust category policy activation

Added activation tests for the account trust category policy chain parameter. The tests show that approved policy tables only affect trust derivation at their activation height, refresh trust snapshots when they activate, and are removed again if the approval-settlement block is orphaned.

### 2026-05-23 - api: add account trust category policy parameter endpoints

Added typed API support for proposing and reading the account trust category policy table. The API can now build development-group proposals from category-policy objects, return the effective policy table for a block height, and show decoded category policies in chain-parameter effective-value and proposal summaries.

### 2026-05-23 - consensus: add account trust category policy parameter

Added the account trust category policy table as an approved on-chain chain parameter. Development-group proposals can now carry the canonical category thresholds and score caps, nodes can read the active overlay by block height, and trust derivation knows this parameter affects trust snapshots.

### 2026-05-23 - consensus: add contextual chain parameter validation

Added activation-height-aware validation for chain parameter updates that need to compare against other effective policy values. Suspicious account trust rater-count proposals now have to stay high enough for the active category-policy caps to reach their suspicious thresholds, preparing the validator for the full account trust category policy table.

### 2026-05-23 - consensus: add account trust category policy codec

Added the deterministic encoder, decoder, and validation rules for the planned account trust category policy chain parameter. This prepares the full trust threshold and cap table for a future development-group vote while keeping the parameter inactive until the on-chain registry, API builder, and activation path are added.

### 2026-05-23 - consensus: make account trust category policies height-aware

Prepared account trust category policy thresholds and caps for on-chain governance by routing trust derivation and API policy and explanation views through a height-aware category policy settings object. Current behavior still falls back to `blockchain.json`, but the threshold and cap reads now have the same shape needed for the planned full-table chain parameter.

### 2026-05-23 - docs: define account trust category policy parameter format

Defined the planned on-chain format for account trust category policy updates before implementing it. The design reserves one atomic parameter for the full category-policy table, fixes the category and level ordering, records the validation rules that keep thresholds and caps coherent, and keeps the active trust-weight category config-only for now.

### 2026-05-23 - consensus: add on-chain suspicious trust decision updates

Added development-group approved updates for the suspicious trust decision requirements used by account trust level decisions. Qortium can now store voted suspicious rater, branch, and rating-confidence requirements on chain, apply them to trust derivation from the approved activation height, expose typed API helpers for proposing and reading the values, and refresh trust snapshots when those values activate.

### 2026-05-23 - consensus: add on-chain positive trust branch count updates

Added development-group approved updates for the positive trust branch count used by account trust level decisions. Qortium can now store a voted independent-branch requirement on chain, apply it to trust derivation from the approved activation height, expose typed API helpers for proposing and reading the value, and refresh trust snapshots when the voted value activates.

### 2026-05-23 - consensus: make account trust decision settings height-aware

Prepared account trust level decision thresholds for on-chain governance by grouping the positive branch and suspicious decision requirements into one height-aware policy object. Trust derivation and API explanations now carry the decision settings used for that derivation, while existing config defaults and API fields stay unchanged until individual voted parameters are added.

### 2026-05-23 - consensus: add on-chain account trust manager energy hop updates

Added development-group approved updates for account trust manager energy hops. Qortium can now store a voted manager-hop count on chain, apply it to account trust derivation from the approved activation height, expose typed API helpers for proposing and reading the value, and refresh trust snapshots when the voted value activates.

### 2026-05-23 - consensus: make account trust manager energy hops height-aware

Prepared account trust manager energy hops for on-chain governance by routing trust derivation and trust policy views through height-aware lookup methods. The active value still falls back to `blockchain.json`, but the manager-energy flow now has the same lookup shape as other voted account trust policy settings.

### 2026-05-23 - consensus: add on-chain account trust starting energy updates

Added development-group approved updates for account trust starting energy. Qortium can now store a voted starting-energy value on chain, apply it to account trust derivation from the approved activation height, expose typed API helpers for proposing and reading the value, and refresh trust snapshots when the voted value activates.

### 2026-05-23 - consensus: make account trust starting energy height-aware

Prepared account trust starting energy for on-chain governance by routing trust derivation and trust policy views through height-aware lookup methods. The active value still falls back to `blockchain.json`, but the consensus path now has the same shape as other voted trust policy settings before the starting-energy parameter is added.

### 2026-05-23 - api: add long chain parameter value support

Added API and decoding support for plain signed-long chain parameter values without adding a new voted parameter yet. Future policy values that are stored as 8-byte integers can now be exposed through plain `longValue` fields and displayed as ordinary base-10 numbers, while amount-style parameters continue to use decimal amount formatting.

### 2026-05-23 - consensus: refresh trust snapshots on chain parameter activation

Added the activation hook that refreshes stored account trust snapshots when an approved on-chain parameter affects trust snapshot output. Trust status vote-weight updates now refresh snapshot rows at their activation height and roll back correctly when that activation block is orphaned, while unrelated parameter activations leave snapshots untouched.

### 2026-05-23 - docs: define account trust policy parameter roadmap

Documented the proposed path for adding more account trust policy values to the on-chain parameter system. The roadmap keeps the next phase focused on simple scalar settings, reserves planned parameter IDs for those values, and defers larger category policy tables until their binary format and cross-field validation rules are designed.

### 2026-05-23 - api: expose chain parameter validation metadata

Added structured validation hints to the chain-parameter metadata API so wallets, governance tools, and operators can see the accepted value shape for each voted parameter without hardcoding it separately. The metadata now reports numeric minimums, integer-list lengths, ordered labels, and positive-value requirements for the currently supported on-chain parameters.

### 2026-05-23 - consensus: tighten chain parameter validation guards

Tightened the first on-chain parameter validation rules so approved reward-share weight updates must keep a positive level 1 reward floor, and trust status vote-weight updates cannot set every status to zero weight. Also updated the remaining account vote-weight helper to use the active on-chain trust vote weights, keeping direct account lookups aligned with the API and voting paths.

### 2026-05-23 - consensus: add on-chain trust status vote weight updates

Added development-group approved updates for the trust status vote-weight percentages used by account-trust voting calculations. Qortium can now store voted weights for Suspicious, Unverified, Bronze, Silver, and Gold statuses on chain, apply them automatically from the approved activation height, expose typed API helpers for proposing and reading the values, and keep falling back to `blockchain.json` when no approved overlay exists.

### 2026-05-22 - consensus: add on-chain account rating cooldown updates

Added development-group approved updates for the account rating change cooldown. Qortium can now store a voted cooldown block count on chain, apply it to future rating changes from the approved activation height, expose typed API helpers for proposing and reading the value, and continue falling back to `blockchain.json` when no approved overlay exists.

### 2026-05-22 - docs: refresh on-chain parameter reference

Updated the on-chain chain-parameter reference so it lists reward share weights as an already supported voted parameter, documents the canonical weight format, and points chain builders to the typed API endpoints for proposing and reading reward-share weight overlays.

### 2026-05-22 - cleanup: remove stale reward-share minting leftovers

Removed an unused reward-share validation result and its translations, and cleaned up stale wording that still described payout reward shares as possible minting or online-account keys. This keeps the code comments and validation catalog aligned with the current model where self-shares mint and non-self reward shares only allocate payouts.

### 2026-05-22 - consensus: index online accounts by self-shares

Changed online-account block indexes so they are built from self-share minting-key records only. Non-self reward shares still record payout allocations, but they no longer occupy online-account index space, shift valid minting keys, or appear in signer lookups as possible block minters.

### 2026-05-22 - docs: clarify reward-share minting wording

Clarified API wording and code comments around reward shares so operators can distinguish self-share minting-key records from non-self payout records. Self-share private keys are the only reward-share keys that belong in BlockMinter, while non-self reward shares allocate a minter's earned rewards to recipients.

### 2026-05-22 - consensus: decouple reward-share payouts from minting keys

Changed reward shares so non-self shares are payout allocation records instead of separate minting keys. A minter now earns rewards through their online self-share, then the minter's configured payout shares are applied to that earned amount and recipients can receive rewards without being online or in the minting group. Total external payout shares are capped at 100 percent, and the practical per-minter reward-share limit is raised to 100 records.

### 2026-05-22 - consensus: remove reward-share creation eligibility gate

Removed the old minting-eligibility check from reward-share creation. Accounts can now publish self-share signing-key records or normal reward-share payout records without already being eligible to mint, while block production and online-account checks still ignore reward-share keys whose minter is not currently allowed to mint. This keeps reward shares focused on payout/signing records instead of using them as the minting permission mechanism.

### 2026-05-22 - consensus: add on-chain reward share weight updates

Added development-group approved updates for reward share weights across account levels 1 through 10. Qortium can now store a voted 10-weight reward curve on chain, normalize those weights into active reward-share bins from the approved activation height, expose builder and effective-value API helpers, and continue falling back to the configured `blockchain.json` reward curve when no approved overlay exists.

### 2026-05-22 - test: set NTP offset for no-native bootstrap tests

Pinned the test clock for the no-native asset bootstrap suite after it loads its custom settings. This lets those tests validate native-asset bootstrapping behavior instead of failing early because transactions and online-account timestamps cannot be checked against an unset test clock.

### 2026-05-22 - rewards: split reward shares into individual level weights

Changed the baseline reward share table from five two-level bins into ten individual level bins that follow the simple level-weight curve from level 1 through level 10. This gives each account level its own payout step while preserving full reward distribution through the existing normalized reward logic, and it prepares the reward curve for a later on-chain governance parameter that can use human-readable weights.

### 2026-05-22 - test: generate valid random test accounts

Changed the shared test helper that creates random accounts so it derives a real account from a random private key instead of inventing raw public-key bytes. This keeps tests compatible with public-key validation when they need a throwaway recipient address, and avoids masking reward-batching behavior behind invalid test data.

### 2026-05-22 - api: add effective chain parameter state view

Added a read-only chain-parameter state view so operators can see every supported parameter's effective value at a chosen height, whether it comes from the base chain config or an approved on-chain overlay, and whether another approved value is scheduled for a future activation height. This makes voted parameter changes easier to audit without changing consensus behavior.

### 2026-05-22 - consensus: add on-chain name registration fee updates

Added development-group approved updates for the name-registration transaction unit fee. Qortium can now store an approved name-registration fee overlay on chain, apply it from its activation height during `REGISTER_NAME` fee validation, and expose typed API helpers for building and inspecting name-registration fee proposals while keeping the normal transaction unit fee separate.

### 2026-05-22 - consensus: add on-chain unit fee updates

Added development-group approved updates for the normal transaction unit fee. Qortium can now store an approved unit-fee overlay on chain, apply it from its activation height during normal transaction fee validation, and expose typed API helpers for building and inspecting unit-fee proposals while leaving the separate name-registration fee schedule unchanged.

### 2026-05-22 - consensus: start share-bin activation checks at level one

Changed the reward share-bin activation rule so the minimum-online-minter check starts at level one instead of level seven. The level 1-2 bin remains the bottom payout floor, so underpopulated higher bins can safely cascade downward without trying to merge below the configured reward levels. This makes the existing activation-count parameter apply across the reward ladder while keeping the activation start level as a static chain setting.

### 2026-05-22 - test: align reward tests with level-gated payouts

Updated older reward tests so they wait until the test minter reaches a reward-paying account level before expecting block reward balances to change. This keeps the tests aligned with Qortium's current rule that level zero accounts may mint blocks but are not included in reward share bins.

### 2026-05-22 - consensus: mirror reward distribution when orphaning

Changed reward orphaning so it calculates the same positive reward split used during block processing and then reverses the final balance changes. This keeps tiny rounding remainders from being left behind when reward-bearing blocks are orphaned, making block reward processing and orphaning exact opposites again.

### 2026-05-22 - consensus: add on-chain share-bin activation count

Added the first integer-based chain parameter update for the reward share-bin activation count. Development-group approved proposals can now change the minimum number of online minters required before a reward share bin is treated as active, with the value stored on chain and applied automatically from its activation height while falling back to `blockchain.json` when no approved overlay exists.

### 2026-05-22 - refactor: centralize chain parameter metadata

Moved chain-parameter metadata and value display decoding into the shared `ChainParameter` definition so future parameters can be added in one place without duplicating API-specific descriptions, paths, or formatting rules. The public API shape and consensus behavior remain unchanged.

### 2026-05-22 - consensus: add chain parameter activation guardrails

Added a required activation lead time for on-chain chain-parameter updates. Approved proposals must now leave a configured number of blocks before activation, which gives operators time to see and prepare for a voted-in change instead of allowing a parameter update to take effect immediately after approval.

### 2026-05-22 - api: add chain parameter update visibility

Added a readable chain-parameter proposal view so operators can inspect development-group proposals without manually searching raw transactions. The new endpoint lists block reward update proposals with decoded values, approval status, activation height, current yes and no vote counts, approval-authority count, and whether an approved proposal is currently effective.

### 2026-05-22 - api: add chain parameter metadata and block reward builder

Changed the chain-parameter API from a generic binary update builder to a safer first public surface for supported parameters. Nodes now list the available on-chain parameters and provide a block-reward-specific builder that accepts a normal reward amount, fills in the recommended fee when needed, and still emits the same development-group approved `CHAIN_PARAMETER_UPDATE` transaction bytes for signing and submission.

### 2026-05-22 - consensus: add on-chain chain parameter updates

Added the first development-group approved chain-parameter update path. Qortium can now store approved parameter overlays on chain, require explicit future activation heights, and apply an approved block reward change from that height onward while falling back to `blockchain.json` when no approved overlay exists. The new transaction, schema migration, API builder/query endpoints, tests, and chain-builder documentation create the narrow foundation for later fee, reward-split, and trust-parameter updates without requiring a rebuilt jar for every change.

### 2026-05-22 - consensus: remove group approval rejection threshold

Changed group approval so no votes no longer reject a pending transaction by meeting the approval threshold. Approval-required transactions now either approve when enough yes votes arrive after the minimum delay or expire at the maximum delay, while no votes remain recorded as visible opposition without acting as vetoes.

### 2026-05-22 - api: default arbitrary search confirmation status

Changed arbitrary transaction search so requests that omit the confirmation status now default to confirmed transactions instead of failing with an internal server error. QDN transaction searches can now use the shorter query form safely, while callers that need unconfirmed or mixed results can still request those statuses explicitly.

### 2026-05-21 - api: default transaction search confirmation status

Changed transaction search so requests that omit the confirmation status now default to confirmed transactions instead of failing with an internal server error. Address-based transaction searches can now use the shorter query form safely, while callers that need unconfirmed or mixed results can still request those statuses explicitly.

### 2026-05-21 - rewards: remove admin block reward payouts

Removed the inherited special block reward payouts for minting group admins and development group admins. Block rewards now go only to eligible online minters in the configured minting groups, with active level-share bins normalized so the available reward is fully distributed through normal minter and reward-share rules. The related tests were updated to cover normalized minter payouts, and the old admin-replacement test fixtures were removed.

### 2026-05-21 - qdn: count resource chunks by transaction

Changed QDN resource status reporting so local chunk counts are based on the files that belong to the specific resource transaction instead of every file in the surrounding storage directory. Tiny on-chain resources now report accurate progress such as one local item out of one expected item, rather than inflated counts from unrelated temporary files.

### 2026-05-21 - api: validate missing transaction creators

Changed transaction API validation so requests with a missing or malformed creator public key fail with a normal transaction validation error instead of an internal server error. This keeps malformed group creation requests, including requests that use the wrong public-key field name, from producing raw Jetty 500 responses.

### 2026-05-21 - testnet: start batch rewards at genesis

Changed the single-node testnet chain setup so batch rewards are active from the beginning of a fresh chain. The testnet keeps the short local batch size of 10 blocks and the 3-block online-account proof window, making the reward behavior easy to observe without waiting for a high activation height.

### 2026-05-21 - testnet: ignore local data directory

Added the local single-node testnet data directory to git ignore rules so QDN storage and other runtime files created during live testnet runs do not appear as repository changes.

### 2026-05-21 - tray: show node status in Linux tooltip

Changed the Linux tray tooltip so desktop panels that only display the StatusNotifier title still show the live node status, including minting state, peer count, and height. Panels that support the longer tooltip description still keep the build version detail.

### 2026-05-21 - testnet: quiet single-node startup logs

Cleaned up local single-node testnet startup behavior so fresh runs report build metadata once and skip peer-sync messages that do not apply to an intentional no-peer node. The Linux tray now publishes a real Qortium icon, tooltip, and context menu through the desktop StatusNotifier path, and the smoke helper checks the latest startup log so those regressions are easier to catch.

### 2026-05-21 - repository: reboot HSQLDB schema baseline

Replaced the inherited HSQLDB migration replay with a direct Qortium baseline schema for fresh repositories. New databases now initialize to the first Qortium schema version without replaying old Qortal upgrade steps, while inherited repository versions fail with a clear reset/bootstrap message instead of pretending to be supported.

### 2026-05-21 - testnet: add live smoke checks

Added a live smoke-test helper for the disposable single-node testnet so testers can verify more than basic API reachability. The helper checks that the node is running as a local testnet, the default minting account is installed, blocks are being minted, expected empty-startup resources are still empty, default groups exist, no peers are connected, and the startup log has no unexpected errors or warnings.

### 2026-05-21 - foreign-fees: treat missing backups as normal startup

Changed foreign-fee backup import logging so a fresh node that has no existing foreign-fee backup files reports that state as informational instead of warning-level. This keeps new local testnet logs focused on real problems while preserving visibility that there was nothing to import.

### 2026-05-21 - api: use Jetty baseResource for docs static files

Changed the API documentation static-file servlet setup to use Jetty's current `baseResource` init parameter instead of the deprecated `resourceBase` name. This removes a startup warning from nodes with API documentation enabled while preserving the existing Swagger UI and disabled-documentation pages.

### 2026-05-21 - testnet: use admin API key for minting setup

Changed the local testnet startup helper so it reads the generated admin API key before adding the default minting key. This keeps the single-node testnet walkthrough working now that protected admin API calls require the API key even from localhost.

### 2026-05-21 - Disable public QDN auth bypass by default

Changed QDN API defaults so normal nodes require the admin API key before serving raw or rendered QDN data through API routes. Operators can still explicitly enable public QDN serving with `qdnAuthBypassEnabled`, and gateway mode continues to force public access because that is required for gateway operation.

### 2026-05-21 - Validate public keys before account construction

Changed public-key account construction so malformed public keys are rejected before Qortium derives an address or builds Ed25519 key parameters. Trade-bot create requests now reject missing or wrong-sized creator public keys as invalid request data instead of relying on lower-level account construction to fail later.

### 2026-05-21 - Validate crypto signature inputs before verification

Changed signature verification so malformed public keys, signatures, and messages are rejected with a clear `false` result before they reach the Ed25519 verifier. This keeps external bad input from becoming a server error while avoiding a broad exception catch around normal cryptographic verification.

### 2026-05-21 - Hash decoded auto-update JARs in manifests

Changed QDN auto-update manifests so their SHA-256 hash now covers the decoded JAR that Qortium writes and runs, instead of the XORed transport file published to QDN. The update file is still stored as `qortium.update`, but the integrity check now describes the executable bytes directly, and the publishing documentation and helper script use the same definition.

### 2026-05-21 - Clarify developer proxy GET-only request handling

Changed a developer proxy code comment so it no longer presents non-GET request forwarding as an unfinished bug. The comment now explains that the proxy currently exposes GET handlers only, and that future non-GET support would need deliberate request-body forwarding.

### 2026-05-21 - Limit QDN HTML rewrite buffering

Changed QDN HTML rendering so very large HTML files are rejected before they are loaded into memory for rewriting. This keeps normal HTML rendering behavior while putting a clear memory guard around the parser path.

### 2026-05-21 - Set QDN renderer content length before streaming

Changed QDN file rendering so non-HTML file responses declare their content length before bytes are streamed to the browser. This keeps response headers consistent for servlet containers while preserving the existing streamed file contents.

### 2026-05-21 - Handle developer proxy HTML content types and encoding

Changed the developer proxy so local frontend routes that return HTML are rewritten even when the URL does not end in `.html`. The proxy now asks upstream servers for uncompressed responses, safely decodes compressed HTML if it is still returned, and keeps rewritten HTML responses internally consistent.

### 2026-05-21 - Stream developer proxy non-HTML responses

Changed the developer proxy so non-HTML responses from a local frontend server are streamed directly instead of being fully buffered in memory. HTML responses are still buffered for rewriting, while ordinary assets keep their existing proxy headers and content behavior.

### 2026-05-21 - Close ForeignFeesManager backup writers safely

Changed foreign-fee backup writing so JSON backup files are written with safe UTF-8 file helpers instead of manually closed writers. This preserves the existing backup file contents while removing another close-on-failure risk.

### 2026-05-21 - Close ArbitraryResource string temp writer safely

Changed the string-upload path for QDN publishing so temporary files are written with an automatically closed UTF-8 writer. This preserves the existing uploaded-string contents and trailing newline while removing another manual file-close path from the API resource.

### 2026-05-21 - Close QDN metadata and patch writers safely

Changed QDN metadata and patch-file writing so writers are closed automatically even if a write fails. This keeps generated metadata and patch files using explicit UTF-8 output and removes another set of manual file-close paths.

### 2026-05-21 - Close ResourceList writers safely

Changed local resource-list saving so the JSON writer is always closed automatically, even if a write fails. This keeps list files using the same UTF-8 encoding used when they are read back and removes another manual file-close path.

### 2026-05-21 - Remove legacy HTTP auto-update support

Removed the remaining legacy HTTP auto-update settings and manifest handling so Qortium only uses the QDN-based update path. This keeps the update baseline simpler, avoids carrying old repository-list configuration, and makes `autoUpdateMode` the single update policy reported by the admin API.

### 2026-05-21 - Remove auto-update boolean setting

Removed the old `autoUpdateEnabled` setting so Qortium uses only `autoUpdateMode` to control update behavior. This keeps the baseline settings model simpler and avoids maintaining two names for the same policy.

### 2026-05-21 - Keep auto-update guard after apply launch

Changed auto-update install tracking so Qortium keeps the update in-progress flag set after the update helper process has been launched. This prevents repeated manual or automatic update attempts from starting multiple apply-update helper processes during the shutdown and restart handoff.

### 2026-05-21 - Prevent repeated restart apply attempts

Changed restart scheduling so Qortium refuses duplicate restart-apply requests while one is already scheduled or running. This prevents repeated authenticated admin calls or internal restart triggers from launching multiple restart helper processes before the node shuts down and comes back up.

### 2026-05-21 - Prevent repeated bootstrap apply attempts

Changed bootstrap apply scheduling so Qortium refuses duplicate bootstrap-apply requests while one is already scheduled or running. This prevents repeated authenticated admin calls from launching multiple bootstrap replacement processes before the node shuts down and restarts.

### 2026-05-21 - Set developer proxy upstream timeouts

Changed the developer proxy so connections to the local frontend server use fixed connect and read timeouts. This keeps a stalled local dev server from leaving Qortium proxy requests waiting indefinitely while preserving normal successful proxy behavior.

### 2026-05-21 - Handle developer proxy loopback redirect aliases

Changed the developer proxy so redirects that point back to the local frontend server through loopback aliases or protocol-relative locations are still kept inside Qortium's proxy. This prevents browser navigation from bypassing the proxy when a dev server uses `localhost`, `127.0.0.1`, IPv6 loopback, or `//` redirect URLs for the same local port.

### 2026-05-21 - Rewrite developer proxy local redirect locations

Changed the developer proxy so absolute redirects that point back to the local frontend server are returned as proxy-relative locations. This keeps browser navigation inside Qortium's developer proxy while still preserving relative redirects and redirects to external sites.

### 2026-05-21 - Preserve developer proxy redirects

Changed the developer proxy so redirects from a local frontend server are passed back to the browser with their original status and location instead of being followed internally by Qortium. This keeps browser navigation and frontend dev-server routing behavior visible to the app being tested.

### 2026-05-21 - Filter developer proxy request headers safely

Changed the developer proxy so it no longer forwards caller-owned request headers such as host, compression, and connection-control headers to the local frontend server. Safe custom headers still pass through, while the proxy keeps control of headers that could interfere with HTML rewriting or local proxy behavior.

### 2026-05-21 - Forward developer proxy response headers correctly

Changed the developer proxy so safe response headers from a local frontend server are forwarded reliably instead of being skipped by the old header-copy loop. The proxy still keeps control of content length, content type, content security policy, and connection-level headers so rewritten responses remain consistent.

### 2026-05-21 - Proxy developer error responses correctly

Changed the developer proxy so upstream error responses, such as 404 pages from a local frontend server, are returned with their original status and body instead of being converted into a Qortium API error. This makes the developer proxy behave more like a normal local web proxy when a requested file or route is missing.

### 2026-05-21 - Close developer proxy response streams safely

Changed the developer proxy so upstream response streams are closed automatically if reading proxied content fails. This keeps proxy responses the same while avoiding leaked connection streams during developer proxy I/O errors.

### 2026-05-21 - Close SSL certificate input streams safely

Changed SSL keystore creation so the generated CA and server certificate files are closed automatically if certificate parsing or keystore setup fails. This keeps certificate and keystore behavior unchanged while avoiding leaked file handles on SSL setup errors.

### 2026-05-21 - Close QDN renderer file streams safely

Changed QDN file rendering so source files are closed automatically if streaming a regular file to the API response fails. This keeps rendered content behavior the same while avoiding leaked file handles on response I/O errors.

### 2026-05-21 - Close random-access file reads safely

Changed utility file reads so random-access files are closed automatically if seeking or reading fails. This keeps the existing read behavior while avoiding leaked file handles on I/O errors.

### 2026-05-21 - Close block archive output streams safely

Changed block archive writing so the archive file output stream is always closed automatically if a write fails partway through. This keeps archive creation behavior the same on success while avoiding leaked file handles on write errors.

### 2026-05-21 - Remove legacy local auth bypass setting

Removed the unused local-auth bypass setting now that Qortium always requires the admin API key for protected API calls, including loopback requests. This keeps new chain settings cleaner and avoids suggesting that local network origin can still replace administrative authentication.

### 2026-05-21 - Remove legacy API key setting support

Removed the old settings-file API key migration path so Qortium only uses the dedicated `apikey.txt` file for administrative API credentials. This keeps the unreleased baseline cleaner for new chains and avoids carrying forward legacy credential handling that Qortium does not need.

### 2026-05-20 - Prevent overlapping bootstrap operations

Changed bootstrap maintenance so full-chain validation and bootstrap creation share one in-progress guard. Authenticated callers now get a quick conflict response when another bootstrap operation is already running, reducing duplicate heavy work and preventing overlapping access to shared bootstrap temp and output paths.

### 2026-05-20 - Prevent concurrent bootstrap validation

Changed bootstrap validation so only one full-chain validation can run at a time on a node. Additional authenticated requests now fail quickly with a clear conflict response instead of starting another expensive validation pass, reducing the chance that administrative use can overload the node.

### 2026-05-20 - Close archive compression streams safely

Changed archive compression so ZIP and 7z creation now close file streams and archive entries automatically when compression succeeds or fails. This prevents leaked file handles during interrupted archive creation while keeping the same archive formats and output layout.

### 2026-05-20 - Close file digest streams safely

Changed file digest handling so Qortium now closes digest input streams automatically even when a file read fails partway through. This prevents leaked file handles during exceptional reads while keeping the same SHA-256 digest behavior for normal file hashing.

### 2026-05-20 - Stop accepting API keys in URLs

Changed API authentication so the admin API key is no longer accepted through `apiKey` URL parameters. Local scripts and restart helpers now send the key in the `X-API-KEY` header instead, reducing the chance that admin credentials appear in shell history, process listings, browser history, or request logs.

### 2026-05-20 - Restrict API key file permissions

Changed API key storage so the local `apikey.txt` file is created and maintained as owner-readable and owner-writable only where the operating system supports those permissions. Existing key files are tightened when loaded, reducing the chance that another local user can read the admin API key.

### 2026-05-20 - Require auth for API key generation

Changed API key generation so the admin endpoint now requires the current API key before rotating credentials. First-time API keys are created locally during API startup instead of through an unauthenticated HTTP request, which keeps remote callers from bootstrapping their own administrative access.

### 2026-05-20 - Fix loopback API auth bypass

Changed Qortium's protected API authorization so requests from localhost must provide the same API key as any other caller. The old local auth bypass setting is still accepted in settings files for compatibility, but local network origin is no longer treated as proof that an administrative request is trusted.

### 2026-05-20 - Fix unauthenticated developer proxy control

Protected Qortium's developer proxy controls with the normal API key check and limited the proxy to local development targets. Remote callers can no longer start, stop, or retarget the proxy without authorization, and authorized use is constrained away from arbitrary hosts and Qortium's own API ports.

### 2026-05-20 - Fix unsafe QDN patch path handling

Hardened QDN patch merging so patch metadata cannot point added, modified, or removed files outside the intended source and merge folders. Qortium now rejects unsafe patch paths before applying file changes and normalizes internal containment checks used by cleanup safeguards.

### 2026-05-20 - Fix unsafe 7z bootstrap extraction

Hardened Qortium's 7z archive extraction so a malicious bootstrap archive cannot write files outside the intended extraction folder. Bootstrap imports now reject unsafe archive entries instead of silently creating parent folders and writing wherever the entry path points, while normal nested bootstrap archives continue to extract as expected.

### 2026-05-20 - chat: recover private group historical keys

Added historical private group chat key recovery for cases where a current member is missing the key for an older message from a previous membership epoch. Clients can now include the missing epoch id when requesting a specific key, recovery can relay matching historical key announcements without exposing raw keys, and validation still keeps new user messages and rotation requests tied to the current group membership.

### 2026-05-20 - chat: document private group chat workflow

Documented the current Core-managed private group chat client workflow and added an end-to-end API regression covering active chat discovery, inbox counts, missing-key reporting, key request recovery, and successful decryption after a relayed announcement. This turns the private group chat design notes into practical developer guidance for using the implemented local APIs.

### 2026-05-20 - chat: add private group message count API

Added a local private group message count API so clients can count encrypted closed-group inbox messages without fetching every page. The count uses the same filters as the private inbox, counts messages even when the local node is missing the key, and excludes key announcements, key requests, rotation requests, malformed rows, and other non-message chat records.

### 2026-05-20 - chat: add private group active chat API

Added a local private group active-chat API so clients can list the closed groups available to an account and see each group's latest private user message without reading raw control envelopes. The new endpoint decrypts the latest message when possible, reports missing keys clearly when it cannot, includes empty private groups for complete chat lists, and leaves key requests or relays as explicit follow-up actions.

### 2026-05-20 - chat: classify private group chat envelopes

Added internal classification for stored private group chat envelopes so normal chat views can distinguish real private group messages from key announcements, key requests, and rotation requests. Public chat search, counts, and active-chat summaries now hide that control traffic while direct signature lookup and private group recovery scans can still see the raw records they need.

### 2026-05-20 - chat: add private group key request recovery

Added an explicit private group chat recovery API that lets a current group member scan stored key requests and relay matching signed key announcements the local node already knows. This completes the missing-key loop without making inbox reads publish transactions, avoids duplicate relays for the same key in one call, and reports unavailable, stale, invalid, duplicate, or relayed requests clearly to clients.

### 2026-05-20 - chat: add private group inbox API

Added a side-effect-free private group chat inbox API so local clients can list closed-group user messages and receive decrypted data when the matching key is available. Messages that cannot be decrypted now report the missing epoch and key id instead of failing the whole read, giving clients a clear path to request or relay the missing key without exposing control envelopes as user chat.

### 2026-05-20 - chat: honor private group rotation requests

Finished the private group chat rotation-request flow by making local sends look for the newest accepted owner/admin request in the current membership epoch before reusing a cached group key. When a valid request is present, Qortium now publishes and uses a fresh key for future messages while keeping older keys available so older messages still decrypt.

### 2026-05-20 - chat: add private group rotation requests

Added signed private group chat rotation requests so a closed-group owner or admin can ask current members to move future sends to a fresh key for the current membership epoch. Qortium now creates, validates, stores, and exposes a local API for these request envelopes while rejecting requests from ordinary members.

### 2026-05-20 - chat: add local private group key rotation

Added local private group chat key rotation so a current closed-group member can publish a fresh key announcement for the current membership epoch and use that new key for future sends. Older keys remain available for decrypting older messages, and send selection now prefers the newest locally created key instead of whichever cached key was touched most recently.

### 2026-05-20 - chat: relay private group key announcements

Added local support for relaying private group chat key announcements without exposing raw group keys. A current closed-group member can now republish a previously stored or cached signed key announcement for the current membership epoch, giving peers another chance to recover a missing key while preserving the original announcement signature and validation rules.

### 2026-05-20 - chat: add private group key requests

Added signed private group chat key requests so a current closed-group member can ask the group for a missing encryption key without exposing message contents or raw key material. Qortium now creates, validates, stores, and exposes a local API for these request envelopes while still rejecting rotation requests until the separate rotation policy is implemented.

### 2026-05-20 - chat: support private group chat historical epochs

Allowed private group chat decryption to use the key announcement that matches the message's original membership epoch instead of requiring the group to still have that same current member set. Older messages can now remain readable to accounts that were included in the signed key announcement, while newer members still cannot use a node-wide cached key to decrypt messages from before they joined, and new outgoing messages continue to use the current group membership epoch.

### 2026-05-20 - chat: rehydrate private group keys from announcements

Made private group chat decryption recover missing local keys from stored key announcements. A recipient node can now clear or miss its in-memory key cache, scan the retained group chat history for a matching signed key announcement, unwrap the group key for its local account, cache it, and continue decrypting without requiring the sender's node-local cache state.

### 2026-05-20 - chat: require private envelopes for closed groups

Started enforcing the private group chat envelope format for closed-group broadcast CHAT transactions. Closed groups now reject plaintext or malformed broadcast chat payloads, accept encrypted private message envelopes and valid signed key announcements, and leave open-group, no-group, and direct-recipient chat behavior unchanged while key-request and rotation-request flows wait for their own APIs.

### 2026-05-20 - chat: add private group chat local APIs

Added restricted local APIs for sending and decrypting Core-managed private closed-group chat messages. The new API can create a cached group key for the current membership epoch, publish a signed key announcement when needed, store the encrypted message as a signed CHAT transaction, and decrypt messages when the local node already has the matching key, while leaving closed-group plaintext enforcement for a later step.

### 2026-05-20 - chat: add private group chat key cache

Added an in-memory private group chat key cache for the next stage of closed-group encryption. The cache can store locally created keys, verify and unwrap received key announcements for a local recipient, look up exact or current-epoch keys with defensive copies, and keep this state process-local until chat APIs and announcement rehydration are wired in later.

### 2026-05-20 - chat: add private group chat key announcements

Added signed private group chat key announcements that bind a shared group key to a specific closed-group membership epoch. Qortium can now create a key announcement with wrapped copies for every current member, verify that the announcement was signed by a current member and covers the exact current member set, and let each recipient unwrap their own copy of the group key without changing live chat routing yet.

### 2026-05-20 - chat: add private group chat membership epochs

Added private group chat membership epoch helpers so closed-group encryption can identify the exact member set a group key belongs to. Qortium can now derive a stable epoch id from a closed group's current member public keys, reject groups that cannot safely be encrypted yet because a member has no known public key, and keep this foundation separate from live chat routing until the key-announcement and API layers are ready.

### 2026-05-20 - chat: add private group chat crypto helpers

Added private group chat crypto helpers for the next stage of closed-group encryption. The new helper can generate group keys and nonces, compute context-bound key ids, encrypt and decrypt messages with AES-GCM associated data, and wrap shared group keys to individual members using existing account shared-secret derivation without changing live chat behavior yet.

### 2026-05-20 - chat: add private group chat envelope primitives

Added the first private group chat code foundation by introducing a versioned envelope format for encrypted closed-group chat payloads. The new primitives define structural message, key announcement, key request, and rotation request envelopes with strict parsing and defensive copies, giving later encryption, key-cache, API, and validation work a stable data shape without changing live chat behavior yet.

### 2026-05-20 - docs: revise private group chat encryption design

Revised Qortium's private group chat encryption design to use shared random group keys for each membership epoch instead of per-sender keys. The updated design keeps key distribution inside Core without QDN, accepts identical member sets reusing the same epoch id, allows multiple signed key announcements in one epoch, lets any node relay signed announcements without exposing raw keys, and documents the larger shared-key blast radius as an accepted simplicity tradeoff.

### 2026-05-20 - docs: define private group chat encryption design

Defined Qortium's first private group chat encryption design before implementation starts. The chat planning doc now chooses Core-managed closed-group encryption with cached per-sender keys for each membership epoch, no QDN key publishing, automatic future-key changes when group membership changes, owner/admin rotation requests, missing-key request handling, and a staged implementation path for envelope, key cache, API, validation, and integration tests.

### 2026-05-20 - docs: refresh chain parameter audit

Refreshed the chain-parameter audit so it matches Qortium's current cleanup state instead of the older April branch snapshot. The audit now treats native-asset and runtime identity cleanup as mostly complete, identifies production `blockchain.json` and genesis governance defaults as the next high-priority fork-parameter work, and keeps test fixtures, API naming, cross-chain naming, and package branding as separate follow-up tracks.

### 2026-05-20 - docs: document trusted-seed launch model

Documented Qortium's trusted-seed launch model for the account trust network. The trust docs now explain that the first launch relies on socially trusted early Minting group members as the practical seed set, treats that as an accepted launch assumption instead of an unresolved seed-guard blocker, and keeps seed eligibility as a future review item if minting membership becomes more open or permissionless.

### 2026-05-20 - docs: update trust launch readiness results

Updated the trust-network launch checklist with current local verification results after aligning the test harness with Qortium's active trust defaults. The checklist now records the passing focused policy, transaction API, documented readiness, expanded trust/API, and long benchmark runs while keeping seed eligibility as the remaining launch policy question.

### 2026-05-20 - test: initialize transaction API sync state

Updated the transaction API tests to initialize the controller's latest-block cache and run those tests as a local single-node testnet. This keeps the production synchronization guard intact while letting `/transactions/process` tests reach the transaction validation paths they are meant to cover.

### 2026-05-20 - test: align trust policy defaults

Updated the account trust policy tests so their pinned launch expectations match Qortium's current Silver and Bronze vote-weight defaults. The tests now verify the configured 70% Silver and 40% Bronze multipliers, and the custom-policy cases replace those current defaults instead of older calibration values.

### 2026-05-20 - docs: label documentation status

Added status labels to the documentation index so testers, developers, chain builders, and contributors can tell which pages are current guidance, active planning notes, legacy reference material, or upstream Qortal comparison material. The inherited auto-update, Windows installer, upstream network, and QDN app docs now also open with short status notices, making the documentation set safer to navigate before the larger content rewrites begin.

### 2026-05-20 - docs: add first testnet walkthrough

Added a clearer first-test path around the local single-node testnet so testers can build the jar, start the disposable chain, confirm the API and block height, stop the node, and reset the generated runtime files without copying long cleanup commands. The new status and reset helpers keep the recommended onboarding flow visible from the README while leaving the existing start and stop behavior unchanged.

### 2026-05-20 - docs: add tester build helper

Added an interactive build helper for testers who are not comfortable starting with raw Maven commands. The helper checks for Java 17, a JDK compiler, and Maven, explains the exact build command before running it, points users to official install docs when prerequisites are missing, and prints the next local testnet commands after a successful jar build.

### 2026-05-20 - docs: organize documentation layout

Organized the markdown documentation by topic so the repository root stays focused on the README and the human-readable changelog. The new documentation index points testers, developers, chain builders, and contributors to the right guides, while inherited and transitional notes remain available under legacy or upstream folders instead of being mixed into the main root docs.

### 2026-05-19 - docs: refresh Qortium README

Rewrote the root README so the repository now opens with Qortium's current purpose, status, and practical build paths instead of inherited Qortal project copy. The new README gives testers a direct single-node testnet quick start, keeps normal local and Docker run instructions concise, and links to the main Qortium docs without moving the broader markdown files yet.

### 2026-05-19 - tx: publicize creators before confirmed processing

Moved normal confirmed transaction creator metadata into the account table before each transaction's own processing runs, so a first transaction can establish its public key without a separate publicize or placeholder balance transaction. Group joins now also handle missing default-group rows defensively, and the local testnet genesis can join its default minter directly without a zero-balance setup transaction.

### 2026-05-19 - scripts: harden main node lifecycle helpers

Updated the main start and stop helper scripts so normal local node operation is safer and easier to diagnose. The start script now works from any directory, avoids launching a duplicate node when an active pid file exists, uses the built jar directly instead of copying it into the repository root, and prints the jar and log paths it is using. The stop script now works from any directory, handles missing API keys and stale pid files cleanly, supports an explicit API port override, and avoids broad process matching that could stop the wrong Qortium node.

### 2026-05-19 - testnet: default to local single-node testing

Refreshed the bundled testnet setup so testers can start with a local single-node chain instead of assembling a multi-node testnet first. The testnet chain template is now compact, current-format, and neutral: it has no prefunded accounts, no native asset issued at genesis, and only one default minting-group member with a matching minting key so the local node can produce blocks. The testnet settings now default to safer loopback-only access, and the helper scripts generate disposable local runtime files with a fresh genesis timestamp, add the default local minting key, and stop the local node cleanly.

### 2026-05-19 - feat: authorize minting keys from minting-group joins

Added an optional minting public key to minting-group join transactions so an account can publish its minting authorization as part of joining the group. Qortium now records that authorization as a self-share in the existing reward-share table only when needed, leaves existing self-shares alone, rejects minting keys that already belong to another account, and treats self-share percentages as ignored minting-authorization metadata instead of real reward-splitting percentages.

### 2026-05-19 - deps: update Netty 4.2 baseline

Updated Qortium's Netty dependency family to the current 4.2 maintenance baseline used by gRPC networking. The startup defaults now keep Netty on the pooled allocator unless an operator explicitly chooses another allocator, which gives the fork the security and maintenance fixes from Netty 4.2 while avoiding an unrelated allocator-behavior change during the first rollout.

### 2026-05-19 - deps: update Tika Core MIME detection baseline

Updated Qortium's Apache Tika Core dependency to the current 3.3 maintenance baseline used for upload MIME detection and filename-extension recovery. This keeps QDN upload handling on the maintained Tika line while preserving Qortium's existing upload flow and stored data behavior.

### 2026-05-19 - deps: update Jersey maintenance baseline

Updated Qortium's Jersey dependency family to the current 2.x maintenance baseline used by the API server. This keeps the existing `javax.ws.rs` API model in place while taking the latest Jersey 2.x fixes for the REST, multipart, and injection libraries that serve Qortium's HTTP endpoints.

### 2026-05-19 - deps: update Protobuf Java patch baseline

Updated Qortium's Protobuf Java runtime dependency to the current 3.25 patch baseline. This keeps the committed generated gRPC and protobuf sources authoritative while taking the latest patch fixes in the runtime library used by light-client RPC code and other protobuf parsing paths.

### 2026-05-19 - docs: plan private group chat encryption

Added a dedicated planning document for Core-managed private group chat encryption. The notes explain why closed groups are not private enough today, summarize Qortal Hub's current QDN-based encrypted group chat model as reference material, and record the Qortium direction before implementation begins: closed-group chat should become private by default in Core, use a Qortium-owned encrypted payload envelope, keep chat-store payloads opaque, and decide key distribution, rotation, history, and plaintext rejection deliberately. The 6.1.5 comparison now points to this new design document instead of carrying the next phase directly.

### 2026-05-19 - build: update Qortium version to 6.1.5

Updated Qortium's Maven project version and active GitHub branch filters to 6.1.5 now that the selected upstream Qortal 6.1.5 changes have been integrated, skipped with documented rationale, or deferred as Qortium-specific future work. This makes generated build metadata and repository automation line up with the completed 6.1.5 integration checkpoint.

### 2026-05-19 - test: add chat concurrency hardening coverage

Added deterministic concurrency coverage for Qortium's dedicated chat runtime. The tests now exercise simultaneous duplicate local chat submissions, concurrent peer-ingress duplicates, local API and peer duplicate interaction, cleanup while chat reads are active, notifier registration churn during notification delivery, and importer shutdown with queued chat, giving the completed non-encryption chat-store foundation stronger protection before the later private-group encryption phase.

### 2026-05-19 - test: harden dedicated chat runtime coverage

Added regression coverage around Qortium's dedicated chat runtime so duplicate CHAT submissions across local API and peer-ingress paths are stored and notified only once, already stored peer chats are ignored without duplicate notifications, queued peer chat does not break importer shutdown, and retained chat remains readable after cleanup. The 6.1.5 comparison notes now mark the non-encryption chat-store foundation as implemented while keeping Core-managed private group encryption as the next separate design phase.

### 2026-05-19 - chat: add dedicated chat retention cleanup

Added a small lifecycle manager that periodically removes expired messages from Qortium's dedicated transient chat store using the existing chat retention setting. This keeps chat storage bounded over time without touching normal transaction history or the standard unconfirmed transaction pool, and wires the cleanup task into node startup and shutdown alongside the other chat runtime pieces.

### 2026-05-19 - chat: serve peer chat inventory from dedicated store

Updated peer transaction lookup and unconfirmed-signature inventory so retained chat messages in Qortium's dedicated transient chat store are visible through the existing peer transaction request flow. Peers can now fetch stored CHAT data by signature, receive stored CHAT signatures in unconfirmed inventory, and avoid re-requesting chat signatures this node already has or has queued for peer chat ingress.

### 2026-05-19 - chat: route peer chat ingress to dedicated store

Updated incoming peer chat handling so CHAT transaction messages are validated through Qortium's dedicated chat service and stored in the dedicated transient chat store instead of entering the normal unconfirmed transaction importer. Accepted peer chats now notify local chat listeners after storage, while peer signature inventory and `GET_TRANSACTION` lookup remain unchanged for the next network chat phase.

### 2026-05-19 - chat: route chat websockets to dedicated store

Updated chat websocket reads so live chat clients use Qortium's dedicated transient chat store instead of the old chat transaction repository. Local signed chat submissions now notify chat websocket listeners only after the message has been validated and saved in the dedicated store, while peer networking and broadcast behavior remain unchanged for later chat phases.

### 2026-05-19 - chat: route chat build APIs through dedicated service

Updated the local chat build and nonce-compute APIs so they validate through Qortium's dedicated chat service instead of the old unconfirmed transaction path. This keeps chat creation aligned with the dedicated transient chat store, uses the same proof-of-work difficulty rules for nonce creation and signature checks, preserves the existing raw unsigned CHAT response format, and still avoids storing, broadcasting, or notifying from the build-only endpoints.

### 2026-05-19 - chat: route local chat submissions to dedicated store

Updated `/transactions/process` so signed local chat submissions are validated through Qortium's dedicated chat service and stored in the dedicated transient chat store instead of the normal unconfirmed transaction tables. The endpoint keeps the existing success response shapes for API v1 and v2, leaves ordinary transactions on the existing unconfirmed path, and deliberately avoids peer broadcast or websocket notification until those chat paths are routed in later commits.

### 2026-05-19 - chat: route chat read APIs to dedicated store

Updated the REST chat read endpoints so they read from Qortium's dedicated transient chat store instead of the old unconfirmed transaction tables. Chat message search, message lookup by signature, active-chat discovery, and message counts now use the new store, with count returning the true number of matching stored messages rather than the size of a paged result. Chat submission, websockets, and peer networking remain unchanged for later chat phases.

### 2026-05-19 - chat: add dedicated chat validation service

Added a Qortium-owned chat validation service for the dedicated chat store. The service validates signed chat messages against the current chat rules, uses the new chat store for duplicate and rate-limit checks, stores accepted messages without adding them to the normal unconfirmed transaction pool, and keeps the live API, websocket, and peer routing unchanged for the next planned chat phases.

### 2026-05-19 - chat: add dedicated transient chat store

Added the first storage foundation for Qortium's planned chat redesign. Chat messages can now be saved in a dedicated transient chat table that is separate from block transaction history, preserves the original message bytes and encryption flags, supports direct and group chat queries, counts recent messages for rate-limit decisions, and removes old messages based on a configurable retention period. This does not route live APIs, websockets, or peer traffic to the new store yet; it gives the next chat-work phases a tested place to move those paths deliberately.

### 2026-05-19 - docs: record private chat encryption direction

Updated the 6.1.5 chat plan so Qortium's dedicated chat store is built with future Core-managed private group encryption in mind. The notes now clarify that closed groups are not private by default today, that Qortal Hub's client-side group encryption is useful reference material but not the selected Core design, and that the first chat-store implementation should preserve opaque message bytes and encryption metadata without adding plaintext assumptions.

### 2026-05-19 - fix: harden QDN storage-size checks

Updated QDN storage-size calculation so unexpected filesystem scan failures are logged without stopping future storage checks or corrupting the last successful capacity values. The calculation now counts a separate temporary data directory correctly instead of counting the main data directory twice, while keeping shutdown interruption behavior clean and avoiding the upstream aggressive QDN cleanup changes.

### 2026-05-19 - docs: record upstream 6.1.5 triage decisions

Updated the upstream Qortal 6.1.5 comparison document so it records which changes Qortium has already ported, skipped, deferred, or left for deeper planning. The document now includes a detailed Qortium chat plan that rejects the upstream singleton delegate as the source of truth, chooses a dedicated transient chat store, records the selected repository-helper decisions, and separates the skipped aggressive QDN cleanup behavior from the narrow storage-manager hardening idea.

### 2026-05-19 - api: add batch primary-name lookup

Added a batch primary-name lookup API so wallets, explorers, and other clients can resolve the primary names for several addresses with one request instead of repeating the single-address endpoint. The new endpoint keeps the response in the same order as the request, preserves duplicate addresses, reports valid addresses without primary names as `null`, and stays full-node-only until Qortium has a designed lite-data batch lookup path.

### 2026-05-19 - qdn: exclude blocked names from index discovery

Updated QDN index discovery so index resources published by locally blocked names are excluded while filling the arbitrary index cache. This keeps blocked-name policy from only hiding final resource results while still allowing blocked publishers to influence local index discovery.

### 2026-05-19 - fix: isolate block response failures per request

Updated GET_BLOCK response handling so a failure while building or sending one known block response is logged for that block instead of stopping the rest of the queued block requests. This keeps peer responses more resilient under partial block data, serialization, or send failures without changing block validation or synchronization rules.

### 2026-05-19 - fix: harden unconfirmed transaction response scheduler

Updated the scheduled network response path for unconfirmed transaction signature requests so unexpected failures are logged instead of stopping future scheduler runs. The response now builds signatures in a mutable list while preserving Qortium's existing transaction flow and deliberately avoiding Qortal's separate chat-delegate behavior.

### 2026-05-19 - fix: respect false QDN cache filter options

Fixed cached QDN resource filtering so `followedOnly=false` and `excludeBlocked=false` are treated as disabled filters instead of being applied just because the setting was present. This keeps the cache-backed search path aligned with the SQL fallback path and avoids hiding resources when callers explicitly pass false.

### 2026-05-19 - fix: use provider-neutral PKCS12 keystore loading

Updated the restricted admin certificate helper to load PKCS12 keystores through Java's default PKCS12 support instead of requiring the Bouncy Castle provider by name. This keeps the certificate and SAN lookup behavior the same while reducing provider-specific assumptions inherited from upstream Qortal.

### 2026-05-19 - docs: compare upstream Qortal 6.1.5 changes

Added a neutral comparison document for the upstream Qortal `6.1.4` to `6.1.5` release range so Qortium can review the 24 commits and 31 changed files before deciding what belongs in the fork. The document groups the changes by area, records every commit and changed file, and leaves each Qortium integration decision marked as undecided for later triage.

### 2026-05-18 - docs: define lite-node state-root design

Added the Phase 4B lite-node state-root design so Qortium has a concrete target for moving from anchored peer agreement to cryptographically verified lite data. The design records one combined post-block state root, the first account, balance, name, and owner-name state covered by proofs, deterministic key and value encoding requirements, block processing and orphaning expectations, and the later proof-bearing lite response shape while deliberately deferring complete address-history proofs to a separate committed index design.

### 2026-05-18 - lite: anchor lite-data responses to chain tips

Added the first Phase 4 lite-node anchoring step by making lite-data peers return account, balance, name, and transaction responses with a clear data status plus the block height, block signature, and timestamp behind the answer. Lite nodes now require peers to agree on both the returned data and that block anchor before treating a response as agreed, and unknown account, balance, or name lookups now use anchored response messages instead of unanchored generic unknown replies. This improves freshness and chain-context checking for lite mode while keeping the documentation clear that these are still peer-agreed answers, not cryptographic state proofs.

### 2026-05-18 - docs: define lite-node proof anchoring plan

Added the Phase 4 lite-node design note so the project has a clear path from peer-agreed lite data toward stronger verification. The note separates anchored peer responses from true cryptographic state proofs, explains why full proof support requires future block-level state commitments, and records one combined state root as the preferred starting design before any consensus or protocol changes are made.

### 2026-05-18 - lite: prefer chain-tip agreement for lite-data peers

Finished the remaining Phase 3 lite-node peer-selection cleanup by preferring capable lite-data peers that report the same chain tip when a clear agreement group is available. This keeps lite requests from mixing peers on different tips when there is a better agreed peer group, while preserving the existing fallback behavior when the connected peers do not provide a clear enough chain-tip group.

### 2026-05-18 - lite: require agreement for lite-data responses

Finished the first Phase 3 lite-node trust pass by requiring peer-backed account, balance, name, and transaction lookups to reach two matching responses before they are treated as agreed data. Lite APIs now distinguish no usable peer data from conflicting peer data, preserve clear unknown-data behavior when peers agree the data is unknown, and avoid presenting a single peer's wallet-facing response as authoritative.

### 2026-05-18 - lite: add multi-peer lite-data result model

Added the internal result model Qortium needs before lite nodes can stop trusting the first peer response. Lite-data lookups now have a shared vocabulary for agreed, unknown, unavailable, and conflicted results, plus canonical comparison helpers for account data, balances, names, name lists, and transaction lists so later peer responses can be compared consistently instead of relying on object equality or message byte storage.

### 2026-05-18 - lite: finish phase two lite-data limits

Finished the second lite-node pass by capping total lite transaction-history fetches, adding internal counters for lite-data peer request outcomes, and updating the lite-node plan so it reflects the capability routing and response limits now in place. This keeps lite peer requests bounded while leaving multi-peer agreement and proof work for the later trust phases.

### 2026-05-18 - lite: retry capable peers for lite data

Updated lite nodes to send lite-data requests only to peers that explicitly advertise lite-data service, skip peers that are stale or unsuitable, and retry a small shuffled set before reporting that peer data is unavailable. Also added an initial server-side bound for lite name and transaction responses so non-lite nodes can serve lite requests by default without returning unbounded result sets.

### 2026-05-18 - lite: advertise lite-data peer capability

Started the second lite-node phase by making ordinary non-lite Qortium nodes advertise that they can serve lite-data requests during peer handshake, and fixed capability decoding so HELLO_V2 maps are read from the right part of the message. Lite nodes do not advertise this role, which gives later lite request routing a clear network contract instead of guessing which peers can answer wallet and name lookups.

### 2026-05-18 - lite: finish phase one lite-node coverage

Finished the first lite-node correctness pass by making lite balance lookups report a clear no-reply error when peer data is unavailable instead of returning a misleading zero balance. Added focused round-trip coverage for the remaining lite account, balance, name, and transaction request messages so the baseline peer message formats are checked by tests before later lite-node trust and peer-selection work begins.

### 2026-05-18 - lite: fix phase one lite-node correctness gaps

Added the first lite-node planning note and fixed the most immediate lite-mode correctness gaps it identified. Lite name lookup now serializes the requested name correctly, account-info requests use the lite fetch path when lite mode is enabled, and lite API branches fail with a clear no-reply error when peer data is unavailable instead of falling into null handling problems.

### 2026-05-18 - test: clean up name save repository transaction

Updated the name save regression test so it explicitly discards the temporary repository writes it creates while checking direct name registration and unregister behavior. This keeps the test behavior the same while preventing repository close from logging the cleaned-up test transaction as a critical uncommitted-work warning.

### 2026-05-18 - deps: update ICU4J maintenance baseline

Updated Qortium's ICU4J dependency family to the current stable maintenance release and refreshed the dependency security review to record the new baseline. This keeps Unicode normalization and charset support current while preserving the existing name, asset, group, and poll sanitization behavior.

### 2026-05-18 - build: update Maven plugin maintenance baseline

Updated Qortium's Maven compiler, dependency, install, and resource plugins to current Maven 3-compatible maintenance releases, and pinned the dependency plugin version explicitly in the build. This keeps the packaging and resource-processing toolchain current without moving the project onto Maven 4 beta plugin lines.

### 2026-05-18 - ci: refresh security-scan Maven cache

Updated Qortium's OSV scan workflows and documented local scan command so Maven cache keys include checked-in local Maven artifacts and SBOM generation forces dependency-resolution retries. This prevents older cache entries from carrying stale missing-artifact state into the security scan path after local dependency provenance changes.

### 2026-05-18 - ci: refresh Maven cache after local dependency changes

Updated the main GitHub build workflow so Maven cache keys include Qortium's checked-in local Maven artifacts and the first Maven step forces dependency-resolution retries. This keeps older GitHub cache entries from remembering that the vendored AT artifact was missing before it was added to the repository.

### 2026-05-18 - docs: mark dependency security review current

Updated Qortium's dependency security review so it reflects the resolved direct-dependency cleanup, the locally vendored AT artifact, the Maven-resolved SBOM scanning path, and the latest stable dependency-maintenance versions. This keeps the public security notes aligned with the current branch instead of leaving earlier findings written as future work.

### 2026-05-18 - deps: update stable maintenance dependencies

Updated a conservative batch of stable runtime and build dependencies, including Apache Commons utilities, Guava, json.org, java-diff-utils, XZ, Swagger UI, and two Maven build plugins. These updates keep common parsing, archive, utility, API-documentation, and packaging support closer to maintained upstream baselines without taking on larger major-version or prerelease migrations.

### 2026-05-18 - ci: enable full OSV Maven resolution

Updated Qortium's OSV GitHub workflows to scan Maven-resolved CycloneDX dependency reports instead of raw manifests. Maven now resolves the full dependency graph, including the locally vendored AT artifact, before OSV checks the generated SBOM for vulnerable packages.

### 2026-05-18 - deps: vendor AT dependency for local resolution

Vendored Qortium's pinned CIYAM AT dependency into the repository's local Maven artifact tree and removed the remaining JitPack repository dependency from the main build. This keeps the consensus-critical AT VM pinned to the same QuickMythril fork commit while making fresh builds and dependency scanners resolve it from tracked project provenance instead of a build-on-demand service.

### 2026-05-18 - docs: refresh dependency security status

Refreshed Qortium's dependency security review after the latest maintenance batch. The review now records that GitHub dependency and code-scanning alerts are currently clear, automated OSV and Dependabot monitoring are active, Log4j, jsoup, Commons Net, and the Maven build plugins have been moved to current maintenance baselines, and local OSV source scanning still uses the documented no-resolution mode because the inherited `AT` dependency cannot be resolved from normal Maven repositories.

### 2026-05-18 - build: update Maven maintenance plugins

Updated Qortium's Maven jar packaging and test runner plugins to current maintenance releases. This keeps the build tooling aligned with supported plugin versions while preserving the existing package layout, default skipped-test behavior, focused CI checks, and Java 17 build target.

### 2026-05-18 - deps: update stable runtime hygiene dependencies

Updated Qortium's jsoup and Apache Commons Net runtime dependencies to current stable maintenance releases. These updates keep HTML parsing and network utility code closer to maintained upstream baselines without changing Qortium APIs, consensus rules, transaction formats, runtime settings, or user-facing behavior.

### 2026-05-18 - deps: update Log4j maintenance baseline

Updated Qortium's Log4j dependency family to the current Log4j 2 maintenance line. This keeps the node's logging stack on a fresh security-supported baseline without changing log configuration, runtime settings, APIs, consensus behavior, or transaction handling.

### 2026-05-18 - ci: keep security automation actionable

Adjusted the new security automation so it stays useful on the current Qortium branch. The main GitHub Actions build now checks that the project packages successfully and runs the focused API regression test added for the Jetty CORS cleanup, while Dependabot routine update monitoring avoids major-version migration pull requests that need separate compatibility work instead of being treated as small security-maintenance updates.

### 2026-05-18 - api: replace deprecated Jetty CORS filter

Replaced Jetty's deprecated CORS filter with a small Qortium-owned servlet filter shared by the API, gateway, domain-map, and development proxy services. The new filter keeps the existing permissive cross-origin behavior and preflight handling while removing a Jetty 12 deprecation warning that would otherwise become future API-server maintenance work.

### 2026-05-18 - ci: add dependency vulnerability monitoring

Added automated dependency monitoring so Qortium does not depend on occasional local scans to notice new security advisories. Pull requests to `qortium-6.1.4` now get OSV comparison scanning, the active branch gets a weekly full OSV scan, and Dependabot watches both Maven dependencies and GitHub Actions workflow dependencies for update candidates.

### 2026-05-18 - ci: modernize GitHub Actions security baseline

Updated Qortium's GitHub Actions workflows to use the current checkout, cache, and Java setup action generations, keep workflow token permissions read-only by default, and run the main build workflow against the active `qortium-6.1.4` branch instead of the stale inherited `master` target. This keeps CI on the Java 17 baseline while reducing the chance that outdated workflow actions become the next maintenance or security weak point.

### 2026-05-18 - api: expose supported cross-chain blockchains

Added a read-only cross-chain discovery API so wallets, explorers, and other apps can ask a Qortium node which foreign blockchains it supports. The new endpoint reports configured metadata such as blockchain name, currency code, active network, wallet-enabled state, and supported trade capabilities without starting wallets or checking live foreign-chain servers, giving apps a safer way to adapt to each Qortium chain's supported blockchain set.

### 2026-05-18 - deps: update bitcoinj security baseline

Updated Qortium from bitcoinj `0.16.3` to `0.17.1` so the inherited cross-chain signing boundary uses the patched bitcoinj line. The migration adapts Qortium's Bitcoiny networks, HTLC signing, transaction builders, address helpers, deterministic-wallet tests, and Pirate Chain `t3`/`b` P2SH compatibility to bitcoinj's newer API layout while keeping the existing cross-chain behavior intact. The resolved runtime tree no longer includes the old vulnerable OkHttp and Okio transitive path, and the refreshed OSV runtime scan found no vulnerable dependency entries.

### 2026-05-18 - deps: update gRPC and Netty security baseline

Updated Qortium's gRPC runtime and pinned the Netty dependency family to a patched 4.1 line so the Zcash-family light-client networking path no longer resolves the vulnerable Netty 4.1.110 modules. This keeps the change limited to dependency resolution and records bitcoinj as the remaining larger security migration because it requires cross-chain API compatibility work.

### 2026-05-18 - docs: record Jetty follow-up considerations

Recorded the remaining Jetty and Java 17 follow-up considerations before moving to the next dependency-security item. The security review now explains that the Java 17 baseline and Jetty smoke coverage are complete enough to proceed, while keeping the deprecated Jetty CORS filter and older GitHub Actions versions visible as later cleanup work.

### 2026-05-18 - fix: allow empty QDN cache startup

Fixed fresh repository startup when there are no QDN signatures to populate yet. Qortium now skips the empty database batch, still records the QDN cache as populated, and keeps the node able to continue toward API startup on a clean database.

### 2026-05-18 - build: align Java 17 runtime requirements

Aligned Qortium's documented runtime requirement, local start scripts, and GitHub Actions builds with the Java 17 baseline introduced by the Jetty 12 migration. The cleanup also removes stale Jetty 10 wording from websocket comments so the code and project notes point to the same maintained runtime target before the next dependency-security migration.

### 2026-05-18 - deps: migrate Jetty to 12 EE8

Moved Qortium from Jetty 10 to Jetty 12's maintained EE8 line so the API server, gateway, proxy, HTTP/2 support, and websocket endpoints keep their existing `javax.servlet` behavior while using a current Jetty runtime. This raises the build target to Java 17 and updates the embedded Jetty error handler to the Jetty 12 request/response callback API without changing API routes, websocket paths, CORS settings, TLS settings, or node configuration semantics.

### 2026-05-18 - deps: update direct security dependencies

Updated the first batch of direct security-sensitive dependencies without changing Qortium APIs, consensus behavior, transaction formats, or runtime settings. Log4j, Tika, Commons Lang, and Swagger's Jackson path now resolve to patched lines, and the old JUnit dependency inherited through `json-simple` is excluded from compile/runtime scope while keeping JUnit available only for tests. A leftover production-code use of JUnit assertions in the testing block minter was replaced with normal `DataException` checks so runtime code no longer needs JUnit.

### 2026-05-18 - docs: record dependency security review

Recorded the first dependency security review for the Qortium baseline. The new note explains which vulnerable dependencies can be handled as a narrow maintenance batch, why bitcoinj, Netty, and Jetty need separate follow-up work, and where the local scan artifacts came from. This keeps the security review visible in tracked project history instead of leaving it only in terminal output.

### 2026-05-17 - test: cover minting-seed farm pressure

Added launch-stress coverage for farm accounts that join the Minting group and try to gain account-trust influence through subject-only ratings or same-branch support. Those farm patterns now have regression coverage proving they remain Unverified with zero effective voting weight, while the launch-readiness notes record that a stronger independent-seed-branch pressure run exposed a separate seed-eligibility gap for later policy work.

### 2026-05-17 - test: add trust launch acceptance scenario

Added one combined launch acceptance scenario for the account trust network. The test walks through honest Bronze, Silver, and Gold onboarding, isolated farm-ring resistance, Suspicious mint blocking, cooldown-gated recovery from a mistaken negative rating, same-branch rating limits, and a no-evidence Minting group member that can still mint but has no voting weight. This gives the launch review a single end-to-end trust-network story without changing trust policy, transaction rules, APIs, schemas, or runtime behavior.

### 2026-05-17 - api: expose trust profile vote weight

Added raw `blocksMinted` and effective trust-weighted vote weight to the account trust profile API so wallets and explorers can use one trust-profile response for an account's status, multiplier, raw minting history, and active influence. The trust docs now describe `trust-profile` as the preferred account display source for these values, reducing the chance that clients show raw history as active governance power.

### 2026-05-17 - test: audit trust weighted influence paths

Added regression coverage that checks trust-weighted influence across poll tallies, frozen poll results, resource-rating summaries, and trust-summary totals for Gold, Silver, Bronze, Unverified, and Suspicious accounts. The tests now pin the difference between raw `blocksMinted` history and effective trust-weighted influence so future changes do not accidentally count unverified or suspicious accounts, or bypass the current 100/70/40 launch multipliers.

### 2026-05-17 - docs: add trust network client integration guide

Added a wallet and explorer integration guide for the account trust network so clients have one practical reference for account trust display, rating previews, cooldown handling, delayed confirmation visibility, network dashboards, and effective vote-weight presentation. The existing trust docs and launch checklist now point to the guide, reducing the risk that clients show raw `blocksMinted` as active governance power or treat protected-window rating delays as failed transactions.

### 2026-05-17 - test: verify trust network launch readiness

Added API coverage proving a delayed `RATE_ACCOUNT` transaction remains visible through the unconfirmed transaction API while it waits through the protected online-account window, then confirms once the window ends. The trust-network launch checklist now records the latest local focused test run, full readiness suite, and long benchmark results so the current launch profile has an auditable verification checkpoint without changing trust scoring, consensus rules, transaction schemas, or policy defaults.

### 2026-05-17 - docs: add trust network launch readiness checklist

Added a dedicated trust-network launch readiness checklist that records Qortium's current trust defaults, required verification commands, open launch-review decisions, and the conditions for treating the trust network as launch-ready. The existing trust docs now point to this checklist so policy review, benchmark review, and client readiness can be tracked in one place without changing consensus rules, APIs, transactions, or config values.

### 2026-05-17 - core: rebalance trust vote multipliers

Changed Qortium's default trust vote multipliers so Gold still counts for 100% of earned `blocksMinted`, Silver now counts for 70%, and Bronze now counts for 40%. This keeps Unverified and Suspicious accounts at zero effective voting or resource-rating weight, while making Bronze participation more meaningful and keeping Gold clearly strongest. The trust graph, rating rules, Suspicious blocking, minting eligibility, and stored snapshot mechanics are unchanged.

### 2026-05-17 - test: cover trust rating client workflow

Added API-level workflow coverage for account trust ratings so wallet and explorer behavior is tested as one coherent path. The new tests load trust profile, explanation, policy, preview, cooldown, unsigned rating transaction, confirmation timing, transaction signing, block confirmation, and post-confirmation refresh for both adding and removing a rating. This strengthens confidence in the documented client flow without changing trust scoring, transaction validation, public APIs, schemas, or policy defaults.

### 2026-05-17 - docs: add trust rating workflow guide

Added a practical account trust rating workflow to the trust-network guide so wallet builders, explorer builders, and reviewers can follow the intended user path from profile review through category choice, confidence selection, preview, cooldown checks, transaction building, confirmation timing, submission, and post-confirmation refresh. This keeps the trust policy unchanged while making the existing APIs easier to apply correctly.

### 2026-05-17 - test: add realistic trust launch graph scenarios

Added realistic launch-community trust scenarios that combine honest onboarding, a no-evidence Minting group seed, isolated farm clusters, Suspicious trust blocking, and mistaken-rating recovery in the same style of graph. The new coverage keeps the current trust policy unchanged while proving Gold, Silver, Bronze, Unverified, and Suspicious outcomes stay stable across mixed launch conditions.

### 2026-05-17 - api: expose generic transaction confirmation timing

Added a generic transaction confirmation timing API so clients can tell when a valid transaction is accepted but waiting for a later confirmable block. This applies the same explanation path to account ratings, reward-share changes, privilege transfers, and any future transaction type with height-based confirmation limits, without changing transaction validation, mempool behavior, block minting, or trust scoring.

### 2026-05-17 - test: cover delayed account rating confirmation windows

Added end-to-end coverage for account ratings submitted near protected reward-window blocks. The new test proves a `RATE_ACCOUNT` transaction can sit unconfirmed through the online-account capture and batch distribution window without changing stored ratings or trust snapshots, then applies normally when the next confirmable block is minted and rolls back cleanly if that block is orphaned.

### 2026-05-17 - test: add trust bootstrap walkthrough scenario

Added a step-by-step trust-network bootstrap test that starts with stored ratings but no qualified trust evidence, then walks through Minting group seed energy, Manager trust, Trainer trust, Player trust, and final Subject trust. The new coverage shows that Minting group membership seeds the graph without automatically granting Manager status, unqualified ratings remain auditable without adding weight, and only qualified Player support turns Subject trust into active Gold vote weight.

### 2026-05-17 - core: tune trust and reward launch policy

Adjusted the Qortium launch policy for trust-weighted influence and batched rewards. Silver trust now counts for 75% of earned `blocksMinted` weight while Gold remains 100% and Bronze remains 25%, keeping strong but not final trust closer to full participation, and poll/resource rating tallies now read those percentages from the configured trust policy instead of hardcoded values. Batch rewards now use 100-block batches with a 10-block online-account capture window, and account-rating transactions wait for that protected reward window to end before confirming, matching the delayed-confirmation approach already used for reward-share changes. The account-rating cooldown remains 1,440 blocks and is documented as applying only to the same rater, target, and category edge.

### 2026-05-17 - docs: record trust launch performance review

Recorded the latest local performance review for the account trust network. The updated guide now includes refreshed static and churn benchmark numbers for the medium and large generated trust graphs, and the Aura trust-tier note explains that the latest review stayed close to the existing baseline. This keeps the launch documentation honest about current performance while making clear that these are local reference measurements, not consensus limits, and that no immediate trust-derivation optimization is currently required before launch.

### 2026-05-17 - test: add trust launch transition scenarios

Added launch-transition tests for the account trust network. The new coverage shows that changing the Minting group seed set can dilute and later restore Subject trust, removing Manager-layer support cascades through Trainer, Player, and Subject trust, losing evaluator-category trust drops downstream Subject support, and signed support removal plus block orphaning restores the prior rating, snapshot, and status-change history. This strengthens pre-launch confidence without changing trust scoring, transactions, APIs, schema, or default policy values.

### 2026-05-17 - api: preview account rating impact

Added a read-only account-rating impact preview so wallets and explorers can show what a proposed `RATE_ACCOUNT` change would do before a user signs it. The new endpoint checks the same rating, no-op, self-rating, unknown-target, and cooldown rules as the transaction path, then applies valid candidate ratings only in memory to compare the current live trust result with the preview result. This helps users understand rating changes and removals without changing active ratings, stored trust snapshots, or trust-status history.

### 2026-05-17 - test: add trust launch stress scenarios

Added signed-transaction launch stress tests for the account trust network. The new coverage shows how the current policy behaves when one supporter rates many accounts, two independent supporters rate many accounts, a mixed onboarding batch reaches different tiers, support is removed after cooldown, Suspicious status recovers after a negative rating is removed, and extra Minting group seed members dilute support outcomes. This gives launch reviewers clearer pressure-test evidence without changing trust scoring, transactions, APIs, schema, or default policy values.

### 2026-05-17 - test: document honest trust onboarding scenarios

Added signed-transaction trust-network onboarding scenario tests for the current launch policy. The new coverage proves Minting group members without trust evidence can still mint while carrying zero vote weight, trusted supporters can move accounts through audit-only, Bronze, Silver, and Gold outcomes, support removal is delayed by the account-rating cooldown, and the trust profile and explanation APIs show the result. This documents the ordinary onboarding path without changing trust scoring, transactions, APIs, schema, or default policy values.

### 2026-05-17 - test: harden launch trust adversarial flows

Added signed-transaction adversarial trust-network scenario tests for the current launch policy. The new coverage proves isolated farm rings stay Unverified, same-branch positive or negative evidence remains visible without granting trust or Suspicious blocking, independent negative evidence can block minting, and the account-rating cooldown blocks rapid trust-edge flipping while still allowing recovery after the configured window. This strengthens launch confidence without changing trust scoring, transactions, APIs, schema, or default policy values.

### 2026-05-17 - api: expose account rating cooldown status

Added a read-only account-rating cooldown API so wallets and explorers can show whether one rater, target, and category edge can be changed in the next block. The endpoint reports the active rating, configured cooldown, latest change height, earliest allowed height, remaining blocks, and a simple allowed flag without changing consensus validation. This gives users a clear explanation before they try to change or remove a rating too soon.

### 2026-05-17 - core: add account rating churn cooldown

Added a configurable cooldown for changing or removing the same account-rating edge. Qortium now records the block height of each `RATE_ACCOUNT` change, rejects repeated changes by the same rater for the same target and category until the configured window passes, exposes the cooldown through the trust-policy API, and keeps the default launch profile at 1,440 blocks while still allowing derived chains and tests to disable it with `0`. This slows rapid trust-edge flipping without preventing first ratings or ratings in other categories, and the docs and tests now cover the new rule.

### 2026-05-17 - test: add launch trust review scenarios

Added launch-profile trust-network scenario tests that check how Qortium treats no-evidence minting members, accounts with one trusted supporter, accounts with two independent supporters, same-branch positive and negative evidence, and independent negative ratings that make an account Suspicious. These tests keep the current trust defaults unchanged while giving launch reviewers clearer proof that trust weight, minting allowance, status summaries, and rating removal recovery behave as intended.

### 2026-05-17 - api: add trust network health summary

Extended the account trust summary API with health fields for launch and explorer monitoring. The summary now reports snapshot row completeness, active rating counts by category, total stored trust-status changes, and latest trust-change metadata so clients can see whether the stored trust graph looks current and internally complete without fetching every rating or snapshot.

### 2026-05-17 - test: add trust rating churn benchmarks

Added deterministic and opt-in benchmark coverage for account-rating churn in the trust network. The scale tests now prove that a synthetic trust graph can have ratings changed and removed while keeping complete snapshot rows, and the long trust-network benchmark now reports refresh timing across repeated churn rounds so Qortium can decide later whether rating-change limits or trust-derivation optimization are needed before launch.

### 2026-05-17 - docs: record trust graph scale expectations

Recorded the current trust-network benchmark baseline so Qortium maintainers can see how the synthetic trust graph performs before launch. The account trust guide now documents the opt-in benchmark command, the latest local medium and large profile timings, and the limits of those numbers as reference measurements rather than consensus guarantees, while the Aura trust-tier note now points follow-up work toward larger stress profiles, rating churn controls, or derivation optimization only if benchmark review shows they are needed.

### 2026-05-17 - test: pin launch trust policy profile

Documented Qortium's current launch trust policy profile and added tests that pin the default trust thresholds, per-rating caps, branch requirements, Suspicious requirements, seed-energy settings, vote multipliers, and main-versus-test-chain config parity. This makes future trust-policy changes intentional and reviewable without changing the active defaults.

### 2026-05-17 - test: harden trust explanation coverage

Added focused trust explanation API coverage so Qortium can prove account trust screens have enough audit detail to explain Unverified, Gold, and Suspicious results. The tests now check stored versus live explanations, configured thresholds and caps, branch and confidence requirements, top positive and negative impacts, and same-branch evidence that remains visible without granting trust.

### 2026-05-17 - test: add transaction-level trust calibration scenarios

Added transaction-level trust-network calibration scenarios that run the visible account-rating evidence through signed `RATE_ACCOUNT` transactions, block processing, stored snapshot refreshes, status-change history, rating removal, orphan handling, and minting eligibility. This proves the trust-policy behavior works through the actual chain path without changing Qortium defaults, public APIs, transactions, minting, voting, or rating rules.

### 2026-05-17 - test: add trust policy calibration scenarios

Added test-only permissive, current, and strict trust-policy calibration scenarios so Qortium-derived chains can see how threshold, branch, and Suspicious-confidence choices change the same evidence. These examples keep Qortium's active defaults unchanged while making launch policy tradeoffs easier to review.

### 2026-05-17 - test: harden trust snapshot lifecycle

Added stronger lifecycle coverage for stored account trust snapshots and trust-status change history. The tests now prove initial snapshot population from Minting group seed state, same-height snapshot replacement, rollback cleanup of orphaned change rows, and disk-backed repository reopen persistence without changing trust scoring, minting, voting, ratings, or public APIs.

### 2026-05-17 - test: add trust network scale validation

Added deterministic synthetic scale coverage and opt-in long benchmarks for the account trust network. The default test suite now proves that a larger multi-category trust graph can be derived and stored with complete per-account snapshots, while local benchmark runs can print derivation and refresh timings for bigger generated graphs before Qortium launch defaults are finalized.

### 2026-05-16 - api: add trust status change history

Added stored trust-status change history and a read-only API for explorer and admin audit screens. Qortium now records when derived account trust levels or statuses move between snapshot refreshes, removes orphaned change rows during rollback, and lets clients filter recent changes by account, category, previous status, and new status.

### 2026-05-16 - test: add trust policy calibration matrix

Added focused policy calibration tests for the trust network settings that Qortium-derived chains can tune before launch. The new coverage proves that vote multipliers, positive caps, Suspicious caps, Suspicious rater count, and Suspicious confidence requirements each change decisions, capped scores, or effective weight in the expected direction without changing the current default policy.

### 2026-05-16 - docs: update trust network implementation status

Updated the Aura trust-tier design note so it describes the trust network as an implemented Qortium system rather than a staged proposal. The document now separates completed mechanics from remaining pre-launch hardening work, making it clearer that future trust-network work is mainly calibration, observability, and performance testing.

### 2026-05-16 - api: clarify raw and effective trust weights

Clarified the boundary between raw `blocksMinted` history and effective trust-weighted influence. Account and poll API descriptions now label effective vote weight separately from raw audit weight, and the trust-network guide explains that clients should use effective weight fields for governance and weighted rating displays.

### 2026-05-16 - test: add trust network scenario coverage

Added broader trust-network scenario tests that model honest independent branches, isolated farm rings, same-branch positive lift attempts, and coordinated negative ratings. These tests make the intended trust behavior easier to calibrate before launch by proving that raw same-branch evidence remains auditable but cannot by itself create positive trust or Suspicious mint blocking.

### 2026-05-16 - core: require independent positive rating branches

Changed positive trust level decisions so accounts need enough independent trust branches as well as enough capped score before they can become Bronze, Silver, or Gold. Qortium now exposes the positive branch requirement in trust policy and explanation data, keeps same-branch positive rating evidence visible as raw score, and documents that same-branch raters cannot by themselves lift another account into a positive trust tier.

### 2026-05-16 - core: require independent suspicious rating branches

Changed Suspicious trust decisions so negative account-rating evidence must now come from enough independent trust branches as well as enough independent raters. Qortium now tracks the first positive Manager hop out of each Minting group seed as a trust branch, carries that branch through later positive trust, exposes branch counts in trust explanation data, and documents that same-branch negative raters can record evidence but cannot by themselves block another account from minting.

### 2026-05-15 - test: harden trust network policy scenarios

Added regression tests for additional trust-network safety cases before changing the policy further. The new coverage locks that untrusted positive ratings do not create active trust score, low-confidence negative ratings do not make an account Suspicious even when raw negative score is large, and single qualified raters cannot lift Trainer or Player trust through the configured caps by themselves, while two qualified Manager raters can lift Trainer trust once capped support reaches the threshold.

### 2026-05-15 - api: add trust network summary endpoint

Added a read-only trust network summary API that lets clients inspect the stored account trust graph without fetching every snapshot row. The summary reports active Subject status counts, minting seed counts, minting allowance counts, raw `blocksMinted` weight, effective trust-weighted vote influence, snapshot metadata, and per-category status counts so explorers and governance tools can show network health more efficiently while leaving trust scoring, minting, voting, ratings, and transactions unchanged.

### 2026-05-15 - core: clean trust network baseline schema

Folded the trust-network database schema into its final pre-launch Qortium shape so new chains create category-aware account ratings, account-rating query indexes, rate-account transaction categories, and trust snapshot query indexes directly instead of stepping through older development migrations. This keeps trust scoring, minting, voting, rating, and API behavior unchanged while making the baseline schema cleaner for future Qortium-derived chains.

### 2026-05-15 - core: refresh trust snapshots only when inputs change

Changed stored account trust snapshot refreshes so ordinary blocks no longer recompute the full trust graph when ratings and minting seed membership have not changed. Qortium now refreshes snapshots for account-rating changes, active Minting group membership changes, minting-group configuration boundaries, and first-time snapshot population, while keeping poll result freezing, minting checks, vote weights, resource-rating weights, and public trust API behavior unchanged.

### 2026-05-15 - refactor: rename trust graph DTOs

Renamed the remaining preview-named account trust helper data classes now that the old trust-preview endpoint has been removed. Trust rating counts, category summaries, and category impacts now use neutral trust-network names while keeping the same response fields and behavior for trust profile, explanation, derivation, snapshot, voting, minting, and resource-rating code.

### 2026-05-15 - api: remove trust preview endpoint

Removed the old trust-preview endpoint now that Qortium has stable trust profile, explanation, policy, snapshot, and derivation APIs for account trust screens and audit tools. The shared trust rating-count and category DTO helpers remain because the current trust APIs still use them, but preview-only evaluator-impact, mutual-positive, and score-summary response fields were removed to keep the baseline API surface focused before launch.

### 2026-05-15 - api: scale trust snapshot queries

Moved stored trust snapshot filtering, paging, and stored trust-derivation account selection into repository queries so clients can page and filter the trust network without forcing the API to load broad snapshot sets first. This keeps the public trust API behavior and response shapes unchanged while giving larger Qortium-derived communities a better path for account trust browsing and audit screens.

### 2026-05-15 - test: cover account rating removals

Added regression coverage for account-rating removals so rating `0` is proven to remove only the intended active account-rating edge, refresh stored trust snapshots, clear derived Suspicious mint blocking when enough negative evidence is removed, and restore the prior rating and trust result when the removal block is orphaned. This strengthens the trust-network safety model without changing rating transactions, trust scoring, minting, voting, or API behavior.

### 2026-05-15 - docs: add trust network guide

Added a public-facing account trust network guide that explains why Qortium uses on-chain trust ratings, how signed confidence ratings and the Manager, Trainer, Player, and Subject categories work, how the Minting group seeds the graph, how Gold/Silver/Bronze/Unverified/Suspicious status affects minting and vote weight, and which APIs clients should use to display or audit trust state. The existing Aura trust-tier note remains the detailed implementation-history document, while the new guide gives users and chain builders a clearer current-system overview.

### 2026-05-15 - api: add trust policy endpoint

Added a read-only trust policy API that exposes the active chain-configured trust settings clients need to explain account trust results. The endpoint returns the active weighting category, Manager seed-energy flow settings, Suspicious requirements, Gold/Silver/Bronze/Unverified/Suspicious vote multipliers, and each category's thresholds and caps without changing trust scoring, snapshots, ratings, minting, voting, or resource-rating behavior.

### 2026-05-15 - api: add trust profile endpoint

Added a read-only trust profile API that returns one known account's active Subject trust status, vote-weight multiplier, minting trust allowance, minting seed membership, stored snapshot metadata, and per-category trust/rating-count summary in one response. This gives clients a compact way to display the trust network without combining lower-level snapshot, summary, preview, and explanation endpoints, while leaving trust scoring, ratings, minting, voting, and resource-rating behavior unchanged.

### 2026-05-15 - core: index account rating queries

Added focused database indexes for the account-rating trust graph so common inbound, outbound, category-filtered, summary, and paged listing queries have a better scaling path as the graph grows. This does not change account-rating transactions, trust scoring, snapshots, voting, minting, or public API behavior; it prepares the existing trust-network data model for larger communities.

### 2026-05-15 - core: remove manual account trust status

Removed the older manual account trust-status storage and comparison fields now that Qortium uses stored Aura-style Subject snapshots as the active trust source. Account info, poll vote details, resource-rating summaries, and trust previews now show one snapshot-derived trust status instead of comparing manual and derived values, reducing ambiguity for new Qortium-derived chains.

### 2026-05-15 - core: lock Aura trust scoring parity

Added trust-graph regression coverage and documentation that lock Qortium's current Aura matching boundary. Manager energy is budgeted while it flows through four positive Manager-rating hops, but final Manager, Trainer, Player, and Subject category scores continue to use Aura's direct rating impact formula instead of a second outbound budget split. Qortium's capped level decisions and independent-rater Suspicious checks remain deliberate consensus hardening around the Aura-style raw scores.

### 2026-05-15 - api: add trust explanation endpoint

Added a read-only account trust explanation API so clients can show why an account currently maps to Gold, Silver, Bronze, Unverified, or Suspicious. The endpoint combines the stored snapshot status used for active enforcement with configured thresholds, caps, requirement checks, and top rating impacts, and it can optionally recalculate live graph evidence for comparison without changing ratings, snapshots, minting, voting, or resource-rating behavior.

### 2026-05-15 - core: make trust policy chain-configurable

Moved Qortium's trust-network policy values into the blockchain config while keeping the current default behavior unchanged. Derived trust thresholds, per-rating caps, Suspicious requirements, Manager seed-energy flow settings, the active Subject weighting category, and Gold/Silver/Bronze vote multipliers are now chain parameters, so new Qortium-derived chains can tune the trust network without editing Java code.

### 2026-05-15 - core: extract trust policy rules

Moved Qortium's Aura-style trust graph thresholds, per-rating caps, seed-energy constants, active weighting category, Suspicious requirements, and level-to-status mapping into a dedicated trust policy class. This keeps the graph derivation focused on building scores while leaving the consensus-facing policy values in one reviewable place, without changing trust scores, snapshots, vote weights, resource-rating weights, mint eligibility, or API output.

### 2026-05-15 - core: cap suspicious trust rating impact

Added capped Suspicious decision scoring to the Aura-style trust graph so one trusted negative rating can no longer block an account from minting by itself. Qortium still stores and exposes raw negative score and raw evaluator impacts for audit, but derived Suspicious status now requires the signed capped decision score to cross the category's negative threshold with at least two independent medium-confidence negative raters. Accounts with raw negative evidence that does not meet that stricter Suspicious rule now remain Unverified instead of being treated as Suspicious.

### 2026-05-15 - core: cap trust rating level impact

Added per-rating caps to positive Aura-style trust level decisions so one evaluator can no longer assign a positive trust level by itself. Qortium still stores and exposes each category's raw score and raw evaluator impacts, but level and mapped status now use an additional capped level-decision score, with snapshots and APIs returning the cap details for audit. Negative/Suspicious scoring is intentionally unchanged in this step and remains the next trust-network policy area to review.

### 2026-05-14 - core: use Aura manager energy flow

Changed Qortium's derived trust graph to follow the recovered Aura node scorer more closely for Manager trust. Manager energy now starts from the minting group, flows through four positive Manager-rating hops, splits by confidence along the way, and only then scores Manager ratings with the same positive and negative impact formula used by Aura. This replaces the earlier one-hop seed split, keeps Qortium's decentralized minting group as the seed set, documents that the recovered Aura scorer does not implement separate cap constants, and adds tests for four-hop scoring, confidence splitting, negative Manager flagging, snapshots, and API previews.

### 2026-05-14 - core: add trust graph behavior tests

Added adversarial regression tests for the active Aura-style trust graph. The tests confirm that isolated positive farm rings do not gain trust without a minting-seed path, weak negative ratings cannot make a target Suspicious, trusted Player-level negative ratings can block minting through derived Suspicious status, orphaning restores the prior trust snapshot and mint eligibility, and one seed account's Manager energy is split across positive Manager ratings instead of being multiplied.

### 2026-05-14 - api: align trust preview with derived trust

Changed the account trust preview API so its main trust status, evaluator weights, and evaluator impacts use the active stored Aura-style Subject trust snapshot instead of the older manual account trust status. The preview still includes stored/manual trust status and stored-impact fields as audit context, and the derived status fields now mirror the active Subject status used by voting, resource ratings, and mint eligibility.

### 2026-05-14 - core: use derived trust for mint eligibility

Changed mint eligibility to use the stored Aura-style Subject trust snapshot instead of the older manual account trust status. Minting-group membership remains the base permission, missing Subject snapshots are treated as Unverified, and only a derived Suspicious Subject status blocks a minting-group member from minting or being counted through a reward-share. Stored account trust status remains visible as audit context but no longer controls active minting eligibility.

### 2026-05-14 - core: use derived trust for voting weights

Changed active poll vote weights, frozen poll close-time weights, and resource-rating weighted summaries to use the stored Aura-style Subject trust snapshot instead of the older manual account trust status. Stored account trust status remains visible as audit context and still controls the current Suspicious minting block, while the derived Subject snapshot now provides the active Gold, Silver, Bronze, Unverified, or Suspicious multiplier for voting and resource-rating weight. This moves Qortium from previewing the decentralized trust graph to using it for the first governance-weight surfaces, while closed polls still freeze their final result at the closing block.

### 2026-05-14 - api: add derived trust audit fields

Added read-only derived trust audit fields beside the current stored trust fields on account info, open poll vote details, and resource-rating summaries. These fields show how the stored Aura-style Subject snapshot would affect vote or rating weight, while the existing stored trust status remains the active source for minting, poll totals, frozen poll results, and resource-rating weights. This also corrects stored trust snapshot list lookup so the full snapshot can be audited reliably. Together these changes give clients a practical way to compare current behavior with the derived trust model before Qortium decides whether to use derived trust for enforcement.

### 2026-05-14 - core: skip empty poll migration batches

Skipped empty poll migration batches when a repository has no rows to backfill. This keeps fresh or minimal databases from failing during startup migrations while preserving the same poll-name and poll-id backfill behavior whenever there is data to update.

### 2026-05-14 - api: expose account trust snapshots

Exposed the stored Aura-style account trust snapshot through read-only account-rating APIs. The trust derivation list now reads the block-anchored snapshot by default while still allowing a live recalculation for comparison, and a raw snapshot endpoint lets clients inspect the stored per-account, per-category rows directly with filters for account, category, mapped trust status, seed membership, and level. This makes the trust graph easier to audit without changing minting, voting, resource-rating weights, or stored account trust status.

### 2026-05-14 - core: store derived account trust snapshots

Stored the current Aura-style account trust derivation as deterministic repository state after each processed block and restored it when blocks are orphaned. The snapshot records each account's Subject, Player, Trainer, and Manager score, level, mapped trust status, minting-seed membership, inbound rating counts, and snapshot block height, giving Qortium a consensus-ready trust-state foundation without yet changing stored account trust status, minting eligibility, poll voting weight, resource-rating weight, or API enforcement behavior.

### 2026-05-13 - api: add account trust derivation listing

Added a read-only listing API for the Aura-style account trust derivation preview. Clients can now inspect the current derived trust graph across all minting seed members and accounts involved in active account ratings, filter by final derived status, seed membership, or category level, and page through the result without asking for one account at a time. This remains preview-only and does not change stored trust status, minting eligibility, poll voting weight, resource-rating weight, or consensus rules.

### 2026-05-13 - core: add aura-style trust derivation preview

Added category-aware account ratings and a read-only Aura-style trust derivation preview. Account ratings can now be recorded separately for Subject, Player, Trainer, and Manager trust, while the preview uses current minting-group members as the starting seed, splits a seed account's positive Manager influence across its outgoing Manager ratings, and derives manager, trainer, player, and subject scores without changing stored trust status, minting eligibility, poll voting weight, or resource-rating weight. This lets Qortium inspect the graph-based trust model before deciding whether derived trust should affect consensus behavior.

### 2026-05-13 - core: use aura-style account rating confidence

Changed account ratings to use Aura-style signed confidence values instead of the earlier Trusted, Known, and Untrusted labels. Accounts can now record positive or negative confidence from 1 through 4, use 0 to remove an active rating, and the trust preview now shows confidence distributions plus evaluator impact based on each rater's current trust status and effective vote weight, without changing stored trust status, minting eligibility, or governance weight.

### 2026-05-13 - api: clarify poll and rating transaction inputs

Clarified the API documentation for poll voting, poll updates, resource ratings, and account ratings so client builders can see the intended stable poll ID inputs and neutral removal values directly from the transaction builder endpoints. Added focused regression coverage for raw poll vote-removal and poll-update transaction builders, account-rating removal through `UNKNOWN`, and poll option updates that shrink the option list without leaving stale choices behind.

### 2026-05-13 - core: add poll update transactions

Added owner-signed poll update transactions so poll owners can correct poll names, descriptions, options, and end times before voting starts, while polls with active votes can only have an existing future end time extended. Poll updates use stable poll IDs instead of names, remember the previous poll details for clean orphan handling, reject changes after a poll closes, and include translated validation text for invalid poll owners.

### 2026-05-13 - core: make poll IDs the voting key

Changed poll voting so `VOTE_ON_POLL` transactions now reference the stable numeric poll ID instead of the editable poll name. The poll table now uses that ID as its primary key while keeping poll names unique for lookup and display, active vote storage and vote APIs can work directly by ID, and regression tests cover voting, vote removal, schema constraints, JSON output, and orphaning a vote after a poll name changes.

### 2026-05-13 - core: use poll IDs for poll child tables

Moved the internal poll option, active vote, frozen result, and frozen voter-detail tables from poll-name links to numeric poll IDs. Existing poll-name transactions and API routes continue to work, while the stored poll state now uses the stable ID foundation added in the previous change, making poll data closer to the cleaner group-style structure planned for Qortium.

### 2026-05-13 - core: add poll identifiers

Added numeric poll IDs as a stable lookup field alongside existing poll names. Poll list, search, and detail responses now include the assigned ID, create-poll transactions remember the ID after processing and clear it when orphaned, and new ID-based poll detail and vote-result API routes let clients fetch a poll without relying only on the human-readable poll name.

### 2026-05-13 - api: add searchable poll listing

Added a searchable poll listing API so clients can find polls by name, description, owner, open or closed status, end-time presence, and published-time range without fetching every poll and filtering locally. Poll names are now stored with a normalized search key and indexed alongside published and end-time fields, giving poll discovery a scalable path before the later poll ID work.

### 2026-05-13 - core: allow poll vote removal

Allowed poll voters to remove their active vote by submitting a `VOTE_ON_POLL` transaction with option index `0`. Real poll choices now use option indexes 1 through the number of poll options, removed votes are deleted instead of counted, closed polls still reject any vote change or removal, and poll creation now requires at least two separate option entries so comma-packed option strings are rejected.

### 2026-05-13 - core: allow rating removal

Allowed users to remove their own active resource rating by submitting a `RATE_RESOURCE` transaction with rating `0`, matching the existing account-rating behavior where `UNKNOWN` clears an active account relationship. Real resource ratings remain limited to 1 through 10, repeated no-op rating changes are still rejected, and removed ratings no longer count toward resource summaries, averages, or trust-weighted rating totals.

### 2026-05-13 - api: add decentralized account trust preview

Added a read-only account trust preview that summarizes active on-chain `RATE_ACCOUNT` relationships without changing consensus state. Users can now inspect a target account's stored trust status, current vote multiplier, inbound and outbound rating evidence, mutual positive relationships, and simple positive, negative, and net preview scores. This keeps the next trust-network step decentralized and testable while leaving minting eligibility, poll vote weight, resource-rating weight, and stored account trust status unchanged.

### 2026-05-13 - core: add account rating transactions

Added the first native account-to-account trust graph transaction for Qortium. Accounts can now record directed Trusted, Known, or Untrusted relationships with other known public-key accounts, clear their own active relationship back to Unknown, and query active relationship summaries without changing minting permission or vote weight yet. This creates deterministic on-chain graph evidence for later trust-tier derivation while keeping the current Gold, Silver, Bronze, Unverified, and Suspicious account status rules unchanged.

### 2026-05-13 - core: add resource rating transactions

Replaced poll-based app ratings with a standalone resource rating transaction for the new Qortium baseline. Accounts can now rate existing public QDN resources from 1 to 10, update their own rating without creating duplicate active votes, and expose summaries that include unweighted totals plus raw `blocksMinted` and trust-tier weighted averages. This keeps general polls separate from resource ratings and gives derived chains a cleaner foundation for app, website, document, and other public QDN reputation features.

### 2026-05-13 - core: freeze closed poll results

Stored a close-time snapshot for polls with an end time so their final vote counts, trust-weighted totals, raw `blocksMinted` totals, and per-voter audit weights stop changing after the closing block. Poll and app-rating APIs now use the frozen snapshot for closed polls, while open polls still show live trust-weighted results, and orphaning the closing block removes the snapshot so chain reorgs can recalculate it correctly.

### 2026-05-13 - i18n: translate remaining validation messages

Translated the remaining validation messages that were still written in English inside non-English language files. This keeps user-facing transaction error text more consistent across supported languages without changing validation behavior or consensus rules.

### 2026-05-13 - core: add poll end times

Added optional end times for polls so new polls can close at a defined timestamp while older and open-ended polls keep their existing behavior. Poll creation now stores the close time on chain, poll and app-rating APIs expose it, and vote transactions are rejected once the containing block reaches the poll's end time, including attempts to change an existing vote. This only stops further voting; freezing the final trust-weighted results remains the next planned step.

### 2026-05-13 - api: expose trust-tier vote audit fields

Added read-only trust-tier audit fields to account, poll-vote, and app-rating responses so users can see how raw `blocksMinted` becomes effective voting weight. Existing `totalWeight` and `voteWeight` fields continue to report trust-weighted values, while new raw totals and per-option raw weights show the original `blocksMinted` totals, and full poll-vote responses now include each voter's trust status, multiplier, raw weight, and effective weight for easier review.

### 2026-05-13 - core: add account trust-tier vote weights

Added the first account trust-tier foundation for Qortium minting and governance, along with the Aura trust-tier planning note that records the local BrightID reference repos and the practical difference between BrightID, Bitu, and Aura for this design. Accounts now have a stored trust status that defaults to Unverified, Suspicious accounts are blocked from minting even if they remain in the minting group, and poll vote weight now uses the account's current trust-tier multiplier instead of raw `blocksMinted` alone. The planning note also records the repository-only first slice, the need for deterministic accepted trust-status updates instead of live external lookups, and the later idea of poll end times that can lock vote weights when a poll closes.

### 2026-05-11 - qdn: add service capability registry

Moved QDN app-library rating service policy into a dedicated capability registry instead of keeping accepted services hidden inside the ratings API. App, website, plugin, extension, and game ratings are now handled through the same registry-backed path, unsupported service filters fail clearly, and tests cover the registry rules and app-rating API filtering.

### 2026-05-11 - core: harden QDN update authority

Made QDN auto-update authority stricter and more operator-visible. Approved update manifests must now pin the exact QDN binary transaction, mutable name/identifier fallback lookup is rejected, and `/admin/update` reports manifest approval metadata, pinned binary metadata, active development-group details, and the configured auto-update mode. Operators can choose `OFF`, `CHECK_ONLY`, `NOTIFY`, or `INSTALL`, with legacy `autoUpdateEnabled` settings still mapped for compatibility.

### 2026-05-11 - crosschain: extract ACCT registry

Separated ACCT code-hash, ACCT name, filtered ACCT map, and ACCT trade-bot lookup into a dedicated registry while keeping trade-presence and crosschain validation just as strict as before. Foreign-chain registration now stays focused on chain/network lookup, inactive ACCT versions remain unregistered, and new tests lock down the allowed ACCT mappings before later ACCT work continues.

### 2026-05-11 - gui: add native tray abstraction

Reworked system tray handling behind a safe node-tray abstraction with Linux StatusNotifierItem support, AWT fallback, and no-op behavior when the desktop tray is unavailable or tests run headless. Core notification paths no longer depend directly on AWT tray types, GUI tests now cover headless tray safety and factory fallback behavior, and settings metadata is marked internal so settings loading stays stable under MOXy.

### 2026-05-11 - api: add group search endpoint

Added a group search API backed by repository and HSQLDB search support. Clients can now search group names and descriptions, page through results, reverse sort order, and filter by all, open, or closed groups while receiving the same member count and owner primary-name enrichment as the existing group list APIs.

### 2026-05-11 - crosschain: persist Bitcoiny Electrum server settings

Added persistent per-coin Electrum server settings for BTC-like chains. Runtime add/remove server API calls now update the active settings file before changing the live ElectrumX provider, generated server lists remain the default source, users can add custom servers, disable built-in servers, or replace defaults for a specific coin/network, and tests cover settings validation, server-list merging, and persisted add/remove behavior.

### 2026-05-11 - api: add guarded settings save endpoint

Added a restricted settings update path that can merge allowlisted changes into the active settings file, validate the result, and save it atomically. The new API rejects unknown, disallowed, or wrongly typed setting changes, reports which saved settings need a restart to fully take effect, and keeps broad settings persistence separate from later Electrum-specific server configuration work.

### 2026-05-11 - crosschain: harden foreign-foreign trade validation

Added shared foreign/foreign HTLC amount validation so maker create checks positive amounts, chain minimums, and P2SH-fee overflow consistently through direct and public API paths. Added filter helper coverage, reserved-state restart recovery coverage, and funding-amount assertions for both offered/requested HTLC funding paths.

### 2026-05-11 - crosschain: add foreign-foreign pair filters

Added exact offered/requested blockchain filters for foreign/foreign trade discovery. APIs and websockets can now distinguish directional pairs such as BTC-for-LTC from LTC-for-BTC while keeping the existing broad blockchain filter that matches either side of a foreign/foreign trade. Trade-bot state listing uses the same matching rules, the public tradebot response path now allows the maker and taker entries needed for a same-node foreign/foreign lifecycle, and tests cover broad, one-sided, exact, swapped, and local-asset-filtered offer results.

### 2026-05-11 - crosschain: guard foreign-foreign chain support

Added an explicit per-chain capability for BTC-like foreign/foreign trades so newly registered Bitcoiny chains are not automatically available for public foreign/foreign offers before their HTLC behavior is validated. Bitcoin and Litecoin are currently opted in because the deterministic foreign/foreign lifecycle and recovery coverage uses that pair, while other BTC-like chains now fail the existing invalid-criteria path until they are deliberately enabled.

### 2026-05-11 - crosschain: test foreign-foreign restart recovery

Added deterministic restart-style recovery coverage for BTC-like foreign/foreign trades. The new tests close and reopen repository scopes around persisted maker and taker trade-bot states, then verify that funding, HTLC declarations, maker redeem/secret reveal, taker redeem, and both refund paths continue without duplicate foreign-chain spends after the simulated restart boundary.

### 2026-05-11 - crosschain: test foreign-foreign public lifecycle

Added deterministic end-to-end coverage for the public foreign/foreign trade-bot path. The new test creates a BTC/LTC-style offer through the API, deploys the coordination AT, reserves it through the API, and then drives the mocked maker and taker HTLC lifecycle through funding, declarations, maker redeem, secret reveal, taker redeem, and final completion. The foreign/foreign design note and API schema wording now match the enabled single-fill public API surface.

### 2026-05-11 - crosschain: enable foreign-foreign tradebot API

Registered the foreign/foreign ACCT and trade-bot path so single-fill BTC-like foreign/foreign offers can be created and reserved through the public trade-bot API. Maker create now builds the unsigned coordination AT deployment without local-asset funding, taker respond now submits the reservation message from the generated trade key, and offer discovery can show foreign/foreign offers under either participating blockchain while keeping them out of local-asset filters and price estimates. Tests cover registry lookup, dispatcher routing, API create/respond validation, and offer filtering.

### 2026-05-10 - crosschain: submit foreign-foreign taker reservations from tradebot

Changed the internal foreign/foreign taker reservation path so the trade-bot submits the reservation MESSAGE using its generated taker trade key instead of returning an unsigned transaction for an external signer. Taker trade-bot state is now persisted only after the reservation message is accepted, matching the later autonomous AT messages that must use the same generated key. Tests cover successful reservation submission, rejected-message cleanup, and unchanged invalid-criteria handling while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign taker refund path

Added the taker-side failure-path handling for future foreign/foreign swaps. If the taker has funded and declared the requested-chain HTLC but the maker never redeems it or reveals the secret, the coordination AT now times out of trading as refunded, and the foreign/foreign trade-bot waits for the taker refund locktime before submitting or recognizing the requested-chain refund and marking the taker entry refunded. Deterministic tests cover AT timeout cleanup, waiting before refund, median-locktime safety, expired refund submission, refund-in-progress handling, and preferring a revealed secret over refund while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign maker refund path

Added the first internal failure-path handling for future foreign/foreign swaps. If the maker has funded and declared the offered-chain HTLC but the taker never declares a requested-chain HTLC, the foreign/foreign trade-bot now waits for the maker refund locktime, submits or recognizes the offered-chain refund, cancels the coordination AT, and only then marks the maker entry refunded. Deterministic tests cover waiting before refund, submitting an expired refund, and treating refund-in-progress as complete while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign taker offered-chain redeem

Added the internal taker completion path for future foreign/foreign swaps. After the maker reveals the swap secret, the foreign/foreign trade-bot can now recover the secret from either the Qortium coordination AT or the requested-chain HTLC redeem transaction, validate it against the committed hash, redeem the maker offered-chain HTLC, treat in-progress or already-redeemed offered-chain spends as complete, and finish the taker entry. Deterministic tests cover Qortium secret recovery, requested-chain secret recovery, invalid secret rejection, offered-chain redeem broadcast, redeem-in-progress idempotency, and waiting when no secret is available while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign maker redeem secret reveal

Added the internal maker completion path for future foreign/foreign swaps. After the taker has declared a funded requested-chain HTLC, the foreign/foreign trade-bot can now verify the requested-chain HTLC, redeem it with the maker secret, wait while redeem is in progress, reveal the secret to the coordination AT only after confirmed requested-chain redeem, and finish the maker entry once the AT records the redeem. Deterministic tests cover waiting for the taker HTLC, maker redeem broadcast, redeem-in-progress idempotency, delayed secret reveal, confirmed secret reveal, maker completion, and unsafe taker locktime handling while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign taker HTLC funding

Added the internal taker-side progress path for future foreign/foreign swaps. After the maker has declared a funded offered-chain HTLC, the foreign/foreign trade-bot can now verify the maker HTLC, derive a safety-margined taker locktime, fund the requested-chain HTLC, avoid rebroadcasting while funding is already in progress, and declare the taker locktime to the coordination AT. Deterministic tests cover waiting for the maker HTLC, requested-chain funding, funding-in-progress idempotency, funded HTLC declaration, and unsafe taker locktime handling while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign maker HTLC funding

Added the internal maker-side progress path for future foreign/foreign swaps. The foreign/foreign trade-bot can now advance a maker entry after AT confirmation, wait for a taker reservation, derive and fund the maker offered-chain HTLC, declare the maker locktime to the coordination AT, cancel stale or unsafe reservations, and keep active entries protected from deletion. Deterministic tests cover AT confirmation, undeployed expiry, funding, funding-in-progress idempotency, funded HTLC declaration, stale cancellation, unsafe locktime cancellation, and delete rules while the public API route remains disabled.

### 2026-05-10 - crosschain: add foreign-foreign tradebot create groundwork

Added the internal foreign/foreign trade-bot create and reserve groundwork while keeping the public API route disabled. The direct `BitcoinyForeignForeignTradeBot` path can now build unsigned maker DEPLOY_AT transactions and taker reservation MESSAGE transactions, validate supported BTC-like chain pairs, wallet keys, P2PKH receiving addresses, positive amounts, and minimum timeout, and persist offered/requested foreign-chain trade-bot state for later HTLC-driving work. New deterministic tests cover valid maker/taker state, repository round-trips, invalid criteria, and continued public-route rejection.

### 2026-05-10 - crosschain: harden foreign HTLC secret recovery

Updated BTC-like HTLC secret recovery to use the current decoded transaction provider path instead of the older raw-transaction address scan, only accepting confirmed redeem transactions that spend the expected P2SH script and reveal a 32-byte secret. Added deterministic tests for valid redeem secrets, refunds, wrong scripts, malformed scripts, unconfirmed redeems, and trade-bot secret resolver hooks. This prepares the foreign/foreign trade-bot to recover safely if a secret is revealed on a foreign chain before it is posted back to Qortium.

### 2026-05-10 - crosschain: persist foreign-foreign trade-bot state

Added the trade-bot persistence groundwork needed for future foreign/foreign swaps. Trade-bot state can now store separate offered and requested foreign-chain blockchains, public keys, wallet keys, amounts, locktimes, and receiving account info, JSON backup/import preserves those fields, and the shared Bitcoiny HTLC helper can build scripts from explicit refund/redeem roles. Foreign/foreign trade creation remains disabled until the trade-bot flow is implemented.

### 2026-05-10 - crosschain: implement inactive foreign-foreign ACCT state machine

Implemented the local coordination bytecode for inactive `BitcoinyForeignForeignACCTv1` offers, including reservation, maker/taker HTLC declarations, timeout-margin checks, secret reveal, cancellation, local-payment refund protection, trade data extraction, and deterministic tests. The new ACCT remains unregistered and unavailable through user-facing trade creation until the trade-bot/API wiring is implemented.

### 2026-05-10 - crosschain: add inactive foreign-foreign trade foundation

Prepared the API/data shape for future BTC-like foreign/foreign swaps by adding a `SELL_FOREIGN_FOR_FOREIGN` direction, dual offered/requested foreign-chain fields, and an inactive `BitcoinyForeignForeignACCTv1`/trade-bot skeleton. The new direction is recognized but deliberately rejected by user-facing trade creation until the real single-fill protocol is implemented.

### 2026-05-10 - crosschain: prepare foreign-foreign trade groundwork

Prepared for future BTC-like foreign/foreign atomic swaps without enabling a new trade type yet. Added a design note for Qortium-coordinated foreign/foreign trades, extracted shared Bitcoiny HTLC trade-bot support for script derivation, funded amount checks, status handling, funding, redeem, refund, and timeout safety, and kept the existing reverse `BitcoinyACCTv5` behavior wired through that shared helper.

### 2026-05-10 - crosschain: keep reverse split-fill ACCT v6 internal

Kept the unfinished `BitcoinyACCTv6` reverse split-fill ACCT as an internal work-in-progress instead of a user-facing protocol. The v6 bytecode and deterministic tests remain available for development, but v6 is no longer registered for public ACCT name or code-hash lookup, so normal APIs continue to expose the completed v4/v5 trade flows until v6 has matching trade-bot and API support.

### 2026-05-10 - test: stabilize split-fill ACCT v4 cancellation tests

Stabilized the deterministic `BitcoinyACCTv4` split-fill tests by using repository-sequenced transaction timestamps instead of wall-clock timestamps and by giving the cancellation-wait scenario enough test-chain time before the active fill expires. This keeps the test focused on the intended behavior: a cancelled split-fill offer should remain cancelled while active fills wait for refund, then finish cleanly after the refund window passes.

### 2026-05-10 - crosschain: add reverse split-fill ACCT foundation

Added `BitcoinyACCTv6` as the first reverse split-fill ACCT foundation, where one maker foreign-coin offer can be reserved in separate fill slots and each fill moves through taker reservation, maker foreign-lock declaration, taker local-asset lock, maker redeem, refund, or cancellation independently. The new parser is registered for recognized v6 ATs while the active trade-bot flow remains on v5 until the API and bot paths are wired in a later step. Deploy AT validation and repository storage limits now allow the larger ACCT bytecode/state sizes already needed by recent ACCT versions, and deterministic v5/v6 tests cover the deployed reverse flows without relying on live foreign-chain services.

### 2026-05-10 - test: expand reverse ACCT trade-bot coverage

Added deterministic `BitcoinyACCTv5` trade-bot tests for the foreign-first reverse trade flow. The tests now mock foreign-chain HTLC status and transaction broadcasts so the default suite can cover maker funding and foreign-lock declaration, stale reservation cancellation, unsafe locktime cancellation, taker local-lock transaction building, maker local-asset redemption and secret reveal, taker foreign HTLC redemption, and maker foreign HTLC refund handling without depending on live Electrum servers.

### 2026-05-09 - crosschain: make reverse ACCT trades foreign-first

Redesigned `BitcoinyACCTv5` reverse trades so the maker uses a maker-owned secret and funds a taker-specific foreign HTLC before the taker locks any local-chain asset. Reverse takers now reserve an offer with a zero-payment message, wait for the maker's funded foreign HTLC declaration, then use the new `/crosschain/tradebot/locklocal` API step to build the unsigned local asset lock transaction; the maker can only claim the local asset by revealing the secret on Qortium, which lets the taker redeem the foreign HTLC. The old local API balance-reservation safeguard was removed because public offers no longer require taker funds to be locked before the maker proves foreign liquidity, and the reverse trade flow now enforces a 30-minute foreign locktime safety margin, expires stale reservations, and lets the maker trade address cancel before local assets are locked. The reverse trade design docs and deterministic v5 tests cover the new reservation, foreign-lock, local-lock, redeem, refund, cancel, and premature-lock refund behavior.

### 2026-05-09 - crosschain: add reverse ACCT trades

Added the first reverse cross-chain trade implementation with `BitcoinyACCTv5`, where the maker offers BTC-like foreign funds and the taker escrows a selected local-chain asset into the AT. Trade creation can now request `SELL_FOREIGN` offers, the local API checks the maker's foreign wallet balance against existing open reverse offers for the same wallet key and rejects unverifiable wallet balances, the response API builds unsigned local escrow message transactions for takers to sign, the maker trade bot funds the foreign HTLC after the local escrow locks, and deterministic tests cover v5 trade data, lock/redeem/refund/cancel behavior, registry wiring, API-facing bot routing, reverse HTLC key-role ordering, and local reservation math.

### 2026-05-09 - crosschain: document reverse ACCT trade design

Added a reverse cross-chain trade design note for future `SELL_FOREIGN` ACCT flows where the maker offers foreign-chain funds and the taker escrows a chosen local-chain asset into an AT. The AT asset tests now include a deterministic feasibility check proving that a later local-asset payment can be detected by AT bytecode, bound to the payment sender, and refunded to that same sender, which confirms the core primitive needed before implementing the next ACCT version.

### 2026-05-09 - crosschain: expose ACCT trade direction

Added an explicit ACCT trade direction field so current offers and trades report that they are `SELL_LOCAL`, meaning the maker escrows a local-chain asset in the AT and the taker pays foreign-chain funds through the HTLC flow. This prepares the API and trade model for future reverse trades without changing current trade behavior.

### 2026-05-09 - refactor: rename ACCT trade roles to maker and taker

Renamed the crosschain ACCT trade-bot role terminology from Alice/Bob to maker/taker, including persisted trade-bot state names, HTLC API descriptions, comments, logs, and local helper names. The state numeric values are unchanged, keeping current behavior intact while making split-fill and future reverse-trade flows easier to reason about.

### 2026-05-09 - test: expand split-fill ACCT coverage

Expanded deterministic ACCT v4 coverage for split-fill offers by testing unfilled offer cancellation, active fill refund back into an offer, cancellation that waits for active fills to refund, and maker-side pending fill cleanup. The trade-bot now exposes a small package-level helper for stale pending fill state transitions so the behavior can be tested without relying on live foreign-chain calls.

### 2026-05-08 - crosschain: add split-fill ACCT offers

Added a new Bitcoiny ACCT v4 and trade-bot flow that lets one local-asset offer be filled in separate slots instead of forcing a single buyer to take the whole amount. Trade creation can now set minimum and maximum local fill amounts, response calls can request a specific fill size, offer summaries expose total, remaining, active, completed, and slot counts, and maker-side fill records are saved and backed up so active split fills can be tracked across restarts. BTC-like chains now create v4 offers by default while existing v3 and Pirate ACCT parsers remain available for recognized code hashes.

### 2026-05-08 - crosschain: support local asset ACCT trades

Updated the crosschain ACCT and trade-bot flow so offers can trade any spendable local-chain asset, not only the native asset. Trade creation, offer/trade summaries, price and websocket filters, trade-bot import/export data, AT payout bytecode, and repository storage now carry a `localAssetId` and `localAmount`; fresh Qortium chains use the new schema directly without keeping old Qortal trade-bot migration paths.

### 2026-05-08 - crosschain: add transparent Zcash Bitcoiny support

Added Zcash as a registered transparent-only Bitcoiny crosschain coin with ZEC mainnet chain identity, SLIP-44 wallet metadata, two-byte `t1`/`t3` address prefixes, SSL Electrum server metadata, and deterministic transaction-builder coverage. ZEC spends and HTLC redeem/refund transactions use ZIP225/v5 transparent serialization while shielded, unified, Sapling, and Orchard wallet flows remain outside the generic BTC-like path.

### 2026-05-08 - crosschain: add Bitcoin Cash testnet4 support

Added Bitcoin Cash TEST4 as a supported BCH network using BCHN testnet4 parameters, `bchtest:` CashAddr metadata, and generated Electrum server metadata from the 1209k `tbch4` list. BCH mainnet remains the default when no network override is configured.

### 2026-05-08 - crosschain: add Bitcoin testnet4 support

Added Bitcoin TEST4 as a supported BTC network using the BIP94 testnet4 genesis parameters, refreshed Electrum server metadata from the 1209k `tbtc4` list, and moved the default test settings from BTC TEST3 to BTC TEST4 while keeping TEST3 available for legacy fixtures. The Electrum server refresh tool can now restrict a refresh to selected networks, making it possible to update BTC TEST4 without rewriting existing BTC mainnet or TEST3 server entries.

### 2026-05-08 - crosschain: add Bitcoin Cash Bitcoiny support

Added Bitcoin Cash as a registered Bitcoiny crosschain coin with BCH wallet metadata, CashAddr address support, a fork-specific BIP122 trade reference, refreshed SSL Electrum servers, and common wallet/HTLC/ACCT coverage. Because BCH shares Bitcoin's genesis and uses fork-ID transaction signatures, the generic runtime now has a BCH signing path that keeps BCH trades distinct from BTC trades while filtering out CashToken-prefixed outputs so token UTXOs are not accidentally spent as plain BCH.

### 2026-05-07 - crosschain: add VerusCoin Bitcoiny support

Added VerusCoin as a registered transparent Bitcoiny crosschain coin using the shared chain-spec model, including VRSC wallet metadata, address headers, SSL Electrum server refresh metadata, common wallet/HTLC/ACCT coverage, and chain-spec documentation. Because VRSC shares KMD's genesis block, the generic Bitcoiny ACCT uses a Verus checkpoint-based BIP122 chain reference so VRSC trades cannot collide with KMD, while VerusID, PBaaS, reserve/multicurrency transactions, and shielded wallet behavior remain outside the generic BTC-like path.

### 2026-05-07 - crosschain: add Verge Bitcoiny support

Added Verge as a registered BTC-like crosschain coin using the shared Bitcoiny chain-spec model, including mainnet chain identity, SLIP-44 wallet metadata, XVG address headers, SSL Electrum server refresh metadata, common wallet/HTLC/ACCT test coverage, and chain-spec documentation. Because XVG uses six decimal places and includes a transaction timestamp field in ordinary transparent transactions, the shared Bitcoiny runtime now has a timestamped legacy transaction builder/parser for XVG spends and HTLC redeem/refund transactions while leaving Verge stealth, messaging, and Tor/I2P routing features outside generic BTC-like support.

### 2026-05-07 - crosschain: add Peercoin Bitcoiny support

Added Peercoin as a registered BTC-like crosschain coin using the shared Bitcoiny chain-spec model, including mainnet chain identity, SLIP-44 wallet metadata, PPC address headers, SSL Electrum server refresh metadata, common wallet/HTLC/ACCT test coverage, and chain-spec documentation. Because PPC uses six decimal places and Peercoin's current transaction serialization, the shared Bitcoiny runtime now carries per-chain decimal metadata and builds PPC spend and HTLC transactions as version 3 while still being able to parse older pre-version-3 Peercoin transactions that include a transaction timestamp field.

### 2026-05-07 - crosschain: add LBRY Credits Bitcoiny support

Added LBRY Credits as a registered BTC-like crosschain coin using the shared Bitcoiny chain-spec model, including mainnet chain identity, SLIP-44 wallet metadata, LBC address headers, Electrum server refresh metadata, common wallet/HTLC/ACCT test coverage, and chain-spec documentation. This enables ordinary transparent LBC trade and wallet support while deliberately leaving LBRY claim, publish, update, and content-discovery features outside the generic BTC-like path; detected claim outputs are filtered out of normal wallet spend selection so they are not accidentally spent as plain LBC.

### 2026-05-07 - crosschain: add Komodo Bitcoiny support

Added Komodo as a registered transparent Bitcoiny crosschain coin with mainnet chain identity, SLIP-44 metadata, BIP122 routing, KMD address headers, Electrum server refresh metadata, and common registry coverage. Because KMD uses Sapling-era transaction rules, the generic Bitcoiny runtime now has a signed raw transaction wrapper and a Sapling-transparent signing path for KMD sends and HTLC redeem/refund transactions, while shielded KMD wallet behavior remains out of scope.

### 2026-05-07 - docs: document Zcash-family native wallet requirements

Documented why HUSH, Zcash, and other Sapling-family chains should remain planned rather than active until their Rust JNI wallet libraries, QDN wallet packages, Sapling parameter files, lightwalletd servers, wallet behavior, parser behavior, and live verification path are reproducible. Also clarified that KMD should use the generic BTC-like Bitcoiny path if the intended support is transparent Electrum-compatible KMD, and only use the Zcash-family path if native Sapling wallet support is actually required.

### 2026-05-07 - crosschain: add generic Zcash-family support

Moved Pirate Chain wallet, lightwalletd, QDN wallet-library loading, and raw Zcash-style transaction parsing onto shared Zcash-family foundations, leaving the existing Pirate classes as thin compatibility wrappers. This avoids copying the Pirate-specific wallet/controller/light-client code when later adding HUSH, Zcash, or other Sapling-family chains, while keeping Pirate Chain as the only active Zcash-family runtime for now and documenting the remaining transparent-parser boundary.

### 2026-05-07 - crosschain: add Firo Bitcoiny support

Added Firo as a registered BTC-like crosschain coin using the shared Bitcoiny chain-spec model, including mainnet chain identity, SLIP-44 wallet metadata, transparent address headers, exact PoW limit parameters, SSL-first Electrum server seeds, common wallet/HTLC/ACCT test coverage, and chain-spec documentation. This enables ordinary transparent FIRO trade and wallet support while deliberately leaving Spark, Lelantus, Zerocoin, and exchange-address flows outside the generic BTC-like path.

### 2026-05-07 - crosschain: add Namecoin Bitcoiny support

Added Namecoin as a registered BTC-like crosschain coin using the shared Bitcoiny chain-spec model, including verified mainnet parameters, BIP122 chain identity, SLIP-44 wallet metadata, SSL-first Electrum server refresh support, common wallet/HTLC/ACCT test coverage, and chain-spec documentation. This adds ordinary NMC trade and wallet support while deliberately leaving Namecoin name registration/update features for a later pass; detected Namecoin name outputs are filtered out of normal wallet spend selection so name UTXOs are not accidentally spent as plain NMC.

### 2026-05-07 - crosschain: add Bitcoiny chain spec guardrails

Changed shared Bitcoiny trade ATs to store the active network's BIP122 chain reference instead of a Qortium-assigned numeric foreign-chain id, while keeping SLIP-44 coin types as wallet metadata for coins that have them. The chain-spec docs now list the registered mainnet BIP122 ids, planned SLIP-44 wallet metadata for Namecoin, Firo, and Komodo, a compatibility precheck, and a reusable coin-spec checklist for future BTC-like chain additions. The dependency provenance docs now mark altcoinj/libdohj as retired and document the remaining upstream bitcoinj signing boundary. The Bitcoiny spec tests now include a compact manifest check for each registered BTC-like chain's SLIP-44 metadata, BIP122 chain id, supported networks, mainnet genesis hash, address headers, and BIP32 headers so accidental identity changes or incomplete chain registration are caught before more coins are added. The broader crosschain tests also fixed a raw transaction parser edge case for valid empty input scripts and made the shared wallet balance fixture derive its expected balance from the mock provider instead of assuming only one funded wallet address.

### 2026-05-07 - crosschain: add internal Bitcoiny transaction model

Added a Qortium-owned Bitcoiny transaction value object that serializes legacy Bitcoin-like inputs, outputs, locktime, variable-length fields, and transaction IDs deterministically. The new tests round-trip parser fixtures through this write-side model, giving the project a covered transaction serialization layer before attempting to replace bitcoinj's remaining signing boundary.

### 2026-05-07 - crosschain: internalize Bitcoiny spend output lookup

Moved Bitcoiny spend preparation onto Qortium's deterministic key scanner for locating spendable outputs before bitcoinj signs the transaction. The remaining bitcoinj spend boundary now receives a precomputed UTXO list instead of driving wallet/keychain address discovery itself, and the old bitcoinj-specific key scanning helpers were removed while preserving existing single-recipient and multi-recipient spend behavior.

### 2026-05-07 - crosschain: remove legacy Bitcoiny wallet repair

Removed the old Bitcoiny wallet repair endpoint and its pre-2024 key-scanning path, which was only relevant to historical wallets from the inherited chain and depended on a bitcoinj UTXO provider. New Qortium baseline chains keep the normal deterministic wallet balance, address, and spend paths while dropping this legacy repair surface as part of the ongoing bitcoinj dependency reduction.

### 2026-05-07 - crosschain: internalize HTLC scriptSig building

Moved HTLC refund and redeem scriptSig construction onto Qortium-owned push-data serialization instead of bitcoinj ScriptBuilder and ScriptChunk helpers. HTLC transaction signing still uses bitcoinj at the transaction boundary, but the actual secret, signature, public-key, and redeem-script stack encoding is now shared through BitcoinyScript and covered by deterministic tests.

### 2026-05-07 - crosschain: internalize HTLC scriptSig parsing

Moved HTLC secret discovery onto Qortium-owned raw transaction and scriptSig push parsing for both Bitcoin-like and PirateChain HTLCs, using the generic Bitcoiny raw parser for Bitcoin-like transactions and the Pirate decoder for Zcash-style Pirate transactions. The shared Bitcoiny script helper now extracts push-data chunks directly, so HTLC read-only secret/status paths no longer need bitcoinj transaction or script parsing, while HTLC transaction signing remains on bitcoinj until the dedicated transaction builder is replaced.

### 2026-05-07 - crosschain: internalize Bitcoiny raw transaction parsing

Added a Qortium-owned raw transaction parser for Bitcoin-like transaction inputs, outputs, lock time, legacy encoding, and segwit witness skipping. Bitcoiny output resolution now reads raw transaction output scripts and values through this parser instead of constructing a bitcoinj `Transaction`, moving another read-only crosschain path off bitcoinj while keeping spend construction and signing on bitcoinj for the later transaction-builder replacement.

### 2026-05-06 - crosschain: internalize Bitcoiny wallet derivation

Added Qortium-owned BIP32 extended-key parsing and public child-key derivation for Bitcoin-like wallets, including Base58Check validation, secp256k1 public derivation, and deterministic P2PKH scan address generation. Wallet balance scans, transaction history scans, address-info lookups, unused receive-address selection, and spending-candidate previews now use the internal derivation path instead of bitcoinj Wallet/keychain APIs, while actual spend construction and signing remain on bitcoinj until the transaction-builder replacement is ready.

### 2026-05-06 - crosschain: add Bitcoiny address scripts

Added internal Bitcoiny address and script helpers for Base58Check addresses, segwit address decoding, and standard P2PKH/P2SH/witness output scripts. Wallet scanning, HTLC status checks, Litecoin P2SH normalization, crosschain API validation, and related tests now use those Qortium helpers for address hashes and scriptPubKeys instead of asking bitcoinj to build them, while transaction signing remains on bitcoinj for a later replacement step.

### 2026-05-06 - crosschain: remove altcoinj and internalize outputs

Removed the remaining altcoinj/libdohj dependency by moving PirateChain mainnet onto Qortium's shared static network parameter model and replacing the old libdohj parity tests for Litecoin, Dogecoin, DigiByte, and Ravencoin with deterministic static-parameter checks. Bitcoiny unspent-output and transaction-output lookups now return Qortium value objects instead of bitcoinj `TransactionOutput` objects, so HTLC redeem/refund code accepts resolved `UnspentOutput` data and only converts back to bitcoinj structures internally while signing.

### 2026-05-06 - crosschain: migrate Bitcoin to static params

Moved Bitcoin mainnet, testnet3, and regtest away from bitcoinj's network parameter classes and onto the shared `StaticBitcoinyParams` model, including Bitcoin's genesis transaction, network headers, DNS seeds, BIP32 headers, segwit address prefixes, regtest settings, and deterministic parity tests against the previous params. This keeps BTC on the same reusable parameter path as the other Bitcoiny coins while preserving the existing `MAIN`, `TEST3`, and `REGTEST` network choices.

### 2026-05-06 - crosschain: migrate Litecoin to static params

Moved Litecoin mainnet, testnet4, and regtest away from inherited libdohj parameter classes and onto the shared `StaticBitcoinyParams` model, including Litecoin's custom genesis transaction, scrypt chain hashes, network headers, DNS seeds, monetary settings, and deterministic tests for the static params. The Litecoin public test network is now named `TEST4` to match the genesis hash and Electrum servers already used by Qortium, and the old Litecoin P2SH address normalizer now uses shared static params instead of a libdohj subclass. Unsupported Dogecoin, DigiByte, Ravencoin, and Dash testnet/regtest choices are no longer advertised until those networks have real params and usable servers.

### 2026-05-06 - crosschain: migrate Dogecoin to static params

Moved Dogecoin mainnet and testnet away from the inherited libdohj parameter classes and onto the shared `StaticBitcoinyParams` model, including Dogecoin's custom genesis transaction, no-fixed-cap money setting, network headers, DNS seeds, and parity tests against the previous params. This also corrects the registered Dogecoin testnet genesis hash so the DOGE testnet spec points at Dogecoin's actual testnet instead of the inherited Litecoin testnet value, and tightens the shared static genesis handling so non-double-SHA chains like Dash and Ravencoin can expose their configured chain hashes consistently in tests.

### 2026-05-06 - crosschain: migrate DigiByte to static params

Moved DigiByte mainnet away from the inherited libdohj parameter class and onto the shared `StaticBitcoinyParams` model, reusing the custom genesis transaction/header support introduced for Ravencoin and adding parity tests against the previous DigiByte params. This continues reducing production reliance on altcoinj/libdohj-specific params classes while keeping runtime wallet, HTLC, and ACCT behavior covered by the shared Bitcoiny tests.

### 2026-05-06 - crosschain: migrate Ravencoin to static params

Moved Ravencoin mainnet away from the inherited libdohj parameter class and onto the shared `StaticBitcoinyParams` model, including custom genesis-header support, interval and monetary parameter hooks, and parity tests against the previous Ravencoin params. This is the first existing BTC-like coin migrated to the shared parameter model and establishes the safer pattern for moving the remaining coins away from altcoinj/libdohj-specific params classes.

### 2026-05-06 - crosschain: add Dash Bitcoiny support

Added Dash as the first new reusable BTC-like chain after the Bitcoiny registry cleanup, including shared static network parameters, registry/spec metadata, verified SSL Electrum seeds, shared deterministic wallet/HTLC/ACCT test coverage, and documentation for selecting the Dash network. The Electrum refresh tool now also preserves existing generated server source and response-time metadata when refreshing a single coin, preventing unrelated server-list churn.

### 2026-05-06 - crosschain: remove supported-blockchain facade

Removed the temporary `SupportedBlockchain` enum facade and moved the remaining wallet settings, PirateChain ACCT, PirateChain trade-bot, and test/helper lookups onto `ForeignBlockchainRegistry` entries. The registry now also owns ACCT-to-trade-bot routing, so new registered crosschain families can add runtime, ACCT, and trade-bot routing in one central lookup path instead of updating a separate trade-bot map.

### 2026-05-06 - crosschain: route foreign fees through registry

Moved foreign-fee offer scanning, local fee processing, backup/import, and ACCT lookup from the `SupportedBlockchain` facade to `ForeignBlockchainRegistry` entries. Foreign-fee handling now iterates the registry and processes any enabled registry entry backed by a `Bitcoiny` runtime, keeping this runtime path ready for new registered BTC-like chains without adding enum cases. Also cleaned the archive trade-bot import test so it commits imported repository changes before close, avoiding a repository leak diagnostic during focused verification.

### 2026-05-06 - crosschain: route API filters through registry

Moved crosschain API and websocket blockchain filters from `SupportedBlockchain` enum parameters to `ForeignBlockchainRegistry` string lookups. API callers can now use registry names or currency codes, websocket sessions normalize filters to canonical registry names, and the remaining trade/ledger/P2SH helper paths resolve ACCT and Bitcoiny instances through the registry instead of adding new enum dependencies. The shared API test helper now also fails when an expected API error is not thrown, making invalid-filter regression tests meaningful.

### 2026-05-06 - crosschain: route backend ACCT lookups through registry

Added direct `ForeignBlockchainRegistry` helpers for registered Bitcoiny entries, entry names, and required-name validation, then moved trade-bot, presence, and HTLC lookup paths off the temporary `SupportedBlockchain` facade. This keeps new backend crosschain code pointed at the data-driven registry while the enum remains only as compatibility plumbing for older callers.

### 2026-05-06 - crosschain: resolve Bitcoiny ACCT chains through registry

Moved Bitcoiny ACCT build and parse logic off the `SupportedBlockchain` facade so shared Bitcoiny trade ATs now accept registry entries and resolve stored foreign-chain ids through `ForeignBlockchainRegistry`. This keeps the core ACCT format path data-driven and makes future BTC-like coins depend on registry metadata instead of enum-specific build helpers.

### 2026-05-06 - crosschain: move Bitcoiny lifecycle into registry

Moved registered Bitcoiny runtime ownership out of the `SupportedBlockchain` enum and into `ForeignBlockchainRegistry`, which now builds BTC-like entries directly from `BitcoinyChainSpecs` and the PirateChain entry explicitly. Bitcoiny specs now carry canonical registry names, and `SupportedBlockchain` is reduced to a compatibility facade that delegates instance lookup, ACCT lookup, ids, currency codes, and test resets back to the registry.

### 2026-05-06 - crosschain: add foreign blockchain registry

Added a central foreign blockchain registry that resolves chain names, currency codes, Bitcoiny foreign-chain ids, and ACCT implementations from one place while keeping `SupportedBlockchain` as a temporary compatibility facade. Trade-bot offer creation now accepts a foreign blockchain string, so the API can move toward data-driven chain registration instead of requiring callers to serialize a Java enum. Bitcoiny wallet creation now also propagates the selected bitcoinj context consistently, which keeps registered multi-coin tests isolated when BTC-like chains run in one JVM.

### 2026-05-06 - crosschain: streamline Bitcoiny spec definitions

Condensed the Bitcoiny chain specification registry with a reusable builder so each BTC-like chain now supplies mostly metadata instead of repeating the same mainnet, testnet, regtest, fee, and Electrum refresh wiring. Remaining user-facing crosschain text was also made more generic so the API describes foreign-chain funds and supported Bitcoiny chains instead of naming only the originally supported coins.

### 2026-05-06 - crosschain: simplify Bitcoiny seed and API data

Moved Bitcoiny Electrum server fallback data fully into the generated JSON resource so the refresh tool no longer rewrites Java hardcoded server lists, and existing generated seeds are preserved as refresh input before 1209k and Electrum peer discovery add updates. The Bitcoiny trade and HTLC API models also drop old Bitcoin-only compatibility aliases in favor of generic foreign-chain fields, reducing baseline API clutter for new chains.

### 2026-05-06 - crosschain: parameterize Bitcoiny chain tests

Replaced the duplicated Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin crosschain test classes with one registered Bitcoiny test suite driven by per-chain fixtures, so new BTC-like coins can reuse the same deterministic wallet, fee, and HTLC coverage without another copied test wrapper. Bitcoiny chain lookup is now centralized in `SupportedBlockchain`, reducing repeated type checks across the API, trade-bot, foreign-fee, and helper-app paths.

### 2026-05-06 - crosschain: collapse Bitcoiny coin wrappers

Replaced the separate Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin runtime wrappers with one registry-backed Bitcoiny implementation that is created from each chain specification. BTC-like network selection now uses a generic `bitcoinyNetworks` settings map keyed by currency code, Bitcoin's default spend fee and Litecoin's address normalization live in the shared chain specs, and the generic Bitcoiny API route now validates supported chains through the registry instead of hardcoding every coin in the path.

### 2026-05-06 - crosschain: register Bitcoiny chain specs

Moved BTC-like chain metadata into a shared Bitcoiny chain specification registry so Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin now describe their display names, ticker symbols, supported networks, fee defaults, minimum order amounts, and Electrum refresh metadata in one reusable place. The existing coin wrappers and settings remain compatible for now, but they now delegate their network definitions to the registry, giving future coins a single model to copy into instead of scattering metadata across wrappers and tools.

### 2026-05-06 - crosschain: centralize Bitcoiny chain definitions

Centralized the BTC-like chain lifecycle behind shared Bitcoiny chain definitions so Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin no longer each maintain their own singleton setup. Built-in Electrum fallback servers now live in one `BitcoinyServers` helper, and the refresh tool updates those named fallback lists directly while preserving the generated JSON server resource as the preferred runtime source.

### 2026-05-05 - crosschain: condense Bitcoiny chain plumbing

Reduced duplicated Bitcoin-like chain code by moving common network metadata into shared static Bitcoiny network delegates, adding a generic send request model, and replacing the separate Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin API resources with one generic Bitcoiny resource that resolves chains by name or ticker. Litecoin address normalization now lives behind the shared Bitcoiny address hook so the generic send path can preserve its P2SH handling.

### 2026-05-05 - crosschain: configure Bitcoiny coins generically

Moved the remaining BTC-like coin wrappers onto a shared configured Bitcoiny implementation so Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin now reuse the same provider setup, fee, and minimum-order plumbing. The unused dynamic BitcoinyTBD experiment was removed, the supported-blockchain registry now carries stable currency codes, and the crosschain helper apps can resolve any configured Bitcoiny chain instead of being limited to hard-coded BTC and LTC switches.

### 2026-05-05 - crosschain: add generic Bitcoiny ACCTv3

Replaced the duplicated Bitcoin, Litecoin, Dogecoin, DigiByte, and Ravencoin ACCTv3 and trade-bot implementations with one shared Bitcoiny ACCTv3 path that stores the selected foreign blockchain in the AT data itself. Trade offers, trade-bot responses, websocket updates, HTLC helpers, price estimates, and foreign-fee handling now read the foreign chain from parsed trade data instead of inferring it from separate per-coin classes, while PirateChain remains on its dedicated ACCT path.

### 2026-05-05 - api: add manual QDN auto-update controls

Added restricted `GET /admin/update` and `POST /admin/update` endpoints so operators can manually check for and schedule the latest approved QDN auto-update even when automatic background updates are disabled. The manual path reuses the same approved development-group manifest lookup, QDN binary validation, SHA-256 verification, and apply-update restart flow as the background updater, with status details returned for unavailable, current, newer, and already-installing cases.

### 2026-05-05 - core: route auto-updates through QDN

Changed auto-update transport so approved update manifests now point to QDN-hosted `AUTO_UPDATE_BINARY` resources instead of GitHub auto-update branches. The updater starts from `autoUpdateEnabled` without requiring `autoUpdateRepos`, ignores legacy HTTP manifests, fetches the pinned QDN binary transaction by signature when available, verifies the SHA-256 hash of the XORed update bytes, and then uses the existing apply-update restart path. The publish/build helper scripts now create a local `qortium.update`, publish it to QDN, submit a compact dev-group `AUTO_UPDATE` manifest for approval, and document the new approval workflow.

### 2026-05-05 - test: tighten skipped-test guardrails

Added a default test hygiene check that fails if new `@Ignore` annotations are introduced, added a manual xvfb-backed GUI display workflow for splash and tray tests, and gave the JaCoCo coverage profile low starting thresholds for instruction, branch, and line coverage so regressions are visible without making the baseline unrealistic. PirateChain crosschain tests now avoid counting inherited BTC-like deterministic wallet and HTLC checks as skipped when those paths do not apply to ARRR, while adding deterministic Pirate HTLC script and P2SH address coverage.

### 2026-05-05 - test: add JaCoCo coverage reporting

Added an opt-in JaCoCo coverage profile to the Maven test workflow so deterministic test runs can produce HTML, XML, and CSV coverage reports without enforcing a pass/fail threshold yet. The CI test command now enables the repo's JUnit test property explicitly, generates the coverage report, and prints instruction, branch, and line coverage from the generated JaCoCo CSV summary, while the testing guide documents the local coverage command, report location, and MemoryPoW exclusion needed to keep full-suite coverage runs practical. The full-suite coverage pass also exposed and fixed poll-prefix pagination so `limit` and `offset` apply to polls instead of joined poll-option rows.

### 2026-05-05 - test: require explicit GUI display opt-in

Tightened the GUI test split so splash and system-tray display tests now require both a display-capable JVM and `-Dqortium.runGuiDisplayTests=true`, while the normal headless Maven path continues to exercise the splash no-op behavior. The testing guide now documents the GUI display opt-in command, including an `xvfb-run` example for automated display-backed runs.

### 2026-05-04 - test: tighten crosschain HTLC fixture coverage

Expanded BTC-like crosschain HTLC tests so the default suite builds deterministic in-memory fixtures for secret discovery and funded-status detection across supported coins, instead of relying on inherited live fixture checks for coins without known public HTLC data. Live PirateChain fixture checks now fail clearly when no configured light-client server returns the expected fixture data, and the testing guide now includes concrete commands for each opt-in integration test group.

### 2026-05-04 - test: add deterministic bootstrap and ElectrumX coverage

Added local deterministic coverage for bootstrap host HTTP checks and ElectrumX UTXO parsing so the default test suite validates more of the external-service logic without depending on public infrastructure. Bootstrap tests now exercise HEAD request status handling, archive size validation, and freshness validation against a loopback HTTP server, while ElectrumX tests now cover mock unspent-output parsing and confirmed/unconfirmed filtering. Explicit live ElectrumX runs also fail clearly if no Bitcoin testnet servers are configured.

### 2026-05-04 - test: improve opt-in test defaults

Made conditional test groups more useful in normal Maven runs by adding a headless splash no-op test, keeping graphical splash and tray checks scoped to display-capable runs, and extending MemoryPoW's default coverage with known full-buffer verification fixtures through difficulty 14 while leaving expensive compute benchmarks opt-in. Added a testing guide that lists the remaining opt-in properties for long MemoryPoW, GUI display, live bootstrap, live ElectrumX, live crosschain, and live repository integrity checks.

### 2026-05-04 - test: replace ignored tests with active coverage

Removed the remaining `@Ignore` annotations from the test suite by turning the skipped online-account API placeholder into deterministic empty-state API coverage, replacing the old nonce-compression diagnostic with active `ONLINE_ACCOUNTS_V3` nonce serialization checks, and changing the live repository name-integrity scan into an explicit opt-in check with real assertions. The name integrity tests now also cover deterministic reduced-name persistence without depending on a live repository.

### 2026-05-04 - test: make crosschain checks deterministic

Replaced ignored BTC-like crosschain stubs with deterministic mock-provider coverage for wallet scanning, spend building, wallet balances, median block time, and HTLC secret/status handling while keeping public ElectrumX, PirateChain, and other live crosschain checks behind explicit opt-in properties. The Dogecoin, Digibyte, Litecoin, Ravencoin, Bitcoin, HTLC, and PirateChain crosschain tests now provide default offline coverage without depending on unavailable testnet servers, and the opt-in PirateChain funded-HTLC checks now tolerate inconsistent light-client servers by using confirmed UTXOs and trying each configured live fixture server.

### 2026-05-04 - test: enforce clean transfer-privs recipients

Simplified TRANSFER_PRIVS processing for Qortium's new-chain rules so privilege transfers only create and populate a previously unused recipient account, removed the obsolete stored flag for transfers into existing recipients, and replaced the ignored transfer-privs test class with active coverage for clean-recipient success, orphan cleanup, funded non-genesis senders, and rejection of already-used recipient accounts.

### 2026-05-04 - test: make block serialization deterministic

Replaced the ignored random all-transaction block serialization test with deterministic round-trip coverage for an empty minted block and a minted block containing a payment transaction. The test now checks block length, serialized block metadata, transaction count, and embedded transaction bytes without trying to synthesize unrelated transaction setup inside a single fragile test.

### 2026-05-04 - test: unskip useful PoW and block timestamp checks

Converted MemoryPoW tests from a fully ignored class into fast deterministic default coverage, including an 8 MiB difficulty-8 compute smoke test. The long MemoryPoW benchmark is split by difficulty and remains available via `-Dqortium.runLongMempowTests=true`. The block timestamp API now returns genesis when it is the nearest block at or before the requested timestamp, and the previously ignored timestamp API test now asserts deterministic genesis and minted-block lookups.

### 2026-05-04 - test: harden live bootstrap host checks

Kept bootstrap host availability checks opt-in behind `-Dqortium.runLiveBootstrapChecks=true`, but changed explicit live runs to fail when no hosts are configured instead of silently skipping. Live checks now use bounded HTTP timeouts and can target release hosts directly with `-Dqortium.liveBootstrapHosts=https://host-one,https://host-two`.

### 2026-05-04 - test: keep ElectrumX coverage deterministic

Changed ElectrumX tests so default Maven runs exercise deterministic mock RPC responses instead of depending on public testnet ElectrumX servers, while the live server checks remain available with `-Dqortium.runLiveElectrumXTests=true`. ElectrumX header parsing now accepts numeric JSON counts from servers that return integers or numeric strings, retries another server after malformed block-header JSON, and connection logging no longer assumes a blockchain object is attached when tests construct the provider directly.

### 2026-05-04 - test: align arbitrary data and asset API checks

Updated arbitrary data tests to match the current PUT-only publishing behavior while still checking explicit PATCH rejection, made binary arbitrary-data diffs fall back to whole-file patches instead of failing on non-text input, adjusted raw on-chain arbitrary-data size checks for AES-GCM overhead, and fixed account persistence so existing genesis account rows gain their public key when the account later signs a transaction. The previously failing arbitrary-data and asset API test groups now pass without involving the external ElectrumX tests.

### 2026-05-04 - core: reserve asset 0 for explicit native bootstrap

Changed asset issuance so normal assets can be issued before the native asset exists while still starting at asset ID `1`, leaving asset ID `0` reserved for an explicit native bootstrap request. `ISSUE_ASSET` now carries an optional requested asset ID, only accepts `0` for development-group-approved native bootstrap, rejects repeated native bootstrap attempts after asset `0` exists, and keeps zero-quantity issuance limited to the native asset. Tests now cover normal pre-native asset issuance, native bootstrap after normal assets, one-time native creation, rejected non-native ID requests, and serialization round trips for the new field.

### 2026-05-03 - build: keep Maven plugins out of runtime shade

Removed Maven build plugins from the project's runtime dependency list while leaving them configured in the build plugin section, excluded Maven plugin artifacts that the AT dependency publishes transitively as compile dependencies, removed unused or redundant runtime dependencies for JavaMail, the direct servlet API, and Swagger's servlet initializer, excluded duplicate JAXB, JSON-P, and activation API jars where equivalent implementation/runtime jars remain available, and filtered Java module descriptors out of the shaded runtime jar. The package-info and build-helper plugins are still available during the build, but build-tool dependency trees and several duplicate API jars are no longer pulled into Qortium's shaded runtime jar.

### 2026-05-03 - build: clean import export unchecked warning

Tightened repository import/export JSON handling by typing the parsed result, validating exported array items before treating them as JSON objects, and using try-with-resources for backup file writes. This preserves the existing backup formats while removing the unchecked compiler notice from the HSQLDB import/export helper.

### 2026-05-03 - build: clean block archive reader unchecked warnings

Replaced raw archive file-list entries and unchecked casts in the block archive reader with typed map entries. Archive file selection and last-height calculation still use the same cached filename metadata, but the code now compiles without that unchecked warning.

### 2026-05-03 - build: clean name integrity comparator warning

Replaced the raw comparator used by the name database integrity checker with a typed transaction comparator. This preserves the existing block-height, timestamp, and signature ordering while removing the next unchecked compiler notice from the warning cleanup pass.

### 2026-05-03 - crypto: update X25519 field decode call

Updated the Ed25519 helper's X25519 field decoding call to Bouncy Castle's current no-offset overload. This preserves the same point-decoding behavior while removing the final Bouncy Castle deprecation warning introduced by the dependency update.

### 2026-05-03 - crosschain: update deprecated library API usage

Updated the Pirate Chain trade bot to call bitcoinj's current Bech32 encoding API explicitly, and documented the remaining non-dust-output overrides as intentional compatibility points with bitcoinj/libdohj's abstract network-parameter interface. This keeps cross-chain behavior unchanged while reducing avoidable dependency deprecation warnings.

### 2026-05-03 - build: clean remaining low-risk compiler notices

Removed raw map types from the API map adapter, replaced unchecked cache-filter test casts with checked helper methods, updated utility code to use current SevenZ and ICU Unicode APIs, and removed the deprecated trade-bot `xprv58` response fallback in favor of the existing `foreignKey` field. This keeps the baseline API stricter while reducing compiler noise before tackling the remaining third-party cross-chain deprecations.

### 2026-05-03 - api: replace deprecated optional SSL connector

Replaced the API service's deprecated Jetty `OptionalSslConnectionFactory` usage with the supported `DetectorConnectionFactory` plus `SslConnectionFactory` pattern. The API connector still detects TLS on the shared API port, routes encrypted connections through ALPN for HTTP/2 or HTTP/1.1, and falls through to HTTP/1.1 for clear-text requests.

### 2026-05-03 - build: clean low-risk compiler notices

Updated the AT logger wrapper to use Java's standard supplier type instead of Log4j's deprecated supplier interface, and marked the network-message clone helper's generic clone cast as intentionally unchecked. This removes low-risk compiler notices without changing message cloning or custom AT log-level behavior.

### 2026-05-03 - build: clarify HSQLDB varargs binds

Updated HSQLDB repository queries that bind typed arrays into varargs helper methods so the arrays are explicitly treated as SQL bind parameter lists. This preserves the existing query behavior while removing javac warnings about ambiguous non-varargs calls.

### 2026-05-03 - build: disable implicit javac annotation processing

Set the Maven compiler plugin to disable javac annotation processing explicitly. Qortium's normal build relies on Maven code-generation plugins for generated sources rather than javac annotation processors, so this keeps current behavior while avoiding javac's warning about future annotation-processing defaults.

### 2026-05-03 - crypto: use AES-GCM for QDN encryption

Replaced the baseline QDN/arbitrary-data AES file encryption format with `AES/GCM/NoPadding`. New encrypted payloads now store a 12-byte GCM nonce followed by ciphertext and the 16-byte authentication tag, removing the inherited CBC padding format and legacy AES fallback paths. Decryption now writes to a temporary file and only moves the plaintext into place after the GCM authentication tag verifies.

### 2026-05-03 - crypto: tighten TLS protocol defaults

Restricted API, gateway, domain-map, dev-proxy, and Electrum SSL setup to modern TLS defaults. Server-side Jetty SSL now uses a shared TLS policy that enables TLS 1.3/TLS 1.2, excludes legacy SSL/TLS protocol names, and includes HTTP/2-safe AEAD cipher suites. Electrum SSL sockets now request the `TLS` context instead of the legacy `SSL` alias and enable only TLS 1.3/TLS 1.2 when supported.

### 2026-05-03 - build: update Bouncy Castle to 1.84

Updated all Bouncy Castle runtime dependencies from `1.78.1` to `1.84`, covering the core provider, TLS/JSSE provider, PKIX certificate utilities, and shared utility jar. This keeps Qortium on the current Bouncy Castle release line before the follow-up TLS and encryption hardening changes.

### 2026-05-03 - network: replace vendored UPnP with jUPnP

Replaced the inherited locally vendored WaifUPnP jar with the maintained `org.jupnp:org.jupnp` Maven Central dependency. Added a small internal port-mapping abstraction so P2P and QDN networking no longer call a specific UPnP library directly, while keeping automatic router mapping best-effort and non-fatal if a router does not support it.

### 2026-05-03 - build: document and reproduce local dependency patches

Added a HSQLDB verification/rebuild script that downloads the official Maven Central HSQLDB jar, verifies checksums, and confirms Qortium's checked-in patched jar differs only by changing the manifest seal line from `Sealed: true` to `Sealed: false`. Expanded dependency provenance docs with HSQLDB checksums, the verification process, and the locally vendored WaifUPnP artifact so nonstandard dependencies now have tracked ownership and reproducibility notes.

### 2026-05-03 - build: own altcoinj dependency fork

Moved the inherited altcoinj Maven dependency from the IceBurst GitHub coordinate to the Qortium-controlled `QuickMythril/altcoinj` fork while keeping the same pinned bitcoinj `0.16` compatibility commit. Expanded dependency provenance notes with the bitcoinj -> libdohj -> altcoinj fork chain and the foreign-chain parameter support carried by that dependency.

### 2026-05-03 - build: own CIYAM AT dependency fork

Moved the CIYAM AT Maven dependency from the inherited IceBurst GitHub coordinate to the Qortium-controlled `QuickMythril/AT` fork while keeping the same pinned `v1.4.3` commit, making the change behavior-neutral. Added dependency provenance notes for the AT fork chain, the remaining inherited `altcoinj` fork, and the locally patched HSQLDB jar so future dependency ownership work has a tracked starting point.

### 2026-05-03 - core: allow ATs to use arbitrary spendable assets

Updated AT payment validation so AT accounts can receive any existing spendable asset while still rejecting unspendable assets. ATs can now pay arbitrary spendable assets through the asset-specific payout function, including native asset surplus after reserving the current round's maximum execution fees. Tests cover non-configured asset deposits, payouts, native surplus payouts, and unspendable asset rejection.

### 2026-05-03 - core: add asset-specific AT payment reads

Added AT chain functions for reading incoming payment amounts by asset id and counting payment entries addressed to the AT. New ATs can now process mixed configured-asset plus native-asset multipayments without changing the legacy single-amount/single-asset functions, which still report mixed-asset multipayments as ambiguous.

### 2026-05-03 - core: expose MULTI_PAYMENT entries to ATs

Added MULTI_PAYMENT transactions to AT inbox lookup and AT payment decoding. ATs now treat multipayments as payment-like incoming transactions, summing only entries addressed to the AT when they share one asset, while mixed-asset entries to the same AT remain ambiguous for the existing single-amount/single-asset AT functions. Tests cover single-entry multipayments, repeated AT recipients, mixed external recipients, mixed assets, and native fee top-ups.

### 2026-05-03 - core: expose MESSAGE payments to ATs

Updated AT transaction decoding so MESSAGE transactions with attached payments continue to report as messages while also exposing their payment amount and asset id through the existing amount and asset-id AT functions. Tests now cover configured-asset message payments, native message fee top-ups, and no-payment messages.

### 2026-05-03 - core: broaden AT asset support

Added a native fee reserve to DEPLOY_AT so an AT can be funded with both its configured working asset and asset `0` for execution fees in the same transaction. ATs now use their configured asset for default balance, payout, and final refund semantics while block processing continues to charge execution fees in the native asset, and new chain function codes let ATs inspect configured asset IDs, query asset balances, read incoming payment asset IDs, and pay non-native asset balances. External asset transfers to existing ATs now allow only the AT's configured asset plus native fee top-ups, and tests cover deploy funding, native fee separation, configured-asset payouts, rejected wrong-asset transfers, and transfer-asset visibility.

### 2026-05-03 - core: tighten reduced-name anti-spoofing

Changed reduced-name sanitizing so lowercase `i` joins the same reduced homoglyph class as uppercase `I`, lowercase `l`, `1`, and `|`, treats visually blank filler characters as whitespace before trimming and reduced-name generation, and strips control/format/private-use codepoints during normal name validation. This closes inherited spoofing gaps that allowed visually confusing names such as `sample-label` and `sample-Iabel`, names with trailing blank filler characters, or names with hidden bidirectional display controls to remain distinct, and adds coverage for names, groups, assets, and direct Unicode sanitizer behavior while leaving multi-character visual substitutions as a separate policy decision.

### 2026-05-03 - chat: restore general chat support

Restored public groupless CHAT transactions by removing the inherited API, peer-import, and websocket blocks against messages with no group and no direct recipient. General Chat continues to use the existing CHAT validation rules, including MemoryPoW, timestamp bounds, data-size limits, block lists, and recent-message rate limiting, and tests now cover import, retrieval, direct-chat separation, and active-chat listing for group 0.

### 2026-05-03 - core: enforce group invite expiries

Fixed group invite and ban expiry calculations so long time-to-live values do not overflow before being converted to milliseconds. Added timestamp-aware active-invite lookup for validation and group processing so expired invites can no longer be used to join closed groups or canceled as if they were still pending.

### 2026-05-03 - test: discard name integrity repair changes

Updated name integrity repair tests to explicitly discard temporary repository changes after their assertions. This keeps the tests focused on repair behavior while preventing repository-close warnings about uncommitted test work.

### 2026-05-03 - core: stop arbitrary name validation repairs

Removed ARBITRARY transaction pre-processing that rebuilt name table state before validation. Added coverage for named arbitrary publishes so validation rejects missing name state until an explicit name integrity rebuild restores the name.

### 2026-05-03 - core: stop name-sale validation repairs

Removed SELL_NAME, CANCEL_SELL_NAME, and BUY_NAME pre-processing that rebuilt name table state before validation. Updated name integrity tests so sale, cancel-sale, and buy-name validation reject missing current name state until an explicit name integrity rebuild restores the sale state.

### 2026-05-03 - core: stop update-name validation repairs

Removed UPDATE_NAME pre-processing that rebuilt name table state before validation. Updated integrity tests so missing current-name and destination-name state is only repaired by explicit name integrity rebuilds, keeping update-name validation focused on current repository state.

### 2026-05-03 - core: default transaction preProcess to no-op

Changed transaction pre-processing to default to a no-op in the base transaction class and removed redundant no-op overrides from individual transaction classes. This keeps preProcess overrides limited to transaction types that actually need preparatory behavior.

### 2026-05-03 - core: stop register-name validation repairs

Removed the REGISTER_NAME validation-time rebuild of name table state so register-name validation no longer mutates repository name data as a side effect. Updated name integrity tests to verify validation uses the current repository state, while explicit name integrity repair still restores missing name data and then causes duplicate registration attempts to be rejected.

### 2026-05-03 - i18n: synchronize translation bundles

Updated the translation checker so it discovers available language bundles instead of relying on a short hardcoded list. Fixed underscore locale loading for bundles such as zh_CN and zh_TW, removed stale translation keys, added missing current keys across the existing bundles, and cleaned malformed UTF-8 bundle headers so the checker now reports all discovered translation bundles as synchronized.

### 2026-05-03 - core: add explicit asset ownership transfers

Removed direct owner-change fields from UPDATE_GROUP and UPDATE_ASSET so those transactions only update mutable metadata and settings. Added explicit SELL_ASSET_OWNERSHIP, CANCEL_SELL_ASSET_OWNERSHIP, and BUY_ASSET_OWNERSHIP transactions, including public sales, direct recipient sales, zero-price direct gifts, orphan restoration, API builders, and native asset ownership-transfer rejection.

### 2026-05-03 - core: allow asset renames

Added optional asset renaming to UPDATE_ASSET, including reduced-name collision checks, updated transaction persistence and wire format, and orphan restoration for asset name history.

### 2026-05-03 - core: allow explicit primary name updates

Added an optional primary-name setting to UPDATE_NAME so owners can set or clear their primary name explicitly, with orphan restoration. Removed the restrictions that prevented updating or selling a primary name when the owner had multiple names.

### 2026-05-03 - core: allow group renames

Added optional group renaming to UPDATE_GROUP, including reduced-name collision checks, updated transaction persistence and wire format, and orphan restoration for group name history.

### 2026-05-03 - core: fix update group mutable settings

Made UPDATE_GROUP apply and orphan its approval block delay fields. UPDATE_GROUP no longer transfers group ownership or auto-adds the requested owner as a member/admin; ownership changes are reserved for future explicit group sale transactions.

### 2026-05-02 - core: support direct name sales

Added optional direct-sale recipients to name sale state so sellers can list a name for a specific buyer. Direct sales can use a zero price, but the recipient still has to submit a BUY_NAME transaction to accept the transfer; public name sales still require a positive price. Orphan handling now restores direct-sale recipient details for canceled and completed name sales.

### 2026-05-02 - core: enable publicize account bootstrap

Re-enabled PUBLICIZE as a fee-or-MemoryPoW transaction so new accounts can publish their public key without needing native coins first. Valid unseen addresses now return placeholder account data instead of an unknown-address error, while public-key lookups still return false until the account key has actually appeared on chain.

### 2026-05-02 - api: expose addresses in voting API responses

Added direct voter address fields to poll vote API data and VOTE_ON_POLL transaction JSON while keeping the existing voter public key fields. This lets clients display voter addresses without making a separate public-key lookup, and adds regression coverage confirming TRANSFER_PRIVS transaction JSON exposes both the original creator address and recipient address.

### 2026-05-02 - api: complete transfer privs API surface

Added the missing TRANSFER_PRIVS transaction API surface. Generic transaction responses can now expose typed transfer-privs data, and `/addresses/transferprivs` can build a validated raw unsigned TRANSFER_PRIVS transaction for clients to sign.

### 2026-05-02 - api: fix cross-chain current server reporting

Fixed cross-chain server configuration reporting so a disconnected foreign-chain provider no longer marks every configured server as current. The current-server flag now only appears when the provider actually has a matching current server.

### 2026-05-02 - api: expose minter address in block summaries

Added `minterAddress` to block summary API responses and populated it from reward-share minting state for range and signer-summary endpoints. This makes summary responses consistent with full block responses and avoids requiring clients to resolve minter public keys themselves; signer summaries also now preserve current repository results when there are no archived matches.

### 2026-05-02 - api: add local list discovery

Added an authenticated `GET /lists` API path that returns the known local list names in stable sorted order. This completes the basic list-management surface so clients can discover available node-local lists before fetching or updating a specific list.

### 2026-05-02 - test: remove stale feature trigger config

Removed obsolete feature trigger keys from the testnet chain config and mirrored test chain fixtures. Chain configs now only list the active `transactionV6Timestamp` feature trigger, matching the current baseline code and avoiding inherited no-op transition settings.

### 2026-05-02 - core: rename Ed25519 crypto extras

Renamed the inherited `Qortal25519Extras` Java helper to `Ed25519Extras` so the active crypto utility naming describes the Ed25519/X25519 and aggregate-signature behavior without carrying Qortal branding. This keeps the existing `org.qortal` package namespace unchanged.

### 2026-05-02 - installer: neutralize Windows installer identity

Updated the Windows installer project from inherited Qortal naming to Qortium naming. The Advanced Installer project, installer output, application executable, bundled JAR, shortcuts, log defaults, install directory, icon filename, visible installer artwork, and upgrade family now use Qortium identity while keeping the current Java main class namespace unchanged.

### 2026-05-02 - core: preserve QDN raw-data filenames

Changed QDN resource rebuilding so raw on-chain data can restore the original filename when transaction metadata records a single source file. Resources without metadata still use the existing `data` fallback, and rebuilt metadata paths are validated so they cannot escape the reader output directory.

### 2026-05-02 - docs: neutralize small helper examples

Updated narrow helper documentation that still used inherited Qortal or QORT examples. The database sqltool example now uses the Qortium URL ID, and the testnet genesis guidance now refers to native asset funds instead of QORT funds.

### 2026-05-02 - core: replace Qortal QDN category metadata

Replaced the inherited `QORTAL` arbitrary metadata category with a neutral `NETWORK` category. QDN helper validation and arbitrary metadata tests now use `NETWORK`, so new baseline chains no longer expose a Qortal-branded category in the active metadata vocabulary.

### 2026-05-02 - tools: neutralize auto-update release helpers

Updated auto-update and release helper defaults from inherited Qortal release names to Qortium names. Release-note generation now defaults to the Qortium repository, working directory, JAR, EXE, ZIP, and release title, and the auto-update documentation no longer points at the old Qortal mirror example.

### 2026-05-02 - core: neutralize TLS and small runtime examples

Neutralized remaining low-risk runtime examples and comments that still used inherited Qortal identity. Generated SSL certificate subjects now use Qortium-local names, account and resource comments use generic chain terminology, and internal HSQLDB notes describe the project-specific extension without Qortal branding.

### 2026-05-02 - tools: neutralize helper script naming and defaults

Updated helper scripts that still exposed inherited Qortal naming in active defaults. API helpers now use neutral example hosts and Qortium API-key paths, QDN publishing uses `QDN_PRIVKEY`, the transaction helper uses current native cross-chain field names, and the transaction helper no longer depends on removed account last-reference state.

### 2026-05-02 - runtime: neutralize log and testnet identity defaults

Updated runtime and testnet defaults that still used inherited Qortal naming. Log files now default to Qortium names, the testnet stop script now looks for and reports Qortium processes, and the testnet bootstrap native asset is labelled generically as `NATIVE` instead of using the old QORT identity.

### 2026-05-02 - api: neutralize public API labels and examples

Updated public API documentation labels and examples that still used inherited Qortal wording. The OpenAPI title now says Qortium API, name-transaction metadata examples use neutral chain wording, peer host examples use generic hostnames, and API-facing source comments no longer use Qortal as the public chain label.

### 2026-05-02 - core: neutralize runtime UI identity strings

Updated active runtime and GUI-facing identity strings from inherited Qortal wording to Qortium wording. Node version strings now use the `qortium-` prefix, the main controller thread is named Qortium, splash and system tray text now refer to Qortium Core, and the tray icon resource filenames have been moved to Qortium names while leaving the existing artwork unchanged.

### 2026-05-02 - test: fix repository interrupt test setup

Fixed the repository interrupt test so HSQLDB is explicitly allowed to call its test-only Java sleep routine under the test JVM. The test now also reports the underlying exception when setup or execution fails, shuts down its scheduler, and clears the deliberate interrupt before later repository or JUnit cleanup can inherit it.

### 2026-05-02 - core: neutralize database schema domain names

Renamed the inherited Qortal-branded HSQLDB domain types to reusable neutral names. Database schema definitions now use `AccountAddress`, `AccountPublicKey`, `PrivateKeySeed`, and `AssetAmount`, and the remaining runtime SQL casts were updated to match the neutral schema while leaving table names, column names, APIs, and Java package names unchanged.

### 2026-05-02 - core: neutralize QDN app compatibility names

Moved QDN app and content compatibility names from inherited Qortal terms to Qortium-neutral terms without legacy fallbacks. QDN links now use `qdn://`, injected app helpers use `qdnRequest`, resource metadata lives under `.qdn`, encrypted and raw QDN payload prefixes use `qdn*` names, and the default avatar identifier is now `qdn_avatar`.

### 2026-05-02 - core: neutralize AT API naming

Renamed the inherited Qortal-branded AT integration classes and chain-specific function-code enum to neutral `Chain*` names while preserving the underlying CIYAM AT function-code values and behavior. The chain address conversion function now uses the Java name `CONVERT_B_TO_CHAIN_ADDRESS` but still maps to function code `0x0512`, so generated AT bytecode semantics remain unchanged.

### 2026-05-02 - core: neutralize cross-chain native-side naming

Renamed active cross-chain native-side API fields, helper methods, ledger labels, and docs from inherited Qortal wording to neutral role-based wording. Cross-chain trade data now uses names such as `atAddress`, `creatorAddress`, `creatorTradeAddress`, `partnerAddress`, and `partnerReceivingAddress`, and ACCT helpers now refer to trade ATs without Qortal-specific method names.

### 2026-05-02 - core: neutralize runtime/build identity defaults

Moved the active runtime and build defaults from inherited Qortal names to Qortium names. New nodes now default to `QortiumKeyStore.jks`, `qortium-backup`, `qortium.jar`, `qortium.exe`, `qortium.update`, Qortium Docker paths and environment names, and `org.qortium:qortium` build coordinates, while the Java package namespace remains unchanged for a later dedicated refactor.

### 2026-05-02 - core: neutralize network identity defaults

Moved the peer network message magic out of inherited hardcoded QORT constants and into the chain configuration. Qortium's main and test chain configs now use `QRTM` and `qrtm` as their default network identifiers, and both normal peer networking and data networking read those values from the active chain config so future forks can choose their own network identity without editing Java constants.

### 2026-05-02 - core: remove native asset compatibility alias

Removed the temporary `Asset.QORT` Java compatibility alias now that production and test code use `Asset.NATIVE` for protocol asset ID `0`. This makes the native asset identity explicit in code and leaves any remaining historical QORT wording for separate documentation or branding cleanup.

### 2026-05-01 - core: refactor cross-chain native-side naming from QORT to native

Refactored the cross-chain trade and trade-bot surfaces so the chain-side asset is described as the native asset instead of QORT. Cross-chain request and response fields now use `nativeAmount`, `fundingNativeAmount`, and `nativeBalance`, trade-bot backups and repository storage use `nativeAmount` and `native_amount`, cross-chain labels now use `NATIVE` as the neutral display code, and the remaining cross-chain native balance checks now use `Asset.NATIVE`.

### 2026-05-01 - docs: neutralize native asset wording

Neutralized simple QORT wording in native-asset comments, API descriptions, translation strings, and demo UI text so those surfaces describe the chain's native asset without hardcoding the inherited QORT name. Cross-chain trade labels and `qortAmount`-style API fields remain unchanged for the dedicated cross-chain native-side refactor.

### 2026-05-01 - test/docs: replace test native asset aliases

Replaced the remaining direct test use of the deprecated `Asset.QORT` alias with `Asset.NATIVE` and cleaned up nearby test comments that were only describing native-asset balances or fees. This removes another layer of inherited QORT naming from the test suite while deliberately leaving cross-chain QORT trade labels for the later native-side cross-chain cleanup.

### 2026-05-01 - test/docs: neutralize native asset fixtures

Renamed the standard test-chain native asset fixture from QORT to NATIVE and moved shared test helper defaults to the neutral native asset constant. This keeps tests aligned with Qortium's asset `0` direction without changing production chain behavior, while the audit notes now distinguish the neutralized native fixture labels from broader inherited test identities that still need cleanup.

### 2026-05-01 - core: define native asset bootstrap rules

Defined runtime native asset bootstrap as a development-group-governed asset issuance instead of letting any first asset issue claim asset `0`. When no native asset exists, an ordinary `ISSUE_ASSET` transaction must now target one of the active configured development groups, pass group approval, and can still create asset `0` with either zero or positive initial quantity. The approval path remains coinless because `GROUP_APPROVAL` is covered by the shared MemoryPoW fee-alternative policy, and tests now cover rejection outside the development group plus approved bootstrap into native rewards.

### 2026-05-01 - core: introduce neutral native asset id

Introduced `Asset.NATIVE` as the neutral name for protocol asset ID `0` and moved core fee, reward, payment, and AT fee handling to that name while keeping `Asset.QORT` as a temporary compatibility alias for inherited surfaces that still need cleanup. Native asset bootstrap can now issue asset `0` with zero initial quantity, allowing a chain to define its native reward asset without preallocating any coins while keeping zero-quantity non-native assets invalid.

### 2026-05-01 - core: remove QORT genesis asset from main chain

Removed the inherited QORT asset issue from Qortium's main genesis configuration. A fresh main-chain baseline now starts without a pre-created native asset, so asset `0` can be created later by the first asset issuance while block rewards remain paused until that native asset exists.

### 2026-05-01 - test: cover no-native-asset bootstrap

Added a dedicated test-chain fixture with no genesis native asset or native balances, plus tests that mint safely before asset `0` exists, issue the first asset as asset `0`, and confirm rewards begin once that native asset exists. The MemoryPoW fee-policy tests now also include asset issuance as a representative normal transaction, keeping the coinless bootstrap path covered without making the test suite perform production-cost proof-of-work.

### 2026-05-01 - core: skip native rewards until native asset exists

Changed block reward distribution so Qortium does not create native asset balances before the native asset exists. This keeps minting safe for a future no-genesis-native-asset bootstrap: blocks can still be minted, account progress can still advance, and native rewards simply wait until asset `0` has been issued.

### 2026-05-01 - test: cover mempow fee alternatives for normal transactions

Added broader tests for the shared normal-transaction MemoryPoW fee policy across representative transaction shapes. The tests now check that normal transactions can use either a sufficient paid fee or a valid MemoryPoW nonce, while missing nonces, invalid nonces, and negative fees are still rejected, without changing production behavior.

### 2026-05-01 - core: allow zero-fee processing for mempow transactions

Made the transaction processing paths treat only positive declared fees as balance-moving fees, so a valid zero-fee MemoryPoW transaction does not debit or later refund any QORT. Positive low fees accepted through MemoryPoW are still charged exactly as signed, multipayment validation now relies on the shared payment balance check instead of a broken redundant fee check, and balance recording no longer creates artificial zero-value fee movements for zero-fee transactions.

### 2026-05-01 - core: validate mempow nonce for normal transactions

Made the normal transaction fee policy enforce the new MemoryPoW alternative. Eligible user-created transactions can now pass fee validation with either a sufficient paid fee or a valid MemoryPoW nonce, while missing, invalid, or negative-fee cases are rejected. Block validation now checks the same fee-or-mempow rule so this policy applies to confirmed transactions as well as unconfirmed imports.

### 2026-05-01 - core: add nonce support to normal transaction data

Added a shared MemoryPoW nonce field to normal transaction data so future fee-free transaction support can bind a nonce directly into each transaction's signed bytes and stored repository record. This only adds nonce carriage for eligible normal transaction types; it does not yet compute, validate, or accept MemoryPoW as a replacement for normal transaction fees.

### 2026-05-01 - core: define mempow fee policy for normal transactions

Defined the central Qortium policy for when ordinary user-submitted transactions will be allowed to use a MemoryPoW nonce instead of a paid fee. This commit only adds the shared policy hooks and keeps existing transaction behavior unchanged until later commits add nonce data and verification for eligible transaction types.

### 2026-05-01 - core: remove transaction reference from wire and schema

Removed the inherited general transaction reference from Qortium transaction data, raw transaction bytes, API lookup, chat responses, and database storage. Transaction signatures now cover a smaller baseline payload without the unused reference slot, while independent block, chat, group, name, and asset references remain in place for their own domain-specific state.

### 2026-05-01 - core: remove account last-reference state

Removed the inherited account last-reference record from Qortium accounts, APIs, lite-node account messages, and database schema. Transaction builders now use the deprecated transaction reference slot only as a neutral legacy field, so accounts no longer need a stored sequencing reference before creating or receiving transactions.

### 2026-05-01 - core: disable transaction reference semantics

Stopped using the inherited transaction reference as an account sequencing rule. Transactions no longer need a sender last-reference, processing no longer advances or reverts account last-reference values, and serialization keeps a neutral placeholder when the old field is missing or malformed. This keeps the legacy database and API field in place for now while preparing Qortium for participation models that do not require accounts to already own coins.

### 2026-04-30 - core: tighten null-owned group approval

Allowed null-owned groups to update their own group settings through the same approval path now used for admin, invite, kick, and ban management, instead of requiring the impossible null-account owner signature. Approval decision counting now ignores votes from accounts that are no longer current approval authorities, so old admin votes cannot keep counting after group authority changes.

### 2026-04-30 - test: align default test chain with Qortium genesis

Updated the default test-chain genesis to use the same neutral public development and minting groups as the main Qortium chain, removing inherited Alice-owned group setup, group updates, seeded minting joins, and the seeded reward-share from that fixture. Tests now use explicit bootstrap helpers when they need deterministic minting or development-admin state, keeping the fixture closer to a clean chain while preserving practical test setup.

### 2026-04-30 - test: declare dev groups in reward fixtures

Updated the specialized reward and minting test-chain fixtures to declare which group supplies development-admin reward recipients. This preserves their existing reward expectations now that block rewards use configured development groups instead of an implicit group 1 rule.

### 2026-04-30 - core: honor configured dev groups for block rewards

Changed block reward distribution to read development-admin reward recipients from the configured development group list instead of directly assuming group 1, and to skip the development-admin reward bucket when no real non-null admins exist. This lets a neutral chain start without seeded development admins while avoiding empty-recipient reward distribution failures.

### 2026-04-30 - core: let null-owned groups bootstrap from members

Made Qortium's seeded development and minting groups public so new accounts can join without preloaded privileged accounts, and changed null-owned group approval so members can approve group actions only while there are no usable non-null admins. Once a real admin exists, approval authority returns to the admin set, keeping the bootstrap path open without making public membership permanently equivalent to admin control.

### 2026-04-30 - core: keep reward orphaning on the active repository

Changed block reward recipient lookup to use the same repository connection that is currently processing or orphaning the block. This prevents reward orphaning from reading stale group-admin state while approved group-admin changes are being unwound, so tests that add or remove development admins can return cleanly to the genesis balance snapshot.

### 2026-04-30 - core: seed neutral development and minting groups

Updated Qortium's main genesis configuration to replace inherited Qortal reward-share, join, admin, and group-update seed entries with two neutral null-account-owned groups: `development` for dev approval and `minting` for minting eligibility. The native asset issue remains unchanged for now, while the active minting group configuration now points to the new minting group.

### 2026-04-30 - build: install patched HSQLDB before tests

Moved the local patched HSQLDB jar installation into Maven's `validate` phase so fresh workspaces install the repository's `Sealed: false` HSQLDB artifact before compile and test classpaths are built. This prevents DB-backed tests from loading the sealed Central jar and failing when Qortium's local `org.hsqldb.jdbc` classes are present.

### 2026-04-30 - core: configure auto-update dev groups

Changed Qortium so auto-update approval no longer depends on a hardcoded dev-group ID in code. The chain config now exposes `devGroupIds` using the same height-based multi-group structure as minting groups, with the current baseline still set to group `1` for compatibility while the larger genesis-governance replacement is designed. Auto-updates remain disabled by default, so operators must opt in before this configured update-discovery path is used.

### 2026-04-30 - docs: audit remaining hardcoded chain parameters

Recorded a focused audit of the remaining Qortal-specific chain parameters and branding assumptions still present in the Qortium baseline, including the main genesis governance entries, native asset naming, runtime ports and paths, build and package identity, test fixtures, Q-Apps naming, and cross-chain ACCT coupling. This gives the next cleanup work a tracked priority order before the project starts extracting those assumptions into clearer fork-facing configuration.

### 2026-04-25 - core: remove unused legacy transaction type placeholders

Removed the unused `AIRDROP` and `ENABLE_FORGING` transaction type placeholders from Qortium's active transaction enum. These legacy IDs no longer had transaction classes, data models, transformers, repository tables, API endpoints, or working validation paths, so removing the enum entries makes fresh chains treat those old numeric IDs as unsupported instead of exposing incomplete transaction types inherited from Qora-era designs.

### 2026-04-25 - core: remove legacy v1 ACCT support

Removed the old v1 cross-chain trade contracts for Bitcoin, Litecoin, and Dogecoin so Qortium's baseline only exposes the current v3 ACCT flow for those coins. This trims inherited compatibility code that a fresh Qortium chain does not need, removes legacy v1 trade-bot and API entry points, and keeps the remaining tests focused on the active cross-chain contract generation path before a later generic ACCT design is introduced.

### 2026-04-25 - core: remove genesis account-level seeding

Removed Qortal's genesis-only `ACCOUNT_LEVEL` transaction type and deleted the pre-leveled account entries from Qortium's main, testnet, and test-chain genesis configs. New chains now start accounts at level zero and rely on configured minting-group membership plus natural `blocksMinted` progression for level growth, while the runtime account-level system and reward bins remain available after accounts mint enough blocks.

### 2026-04-25 - core: allow group-member level-zero minting

Changed Qortium so a level-zero account that belongs to a configured minting group can create a reward-share and mint valid blocks, while block timing and chain-weight calculations use a minimum minting weight of one to avoid divide-by-zero behavior without pretending the account has gained a higher level. The baseline configuration now permits level-zero minting and reward-share creation, and online-account level reporting ignores unknown or ineligible reward-share keys instead of treating them as level zero.

### 2026-04-24 - core: use baseline fee and reward-share rules from genesis

Changed Qortium so the inherited historical schedules for standard transaction fees, name registration fees, and reward-share account limits are collapsed to Qortium's baseline values from timestamp zero, mirrored the same baseline into test chain configs, and updated the related tests so new chains start directly with a 0.01 QORT transaction fee, a 1.25 QORT name fee, and six reward shares per minting account, while reward-share recipients receive only their QORT payout percentage instead of also gaining `blocksMinted` progress or account-level increases from the minter's online reward-share.

### 2026-04-24 - core: remove stale Qora legacy remnants

Changed Qortium so the remaining legacy Qora wording and dead compatibility hooks are removed from the active baseline, including the obsolete broken-MD160 address mode, the final QORA migration table cleanup statement, and old test logging categories that still pointed at `org.qora` package names, leaving new chains with the current address format and cleaner fork-oriented defaults.

### 2026-04-24 - core: remove legacy QORA migration rewards

Changed Qortium so new chains no longer carry Qortal's legacy QORA holder reward migration system, removed the special QORA marker assets and imported QORA balances from the main and test chain configs, removed the reward-distribution code and repository state that tracked QORT-from-QORA payouts, and updated reward tests to use the normal account-level and admin reward flow without a QORA carryover bucket.

### 2026-04-24 - core: remove Qortal historical block fixes

Changed Qortium so fresh chains no longer apply Qortal's old hardcoded balance and name repair patches at inherited block heights, removed the historical patch classes and balance-delta files, removed the Qortal-specific checkpoint from the main chain config, and made checkpoint handling safe for fork configs that do not define checkpoints so Qortium is no longer tied to Qortal mainnet repair history.

### 2026-04-24 - core: allow arbitrary fee or mempow from genesis

Changed Qortium so ARBITRARY and QDN publish transactions can use either a normal sufficient fee or a zero-fee MemoryPoW nonce from genesis, removed the inherited optional-fee rollout trigger, and kept the broader MemoryPoW transaction timestamp untouched for the remaining message and publicize transaction rules.

### 2026-04-24 - core: remove account flags

Changed Qortium so the inherited account flag system is removed after founder privileges stopped using it, including the genesis-only flag transaction, the stored account flag field, flag transfer behavior, and the remaining no-op genesis entries, leaving account levels, group membership, and explicit chain records as the active ways to represent account status.

### 2026-04-24 - core: remove founder seed data

Changed Qortium so the inherited founder flag seed data is no longer included in the main chain, testnet, or mirrored test-chain genesis configs, updated the testnet setup notes to use reward shares and explicit account levels instead of founder flags, and renamed the remaining founder-focused reward fixture so it now describes the admin replacement reward behavior that is actually being tested.

### 2026-04-24 - core: remove founder privilege behavior

Changed Qortium so founder flags no longer grant a special effective minting level or a separate reward-share limit, leaving account level and the normal timestamp-based reward-share cap as the only active rules for those paths, and removed the inherited founder-only config fields from the main chain, testnet, and mirrored test-chain configs while updating tests to rely on explicit account levels instead of founder status.

### 2026-04-24 - core: use admin reward replacement from genesis

Changed Qortium so the reward path that replaced founder leftover rewards with the current minter-admin and dev-admin replacement model now applies from genesis, removed the inherited activation height from the main chain and mirrored test chain configs, and updated reward tests so founder flags no longer create a special block reward bucket while the existing admin split remains unchanged for now.

### 2026-04-20 - core: use V3 online accounts PoW from genesis

Changed Qortium so the online-accounts proof-of-work and timestamp cadence no longer preserve the inherited rollout from older settings to harder proof-of-work and then later lower-cost proof-of-work, collapsed that logic to the latest 10-minute online-account window and low-cost V3 MemoryPoW difficulty from genesis, removed the old timestamps from the main chain and mirrored test chain configs, and updated the online-accounts test to validate the new single baseline instead of forcing the obsolete pre-transition modulus path.

### 2026-04-20 - core: use minting group rules from genesis

Changed Qortium so minting-group membership is the baseline minting rule from genesis, removed the inherited temporary name-check rollout and later group-check activation triggers, updated block processing and online-account validation to use the minting-group path directly, and adjusted the test-chain genesis data so the default fork baseline includes a dedicated minting group from block 1.

### 2026-04-20 - core: remove ignoreLevelForRewardShareHeight trigger

Changed Qortium so minting level no longer gates ordinary minting or reward-share creation, removed the later trigger that had switched the chain onto that model, and kept the remaining name and minting-group rules as the live restrictions instead so the fork now treats group-based minting eligibility as the long-term baseline instead of preserving a later level-ignoring transition height.

### 2026-04-20 - core: remove onlineAccountMinterLevelValidationHeight trigger

Changed Qortium so the inherited online-account rule that rejects level-zero reward-share minters now applies from genesis until the later point where reward-share level is deliberately ignored again, and removed the separate activation height from the main chain and mirrored test chain configs so online-account block building and validation no longer preserve that extra historical branch.

### 2026-04-20 - core: remove transfer privs disable window

Changed Qortium so the temporary transfer-privileges freeze tied to the old penalty-fix intervention window is gone, removed the related start and end timestamps from the main chain and mirrored test chain configs, and left ordinary transfer-privs validation to follow the remaining stable rules instead of a historical February 2024 shutdown period.

### 2026-04-20 - core: remove rewardshare disable window

Changed Qortium so the temporary reward-share shutdown window is gone, removed the related disable and re-enable heights from the main chain and mirrored test chain configs, and left reward-share creation and cancellation to follow the remaining long-term validation rules instead of a historical block-height pause that had been inserted during later intervention work.

### 2026-04-20 - core: remove unconfirmableRewardSharesHeight trigger

Changed Qortium so reward-share transactions and transferred-privilege transactions are now blocked during the batch reward online-account capture and distribution window whenever batch rewards are active, instead of waiting for a separate later trigger height, and removed the related trigger from the main chain and mirrored test chain configs so that protection now follows the batch reward system directly.

### 2026-04-20 - core: remove rewardShareLimitTimestamp trigger

Changed Qortium so the extra inherited rule that reserved one reward-share slot for a self-share after a later timestamp is gone, leaving only the ordinary maximum reward-share cap in place for non-founder accounts, and removed the related trigger from the main chain and mirrored test chain configs so reward-share creation no longer depends on that additional policy cutoff.

### 2026-04-20 - core: use V2 reward shares from genesis

Changed Qortium so the fork no longer carries the old two-stage minting reward schedule, collapsed the account-level share table to the later V2 percentages from genesis, fixed the legacy QORA-holder reward share to its reduced 1% baseline from genesis too so the reward pool stays internally consistent, removed the old transition config from the main chain and mirrored test chain configs, and updated the reward tests to match the new single baseline instead of orphaning across the inherited activation boundary.

### 2026-04-20 - tests: fix batch reward minted-block assertions

Changed the batch reward test so it now measures Alice's minted-block count relative to the seeded starting value provided by the test chain's genesis `ACCOUNT_LEVEL` transactions instead of assuming pre-seeded accounts always start from zero minted blocks, which keeps the test aligned with the earlier `blocksMinted` seeding cleanup.

### 2026-04-20 - core: remove blocksMintedAdjustment state

Changed Qortium so the old split between real minted blocks and synthetic minted-block adjustments is gone, folded that synthetic progress into ordinary `blocksMinted` for genesis account-level bootstrapping and transferred privileges, removed the adjustment field from account state, lite-node account messages, sponsorship and mintership reports, and transfer-privs history, and removed the related trigger from the main chain config and mirrored test chain config so account level recalculation now always uses one consistent minted-block total.

### 2026-04-20 - core: remove fixBatchRewardHeight trigger

Changed Qortium so the later batch-reward compatibility gate is gone and the batch reward, share-bin, and minted-block accounting paths now follow the existing minting-group membership rules directly instead of preserving a separate later activation height, and removed the related trigger from the main chain config and mirrored test chain configs so the batch reward system no longer carries that extra historical branch.

### 2026-04-20 - core: remove shareBinFix trigger

Changed Qortium so minting reward share bins always use the corrected level-to-bin lookup from genesis instead of preserving the older off-by-one behavior that shifted even-numbered levels into the next reward bin until a later trigger height, and removed the related trigger from the main chain config and mirrored test chain configs so reward distribution no longer depends on that inherited compatibility branch.

### 2026-04-20 - data: remove blocksMintedPenalty state

Changed Qortium so the old blocks-minted penalty field and its remaining plumbing are fully gone, removed the stored account column, the lite-node account message field, the penalty-specific API endpoints and models, the dead penalty values from sponsorship and mintership reports, and the last unused penalty-fix config and test-fixture leftovers, which completes the cleanup after the earlier behavior-only removal and leaves the fork without any leftover self-sponsorship penalty state.

### 2026-04-20 - core: remove blocksMintedPenalty behavior

Changed Qortium so the remaining historical penalty value no longer affects founder minting privileges, reward-share eligibility, effective minting level, transfer-privs validation, account level recalculation, or poll vote weighting, while deliberately leaving the stored penalty field and related reporting/state plumbing in place for now so behavior is removed first without yet changing the underlying data model.

### 2026-04-20 - core: remove selfSponsorshipAlgoV3Height trigger

Changed Qortium so the final historical self-sponsorship penalty sweep no longer exists as a special one-time block event, removed the related trigger and the last remaining self-sponsorship snapshot plumbing from the main chain config and mirrored test chain configs, dropped the V3-only cleanup code and tests, and removed the temporary reward-share confirmation freeze tied to that inherited intervention window because a new-chain fork does not need to preserve the final retrospective sweep.

### 2026-04-20 - core: remove selfSponsorshipAlgoV2Height trigger

Changed Qortium so the second historical self-sponsorship penalty sweep no longer exists as a special one-time block event, removed the related trigger and V2-only snapshot/config plumbing from the main chain config and mirrored test chain configs, dropped the V2-only cleanup code and tests, and removed the temporary V2-era freezes on asset transfers, name registration, and reward-share confirmation because a new-chain fork does not need to preserve that inherited anti-abuse intervention window.

### 2026-04-20 - core: remove selfSponsorshipAlgoV1Height trigger

Changed Qortium so the first historical self-sponsorship penalty sweep no longer exists as a special one-time block event, removed the related trigger from the main chain config and mirrored test chain configs, and dropped the V1-only cleanup code and tests because a new-chain fork does not need to preserve that inherited retrospective run.

### 2026-04-20 - core: remove atValidateHeight trigger

Changed Qortium so AT deployment now depends only on structural validity instead of preserving the later upstream code-hash allowlist that restricted deployments to a curated set of approved AT programs, and removed the related trigger from the main chain config and mirrored test chain config so any structurally valid AT can be deployed from genesis.

### 2026-04-20 - core: remove adminQueryFixHeight trigger

Changed Qortium so group admin lookups always use the correct address-specific repository query instead of preserving the older upstream fallback that could return the wrong admin row for a group and corrupt cached admin references during orphaning, removed the related trigger from the main chain config and mirrored test chain configs, and tightened the group orphaning tests to verify the right admin reference is restored.

### 2026-04-20 - core: remove nullGroupMembershipHeight trigger

Changed Qortium so null-owned groups always use the approval-based membership rules instead of preserving the older upstream split where invites could bypass approval while kicks and bans were blocked until a later trigger height, and removed the related trigger from the main chain config and mirrored test chain configs so the null-owner governance model applies from genesis.

### 2026-04-20 - core: remove cancelSellNameValidationTimestamp trigger

Changed Qortium so cancel-sell-name transactions always require the target name to be actively for sale instead of preserving the older upstream exception that could let duplicate sale cancellations validate after the sale had already been removed, and removed the related trigger from the main chain config and mirrored test chain configs so the stricter rule applies from genesis.

### 2026-04-20 - core: remove chatReferenceTimestamp trigger

Changed Qortium so optional chat reply references are treated as part of the baseline CHAT transaction format instead of preserving the older upstream split between pre-reference and post-reference chat serialization, removed the related trigger from the main chain config and mirrored test chain configs, and kept the existing nullable chat-reference storage and search behavior available from genesis.

### 2026-04-20 - core: remove feeValidationFixTimestamp trigger

Changed Qortium so reward-share transactions always enforce the corrected fee-balance rule from genesis instead of preserving the older upstream exemption that let an initial self-share skip the normal “can this declared fee actually be paid” check, while keeping the existing zero-fee self-share behavior and removing the related trigger from the main chain config and mirrored test chain configs.

### 2026-04-20 - core: remove disableReferenceTimestamp trigger

Changed Qortium so transaction references are treated as a baseline fixed-size field instead of preserving the older upstream switch from strict last-reference matching to relaxed validation, removed the related trigger from the main chain config and mirrored test chain configs, and simplified transaction validation so any non-null 64-byte reference now follows the same rule from genesis.

### 2026-04-19 - core: remove transactionV5Timestamp trigger

Changed Qortium so transaction version 5 is treated as the baseline instead of preserving the older upstream switch from version 4 to version 5, removed the related trigger from the main chain config and all mirrored test chain configs, and cleaned up the arbitrary transaction and message-building paths so they now follow the baseline version rules directly.

### 2026-04-19 - core: remove calcChainWeightTimestamp trigger

Changed Qortium so chain-weight comparisons always use the same shared block range instead of preserving the older upstream rule that could keep counting extra blocks on a longer chain, and removed the related trigger from the main chain config and all mirrored test chain configs so peer sync decisions now follow the cleaner baseline behavior everywhere.

### 2026-04-19 - core: remove newBlockSigHeight trigger

Changed Qortium so block minter signatures always use the full previous block signature instead of preserving the older upstream split behavior that only used the first half of the parent signature, and removed the related trigger from the main chain config and all mirrored test chain configs so the fork starts with the stronger baseline rule everywhere.

### 2026-04-19 - core: remove atFindNextTransactionFix trigger

Changed Qortium so ATs always use the corrected “find the next transaction after this timestamp” behavior instead of preserving the old upstream off-by-one compatibility branch, and removed the related trigger from the main chain config and all mirrored test chain configs because a new-chain fork does not need to replay that historical bug.

### 2026-04-20 - core: allow multiple names from genesis

Changed Qortium so accounts can own multiple names from genesis instead of preserving the old one-name-per-account transition height, made primary-name bookkeeping active from genesis for name registration, rename, buy, and orphan flows, removed the dead `oneNamePerAccount` config flag and the old one-time primary-name migration hook, and updated chat-name lookups and naming tests to use the primary-name model as the baseline behavior.

### 2026-04-19 - network: move initial peers into settings

Changed Qortium so the initial peer list now comes from an optional
`initialPeers` array in `settings.json` instead of shipping built-in Qortal
seed nodes, which keeps first-run and bootstrap-created peer lists under the
operator’s control while still preserving the existing behavior of only seeding
peers when the local peer database is empty.

### 2026-04-19 - core: disable automatic bootstrap by default

Changed Qortium so automatic bootstrap recovery is off unless an operator
explicitly turns it on and provides bootstrap hosts in `settings.json`,
removed the built-in upstream bootstrap host defaults, made missing-host
bootstrap requests fail immediately instead of entering a broken retry path,
and kept the inherited manual/bootstrap path available only when someone has
deliberately configured it.

### 2026-04-19 - core: disable automatic updates by default

Changed Qortium so automatic updates are off unless an operator explicitly
turns them on and provides update mirror URLs in `settings.json`, which stops
the fork from shipping upstream Qortal update endpoints as defaults while still
leaving the inherited manual opt-in update flow available until a better
Qortium-specific update process is designed.

### 2026-04-19 - docs: add Qortium changelog baseline

Added the main human-readable Qortium change log, documented what Qortium is
and what the early goals of the fork are, and set the basic rule that each
future Qortium commit should add one plain-language entry that matches the git
commit message so people can follow the project history without reading code.
