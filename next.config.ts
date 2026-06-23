import type { NextConfig } from 'next'

const config: NextConfig = {
  // Export statico: genera HTML/JS in out/ da bundlare in Capacitor
  output: 'export',
  images: {
    // next/image non può ottimizzare lato server in un export statico
    unoptimized: true,
  },
}

export default config
