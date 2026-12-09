PROJECT: MASJID-E-AHLEBAITH – COMPLETE ANDROID APPLICATION

Act as a senior Android application developer, UI/UX designer, Kotlin expert, Firebase architect, security engineer, and Google Play publishing specialist.

I want you to design and develop a complete, production-ready Android application named:

Masjid-e-ahlebaith

App Category: Masjid / Islamic Community Application

The application must have a premium, elegant, modern, beautiful Islamic design. Do not create a basic-looking application. Focus heavily on UI/UX, typography, animations, transitions, visual hierarchy, accessibility, and performance.

IMPORTANT: I want the complete working application, not just a prototype, mockup, or static UI.

1. TECHNOLOGY STACK

Use the following technologies:

Android application

- Programming language: Kotlin.
- UI framework: Jetpack Compose.
- Material Design 3.
- Architecture: MVVM.
- Kotlin Coroutines and Flow.
- Navigation Compose.
- Dependency Injection: Hilt.
- Gradle Kotlin DSL.
- Minimum SDK: Android 8.0 (API 26), unless a dependency requires otherwise.
- Target SDK: Latest Google Play required SDK.
- Use clean, modular, maintainable architecture.

Backend

Use ONLY Google Firebase services.

Allowed:

- Firebase Authentication.
- Cloud Firestore.
- Firebase Cloud Messaging.
- Firebase Cloud Functions, only where necessary and available within the free-tier limits.

STRICT RESTRICTIONS:

- DO NOT use Supabase.
- DO NOT use MongoDB.
- DO NOT use MySQL.
- DO NOT use PHP hosting.
- DO NOT use another backend service.
- DO NOT use Firebase Storage.
- Do not introduce paid third-party backend services.

Use Firestore for application data and metadata.

For gallery images and banner images, use externally hosted HTTPS image URLs. Make image hosting configurable through the admin panel. Do not assume Firestore can store image files directly.

The application should be designed to operate within Firebase free-tier quotas wherever possible.

2. PREMIUM ISLAMIC UI/UX DESIGN

Create a visually stunning Islamic application.

Design direction:

- Premium Islamic architecture-inspired interface.
- Elegant emerald green.
- Deep forest green.
- Warm ivory.
- White backgrounds.
- Subtle gold accents.
- Very light beige surfaces.
- Sophisticated Islamic geometric patterns.
- Beautiful mosque-inspired decorative elements.

Suggested color palette:

- Primary: #126B50
- Secondary: #1D8A68
- Deep Green: #073F32
- Gold: #C6A15B
- Background: #F8F7F2
- Surface: #FFFFFF
- Text Primary: #18231F
- Text Secondary: #758078

Typography:

- Use Poppins or another premium readable font for English.
- Use Noto Nastaliq Urdu or another appropriate Urdu font for Urdu text.
- Use an elegant Arabic-compatible font for Arabic content.
- Maintain excellent readability.

Design requirements:

- Beautiful gradients used selectively.
- Smooth animations.
- Animated icons.
- Elegant cards.
- Rounded corners.
- Subtle shadows.
- Beautiful loading animations.
- Smooth screen transitions.
- Animated bottom navigation.
- Skeleton loading effects.
- Pull-to-refresh.
- Beautiful empty states.
- Attractive error screens.

Use high-quality mosque imagery and Islamic visual elements.

IMPORTANT:
The entire Android application must support LIGHT THEME ONLY.

Do not implement dark mode or automatic dark theme switching.

3. MULTIPLE SPLASH SCREENS

Implement the following splash sequence:

Splash 1: Android system splash

Use the official Android SplashScreen API.

Display:

- Application logo.
- Application name: Masjid-e-ahlebaith.

Splash 2: Organisation splash

Display the organisation name:

GAZI

Use elegant typography and a beautiful animated background.

Splash 3: Main mosque splash screens

Create three separate mosque-themed animated visual screens representing the three main masjids.

Each screen should:

