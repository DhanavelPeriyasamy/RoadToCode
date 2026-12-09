# Deployment

For local development, copy .env.example to .env, replace the placeholder password, and run docker compose up --build. The starter frontend is on localhost:5173 and backend on localhost:8080. PostgreSQL is provisioned but not connected to the API yet. The judge is disabled. Review and update starter dependency versions, generate a frontend lockfile, and validate builds before deployment. Public execution requires dedicated hardened infrastructure and security review.
