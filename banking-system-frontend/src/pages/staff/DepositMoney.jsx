import { Banknote } from 'lucide-react';
import { useEffect, useState } from 'react';
import { staffApi } from '../../api/staffApi.js';
import { apiError, money } from '../../utils/formatters.js';

export default function DepositMoney() {
  const [accounts, setAccounts] = useState([]);
  const [form, setForm] = useState({ accountId: '', amount: '' });
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const loadAccounts = async () => {
    try {
      const data = await staffApi.accounts();
      setAccounts(data);
      if (!form.accountId && data[0]) {
        setForm((current) => ({ ...current, accountId: String(data[0].id) }));
      }
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    loadAccounts();
  }, []);

  const deposit = async (event) => {
    event.preventDefault();
    setError('');
    setMessage('');
    try {
      await staffApi.deposit({ accountId: Number(form.accountId), amount: form.amount });
      setForm((current) => ({ ...current, amount: '' }));
      setMessage('Deposit completed.');
      await loadAccounts();
    } catch (err) {
      setError(apiError(err));
    }
  };

  const selectedAccount = accounts.find((account) => String(account.id) === String(form.accountId));

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Deposit Money</h1>
          <p>Credit customer accounts with transaction safety.</p>
        </div>
      </div>
      {error && <div className="errorBox">{error}</div>}
      {message && <div className="successBox">{message}</div>}
      <section className="panel narrowPanel">
        <div className="balanceStrip">
          <span>Selected balance</span>
          <strong>{selectedAccount ? money(selectedAccount.balance) : '-'}</strong>
        </div>
        <form className="formStack" onSubmit={deposit}>
          <label>
            Account
            <select value={form.accountId} onChange={(event) => setForm({ ...form, accountId: event.target.value })} required>
              {accounts.map((account) => (
                <option key={account.id} value={account.id}>
                  {account.accountNumber} - {account.ownerUsername}
                </option>
              ))}
            </select>
          </label>
          <label>
            Amount
            <input
              type="number"
              min="0.01"
              step="0.01"
              value={form.amount}
              onChange={(event) => setForm({ ...form, amount: event.target.value })}
              required
            />
          </label>
          <button className="primaryButton" type="submit" disabled={!accounts.length}>
            <Banknote size={18} />
            <span>Deposit</span>
          </button>
        </form>
      </section>
    </div>
  );
}
