import { LockKeyhole, LogIn } from 'lucide-react';
import { useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function Login() {
  const { login, user, homePath } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  if (user) {
    return <Navigate to={homePath} replace />;
  }

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(form);
      navigate(location.state?.from?.pathname || '/', { replace: true });
    } catch (err) {
      setError(apiError(err));
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="authScreen">
      <section className="authPanel">
        <div className="authMark">
          <LockKeyhole size={28} />
        </div>
        <h1>INTERNAL TRUST Banking</h1>
        <p>Sign in to your role-based banking workspace.</p>
        <form className="formStack" onSubmit={handleSubmit}>
          <label>
            Username
            <input
              value={form.username}
              onChange={(event) => setForm({ ...form, username: event.target.value })}
              autoComplete="username"
              required
            />
          </label>
          <label>
            Password
            <input
              type="password"
              value={form.password}
              onChange={(event) => setForm({ ...form, password: event.target.value })}
              autoComplete="current-password"
              required
            />
          </label>
          {error && <div className="errorBox">{error}</div>}
          <button className="primaryButton" type="submit" disabled={loading}>
            <LogIn size={18} />
            <span>{loading ? 'Signing in' : 'Sign in'}</span>
          </button>
        </form>
        <span className="authSwitch">
          New customer? <Link to="/register">Create account</Link>
        </span>
        <span className="authSwitch">
          <Link to="/otp">Forgot Password / OTP verification</Link>
        </span>
      </section>
    </main>
  );
}
