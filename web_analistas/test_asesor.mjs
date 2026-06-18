import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ebqitrqorpqziakuwubb.supabase.co';
const supabaseKey = 'sb_publishable_ak9qPjnZD_cKG9Bg6Js6yg_--jPa88V';
const supabase = createClient(supabaseUrl, supabaseKey);

async function testAsesor() {
  console.log("Logging in as analista3...");
  const { data: authData, error: authError } = await supabase.auth.signInWithPassword({
    email: 'analista3@bancoandino.com',
    password: 'password123'
  });
  
  if (authError) {
    console.error("Login failed!", authError);
    return;
  }
  
  console.log("Login success! User ID:", authData.user.id);
  
  console.log("Querying vw_asesor_sesion...");
  const { data: asesorData, error: asesorError } = await supabase
    .from('vw_asesor_sesion')
    .select('*');
    
  if (asesorError) {
    console.error("Query failed!", asesorError);
  } else {
    console.log("Query success! Data:", asesorData);
  }
}

testAsesor();