- Display the respective mosque name and image.
- Have smooth fade-in and zoom animations.
- Use beautiful Islamic decorative elements.
- Transition smoothly to the next screen.

Make mosque names and images configurable from the admin panel.

Avoid excessively long splash sequences. Provide a setting to enable or disable the secondary splash screens.

After the splash sequence, navigate to the authentication screen if the user is not logged in.

If the user is already authenticated, navigate to Home.

4. AUTHENTICATION SYSTEM

Create a premium login and registration experience.

Login screen

Allow users to log in using:

- Email address and password.
- Username and password.

Sign-up screen

Display the following options:

1. Continue with Google.
2. Sign up with Email.

Email registration fields:

- Full name.
- Unique username.
- Email address.
- Password.
- Confirm password.

Username should work similarly to Instagram usernames.

Requirements:

- Username must be unique.
- Validate email format.
- Password and confirm password must match.
- Provide password visibility toggle.
- Display clear validation errors.
- Provide forgot password functionality.
- Keep the interface attractive and simple.

Google authentication must use Firebase Authentication and Google Sign-In.

Do not require OTP verification.

IMPORTANT SECURITY REQUIREMENT:

For username/password login, implement secure username-to-email resolution using a trusted Firebase backend or another secure Firestore-backed design.

Never expose password credentials in Firestore.

Never store plaintext passwords.

Never allow users to modify their own admin roles.

Create separate user and administrator permissions.

5. HOME SCREEN

Create an impressive Home screen.

Top section:

- Greeting message.
- User profile image.
- Notification icon.
- Application logo or mosque branding.

Home banner slider

Add an animated horizontal image banner slider.

Requirements:

- Multiple banner images.
- Automatic slider.
- Manual swipe.
- Smooth transitions.
- Rounded corners.
- Clickable banners.
- Banner title and optional description.
- Admin can add, edit, delete, and reorder banners.

Home sections

Include:

- Welcome message.
- Organisation introduction.
- Main mosque information.
- Today's prayer information.
- Next prayer countdown.
- Important announcements.
- Upcoming Islamic events.
- Latest gallery images.
- Donation section.
- Quick access buttons.

Make the home screen scrollable and visually attractive.

All home content should be dynamically managed through Firestore.

6. BOTTOM NAVIGATION

Create a beautiful animated bottom navigation bar containing exactly five main sections:

1. Home
2. Prayer
3. Gallery
4. Donate
5. More

Requirements:

- Beautiful icons.
- Animated active indicator.
- Smooth navigation.
- Proper selected and unselected states.
- Maintain navigation state when switching tabs.
- Use premium Islamic styling.

7. PRAYER TIMINGS SCREEN

Create a dedicated Prayer screen.

Display all five daily prayers:

- Fajr
- Dhuhr
- Asr
- Maghrib
- Isha

For each prayer display:

- Adhan time.
- Jamaat time.
- Prayer name.
- Appropriate icon.
- Remaining time until next prayer.

Also display:

- Current date.
- Islamic date.
- Next prayer countdown.
- Today's prayer timetable.

Adhan audio

Include five separate Adhan audio tracks bundled internally in the Android application.

Requirements:

- Offline audio playback.
- Play and pause controls.
- Volume control.
- Individual Adhan audio selection.
- Proper audio lifecycle management.
- No unnecessary background playback.

Use properly licensed audio recordings or recordings supplied by the organisation.

Prayer timetable management

Administrators must be able to:

- Update prayer timings.
- Update Jamaat timings.
- Update Adhan settings.
- Add special prayer announcements.
- Update Friday prayer timings.

Changes should sync from Firestore.

IMPORTANT:
Do not hardcode prayer times.

Prayer timings must be configurable by the administrator.

Show the timezone as Asia/Kolkata by default, but make it configurable.

8. GALLERY SCREEN

Create a beautiful wallpaper-style Islamic gallery.

The interface should resemble a premium wallpaper application.

Features:

