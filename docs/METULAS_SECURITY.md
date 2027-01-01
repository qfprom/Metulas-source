# Metulas v14: security notes for the developer

Private. For the developer of Metulas (stormie) only. Please do not share or post this without asking.

Status: based on reading the decompiled code of the Quest APK (v14). Nothing was tested live. No broker or server was contacted, and no message, account or backup was read. If something here is based on a misreading, tell me and I will correct it.

## Summary

Metulas is a well-built app in several places. The backup encryption uses strong, standard settings. The main problems are in the network design. Chat, calls and presence run over public MQTT test brokers without TLS or login. Sender identity is not checked. Backups are stored on those same public brokers, and the minimum backup password length is 4 characters. The in-app browser also grants web pages every permission they ask for. Each of these can be fixed, and suggestions are below.

## Findings

### 1. Traffic uses plain MQTT on public brokers

- What the code does: friends, chat, calls, voice, screen share, presence and profile pictures are sent through three public MQTT brokers on port 1883 (test.mosquitto.org, broker.emqx.io, broker.hivemq.com). No TLS, no login.
- Evidence: `o/P1/P1.java:31`; subscriptions in `o/e2.1/e2.1.java:30-34`. The MQTT socket in `o/O1` does not use the TLS factory (checked by search, not every line read).
- Effect: anyone on the path, or using the brokers, can see who talks to whom, IP addresses and ports, and message content. Chat text is base64, which is encoding, not encryption.
- Suggested fix: MQTT over TLS (port 8883) with certificate checks. Better: your own broker with login. For chat and voice, add end-to-end encryption so the broker cannot read content.

### 2. Sender identity is not checked

- What the code does: the sender id and name are read from the message text (`parts[1]`, `parts[2]`, `o/T4/T4.java:756-776`). Chat messages (`T4.java:823`) are not signed or checked against the sender.
- Effect: a message can claim to come from a friend.
- Suggested fix: sign each message or presence update with a key tied to the account, and check it on receipt. Reject unsigned messages from known contacts.

### 3. Backups are public, and the password minimum is low

- What the code does: the backup is encrypted with AES-256-GCM, with a key from PBKDF2-HMAC-SHA256 at 120000 rounds (`o/T4/T4.java:557-565`, cipher at `T4.java:1453`). The encrypted blob is published as a retained message on the public brokers (`T4.java:1479`, topic `metulas/v7/vault/<id>`). The topic id is the first 12 bytes of SHA-256 of `metulas_vault_id:` plus the lower-case user name (`T4.java:331-343`). The key salt is also derived from the name (`T4.java:559-565`). The minimum password is 4 characters (`T4.java:2246`).
- Effect: the cipher and KDF are sound, but the encrypted blob is public, and the salt is not secret. With a 4-character password, the blob could be checked against guessed passwords offline. Any user who picks a short password is exposed.
- Suggested fix:
  - raise the minimum to at least 12 characters, with a strength check;
  - use a random salt per account, stored with the account;
  - do not publish backups to public brokers. Store them on a server the user controls, or let users export them.

### 4. In-app browser grants every permission

- What the code does: `onPermissionRequest` grants every permission a page asks for, without a prompt (`o/a0.1/a0.1.java:63-68`).
- Related, not yet checked: the browser sets mixed-content mode 2 (`o/f0.1/f0.1.java:408`) and adds a JavaScript bridge named `MetulasXR` (`f0.1.java:416`). I did not check which pages can reach the bridge or what it exposes.
- Effect: any page the user opens can use the camera and microphone without asking.
- Suggested fix: ask for each permission on first use. Block mixed content. Limit or remove the JavaScript bridge, or allow it only for trusted pages.

### 5. ApkProvider has no path check (exposure unknown)

- What the code does: `openFile` and `query` build a file from the URI path with no check that it is an app file (`com/stormwiwormpi/metulas/ApkProvider/ApkProvider.java:53-62`). Opening is read-only.
- Open question: this matters only if the provider is exported, or other apps can get URI grants. The binary manifest of the APK was not available to me, so I could not confirm.
- Suggested fix: limit the provider to one known file or cache folder, and check the URI against an allow-list. Set `exported="false"` unless another app needs it. If you tell me the manifest, I can check this.

### 6. Every client subscribes to all presence, picture and backup topics

- What the code does: on connect, each client subscribes to `metulas/v5/users/+`, `metulas/v5/pfp/+` and `metulas/v7/vault/+` (`o/e2.1/e2.1.java:30-32`).
- Effect: every client receives all users' presence, pictures and encrypted backups, not only its friends'. This makes finding 3 more exposed.
- Suggested fix: subscribe only to the user's friends' topics, and move backups to a separate, non-shared path.

## What is good

- AES-256-GCM with a fresh random 12-byte IV from `SecureRandom` (`o/T4/T4.java:1452-1453`).
- PBKDF2 at 120000 rounds for the backup key.
- Duplicate messages are dropped by id (`o/T4/T4.java:761-769`).
- The file provider opens files read-only.

## Not checked

- Live behaviour, brokers, servers or devices.
- The binary manifest of the APK (finding 5).
- The accounts package (`o/a2.1`), beyond the parts touching vault and AES.
- Whether the public repository matches the APK.
- Which pages can reach the browser bridge (finding 4).

I am happy to go through any point, or check a fix against the code if you share one.
