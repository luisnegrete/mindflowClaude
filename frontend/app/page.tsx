import { redirect } from 'next/navigation';

// Root always delegates to middleware, but as fallback redirect to login
export default function Home() {
  redirect('/login');
}