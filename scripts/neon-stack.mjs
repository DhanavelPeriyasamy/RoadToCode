import { spawnSync } from 'node:child_process';
import { neonEnvironment } from './neon-env.mjs';
try {
  const env = neonEnvironment(process.env);
  const down = process.argv[2] === 'down';
  console.log(down ? 'Stopping RoadToCode services...' : 'Neon connection configured. Starting RoadToCode frontend and backend...');
  const result = spawnSync('docker', ['compose', '-f', 'docker-compose.neon.yml', ...(down ? ['down'] : ['up', '--build'])], {env, stdio:'inherit'});
  if (result.error) throw new Error('Docker Desktop and Docker Compose must be installed and running.');
  process.exitCode = result.status ?? 1;
} catch (error) {
  console.error(error.message);
  process.exitCode = 1;
}
