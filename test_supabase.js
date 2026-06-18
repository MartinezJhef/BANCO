import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ebqitrqorpqziakuwubb.supabase.co';
const supabaseKey = 'sb_publishable_ak9qPjnZD_cKG9Bg6Js6yg_--jPa88V';
const supabase = createClient(supabaseUrl, supabaseKey);

async function testLogin() {
  console.log("Testing Supabase login...");
  const { data, error } = await supabase.auth.signInWithPassword({
    email: 'analista@bancoandino.com',
    password: '12345678'
  });
  
  if (error) {
    console.error("Login failed!");
    console.error("Error Message:", error.message);
    console.error("Error Status:", error.status);
    console.error("Error Name:", error.name);
    // Print the raw error if available
    console.log(JSON.stringify(error, null, 2));
  } else {
    console.log("Login success! User ID:", data.user.id);
  }
}

testLogin();
