import { createClient } from '@supabase/supabase-js';

const supabaseUrl = 'https://ebqitrqorpqziakuwubb.supabase.co';
const supabaseKey = 'sb_publishable_ak9qPjnZD_cKG9Bg6Js6yg_--jPa88V';
const supabase = createClient(supabaseUrl, supabaseKey);

async function testSignUp() {
  console.log("Testing Supabase signup...");
  const { data, error } = await supabase.auth.signUp({
    email: 'analista3@bancoandino.com',
    password: 'password123'
  });
  
  if (error) {
    console.error("SignUp failed!", error);
  } else {
    console.log("SignUp success! User ID:", data.user.id);
  }
}

testSignUp();
