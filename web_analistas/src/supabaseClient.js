import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ebqitrqorpqziakuwubb.supabase.co';
const supabaseKey = 'sb_publishable_ak9qPjnZD_cKG9Bg6Js6yg_--jPa88V';

export const supabase = createClient(supabaseUrl, supabaseKey);
