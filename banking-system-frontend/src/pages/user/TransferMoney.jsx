import { Send } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { userApi } from '../../api/userApi.js';
import Modal from '../../components/Modal.jsx';
import { apiError, money } from '../../utils/formatters.js';

export default function TransferMoney() {
  const [account, setAccount] = useState(null);
  const [form, setForm] = useState({ targetAccountNumber: '', amount: '' });
  const [receipt, setReceipt] = useState(null);
  const [pin, setPin] = useState('');
  const [step, setStep] = useState('form');
  const [attempts, setAttempts] = useState(0);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    userApi.myAccount().then(setAccount).catch((err) => setError(apiError(err)));
  }, []);

  const next = (event) => {
    event.preventDefault();
    setStep('pin');
  };

  const transfer = async () => {
    setError('');
    setMessage('');
    try {
      const submittedForm = { ...form };
      await userApi.transfer({
        fromAccountId: account.id,
        targetAccountNumber: form.targetAccountNumber,
        amount: form.amount,
        pin,
      });
      const updated = await userApi.myAccount();
      setAccount(updated);
      setForm({ targetAccountNumber: '', amount: '' });
      setReceipt(submittedForm);
      setPin('');
      setStep('done');
      setMessage('Transfer completed.');
    } catch (err) {
      setAttempts((value) => value + 1);
      setError(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Transfer Money</h1>
          <p>Send funds from your account to another active account.</p>
        </div>
      </div>

      {error && <div className="errorBox">{error}</div>}
      {message && <div className="successBox">{message}</div>}

      <section className="panel narrowPanel">
        <div className="balanceStrip">
          <span>Available balance</span>
          <strong>{account ? money(account.balance) : '-'}</strong>
        </div>
        <form className="formStack" onSubmit={next}>
          <label>
            Target account number
            <input
              value={form.targetAccountNumber}
              onChange={(event) => setForm({ ...form, targetAccountNumber: event.target.value })}
              required
            />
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
          <button className="primaryButton" type="submit" disabled={!account}>
            <Send size={18} />
            <span>Next</span>
          </button>
        </form>
      </section>
      {step === 'pin' && (
        <Modal
          title="Enter Transaction PIN"
          onClose={() => setStep('form')}
          actions={
            <>
              <button className="ghostButton" type="button" onClick={() => setStep('form')}>
                Cancel
              </button>
              <button className="primaryButton" type="button" onClick={transfer} disabled={pin.length < 4}>
                Confirm Transfer
              </button>
            </>
          }
        >
          <div className="formStack">
            <input type="password" value={pin} onChange={(event) => setPin(event.target.value)} placeholder="Masked PIN" autoFocus />
            <p>Wrong attempts: {attempts}/3. Three wrong attempts will freeze the account.</p>
          </div>
        </Modal>
      )}
      {step === 'done' && (
        <section className="panel narrowPanel">
          <h2>Transfer Confirmed</h2>
          <p>Your transfer request has been completed successfully.</p>
          <div className="detailGrid">
            <div>
              <span>Target Account</span>
              <strong>{receipt?.targetAccountNumber || '-'}</strong>
            </div>
            <div>
              <span>Amount</span>
              <strong>{money(receipt?.amount || 0)}</strong>
            </div>
          </div>
          <div className="rowActions">
            <button
              className="primaryButton"
              type="button"
              onClick={() => {
                setStep('form');
                setMessage('');
              }}
            >
              Make Another Transfer
            </button>
            <Link className="ghostButton" to="/user/transactions">
              View Transactions
            </Link>
          </div>
        </section>
      )}
      {error && error.includes('Generate transaction PIN') && (
        <section className="emptyState">
          <h2>Transaction PIN Required</h2>
          <p>Generate a secure transaction PIN from My Account before transferring money.</p>
          <Link className="primaryButton" to="/user/account">
            Go To My Account
          </Link>
        </section>
      )}
    </div>
  );
}
