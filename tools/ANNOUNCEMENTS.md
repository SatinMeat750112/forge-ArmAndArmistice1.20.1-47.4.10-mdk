# Announcement Setup

/adminmenu > Announcement Setup. Click Type or Delivery to cycle available choices. Enter up to 1024 characters. Admin Only sends chat only to operators (permission 2+); System and Announcement send labeled chat to everyone; Hint sends an actionbar message to everyone.

One-time uses Send once now. Repeat saves an entry with a 5–86400 second interval (game ticks at 20 TPS), first firing after one interval. Restart, Backup, Item Clear save event listeners. Saved announcements lists persistent entries with Remove controls. Maximum 128 saved entries per world. Operator permissions are rechecked on every server request. No messages are configured by default.

Server Restart listeners automatically run on graceful server stopping, including shutdowns: Minecraft does not know whether an external launcher will restart it. For advance notifications, a server script can run /adminannounce restart. Backup and Item Clear are notification hooks because this mod has no backup/clear scheduler: after the real operation, call /adminannounce backup or /adminannounce item_clear from the responsible script/plugin. These commands only announce; they do not perform operations. Java integrations can call Announcements.fire(server, trigger).

Repeat schedules reset their countdown after a server restart; saved entries remain. Missed intervals are not replayed. Other online operators see updates after reopening the editor. Source/API review only; no build/gameplay tests run. Restart client/server after rebuilding.
