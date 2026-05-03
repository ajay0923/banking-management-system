import { Search } from 'lucide-react';
import { useState } from 'react';
import { accountApi } from '../../api/accountApi.js';
import ConfirmDialog from '../../components/ConfirmDialog.jsx';
import Modal from '../../components/Modal.jsx';
import { staffApi } from '../../api/staffApi.js';
import Badge from '../../components/Badge.jsx';
import { useToast } from '../../context/ToastContext.jsx';
import { apiError, money } from '../../utils/formatters.js';

export default function SearchAccount() {
  const toast = useToast();
  const [query, setQuery] = useState('');
  const [account, setAccount] = useState(null);
  const [depositAmount, setDepositAmount] = useState('');
  const [showDeposit, setShowDeposit] = useState(false);
  const [showFreezeConfirm, setShowFreezeConfirm] = useState(false);

  const search = async (event) => {
    event.preventDefault();
    try {
      setAccount(await accountApi.search(query));
    } catch (err) {
      setAccount(null);
      toast.error(apiError(err));
    }
  };

  const toggleFreeze = async () => {
    try {
      const updated = await accountApi.updateStatus(account.id, account.status !== 'FROZEN');
      setAccount(updated);
      toast.success('Account status updated.');
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  const deposit = async () => {
    try {
      await staffApi.deposit({ accountId: account.id, amount: depositAmount });
      toast.success('Deposit completed.');
      setDepositAmount('');
      setShowDeposit(false);
      setAccount(await accountApi.search(account.accountNumber));
    } catch (err) {
      toast.error(apiError(err));
    }
  };

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>Search Account</h1>
          <p>Search by account number or phone number, then deposit, freeze, or update.</p>
        </div>
      </div>
      <form className="searchBar" onSubmit={search}>
        <input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Account number or phone" required />
        <button className="primaryButton" type="submit">
          <Search size={18} />
          Search
        </button>
      </form>
      {account && (
        <section className="panel detailGrid">
          <div>
            <span>Account</span>
            <strong>{account.accountNumber}</strong>
          </div>
          <div>
            <span>Owner</span>
            <strong>{account.ownerName || account.ownerUsername || 'Walk-in customer'}</strong>
          </div>
          <div>
            <span>Balance</span>
            <strong>{money(account.balance)}</strong>
          </div>
          <div>
            <span>Status</span>
            <Badge value={account.status} />
          </div>
          <div>
            <span>Branch</span>
            <strong>{account.branchName || '-'}</strong>
          </div>
          <div className="rowActions">
            <button className="primaryButton" type="button" onClick={() => setShowDeposit(true)}>
              Deposit
            </button>
            <button className="ghostButton" type="button" onClick={() => setShowFreezeConfirm(true)}>
              {account.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'}
            </button>
            <button className="ghostButton" type="button" onClick={search}>
              Update
            </button>
          </div>
        </section>
      )}
      {showDeposit && (
        <Modal
          title="Deposit Money"
          onClose={() => setShowDeposit(false)}
          actions={
            <>
              <button className="ghostButton" type="button" onClick={() => setShowDeposit(false)}>
                Cancel
              </button>
              <button className="primaryButton" type="button" onClick={deposit} disabled={!depositAmount}>
                Confirm Deposit
              </button>
            </>
          }
        >
          <div className="formStack">
            <label>
              Amount
              <input type="number" min="0.01" step="0.01" value={depositAmount} onChange={(event) => setDepositAmount(event.target.value)} />
            </label>
          </div>
        </Modal>
      )}
      {showFreezeConfirm && (
        <ConfirmDialog
          title={`${account?.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'} Account`}
          message="No transactions can happen while the account is frozen."
          confirmLabel={account?.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'}
          onCancel={() => setShowFreezeConfirm(false)}
          onConfirm={async () => {
            await toggleFreeze();
            setShowFreezeConfirm(false);
          }}
        />
      )}
    </div>
  );
}
