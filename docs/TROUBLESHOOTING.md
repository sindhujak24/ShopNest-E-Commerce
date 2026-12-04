# Troubleshooting

| Symptom | What to check |
| --- | --- |
| The API reports a missing setting or refuses a MySQL connection. | Check the four required backend variables in the same terminal that starts Maven. Connect with `mysql -h localhost -u shopnest_app -p shopnest_db` to verify credentials. |
| Hibernate reports a missing table. | The default mode validates an existing schema. On a fresh empty local database, use the first-start instructions and then switch back to `validate`. |
| Admin sign-in returns 401. | Use the email and first-start password for this database. Check whether the admin was provisioned. Later bootstrap settings preserve an existing account's password hash. |
| A request returns 403. | Sign in with the account that owns the resource, or use an administrator for admin endpoints. |
| The browser reports CORS errors. | Match `FRONTEND_ORIGIN` to the browser's scheme, host and port. Check `REACT_APP_API_URL` includes `/api`. Restart the API and rebuild or restart React after changing their settings. |
| A signed-in session expires. | Sign in again. Tokens default to 15 minutes and are invalidated by signing-key changes. |
| A customer sees an order but the admin list looks empty. | Compare the order ID and API base URL in both sessions. Both must use the same database. Open the admin Orders tab and click Refresh. A failed request shows a separate error. |
| The catalog is empty. | Enable `DEMO_CATALOG=true` for the first start on an empty categories table, or create a category and a product through the admin dashboard. Product images ship in `frontend/public/images`. |
| npm reports dependency or install problems. | Use Node 22, retain the committed lockfile and run `npm ci` from `frontend/`. |

[Return to setup](SETUP.md)
