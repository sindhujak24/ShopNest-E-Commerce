# Run Shopnest locally

These instructions use Windows PowerShell, MySQL 8.0.18 or later, JDK 21, Maven 3.9 and Node.js 22 with npm. Start in the project directory containing `backend`, `frontend` and `docs`. Check the tools with `java -version`, `mvn -v`, `node -v`, `npm -v` and `mysql --version`. Maven should report Java 21. MySQL Workbench can run the SQL below if the MySQL client is missing from PATH.

## 1. Prepare a local database

Start MySQL and connect as a database administrator with `mysql -u root -p`. For a fresh installation, execute the following SQL. MySQL displays the generated application password once. Save it privately. For an existing installation, use its existing credentials and schema.

```sql
CREATE DATABASE shopnest_db CHARACTER SET utf8mb4;
CREATE USER 'shopnest_app'@'localhost' IDENTIFIED BY RANDOM PASSWORD;
GRANT ALL PRIVILEGES ON shopnest_db.* TO 'shopnest_app'@'localhost';
```

The grant allows Hibernate to create tables in this dedicated development database. For hosting, manage migrations separately and give the running service only its required data privileges.

## 2. Start the API and create your administrator

In a PowerShell terminal at the project root, run the following block. Choose an admin password in your password manager with at least 15 characters and at most 72 UTF-8 bytes. The prompts hide both passwords as you type. The standard email is `admin@shopnest.example`. To choose another address, set `BOOTSTRAP_ADMIN_EMAIL` before the first start.

```powershell
function Read-PrivateValue([string]$prompt) {
    $value = Read-Host $prompt -AsSecureString
    [Net.NetworkCredential]::new('', $value).Password
}

$env:DB_URL = 'jdbc:mysql://localhost:3306/shopnest_db'
$env:DB_USERNAME = 'shopnest_app'
$env:DB_PASSWORD = Read-PrivateValue 'MySQL password for shopnest_app'
$key = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($key)
$rng.Dispose()
$env:JWT_SECRET = [Convert]::ToBase64String($key)
$env:BOOTSTRAP_ADMIN_PASSWORD = Read-PrivateValue 'Choose a Shopnest admin password'
$env:DEMO_CATALOG = 'true'
$env:DB_DDL_MODE = 'update'
mvn -f backend/pom.xml spring-boot:run
```

Use `update` only to initialize an empty local schema. The API listens on port 8080. The optional demo catalog adds six products when the categories table is empty. Once the API is running, open [the products endpoint](http://localhost:8080/api/products) to confirm you can see the catalog.

After the first successful start, stop Maven with Ctrl+C. In the same terminal, run the following block for subsequent starts. The admin account and its BCrypt password hash persist in MySQL. Supplying a different bootstrap password later does not reset that account. If a customer already owns the requested email, choose an unused admin address.

```powershell
Remove-Item Env:BOOTSTRAP_ADMIN_PASSWORD, Env:BOOTSTRAP_ADMIN_EMAIL -ErrorAction SilentlyContinue
$env:DEMO_CATALOG = 'false'
$env:DB_DDL_MODE = 'validate'
mvn -f backend/pom.xml spring-boot:run
```

After opening a new terminal, supply `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET` again. For a persistent deployment, store these four values in its private environment or secret manager. A newly generated signing key requires users to sign in again. MySQL credentials and the Shopnest administrator password serve different accounts.

## 3. Start React

Open a second terminal at the project root.

```powershell
cd frontend
npm ci
npm start
```

Open [Shopnest](http://localhost:3000/). The browser uses `http://localhost:8080/api` by default. For other hosts or ports, set `REACT_APP_API_URL` before starting or building React and set `FRONTEND_ORIGIN` on the backend to the exact browser origin. Frontend environment variables are visible to the browser.

## 4. Verify a purchase from both accounts

1. In a normal browser window, register a customer, open a stocked product and add one unit to the cart.
2. Open checkout, save or select an address, place the order and note the order ID on the receipt.
3. In a private browser window, [sign in](http://localhost:3000/login) with `admin@shopnest.example` and the private password from step 2. Open [Admin → Orders](http://localhost:3000/admin?section=orders).
4. Find the same ID. The visible Orders tab polls every ten seconds. Use **Refresh** to check immediately. Change the status to **CONFIRMED**.
5. Refresh the customer's order detail and confirm its status. Restart the API against the same MySQL schema and check that both accounts still see the order.

## 5. Run the automated checks

From the project root in PowerShell, run:

```powershell
mvn -f backend/pom.xml test
cd frontend
npm ci
npm test -- --watchAll=false --runInBand
npm run build
```

The integration tests use a disposable H2 schema with table creation and deletion enabled. Keep the test profile away from a database containing real data. The production React build is written to `frontend/build/`. Serve single-page routes such as `/admin` through `index.html` when hosting it.

For configuration errors, missing orders or failed logins, see [Troubleshooting](TROUBLESHOOTING.md).
