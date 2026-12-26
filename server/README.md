# Car4U AI Bridge Server (`agy` CLI + SQLite)

The Car4U Android app cannot run the `agy` CLI or hold your Gemini subscription OAuth session directly on a phone. This lightweight Python server (zero external pip dependencies) bridges the Android app to your local `agy` CLI and a read-only SQLite database (`cars.db`).

## Prerequisites

1. Python 3.10+
2. Antigravity CLI (`agy`) installed on your computer and signed in once with your Gemini subscription:
   ```bash
   agy
   ```
   (Verify headless mode works: `agy -p "hello"`)

## Run the Server

```bash
python3 server/car4u_agent_server.py --port 8080
```

This automatically creates and seeds `server/cars.db` with the same 13 Car4U vehicles as the Android app's `CarDatabaseHelper.java`.

Optional flags:
- `--model <name>` — pass a specific model to `agy --model`
- `AGY_BIN=/path/to/agy` — if `agy` is not on your `PATH`

## Connect from the Car4U Android App

- **Android Emulator**: uses `http://10.0.2.2:8080` by default (no changes needed).
- **Physical Android Phone**: tap the subtitle under **"סייע Car4U AI 🤖"** inside the AI screen and enter `http://<your-computer-lan-ip>:8080`.

## Quick Test

```bash
curl http://127.0.0.1:8080/health

curl -X POST http://127.0.0.1:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "איזה רכב חשמלי יש עם טווח מעל 480 ק\"מ?"}'

# Off-topic question (should be refused)
curl -X POST http://127.0.0.1:8080/api/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "תן לי מתכון לפסטה"}'
```

## Security & Tool Guardrails

- **Read-only SQL**: [`car_db_tool.py`](car_db_tool.py) opens `cars.db` in SQLite read-only URI mode (`mode=ro`) and allows only single `SELECT` / `WITH` statements. Writes, DDL, `PRAGMA`, comments, and multi-statement queries are blocked.
- **Topic Filtering**: The agent only answers questions related to cars, automotive advice, and the Car4U catalog. Off-topic questions are politely refused in Hebrew.
