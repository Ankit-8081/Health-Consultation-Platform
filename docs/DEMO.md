# Demo script (about 6 minutes)

Open `http://localhost:8080/health-consult/`. Every demo account uses the password `Password@123`.

| Role | Email |
|---|---|
| Patient | `priya@health.example` (also `arjun@`, `neha@`) |
| Professional | `asha@health.example` (also `rohan@`) |
| Admin | `admin@health.example` |

Tip: use three browser profiles (or one normal and two private windows) so you can stay logged in as all three roles.

## 1. Patient books (1 min)
1. Log in as Priya. The dashboard shows real counts.
2. Click **Book new consultation**, pick Dr. Asha Verma, a date and a free slot, enter a reason and confirm.
3. Open **My Appointments** and see the booking. Mention: row locking and a unique key stop double booking.

## 2. Professional treats (1.5 min)
1. Log in as Dr. Asha. Today's queue and counters on the dashboard are live.
2. Open **Consultations**, choose Priya's appointment, write advice and a prescription, add private notes and a follow-up date. Save.
3. Point at the Tomcat log: a `Notification:` line shows the patient was told. Open the patient's records from the same page. Mention: allowed only because they share an appointment, and the view is written to the audit log.

## 3. Patient reads (1 min)
1. Back as Priya, open **Medical Advice**: advice, prescription and follow-up are there. The private notes are not.
2. Open **Health Records**, add an allergy, delete it again.
3. Open **Profile**, change the phone number and save.

## 4. Admin controls (1.5 min)
1. Log in as the admin. Dashboard shows real totals and recent activity.
2. **Users**: search for "Neha", deactivate her, then try to log in as Neha in a private window (refused). Reactivate her.
3. Create a new professional (name, email, licence number, temporary password). They start as **pending**: open **Doctor verification**, approve them (or reject with a reason) and mention that patients cannot book an unverified doctor.
4. **Appointments**: cancel one booking. **Settings**: change the slot length. **Analytics**: show the VIEW_RECORDS counter going up.

## Extra: messaging (1 min)
Priya: **Messages** -> start a conversation with Dr. Asha (needs a shared appointment) -> send "Can I reschedule?". Dr. Asha: dashboard shows the unread messages (Arjun already wrote one) -> **Messages** -> reply. Patient refreshes and sees the reply.

## Extra: lock-out (30 seconds)
In a private window enter a wrong password for `neha@health.example` five times. The sixth try, even with the right password, says to wait 5 minutes.

## 5. Engineering points (1 min)
- Layers: filter, servlet, service, DAO, database. Tests run without a database.
- Security: BCrypt, prepared statements, role filter, CSRF filter, output escaping.
- Reminder thread: runs every minute, stops cleanly when Tomcat stops (see the Tomcat log).
- CI: GitHub Actions runs `mvn verify` on every pull request.

## If something goes wrong
- Page shows 403 after a long idle time: the session expired, log in again.
- Icons or fonts missing: the demo machine has no internet (they load from a CDN).
- Tomcat will not start: read `logs/catalina.out`, the first error line says why.
