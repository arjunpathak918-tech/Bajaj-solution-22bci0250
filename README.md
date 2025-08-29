# BFH Java Solution (Spring Boot)


A clean, startup-triggered Spring Boot app that:


1. **POSTs** to `.../hiring/generateWebhook/JAVA` with your name, regNo, email.
2. Determines if your assigned problem is **Odd**/**Even** by `regNo`'s last two digits.
3. Loads your **final SQL** from `src/main/resources/solutions/odd.sql` or `even.sql`.
4. **Submits** the query JSON `{ "finalQuery": "..." }` to the provided webhook URL **with** `Authorization: <accessToken>` header (no `Bearer`).


> Per the problem statement.


## Quick start


```bash
# 1) Build + run
./mvnw -q -DskipTests package
java -jar target/bfh-java-solution-1.0.0.jar


# Or run in dev
./mvnw spring-boot:run
```


Before running, edit `src/main/resources/application.yml` with your details and paste your final SQL into the correct file under `resources/solutions/`.


## Configuration


```
bfh.name, bfh.regNo, bfh.email
bfh.submissionOverrideUrl # optional fallback; if unset the response.webhook is used
bfh.solutions.oddPath, bfh.solutions.evenPath
```


## Notes
- The app has **no controllers**; everything runs from `ApplicationRunner` on startup.
- Uses **WebClient**, connection/read/write timeouts, and retry with backoff.
- Masks secrets in logs.
- Fails fast if the SQL file is empty.


## GitHub publishing


```bash
# Init repo
git init
git add .
git commit -m "BFH solution: initial commit"


# Create a new repo on GitHub named bfh-java-solution, then:
git branch -M main
git remote add origin https://github.com/<your-username>/bfh-java-solution.git
git push -u origin main


# Build jar to publish
./mvnw -q -DskipTests package
# Upload target/bfh-java-solution-1.0.0.jar to a GitHub Release and copy the download URL.
```


You may also host the JAR in the repo and provide a **raw** link like:
`https://raw.githubusercontent.com/<user>/bfh-java-solution/main/target/bfh-java-solution-1.0.0.jar`
(ensure the `target/` is committed if you choose this route; otherwise prefer Release assets).


## Testing endpoints manually


After setting your details in `application.yml`:


```bash
# Generate webhook (replace the JSON fields accordingly)
curl -sS -X POST \
https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA \
-H 'Content-Type: application/json' \
-d '{"name":"Your Name","regNo":"REG12347","email":"you@example.com"}'
-d "{\"finalQuery\": \"${SQL//\"/\\\"}\"}"