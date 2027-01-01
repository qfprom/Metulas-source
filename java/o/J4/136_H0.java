// FRAGMENT
// Builds the list of people and chats: contacts of T4 first, then senders of message notifications that have a reply action.
// Suggested name: buildContactList. E4: a id, b name, c handle, d status or last text, e online, f has notification, g notification, h colour index.
public final ArrayList H0() {
    LinkedHashMap result = new LinkedHashMap();
    T4 social = this.d1;
    if (social != null) {
        ArrayList contacts = social.t();
        int count = contacts.size();
        for (int i = 0; i < count; i++) {
            R4 contact = (R4) contacts.get(i);
            E4 entry = new E4();
            entry.a = contact.a;
            String name = contact.b;
            entry.b = name;
            entry.c = a.m("@", name);
            boolean online = contact.b();
            entry.e = online;
            String status;
            if (online) {
                String customStatus = contact.d;
                status = customStatus == null || customStatus.isEmpty() ? "Online" : contact.d;
            } else {
                status = "Offline";
            }
            entry.d = status;
            entry.h = contact.f % 6;
            result.put(contact.a, entry);
            Bitmap avatar = (Bitmap) this.d1.j.get(contact.a);
            if (avatar == null) {
                String contactId = contact.a;
                HashMap avatars = this.G7;
                synchronized (avatars) {
                    boolean known = this.G7.containsKey(contactId);
                    if (!known && this.K3(contactId).isFile()) {
                        Bitmap decoded = BitmapFactory.decodeFile(this.K3(contactId).getPath());
                        if (decoded != null) {
                            this.G7.put(contactId, decoded);
                        }
                    }
                }
            } else {
                HashMap avatarCache = this.G7;
                synchronized (avatarCache) {
                    this.G7.put(contact.a, avatar);
                }
            }
        }
    }
    Iterator iterator = NotifListener.b.iterator();
    while (iterator.hasNext()) {
        StatusBarNotification posted = (StatusBarNotification) iterator.next();
        Notification notification = posted.getNotification();
        if (notification != null && notification.extras != null) {
            String packageName = posted.getPackageName().toLowerCase(Locale.ROOT);
            if (!packageName.contains("messenger") && !packageName.contains("socialplatform") && !packageName.contains("whatsapp") && !packageName.contains("discord")) {
                if (posted.getNotification() == null) {
                    continue;
                }
                if (posted.getNotification().actions == null) {
                    continue;
                }
                Notification.Action[] actions = posted.getNotification().actions;
                int actionCount = actions.length;
                boolean canReply = false;
                for (int j = 0; j < actionCount; j++) {
                    Notification.Action action = actions[j];
                    if (action != null && action.getRemoteInputs() != null && action.getRemoteInputs().length > 0 && action.actionIntent != null) {
                        canReply = true;
                        break;
                    }
                }
                if (!canReply) {
                    continue;
                }
            }
            CharSequence titleText = notification.extras.getCharSequence("android.title");
            CharSequence text = notification.extras.getCharSequence("android.text");
            String title = titleText != null ? titleText.toString().trim() : "";
            if (!title.isEmpty()) {
                E4 existing = (E4) result.get(title);
                if (existing != null) {
                    existing.g = posted;
                    existing.f = true;
                    if (text != null && text.length() > 0) {
                        existing.d = text.toString();
                    }
                } else {
                    E4 added = new E4();
                    added.a = title;
                    added.b = title;
                    added.c = packageName.contains("messenger") ? "Messenger" : "Chat";
                    added.d = text != null ? text.toString() : "Online";
                    added.e = true;
                    added.f = true;
                    added.g = posted;
                    added.h = Math.abs(title.hashCode()) % 6;
                    result.put(title, added);
                }
            }
        }
    }
    return new ArrayList(result.values());
}