- Grid layout.
- Two or three columns depending on screen size.
- High-quality image previews.
- Smooth image loading.
- Full-screen image viewer.
- Pinch-to-zoom.
- Swipe between images.
- Favourite images.
- Share image.
- Download image to device, subject to permissions.
- Image categories.
- Search functionality.

Possible categories:

- Masjid.
- Islamic Architecture.
- Quranic Verses.
- Islamic Quotes.
- Religious Events.
- Organisation Activities.
- Wallpapers.

Administrators should be able to:

- Add image URLs.
- Edit image details.
- Delete images.
- Add categories.
- Manage image order.
- Set featured images.

Do not use Firebase Storage.

Use external HTTPS image URLs and Firestore metadata.

9. DONATION SCREEN

Create a professional and trustworthy donation interface.

Show:

- Masjid donation information.
- Donation purpose.
- UPI payment information.
- QR code.
- Donation instructions.

Primary UPI ID:

ahelesunnatwal@ucobank

Display the following payment options where supported:

- Google Pay.
- PhonePe.
- Other UPI applications.

Requirements:

- Generate a properly formatted UPI payment intent.
- Allow users to enter a donation amount.
- Allow users to select a donation purpose.
- Display the mosque UPI ID.
- Allow users to copy the UPI ID.
- Show a payment confirmation information screen.

Suggested donation purposes:

- Masjid maintenance.
- Electricity and water expenses.
- Religious activities.
- Charity.
- General donations.

IMPORTANT PAYMENT SECURITY:

Do not claim that a payment was successful merely because the UPI application was opened.

Do not fabricate payment confirmations.

Only display verified payment status when a trusted payment-provider integration or administrator-confirmed reconciliation is available.

Make the UPI ID configurable from the admin panel.

10. MORE SECTION

Create a premium More screen.

Include:

1. Contact Us.
2. English Calendar.
3. Urdu / Islamic Calendar.
4. Settings.
5. About Us.
6. Privacy Policy.
7. Terms and Conditions.
8. Share Application.
9. Rate Application.

Use attractive individual cards with icons.

11. CONTACT US SCREEN

Create a complete contact screen.

Top section

Display:

- Masjid name.
- Full masjid address.
- Contact phone number.
- Email address.
- Office details.

All contact information must be editable from the admin panel.

Google Maps

Below the address, display a small interactive map.

Use Google Maps SDK or Maps Compose.

Show the mosque's exact configured location with a marker.

Add:

- Open in Google Maps.
- Get Directions.

The map should not take up the entire screen.

Inquiry form

Create an inquiry form with:

- Full name.
- Mobile number.
- Email address.
- Subject.
- Message.

Provide two actions:

Action 1: Share Inquiry

When clicked:

- Generate an attractive inquiry image.
- Include all inquiry details.
- Include mosque branding.
- Include organisation name.
- Allow the user to share the generated image using Android Sharesheet or WhatsApp.

Generate the image locally on the Android device.

Action 2: Send Inquiry

When clicked:
Show a recipient selection dialog.

Recipients:

- Maulana.
- Mouzene.
- Trust Member.

After selecting the recipient:

- Submit inquiry to Firestore.
- Store the selected recipient.
- Store the inquiry date and time.
- Display a success message.
- Make the inquiry visible in the admin panel.

Make recipient contact information configurable from the admin panel.

Do not expose private recipient phone numbers to unauthorized users.

12. ENGLISH AND URDU CALENDAR

Create two calendar sections.

English Calendar

- Standard Gregorian calendar.
- Month navigation.
- Date selection.
- Current date indicator.
- Events and announcements.

Urdu / Islamic Calendar

- Hijri calendar.
- Urdu month names.
- Islamic date.
- Urdu-compatible typography.
- Religious events.
- Important Islamic dates.

Use a reliable Islamic calendar implementation.

Allow administrators to configure Hijri date adjustments where necessary.

Do not assume calculated Hijri dates are always identical to local moon-sighting dates.

