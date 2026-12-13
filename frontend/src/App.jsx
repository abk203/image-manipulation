import { useEffect, useState } from 'react';
import { session, setUnauthorizedHandler } from './api.js';
import AuthForm from './components/AuthForm.jsx';
import Workspace from './components/Workspace.jsx';

export default function App() {
  const [user, setUser] = useState(session.token ? session.user : null);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      session.clear();
      setUser(null);
    });
  }, []);

  if (!user) {
    return <AuthForm onSignedIn={(token, name) => { session.save(token, name); setUser(name); }} />;
  }
  return <Workspace user={user} onSignOut={() => { session.clear(); setUser(null); }} />;
}
