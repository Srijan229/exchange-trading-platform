# Hosting on Render and Neon

The Render blueprint builds the dashboard and Java application into one web service. Create a free Neon project and use its direct PostgreSQL connection details to configure the blueprint. Render needs these environment variables:

* `DATABASE_URL`: `jdbc:postgresql://HOST/DATABASE?sslmode=require` (no username or password in the URL).
* `DATABASE_USER`: the Neon database role.
* `DATABASE_PASSWORD`: the corresponding Neon password.
* `EXCHANGE_WRITE_KEY`: a long, random private key chosen by the owner.

Enter secrets directly into Render; do not commit them to the repository. Use the direct Neon endpoint rather than the pooled endpoint. Render sets `PORT` automatically.

The hosted dashboard is publicly readable. Changing data requires the shared access key, which is kept in the current browser session. This is a basic portfolio access control, not individual user authentication or production-grade security. The hosted deployment uses one database and disables scenario resets; the separate local scenario environment is unchanged.

Free services have usage limits. Render may sleep after inactivity and take time to wake. Neon compute usage can accumulate while the exchange is active because it periodically checks risk and serves live updates. Check both providers' current limits and usage dashboards.
