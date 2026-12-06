#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

echo "Resetting db_pritani_test (APP_ENV=testing)..."
APP_ENV=testing php artisan migrate:fresh --seed
echo "Done. The test database is clean and seeded."
