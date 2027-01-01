# Jinadasa Hotel POS: backend

Spring Boot API and database for the Jinadasa Hotel point-of-sale system. The React frontend is a separate project in `../Jinadasa-pos/`. In production, this application also serves the frontend, so the counter computer runs one program.

You need Java 17 or later, MySQL 8 and, for building the frontend, Node.js 22 or later.

## Development

1. Create the databases and a MySQL user. Run this as a MySQL administrator, with your own password:

   ```sql
   CREATE DATABASE jinadasa_pos CHARACTER SET utf8mb4;
   CREATE DATABASE jinadasa_pos_test CHARACTER SET utf8mb4;
   CREATE USER 'pos'@'localhost' IDENTIFIED BY 'choose-a-password';
   GRANT ALL PRIVILEGES ON jinadasa_pos.* TO 'pos'@'localhost';
   GRANT ALL PRIVILEGES ON jinadasa_pos_test.* TO 'pos'@'localhost';
   ```

2. Copy `local.properties.example` to `local.properties` and fill in the values. This file holds passwords and is never committed. This PowerShell command makes a value for `JWT_SECRET`:

   ```powershell
   [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
   ```

3. Start the backend with `.\mvnw.cmd spring-boot:run`. It creates the tables and the first owner.
4. Start the frontend as described in its own README, open http://localhost:5173 and sign in as the owner.
5. Remove `OWNER_PASSWORD` from `local.properties`. It is only used when there are no users.

### Sample menu

To try the app with made-up dishes, prices, recipes and photos, use a separate database:

1. Create it as in step 1, with the name `jinadasa_pos_demo`, and give the `pos` user access to it.
2. Use that name in `DB_URL`, set `OWNER_PASSWORD` and start the backend.
3. Run `node scripts/load-sample-menu.mjs`. It also creates a cashier and shows the password.

The script only works when the database name ends in `_demo`. If there is a menu already, it only adds missing photos. The photographers are listed in `scripts/sample-photos/CREDITS.md`. To go back to the real data, change `DB_URL` and restart the backend.

### Tests

The tests use MySQL and **delete everything** in the test database, whose name must end in `_test`:

```powershell
$env:TEST_DB_PASSWORD = 'choose-a-password'
.\mvnw.cmd test
```

## Installing on the counter computer

Build on a development computer:

```powershell
powershell -ExecutionPolicy Bypass -File scripts\build-production.ps1
```

This creates `target\jinadasa-pos.war`, which contains the frontend and backend. Then, on the counter computer:

1. Install Java 17 and MySQL 8. Let MySQL start with Windows.
2. Create the `jinadasa_pos` database and the `pos` user as shown above. The test database is not needed.
3. Create a folder such as `C:\pos` and copy these files into it: `jinadasa-pos.war`, `scripts\backup.ps1`, `scripts\install-tasks.ps1`, and `local.properties.example` renamed to `local.properties`.
4. Fill in `local.properties`. Leave `APP_CORS_ALLOWED_ORIGINS` empty.
5. In that folder, run `java -jar jinadasa-pos.war`, open http://localhost:8080 and sign in. Remove `OWNER_PASSWORD` from the file, then stop the program with Ctrl+C.
6. Set it to start with Windows and to back up every day. Open PowerShell **as administrator**:

   ```powershell
   powershell -ExecutionPolicy Bypass -File C:\pos\install-tasks.ps1 -BackupDestination E:\pos-backups
   ```

   The program starts when this Windows user signs in, and writes to `C:\pos\logs\pos.log`. Restart the computer to check it.
7. In the browser, choose the 80 mm printer and turn off headers and footers when printing the first bill.

To install a new version, make a backup, stop the program in Task Manager (`javaw.exe`), replace the `.war` file and restart the computer. Database changes are applied automatically.

## Installing on an AWS server

`scripts/aws/setup.sh` installs the app on Ubuntu 24.04 with MySQL, nginx, HTTPS and a nightly backup. Build the `.war` file as above, upload it with `setup.sh` to one folder on the server, and run `sudo bash setup.sh`. A `menu.sql` file in the same folder is loaded if the system has no menu. Running the script again with a new `.war` file updates the app. Other nginx websites on the server are left alone, and a conflict stops the script before it changes anything. Open only ports 22, 80 and 443.

## Backup and restore

All the hotel's data is on one computer, so keep the backups on a USB drive or another computer. To make one at any time:

```powershell
powershell -ExecutionPolicy Bypass -File C:\pos\backup.ps1 -Destination E:\pos-backups
```

Old backups are never deleted. Check now and then that new files appear, and remove old ones when the drive fills up.

**Restoring replaces all current data.** Stop the program first, then run this with the name of the backup file. Use forward slashes in the path:

```powershell
& 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe' -u pos -p jinadasa_pos -e "source E:/pos-backups/jinadasa_pos-2026-12-29-223000.sql"
```