13. PUSH NOTIFICATIONS

Implement Firebase Cloud Messaging.

Notifications must be manageable through the admin panel.

Admin should be able to send:

- General announcements.
- Prayer reminders.
- Important mosque announcements.
- Islamic event notifications.
- Emergency notices.

Targeted notifications

A particularly important requirement:

Admin must be able to send notifications to selected users only.

Implement:

- All users.
- Selected individual users.
- Multiple selected users.
- User search.
- Username search.
- Notification history.

Do not make targeted notification delivery dependent on a publicly accessible client-side function.

Use secure Firebase Cloud Functions or another trusted Firebase-backed server-side mechanism where necessary.

Validate administrator permissions before sending.

Keep notification tokens private and secure.

Show notification title, message, date, time, and delivery status where available.

14. SETTINGS SCREEN

Include:

- Edit profile.
- Change username.
- Change password.
- Notification preferences.
- Favourite gallery images.
- Privacy policy.
- Terms and conditions.
- Logout.
- Delete account.

Use proper confirmation dialogs for sensitive actions.

15. ADMIN PANEL – SINGLE HTML FILE ONLY

Create a separate administrator dashboard.

IMPORTANT:
The entire administrator interface must be contained in ONE HTML FILE.

Filename:

admin.html

Use:

- HTML5.
- Embedded CSS.
- Embedded JavaScript.
- Firebase JavaScript SDK.
- Responsive layout.

Do not create separate CSS or JS files.

Admin login

Create a beautiful login screen.

Admin login fields:

- Username.
- Password.

The admin login screen should have:

- Premium Islamic design.
- Secure login flow.
- Password visibility toggle.
- Validation.
- Logout functionality.

IMPORTANT SECURITY:

Do not hardcode an administrator password inside HTML or JavaScript.

Do not store admin credentials in localStorage.

Do not implement authentication by comparing a username and password in client-side JavaScript.

Use Firebase Authentication and trusted server-side authorization.

The requested single HTML file is for the interface, not for storing secrets or bypassing backend security.

Use Firestore custom roles or Firebase Authentication custom claims to authorize administrators.

Admin dashboard design

Create a modern responsive admin dashboard with a sidebar and top navigation.

Dashboard sections:

1. Dashboard Overview.
2. User Management.
3. Home Banner Management.
4. Gallery Management.
5. Prayer Timings.
6. Adhan Settings.
7. Donation Information.
8. Contact Information.
9. Inquiry Management.
10. Notification Management.
11. Calendar Events.
12. Organisation Information.
13. Mosque Management.
14. Application Settings.

Dashboard overview

Display:

- Total registered users.
- New registrations.
- Total gallery images.
- Total inquiries.
- Pending inquiries.
- Recent announcements.

User management

Display:

- User name.
- Username.
- Email.
- Registration date.
- Account status.

Admin should be able to search and filter users.

Do not expose passwords or authentication secrets.

Inquiry management

Display all submitted inquiries.

Allow admin to:

- View details.
- Filter by recipient.
- Mark as pending.
- Mark as in progress.
- Mark as resolved.
- Add internal notes.

Notification management

Create a notification composer.

Fields:

- Notification title.
- Notification message.
- Target audience.

Target options:

- All users.
- Selected users.

For selected users, display a searchable user list with checkboxes.

Add a Send Notification button.

Send notifications through a trusted Firebase backend.

Mosque management

Allow admin to manage:

- Three main mosque names.
- Mosque images.
- Organisation branding.
- Mosque address.
- Mosque map coordinates.

Admin panel functionality

Every dashboard section must actually work with Firestore.

Do not create buttons that do nothing.

Use loading indicators, validation messages, error handling, confirmation dialogs, and success notifications.

The admin dashboard must work on desktop, tablet, and mobile browsers.

16. FIRESTORE DATABASE STRUCTURE

Design a scalable Firestore database.

Suggested collections:

