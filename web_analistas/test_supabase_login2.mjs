import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ebqitrqorpqziakuwubb.supabase.co';
const supabaseKey = 'sb_publishable_ak9qPjnZD_cKG9Bg6Js6yg_--jPa88V';
const supabase = createClient(supabaseUrl, supabaseKey);

async function testLogin2() {
  console.log("Testing Supabase login 2...");
  const { data, error } = await supabase.auth.signInWithPassword({
    email: 'analista3@bancoandino.com',
    password: 'password123'
  });
  
  if (error) {
    console.error("Login failed!", error);
  } else {
    console.log("Login success! User ID:", data.user.id);
  }
}

testLogin2();
