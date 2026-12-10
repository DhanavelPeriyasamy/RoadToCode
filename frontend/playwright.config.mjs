import {defineConfig} from '@playwright/test';
export default defineConfig({testDir:'./tests',testMatch:'browser-runtime.e2e.mjs',workers:1,timeout:240000,use:{browserName:'chromium',headless:true},webServer:{command:'npm run dev -- --host 127.0.0.1 --port 5173 --strictPort',url:'http://127.0.0.1:5173/tests/browser-harness.html',timeout:60000,reuseExistingServer:false}});
