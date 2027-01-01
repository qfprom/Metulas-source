// FRAGMENT
// Sends a chat text: to a contact through T4, otherwise as the quick reply of its message notification. Suggested name: sendChatMessage.
// F7: local texts of chats that are no contacts, as {"me", text}.
public final void I6(String chatId, String text) {
    T4 social = this.d1;
    R4 contact = social == null ? null : social.q(chatId);
    V4 sounds = this.Y0;
    if (contact != null) {
        social.j0(contact, text);
        sounds.g("sv_select.ogg");
        this.R4(this.N3);
        return;
    }
    HashMap localChats = this.F7;
    List chat = (List) localChats.get(chatId);
    if (chat == null) {
        chat = new ArrayList();
        localChats.put(chatId, chat);
    }
    chat.add(new String[]{"me", text});
    ArrayList entries = this.H0();
    int entryCount = entries.size();
    boolean sent = false;
    for (int i = 0; i < entryCount && !sent; i++) {
        E4 entry = (E4) entries.get(i);
        if (!entry.a.equals(chatId)) {
            continue;
        }
        StatusBarNotification posted = entry.g;
        if (posted == null) {
            continue;
        }
        Activity activity = this.X0;
        if (posted.getNotification() == null || posted.getNotification().actions == null) {
            continue;
        }
        Notification.Action[] actions = posted.getNotification().actions;
        for (int j = 0; j < actions.length; j++) {
            Notification.Action action = actions[j];
            RemoteInput[] inputs = action == null ? null : action.getRemoteInputs();
            if (inputs == null || inputs.length == 0 || action.actionIntent == null) {
                continue;
            }
            try {
                Intent intent = new Intent();
                Bundle results = new Bundle();
                RemoteInput input = inputs[0];
                results.putCharSequence(input.getResultKey(), text);
                RemoteInput.addResultsToIntent(inputs, intent, results);
                PendingIntent reply = action.actionIntent;
                reply.send(activity, 0, intent);
                sent = true;
                break;
            } catch (Throwable ignored) {
                // The next action is tried.
            }
        }
    }
    sounds.g("sv_select.ogg");
    if (sent) {
        a.k("Sent reply to ", chatId, this);
    }
    this.R4(this.N3);
}
