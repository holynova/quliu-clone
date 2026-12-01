const ambientCache = new Map<string, string>();

/**
 * Extracts a deep atmospheric ambient tint from a photo (matching Linger's living backdrop).
 */
export function extractAmbientColor(imageUrl: string, fallbackHex: string): Promise<string> {
  const cached = ambientCache.get(imageUrl);
  if (cached) return Promise.resolve(cached);

  return new Promise((resolve) => {
    const img = new Image();
    img.crossOrigin = 'anonymous';
    img.onload = () => {
      try {
        const canvas = document.createElement('canvas');
        canvas.width = 20;
        canvas.height = 20;
        const ctx = canvas.getContext('2d', { willReadFrequently: true });
        if (!ctx) {
          resolve(fallbackHex);
          return;
        }
        ctx.drawImage(img, 0, 0, 20, 20);
        const { data } = ctx.getImageData(0, 0, 20, 20);
        let r = 0;
        let g = 0;
        let b = 0;
        let weightSum = 0;

        for (let i = 0; i < data.length; i += 4) {
          const pr = data[i];
          const pg = data[i + 1];
          const pb = data[i + 2];
          const max = Math.max(pr, pg, pb);
          const min = Math.min(pr, pg, pb);
          const sat = max === 0 ? 0 : (max - min) / max;
          const w = 0.5 + sat * 2.4;
          r += pr * w;
          g += pg * w;
          b += pb * w;
          weightSum += w;
        }

        if (weightSum <= 0) {
          resolve(fallbackHex);
          return;
        }

        // Deepen color for dark-mode atmospheric backdrop (high contrast for white controls)
        const dr = Math.round((r / weightSum) * 0.42);
        const dg = Math.round((g / weightSum) * 0.42);
        const db = Math.round((b / weightSum) * 0.42);
        const hex = `#${[dr, dg, db].map((v) => Math.max(12, Math.min(110, v)).toString(16).padStart(2, '0')).join('')}`;
        ambientCache.set(imageUrl, hex);
        resolve(hex);
      } catch {
        resolve(fallbackHex);
      }
    };
    img.onerror = () => resolve(fallbackHex);
    img.src = imageUrl;
  });
}
