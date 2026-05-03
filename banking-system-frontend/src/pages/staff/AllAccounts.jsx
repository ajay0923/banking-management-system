import { Lock, RefreshCw, Trash2, Unlock } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { staffApi } from '../../api/staffApi.js';
import ConfirmDialog from '../../components/ConfirmDialog.jsx';
import Pagination from '../../components/Pagination.jsx';
import { apiError, money } from '../../utils/formatters.js';

export default function AllAccounts() {
  const [accounts, setAccounts] = useState([]);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [filters, setFilters] = useState({ search: '', status: '' });
  const [page, setPage] = useState(1);
  const [pendingAction, setPendingAction] = useState(null);

  const load = async () => {
    setError('');
    try {
      setAccounts(await staffApi.accounts());
    } catch (err) {
      setError(apiError(err));
    }
  };

  useEffect(() => {
    load();
  }, []);

  const setFrozen = async (account) => {
    setError('');
    setMessage('');
    try {
      await staffApi.freezeAccount(account.id, account.status !== 'FROZEN');
      setMessage('Account status updated.');
      await load();
    } catch (err) {
      setError(apiError(err));
    }
  };

  const deleteAccount = async (accountId) => {
    setError('');
    setMessage('');
    try {
      await staffApi.deleteAccount(accountId);
      setMessage('Account deleted.');
      await load();
    } catch (err) {
      setError(apiError(err));
    }
  };

  const filteredAccounts = useMemo(() => {
    return accounts.filter((account) => {
      const searchText = `${account.accountNumber} ${account.ownerUsername || ''} ${account.phoneNumber || ''}`.toLowerCase();
      if (filters.search && !searchText.includes(filters.search.toLowerCase())) {
        return false;
      }
      if (filters.status && account.status !== filters.status) {
        return false;
      }
      return true;
    });
  }, [accounts, filters]);

  const perPage = 8;
  const totalPages = Math.max(1, Math.ceil(filteredAccounts.length / perPage));
  const pagedAccounts = filteredAccounts.slice((page - 1) * perPage, page * perPage);

  useEffect(() => {
    setPage(1);
  }, [filters]);

  return (
    <div className="pageStack">
      <div className="pageHeader">
        <div>
          <h1>All Accounts</h1>
          <p>Freeze, unfreeze, and review customer balances.</p>
        </div>
        <button className="ghostButton" type="button" onClick={load} title="Refresh">
          <RefreshCw size={18} />
          <span>Refresh</span>
        </button>
      </div>
      {error && <div className="errorBox">{error}</div>}
      {message && <div className="successBox">{message}</div>}
      <section className="panel">
        <div className="filterBar">
          <label>
            Search
            <input value={filters.search} onChange={(event) => setFilters({ ...filters, search: event.target.value })} placeholder="Account, owner, phone" />
          </label>
          <label>
            Status
            <select value={filters.status} onChange={(event) => setFilters({ ...filters, status: event.target.value })}>
              <option value="">All</option>
              <option value="ACTIVE">ACTIVE</option>
              <option value="FROZEN">FROZEN</option>
              <option value="INACTIVE">INACTIVE</option>
              <option value="SUSPENDED">SUSPENDED</option>
            </select>
          </label>
        </div>
        <div className="tableWrap">
          <table>
            <thead>
              <tr>
                <th>Account</th>
                <th>Owner</th>
                <th>Balance</th>
                <th>Status</th>
                <th>Version</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {pagedAccounts.map((account) => (
                <tr key={account.id}>
                  <td>{account.accountNumber}</td>
                  <td>{account.ownerUsername}</td>
                  <td>{money(account.balance)}</td>
                  <td>
                    <span className={`statusBadge ${account.status === 'ACTIVE' ? 'active' : 'frozen'}`}>
                      {account.status}
                    </span>
                  </td>
                  <td>{account.version}</td>
                  <td>
                    <div className="rowActions">
                      <button className="iconButton" type="button" onClick={() => setPendingAction({ kind: 'freeze', account })} title="Toggle freeze">
                        {account.status === 'FROZEN' ? <Unlock size={18} /> : <Lock size={18} />}
                      </button>
                      <button className="iconButton danger" type="button" onClick={() => setPendingAction({ kind: 'delete', account })} title="Delete account">
                        <Trash2 size={18} />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
              {!pagedAccounts.length && (
                <tr>
                  <td colSpan="6">No accounts found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </section>
      {pendingAction?.kind === 'freeze' && (
        <ConfirmDialog
          title={`${pendingAction.account.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'} account?`}
          message={`This will change account ${pendingAction.account.accountNumber} status.`}
          confirmLabel={pendingAction.account.status === 'FROZEN' ? 'Unfreeze' : 'Freeze'}
          onCancel={() => setPendingAction(null)}
          onConfirm={async () => {
            await setFrozen(pendingAction.account);
            setPendingAction(null);
          }}
        />
      )}
      {pendingAction?.kind === 'delete' && (
        <ConfirmDialog
          title="Suspend Account?"
          message={`This will remove account ${pendingAction.account.accountNumber} from active operations.`}
          confirmLabel="Confirm"
          onCancel={() => setPendingAction(null)}
          onConfirm={async () => {
            await deleteAccount(pendingAction.account.id);
            setPendingAction(null);
          }}
        />
      )}
    </div>
  );
}
