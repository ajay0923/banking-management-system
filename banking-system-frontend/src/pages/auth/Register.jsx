import { UserPlus } from 'lucide-react';
import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext.jsx';
import { apiError } from '../../utils/formatters.js';

export default function Register() {
  const { register, user, homePath } = useAuth();
  const navigate = useNavigate();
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
      await register(form);
      navigate('/user', { replace: true });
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
          <UserPlus size={28} />
        </div>
        <h1>Create Customer Login</h1>
        <p>Register as a USER, then open your bank account from the dashboard.</p>
        <form className="formStack" onSubmit={handleSubmit}>
          <label>
            Username
            <input
              value={form.username}
              onChange={(event) => setForm({ ...form, username: event.target.value })}
              minLength={3}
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
              minLength={6}
              autoComplete="new-password"
              required
            />
          </label>
          {error && <div className="errorBox">{error}</div>}
          <button className="primaryButton" type="submit" disabled={loading}>
            <UserPlus size={18} />
            <span>{loading ? 'Creating' : 'Create login'}</span>
          </button>
        </form>
        <span className="authSwitch">
          Already registered? <Link to="/login">Sign in</Link>
        </span>
      </section>
    </main>
  );
}
