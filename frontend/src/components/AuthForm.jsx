import { useState } from 'react';
import { api } from '../api.js';

export default function AuthForm({ onSignedIn }) {
  const [mode, setMode] = useState('login');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const registering = mode === 'register';

  async function submit(e) {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      const res = registering ? await api.register(username, password) : await api.login(username, password);
      onSignedIn(res.token, res.username);
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="auth">
      <div className="auth-plate" aria-hidden="true">
        <div className="auth-plate-before" />
        <div className="auth-plate-after" />
        <div className="auth-plate-rule" />
      </div>
      <form className="auth-card" onSubmit={submit}>
        <h1>Lightbox</h1>
        <p className="auth-lede">Edit images with 26 operations, compare before and after, and keep every version.</p>
        <label>
          Username
          <input value={username} onChange={(e) => setUsername(e.target.value)} autoComplete="username" required minLength={3} />
        </label>
        <label>
          Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)}
                 autoComplete={registering ? 'new-password' : 'current-password'} required minLength={8} />
        </label>
        {error && <p className="error" role="alert">{error}</p>}
        <button className="primary" disabled={busy}>{registering ? 'Create account' : 'Sign in'}</button>
        <button type="button" className="link" onClick={() => { setMode(registering ? 'login' : 'register'); setError(''); }}>
          {registering ? 'I already have an account' : 'Create an account'}
        </button>
      </form>
    </main>
  );
}
