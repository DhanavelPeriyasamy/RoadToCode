import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
const headers={'Cross-Origin-Opener-Policy':'same-origin','Cross-Origin-Embedder-Policy':'credentialless'};
export default defineConfig({plugins:[react()],server:{host:'0.0.0.0',headers,proxy:{'/api':'http://localhost:8080'}},preview:{headers}});
