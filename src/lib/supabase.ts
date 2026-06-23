import { createClient as createSupabaseClient, SupabaseClient } from '@supabase/supabase-js'

// Client unico (singleton) per l'app nativa Capacitor.
// Sessione persistita in localStorage → login ricordato tra i riavvii.
let client: SupabaseClient | null = null

export const createClient = (): SupabaseClient => {
  if (client) return client
  client = createSupabaseClient(
    process.env.NEXT_PUBLIC_SUPABASE_URL!,
    process.env.NEXT_PUBLIC_SUPABASE_ANON_KEY!,
    {
      auth: {
        persistSession: true,
        autoRefreshToken: true,
        detectSessionInUrl: false,
      },
    },
  )
  return client
}
