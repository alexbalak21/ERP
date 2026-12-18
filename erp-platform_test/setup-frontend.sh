#!/usr/bin/env bash
# Creates the Angular project and drops in the ERP UI sources.
set -e
cd "$(dirname "$0")"
if [ ! -d frontend ]; then
  npx -y @angular/cli@20 new frontend --routing --style=css --ssr=false --skip-tests --skip-git --defaults
fi
rm -f frontend/src/app/app.html frontend/src/app/app.css frontend/src/app/app.scss frontend/src/app/app.spec.ts
cp frontend-src/app/*.ts frontend/src/app/
cp frontend-src/styles.css frontend/src/styles.css
echo "Frontend ready. Run: cd frontend && npm start   (tests: npm test)"
