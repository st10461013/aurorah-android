# Release notes

## v1.0.0 - Mobile app release
Updates since the prototype (the Task 1 website/wireframes):

**New**
* Native Android app (Kotlin, Jetpack Compose).
* Email/password registration and login with server-side bcrypt password hashing.
* Google single sign-on, verified by the server.
* Volunteer registration, assistance requests and donation pledges saved to the hosted MySQL database through the PHP API shared with the website.
* In-app help system and user guide.
* News feed on the home screen.
* Settings: edit display name, dark mode, notifications, low-data mode.
* Input validation with friendly inline errors.
* GitHub Actions pipeline: unit tests + debug APK build on every push.

**Innovative features added in this version**
1. **Skill-based volunteer matching** - suggests volunteers for open needs by skill and suburb (admin dashboard).
2. **Low-data mode setting** - supports Aurorah's low-bandwidth users (Task 1 accessibility requirement).
3. **Role-based impact dashboard** - live counts of volunteers, open needs and donations for the founder.

**Security / privacy**
* The API enforces POPIA-minded access: only administrators read personal data, tokens are stored hashed and passwords are never logged.

**Also in this release**
* The website was rebuilt and shares the same API and database as the app.

**Not yet included**
* Payment gateway, PDF tax receipts, push notifications.