users
usernames
banners
gallery
galleryCategories
prayerTimings
adhanSettings
donationSettings
contactSettings
inquiries
notifications
notificationHistory
calendarEvents
mosques
organisationSettings
appSettings

For every collection:

- Define document structure.
- Define field types.
- Define permissions.
- Define required indexes.

Use Firestore security rules.

IMPORTANT:

- Users must not access administrator-only information.
- Users must not assign themselves administrator roles.
- Users must not read other users' private information.
- Users must only modify permitted profile fields.
- Only authorized administrators can modify app content.
- Only authorized administrators can send notifications.
- Protect all sensitive information.

Provide complete firestore.rules and firestore.indexes.json files.

17. PERFORMANCE AND QUALITY

The application must:

- Load quickly.
- Support different Android screen sizes.
- Avoid unnecessary network requests.
- Cache images efficiently.
- Handle offline conditions gracefully.
- Display useful error messages.
- Prevent application crashes.
- Use proper lifecycle management.
- Use optimized Compose UI.
- Follow Android accessibility guidelines.

Use:

- Coil for image loading.
- DataStore for appropriate local preferences.
- Room only if genuinely needed.
- Proper state management.
- Repository pattern.

18. GOOGLE PLAY REQUIREMENTS

Prepare the application for Google Play publication.

Include:

- Application ID/package name placeholder.
- App icon.
- Adaptive launcher icon.
- App name.
- Splash screen.
- Privacy policy template.
- Terms and conditions template.
- Permissions declaration.
- Data safety considerations.
- Release build configuration.
- Signed AAB generation instructions.

Do not request unnecessary permissions.

Ensure account deletion is supported and properly handles associated user data.

Do not claim compliance with Google Play policies without checking the applicable requirements.

19. PROJECT DELIVERY REQUIREMENTS

I want the COMPLETE project.

Generate the following:

1. Complete Kotlin Android application source code.
2. All Jetpack Compose screens.
3. All navigation.
4. Firebase Authentication integration.
5. Firestore integration.
6. Firebase Cloud Messaging integration.
7. Admin panel in one admin.html file.
8. Firestore security rules.
9. Firestore index configuration.
10. Required Firebase Cloud Functions source code, if needed.
11. Gradle configuration.
12. AndroidManifest.xml.
13. App icons and required resources.
14. Sample data.
15. Setup documentation.
16. Google Play release instructions.

20. DEVELOPMENT RULES – VERY IMPORTANT

Follow these rules throughout development:

- Do not create only a visual prototype.
- Do not use fake buttons.
- Do not use placeholder functionality where working functionality is requested.
- Do not hardcode prayer timings.
- Do not hardcode admin credentials.
- Do not expose private user data.
- Do not store passwords in Firestore.
- Do not use Firebase Storage.
- Do not use Supabase.
- Do not introduce unnecessary paid services.
- Do not leave major screens unfinished.
- Do not use dummy payment-success screens.
- Do not claim that notifications were sent without confirming backend execution.
- Do not omit security rules.

All important functionality must be connected to Firebase.

If a feature requires an external API key, credentials, Google Maps configuration, payment-provider account, or licensed media, create a clear configuration placeholder and explain exactly how to configure it.

21. FINAL EXPECTED RESULT

Build Masjid-e-ahlebaith as a premium, polished, fully functional Islamic Android application.

The final application should look like a professionally designed application available on Google Play.

The design should be beautiful enough to compete with premium Islamic applications.

The Android app and administrator dashboard must use the same Firebase project and database.

The administrator should be able to control the majority of application content without updating or republishing the Android app.

FIRST:
Create the complete project architecture and development plan.

THEN:
Build the actual Android application and admin panel.

FINALLY:
Test all screens, authentication, Firestore operations, admin permissions, notifications, and navigation.

If the entire project cannot fit in one generation, work module by module while maintaining the same project structure. Never replace completed working modules with incomplete mockups.

Start building the complete Masjid-e-ahlebaith project now.