import { Plus, UserPlus } from 'lucide-react';
import { useEffect, useState } from 'react';
import { staffApi } from '../../api/staffApi.js';
import { apiError } from '../../utils/formatters.js';

export default function CreateUser() {
  const [form, setForm] = useState({ username: '', password: '', role: 'USER' });
  const [users, setUsers] = useState([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const loadUsers = async () => {
    try {
      setUsers(await staffApi.users());
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    loadUsers();
  }, []);

  const createUser = async (event) => {
    event.preventDefault();
    setError('');
    setMessage('');
    try {
      await staffApi.createUser(form);
      setForm({ username: '', password: '', role: 'USER' });
      setMessage('User created.');
      await loadUsers();
    } catch (err) {
      setError(apiError(err));
    }
  };

  const createAccount = async (userId) => {
    setError('');
    setMessage('');
    try {
      await staffApi.createAccount({ userId });
      setMessage('Account created.');
    } catch (err) {
      setError(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Create User</h1>
          <p>Staff can create customer users; managers can also create staff users.</p>
        </div>
      </div>
      {error && <div className="errorBox">{error}</div>}
      {message && <div className="successBox">{message}</div>}
      <section className="splitGrid">
        <div className="panel">
          <h2>New Login</h2>
          <form className="formStack" onSubmit={createUser}>
            <label>
              Username
              <input
                value={form.username}
                onChange={(event) => setForm({ ...form, username: event.target.value })}
                minLength={3}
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
                required
              />
            </label>
            <label>
              Role
              <select value={form.role} onChange={(event) => setForm({ ...form, role: event.target.value })}>
                <option value="USER">USER</option>
                <option value="STAFF">STAFF</option>
                <option value="MANAGER">MANAGER</option>
              </select>
            </label>
            <button className="primaryButton" type="submit">
              <UserPlus size={18} />
              <span>Create user</span>
            </button>
          </form>
        </div>
        <div className="panel">
          <h2>Customer Account Setup</h2>
          <div className="listStack">
            {users
              .filter((user) => user.role === 'USER')
              .map((user) => (
                <div className="listRow" key={user.id}>
                  <div>
                    <strong>{user.username}</strong>
                    <span>USER #{user.id}</span>
                  </div>
                  <button className="iconButton" type="button" onClick={() => createAccount(user.id)} title="Create account">
                    <Plus size={18} />
                  </button>
                </div>
              ))}
          </div>
        </div>
      </section>
    </div>
  );
}
