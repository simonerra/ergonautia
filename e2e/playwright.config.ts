import { defineConfig, devices } from '@playwright/test';

const windows = process.platform === 'win32';

export default defineConfig({
  testDir: './tests',
  use: {
    baseURL: 'http://localhost:4200',
    launchOptions: { executablePath: process.env.PW_CHROMIUM_PATH },
  },
  projects: [{ name: 'chromium', use: { ...devices['Desktop Chrome'] } }],
  webServer: [
    {
      // spring-boot:test-run uses a throwaway PostgreSQL (Testcontainers), never the person's real data.
      command: windows ? 'mvnw.cmd spring-boot:test-run' : './mvnw spring-boot:test-run',
      cwd: '../backend',
      url: 'http://127.0.0.1:8080/api/applications',
      timeout: 180_000,
      reuseExistingServer: false,
    },
    {
      command: 'npm start',
      cwd: '../frontend',
      url: 'http://localhost:4200',
      timeout: 120_000,
      reuseExistingServer: false,
    },
  ],
});
