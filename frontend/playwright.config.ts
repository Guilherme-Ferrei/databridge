import { defineConfig, devices } from "@playwright/test";
export default defineConfig({testDir:"./e2e",fullyParallel:true,retries:1,reporter:"html",use:{baseURL:process.env.PLAYWRIGHT_BASE_URL??"http://127.0.0.1:5174",trace:"retain-on-failure"},projects:[{name:"chromium",use:{...devices["Desktop Chrome"]}}]});

