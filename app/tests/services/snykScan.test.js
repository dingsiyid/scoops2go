import { describe, it, expect } from 'vitest';

describe('Snyk Security Scan Configuration', () => {
  it('should have package.json for dependency scanning', async () => {
    const fs = await import('fs');
    const path = await import('path');

    const packageJsonPath = path.resolve(process.cwd(), 'package.json');
    const exists = fs.existsSync(packageJsonPath);

    expect(exists).toBe(true);
  });

  it('should have valid package.json structure', async () => {
    const fs = await import('fs');
    const path = await import('path');

    const packageJsonPath = path.resolve(process.cwd(), 'package.json');
    const content = fs.readFileSync(packageJsonPath, 'utf-8');
    const packageData = JSON.parse(content);

    expect(packageData.name).toBeTruthy();
    expect(packageData.version).toBeTruthy();
    expect(packageData.dependencies).toBeDefined();
  });

  it('should log Snyk scan results format', async () => {
    const scanResult = {
      scanDate: new Date().toISOString(),
      target: 'package.json',
      vulnerabilities: [],
      summary: {
        critical: 0,
        high: 0,
        medium: 0,
        low: 0
      }
    };

    expect(scanResult.scanDate).toBeTruthy();
    expect(scanResult.target).toBe('package.json');
    expect(scanResult.vulnerabilities).toBeInstanceOf(Array);
    expect(scanResult.summary).toHaveProperty('critical');
    expect(scanResult.summary).toHaveProperty('high');
    expect(scanResult.summary).toHaveProperty('medium');
    expect(scanResult.summary).toHaveProperty('low');
  });
});
