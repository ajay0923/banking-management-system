import { Banknote, LockKeyhole, MinusCircle, RefreshCw, ShieldAlert } from 'lucide-react';
import { useEffect, useState } from 'react';
import { accountApi } from '../../api/accountApi.js';
import { otpApi } from '../../api/otpApi.js';
import { userApi } from '../../api/userApi.js';
import Badge from '../../components/Badge.jsx';
import ConfirmDialog from '../../components/ConfirmDialog.jsx';
import StatCard from '../../components/StatCard.jsx';
import { apiError, money } from '../../utils/formatters.js';
import { useToast } from '../../context/ToastContext.jsx';

export default function MyAccount() {
  const toast = useToast();
  const [account, setAccount] = useState(null);
  const [profile, setProfile] = useState(null);
  const [amount, setAmount] = useState('');
  const [error, setError] = useState('');
  const [pinForm, setPinForm] = useState({ pin: '', otpUid: '', otp: '' });
  const [sendingOtp, setSendingOtp] = useState(false);
  const [savingPin, setSavingPin] = useState(false);
  const [showCloseConfirm, setShowCloseConfirm] = useState(false);

  const load = async () => {
    setError('');
    try {
      const [accountData, profileData] = await Promise.all([userApi.myAccount(), userApi.me()]);
      setAccount(accountData);
      setProfile(profileData);
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const withdraw = async (event) => {
    event.preventDefault();
    setError('');
    try {
      await userApi.withdraw({ accountId: account.id, amount });
      setAmount('');
      toast.success('Withdrawal completed.');
      await load();
    } catch (err) {
      setError(apiError(err));
    }
  };

  const sendOtp = async () => {
    if (!profile?.phoneNumber) {
      toast.error('A phone number is required to generate a transaction PIN.');
      return;
    }
    setSendingOtp(true);
    try {
      const response = await otpApi.send({
        mobileNumber: profile.phoneNumber,
        email: profile.email,
        purpose: 'Generate Transaction PIN',
      });
      setPinForm((current) => ({ ...current, otpUid: response.otpUid }));
      toast.success(`OTP sent. Reference ${response.otpUid}`);
    } catch (err) {
      toast.error(apiError(err));
    } finally {
      setSendingOtp(false);
    }
  };

  const generatePin = async (event) => {
    event.preventDefault();
    setSavingPin(true);
    setError('');
    try {
      await accountApi.generatePin({
        accountId: account.id,
        pin: pinForm.pin,
        otpUid: pinForm.otpUid,
        otp: pinForm.otp,
      });
      setPinForm({ pin: '', otpUid: '', otp: '' });
      toast.success('Transaction PIN generated successfully.');
    } catch (err) {
      setError(apiError(err));
    } finally {
      setSavingPin(false);
    }
  };

  const closeAccount = async () => {
    try {
      await accountApi.deleteOwnAccount();
      toast.warning('Account status moved to SUSPENDED.');
      setShowCloseConfirm(false);
      await load();
    } catch (err) {
      setError(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>My Account</h1>
          <p>Withdraw from your active account.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>

      {error && <div className="errorBox">{error}</div>}

      {account && (
        <>
          {account.status === 'FROZEN' && <div className="errorBox">⚠️ Your account is frozen. Please contact support.</div>}
          <div className="statGrid">
            <StatCard label="Balance" value={money(account.balance)} icon={Banknote} tone="green" />
            <StatCard label="Status" value={account.status} tone="amber" />
            <StatCard label="Branch" value={account.branchName || '-'} tone="teal" />
            <StatCard label="IFSC" value={account.ifscCode || '-'} tone="neutral" />
          </div>

          <section className="panel">
            <div className="sectionHeader">
              <h2>Account Details</h2>
              <Badge value={account.status} />
            </div>
            <div className="detailGrid">
              <div>
                <span>Account Number</span>
                <strong>{account.accountNumber}</strong>
              </div>
              <div>
                <span>Balance</span>
                <strong>{money(account.balance)}</strong>
              </div>
              <div>
                <span>Branch Name</span>
                <strong>{account.branchName || '-'}</strong>
              </div>
              <div>
                <span>IFSC Code</span>
                <strong>{account.ifscCode || '-'}</strong>
              </div>
            </div>
          </section>

          <section className="splitGrid">
            <div className="panel">
              <h2>Withdraw Money</h2>
              <form className="formStack" onSubmit={withdraw}>
                <label>
                  Amount
                  <input
                    type="number"
                    min="0.01"
                    step="0.01"
                    value={amount}
                    onChange={(event) => setAmount(event.target.value)}
                    required
                  />
                </label>
                <button className="primaryButton" type="submit" disabled={account.status !== 'ACTIVE'}>
                  <MinusCircle size={18} />
                  <span>Withdraw</span>
                </button>
                {account.status !== 'ACTIVE' && <p>Withdrawals are available only while the account is ACTIVE.</p>}
              </form>
            </div>

            <div className="panel">
              <div className="sectionHeader">
                <h2>Generate Transaction PIN</h2>
                <button className="ghostButton" type="button" onClick={sendOtp} disabled={sendingOtp}>
                  <LockKeyhole size={18} />
                  {sendingOtp ? 'Sending OTP' : 'Send OTP'}
                </button>
              </div>
              <form className="formStack" onSubmit={generatePin}>
                <label>
                  OTP Reference
                  <input value={pinForm.otpUid} onChange={(event) => setPinForm({ ...pinForm, otpUid: event.target.value.toUpperCase() })} required />
                </label>
                <label>
                  OTP
                  <input value={pinForm.otp} maxLength={6} onChange={(event) => setPinForm({ ...pinForm, otp: event.target.value.replace(/\D/g, '') })} required />
                </label>
                <label>
                  New PIN
                  <input type="password" maxLength={6} value={pinForm.pin} onChange={(event) => setPinForm({ ...pinForm, pin: event.target.value.replace(/\D/g, '') })} required />
                </label>
                <button className="primaryButton" type="submit" disabled={savingPin || pinForm.pin.length < 4}>
                  {savingPin ? 'Saving PIN' : 'Generate PIN'}
                </button>
              </form>
            </div>
          </section>

          <section className="panel dangerPanel">
            <div className="sectionHeader">
              <div>
                <h2>Close Account</h2>
                <p>This will move your account to SUSPENDED status.</p>
              </div>
              <button className="dangerButton" type="button" onClick={() => setShowCloseConfirm(true)}>
                <ShieldAlert size={18} />
                Request Closure
              </button>
            </div>
          </section>
        </>
      )}
      {showCloseConfirm && (
        <ConfirmDialog
          title="Suspend Account"
          message="This action will move the account to SUSPENDED status and it cannot be used for transactions."
          confirmLabel="Confirm Closure"
          onCancel={() => setShowCloseConfirm(false)}
          onConfirm={closeAccount}
        />
      )}
    </div>
  );
}
