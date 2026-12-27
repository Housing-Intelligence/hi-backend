#!/usr/bin/env bash
set -euo pipefail
: "${SOURCE_DATABASE_URL:?Set SOURCE_DATABASE_URL to the old monolith database}"
: "${USER_DATABASE_URL:?Set USER_DATABASE_URL to hi_user_db}"
: "${CONVERSATION_DATABASE_URL:?Set CONVERSATION_DATABASE_URL to hi_conversation_db}"

command -v pg_dump >/dev/null || { echo "pg_dump is required" >&2; exit 1; }
command -v psql >/dev/null || { echo "psql is required" >&2; exit 1; }

echo "Exporting users and profiles into hi_user_db..."
pg_dump --data-only --no-owner --no-privileges \
  --table=public.users --table=public.user_profiles "$SOURCE_DATABASE_URL" \
  | sed 's/public\./user_service./g' \
  | psql "$USER_DATABASE_URL"

echo "Exporting conversations, messages and states into hi_conversation_db..."
pg_dump --data-only --no-owner --no-privileges \
  --table=public.conversations --table=public.messages --table=public.conversation_states "$SOURCE_DATABASE_URL" \
  | sed 's/public\./conversation_service./g' \
  | psql "$CONVERSATION_DATABASE_URL"

echo "Data copy finished. Verify row counts and sequence values before switching traffic."
