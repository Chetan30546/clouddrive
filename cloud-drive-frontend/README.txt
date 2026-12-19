CloudDrive - Phase 1 Frontend

Pages:
- login.html       Login screen
- register.html    Registration screen
- dashboard.html   File dashboard with session-only upload/download/remove demo

Assets:
- css/style.css
- js/script.js

Run:
1. Extract this ZIP.
2. Open the CloudDrive folder in VS Code.
3. Install the Live Server extension.
4. Right-click login.html and choose "Open with Live Server".
5. Create a demo account or use the login screen to open the dashboard.
6. On the dashboard, click "Upload files" to try selecting, downloading or removing files.

Important:
This is a frontend prototype only. It does not create real user accounts or upload files to AWS.
The selected files exist only in the current browser session. Do not enter real passwords.
Phase 2 will add Spring Boot APIs, secure authentication and MySQL.
Phase 3 will integrate private AWS S3 storage.
